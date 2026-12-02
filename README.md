# M21 GO — Stage 2

Android gaming companion for the Samsung Galaxy M21 (Android 12), built with Kotlin and Jetpack Compose.

## Stage 2 features
- PUBG MOBILE FLASH launcher (`com.tencent.igfit`).
- Draggable floating HUD bubble with compact and expanded states.
- Show/hide controls in the dashboard and in the expanded HUD.
- RAM, battery temperature, thermal severity and display refresh-rate readouts.
- Quick Optimize Check with honest, safe recommendations.
- No root, no PUBG file modification, no CPU/GPU overclocking, and no disabling thermal safeguards.

## FPS measurement note
The HUD displays `FPS --` until an actual frame-data provider is connected. The display refresh rate is shown separately in Hz and is not presented as game FPS. Accurate cross-app FPS monitoring on a non-root device needs a privileged bridge such as Shizuku/ADB and device-specific validation; that integration is not included in this Stage 2 build.

## Build
GitHub Actions builds the APK on its hosted runner. No Android Studio, Android SDK or Gradle installation is required on the developer's PC.

Workflow: `.github/workflows/android-build.yml`
Artifact: `M21GO-stage2-debug-apk`
