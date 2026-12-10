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
    // The test APK is installed next to the app and shares its classpath at runtime. Libraries that the
    // test dependencies pull in at older versions (lifecycle 2.3.1, coroutines 1.8, annotation 1.8) would
    // shadow the app's newer ones and crash the app process on startup, so align them with the app.
    implementation(libs.androidx.lifecycle.common)
    implementation(libs.androidx.annotation)
    implementation(libs.kotlinx.coroutines.core)

    implementation(libs.androidx.test.uiautomator)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.runner)
}
