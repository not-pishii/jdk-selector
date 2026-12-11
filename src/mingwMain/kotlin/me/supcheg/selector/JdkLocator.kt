package me.supcheg.selector

import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem

typealias JdkLocator = () -> List<Jdk>

fun installedJdks(lookupDir: Path, parser: JdkParser): JdkLocator = {
    SystemFileSystem.list(lookupDir).mapNotNull { parser(it) }.toList()
}
