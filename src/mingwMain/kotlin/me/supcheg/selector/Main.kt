package me.supcheg.selector

import com.github.ajalt.clikt.core.CliktError
import com.github.ajalt.clikt.core.UsageError
import com.github.ajalt.clikt.core.parse
import kotlin.system.exitProcess
import me.supcheg.selector.command.JdkSelectorCommand

fun main(args: Array<String>) {
    val command = JdkSelectorCommand()

    val exitCode =
        try {
            command.parse(args)
            0
        } catch (e: CliktError) {
            command.echoFormattedHelp(e)
            if (e is UsageError) 2 else e.statusCode
        } catch (e: Exception) {
            command.echo("Unexpected error: ${e.message ?: e.toString()}", err = true)
            1
        }

    exitProcess(exitCode)
}
