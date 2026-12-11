import com.diffplug.gradle.spotless.BaseKotlinExtension

plugins {
    kotlin("multiplatform") version "2.5.0"
    kotlin("plugin.serialization") version "2.5.0"
    id("com.google.devtools.ksp") version "2.3.15"
    id("io.kotest") version "6.2.7"
    id("com.diffplug.spotless") version "8.1.0"
}

group = "me.supcheg"

version = providers.gradleProperty("version").orElse("0.1.0").get()

val generatedBuildInfoDir = layout.buildDirectory.dir("generated/buildInfo")

val generateBuildInfo by
    tasks.registering {
        val appVersion = project.version.toString()
        val outputDir = generatedBuildInfoDir
        inputs.property("version", appVersion)
        outputs.dir(outputDir)
        doLast {
            val file = outputDir.get().file("me/supcheg/selector/BuildInfo.kt").asFile
            file.parentFile.mkdirs()
            file.writeText(
                """
                package me.supcheg.selector

                internal const val VERSION: String = "$appVersion"
                """
                    .trimIndent() + "\n"
            )
        }
    }

repositories { mavenCentral() }

kotlin {
    mingwX64("mingw") {
        binaries {
            executable {
                baseName = "jdk"
                entryPoint = "me.supcheg.selector.main"
            }
        }
        compilations.getByName("main") {
            cinterops.create("win32") { extraOpts("-no-default-libs") }
        }
    }

    sourceSets {
        mingwMain {
            kotlin.srcDir(generateBuildInfo)
            dependencies {
                implementation("com.github.ajalt.clikt:clikt:5.1.0")
                implementation("org.jetbrains.kotlinx:kotlinx-io-core:0.9.3")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
            }
        }
        mingwTest {
            dependencies {
                implementation("io.kotest:kotest-framework-engine:6.2.7")
                implementation("io.kotest:kotest-assertions-core:6.2.7")
                implementation(kotlin("test"))
            }
        }
    }
}

spotless {
    val kotlinConfiguration: BaseKotlinExtension.() -> Unit = {
        target("src/**/*.kt")
        ktfmt().kotlinlangStyle()
    }

    kotlin(kotlinConfiguration)
    kotlinGradle(kotlinConfiguration)
}
