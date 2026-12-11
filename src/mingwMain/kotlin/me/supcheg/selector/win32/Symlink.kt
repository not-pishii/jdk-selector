@file:OptIn(ExperimentalForeignApi::class)

package me.supcheg.selector.win32

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.memScoped
import kotlinx.io.files.Path
import platform.windows.CreateSymbolicLinkW
import platform.windows.GetLastError
import platform.windows.RemoveDirectoryW

internal class SymlinkException(message: String, val error: Int) : Exception(message)

internal fun createDirectorySymlink(link: Path, target: Path) {
    val created = memScoped {
        CreateSymbolicLinkW(
            wideString(link.toWindowsString()),
            wideString(target.toWindowsString()),
            SYMBOLIC_LINK_FLAG_DIRECTORY or SYMBOLIC_LINK_FLAG_ALLOW_UNPRIVILEGED_CREATE,
        )
    }

    if (created.toInt() == 0) {
        val error = GetLastError().toInt()
        throw SymlinkException("CreateSymbolicLinkW failed with error $error", error)
    }
}

internal fun deleteDirectoryLink(path: Path) {
    val removed = memScoped { RemoveDirectoryW(wideString(path.toWindowsString())) }

    if (removed == 0) {
        val error = GetLastError().toInt()
        if (error != ERROR_FILE_NOT_FOUND && error != ERROR_PATH_NOT_FOUND) {
            throw SymlinkException("RemoveDirectoryW failed with error $error", error)
        }
    }
}
