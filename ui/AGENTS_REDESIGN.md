# AGENTS_REDESIGN.md — WiFind UI/UX Redesign

> **Source of truth:** `WiFind_ui_ux (1).pdf` (12 pages / screens).
> **Core rule:** Implement exactly what the PDF shows. Do not add, remove, rename, reorder, or "improve" anything that is not in the PDF. If the PDF is silent or contradictory, follow Section 12 (Discrepancies) and Section 13 (Ask, don't guess).

---

## 1. Product Summary

**WiFind** is a mobile app for students to find where on campus they can actually get a usable connection.
Tagline (verbatim): **"Find where you can actually connect"**

Main capabilities shown in the design:
1. See recommended campus spots with a rating (x/5).
2. Browse campus spots on a map, filtered by task type.
3. Test the user's current connection (carrier/network type, download speed, latency, signal strength).
4. Add a new location and rate it per task.
5. Compare carrier performance (Globe, Smart, DITO) at a campus spot, per task.

---

## 2. Agent Operating Rules

1. **Strict fidelity.** Layout, hierarchy, copy, icons, ordering, and states must match the PDF.
2. **Verbatim copy.** Use text exactly as written in the PDF, including capitalization and punctuation (see Section 11). Do not fix typos or rephrase on your own; flag them (Section 12).
3. **No invented features.** No extra screens, buttons, filters, settings, onboarding, animations, or tabs that are not in the PDF.
4. **No invented data.** Values in the PDF are mock data. Never hardcode them as real data. Bind to real data/state and keep mock values only as seed/fixture data.
5. **Keep the existing stack.** Detect the framework, language, and libraries from the repo. Do not migrate frameworks or add dependencies unless required for a screen in this PDF (e.g. a map, stars, chips). Ask first if unsure.
6. **Mobile-first.** The design frame is a portrait phone (~360 x 780 logical px; PDF screens are 2x). Do not build tablet/desktop layouts.
7. **One screen at a time.** Build, compare against the PDF page, then move on.
8. **Reuse components.** Header, bottom nav, cards, buttons, and the Connection panel repeat across screens. Build once, reuse everywhere.
9. **Don't touch unrelated code.** Only modify what the redesign needs. Preserve existing business logic, API calls, and data models unless a screen requires a change.
10. **Accessibility baseline.** Tap targets >= 44px, labels on icon-only buttons (settings, back, locate, zoom), sufficient text contrast. Never convey status by color alone (ratings also show the number).

---

## 3. Design Tokens (approximate; sample exact values from the PDF/Figma)

The PDF is a flattened export, so exact values are not available. Use these as starting points and verify visually against the PDF.

| Token | Description | Approx. |
|---|---|---|
| `font-family` | Clean geometric sans, looks like **Inter** | Inter, system sans fallback |
| `color-text` | Dark navy/near-black for text and icons | `#1A2338` |
| `color-bg` | App background | `#FFFFFF` |
| `color-card` | Light gray card surface | `#EEEEEE` |
| `color-card-border` | Gray 1px card border | `#8A8A8A` |
| `color-panel` | Blue-gray "Your Connection" / results panel | `#B4C3D5` |
| `color-primary` | Navy gradient for primary buttons and app icon (dark navy to slightly lighter navy) | `#0A3A7A` -> `#0F2E5C` |
| `color-nav-line` | Navy line above bottom nav | `#1F4A80` |
| `color-rating-good` | Green (rating >= 4.0, success, connected check, green pins) | `#18B000` |
| `color-rating-fair` | Orange (rating < 4.0, orange pin) | `#FF7F32` |
| `color-pin-bad` | Dark red pin | `#B00000` |
| `color-pin-user` | Dark navy pin (user's tested location) | `#1A2338` |
| `radius-card` | Rounded corners on cards/buttons | ~12-16px |
| `shadow-card` | Soft drop shadow on cards, inputs, panels | subtle |

Typography (relative): screen title = bold ~22-24px; section heading ("Recommended Spots", "Rate your experience") = bold ~20px; card title = bold ~18px; card subtitle/body = regular ~14px; metric values = bold; rating = bold, colored.

---

## 4. Global Components

### 4.1 App Header (all main screens)
- Left: app icon (rounded square, navy gradient, white Wi-Fi symbol) + **"WiFind"** (bold) with tagline **"Find where you can actually connect"** beneath.
- Right: **Settings gear** icon (black, solid).
- A thin gray divider with soft shadow sits under the header.
- Not shown on: Rate Connection Quality screens (Section 8), Success screen (Section 9).

### 4.2 Bottom Navigation
- Thin navy line above the bar.
- Items, left to right, each = icon above label:
  1. **Home** (solid house)
  2. **Spots** (solid map pin)
  3. **Compare** (solid bar chart, 3 ascending bars)
  4. **Reports** (clipboard with chart) — **appears only on the latest Home screen (PDF page 12)**. See Section 12, item 1.
- Active tab: light blue-gray rounded-rectangle highlight behind icon+label (shown on Home in page 12).
- Some screens show a second thin navy line below the bar (Spots screens). Match it per screen.
- Hidden on: Rate Connection Quality screens, Success screen, Location list screen (page 11 shows it; see 4.2 note below).

> Page 11 (location list) shows the bottom nav with Home / Spots / Compare. Pages 7, 8, 9 do not show it.

### 4.3 Primary Button
- Full-width (with side margins), navy gradient, rounded, white bold text, soft shadow.
- Instances: **"Test my connection"**, **"Add Location"**, **"Submit Ratings"**, **"Next"**.

### 4.4 Card (list item)
- Light gray surface, 1px gray border, rounded, soft shadow.
- Layout: left icon, then bold title with smaller subtitle beneath, right side = rating (colored) or chevron `>`.

### 4.5 Circular Back Button
- Dark navy circle with white left arrow. Used on spot detail card, Connection Test Results panel, and Rate screens (top-left).

### 4.6 "Your Connection" Panel
- Blue-gray rounded panel.
- Heading **"YOUR CONNECTION"** (uppercase, bold).
- Row: large Wi-Fi icon, **"Wi-Fi connected"** (bold) with **"Network details appear here"** beneath, green check-circle on the right.
- Primary button **"Test my connection"** inside the panel.

### 4.7 Metric Rows
- Label left (regular), value right (bold), in this order everywhere:
  1. Carrier / Network Type
  2. Download Speed
  3. Latency
  4. Signal Strength

### 4.8 Task Categories (order matters)
Streaming Media, Online Classes & Calls, Uploading, Downloading, Light Browsing.
Descriptions (verbatim, from the rating screen):
- **Streaming Media** — "Watching videos or listening to music online."
- **Online Classes & Calls** — "Attending online classes or video calls."
- **Uploading** — "Sending files or submitting assignments online."
- **Downloading** — "Downloading files, documents, or learning materials."
- **Light Browsing** — "Reading websites and viewing text-based content."

---

## 5. Screen: Home

Two versions exist. **Page 12 is the more complete/latest and is the target.** Page 1 is the earlier version.

### 5.1 Target Home (PDF page 12)
Top to bottom:
1. App Header.
2. **"Your Connection" panel** (Section 4.6) with **"Test my connection"**.
3. Heading **"Find a good spot"**.
4. **Location dropdown card**: pin icon, bold **"Select campus location"**, subtitle **"Library, laboratory, classroom..."**, chevron-down on the right.
5. Heading **"Recommended Spots"**.
6. Three spot cards:
   | Icon | Title | Subtitle | Rating |
   |---|---|---|---|
   | Open book | Library | Good for studying | **4.5/5** (green) |
   | Desktop monitor | Computer Laboratory 2 (CICS) | Good for meetings | **4.2/5** (green) |
   | Chair | Student Lounge | Suitable for browsing | **3.8/5** (orange) |
7. Bottom nav with 4 tabs; **Home active**.

### 5.2 Earlier Home (PDF page 1) — reference only
Header, **"Recommended Spots"** heading with **"View All →"** on the right, same three cards, 3-tab nav. Do not build this as a separate screen; use it only to see that **"View All →"** existed. See Section 12, item 2.

**Behavior**
- Rating color: green for 4.0 and above, orange below 4.0 (inferred from 4.5 / 4.2 green, 3.8 orange).
- Tapping a card should open that spot on the Spots screen in its detail state (Section 6.4).
- Tapping the dropdown opens the campus location picker (Section 10 shows the list design).

---

## 6. Screen: Spots (Campus Spots)

### 6.1 Default (PDF page 2)
1. App Header.
2. Title **"Campus Spots"**, subtitle **"Find a connection for your next task."**
3. **Search bar**: magnifier icon + placeholder **"Search campus locations"**.
4. **Map** (rounded, large, fills most of the screen above the panel):
   - Colored pins: **green**, **dark red**, **orange** (rating-based).
   - Bottom-left: pill dropdown showing **"All"** with chevron-up.
   - Bottom-right: **locate-me** button (crosshair) above a **zoom +/-** stacked control.
   - Bottom edge of the map has a soft dark gradient fade into the panel.
5. **"Your Connection" panel** (Section 4.6) directly under the map.
6. Bottom nav (3 tabs), **Spots** is the section.

> The map in the PDF is a Bay Area placeholder (Vallejo, Richmond, Concord, Walnut Creek, San Francisco...). Use a real map of the campus area (Lipa City, Batangas area) with real spot pins. Keep the map style, controls, and pin colors. See Section 12, item 3.

### 6.2 Task Filter Open (PDF page 3)
- Tapping the **"All"** pill opens a list that expands **upward** over the map, bottom-left, rounded with row dividers.
- Rows from top to bottom: **Light Browsing, Downloading, Uploading, Online Classes & Calls, Streaming Media, All** (with chevron-up on "All" at the bottom).
- Selecting an option filters pins by that task and updates the pill label.
- Panel below the map is unchanged.

### 6.3 Connection Test In Progress / Located (PDF page 5)
- Same as 6.1, plus a **dark navy pin** on the map at the user's current position (shown near Hayward in the mock).
- Panel still shows the default "Your Connection" content.

### 6.4 Spot Detail (PDF page 4)
- Map zooms to the selected spot (single **green** pin shown at "Richmond" in the mock; a user-selected pin).
- Panel is replaced by a **spot card** (lighter blue-gray card inside the panel):
  - Top row: open-book icon, bold **"Library"**, subtitle **"Good for studying"**, **"4.5/5"** (green) at top right.
  - Metric rows (labels only in the design, no values shown): **Carrier / Network Type, Download Speed, Latency, Signal Strength**.
  - Circular back button (left arrow) at the bottom right of the card to return.
- Show real values on the right of each label (same style as 4.7) once data is available.

### 6.5 Connection Test Results (PDF page 6)
- Triggered by **"Test my connection"**.
- Panel switches to heading **"Connection Test Results"** (bold) with the circular back button on the right.
- Metric rows with bold right-aligned values (mock): **DITO · 4G**, **1.3 Mbps**, **458 ms**, **-102 dBm**.
- Primary button **"Add Location"** at the bottom of the panel.
- Dark navy user pin visible on the map.
- Back button returns to the "Your Connection" panel (Section 6.3).

---

## 7. Screen: Location List (PDF page 11)

- App Header, then a vertical stack of five location cards, vertically centered in the content area, with a **"Next"** primary button below them and bottom nav (3 tabs).
- Each card: left icon, bold name, subtitle, right chevron `>`.

| Icon | Name | Subtitle (as in PDF) |
|---|---|---|
| Open book | Library | AEB Floor 2 |
| Desktop monitor | Computer Laboratory 2 | CICS Floor 3 |
| Chair | Student Lounge | In front of CICS |
| Building | RGR Building | ewan |
| Building (two towers) | Albert Einstein Building | ewan din pano ba to idescribe |

> The last two subtitles are **internal placeholder text** by the designer. Do not ship them. See Section 12, item 4.

Flow position is not stated in the PDF. See Section 13.

---

## 8. Screen: Rate Connection Quality

### 8.1 Initial (PDF page 7)
- No app header, no bottom nav.
- Top row: circular back button + title **"Rate Connection Quality"** (bold).
- **Text input** with placeholder **"Enter Location Name"**.
- **Connection Test Results card** (gray card): heading + the four metric rows (Section 4.7) with values from the test (mock: DITO · 4G, 1.3 Mbps, 458 ms, -102 dBm).
- Heading **"Rate your experience"**, helper **"Select all tasks you've tried at this location."**
- Five task cards (Section 4.8), each with an **unchecked checkbox** at left, bold title, description beneath.
- Primary button **"Submit Ratings"** at the bottom.

### 8.2 Task Selected (PDF page 8)
- Checking a task card: checkbox becomes **navy filled with white check**, and the card **expands** to show a **5-star row** (outlined stars, empty by default) and a **"0/5"** counter at the right of the star row.
- Tapping stars sets the rating 1-5 and updates the counter (e.g. "4/5").
- Multiple tasks can be selected (multi-select). Unchecking collapses the card and discards its rating.
- Other cards stay collapsed with unchecked boxes.

**Behavior rules (derived from the design, keep minimal)**
- Location name is required to submit.
- At least one task must be selected, and each selected task needs a rating of at least 1 star.
- Do not invent validation messages unless the PDF shows them; if blocking submit, use a minimal inline/disabled state and list it in your summary for review.

---

## 9. Screen: Ratings Submitted (PDF page 9)

- Top row: circular back button + title **"Rate Connection Quality"**.
- Centered: large **green filled circle with white check**.
- Bold **"Ratings Submitted Successfully!"**
- Body (verbatim): **"Location added! Your experience help other students find the best spots for their needs!"**
- Bottom center small text: **"Wait to be redirected..."**
- Auto-redirects after a short delay. Destination is not shown (see Section 13).
- No header, no bottom nav.

---

## 10. Screen: Compare (PDF page 10)

Top to bottom:
1. App Header.
2. Title **"Compare Connectivity"**, subtitle **"Compare network performance at a campus spot."**
3. **Location dropdown card**: pin icon, bold **"Select campus location"**, subtitle **"Library, laboratory, classroom..."**, chevron-down.
4. **Task chips**, horizontally scrollable, pill-shaped, outlined: **Streaming Media, Online Classes & Calls, Uploading, Downloading, Light Browsing** (the PDF crops the fourth chip at the screen edge, which signals horizontal scroll).
5. **Comparison table** (rounded, bordered, gray):
   - Columns: **Metric | Globe | Smart | DITO**
   - Rows: **Download Speed (Mbps)**, **Latency (ms)**, **Signal Strength (dBm)**
6. **"Last Tested"** card: clock icon, bold **"Last Tested"**, value **"Today, 10:42 AM"** (mock).
7. **Result card**: outlined star icon + bold **"DITO performs best."** (mock; derive from real data: name the best-performing carrier for the selected task and spot).
8. Bottom nav (3 tabs).

Selecting a chip filters the table to that task. Chip selected state is not shown in the PDF; use the primary navy fill with white text, and note it in your summary.

---

## 11. Copy Deck (verbatim)

| Where | Text |
|---|---|
| App name | WiFind |
| Tagline | Find where you can actually connect |
| Home section | Find a good spot |
| Home section | Recommended Spots |
| Dropdown title | Select campus location |
| Dropdown subtitle | Library, laboratory, classroom... |
| Spots title | Campus Spots |
| Spots subtitle | Find a connection for your next task. |
| Search placeholder | Search campus locations |
| Map filter | All / Light Browsing / Downloading / Uploading / Online Classes & Calls / Streaming Media |
| Connection panel | YOUR CONNECTION |
| Connection panel | Wi-Fi connected |
| Connection panel | Network details appear here |
| Button | Test my connection |
| Results heading | Connection Test Results |
| Button | Add Location |
| Metric labels | Carrier / Network Type, Download Speed, Latency, Signal Strength |
| Rate screen title | Rate Connection Quality |
| Input placeholder | Enter Location Name |
| Rate heading | Rate your experience |
| Rate helper | Select all tasks you've tried at this location. |
| Button | Submit Ratings |
| Success title | Ratings Submitted Successfully! |
| Success body | Location added! Your experience help other students find the best spots for their needs! |
| Redirect note | Wait to be redirected... |
| Compare title | Compare Connectivity |
| Compare subtitle | Compare network performance at a campus spot. |
| Table columns | Metric, Globe, Smart, DITO |
| Table rows | Download Speed (Mbps), Latency (ms), Signal Strength (dBm) |
| Card | Last Tested |
| Result | DITO performs best. |
| Button | Next |
| Nav | Home, Spots, Compare, Reports |

---

## 12. Discrepancies in the PDF (do not silently resolve; flag in your summary)

1. **Nav tabs differ.** Pages 1-11 show 3 tabs (Home, Spots, Compare). Page 12 adds a 4th tab, **Reports**, with no Reports screen designed. Default: build the nav as shown on page 12 for Home, and the 3-tab nav where the PDF shows 3, **but** ask the human which nav is final (Section 13). Do not invent Reports screen content; if the tab is built, route it to an empty placeholder screen.
2. **Home has two versions.** Page 12 supersedes page 1. Page 1's **"View All →"** is absent in page 12. Do not build "View All" unless confirmed.
3. **Map is a Bay Area placeholder**, not the campus. Use the real campus area. Keep pin colors, controls, and style.
4. **Placeholder copy on page 11**: "ewan" and "ewan din pano ba to idescribe" (Tagalog filler: roughly "whatever / not sure how to describe this"). Replace with real descriptions from the data source, or leave blank. **Never ship the placeholder text.**
5. **Compare table values are misaligned with their labels** (page 10): the Download Speed row shows -62 / -70 / -75 (looks like dBm), Latency shows 24.8 / 18.7 / 12.5, Signal Strength shows 28 / 36 / 52 (looks like Mbps). Treat all values as mock. Bind each real value to its correct metric label; do not copy these numbers.
6. **Typo/grammar in success message** (page 9): "Your experience help other students". Ship verbatim for strict fidelity, and report it as a suggested fix ("helps").
7. **Task order in the filter dropdown** (page 3) is the reverse of the task order used elsewhere. Keep the reversed order as drawn since the list opens upward.
8. **Map pin colors** are never defined. Assumed: green = good, orange = fair, red = poor (matching rating colors), dark navy = user's own location. Confirm.
9. **Inconsistent vertical spacing/alignment** between some cards in the PDF (e.g. page 8 and 11 cards are slightly offset). Use consistent spacing in code; do not reproduce the misalignment.

---

## 13. Ask, Don't Guess

Before building, if not already answered, ask the human:
1. Is the **4-tab nav (with Reports)** final, or the 3-tab nav?
2. Where does the **Location List (page 11)** sit in the flow? (Assumed: after **"Add Location"**, to pick an existing spot or confirm, then **"Next"** leads to the Rate screen. Unconfirmed.)
3. Where does the success screen **redirect** to? (Assumed: Spots screen. Unconfirmed.)
4. What is the **real data source/API** for spots, ratings, and connection tests?
5. Should **"View All"** return on Home?
6. What are the **rating thresholds** for green/orange/red?

Until answered, implement the assumption noted and list it under "Assumptions" in your final summary.

---

## 14. Screen Flow (as designed)

```
Home ──tap spot──────────────► Spots (Spot Detail)
Home ──Test my connection────► Spots (Connection Test Results)
Spots ──Test my connection───► Connection Test Results ──Add Location──► [Location List?] ──Next──► Rate Connection Quality
Rate Connection Quality ──Submit Ratings──► Ratings Submitted ──auto-redirect──► (Spots, assumed)
Compare: select location + task chip ──► table + Last Tested + best carrier
```

---

## 15. Implementation Order

1. Design tokens + global components (Header, Bottom Nav, Card, Primary Button, Back Button, Connection Panel, Metric Rows).
2. Home (page 12).
3. Spots: default -> filter open -> located -> spot detail -> test results.
4. Location List.
5. Rate Connection Quality (initial -> task selected).
6. Ratings Submitted.
7. Compare.
8. Responsive/safe-area pass (notch, home indicator), accessibility pass.

---

## 16. Definition of Done (per screen)

- [ ] Matches the corresponding PDF page in layout, hierarchy, spacing, and icons.
- [ ] All copy matches Section 11 exactly.
- [ ] Colors follow Section 3 (rating colors correct).
- [ ] No mock values hardcoded outside fixtures/seeds.
- [ ] Empty, loading, and error states handled minimally without adding unapproved UI (list any you added).
- [ ] Interactive elements have accessible labels and adequate tap targets.
- [ ] No unrelated files or logic changed.
- [ ] Discrepancies from Section 12 and assumptions from Section 13 reported in the final summary.

## 17. Final Summary Format (required from the agent)

When finished, respond with:
1. **Screens completed** (with PDF page numbers).
2. **Deviations** from the PDF and why.
3. **Assumptions** made (from Section 13).
4. **Discrepancies encountered** (from Section 12) and how each was handled.
5. **Open questions** for the human.
