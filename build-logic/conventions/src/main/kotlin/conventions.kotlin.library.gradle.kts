import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

/**
 * Convention plugin that applies common config for Kotlin libraries.
 * Extends: `conventions.kotlin.common`
 */
plugins {
    id("conventions.kotlin.common")
}
