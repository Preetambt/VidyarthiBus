# Vidyarthi-Bus

Kotlin Android MVP for the Vidyarthi-Bus rural college transport alert app described in `Vidyarthi.md`.

## Implemented

- Route selection with search and favorites
- Real-time crowd meter UI with Empty, Seats available, Standing room, and Full states
- Location-validated crowd reporting with a 500m route corridor check
- 15 minute freshness handling and cached last-known crowd status
- Firebase Realtime Database and Anonymous Auth integration points
- Offline/sample-data fallback before Firebase is configured
- Tappable shared auto contact rows
- Local cache clearing

## Open In Android Studio

1. Open this folder: `C:\Users\preet\OneDrive\Desktop\project`
2. Install JDK 17 and Android SDK if Android Studio prompts for them.
3. Sync Gradle.
4. Add your Firebase `google-services.json` to `app/`.
5. Uncomment `id("com.google.gms.google-services")` in `app/build.gradle.kts`.
6. Enable Anonymous Auth and Realtime Database in Firebase.
7. Import `firebase/routes.json` and publish `firebase/database.rules.json`.

## Build

```powershell
.\gradlew.bat assembleDebug
```

This workspace currently does not include a Gradle wrapper jar, and this machine shell did not expose `java`, `gradle`, `ANDROID_HOME`, or `ANDROID_SDK_ROOT`. Android Studio can create/use the wrapper during sync once the Android toolchain is installed.

## Production Notes

The client validates route proximity before reporting, but production abuse prevention should also move report aggregation and cooldown enforcement into Firebase Cloud Functions. The included rules are suitable for a pilot, not a fully hardened public launch.
