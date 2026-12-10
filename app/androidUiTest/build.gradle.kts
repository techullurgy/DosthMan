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

    // The test APK instruments itself and runs in its own process, next to the installed app. UiAutomator
    // drives the app from outside, so the tests may clear its data or restart it (that would kill them if
    // they ran inside the app's process, which is the default for a com.android.test module).
    experimentalProperties["android.experimental.self-instrumenting"] = true

    sourceSets["main"].manifest.srcFile("src/AndroidManifest.xml")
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
