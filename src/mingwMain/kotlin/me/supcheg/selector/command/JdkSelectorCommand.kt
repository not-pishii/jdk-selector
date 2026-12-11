package me.supcheg.selector.command

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.subcommands
import com.github.ajalt.clikt.parameters.options.versionOption
import me.supcheg.selector.VERSION

internal class JdkSelectorCommand : CliktCommand("jdk") {
    init {
        versionOption(VERSION, message = { it })
        subcommands(ListCommand(), SetCommand())
    }

    override fun aliases() = mapOf("l" to listOf("list"), "s" to listOf("set"))

    override fun run() = Unit
}
