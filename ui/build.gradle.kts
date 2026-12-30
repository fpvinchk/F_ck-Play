plugins {
    kotlin("multiplatform")
}

kotlin {
    androidTarget {
        publishLibraryVariants("release")
    }
    jvm("desktop")
    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("androidx.compose.ui:ui:1.7.3")
                implementation("androidx.compose.material3:material3:1.3.0")
                implementation("androidx.compose.foundation:foundation:1.7.3")
                implementation("androidx.compose.runtime:runtime:1.7.3")
                implementation("androidx.activity:activity-compose:1.9.3")
                implementation("androidx.compose.ui:ui-tooling:1.7.3")
            }
        }
        val androidMain by getting
        val desktopMain by getting
    }
}