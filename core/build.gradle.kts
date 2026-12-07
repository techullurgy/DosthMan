plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
    kotlin("plugin.serialization")
    id("com.google.devtools.ksp")
}

kotlin {
    compilerOptions {
        // Language feature the Kotlin Toolchain (Kotlin 2.5) already accepts.
        freeCompilerArgs.add("-Xexplicit-backing-fields")
    }
    android {
        namespace = "com.techullurgy.dosthman.core"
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
                implementation(libs.koin.core)
                implementation(libs.koin.annotations)
                implementation(libs.androidx.room3.runtime)
                implementation(libs.androidx.sqlite.bundled)
                implementation(libs.androidx.appstate.transform)
                implementation("io.ktor:ktor-client-core:3.6.1")
                implementation("io.ktor:ktor-client-cio:3.6.1")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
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
