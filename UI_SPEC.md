# WiFind UI Spec

README for the coding agent. Build the WiFind Android UI (Kotlin + Jetpack Compose) to match the team's design (`WiFind_ui_ux.pdf`). Read `AGENTS.md` first. If this file and `AGENTS.md` disagree on scope, `AGENTS.md` wins.

## 1. How to use this file

- The PDF screens are the source of truth for layout, copy, and look. This file describes them in words and fills gaps.
- Values marked **(approx.)** were estimated by eye from screenshots (the frame is 720 px wide, treated as 360 dp, so px / 2 = dp). Match the screenshots visually and expose every value as a theme token so it is easy to adjust.
- Some things are **not designed** (see section 9). Build them minimally in the same style, and list them in your final report. Do not invent new features.
- Never ship sample data. Ratings, carrier numbers, and "Last Tested" values in the mockups are placeholders (section 8).

## 2. Assets (provided by the team)

The team will upload the logo and icons. Put them in `res/drawable` (vector preferred) and use them instead of Material icons. If a needed icon is missing, use the closest Material icon and mark it `// TODO: replace with team icon`.

| Use | Expected asset |
|---|---|
| App logo (white Wi-Fi symbol on a navy rounded square) | `ic_wifind_logo` |
| Nav: Home, Spots, Compare, Reports | `ic_nav_home`, `ic_nav_spots`, `ic_nav_compare`, `ic_nav_reports` |
| Settings gear | `ic_settings` |
| Wi-Fi symbol, check-circle (green) | `ic_wifi`, `ic_check_circle` |
| Spot icons: book (library), monitor (computer lab), chair (lounge), building (RGR, Albert Einstein) | `ic_spot_library`, `ic_spot_lab`, `ic_spot_lounge`, `ic_spot_building` |
| Search, chevron right, chevron down, location pin, clock, lightbulb | `ic_search`, `ic_chevron_right`, `ic_chevron_down`, `ic_pin`, `ic_clock`, `ic_lightbulb` |

Rename to match the files actually uploaded, and keep one mapping file (for example `Icons.kt`) so screens never reference raw drawables.

## 3. Design tokens (approx.)

Define these in a Compose theme (`WiFindTheme`), not inline in screens. Light theme only for the MVP.

| Token | Value (approx.) | Used for |
|---|---|---|
| `ink` | `#1B2540` | Primary text and icons |
| `navy` / `navyDark` | `#0B3D82` to `#12305F` (vertical gradient) | Primary buttons, logo tile, divider line above the nav bar |
| `surface` | `#FFFFFF` | Screen background |
| `card` | `#EDEDED` | Spot cards, dropdown, search field, table, info cards |
| `cardBorder` | `#8A8A8A`, 1 dp | Card outlines |
| `connectionCard` | `#BBC9DA` | "Your Connection" card |
| `selectedFill` | `#94A9C6` | Selected filter chip, selected radio card |
| `navSelected` | `#CBD5E1` | Pill behind the selected nav item |
| `ratingGood` | `#1EB01E` | Rating text for 4.0 and above |
| `ratingFair` | `#FF7A35` | Rating text below 4.0 |
| Font | Inter (looks like Inter in the mockups) | All text |
| Corner radius | cards about 14 dp, buttons about 12 dp, chips fully rounded | |
| Shadow | soft, low elevation on cards and buttons | |

Type scale (approx.): screen title 20 sp bold; section heading ("Find a good spot", "Recommended Spots") 17 sp bold; card title 16 sp bold; card subtitle 12 sp regular; rating 16 sp bold; chip label 13 sp; nav label 11 sp; button label 17 sp bold white.

Layout: horizontal screen padding about 20 dp. Spot card about 65 dp tall with 16 dp spacing. Primary button about 40 dp tall, inset about 36 dp from the screen edges. Bottom nav sits on a 1 dp `navy` line.

## 4. Shared components

Build these once and reuse them.

