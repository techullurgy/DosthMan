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

// Modules, as name -> folder. The Gradle path is the folder with ":" separators, e.g. androidApp is :app:androidApp.
val allModules = mapOf(
    "core" to "core",
    "shared" to "shared",
    "androidApp" to "app/androidApp",
    "androidUiTest" to "app/androidUiTest",
    "desktopApp" to "app/desktopApp",
    "iosApp" to "app/iosApp",
)

// ---------------------------------------------------------------------------------------------------------------------
// Module selection (see knowledge-base/build.md)
//
// An optional, gitignored settings.local.properties at the repo root can narrow the build:
//   modules=desktopApp      -> only these modules plus every module they depend on, so a build for one target
//                              configures only what it needs. Without the file every module is included.
// Dependencies are read from each module's build.gradle.kts: `project(":name")` (also `:app:name`) and
// `targetProjectPath = ":app:name"` (com.android.test modules).
// ---------------------------------------------------------------------------------------------------------------------

fun readRootFile(name: String): String? =
    providers.fileContents(layout.rootDirectory.file(name)).asText.orNull

fun splitModuleList(value: String): List<String> =
    value.split(',', ' ', '\t').map { it.trim().removeSurrounding("\"").removeSurrounding("'") }.filter { it.isNotEmpty() }

fun readRequestedModules(): List<String> {
    val text = readRootFile("settings.local.properties") ?: return emptyList()
    val props = java.util.Properties().apply { load(java.io.StringReader(text)) }
    val unknown = props.stringPropertyNames() - setOf("modules")
    require(unknown.isEmpty()) { "settings.local.properties: unknown keys $unknown (allowed: modules)" }
    return props.getProperty("modules")?.let(::splitModuleList).orEmpty()
}

val pathByName = allModules.mapValues { (_, dir) -> ":" + dir.replace('/', ':') }
val nameByPath = pathByName.entries.associate { (name, path) -> path to name }
val projectPathRef = Regex("""(?:project\(\s*|targetProjectPath\s*=\s*)"\s*(:[^"]+?)\s*"""")

fun projectDependencies(module: String): Set<String> {
    val script = readRootFile("${allModules.getValue(module)}/build.gradle.kts") ?: return emptySet()
    return projectPathRef.findAll(script).map { match ->
        val path = match.groupValues[1]
        // A plain `:name` may also be written without its folder prefix: resolve by name as a fallback.
        nameByPath[path] ?: allModules.keys.firstOrNull { ":$it" == path }
            ?: error("$module depends on $path, which is not registered in settings.gradle.kts")
    }.toSet()
}

fun withDependencies(requested: List<String>): Set<String> {
    val unknown = requested.filter { it !in allModules }
    require(unknown.isEmpty()) {
        "settings.local.properties: unknown modules ${unknown.joinToString()} (known: ${allModules.keys.joinToString()})"
    }
    val selected = linkedSetOf<String>()
    val queue = ArrayDeque(requested)
    while (queue.isNotEmpty()) {
        val module = queue.removeFirst()
        if (selected.add(module)) queue += projectDependencies(module) - selected
    }
    return selected
}

val requestedModules = readRequestedModules()
val selectedNames: Set<String> =
    if (requestedModules.isEmpty()) allModules.keys else withDependencies(requestedModules)

if (selectedNames.size < allModules.size) {
    logger.lifecycle("DosthMan settings: settings.local.properties modules -> ${selectedNames.size} of ${allModules.size} modules")
}

allModules.filterKeys { it in selectedNames }.forEach { (name, _) ->
    include(pathByName.getValue(name))
}
