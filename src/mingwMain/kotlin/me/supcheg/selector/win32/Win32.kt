@file:OptIn(ExperimentalForeignApi::class)

package me.supcheg.selector.win32

import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.MemScope
import kotlinx.cinterop.UShortVar
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.set

internal const val ERROR_SUCCESS: Int = 0
internal const val ERROR_FILE_NOT_FOUND: Int = 2
internal const val ERROR_PATH_NOT_FOUND: Int = 3
internal const val ERROR_ACCESS_DENIED: Int = 5
internal const val ERROR_PRIVILEGE_NOT_HELD: Int = 1314
internal const val ERROR_CANCELLED: Int = 1223

internal const val KEY_READ: UInt = 0x20019u
internal const val KEY_READ_WRITE: UInt = 0x2001Fu

internal const val REG_SZ: UInt = 1u
internal const val REG_EXPAND_SZ: UInt = 2u

internal const val WM_SETTINGCHANGE: UInt = 0x001Au
internal const val SMTO_ABORTIFHUNG: UInt = 0x0002u
internal const val BROADCAST_TIMEOUT_MS: UInt = 5000u

internal const val SEE_MASK_NOCLOSEPROCESS: UInt = 0x40u
internal const val INFINITE_WAIT: UInt = 0xFFFFFFFFu
internal const val WAIT_FAILED: UInt = 0xFFFFFFFFu

internal const val SYMBOLIC_LINK_FLAG_DIRECTORY: UInt = 0x1u
internal const val SYMBOLIC_LINK_FLAG_ALLOW_UNPRIVILEGED_CREATE: UInt = 0x2u

internal fun MemScope.wideString(value: String): CPointer<UShortVar> {
    val buffer = allocArray<UShortVar>(value.length + 1)
    value.forEachIndexed { index, char -> buffer[index] = char.code.toUShort() }
    buffer[value.length] = 0u
    return buffer
}

internal fun encodeWideString(value: String): ByteArray {
    val chars = value.toCharArray()
    val bytes = ByteArray((chars.size + 1) * 2)
    chars.forEachIndexed { index, char ->
        val code = char.code
        bytes[index * 2] = (code and 0xFF).toByte()
        bytes[index * 2 + 1] = ((code shr 8) and 0xFF).toByte()
    }
    return bytes
}

internal fun decodeWideString(bytes: ByteArray, byteCount: Int = bytes.size): String {
    val units =
        CharArray(byteCount / 2) { index ->
            val low = bytes[index * 2].toInt() and 0xFF
            val high = bytes[index * 2 + 1].toInt() and 0xFF
            ((high shl 8) or low).toChar()
        }
    val end = units.indexOf('\u0000').takeIf { it >= 0 } ?: units.size
    return units.concatToString(0, end)
}
