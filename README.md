# Skydrift — Android TV USB Video Screensaver

**Skydrift** is an offline Android TV screensaver app that plays videos directly from a connected USB flash drive or external hard drive—with zero internet usage and zero storage copying.

## Features

- **USB Drive Playback (No Copying)**: Select any folder or individual video files (`.mp4`, `.mov`, `.mkv`, `.webm`, `.m4v`, `.avi`, `.ts`) from your USB drive using Android's Storage Access Framework.
- **Android TV Native UX**: Leanback launcher banner (`320×180`), landscape-only layout, left navigation rail, single-stop D-pad cards (`OK` play, `Hold OK` favorite), and dynamic hero spotlight.
- **Fullscreen Ambient Screensaver**: Media3 ExoPlayer with pure black shutter, optional native HDR color mode toggle, auto-hiding controls, remote keys (`◀`/`▶` skip, `OK` play/pause, `▲`/`▼` toggle overlay, `Back` exit).
- **System Screensaver (`DreamService`)**: Select **Skydrift USB Screensaver** in Android TV **Settings → Device Preferences → Screen saver**.
- **Preferences & Favorites**: Saved locally using Jetpack DataStore (only a few KB).

## Build APK Automatically on GitHub

1. Push this project to a GitHub repository:
   ```bash
   git add .
   git commit -m "Switch Skydrift to offline USB video screensaver"
   git push
   ```
2. Open your repository on GitHub and click the **Actions** tab.
3. Wait for **Build Android TV APK** to finish (green checkmark).
4. Open the run and download **`skydrift-tv-debug-apk`** from **Artifacts**.
