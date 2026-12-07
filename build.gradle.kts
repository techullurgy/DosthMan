// Root Gradle build for CI preview rendering. Plugin versions are declared once here.
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("com.android.kotlin.multiplatform.library") version "9.5.3" apply false
    kotlin("multiplatform") version "2.3.20" apply false
    kotlin("plugin.serialization") version "2.3.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.20" apply false
    id("org.jetbrains.compose") version "1.13.0" apply false
    id("com.google.devtools.ksp") version "2.3.12" apply false
}

// Keep Compose artifacts on the versions the Kotlin Toolchain resolves for this project.
allprojects {
    configurations.all {
        resolutionStrategy.eachDependency {
            // Mirror the versions the Kotlin Toolchain resolves for this project.
            if (requested.group == "androidx.compose.runtime") {
                useVersion("1.14.0-alpha01")
            } else if (requested.group == "androidx.compose.material3") {
                useVersion("1.5.0-alpha22")
            } else if (requested.group.startsWith("androidx.compose") && !requested.group.contains("adaptive")) {
                useVersion("1.12.1")
            }
        }
    }
}
