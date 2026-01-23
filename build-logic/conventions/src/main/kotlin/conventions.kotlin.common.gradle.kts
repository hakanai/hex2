
import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

/**
 * Convention plugin that applies common config for Kotlin modules.
 * Extends: `conventions.base`
 */
plugins {
    id("conventions.base")

    id("org.jetbrains.kotlin.multiplatform")
    id("io.kotest")
    id("com.google.devtools.ksp")
}

val libs = the<LibrariesForLibs>()

configure<KotlinMultiplatformExtension> {
    compilerOptions {
        apiVersion = KotlinVersion.KOTLIN_2_2
        languageVersion = KotlinVersion.KOTLIN_2_2
        verbose = true
        extraWarnings = true
        freeCompilerArgs.add(
            "-Xexpect-actual-classes",
        )
    }

    jvm()

    jvmToolchain {
        languageVersion = JavaLanguageVersion.of(25)
        @Suppress("UnstableApiUsage")
        vendor = JvmVendorSpec.JETBRAINS
    }

    sourceSets {
        commonTest {
            dependencies {
                if (project.path != ":test-util") {
                    implementation(project(":test-util"))
                }

                implementation(libs.kotest.framework.engine)
                implementation(libs.kotest.assertions.core)
                implementation(libs.kotest.property)
            }
        }
        jvmTest {
            dependencies {
                implementation(libs.kotest.runner.junit5)
            }
        }
    }
}

// XXX: Maybe this task isn't actually loaded by default either. Is it from `java-base` also?
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        showExceptions = true
        showStandardStreams = true
        events = setOf(TestLogEvent.FAILED, TestLogEvent.PASSED)
        exceptionFormat = TestExceptionFormat.FULL
    }
}

// Lazy application of plugin means projects which don't use Java don't have to load it
project.plugins.withId("java-base") {
    apply(plugin = "conventions.java-base")
}
