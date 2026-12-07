// Gradle build used by CI to render Compose previews (see .github/workflows/previews.yml).
// Developers keep using the Kotlin Toolchain (./kotlin); this file only maps the same sources
// into Gradle source sets. Source roots are not renamed.

pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("libs.versions.toml"))
        }
    }
}

rootProject.name = "DosthMan"

include(":core")
include(":shared")
include(":app:androidApp")
