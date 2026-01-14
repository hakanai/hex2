plugins {
    `kotlin-dsl`
}

kotlin {
    jvmToolchain {
        // JDK 21 for build-logic because that `kotlin-dsl` pulls in an older
        // Kotlin and then complains about lack of compatibility with JDK 25.
        // Any value from 21 to 24 works (and probably some earlier ones too.)
        // I picked 21 because it allowed keeping the same vendor for both.
        languageVersion = JavaLanguageVersion.of(21)
        @Suppress("UnstableApiUsage")
        vendor = JvmVendorSpec.JETBRAINS
    }
}

dependencies {
    // Workaround to let convention plugins use `libs`:
    // https://github.com/gradle/gradle/issues/15383
    // The original example had `.superclass` in the chain too, but it seemed to be the same location.
    implementation(files(libs::class.java.protectionDomain.codeSource.location))

    // Generate a module dependency string from a plugin dependency.
    // I can't believe Gradle doesn't just have a function for this.
    fun dependencyFor(pluginProvider: Provider<PluginDependency>): Provider<String> {
        return pluginProvider.map {  "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }
    }

    implementation(dependencyFor(libs.plugins.kotlin.multiplatform))
    implementation(dependencyFor(libs.plugins.compose.multiplatform))
    implementation(dependencyFor(libs.plugins.compose.compiler))
    implementation(dependencyFor(libs.plugins.kotest))
    implementation(dependencyFor(libs.plugins.ksp))
}

tasks.validatePlugins {
    enableStricterValidation = true
    failOnWarning = true
}
