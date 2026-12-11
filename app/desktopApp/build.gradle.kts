import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.hot.reload)
}

sourceSets {
    main {
        kotlin.srcDir("src")
        resources.srcDir("resources")
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.logback.classic)
}

compose.desktop {
    application {
        mainClass = "com.techullurgy.dosthman.MainKt"

        nativeDistributions {
            // Each installer format can only be produced on its own OS (jpackage).
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "DosthMan"
            packageVersion = libs.versions.app.version.get()
            // The runtime image is built with jlink; keep every module so Ktor, Room and Swing just work.
            includeAllModules = true
            linux { iconFile.set(project.file("resources/icon.png")) }
        }
    }
}
