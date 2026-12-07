plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

kotlin {
    compilerOptions {
        // Language feature the Kotlin Toolchain (Kotlin 2.5) already accepts.
        freeCompilerArgs.add("-Xexplicit-backing-fields")
    }
    android {
        namespace = "com.techullurgy.dosthman.core"
        compileSdk {
            version = release(libs.versions.android.compile.sdk.get().substringBefore(".").toInt()) { minorApiLevel = libs.versions.android.compile.sdk.get().substringAfter(".").toInt() }
        }
        minSdk = libs.versions.android.min.sdk.get().toInt()
    }
    jvm()

    sourceSets {
        commonMain {
            kotlin.srcDir("src")
            dependencies {
                implementation(libs.koin.core)
                implementation(libs.koin.annotations)
                implementation(libs.androidx.room3.runtime)
                implementation(libs.androidx.sqlite.bundled)
                implementation(libs.androidx.appstate.transform)
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.cio)
                implementation(libs.kotlinx.serialization.json)
            }
        }
        androidMain {
            kotlin.srcDir("src@android")
        }
        jvmMain {
            kotlin.srcDir("src@jvm")
        }
    }
}

dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
    add("kspJvm", libs.androidx.room3.compiler)
}
