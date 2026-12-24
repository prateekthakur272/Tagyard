# Releasing

## Workflows

| File | Runs on | Does |
|---|---|---|
| `.github/workflows/ci.yml` | Pushes and pull requests to `main`/`master` | Unit tests, lint, debug APK |
| `.github/workflows/release.yml` | Tags `v*`, or manually | Signed APK, R8 mapping, checksums, GitHub release |

## One-time setup

Create a release key and keep it, with its passwords, somewhere safe outside the repository. **If you lose
it, installed copies can never be updated.**

```sh
keytool -genkeypair -v -storetype PKCS12 -keystore tagyard-release.p12 \
  -alias tagyard -keyalg RSA -keysize 4096 -validity 10000
```

Add these under **Settings → Secrets and variables → Actions**:

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | `base64 -i tagyard-release.p12` |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | `tagyard` |
| `KEY_PASSWORD` | Key password (same as the keystore password for PKCS12) |
| `SUPABASE_URL` | Marketplace project URL |
| `SUPABASE_ANON_KEY` | Marketplace anonymous key |

## Cutting a release

1. Raise `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Run `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleRelease`.
3. Commit, then `git tag vX.Y && git push origin vX.Y`. The tag must equal `v` + `versionName`.
4. Install the published APK on a real device and check that the catalog loads and an install works.

Keep each release's `mapping-<tag>.txt` to read crash stack traces.

## Checklist

- [ ] Version raised
- [ ] Open source licenses list matches the dependencies
- [ ] Signed release APK launched and tested on a device
- [ ] Screenshots current (see [screenshots](screenshots/README.md))