1. **AppHeader**: logo tile (about 44 dp) + "WiFind" (bold) + tagline "Find where you can actually connect" (small) on the left, settings gear on the right, thin divider below.
2. **BottomNavBar**: 4 items in order Home, Spots, Compare, Reports, with icon above label. Selected item has a rounded `navSelected` pill behind it. Use Compose Navigation with one destination per tab.
3. **PrimaryButton**: full width within its container, navy gradient, white bold label, rounded.
4. **SpotCard**: leading spot icon, title (bold), subtitle, and on the right either the rating ("4.5/5", colored by threshold) or a chevron. Used on Home, Spots, and Select Location.
5. **FilterChipRow**: horizontally laid chips: All, Video, Upload, Download, Reading. "All" is selected by default (`selectedFill` with white text); others are outlined. Single-select.
6. **SearchField**: rounded `card` field with search icon and placeholder "Search campus locations".
7. **LocationDropdown**: card-style row with pin icon, "Select campus location" (bold), "Library, laboratory, classroom..." (small), chevron down. Once a spot is chosen, show its name and detail instead.
8. **InfoCard**: icon + bold title + one line of text (used for "Last Tested" and "Best-performing Carrier").
9. **RadioCard**: card with radio indicator, large icon, title, description. Selected state uses `selectedFill`.

## 5. Screens

### 5.1 Home (tab: Home)
- AppHeader.
- **"YOUR CONNECTION" card** (`connectionCard`): Wi-Fi icon, status headline ("Wi-Fi connected"), a second line for details (mockup text: "Network details appear here"), a green check on the right, and a **"Test my connection"** PrimaryButton inside the card.
  - Status comes from `ConnectivityManager` / `NetworkCallback`: "Wi-Fi connected", "Mobile data connected", or "Offline". The detail line shows SSID or carrier, network type, and signal strength when available.
- Heading **"Find a good spot"**, then the LocationDropdown.
- Heading **"Recommended Spots"**, then up to 3 SpotCards (spot with the highest ratings, newest data first). Each shows a one-line suggestion and the rating.

### 5.2 Spots (tab: Spots)
- AppHeader; title **"Campus Spots"**; subtitle "Find a connection for your next task."
- SearchField, FilterChipRow (All, Video, Upload, Download, Reading).
- Scrollable list of SpotCards for every spot, with rating on the right. The chip filters the ratings and sort order by purpose.
- Loading state: see section 7.

### 5.3 Compare (tab: Compare)
- AppHeader; title **"Compare Connectivity"**; subtitle "Compare network performance at a campus spot."
- LocationDropdown, FilterChipRow.
- **Comparison table** with columns Metric | Globe | Smart | DITO and rows Signal (dBm), Download (Mbps), Latency (ms). Bordered cells inside a rounded `card` container.
- InfoCard **"Last Tested"** with a clock icon (relative time such as "Today, 10:42 AM").
- InfoCard **"Best-performing Carrier"** with a lightbulb icon, text like "Globe performs best overall."
- Empty cells show "-" when a carrier has no data for the selected spot.

### 5.4 Reports, step 1 (tab: Reports)
- AppHeader; title **"Help improve campus connectivity"**; subtitle "Share your connection experience as other students can find the best spots for their needs."
- Two RadioCards (single select, first selected by default):
  - **Connectivity Report**: "Report how well Wi-Fi and mobile data perform at a specific location."
  - **General Suggestion**: "Share feedback or suggestions about campus connectivity."
- **Next** PrimaryButton.

### 5.5 Reports, step 2: Select Location
- Title **"Select Location"**; SearchField; FilterChipRow; SpotCards with chevron (no rating); **Next** PrimaryButton pinned above the nav bar.
- Tapping a card selects it; Next continues. The mockup also shows a state with a single card (Library) above Next, which is treated as the selected-location state.

### 5.6 Reports, step 3: Rate Connection Quality (reference only)
The last page of the PDF contains a different-looking concept mockup. Use it for **structure and copy only**; style it with the tokens above, not the blue/white style of that concept.
- Header with back arrow and title "Rate Connection Quality"; summary card of the chosen spot.
- "Rate your experience for each task": four rows, each with an icon, 5-star input, "n/5", and a helper line:
  - Video Class: "Smooth video calls and streaming"
  - Uploading: "Send files and assignments"
  - Downloading: "Get files and resources"
  - Reading / Browsing: "Web browsing and online reading"
- "Additional details (optional)" text field with a 0/200 counter.
- **Next** PrimaryButton.
- The "Concept only - All ratings and connection details are placeholders" caption and the "Sample rating" labels in that mockup are not part of the app.

The report flow, matching the proposal: choose Connectivity Report, select spot, auto-read Wi-Fi and cellular details, optionally run the speed test, rate by purpose, submit (saved locally, uploaded when online).

## 6. Navigation

- Four top-level tabs with state preserved per tab.
- Reports flow is a nested graph: type, location, rate (with optional speed test and details), then confirmation. Back arrow returns one step.
- Tapping a SpotCard on Home or Spots opens Compare with that spot preselected (default; not designed).

