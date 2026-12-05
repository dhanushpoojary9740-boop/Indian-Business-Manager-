# Bharat Vyapar Pro — Indian Business Manager Simulation

**Bharat Vyapar Pro** is a realistic Indian business management and accounting simulation game built with HTML5, CSS3, Vanilla JavaScript, and Capacitor for Android.

## Automatic Signed APK Updates (No Uninstall Required)

This repository is configured with `.github/workflows/build-apk.yml` using your GitHub Actions signing secrets:
- `MAFIA_KEYSTORE_BASE64`
- `MAFIA_KEYSTORE_PASSWORD`
- `MAFIA_KEY_ALIAS`
- `MAFIA_KEY_PASSWORD`

Every push to `main` (or manual trigger in **Actions → Build Signed Android APK**):
1. Packages `index.html`, `css/style.css`, and `js/` into an Android app (`com.dhanush.bharatvyaparpro`).
2. Automatically increments `versionCode` using `github.run_number`.
3. Signs the release APK with your keystore so you can install updates directly over your existing app without losing your `localStorage` save progress.
4. Publishes the downloadable `.apk` in **Actions Artifacts** and **Releases**.
