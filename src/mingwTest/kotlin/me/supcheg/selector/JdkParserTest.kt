package me.supcheg.selector

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.files.Path

class JdkParserTest :
    FunSpec({
        val root = Path("jetbrains")

        test("parses snake case document") {
            val jdk =
                parseIntellijDocument(
                    """
                    {
                      "shared_index_aliases": ["jdk-17"],
                      "packages": [{ "install_folder_name": "jdk-17.0.1" }]
                    }
                    """
                        .trimIndent(),
                    root,
                )

            jdk.shouldNotBeNull()
            jdk.key shouldBe "jdk-17"
            jdk.path.toString() shouldBe Path(root, "jdk-17.0.1").toString()
        }

        test("returns null on empty shared index aliases") {
            val jdk =
                parseIntellijDocument(
                    """
                    {
                      "shared_index_aliases": [],
                      "packages": [{ "install_folder_name": "jdk-17.0.1" }]
                    }
                    """
                        .trimIndent(),
                    root,
                )

            jdk.shouldBeNull()
        }

        test("returns null on empty packages") {
            val jdk =
                parseIntellijDocument(
                    """
                    {
                      "shared_index_aliases": ["jdk-17"],
                      "packages": []
                    }
                    """
                        .trimIndent(),
                    root,
                )

            jdk.shouldBeNull()
        }

        test("returns null on malformed json") {
            parseIntellijDocument("{ not a json", root).shouldBeNull()
            parseIntellijDocument("", root).shouldBeNull()
        }

        test("ignores unknown keys") {
            val jdk =
                parseIntellijDocument(
                    """
                    {
                      "unknown_top_level": {"a": 1},
                      "shared_index_aliases": ["jdk-21", "jdk-21-extra"],
                      "packages": [
                        {"install_folder_name": "jdk-21.0.1", "unknown_package_key": true}
                      ]
                    }
                    """
                        .trimIndent(),
                    root,
                )

            jdk.shouldNotBeNull()
            jdk.key shouldBe "jdk-21"
            jdk.path.toString() shouldBe Path(root, "jdk-21.0.1").toString()
        }
    })
