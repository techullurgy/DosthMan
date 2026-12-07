plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

android {
    namespace = "com.techullurgy.dosthman"
    compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }

    defaultConfig {
        applicationId = "com.techullurgy.dosthman"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }

    sourceSets["main"].manifest.srcFile("src/AndroidManifest.xml")
    sourceSets["main"].java.srcDirs("src")
    sourceSets["main"].res.srcDirs("res")
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    implementation(compose.preview)
    debugImplementation(compose.uiTooling)
}
