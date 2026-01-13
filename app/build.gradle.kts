
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("conventions.compose.application")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.lib)
                implementation(compose.foundation)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(compose.material3)
                implementation(compose.material3AdaptiveNavigationSuite)
                implementation(compose.materialIconsExtended)
                implementation(libs.jna)
            }
        }
        commonTest {
            dependencies {
                // implementation(compose.uiTest)
                implementation(libs.kotest.framework.engine)
                implementation(libs.kotest.assertions.core)
            }
        }
        jvmMain {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.jewel.int.ui.standalone)
                implementation(libs.jewel.int.ui.decorated.window)
            }
        }
        jvmTest {
            dependencies {
                implementation(libs.kotest.runner.junit5)
            }
        }
    }
}

compose.resources {
    packageOfResClass = "garden.ephemeral.hex.generated.resources"
}

compose.desktop {
    application {
        mainClass = "garden.ephemeral.hex.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "hex2"
            packageVersion = "1.0.0"
        }
    }
}
