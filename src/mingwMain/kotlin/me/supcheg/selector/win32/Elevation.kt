@file:OptIn(ExperimentalForeignApi::class)

package me.supcheg.selector.win32

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.UShortVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.convert
import kotlinx.cinterop.get
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.value
import kotlinx.io.files.Path
import platform.windows.CloseHandle
import platform.windows.GetExitCodeProcess
import platform.windows.GetLastError
import platform.windows.GetSystemDirectoryW
import platform.windows.SHELLEXECUTEINFOW
import platform.windows.SW_HIDE
import platform.windows.ShellExecuteExW
import platform.windows.WaitForSingleObject

internal class ElevationException(message: String) : Exception(message)

private const val CMD_EXE = "cmd.exe"
private const val MKLINK_DIRECTORY = "mklink /D "
private const val CMD_OPTIONS = "/d /v:off /c "

internal fun runElevatedSymbolicLink(symbolicLinkPath: Path, realPath: Path): Int =
    startElevatedCommand(
        systemCmdPath(),
        CMD_OPTIONS + mklinkParameters(symbolicLinkPath, realPath),
    )

internal fun mklinkParameters(symbolicLinkPath: Path, realPath: Path): String =
    MKLINK_DIRECTORY +
        cmdQuote(symbolicLinkPath.toWindowsString()) +
        " " +
        cmdQuote(realPath.toWindowsString())

internal fun cmdQuote(argument: String): String {
    if (argument.any { it == '"' || it == '%' || it == '!' || it < ' ' }) {
        throw ElevationException("Path cannot be passed to cmd.exe: $argument")
    }
    return "\"$argument\""
}

private fun startElevatedCommand(executable: String, parameters: String): Int = memScoped {
    val info =
        alloc<SHELLEXECUTEINFOW>().apply {
            cbSize = sizeOf<SHELLEXECUTEINFOW>().convert()
            fMask = SEE_MASK_NOCLOSEPROCESS.convert()
            lpVerb = wideString("runas")
            lpFile = wideString(executable)
            lpParameters = wideString(parameters)
            nShow = SW_HIDE
        }

    if (ShellExecuteExW(info.ptr) == 0) {
        val error = GetLastError().toInt()
        val message =
            if (error == ERROR_CANCELLED) {
                "Elevation was cancelled"
            } else {
                "ShellExecuteExW failed with error $error"
            }
        throw ElevationException(message)
    }

    val handle =
        info.hProcess ?: throw ElevationException("ShellExecuteExW returned no process handle")
    try {
        if (WaitForSingleObject(handle, INFINITE_WAIT) == WAIT_FAILED) {
            throw ElevationException("WaitForSingleObject failed")
        }

        val exitCode = alloc<UIntVar>()
        if (GetExitCodeProcess(handle, exitCode.ptr) == 0) {
            throw ElevationException("GetExitCodeProcess failed")
        }
        exitCode.value.toInt()
    } finally {
        CloseHandle(handle)
    }
}

private fun systemCmdPath(): String = memScoped {
    val required = GetSystemDirectoryW(null, 0u)
    if (required == 0u) throw ElevationException("GetSystemDirectoryW failed")

    val buffer = allocArray<UShortVar>(required.toInt())
    val length = GetSystemDirectoryW(buffer, required)
    if (length == 0u || length >= required) throw ElevationException("GetSystemDirectoryW failed")

    val directory = CharArray(length.toInt()) { buffer[it].toInt().toChar() }.concatToString()
    "$directory\\$CMD_EXE"
}
