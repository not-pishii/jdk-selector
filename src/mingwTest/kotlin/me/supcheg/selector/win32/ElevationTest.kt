package me.supcheg.selector.win32

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.io.files.Path

class ElevationTest :
    FunSpec({
        test("quotes both paths") {
            mklinkParameters(Path("C:\\a b"), Path("C:\\c d")) shouldBe
                "mklink /D \"C:\\a b\" \"C:\\c d\""
        }

        test("quotes cmd metacharacters") {
            mklinkParameters(Path("C:\\a&b(c)^d"), Path("C:\\e")) shouldBe
                "mklink /D \"C:\\a&b(c)^d\" \"C:\\e\""
        }

        test("preserves trailing backslash") { cmdQuote("C:\\a b\\") shouldBe "\"C:\\a b\\\"" }

        test("rejects percent in link") {
            shouldThrow<ElevationException> { mklinkParameters(Path("C:\\a%b"), Path("C:\\c")) }
        }

        test("rejects percent in target") {
            shouldThrow<ElevationException> { mklinkParameters(Path("C:\\a"), Path("C:\\b%c")) }
        }

        test("rejects quotes") { shouldThrow<ElevationException> { cmdQuote("C:\\a\"b") } }

        test("rejects delayed expansion") {
            shouldThrow<ElevationException> { cmdQuote("C:\\a!b!") }
        }

        test("rejects control characters") {
            shouldThrow<ElevationException> { cmdQuote("C:\\a\nb") }
        }
    })
