import java.util.Properties

rootProject.name = "build-logic"

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    // Plugin management repos from the main project are the build logic's
    // dependency resolution management dependencies.
    @Suppress("UnstableApiUsage")
    repositories {
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
        google()
        gradlePluginPortal()
        mavenCentral()
    }

    versionCatalogs {
        register("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

val props = file("../gradle.properties").inputStream().use {
     Properties().apply { load(it) }
}
for (name in props.stringPropertyNames()) {
    if (!settings.ext.has(name)) {
        settings.ext.set(name, props.getProperty(name))
    }
}

include(":conventions")
