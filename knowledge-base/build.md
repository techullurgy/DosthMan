# Build: loading only part of the project

`settings.gradle.kts` registers every module (`core`, `shared`, `androidApp`, `androidUiTest`, `desktopApp`, `iosApp`).
A personal, gitignored `settings.local.properties` next to it chooses which of them Gradle loads, so a build for one
target only configures what it needs. Without that file every module is included (fresh clones and the Android CI job).

```sh
cp settings.local.properties.example settings.local.properties   # then edit `modules`
```

```properties
# settings.local.properties
modules=desktopApp
```

Only the listed modules are included, **plus every module they depend on**. Dependencies are read from each module's
`build.gradle.kts`: `project(":name")` references and `targetProjectPath = ":app:name"` (the UI-test module).
Separate names with commas and/or spaces; `#` comments go on their own line.

| `modules=` | Loaded |
|---|---|
| `desktopApp` | desktopApp, shared, core |
| `iosApp` | iosApp, shared, core |
| `androidApp` | androidApp, shared, core |
| `androidUiTest` | androidUiTest, androidApp, shared, core |

A partial build prints `DosthMan settings: settings.local.properties modules -> N of 6 modules`. After editing the file,
run a Gradle sync in the IDE; on the command line the next `./gradlew` picks it up by itself.

## Errors

| Message | Cause |
|---|---|
| `settings.local.properties: unknown modules …` | A name is not registered (names are listed in the message) |
| `settings.local.properties: unknown keys …` | Only the `modules` key exists |
| `… depends on :x, which is not registered` | A build script references a module missing from `allModules` |
| `Cannot locate tasks that match ':app:x:…' as project 'x' not found` | That module isn't loaded: add it to `modules` or delete the file |

## CI

- `builds.yml` (Android + desktop job) and `previews.yml` load everything (no local file).
- `ui-tests.yml` writes `modules=androidUiTest`; the iOS jobs (`builds.yml`, `release-assets.yml`) write `modules=iosApp`;
  the desktop installer jobs (`release-assets.yml`) write `modules=desktopApp`.
- `shared` and `core` have an Android target, so even these partial builds still configure the Android Gradle plugin;
  only `desktopApp` and `iosApp` (and the UI-test module) are left out of the other targets' builds.

## When adding a module

Add it to `allModules` in `settings.gradle.kts` (name → folder) and, if it should appear in a CI job's selection, to that job.
