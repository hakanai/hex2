plugins {
    id("conventions.kotlin.library")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                api(projects.binary)

                api(libs.kotlinx.datetime)
            }
        }
    }
}
