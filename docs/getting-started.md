# Getting started

## Requirements

- A recent Android Studio, or the command line
- JDK 25 for the Gradle daemon (`gradle/gradle-daemon-jvm.properties`)
- Android SDK platform 37; `minSdk` is 24 (Android 7.0)
- A device or emulator

## Configuration

Tagyard reads the marketplace's Supabase project. Copy `tagyard.properties.example` to
`tagyard.properties` (git-ignored) and set:

| Key | Value |
|---|---|
| `SUPABASE_URL` | Project URL |
| `SUPABASE_ANON_KEY` | Anonymous (public) key |

Environment variables with the same names take precedence. Both values are compiled into the APK, so the
tables they reach must allow public **read** access only. Never use a service-role key.

Without them the app builds and starts, but cannot load any apps.

## Build and run

```sh
./gradlew :app:installDebug
./gradlew :app:assembleDebug     # APK in app/build/outputs/apk/debug/
```

## Checks

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

## Making installed apps detectable

Add the application id to each app's `.marketplace/app-info.yaml`:

```yaml
android_package: com.example.app
```

Without it, Tagyard only recognises apps it installed itself. For updates to be offered and to install,
publish each release with a higher version tag, sign it with the same key and never lower `versionCode`.
