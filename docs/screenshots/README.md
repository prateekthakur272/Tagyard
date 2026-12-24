# Screenshots

Real captures of the app, used by the [README](../../README.md) and the [user guide](../user-guide.md).
To refresh one, replace it **under the same file name**.

| File | Screen |
|---|---|
| `apps.png` | Apps tab |
| `app-details.png` | An app page |
| `description.png` | Description screen |
| `versions.png` | Previous versions (pick an app with more than one release) |
| `updates.png` | Updates tab |
| `settings.png` | Settings tab |
| `licenses.png` | Open source licenses |
| `apps-dark.png` | Apps tab in dark mode |

Capture from a phone or phone emulator:

```sh
adb exec-out screencap -p > docs/screenshots/apps.png
```

## Marketplace listing

The marketplace shows the first five files, by name, of `.marketplace/screenshots/`. To publish these
captures, copy them there with ordered names such as `01-apps.png`.
