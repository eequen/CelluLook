# CelluLook: Find where you can actually connect.

A student-powered **mobile data** connectivity map for Android (BatStateU Alangilan).
Students test their mobile data at a campus spot, rate it for everyday tasks, and
everyone else sees where the signal is actually good.

> Tagline: Find where you can actually connect.

## Features
- **4 tabs**: Home · Spots · Compare · Profile
- **Login**: Continue with Google or as a guest (anonymous account). Guests can browse the map, ratings and Compare, and test their connection. Only Google users can rate.
- **Areas + Detail**: every spot belongs to an area (Library, Canteen, ...). The Rate screen auto-selects the nearest area within 30 m, or the student creates a new one.
- **Mobile data only**: ratings can only be submitted from a mobile data test. Wi-Fi tests cannot be submitted and are never counted.
- **Carrier filter** (All / Globe / Smart / DITO) on Home, View All and Spots. Compare shows all three side by side with an average rating row.
- **Campus map** (osmdroid) with rating-colored pins, a small blue dot for your location, an accuracy label, and a smooth full screen mode.
- **Star rating guide** that explains what 1 to 5 stars mean for each task.
- **Profile**: edit first and last name, My Ratings (live; edit stars or delete), Permissions, About, Log out (with confirmation).
- **Offline**: previously loaded results stay viewable; ratings made offline upload when the connection returns.

## Tech Stack
- Kotlin, Jetpack Compose, Material 3
- WifiManager / TelephonyManager / ConnectivityManager + NetworkCallback
- OkHttp (download speed + latency test)
- Firebase Firestore (offline cache) + Firebase Auth (Google Sign-In and Anonymous)
- osmdroid (OpenStreetMap, no API key)
- FusedLocationProviderClient

## Folder Structure
```
app/src/main/java/com/wifind/app/
├── MainActivity.kt          # permissions, hosts the nav graph
├── WiFindApp.kt             # Firebase + map setup
├── data/
│   ├── model/               # Spot, Area, ConnectivityReport, enums
│   └── repository/          # WiFindRepository (Firestore), SpotStats (rating math),
│                            # AreaMatcher (nearest area), SpotNames
├── device/                  # Wi-Fi, cellular, network monitor, speed test, location
├── ui/
│   ├── theme/               # Color, Type, Dimens, Theme
│   ├── navigation/          # Routes, NavGraph (tabs, auth flow, transitions)
│   ├── screens/             # auth/, home/, spots/, rate/, compare/, profile/
│   ├── components/          # AppHeader, BottomNavBar, SpotComponents, StarRatingGuide
│   ├── icons/               # AppIcons
│   └── state/               # SharedState (carrier filter, last test, spot to compare)
└── util/                    # Constants, Freshness, Permissions, FirebaseAuthHelper, SessionPrefs
scripts/                     # one-off Node scripts for Firestore (see below)
docs/                        # design notes and the original change plan
firestore.rules              # Firestore security rules
```

## Data Flow
- **Rate a spot**: Spots → Test my connection → Add Location → pick Area (+ optional Detail) → rate tasks → Submit. The spot name is `Area – Detail` (max 60 characters). The same name adds a rating to the existing spot.
- A **new area** needs a location and shows "Did you mean...?" when the name is close to an existing one.
- Ratings, "Best for", "Best carrier" and the carrier table count only the **last 30 days** (`Constants.RATING_WINDOW_DAYS`).
- Wi-Fi tests are blocked from rating. Old Wi-Fi reports in the database stay stored, are not counted, and still show in History.
- If the carrier or network type is unknown, the Rate screen asks the student to pick it.
- Firestore collections: `spots`, `reports`, `areas`, `users/{uid}`.
- All numbers (averages, best carrier, recommended order) are computed in the app by `SpotStats`. There is no fake data.

## Security Rules
`firestore.rules` is published in the Firebase Console (see `FIREBASE_SETUP.md`):
- **Read** spots, reports, areas: any signed-in user, guests included.
- **Write** spots, reports, areas: Google users only.
- Reports: create with your own uid, ratings 0 to 5, never Wi-Fi. Update only the ratings (and `updatedEpochMs`). Delete your own.
- Spots: after creation only `knownBssids`, `areaId`, `area`, `detail` can change. No deletes.
- Areas: only the creator can edit or delete.
- Users: each person reads and writes only their own profile (`firstName` max 15, `lastName` max 14).

## Permissions
- `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`
- `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` (Wi-Fi identifiers, map pin, nearest area)
- `READ_PHONE_STATE` (carrier and signal; falls back to manual input)

## Setup
See **`FIREBASE_SETUP.md`** (Firebase project, Google Sign-In SHA-1, rules, `google-services.json`).

## Tests
- `SpotStatsTest`: rating math, 30-day window, carrier filter, Wi-Fi exclusion, best carrier.
- `AreaMatcherTest`: nearest area, 30 m and 50 m limits.
- `FreshnessTest`: timestamp formatting.
- Run: `.\gradlew testDebugUnitTest`

## Build
```
.\gradlew assembleDebug         # debug APK
.\gradlew testDebugUnitTest     # unit tests
.\gradlew lintDebug             # Android lint
```
(Use `./gradlew` on macOS or Linux.)

## Scripts (Node, optional)
Run from the project root after `npm install`. They need `serviceAccountKey.json` in the project root (never commit it).

| Script | What it does |
|---|---|
| `node scripts/export-firestore.js` | Backs up all collections to `firestore-backup/` |
| `node scripts/check-deployed-rules.js` | Prints the rules that are live in Firebase |
| `node scripts/migrate-spots-to-areas.js` | One-time: one area per spot (already run) |
| `node scripts/fix-orphan-reports.js` | One-time repair of old report spot IDs (already run) |

## Course project
CS 312: Mobile Computing, BatStateU Alangilan (Nov 7 to Nov 30, 2026).
