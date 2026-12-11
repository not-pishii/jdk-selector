package me.supcheg.selector

import kotlinx.io.files.Path
import me.supcheg.selector.win32.REG_EXPAND_SZ
import me.supcheg.selector.win32.REG_SZ
import me.supcheg.selector.win32.broadcastEnvironmentChange
import me.supcheg.selector.win32.readUserEnvironmentValue
import me.supcheg.selector.win32.toWindowsString
import me.supcheg.selector.win32.writeUserEnvironmentValue

class EnvironmentSetupFailed(cause: Throwable) : Exception(cause)

fun configureUserEnvironment(javaHome: Path) {
    try {
        val javaHomeValue = javaHome.toWindowsString()
        val currentPath = readUserEnvironmentValue("Path")
        val pathValue = ensureJavaHomeBin(currentPath, javaHome)

        val javaHomeOutdated = !isSameValue(readUserEnvironmentValue("JAVA_HOME"), javaHomeValue)
        val pathOutdated = !isSameValue(currentPath, pathValue)

        if (javaHomeOutdated) {
            writeUserEnvironmentValue("JAVA_HOME", javaHomeValue, REG_SZ)
        }
        if (pathOutdated) {
            writeUserEnvironmentValue("Path", pathValue, REG_EXPAND_SZ)
        }
        if (javaHomeOutdated || pathOutdated) {
            broadcastEnvironmentChange()
        }
    } catch (e: Exception) {
        throw EnvironmentSetupFailed(e)
    }
}

private const val JAVA_HOME_BIN = "%JAVA_HOME%\\bin"

internal fun isSameValue(current: String?, desired: String): Boolean =
    current != null && current.trimEnd('\\').equals(desired.trimEnd('\\'), ignoreCase = true)

internal fun ensureJavaHomeBin(path: String?, javaHome: Path): String {
    if (path.isNullOrBlank()) return JAVA_HOME_BIN

    val binPath = Path(javaHome, "bin").toWindowsString()
    val hasJavaHomeBin =
        path
            .splitToSequence(';')
            .map { it.trimEnd('\\') }
            .any {
                it.equals(JAVA_HOME_BIN, ignoreCase = true) || it.equals(binPath, ignoreCase = true)
            }

    return if (hasJavaHomeBin) path else "$JAVA_HOME_BIN;$path"
}
