# M21 GO — Stage 2.1

Android gaming companion for Samsung Galaxy M21 (Android 12), built with Kotlin and Jetpack Compose.

## Stage 2.1 changes
- Fixed the compact floating HUD typography so FPS placeholder is centered both horizontally and vertically in the circle.
- Compact HUD no longer polls RAM/battery/thermal metrics when only the FPS placeholder is visible.
- Expanded HUD refreshes at a lower frequency.
- Dashboard telemetry pauses while the dashboard activity is stopped (for example, while PUBG is foreground).
- RAM panel now reports Android's native low-memory signal and threshold alongside approximate usage.
- Extreme Game Prep clears only M21 GO's own temporary cache and re-checks system memory pressure.
- Added a shortcut to Android App Manager so the user can choose which non-essential apps to stop.
- PUBG MOBILE FLASH launcher remains `com.tencent.igfit`.

## Important limits
- The app does not force-stop other apps, change CPU/GPU clocks, disable thermal protections, or modify PUBG files. Android 14+ restricts third-party apps to killing only their own background processes; Android's guidance also warns that mass-killing cached apps can increase resource use when they restart.
- A high approximate RAM percentage does not automatically mean Android is under memory pressure. `ActivityManager.MemoryInfo.lowMemory` and `threshold` are included to show the system's own signal.
- FPS remains `--` until a validated source for actual game frame rate is integrated. Display refresh rate is not presented as game FPS.

## Build
GitHub Actions builds the APK on its hosted runner. No Android Studio, Android SDK or Gradle installation is required on the developer's PC.

Workflow: `.github/workflows/android-build.yml`
Artifact: `M21GO-stage2-1-debug-apk`
