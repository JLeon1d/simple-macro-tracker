# Simple Macro

A tiny offline Android nutrition journal written in Kotlin with Jetpack Compose.

- Daily calories and protein rings compared with editable reference goals.
- Add calories, protein, carbs and fat individually; leave unknown fields blank.
- Optional entry names, tap an entry to edit or delete, browse earlier days.
- Everything stays on-device in SharedPreferences. No accounts, analytics, internet permission or cloud backup.

## Run

Open this repository in Android Studio, install Android SDK 36 when prompted, and run the `app` configuration on a device or emulator (Android 8.0+). Initial Gradle dependency downloads require internet access; the installed app does not.

From a configured terminal:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is in `app/build/outputs/apk/debug/app-debug.apk`.
