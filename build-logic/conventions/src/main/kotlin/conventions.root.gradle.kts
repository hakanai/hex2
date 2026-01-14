/**
 * Convention plugin for projects which just have child projects.
 * Extends: `conventions.base`
 */
plugins {
    id("conventions.base")
}

if (!hasProperty("version")) {
    // Only option for a lazy version at present is to return something that
    // will lazily string to the version.
    version = object {
        val value by lazy { file("version.txt").readText() }
        override fun toString() = value
    }
}

tasks.clean {
    doLast {
        delete(gradle.includedBuilds.map { it.projectDir.resolve("build") })
    }
}
