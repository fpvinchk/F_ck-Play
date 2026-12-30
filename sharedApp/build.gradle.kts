plugins {
    kotlin("multiplatform")
    application
}

kotlin {
    androidTarget {
        publishLibraryVariants("release")
    }
    jvm("desktop")
    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(project(":ui"))
                implementation(project(":network"))
                implementation(project(":common"))
            }
        }
        val desktopMain by getting {
            dependencies {
                implementation("org.jetbrains.compose.desktop:desktop:1.7.3")
            }
        }
        val desktopTest by getting
    }
}

application {
    mainClass.set("dev.fckplay.MainKt")
}