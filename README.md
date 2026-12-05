# Bharat Vyapar Pro — 100% Native Kotlin Android Game

**Bharat Vyapar Pro** is a realistic Indian business management and accounting simulation game built **100% natively in Kotlin & Jetpack Compose** (zero HTML/WebView).

## Tech Stack
- **Language:** Kotlin 2.0
- **UI Framework:** Jetpack Compose + Material 3 Dark Fintech Theme
- **Architecture:** MVVM (`GameViewModel`, `BusinessEngine`, `GameCatalog`, `GameModels`)
- **Offline Save System:** `SharedPreferences` + `kotlinx.serialization` JSON + Base64 Save Code Backup

## Automatic Signed APK Updates (No Uninstall Needed)
Configured with `.github/workflows/build-apk.yml` using your repository secrets:
- `MAFIA_KEYSTORE_BASE64`
- `MAFIA_KEYSTORE_PASSWORD`
- `MAFIA_KEY_ALIAS`
- `MAFIA_KEY_PASSWORD`

Every push to `main` builds `com.dhanush.bharatvyaparpro` with an auto-incremented `versionCode` (`github.run_number`) signed with your keystore so updates install directly over your existing app without losing saved progress.
