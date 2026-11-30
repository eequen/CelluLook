# AGENTS.md

Guidance for AI coding agents working on **CelluLook** (formerly WiFind).

## Project summary

CelluLook is an Android app that lets BatStateU students record and share real **mobile data** connectivity tests for specific campus spots. Other students see each spot's rating, best carrier, and last-tested time. Tagline: "Find where you can actually connect."

This is a course project (CS 312: Mobile Computing, BatStateU Alangilan) with a short, fixed timeline (Nov 7 to Nov 30, 2026). **Keep the scope small and finish the MVP.**

## Tech stack (do not swap without asking)

- Language and tools: Kotlin, Android Studio
- UI: Jetpack Compose, Material 3
- Device and network APIs: `WifiManager` (SSID, access point ID, signal strength), `TelephonyManager` and `SignalStrength` (carrier, network type, cellular signal), `ConnectivityManager` with `NetworkCallback` (online status, Wi-Fi/mobile data changes), **`FusedLocationProviderClient`** (GPS for map pins)
- Speed and latency test: OkHttp
- Backend: Firebase Firestore (shared reports, offline persistence) + **Firebase Anonymous Authentication + Google Sign-In (linkWithCredential)**
- Offline queue: Firestore's built-in offline cache (reports written offline upload when the connection returns)
- Map: osmdroid (OpenStreetMap tiles, no API key)
- New dependencies: `com.google.android.gms:play-services-auth` (Google Sign-In), `com.google.android.gms:play-services-location` (Fused Location)

Ask before adding any new library or backend service.

## MVP scope (CelluLook)

In scope:
- Submit a connectivity report for a campus spot
- Automatically read Wi-Fi and cellular details
- Download speed and latency test (small download file to keep data use low)
- Purpose-based rating: video class, uploading, downloading, light reading, online classes
- Spots list with average rating, best carrier, last-tested timestamp, purpose filter, **carrier filter (Globe/Smart/DITO/All)**
- **Areas** group spots (Library, Canteen, Labs, etc.) with +New Area in Rate screen
- Carrier comparison per spot (Globe, Smart, DITO) — **mobile data only, Wi-Fi tests excluded from carrier stats**
- Freshness indicator (age of each result)
- Offline viewing and queued uploads that sync when the connection returns
- **Anonymous → Google Sign-In** with `linkWithCredential` preserving uid and ratings history
- **Full-screen campus map** with rating-colored pins (transparent-hole pin icon)
- **Star rating guide** on Rate screen (1★ Barely works ... 5★ Excellent)
- **Fused Location** accuracy badge on map pins

Out of scope (Future Work, do not implement):
- Bluetooth beacons, Walk Test mode, trust scores or outlier detection, heatmaps, contributor points and badges, school IT dashboard
- User accounts beyond Google Sign-In (no email/password, no profile photos)
- iOS or web versions

## Hard constraints

- **Android only.**
- **Location is used only to pin a new spot on the map** and find nearest area (within 30m). Students add spots by name; the same name reuses the spot, and Wi-Fi access point identifiers are saved with it. GPS is not used to guess where a student is.
- **Anonymous use first.** Firebase Anonymous Auth on first launch; Google Sign-In optional via `linkWithCredential` (preserves uid).
- **Test on physical devices.** Emulators cannot provide real signal data. Never ship fake or hard-coded signal values in app code. Use fakes only in unit tests.
- **Manual input fallback** must exist when a device cannot provide signal or carrier details (some devices and dual-SIM phones report limited info).
- **Wi-Fi tests are stored but excluded from carrier ratings, comparison, and "best carrier" logic.**
- Do not change the stack, permissions, or scope to work around a problem without asking.

## Required permissions

`ACCESS_FINE_LOCATION` (needed by Android to read Wi-Fi identifiers + map pins), `ACCESS_WIFI_STATE`, `ACCESS_NETWORK_STATE`, `READ_PHONE_STATE`, `INTERNET`.

