package me.supcheg.selector.command

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.ProgramResult
import com.github.ajalt.clikt.parameters.options.convert
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.option
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import me.supcheg.selector.installedJdks
import me.supcheg.selector.intellij
import me.supcheg.selector.win32.toWindowsString

internal class ListCommand : CliktCommand("list") {
    private val withPaths by
        option("-w", "--with-path", help = "Include the path to the JDK in the output").flag()

    private val root by option("-r", "--root").convert { Path(it) }.default(defaultRoot())

    override fun run() {
        if (SystemFileSystem.metadataOrNull(root)?.isDirectory != true) {
            echo("Root directory ${root.toWindowsString()} is not a directory", err = true)
            throw ProgramResult(1)
        }

        installedJdks(root, intellij(root))()
            .map { (key, path) -> if (withPaths) "$key\t${path.toWindowsString()}" else key }
            .forEach { println(it) }
    }
}
