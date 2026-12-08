// iOS app framework. The Xcode project (module.xcodeproj) embeds it through
// `embedAndSignAppleFrameworkForXcode`; it can only be built on macOS.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "KotlinModules"
            isStatic = true
        }
    }

    sourceSets {
        iosMain {
            kotlin.srcDir("src")
            dependencies {
                implementation(project(":shared"))
                implementation(compose.ui)
            }
        }
    }
}
