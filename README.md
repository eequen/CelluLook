# WiFind

**Find where you can actually connect.**

WiFind is an Android app for students to record connectivity tests at campus
locations and use those reports to find spots that work for common study tasks.
Reports are intended to combine real Wi-Fi and cellular observations with
download speed, latency, and purpose-based ratings.

This is a course project for CS 312: Mobile Computing at BatStateU Alangilan.
The project is being built as a small MVP; see [Current implementation](#current-implementation)
for what is and is not working yet.

## What WiFind is aiming to do

- Let a student choose a predefined campus spot and submit a connectivity report.
- Read available Wi-Fi, carrier, network-type, and signal details from the device.
- Optionally measure download speed and latency using a small download.
- Rate connectivity for video class, uploading, downloading, and reading/browsing.
- Show spot results, freshness, and comparisons between Globe, Smart, and DITO.
- Support viewing cached results and queueing reports while offline.
- Work without a user-facing account or sign-in screen, using Firebase Anonymous
  Authentication for report submissions.

These are MVP goals, not a claim that every flow is complete. WiFind does not use
GPS to identify a spot; locations are to come from a predefined campus list and
Wi-Fi access point matching.

## Current implementation

The repository is an early prototype. It currently contains:

- A Kotlin Android application with a Jetpack Compose navigation shell and
  shared theme/components.
- Data models for spots, carriers, network types, and connectivity reports.
- Device reader classes for Wi-Fi and cellular information, plus a connectivity
  monitor and an OkHttp speed-test runner.
- Firebase Authentication and Firestore data-source classes. Firestore local
  persistence is enabled in the application.
- Room entities/DAO for a queued-report store and a WorkManager worker class.
- Focused JVM tests for carrier comparison and freshness formatting.

Important unfinished work:

- The Home and Reports tabs are empty; the Spots screen has no connected spot
  data, and Compare is still a placeholder.
- The report screen is a stub and does not yet collect device readings or save a
  complete report from the UI.
- Offline queue and sync pieces are scaffolding: the worker does not upload
  queued reports yet. Do not rely on offline report synchronization as a working
  end-to-end feature.
- Spot matching against real campus Wi-Fi access point identifiers and the
  approved campus spot list still need to be completed.
- The current `SeedSpots` entries are prototype data, not a verified campus
  location list. Confirm and replace them with the team's real spots before a
  demo or release.

## Technology

- **Platform:** Android; minimum SDK 26, target SDK 36
- **Language/UI:** Kotlin, Jetpack Compose, Material 3
- **Device/network APIs:** `WifiManager`, `TelephonyManager`,
  `ConnectivityManager`
- **Network test:** OkHttp
- **Backend:** Firebase Firestore and Firebase Anonymous Authentication
- **Local storage/background work:** Room and WorkManager
- **Build:** Gradle wrapper, Android Gradle Plugin, Kotlin, and KSP

Keep the Android/Kotlin/Compose/Firebase stack and MVP scope unchanged unless
the team agrees otherwise. Ask before adding a library or backend service.

## Project layout

```text
app/
  src/
    main/
      java/com/wifind/app/
        data/
          local/       Room database, queued reports, prototype spots
          model/       Spot and connectivity report models
          remote/      Firebase Auth and Firestore data sources
          repository/  Report submission and carrier comparison logic
          worker/      WorkManager report-sync worker (incomplete)
        device/        Wi-Fi, cellular, connectivity, and speed-test readers
        ui/
          components/  Shared Compose components
          navigation/  App routes and navigation graph
          screens/     Home, spots, compare, report, and settings screens
          theme/       Colors, dimensions, typography, and theme
          viewmodel/   UI state holders
        util/          Permissions, constants, and freshness formatting
    test/              JVM unit tests
    androidTest/       Instrumented Android tests
```

## Getting started

### Requirements

- Android Studio with Android SDK Platform 36 and the Android SDK Build-Tools
  required by the project.
- JDK 17 or newer.
- A Firebase project configured for the Android application ID
  `com.wifind.app`.
- A physical Android phone is recommended for connectivity testing. Emulators
  do not provide representative campus Wi-Fi or cellular signal readings.

### Configure Firebase

1. Register an Android app with application ID `com.wifind.app` in Firebase.
2. Download its `google-services.json` and place it at
   `app/google-services.json`.
3. In Firebase, enable **Anonymous** sign-in and create/enable **Cloud Firestore**.
4. Configure Firestore Security Rules before using shared data. Rules should
   require authentication and validate report fields; do not use open/test-mode
   rules for a release.

The Google Services Gradle plugin requires this configuration file, so a build
will fail at `processDebugGoogleServices` if it is missing. The file is ignored
by Git; do not commit it, API keys, or signing credentials.

### Build and test

From the repository root in PowerShell:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat test
.\gradlew.bat lint
```

Or run the JVM tests and Android lint together:

```powershell
.\gradlew.bat test lint
```

To install on a connected device with USB debugging enabled:

```powershell
.\gradlew.bat installDebug
```

Instrumented tests require a connected Android device or emulator:

```powershell
.\gradlew.bat connectedAndroidTest
```

If PowerShell cannot find Java, configure `JAVA_HOME` to point to a compatible
JDK (Android Studio's bundled runtime can be used).

## Permissions and device behavior

The app declares these permissions:

- `INTERNET`
- `ACCESS_NETWORK_STATE`
- `ACCESS_WIFI_STATE`
- `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION`
- `READ_PHONE_STATE`

Android requires location permission (and, on supported versions, location
services) to expose Wi-Fi identifiers. Cellular details can also be unavailable
depending on the device, SIM configuration, OS version, or permission state.
The intended behavior is to explain runtime permission requests, handle denial
without crashing, and provide manual input when signal or carrier information
cannot be read. Validate this behavior on physical devices and target Android
versions.

Wi-Fi SSID/BSSID values are sensitive network identifiers. Use them only for
the intended campus spot matching, avoid logging them, and do not collect
personal information. WiFind is not intended to collect names, email addresses,
phone numbers, or persistent device identifiers.

## Data overview

The current model and Firestore data source use two collections:

- `spots/{spotId}` — predefined campus locations.
- `reports/{reportId}` — reports associated with a `spotId`.

The report model includes an anonymous Firebase UID, Wi-Fi and cellular
snapshots, optional download/latency measurements, four purpose ratings, an
optional comment, and report timestamps. The exact deployed schema and Security
Rules should be kept in sync with the model before enabling shared submissions.

Firestore persistence is enabled for local reads. The separate Room queue and
WorkManager upload path are not yet complete; Firestore caching alone does not
mean unsent reports are reliably synchronized.

## Development notes

- Use real device data in the app; never ship hard-coded or fabricated signal
  values. Fakes belong only in unit tests.
- Keep campus locations predefined; do not add GPS-based spot selection.
- Preserve anonymous-only use. Do not add account screens or personal-data
  collection.
- Keep user-visible strings in Android resources and follow Kotlin/Compose
  conventions already used in the project.
- Run `.\gradlew.bat test lint` after code changes. Use a physical device for
  checks involving Wi-Fi, cellular readings, permissions, or connectivity.

## Scope boundaries

Bluetooth beacons, Walk Test mode, trust/outlier scoring, heatmaps, contributor
points/badges, a school IT dashboard, named user accounts, and iOS/web apps are
outside the MVP and are future work only.
