# WiFind UI spec

Source of truth for the design: `WiFind_UI.pdf` (10 screens). This file
records how the app implements it.

## Navigation
- Bottom bar with three tabs: **Home, Spots, Compare**.
- App header (logo, "WiFind", tagline, settings gear) on the three tabs.
- **View All** keeps the bottom bar and shows a back arrow and title.
- **Rate Connection Quality** and its success screen have no header or bar.
- Settings opens from the gear.

## Screens
### Home
- Campus banner (`res/drawable-nodpi/home_banner.webp`).
- "Recommended Spots": top 3 rated spots, highest first. Each card: spot
  icon, name, "Best for <task> · <age>", rating.
- "View All →" opens every spot (rated first, then unrated).
- Tapping a spot opens the Spots map zoomed to it with its card open.

### Spots
- Title "Campus Spots", subtitle, search field (suggestions float below).
- OpenStreetMap map with the campus outline and one pin per spot.
  Pin colour: green 4.0+, orange 3.0–3.9, red below 3.0, grey no ratings,
  navy selected.
- "All ⌃" filter on the map: Light Browsing, Downloading, Uploading,
  Online Classes & Calls, Streaming Media, All.
- My-location, zoom in, zoom out buttons.
- Card under the map:
  1. YOUR CONNECTION: Wi-Fi or mobile data, details, "Test my connection".
     If location or phone access is off, a note explains it and opens the
     permission prompt or app settings.
  2. Connection Test Results (carrier/network, download, latency, signal)
     with a back arrow and "Add Location".
  3. Tapped spot: name, "Best for …", rating, latest test numbers,
     "Tested … ago · Compare carriers ›", back arrow.

### Rate Connection Quality
- "Enter Location Name" with suggestions. Hints under the field:
  existing spot, "Did you mean …?", new spot will be pinned, or location
  is off (tap to turn on).
- Connection Test Results card. If the carrier or network type is unknown,
  a card asks for Globe/Smart/DITO and 3G/4G/5G.
- Five task cards with a checkbox; checking shows 5 stars and "n/5".
- "Submit Ratings". Errors appear inline.
- Success: green check, "Ratings Submitted Successfully!", "Location added!"
  for new spots, "Wait to be redirected...", then back to Spots after 2.5 s.

### Compare
- "Select campus location" dropdown.
- Task chips (no "All"; tap a selected chip to clear it).
- Table: Metric | Globe | Smart | DITO, rows Download Speed (Mbps),
  Latency (ms), Signal Strength (dBm). "-" when a carrier has no data.
  Only mobile-data tests count.
- "Last Tested" and "<Carrier> performs best." cards.

### Settings
- Permissions: Location, Phone, Location services, "Open app settings".
- About: name, version, one-line description, course.

## Tokens
Colors in `ui/theme/Color.kt`, type in `ui/theme/Type.kt` (Inter):
screen title 18 sp, section heading 17 sp, card title 15 sp, body 12 sp,
button 15 sp, chips 12 sp, nav labels 12 sp.

## States
- Firebase not set up: Home shows "Firebase isn't set up yet".
- Loading: spinner on Home.
- Empty: "No rated spots yet" / "No ratings yet" (never a fake number).
- Offline: navy banner "You're offline. Showing saved results."