# Contributing

## Before opening a pull request

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

## Conventions

- Keep `domain/` free of Android; `ArchitectureTest` checks the layers.
- Use Hilt view models and `collectAsStateWithLifecycle()`.
- Follow [UI_GUIDELINES.md](UI_GUIDELINES.md) and reuse [the components](COMPONENTS.md).
- When you add a library, add it to `ui/settings/LicensesScreen.kt`.

## Adding a feature

1. Domain: model, interface, use case.
2. Data or service implementation, bound in `di/`.
3. View model, screen, and a route in `app/navigation/`.
4. Unit tests for domain rules.
5. Update [features.md](features.md) and the screenshots.
