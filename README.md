# WiFind: Wireless Information Finder for Internet Networks and Data

A student-powered connectivity map for Android.

> Tagline: Find where you can actually connect.

## Modules
- `app/` — Android application (Kotlin + Jetpack Compose)

## Tech Stack
- Kotlin, Jetpack Compose, Material 3
- WifiManager / TelephonyManager / ConnectivityManager + NetworkCallback
- OkHttp (download speed + latency test)
- Firebase Firestore (offline cache; reports made offline upload automatically) + Firebase Anonymous Auth
- osmdroid (OpenStreetMap campus map, no API key)

## Folder Structure
```
app/src/main/java/com/wifind/app/
├── MainActivity.kt          # asks for permissions, hosts the nav graph
├── WiFindApp.kt             # Firebase + map setup
├── data/
│   ├── model/               # Spot, ConnectivityReport, Purpose/Carrier enums
│   └── repository/          # WiFindRepository (Firestore), SpotStats (ratings math)
├── device/                  # Wi-Fi, cellular, network monitor, speed test, location
├── ui/
│   ├── theme/               # Color, Type, Dimens, Theme
│   ├── navigation/          # Routes, NavGraph (Home, Spots, Compare tabs)
│   ├── screens/             # home/, spots/, rate/, compare/, settings/
│   ├── components/          # AppHeader, BottomNavBar, SpotCard, buttons, fields
│   ├── icons/               # AppIcons (team icons + banner)
│   └── state/               # SharedState (last test, spot to compare)
└── util/                    # Constants, Freshness, Permissions
```

## How the data works
- Students add spots themselves: Spots → Test my connection → Add Location →
  type a location name, rate the tasks they tried, Submit.
- Typing an existing name (any letter case) adds the rating to that spot.
  A name that is one or two letters off ("Libary") shows "Did you mean
  Library?". A new name creates a spot at the phone's current location
  (its map pin); the app warns first if location is off.
- Ratings, "Best for …", and the carrier table count only the last 30 days
  (`Constants.RATING_WINDOW_DAYS`), because campus signal changes.
- When the phone can't read the carrier or network type, the Rate screen asks
  the student to pick Globe/Smart/DITO and 3G/4G/5G.
- Firestore collections: `spots` and `reports`. Ratings, "Best for …",
  recommended order, and the carrier table are computed in the app
  (`SpotStats`), so there is no fake data anywhere.
- Security rules: `firestore.rules` (paste into the Firebase console).

## Permissions
- INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE
- ACCESS_FINE_LOCATION (required to read Wi-Fi SSID/BSSID)
- READ_PHONE_STATE (carrier / signal; degrade gracefully on dual-SIM)

## Tests
- `app/src/test/.../SpotStatsTest.kt`: ratings math, 30-day window, typo matching.
- Run with **Gradle → app → Tasks → verification → testDebugUnitTest**, or
  `./gradlew testDebugUnitTest`.