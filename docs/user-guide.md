# Tagyard — User guide

## Install Tagyard

Download the latest `tagyard-vX.Y.apk` from the repository's Releases page and open it. Android asks you to
allow installs from the app you opened it with.

## Find an app

Open the **Apps** tab. Tap **Search apps** to open the search screen and search by name, description or tag; sort by **Recent**, **Popular** or **A–Z**; or
tap **Filter** to pick a category. Pull down to refresh.

## Install

Tap **Install** in the list or on the app page. The first time, Android asks you to allow Tagyard to
install unknown apps. The button fills as the download progresses; on the app page, tap it to cancel.
Android then asks you to confirm the install.

<img src="screenshots/apps.png" width="230" alt="Apps tab"> <img src="screenshots/app-details.png" width="230" alt="App page">

## Update

The **Updates** tab lists apps with a newer release. Tap **Update** or **Update all**.

<img src="screenshots/updates.png" width="230" alt="Updates tab">

## Older versions

On an app page open **Previous versions**. Older builds can only be installed when the app is not already
installed, because Android refuses downgrades. Uninstall first; this deletes the app's data.

<img src="screenshots/versions.png" width="230" alt="Previous versions screen">

## Save an APK

Tap the download segment beside **Install**, **Update** or **Open**. Files are saved as `<repo>-<tag>.apk`
in `Download/Tagyard`. In **Settings** you can change the folder, or keep a copy of everything you install.
No storage permission is needed.

<img src="screenshots/settings.png" width="230" alt="Settings tab">

## Notifications

Tagyard checks for new releases about every six hours. Android may delay this to save battery. Turn it off
in **Settings**.

## Troubleshooting

| Message or problem | What to do |
|---|---|
| Signed with a different key | Uninstall the installed copy (its data is lost), then install again |
| Not available for this device | No APK in the releases matches your processor |
| Download failed | Check the connection and retry. Downloads stop if the system closes Tagyard |
| An installed app shows **Install** | Its listing has no `android_package` and Tagyard didn't install it |
| No update notifications | Allow notifications for Tagyard and check the Settings switch |