## 7. States

- **Loading**: the last PDF page is a skeleton of the Campus Spots screen (grey-blue rounded placeholder cards). Use shimmer or static placeholder cards of the same shape while spots load. Keep the standard AppHeader (the skeleton page shows a search icon and no tagline, which is treated as a draft).
- **Empty**: a spot with no reports shows "No ratings yet" in place of the number. Never show a fake number.
- **Offline**: show a small, unobtrusive banner "You're offline. Showing saved results." Cached spots stay viewable. Reports created offline show "Waiting to upload" until synced.
- **Permission denied / no signal data**: show the connection card with whatever is available and offer manual input for carrier and network type.
- **Error**: short inline message with a retry action; never crash.

## 8. Data rules and sample content

- All numbers in the PDF (4.5/5, −62 dBm, 24.8 Mbps, "Today, 10:42 AM", etc.) are **placeholders**. Real values come from Firestore reports. Use the placeholders only in `@Preview`s and unit tests.
- Rating color: 4.0 and above uses `ratingGood`; below 4.0 uses `ratingFair` (threshold inferred from the mockup, where 4.2 is green and 3.8 is orange).
- Rating shown on a spot = average of its purpose ratings (or the chosen purpose when a chip is selected), formatted `x.x/5`.
- Suggestion line under a spot name (proposed rule, derived from the mockup text): based on the spot's best purpose, for example "Good for studying" (reading), "Good for meetings" (video), "Good for uploads", "Suitable for browsing", "Basic tasks recommended" for low ratings. Keep the wording in `strings.xml` so the team can edit it.
- Show the age of each result (freshness indicator) wherever results appear, for example a small "Tested 2 h ago" under the suggestion line. This is required by the proposal even though the mockup omits it on spot cards.
- Seed spots (predefined list):

| Spot | Detail line |
|---|---|
| Library | AEB Floor 2 |
| Computer Laboratory 2 (CICS) | CICS Floor 3 |
| Student Lounge | In front of CICS |
| RGR Building | **TBD (team to provide)** |
| Albert Einstein Building | **TBD (team to provide)** |

The mockup has joke placeholder text under the last two spots ("ewan", "ewan din pano ba to idescribe"). **Do not use that text anywhere.** Leave the detail line blank for those two until the team supplies real text, and keep the seed list in one data file.

## 9. Not designed yet (build minimally, then report)

Defaults are given so you are not blocked. Mark each in your final report so the team can confirm.

1. **Settings (gear icon):** open a simple placeholder screen with the app name and version. No settings are required for the MVP.
2. **"Test my connection" results:** show a bottom sheet with download speed, latency, signal strength, carrier/network type, and a button "Add to a report" that continues into the report flow.
3. **Location dropdown behavior (Home):** choosing a spot sets the current spot used by "Test my connection".
4. **General Suggestion:** not in the MVP scope in `AGENTS.md`. Show the card but disable it with the label "Coming soon" until the team confirms.
5. **Report confirmation screen:** simple success message and a button back to Home; show "queued" wording if offline.
6. **Purpose chips on Compare and on Select Location:** on Compare, filter the reports used for the table and "Best-performing Carrier" to those with a rating for that purpose. On Select Location, treat them as a sort or filter by purpose, or hide them if the team prefers (confirm).
7. **Spot detail:** no separate screen; Compare serves as the detail view.

## 10. Build order

1. Theme, tokens, icons mapping, AppHeader, BottomNavBar, navigation shell with 4 empty tabs.
2. Shared components (section 4) with `@Preview`s using placeholder data.
3. Spots and Home with local fake data behind a repository interface.
4. Compare table and info cards.
5. Reports flow (type, location, rate, confirm).
6. Wire real device data (Wi-Fi, cellular, connectivity state) and the speed test.
7. Replace fake data with Firestore, then add offline behavior and WorkManager sync.
8. Field-test on a physical device; fix layout issues on small screens.

## 11. Acceptance checklist

- [ ] Each screen visually matches the PDF (spacing, colors, copy) on a 360 dp-wide device and scales to larger phones.
- [ ] Only team-provided logo and icons are used (or marked TODO).
- [ ] No placeholder numbers or joke text appear in a running build.
- [ ] All strings are in `strings.xml`; all colors and sizes come from the theme.
- [ ] Loading, empty, offline, and error states exist for Spots and Compare.
- [ ] Freshness (result age) shown wherever results are displayed.
- [ ] Items in section 9 are listed in the final report.
- [ ] `./gradlew test lint` passes.
