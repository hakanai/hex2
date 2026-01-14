plugins {
    id("conventions.compose.library")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.binary)

                implementation(compose.foundation)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(compose.material3)
                implementation(compose.material3AdaptiveNavigationSuite)
                implementation(compose.materialIconsExtended)
                implementation(libs.kotlin.reflect)
            }
        }
        jvmMain {
            dependencies {
                implementation(libs.jna)
                implementation(libs.jna.platform)
            }
        }
    }
}

compose.resources {
    packageOfResClass = "garden.ephemeral.hex.viewer.generated.resources"
}
