plugins {
    id("conventions.kotlin.library")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.kotest.property)
            }
        }
        jvmMain {
            dependencies {
                implementation(libs.junit.platform.commons)
            }
        }
    }
}

java.more {
    addModules.add("jdk.incubator.vector")
}
