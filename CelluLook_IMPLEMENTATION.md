# CelluLook Complete Implementation Plan

This document contains the full file changes for all 14 steps. Apply them in order.

---

## Step 1: Redirect after submit (#11)

**Files changed:**
- `app/src/main/java/com/wifind/app/ui/screens/rate/RateScreen.kt` - Update RateSuccessScreen.onDone to navigate to Spots tab with "Test my connection" card

---

## Step 2: Rename to CelluLook (#1)

**Files changed:**
- `app/src/main/res/values/strings.xml` - All UI text → "CelluLook"
- `app/src/main/java/com/wifind/app/ui/theme/Color.kt` - Add new colors if needed
- `app/src/main/java/com/wifind/app/ui/screens/settings/SettingsScreen.kt` - Update About screen
- Various screens - Update titles

---

## Step 3: Pins with transparent hole (#8)

**Files changed:**
- `app/src/main/res/drawable/ic_map_pin.xml` - Classic pin with transparent center
- `app/src/main/java/com/wifind/app/ui/screens/spots/CampusMap.kt` - Rating colors for pins

---

## Step 4: Location: Fused provider, accuracy text, small dot (#7)

**Files changed:**
- `app/src/main/java/com/wifind/app/device/LocationHelper.kt` - Switch to FusedLocationProviderClient
- `app/build.gradle.kts` - Add play-services-location dependency
- `app/src/main/java/com/wifind/app/ui/screens/spots/SpotsScreen.kt` - Accuracy text in panel
- `app/src/main/java/com/wifind/app/ui/screens/spots/CampusMap.kt` - Small blue dot only

---

## Step 5: Full-screen map (#9)

**Files changed:**
- `app/src/main/java/com/wifind/app/ui/screens/spots/CampusMap.kt` - Expand/collapse logic
- `app/src/main/java/com/wifind/app/ui/screens/spots/SpotsScreen.kt` - Full-screen state, hide header/bottom bar/card
- `app/src/main/java/com/wifind/app/ui/navigation/NavGraph.kt` - Handle full-screen mode
- `app/src/main/java/com/wifind/app/ui/components/AppHeader.kt` - Hide on full-screen

---

## Step 6: Wi-Fi tests not counted (#2)

**Files changed:**
- `app/src/main/java/com/wifind/app/data/repository/SpotStats.kt` - Exclude WIFI transport from averages
- `app/src/main/java/com/wifind/app/ui/components/SpotComponents.kt` - Note on results card
- `app/src/main/java/com/wifind/app/ui/screens/rate/RateScreen.kt` - Note on connection test card

---

## Step 7: Home carrier filter (#5)

**Files changed:**
- `app/src/main/java/com/wifind/app/ui/screens/home/HomeScreen.kt` - Carrier filter chips (All, Globe, Smart, DITO)
- `app/src/main/java/com/wifind/app/data/repository/SpotStats.kt` - Filter by carrier for recommended/view all
- `app/src/main/java/com/wifind/app/ui/state/SharedState.kt` - Home carrier filter state

---

## Step 8: Spots carrier filter (#6)

**Files changed:**
- `app/src/main/java/com/wifind/app/ui/screens/spots/SpotsScreen.kt` - Carrier filter chips
- `app/src/main/java/com/wifind/app/ui/screens/spots/SpotsViewModel.kt` - Carrier filter state
- `app/src/main/java/com/wifind/app/data/repository/WiFindRepository.kt` - Filter summaries by carrier

---

## Step 9: Google login + landing page + users collection (#3)

**Files changed:**
- `app/build.gradle.kts` - Add Google Sign-In dependency
- `app/src/main/java/com/wifind/app/data/repository/WiFindRepository.kt` - Google Sign-In, users collection, linkWithCredential
- `app/src/main/java/com/wifind/app/ui/navigation/Routes.kt` - LANDING route
- `app/src/main/java/com/wifind/app/ui/navigation/NavGraph.kt` - Landing screen, auth flow
- `app/src/main/java/com/wifind/app/ui/screens/auth/LandingScreen.kt` - NEW FILE
- `app/src/main/java/com/wifind/app/ui/screens/auth/NameFormScreen.kt` - NEW FILE
- `app/src/main/java/com/wifind/app/ui/theme/Color.kt` - Button colors
- `AndroidManifest.xml` - Internet permission (already there)
- `app/src/main/res/values/strings.xml` - Login strings

---

## Step 10: Profile tab + history, edit, delete, logout; Settings moved inside (#4)

**Files changed:**
- `app/src/main/java/com/wifind/app/ui/navigation/Routes.kt` - PROFILE route, remove SETTINGS from tabs
- `app/src/main/java/com/wifind/app/ui/navigation/NavGraph.kt` - Profile tab, settings inside profile
- `app/src/main/java/com/wifind/app/ui/components/BottomNavBar.kt` - 4 tabs (Home, Spots, Compare, Profile)
- `app/src/main/java/com/wifind/app/ui/screens/profile/ProfileScreen.kt` - NEW FILE
- `app/src/main/java/com/wifind/app/ui/screens/profile/HistoryScreen.kt` - NEW FILE
- `app/src/main/java/com/wifind/app/ui/screens/profile/SettingsInProfileScreen.kt` - NEW FILE
- `app/src/main/java/com/wifind/app/ui/screens/profile/AboutScreen.kt` - NEW FILE
- `app/src/main/java/com/wifind/app/data/repository/WiFindRepository.kt` - User reports query, delete report, logout
- `app/src/main/java/com/wifind/app/ui/components/AppHeader.kt` - Remove settings gear

