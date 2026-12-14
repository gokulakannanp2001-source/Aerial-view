# Skydrift — Android TV Aerial Screensaver

**Skydrift** is an Android TV screensaver app that streams Apple Aerial view videos directly from Apple's public Aerials catalog (`sylvan.apple.com` / `phobos.apple.com`) with ambient clock, date, timed location captions, and OLED burn-in drift.

## Features

- **Android TV Native UX**: Leanback launcher banner (`320×180`), landscape-only layout, left navigation rail, and D-pad focus highlights.
- **Live Apple Aerial Catalog**: Parses Apple's v2 `entries.json`, legacy array `entries.json`, and `resources.tar` archive.
- **Fullscreen Ambient Screensaver**: Media3 ExoPlayer with auto-hiding controls, remote keys (`◀`/`▶` skip, `OK` play/pause, `▲`/`▼` toggle overlay, `Back` exit).
- **System Screensaver (`DreamService`)**: Select **Skydrift Aerials** in Android TV **Settings → Device Preferences → Screen saver**.
- **Preferences & Favorites**: Saved locally using Jetpack DataStore.

## Build APK Automatically on GitHub

1. Push this project to a GitHub repository:
   ```bash
   git init
   git add .
   git commit -m "Initial commit: Skydrift Android TV"
   git branch -M main
   git remote add origin https://github.com/<your-username>/<your-repo>.git
   git push -u origin main
   ```
2. Open your repository on GitHub and click the **Actions** tab.
3. Wait for **Build Android TV APK** to finish (green checkmark).
4. Open the run and download **`skydrift-tv-debug-apk`** from **Artifacts**.
5. Transfer and install the APK on your Android TV (or push a tag like `v1.0.0` to auto-create a GitHub Release with the APK attached).

### Optional: Signed Release APK

To also build a signed release APK in GitHub Actions, add these **Repository Secrets** (**Settings → Secrets and variables → Actions**):

- `RELEASE_KEYSTORE_BASE64`: Base64-encoded `.jks` keystore file (key alias must be `upload`)
- `RELEASE_STORE_PASSWORD`: Keystore password
- `RELEASE_KEY_PASSWORD`: Key password
