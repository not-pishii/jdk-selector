package me.supcheg.selector.command

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.ProgramResult
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.options.convert
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import kotlinx.io.files.Path
import me.supcheg.selector.EnvironmentSetupFailed
import me.supcheg.selector.NotEnoughPrivileges
import me.supcheg.selector.configureUserEnvironment
import me.supcheg.selector.fallback
import me.supcheg.selector.installedJdks
import me.supcheg.selector.intellij
import me.supcheg.selector.viaLocator
import me.supcheg.selector.win32.toWindowsString
import me.supcheg.selector.withHighPrivilegesSymbolicLink
import me.supcheg.selector.withPlatformSymbolicLink

internal class SetCommand : CliktCommand("set") {
    private val key by argument("key", help = "Key of required JDK")

    private val symbolicLink by
        option("-t", "--target").convert { Path(it) }.default(defaultSymbolicLinkLocation())

    private val root by option("-r", "--root").convert { Path(it) }.default(defaultRoot())

    override fun run() {
        val findJdk = viaLocator(installedJdks(root, intellij(root)))
        val jdk = findJdk(key)
        if (jdk == null) {
            echo("JDK with key=$key not found", err = true)
            throw ProgramResult(1)
        }

        val setJdk =
            withPlatformSymbolicLink(symbolicLink)
                .fallback(withHighPrivilegesSymbolicLink(symbolicLink))

        try {
            setJdk(jdk)
        } catch (e: NotEnoughPrivileges) {
            echo(
                "Failed to create symbolic link: administrator rights are required " +
                    "(${e.message})",
                err = true,
            )
            throw ProgramResult(1)
        } catch (e: Exception) {
            echo("Failed to set current JDK: ${e.message ?: e.toString()}", err = true)
            throw ProgramResult(1)
        }
        echo("Current JDK set to ${jdk.path.toWindowsString()}")

        try {
            configureUserEnvironment(symbolicLink)
        } catch (e: EnvironmentSetupFailed) {
            echo("Failed to configure environment: ${e.cause?.message ?: e.message}", err = true)
            throw ProgramResult(1)
        }
        echo("JAVA_HOME is set to ${symbolicLink.toWindowsString()}")
    }
}
