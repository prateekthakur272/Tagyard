# Tagyard

<img src="branding/tagyard-icon-512.png" width="96" alt="Tagyard icon">

A native Android app for [Marketplace](https://github.com/prateekthakur272/github-marketplace): browse the
apps released on GitHub, install their APKs and keep them up to date. Built with Kotlin, Jetpack Compose
and Material 3.

## Screenshots

| Apps | App page | Description |
|---|---|---|
| <img src="docs/screenshots/apps.png" width="230" alt="Apps"> | <img src="docs/screenshots/app-details.png" width="230" alt="App page"> | <img src="docs/screenshots/description.png" width="230" alt="Description"> |

| Previous versions | Updates | Settings |
|---|---|---|
| <img src="docs/screenshots/versions.png" width="230" alt="Previous versions"> | <img src="docs/screenshots/updates.png" width="230" alt="Updates"> | <img src="docs/screenshots/settings.png" width="230" alt="Settings"> |

| Open source licenses | Dark mode |
|---|---|
| <img src="docs/screenshots/licenses.png" width="230" alt="Open source licenses"> | <img src="docs/screenshots/apps-dark.png" width="230" alt="Apps in dark mode"> |

## Features

- **Apps:** search, sort and filter the catalog.
- **Install and update:** one tap, with progress shown in the button itself.
- **App page:** screenshots, description, release notes, previous versions and project links.
- **Updates:** update one app or all of them, with a notification when a new release appears.
- **Save APK:** keep a copy in `Download/Tagyard` or a folder you choose.

## Getting started

Requirements: a recent Android Studio, **JDK 25** for Gradle and Android SDK **37** (`minSdk` 24).

```sh
cp tagyard.properties.example tagyard.properties   # then fill in the Supabase URL and anon key
./gradlew :app:installDebug
```

## Documentation

| Doc | Contents |
|---|---|
| [User guide](docs/user-guide.md) | Installing, updating, saving APKs and troubleshooting |
| [Getting started](docs/getting-started.md) | Requirements, configuration, building and checks |
| [Architecture](docs/architecture.md) | Layers, packages, data and install flow |
| [Features](docs/features.md) | What each screen does |
| [UI guidelines](docs/UI_GUIDELINES.md) | Design language, colours, shapes, icons |
| [Components](docs/COMPONENTS.md) | Reusable Compose components |
| [Flows](docs/FLOWS.md) | Navigation and install lifecycle |
| [Releasing](docs/releasing.md) | Versioning, signing, GitHub workflows |
| [Contributing](docs/contributing.md) | Conventions and checks |

## Tech stack

Kotlin · Jetpack Compose (Material 3) · Hilt + KSP · Coroutines / Flow · Navigation Compose · Retrofit +
kotlinx.serialization · OkHttp · WorkManager · Coil · Lucide icons.

## License

No license file has been added to the repository yet. Add one before accepting outside contributions or
redistributing. Third-party libraries are listed in the app under **Settings → Open source licenses**.
