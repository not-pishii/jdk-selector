@file:OptIn(ExperimentalForeignApi::class)

package me.supcheg.selector.win32

import kotlinx.cinterop.CPointer
import kotlinx.cinterop.CPointerVarOf
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.MemScope
import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.ULongVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.convert
import kotlinx.cinterop.get
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.set
import kotlinx.cinterop.value

internal fun readUserEnvironmentValue(name: String): String? =
    withUserEnvironmentKey(KEY_READ) { key -> queryValue(key, name) }

internal fun writeUserEnvironmentValue(name: String, value: String, type: UInt) {
    withUserEnvironmentKey(KEY_READ_WRITE) { key ->
        val bytes = encodeWideString(value)
        val data = allocArray<UByteVar>(bytes.size)
        bytes.forEachIndexed { index, byte -> data[index] = byte.toUByte() }
        checkStatus(
            RegSetValueExW(key, wideString(name), 0u, type, data, bytes.size.convert()),
            "RegSetValueExW($name)",
        )
    }
}

internal fun broadcastEnvironmentChange() {
    memScoped {
        val result = alloc<ULongVar>()
        SendMessageTimeoutW(
            HWND_BROADCAST,
            WM_SETTINGCHANGE.convert(),
            0uL,
            wideString("Environment").rawValue.toLong(),
            SMTO_ABORTIFHUNG.convert(),
            BROADCAST_TIMEOUT_MS.convert(),
            result.ptr,
        )
    }
}

private inline fun <T> withUserEnvironmentKey(
    access: UInt,
    block: MemScope.(CPointer<HKEY__>?) -> T,
): T = memScoped {
    val currentUser = alloc<CPointerVarOf<CPointer<HKEY__>>>()
    checkStatus(RegOpenCurrentUser(access.convert(), currentUser.ptr), "RegOpenCurrentUser")
    try {
        val environment = alloc<CPointerVarOf<CPointer<HKEY__>>>()
        checkStatus(
            RegOpenKeyExW(
                currentUser.value,
                wideString("Environment"),
                0u,
                access.convert(),
                environment.ptr,
            ),
            "RegOpenKeyExW(Environment)",
        )
        try {
            block(environment.value)
        } finally {
            RegCloseKey(environment.value)
        }
    } finally {
        RegCloseKey(currentUser.value)
    }
}

private fun MemScope.queryValue(key: CPointer<HKEY__>?, name: String): String? {
    val valueName = wideString(name)
    val type = alloc<UIntVar>()
    val size = alloc<UIntVar>()

    val sizeStatus = RegQueryValueExW(key, valueName, null, type.ptr, null, size.ptr)
    if (sizeStatus == ERROR_FILE_NOT_FOUND || sizeStatus == ERROR_PATH_NOT_FOUND) return null
    checkStatus(sizeStatus, "RegQueryValueExW($name) size")

    val byteCount = size.value.toInt()
    if (byteCount == 0) return decodeWideString(ByteArray(0))

    val data = allocArray<UByteVar>(byteCount)
    checkStatus(
        RegQueryValueExW(key, valueName, null, type.ptr, data, size.ptr),
        "RegQueryValueExW($name)",
    )
    return decodeWideString(ByteArray(byteCount) { data[it].toByte() })
}

private fun checkStatus(status: Int, operation: String) {
    check(status == ERROR_SUCCESS) { "$operation failed with status $status" }
}
