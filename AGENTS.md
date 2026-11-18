# AGENTS.md

Guidance for AI coding agents working on **WiFind**.

## Project summary

WiFind (Wireless Information Finder for Internet Networks and Data) is an Android app that lets students record and share real Wi-Fi and cellular connectivity tests for specific campus spots. Other students then see each spot's rating, best carrier, and last-tested time. Tagline: "Find where you can actually connect."

This is a course project (CS 312: Mobile Computing, BatStateU Alangilan) with a short, fixed timeline (Nov 7 to Nov 30, 2026). **Keep the scope small and finish the MVP.**

## Tech stack (do not swap without asking)

- Language and tools: Kotlin, Android Studio
- UI: Jetpack Compose
- Device and network APIs: `WifiManager` (SSID, access point ID, signal strength), `TelephonyManager` and `SignalStrength` (carrier, network type, cellular signal), `ConnectivityManager` with `NetworkCallback` (online status, Wi-Fi/mobile data changes)
- Campus map and location (approved 2026-11-18): osmdroid with OpenStreetMap tiles for the Spots map, `LocationManager` for the GPS position used by spot matching
- Speed and latency test: OkHttp
- Backend: Firebase Firestore (shared reports, offline persistence) and Firebase Anonymous Authentication
- Background sync: WorkManager

Ask before adding any new library or backend service.

## MVP scope

In scope:
- Submit a connectivity report for a campus spot
- Automatically read Wi-Fi and cellular details
- Download speed and latency test (small download file to keep data use low)
- Purpose-based rating: video class, uploading, downloading, light reading
- Spots list with average rating, best carrier, last-tested timestamp, and purpose filter
- Carrier comparison per spot (Globe, Smart, DITO)
- Freshness indicator (age of each result)
- Offline viewing and queued uploads that sync when a connection returns
- Anonymous use, no login screen

Out of scope (Future Work, do not implement):
- Bluetooth beacons, Walk Test mode, trust scores or outlier detection, heatmaps, contributor points and badges, school IT dashboard
- User accounts, sign-in screens, or collecting personal information
- iOS or web versions

## Hard constraints

- **Android only.**
- **GPS-based spot matching (approved 2026-11-18, replaces the old "no GPS" rule).** The campus map (osmdroid/OpenStreetMap tiles) shows the predefined spot list with the user's position, and the report flow preselects the nearest spot from GPS (campus polygon + nearest-spot within 150 m). GPS is unreliable indoors, so the preselected spot can always be changed by hand in the report flow, and a denied permission must degrade to manual selection without a crash. Wi-Fi access point identifiers stay on the spot record as supplementary data.
- **Anonymous use.** Use Firebase Anonymous Authentication only.
- **Test on physical devices.** Emulators cannot provide real signal data. Never ship fake or hard-coded signal values in app code. Use fakes only in unit tests.
- **Manual input fallback** must exist when a device cannot provide signal or carrier details (some devices and dual-SIM phones report limited info).
- Do not change the stack, permissions, or scope to work around a problem without asking.

## Required permissions

`ACCESS_FINE_LOCATION` (needed by Android to read Wi-Fi identifiers), `ACCESS_WIFI_STATE`, `ACCESS_NETWORK_STATE`, `READ_PHONE_STATE`, `INTERNET`.

Request runtime permissions with a clear explanation, and handle denial gracefully (fall back to manual input, do not crash).

## Platform gotchas (verified from official docs, re-check on target Android versions)

- Reading Wi-Fi scan results on Android 10 and higher needs `ACCESS_FINE_LOCATION` (when targeting API 29+) and location services turned on. Without them the call fails with a `SecurityException`.
- Wi-Fi scans are throttled: foreground apps can scan four times per 2 minutes on Android 9 and higher. Do not scan in loops.
- Firestore offline persistence is enabled by default on Android. When the same document is changed offline by multiple devices, last write wins. Getting a specific document that is not cached while offline returns an error, so handle it.
- WorkManager respects Doze and other power-saving features. Use constraints (network connected) for upload work.

## Suggested architecture (proposed, adjust if the team agrees)

- Single-activity Compose app with MVVM: `Screen` composables, `ViewModel`s with `StateFlow`, repositories for Firestore and device data.
- `data/device`: wrappers around `WifiManager`, `TelephonyManager`, and `ConnectivityManager` behind interfaces, so ViewModels can be tested with fakes.
- `data/network`: OkHttp speed and latency test.
- `data/remote`: Firestore reads and writes.
- `work`: WorkManager workers for syncing queued reports.
- `ui`: screens for spot selection, report form and rating, spots list, and spot detail with carrier comparison.

Suggested Firestore structure (proposed): `spots/{spotId}` for the predefined list, and `reports/{reportId}` with `spotId`, `purposeRatings`, `carrier`, `networkType`, `signalStrength`, `wifiSsid`, `accessPointId`, `downloadMbps`, `latencyMs`, `createdAt` (server timestamp). Compute averages and "best carrier" in the app or in a repository, and keep documents small.

## Privacy and security

- Do not collect names, emails, phone numbers, or device identifiers beyond the anonymous Firebase user ID.
- Treat Wi-Fi identifiers as data used only to match a campus spot.
- Never commit `google-services.json`, API keys, or keystores. Keep them out of version control.
- Write Firestore Security Rules that only allow authenticated (anonymous) users to create reports with valid fields and to read spots and reports. Do not leave test-mode open rules in the final build.

## Commands

Standard Gradle tasks (run from the project root):

```
./gradlew assembleDebug      # build debug APK
./gradlew test               # JVM unit tests
./gradlew lint               # Android lint
./gradlew connectedAndroidTest  # instrumented tests on a connected physical device
```

Run `./gradlew test lint` before declaring a task done.

## Code style

- Kotlin official style; null-safety over `!!`.
- Use coroutines and Flow, not callbacks, where possible. No blocking calls on the main thread.
- Keep composables small and stateless where possible; hoist state to ViewModels.
- Show timestamps and result age in the UI wherever results are displayed.
- Strings in `strings.xml`, not hard-coded.
- Small, focused commits with clear messages.

## How to work

1. Read this file and the relevant part of the project proposal before starting.
2. Implement only what the task asks for, within MVP scope. If a task would need something out of scope, stop and ask.
3. If something is ambiguous (for example, which spot-matching rule to use), ask instead of guessing.
4. Add or update unit tests for logic (rating averages, best-carrier choice, timestamp formatting, sync queue behavior).
5. Report what you changed, what you tested, and what you could not test (for example, behavior that needs a physical device).

## Definition of done

- Builds and passes `./gradlew test lint`.
- Works on at least one physical Android device.
- Handles denied permissions, no connection, and missing signal data without crashing.
- Offline: previously loaded results stay viewable and new reports are queued and uploaded when the connection returns.
- No out-of-scope features added.
