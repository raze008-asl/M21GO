# M21 GO — Stage 1 Foundation

Native Android app starter using Kotlin and Jetpack Compose.

## Build APK with GitHub Actions (no Android Studio needed)

1. Create a GitHub repository, for example `M21GO`.
2. Upload the **contents** of this project folder to the repository root (not the ZIP file itself).
3. Use `main` as the default branch.
4. Open the repository's **Actions** tab.
5. Select **Build M21 GO APK** and press **Run workflow**. A push to `main` also starts a build automatically.
6. Wait for the workflow to finish successfully (green check).
7. Open that workflow run and find **Artifacts**.
8. Download `M21GO-debug-apk`, extract the downloaded artifact ZIP, then install `app-debug.apk` on the phone.

## Build environment
- Android Gradle Plugin 8.13.2
- Gradle 8.13
- JDK 17
- Android SDK Platform 36 / Build Tools 36.0.0
- Minimum Android API 29; intended to run on Android 12 / API 31

## Current capabilities
- Dark gaming dashboard.
- Total and available RAM snapshot.
- Battery percentage and battery temperature.
- Android thermal severity status.
- Launch intent for PUBG Mobile global package `com.tencent.ig`.

## Important limitations
- This is a debug APK, not a Play Store release.
- It does not overclock CPU/GPU, change governors, disable thermal protection, or modify PUBG files.
- Battery temperature is not CPU/GPU temperature.
- Android thermal status is a severity level, not an exact chip temperature.
- FPS measurement is not implemented in this foundation build.
- PUBG regional packages may differ from `com.tencent.ig`.
