# CelluLook UI spec

Design source: `ui/WiFind ui ux.pdf`. This file records how the app implements it today.

## Navigation
- Bottom bar with four tabs: **Home, Spots, Compare, Profile**.
- App header (logo, "CelluLook", tagline) on the four tabs. No settings gear.
- **View All** keeps the bottom bar and shows a back arrow and title.
- Rate, Rate success, My Ratings, About and Permissions have a back arrow and no bottom bar.
- Landing and name form have no header or bar.
- Full screen map hides the header and bottom bar.

## Launch and login
- Splash: CelluLook logo on white (system splash on Android 12+).
- **Landing**: "Continue with Google" and "Continue as guest". A short hint says guests can browse and test but need Google to rate.
- **Name form** (first sign-in): First name (max 15) and Last name (max 14), pre-filled from the Google name.
- Startup: signed-in users and guests who already chose go straight to Home.

## Screens
### Home
- Title "Recommended Spots", then carrier chips (All, Globe, Smart, DITO), then the top 3 spots for that carrier.
- Card: spot icon, name, "Best for <task> · <age>", rating.
- "View All" opens every spot (rated first, then unrated when no carrier is selected). It uses the same carrier filter as Home.
- A carrier with no data shows "No <carrier> ratings yet".
- Tapping a spot opens the Spots map on that spot.

### Spots
- Title, subtitle, search field, carrier chips above the map.
- Map: campus outline and one pin per spot. Pin colour: green 4.0+, orange 3.0 to 3.9, red below 3.0, grey no ratings, navy selected. Pin has a real hole in the middle.
- Blue dot for your location and "Accuracy: ±N m". No accuracy circle.
- Task filter, My location, zoom in/out and full screen buttons at the bottom of the map.
- Full screen: filters and buttons stay, tapping a pin shows a small card, Back exits. Animated in and out.
- Panel under the map:
  1. YOUR CONNECTION: Wi-Fi or mobile data and "Test my connection". A note appears when location or phone access is off.
  2. Connection Test Results (carrier/network, download, latency, signal) with "Add Location". On Wi-Fi there is no Add Location, only a red message to turn off Wi-Fi and test again.
  3. Tapped spot: name, "Best for ...", rating, latest test numbers, "Tested ... ago · Compare carriers ›".
- Guests can run a test; the results show "Sign in to add a rating". Off campus, Add Location is disabled and an alert sits at the top of the map.

### Rate Connection Quality
- Connection Test card (carrier, network, download, latency, signal). If unknown, asks for Globe/Smart/DITO and 3G/4G/5G.
- **Area** dropdown (nearest first, auto-selected within 30 m when GPS accuracy is 50 m or better) and "New area".
- **Detail** (optional). Spot name shown as "Area – Detail". Lists existing spots in the area and "Did you mean ...?".
- Five task rows (icon, checkbox, 1 to 5 stars, hint). A star guide sits under the stars; the (i) next to the title opens the full guide.
- "Submit Ratings". Not available on Wi-Fi tests.
- Success screen, then back to Spots ("Test my connection").

### Compare
- Spot dropdown. No carrier chips; all three carriers are side by side.
- Table: Metric | Globe | Smart | DITO with Avg rating, Download, Latency, Signal. "-" when a carrier has no data. Mobile data only.
- "Last Tested" and "<Carrier> performs best." The best carrier is chosen by average rating (one decimal). Ties go to lower latency for calls and browsing, and to faster download for other tasks.

### Profile
- Name card with edit (First and Last name). Guest: shows "Guest" and a "Sign in with Google" button; no edit.
- Menu: My Ratings (with count), Permissions, About CelluLook, Log out.
- **Log out** asks "Log out?" first (Cancel / Log out). Guests see a note that the session ends.
- **My Ratings**: live list. Each card has spot, date, carrier or Wi-Fi, speed and stars. Edit = stars only (with the star guide) and shows "Edited <date>". Delete asks to confirm.
- **Permissions**: Location, Phone, Wi-Fi state, "Open app settings".
- **About**: logo, description, how ratings work, star guide button, credits.

## Tokens
Colors in `ui/theme/Color.kt`, type in `ui/theme/Type.kt` (Inter), spacing in `ui/theme/Dimens.kt`.

## Transitions
- Between screens: fade-through (old page fades out, then the new one fades in). Pushed screens (View All, My Ratings, About, Permissions, Rate) also nudge in sideways a little.
- The header and bottom bar change only after the old page has faded, so the page never jumps. Only the full screen map animates them.

## States
- Loading: "Loading shared ratings...". Load error: message with tap to retry.
- Empty: "No ratings yet" and similar. Never a fake number.
- Offline: navy banner "You're offline. Showing saved results."
