plugins {
    alias(libs.plugins.android.test)
}

android {
    namespace = "com.techullurgy.dosthman.uitest"
    compileSdk {
        version = release(libs.versions.android.compile.sdk.get().substringBefore(".").toInt()) {
            minorApiLevel = libs.versions.android.compile.sdk.get().substringAfter(".").toInt()
        }
    }

    defaultConfig {
        minSdk = libs.versions.android.min.sdk.get().toInt()
        targetSdk = libs.versions.android.compile.sdk.get().substringBefore(".").toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // The app under test; AGP installs its debug APK next to this test APK.
    targetProjectPath = ":app:androidApp"

    sourceSets["main"].kotlin.directories.add("src")

    testOptions {
        animationsDisabled = true
    }
}

dependencies {
    implementation(libs.androidx.test.uiautomator)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.runner)
}
