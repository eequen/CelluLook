# CelluLook: Find where you can actually connect.

A student-powered **mobile data** connectivity map for Android (BatStateU Alangilan).

> Tagline: Find where you can actually connect.

## What's New (CelluLook)
- **4 tabs**: Home · Spots · Compare · Profile
- **Google Sign-In** (links to anonymous account, preserves your ratings)
- **Areas** group spots (Library, Canteen, Labs, etc.)
- **Carrier filter chips** on Home, Spots, Compare (All / Globe / Smart / DITO)
- **Full-screen campus map** with rating-colored pins (transparent-hole pin icon)
- **Wi-Fi tests allowed** but excluded from carrier ratings & comparison
- **Star rating guide** on Rate screen (1★ = Barely works ... 5★ = Excellent)
- **Fused Location Provider** (accuracy badge on map pins)

## Tech Stack
- Kotlin, Jetpack Compose, Material 3
- WifiManager / TelephonyManager / ConnectivityManager + NetworkCallback
- OkHttp (download speed + latency test)
- Firebase Firestore (offline cache; reports made offline upload automatically) + **Google Sign-In + Anonymous Auth**
- osmdroid (OpenStreetMap campus map, no API key)
- **FusedLocationProviderClient** (no legacy FusedLocationApi)

## Folder Structure
```
app/src/main/java/com/wifind/app/
├── MainActivity.kt          # asks for permissions, hosts the nav graph
├── WiFindApp.kt             # Firebase + map setup
├── data/
│   ├── model/               # Spot, Area, ConnectivityReport, Purpose/Carrier enums
│   └── repository/          # WiFindRepository (Firestore), SpotStats (ratings math)
├── device/                  # Wi-Fi, cellular, network monitor, speed test, location (Fused)
├── ui/
│   ├── theme/               # Color, Type, Dimens, Theme
│   ├── navigation/          # Routes, NavGraph (4 tabs + auth/profile)
│   ├── screens/             # home/, spots/, rate/, compare/, profile/, auth/
│   ├── components/          # AppHeader, BottomNavBar, SpotCard, CarrierBadge, StarRatingGuide, buttons, fields
│   ├── icons/               # AppIcons (team icons + banner + map pin)
│   └── state/               # SharedState (last test, spot to compare)
└── util/                    # Constants, Freshness, Permissions, FirebaseAuthHelper
```

## Data Flow
- Students add spots: **Spots → Test my connection → Add Location** → type name, pick area/detail, rate tasks, Submit.
- Typing an existing name (any letter case) adds the rating to that spot.
- **Areas** are created via +New Area in Rate screen; spots link to areas.
- Ratings, "Best carrier", and carrier table count only the **last 30 days** (`Constants.RATING_WINDOW_DAYS`).
- **Wi-Fi tests** are stored but **excluded** from carrier stats, comparison, and "best carrier".
- When carrier/network type is unknown, Rate screen asks student to pick manually.
- Firestore collections: `spots` (now with `areaId`, `area`, `detail`), `reports`, `areas`, `users/{uid}`.
- Computations (ratings, best carrier, recommended order) are in-app (`SpotStats`), no fake data.

## Security Rules
Paste `firestore.rules` into Firebase Console. Allows:
- Anon: create reports
- Signed-in: read spots/reports/areas, write own reports/areas/user profile
- Areas: creator can update/delete

## Permissions
- `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`
- `ACCESS_FINE_LOCATION` (required to read Wi-Fi SSID/BSSID + map pins)
- `READ_PHONE_STATE` (carrier / signal; degrade gracefully on dual-SIM)

## Tests
- `app/src/test/.../SpotStatsTest.kt`: ratings math, 30-day window, carrier filter, Wi-Fi exclusion.
- `app/src/test/.../FreshnessTest.kt`: timestamp formatting.
- Run: `./gradlew testDebugUnitTest`

## Build
```
./gradlew assembleDebug      # debug APK
./gradlew test               # unit tests
./gradlew lint               # Android lint
./gradlew connectedAndroidTest  # instrumented tests on physical device
```

## Migration (Step 0 → 11)
1. **Backup**: Add `serviceAccountKey.json` to project root → `node export-firestore.js`
2. **Create `spots.csv`** from `firestore-backup/spots.json` with columns: `spotId,spotName,areaName,areaId`
3. **Migrate**: `node migrate-spots-to-areas.js` (creates areas, updates spots)
4. **Deploy rules**: Copy `firestore.rules` to Firebase Console
5. **SHA-1**: Run `./gradlew signingReport` → add SHA-1 to Firebase Console for Google Sign-In

## Contributors
CS 312: Mobile Computing, BatStateU Alangilan (Nov 7 – Nov 30, 2026)