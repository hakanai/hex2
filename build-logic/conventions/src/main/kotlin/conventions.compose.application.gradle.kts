/**
 * Convention plugin that applies common config for Compose applications.
 * Extends: `conventions.compose.common`
 */
plugins {
    id("conventions.compose.library")
}

tasks.withType<JavaExec>().configureEach {
    // This crept in with the original project template but I'm still not
    // 100% sure what it sets.
    systemProperty("compose.application.configure.swing.globals", "true")
}
