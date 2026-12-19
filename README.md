# FieldLog

FieldLog is a small Android app for field agents to record shop visits, including when the network is unavailable.

## Core features

- View today's shop visits.
- Record a visit with a shop name, outcome, and optional note.
- Keep visits stored locally so they remain available after the app restarts.
- Show a sync status for each visit and allow pending visits to be retried.
- Use an emulator or simulator; no app store account is needed.

## Built with

- Kotlin
- Jetpack Compose
- Android SharedPreferences for local persistence

## Run the app

### Android Studio

1. Open this project in Android Studio.
2. Wait for Gradle sync to complete.
3. Start an emulator or connect an Android device with USB debugging enabled.
4. Select the `app` run configuration and click **Run**.

### Command line

With an emulator running or an Android device connected, run this from the project root on Windows:

```powershell
.\gradlew.bat installDebug
```

For macOS or Linux, run:

```bash
./gradlew installDebug
```

## Try the offline flow

1. Open FieldLog and log a visit with a shop name, outcome, and note.
2. Confirm it appears in the visits list with its sync status.
3. Close and reopen the app; confirm the visit is still there.
4. Turn off internet access in the emulator/device settings, then log another visit or retry a pending one. It should remain pending.
5. Restore internet access and retry the pending visit; confirm its status updates.

## Tests

Instrumented tests require a running emulator or connected device:

```powershell
.\gradlew.bat connectedAndroidTest
```

## Sync limitation

This take-home version uses a connectivity check and a local status update to demonstrate the offline flow. It does not send visit data to a production server. A production version should mark a visit synced only after the server confirms receipt, and should retry failed uploads in the background.

## What I would improve next

I would add a real sync endpoint and use WorkManager to retry pending visits reliably in the background.

