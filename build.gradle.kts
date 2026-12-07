// Root Gradle build. Every version comes from libs.versions.toml, the same file Amper reads,
// so the Gradle and Kotlin Toolchain (Amper) builds resolve the same Kotlin and Compose set.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.ksp) apply false
}

// Keep Compose artifacts on the versions the Kotlin Toolchain resolves for this project.
allprojects {
    configurations.all {
        resolutionStrategy.eachDependency {
            if (requested.group == "androidx.compose.runtime") {
                useVersion(libs.versions.androidx.compose.runtime.get())
            } else if (requested.group == "androidx.compose.material3") {
                useVersion(libs.versions.androidx.compose.material3.get())
            } else if (requested.group.startsWith("androidx.compose") && !requested.group.contains("adaptive")) {
                useVersion(libs.versions.androidx.compose.other.get())
            }
        }
    }
}
