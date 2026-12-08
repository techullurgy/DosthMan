// Root Gradle build. Plugin versions and every library version come from libs.versions.toml.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.compose.hot.reload) apply false
}

// // Keep Compose artifacts on the versions in the catalog (see libs.versions.toml).
// allprojects {
//     configurations.all {
//         resolutionStrategy.eachDependency {
//             if (requested.group == "androidx.compose.runtime") {
//                 useVersion(libs.versions.androidx.compose.runtime.get())
//             } else if (requested.group == "androidx.compose.material3") {
//                 useVersion(libs.versions.androidx.compose.material3.get())
//             } else if (requested.group.startsWith("androidx.compose") && !requested.group.contains("adaptive")) {
//                 useVersion(libs.versions.androidx.compose.other.get())
//             } else if (requested.group == "org.jetbrains.compose.foundation") {
//                 // The JetBrains foundation artifact provides ExperimentalGridApi only up to 1.12.x.
//                 useVersion(libs.versions.androidx.compose.other.get())
//             }
//         }
//     }
// }
