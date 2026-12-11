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
            // Modules the jlink runtime image needs beyond the defaults (Ktor, SQLite, Swing, logging).
            modules(
                "java.instrument", "java.management", "java.naming", "java.net.http",
                "java.sql", "jdk.unsupported", "jdk.crypto.ec", "jdk.management",
            )
            linux { iconFile.set(project.file("resources/icon.png")) }
        }
    }
}
