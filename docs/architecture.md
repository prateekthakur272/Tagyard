# Architecture

One Gradle module (`:app`), clean architecture by package. `ArchitectureTest` fails the build if the
dependency direction is broken.

Root package: `io.github.prateekthakur272.tagyard`

| Package | Contents |
|---|---|
| `domain/model` | `App`, `Developer`, `InstallRecord`, `Settings` |
| `domain/rules` | `Version`, `ApkSelector`, `StatusResolver` |
| `domain/usecase` | Listings, search, install, update check |
| `domain/repository`, `domain/service` | Interfaces the outer layers implement |
| `data` | Retrofit + kotlinx.serialization, mapper, catalog cache, APK download, stores |
| `service` | PackageManager, PackageInstaller, file export, notifications, `UpdateCheckWorker` |
| `app` | Theme, type-safe routes, collapsing header, floating tab bar |
| `ui` | Compose screens, view models, shared components |
| `di` | Hilt modules |

## Rules

- `domain` imports nothing from Android, Retrofit, OkHttp or the other layers (`javax.inject` is allowed).
- `data` and `service` don't import each other, `ui` or `app`.
- `ui` imports neither `app` nor `data`.

## Data flow

The catalog is read from the marketplace's Supabase REST API, mapped to domain models and cached in
`files/catalog.json`. Listings combine that catalog with what is installed on the device.

## Install flow

`InstallAppUseCase` → `AppInstaller` downloads into the private cache, checks the package name, writes a
`PackageInstaller` session and commits it. `InstallStatusReceiver` reports the result, and an
`InstallRecord` remembers which release was installed.
