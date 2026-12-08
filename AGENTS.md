# Instructions for Coding Agents

This project builds with Gradle. Use `./gradlew` from the repository root.

- Build Android: `./gradlew :app:androidApp:assembleDebug`
- Compile desktop: `./gradlew :app:desktopApp:compileKotlin`
- Run JVM tests: `./gradlew :core:jvmTest :shared:jvmTest`
- Build the iOS framework (macOS only): `./gradlew :app:iosApp:linkDebugFrameworkIosSimulatorArm64`

Versions live in `libs.versions.toml`. Change a version there, never in a build script.

## UI Development

Run the desktop app with Compose Hot Reload to see UI changes quickly:
`./gradlew :app:desktopApp:hotRun`. Edits to composables are applied while the app runs.

For AI agent tooling, `./gradlew :app:desktopApp:hotMcpServer` starts the Compose Hot Reload MCP server against
the running app (`./gradlew :app:desktopApp:hotMcpHeadlessArgfile` lists its headless launch options).
