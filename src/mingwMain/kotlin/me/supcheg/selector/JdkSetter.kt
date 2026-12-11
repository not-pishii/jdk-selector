package me.supcheg.selector

import kotlinx.io.files.Path
import me.supcheg.selector.win32.ERROR_ACCESS_DENIED
import me.supcheg.selector.win32.ERROR_PRIVILEGE_NOT_HELD
import me.supcheg.selector.win32.ElevationException
import me.supcheg.selector.win32.SymlinkException
import me.supcheg.selector.win32.createDirectorySymlink
import me.supcheg.selector.win32.deleteDirectoryLink
import me.supcheg.selector.win32.runElevatedSymbolicLink

typealias JdkSetter = (jdk: Jdk) -> Unit

fun JdkSetter.fallback(other: JdkSetter): JdkSetter = { jdk ->
    try {
        this(jdk)
    } catch (e: NotEnoughPrivileges) {
        other(jdk)
    }
}

class NotEnoughPrivileges(cause: Throwable) : Exception(cause.message, cause)

fun withPlatformSymbolicLink(symbolicLinkPath: Path): JdkSetter = {
    try {
        deleteDirectoryLink(symbolicLinkPath)
        createDirectorySymlink(symbolicLinkPath, it.path)
    } catch (e: SymlinkException) {
        if (e.error == ERROR_ACCESS_DENIED || e.error == ERROR_PRIVILEGE_NOT_HELD) {
            throw NotEnoughPrivileges(e)
        }
        throw e
    }
}

fun withHighPrivilegesSymbolicLink(symbolicLinkPath: Path): JdkSetter = {
    val exitCode = runElevatedSymbolicLink(symbolicLinkPath, it.path)
    if (exitCode != 0) {
        throw ElevationException("Elevated process failed with exit code $exitCode")
    }
}
