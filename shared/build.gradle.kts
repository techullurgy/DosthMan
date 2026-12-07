plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
    kotlin("plugin.serialization")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

kotlin {
    compilerOptions {
        // Language feature the Kotlin Toolchain (Kotlin 2.5) already accepts.
        freeCompilerArgs.add("-Xexplicit-backing-fields")
    }
    android {
        namespace = "com.techullurgy.dosthman.shared"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 26
    }
    jvm()

    sourceSets {
        commonMain {
            kotlin.srcDir("src")
            dependencies {
                implementation(project(":core"))
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(compose.components.uiToolingPreview)
                implementation("org.jetbrains.compose.hot-reload:hot-reload-runtime-api:1.2.0")
                implementation(libs.androidx.lifecycle.viewmodel.compose)
                implementation(libs.androidx.lifecycle.runtime.compose)
                implementation(libs.androidx.appstate.transform)
                implementation(libs.compose.material3.adaptive)
                implementation(libs.androidx.navigation3.runtime)
                implementation(libs.jetbrains.navigation3.ui)
                implementation(libs.androidx.lifecycle.viewmodel.navigation3)
                implementation(libs.koin.core)
                implementation(libs.koin.annotations)
                implementation(libs.koin.compose.viewmodel)
            }
        }
        androidMain {
            dependencies {
                implementation(compose.uiTooling)
            }
        }
    }
}

compose.resources {
    packageOfResClass = "com.techullurgy.dosthman.resources"
    publicResClass = true
    customDirectory(
        sourceSetName = "commonMain",
        directoryProvider = provider { layout.projectDirectory.dir("composeResources") },
    )
}
