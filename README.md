# Kadir Android source project

Open this directory in Android Studio (Ladybug or newer), using JDK 17 and Android SDK 35. Sync Gradle (8.9 recommended), then Build > Build APK(s), or run `gradle :app:assembleDebug` with Gradle 8.9 installed. APK output: app/build/outputs/apk/debug/app-debug.apk. No Gradle wrapper binary is included; use installed Gradle or generate one with `gradle wrapper --gradle-version 8.9`.

Features: WebView homepage, embedded HTML video fullscreen, direct HTTPS MP4/HLS/DASH/WebM navigation routed to Media3, manual authorized stream URL input, native playback controls, subtitle button, PiP, local native playback history and resume, Google Cast default receiver. Cast: select device via route icon, then tap Cast video. The receiver must be able to fetch the URL independently. History stores URLs locally (clear using History); do not enter confidential or tokenized URLs if persistence is undesirable.

Limitations: This is an uncompiled source starter, not a tested APK. No Android SDK/Gradle was available in the creation environment. Site compatibility is not verified. Embedded players remain in WebView; no extraction of hidden streams, DRM bypass, cookie forwarding or ad bypass. Native player requires an authorized directly accessible URL. PiP and history apply to native playback only. Cast does not mirror WebView or sync remote playback position back. Use only content you have permission to stream. Android 15 edge-to-edge layout and device-specific playback should be checked on hardware.

Test checklist: homepage navigation, direct authorized MP4 and HLS playback, embedded fullscreen/back, PiP, resume after reopening, clear history, Cast discovery and playback on same Wi-Fi, invalid URL handling. 

## Online APK build (GitHub Actions)

1. Extract this ZIP. Create a private GitHub repository named Kadir-Android.
2. Upload the extracted project contents at the repository root (not the ZIP itself). Ensure the hidden `.github/workflows/build-apk.yml` file is included. If mobile upload omits hidden folders, use Add file > Create new file and enter `.github/workflows/build-apk.yml`, then paste the supplied workflow contents.
3. Commit to main or master. The workflow runs automatically. Alternatively, open Actions > Build Kadir APK > Run workflow.
4. Open the successful run and download the Kadir-APK artifact. Extract it and install Kadir.apk on Android.
5. If the build fails, open the failed step and share its log for diagnosis.

The workflow uses Java 17, Gradle 8.9 and Android SDK 35, matching AGP 8.7.3. It produces a debug-signed APK for testing, not a Play Store release. A fresh runner may generate a different debug signing key, so later APKs may require uninstalling the old app (which removes local history). No GitHub secrets are required. The workflow and streaming behavior have not been tested on a hosted runner.