Request runtime permissions with a clear explanation, and handle denial gracefully (fall back to manual input, do not crash).

## Platform gotchas (verified from official docs, re-check on target Android versions)

- Reading Wi-Fi scan results on Android 10 and higher needs `ACCESS_FINE_LOCATION` (when targeting API 29+) and location services turned on. Without them the call fails with a `SecurityException`.
- Wi-Fi scans are throttled: foreground apps can scan four times per 2 minutes on Android 9 and higher. Do not scan in loops.
- Firestore offline persistence is enabled by default on Android. When the same document is changed offline by multiple devices, last write wins. Getting a specific document that is not cached while offline returns an error, so handle it.
- **Google Sign-In requires SHA-1 fingerprint in Firebase Console** (run `./gradlew signingReport`).
- **FusedLocationProviderClient** replaces deprecated FusedLocationApi; use `getCurrentLocation()` with `LocationRequest.PRIORITY_HIGH_ACCURACY`.

## Suggested architecture (proposed, adjust if the team agrees)

- Single-activity Compose app with MVVM: `Screen` composables, `ViewModel`s with `StateFlow`, repositories for Firestore and device data.
- `data/device`: wrappers around `WifiManager`, `TelephonyManager`, `ConnectivityManager`, `FusedLocationProviderClient` behind interfaces, so ViewModels can be tested with fakes.
- `data/network`: OkHttp speed and latency test.
- `data/remote`: Firestore reads and writes.
- `ui`: screens for Home (recommended spots), Spots (list + map), Rate (form + area/detail + star guide), Compare (carrier table + carrier filter), Profile (history, settings, about, logout), Auth (landing, name form).
- **Navigation**: 4 tabs (Home, Spots, Compare, Profile) + full-screen auth flow + full-screen map overlay.

Suggested Firestore structure:
- `spots/{spotId}`: name, nameKey, lat, lon, knownBssids, areaId, area, detail, createdBy, createdEpochMs
- `reports/{reportId}`: spotId, uid, purposeRatings, carrier, networkType, signalStrength, wifiSsid, accessPointId, downloadMbps, latencyMs, transport, createdEpochMs, serverTime
- `areas/{areaId}`: name, nameKey, lat?, lon?, createdBy, createdEpochMs
- `users/{uid}`: name, createdAt, updatedAt

Compute averages and "best carrier" in the app (`SpotStats`), and keep documents small.

## Privacy and security

- Do not collect names, emails, phone numbers, or device identifiers beyond the anonymous/Google Firebase user ID.
- Treat Wi-Fi identifiers as data used only to match a campus spot.
- Never commit `google-services.json`, API keys, `serviceAccountKey.json`, or keystores. Keep them out of version control.
- Write Firestore Security Rules (`firestore.rules`) that allow:
  - Anonymous users: create reports
  - Signed-in users: read spots/reports/areas, write own reports/areas/user profile
  - Areas: creator can update/delete
- Do not leave test-mode open rules in the final build.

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
4. Add or update unit tests for logic (rating averages, best-carrier choice, timestamp formatting, sync queue behavior, carrier filter, Wi-Fi exclusion).
5. Report what you changed, what you tested, and what you could not test (for example, behavior that needs a physical device).

## Definition of done

- Builds and passes `./gradlew test lint`.
- Works on at least one physical Android device.
- Handles denied permissions, no connection, and missing signal data without crashing.
- Offline: previously loaded results stay viewable and new reports are queued and uploaded when the connection returns.
- **Google Sign-In works** (SHA-1 in Firebase Console, linkWithCredential preserves uid).
- **Carrier filter chips** work on Home, Spots, Compare.
- **Areas** created in Rate screen, spots link to areas.
- **Full-screen map** toggle works on Spots screen.
- **Star rating guide** shows on Rate screen.
- **Wi-Fi tests excluded** from carrier stats, comparison, best carrier.
- No out-of-scope features added.