package me.supcheg.selector.command

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import kotlinx.io.files.Path
import platform.posix.getenv

@OptIn(ExperimentalForeignApi::class)
fun defaultRoot(): Path {
    val profile = getenv("USERPROFILE")?.toKString().orEmpty()
    check(profile.isNotBlank()) { "USERPROFILE is not set" }
    return Path(profile, ".jdks")
}

fun defaultSymbolicLinkLocation(): Path = Path(defaultRoot(), "current")