---

## Step 11: Create areas from old spots and link them (script) (#10)

**Files changed:**
- `migrate-spots-to-areas.js` - NEW FILE (run after backup)
- `app/src/main/java/com/wifind/app/data/model/Area.kt` - NEW FILE
- `app/src/main/java/com/wifind/app/data/model/Spot.kt` - Add areaId, area, detail
- `app/src/main/java/com/wifind/app/data/repository/WiFindRepository.kt` - Areas listener
- Firestore: create `areas` collection

---

## Step 12: Area/Detail on Rate screen, auto-select, +New area (#10)

**Files changed:**
- `app/src/main/java/com/wifind/app/ui/screens/rate/RateViewModel.kt` - Area/Detail state, auto-select nearest ≤30m
- `app/src/main/java/com/wifind/app/ui/screens/rate/RateScreen.kt` - Area dropdown, Detail text field, +New area
- `app/src/main/java/com/wifind/app/data/repository/WiFindRepository.kt` - Create area, find nearest area

---

## Step 13: Star rating guide (#12)

**Files changed:**
- `app/src/main/java/com/wifind/app/ui/components/StarRatingGuide.kt` - NEW FILE (inline + bottom sheet)
- `app/src/main/java/com/wifind/app/ui/screens/rate/RateScreen.kt` - Inline guide + (i) icon
- `app/src/main/res/values/strings.xml` - Star guide descriptions

---

## Step 14: Docs, rules and tests (#13)

**Files changed:**
- `firestore.rules` - Production rules
- `app/src/test/...` - Unit tests for rating averages, best-carrier, timestamp formatting, sync queue
- `README.md` - Updated docs
- `AGENTS.md` - Updated constraints

---

## Summary of New Files to Create

1. `app/src/main/java/com/wifind/app/data/model/Area.kt`
2. `app/src/main/java/com/wifind/app/ui/screens/auth/LandingScreen.kt`
3. `app/src/main/java/com/wifind/app/ui/screens/auth/NameFormScreen.kt`
4. `app/src/main/java/com/wifind/app/ui/screens/profile/ProfileScreen.kt`
5. `app/src/main/java/com/wifind/app/ui/screens/profile/HistoryScreen.kt`
6. `app/src/main/java/com/wifind/app/ui/screens/profile/SettingsInProfileScreen.kt`
7. `app/src/main/java/com/wifind/app/ui/screens/profile/AboutScreen.kt`
8. `app/src/main/java/com/wifind/app/ui/components/StarRatingGuide.kt`
9. `migrate-spots-to-areas.js`
10. `firestore.rules`

## Summary of Modified Files

1. `app/src/main/res/values/strings.xml`
2. `app/src/main/res/drawable/ic_map_pin.xml`
3. `app/build.gradle.kts`
4. `app/src/main/java/com/wifind/app/data/model/Spot.kt`
4. `app/src/main/java/com/wifind/app/data/model/ConnectivityReport.kt` (verify)
5. `app/src/main/java/com/wifind/app/data/repository/SpotStats.kt`
6. `app/src/main/java/com/wifind/app/data/repository/WiFindRepository.kt`
7. `app/src/main/java/com/wifind/app/device/LocationHelper.kt`
8. `app/src/main/java/com/wifind/app/ui/navigation/Routes.kt`
9. `app/src/main/java/com/wifind/app/ui/navigation/NavGraph.kt`
10. `app/src/main/java/com/wifind/app/ui/components/BottomNavBar.kt`
11. `app/src/main/java/com/wifind/app/ui/components/AppHeader.kt`
12. `app/src/main/java/com/wifind/app/ui/components/SpotComponents.kt`
13. `app/src/main/java/com/wifind/app/ui/state/SharedState.kt`
14. `app/src/main/java/com/wifind/app/ui/theme/Color.kt`
15. `app/src/main/java/com/wifind/app/ui/screens/home/HomeScreen.kt`
16. `app/src/main/java/com/wifind/app/ui/screens/spots/SpotsScreen.kt`
17. `app/src/main/java/com/wifind/app/ui/screens/spots/SpotsViewModel.kt`
18. `app/src/main/java/com/wifind/app/ui/screens/spots/CampusMap.kt`
19. `app/src/main/java/com/wifind/app/ui/screens/rate/RateViewModel.kt`
20. `app/src/main/java/com/wifind/app/ui/screens/rate/RateScreen.kt`
21. `app/src/main/java/com/wifind/app/ui/screens/compare/CompareScreen.kt`
22. `app/src/main/java/com/wifind/app/ui/screens/settings/SettingsScreen.kt`
23. `app/src/main/AndroidManifest.xml` (verify)