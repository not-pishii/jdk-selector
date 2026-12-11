package me.supcheg.selector

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import kotlinx.io.files.Path
import me.supcheg.selector.win32.toWindowsString

private const val JAVA_HOME_BIN = "%JAVA_HOME%\\bin"

class UserEnvironmentTest :
    FunSpec({
        val javaHome = Path("C:\\Java\\jdk-17")
        val javaHomeBin = Path(javaHome, "bin").toWindowsString()

        test("adds java home bin first") {
            ensureJavaHomeBin("C:\\Windows\\system32", javaHome) shouldBe
                "$JAVA_HOME_BIN;C:\\Windows\\system32"
        }

        test("works with empty base path") {
            ensureJavaHomeBin("", javaHome) shouldBe JAVA_HOME_BIN
        }

        test("leaves configured path untouched") {
            val path = "$JAVA_HOME_BIN;C:\\Windows\\system32"

            ensureJavaHomeBin(path, javaHome) shouldBe path
        }

        test("leaves entry in its position") {
            val path = "C:\\Other;$JAVA_HOME_BIN;C:\\More"

            ensureJavaHomeBin(path, javaHome) shouldBe path
        }

        test("leaves literal bin entry untouched") {
            val path = "C:\\Other;$javaHomeBin;C:\\More"

            ensureJavaHomeBin(path, javaHome) shouldBe path
        }

        test("treats entry case insensitively") {
            val path = "$JAVA_HOME_BIN;C:\\Other".lowercase()

            ensureJavaHomeBin(path, javaHome) shouldBe path
            ensureJavaHomeBin("$path\\", javaHome) shouldBe "$path\\"
        }

        test("preserves other entries formatting") {
            ensureJavaHomeBin("C:\\a;;C:\\b;", javaHome) shouldBe "$JAVA_HOME_BIN;C:\\a;;C:\\b;"
        }

        test("treats case and trailing separator as same value") {
            isSameValue("c:\\java\\jdk-17\\", javaHome.toWindowsString()).shouldBeTrue()
            isSameValue("$JAVA_HOME_BIN;C:\\Windows\\".lowercase(), "$JAVA_HOME_BIN;C:\\Windows")
                .shouldBeTrue()
        }

        test("treats different or missing values as outdated") {
            isSameValue(null, javaHome.toWindowsString()).shouldBeFalse()
            isSameValue("C:\\Java\\jdk-21", javaHome.toWindowsString()).shouldBeFalse()
            isSameValue("C:\\Windows\\system32", "$JAVA_HOME_BIN;C:\\Windows\\system32")
                .shouldBeFalse()
        }
    })
