plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

android {
    namespace = "com.techullurgy.dosthman"
    compileSdk {
        version = release(libs.versions.android.compile.sdk.get().substringBefore(".").toInt()) {
            minorApiLevel = libs.versions.android.compile.sdk.get().substringAfter(".").toInt()
        }
    }

    defaultConfig {
        applicationId = "com.techullurgy.dosthman"
        minSdk = libs.versions.android.min.sdk.get().toInt()
        targetSdk = libs.versions.android.compile.sdk.get().substringBefore(".").toInt()
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }

    sourceSets["main"].manifest.srcFile("src/AndroidManifest.xml")
    sourceSets["main"].kotlin.directories.add("src")
    sourceSets["main"].res.srcDirs("res")
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(compose.preview)
    debugImplementation(compose.uiTooling)
}
