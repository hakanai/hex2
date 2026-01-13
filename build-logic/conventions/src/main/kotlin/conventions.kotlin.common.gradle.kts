import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

/**
 * Convention plugin that applies common config for Kotlin modules.
 * Extends: `conventions.base`
 */

apply(plugin = "conventions.base")

apply(plugin = "org.jetbrains.kotlin.multiplatform")
apply(plugin = "io.kotest")
apply(plugin = "com.google.devtools.ksp")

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
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        showExceptions = true
        showStandardStreams = true
        events = setOf(TestLogEvent.FAILED, TestLogEvent.PASSED)
        exceptionFormat = TestExceptionFormat.FULL
    }
}
