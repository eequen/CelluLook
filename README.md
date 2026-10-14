# WiFind: Wireless Information Finder for Internet Networks and Data

A student-powered connectivity map for Android.

> Tagline: Find where you can actually connect.

## Modules
- `app/` — Android application (Kotlin + Jetpack Compose)

## Tech Stack
- Kotlin, Jetpack Compose, Material 3
- WifiManager / TelephonyManager / ConnectivityManager + NetworkCallback
- OkHttp (download speed + latency test)
- Firebase Firestore (offline persistence) + Firebase Anonymous Auth
- WorkManager (queued report sync)
- Room (local queue for offline reports)

## Folder Structure
```
app/src/main/java/com/wifind/app/
├── MainActivity.kt
├── WiFindApp.kt
├── data/
│   ├── model/        # Spot, ConnectivityReport, enums
│   ├── local/        # Room DB, QueuedReport, SeedSpots
│   ├── remote/       # Firestore + Auth data sources
│   ├── repository/   # Spot/Report/Connectivity repositories
│   └── worker/       # SyncReportsWorker (WorkManager)
├── device/           # WifiReader, CellularReader, NetworkMonitor, SpeedTestRunner
├── ui/
│   ├── theme/        # Color, Type, Theme
│   ├── navigation/   # Routes, NavGraph
│   ├── screens/      # spots/, report/, compare/
│   ├── components/   # FreshnessBadge, RatingBars, etc.
│   └── viewmodel/    # SpotsViewModel, ReportViewModel, etc.
└── util/             # Constants, Freshness, Permissions
```

## Setup (Day 1)
1. Open this folder in Android Studio (Gradle wrapper `8.14.3` is included).
2. Add `app/google-services.json` from the Firebase console (Android app id:
   `com.wifind.app`). The file is gitignored — each dev uses their own.
   The build fails without it (google-services plugin), which is expected.
3. Enable Firestore + Anonymous Auth in the Firebase console.
4. For terminal builds, set `JAVA_HOME` to a JDK 17+ (e.g. Android Studio's
   `jbr/` or an Adoptium 17 install); `java` is not on `PATH` by default.
5. Run on a physical device (emulators cannot provide real signal data).

## Permissions
- INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE
- ACCESS_FINE_LOCATION (required to read Wi-Fi SSID/BSSID)
- READ_PHONE_STATE (carrier / signal; degrade gracefully on dual-SIM)

## Development Plan
- Day 1: setup, Firebase, anonymous auth, scope freeze
- Day 2: Wi-Fi + cellular retrieval + permissions
- Day 3: report form + Firestore save
- Day 4: spots list + ratings + purpose filters
- Day 5: speed/latency test + carrier comparison
- Day 6: offline mode + background sync
- Day 7: field testing + seed spots + demo prep
