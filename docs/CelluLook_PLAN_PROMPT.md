# CelluLook: final plan (decided with the team)

Paste everything below the line into a new AI chat, together with the project zip or repo link. All decisions are already made. The AI should only ask about something that is still missing (for example the area list), then build step by step.

---

You are helping me update our Android app. The team has already decided everything below, so **do not re-ask decisions that are written here**. Reply in Taglish (Filipino + English), clearly and simply.

## How we will work

1. Read the project first. Then confirm the plan in a short summary and ask **only** about things that are missing or unclear (numbered, with your recommended answer). Wait for my answers.
2. Build **one step at a time**, in the order below. For each step:
   - Say what the step does and which files change, are added, or are deleted.
   - Give the **full contents** of every changed file (no find/replace snippets, no zip files, no unnecessary code comments). If a file is long, make sure it is complete.
   - Give any Firebase Console steps (rules, Auth settings, data).
   - Tell me how to test it on the phone.
   - Give the git commands: `git add …`, `git commit -m "…"`, `git push`.
   - Wait for me to say **"next"**.
3. If the build fails, I will paste the error. Fix it before moving on.

## About the app now

- Name in the app: WiFind. Kotlin, Jetpack Compose (Material 3), Navigation Compose, Firebase Firestore + Anonymous Auth, osmdroid map, OkHttp speed test.
- Package / applicationId: `com.wifind.app`.
- Firestore `spots`: name, nameKey, lat, lon, knownBssids, createdBy, createdEpochMs.
- Firestore `reports`: spotId, uid, carrier, networkGen, cellDbm, transport, wifiSsid, wifiBssid, wifiRssiDbm, downloadMbps, latencyMs, ratingStreaming, ratingOnlineClasses, ratingUpload, ratingDownload, ratingBrowsing, createdEpochMs, serverTime.
- Every report stores `uid`, the anonymous Firebase Auth uid of the phone that sent it.
- Tabs: Home, Spots, Compare. Other screens: View All, Rate Connection Quality, Rate Success, Settings (Permissions, About; opened from a gear icon in the header).
- Carriers: Globe (with TM, GOMO), Smart (with TNT, Sun), DITO. Numeric operator codes (515xx) are mapped too.
- Ratings count only the last 30 days.

## Hard rules: our campus test data must not be lost

We tested on campus with two Android phones. We need that data for our presentation.

- **Step 0 is a backup** of `spots` and `reports` using the `export-firestore.js` script at the end of this prompt (firebase-admin + a service account key, kept outside the project folder). Do not start step 1 until the backup is done.
- Never delete or rename the `spots` or `reports` collections or any existing field. New fields must be optional, with safe defaults for old documents. Keep document IDs the same.
- Do not change `applicationId` or the package name `com.wifind.app`.
- Until the login step is finished, the two test phones must not uninstall the app or clear its data. Their anonymous uid is what links today's reports to us.
- Never commit `google-services.json` or any service account key.
- Firestore rules must keep all old reports readable.

## Decisions

### 1. Rename to CelluLook
- Change the display name, all texts, the About screen and the docs to **CelluLook**. Focus: mobile data.
- **Keep the current logo** for now. Only the name changes.
- Keep the package name, Firestore collections, and Firebase project.

### 2. Wi-Fi during a test
- **Allow** testing while on Wi-Fi, and save the report with `transport = WIFI`.
- Wi-Fi reports are **not counted** anywhere: not in spot ratings, Recommended Spots, pin colors, Compare, or best carrier. This also applies to the old Wi-Fi reports already in the database.
- Show a clear note on the results card, for example "You're on Wi-Fi. This test won't count toward carrier ratings. Turn off Wi-Fi to test mobile data."
- Wi-Fi reports still appear in the user's own Profile history, labeled Wi-Fi.

### 3. Login (landing page)
- **Google Sign-In** with Firebase Auth.
- Flow: landing page → "Continue with Google" → form with **First name** and **Last name**, prefilled from the Google account and editable → Continue → Home.
- Use **`linkWithCredential`** on the current anonymous user so the uid stays the same and today's reports appear in that person's history.
- If the Google account is already linked to another uid (`credential-already-in-use`), sign in to that account instead, and tell us. Reports from the old anonymous uid would then need to be moved with a one-time script that changes their `uid`. Give us that script only if this happens.
- Save the profile in a new collection `users/{uid}`: firstName, lastName, email, createdEpochMs.
- Firebase Console steps to include: enable Google provider, add SHA-1 (and SHA-256) of our debug keystore, download the new `google-services.json`.
- Users who are not logged in only see the landing page.

### 4. Profile tab (4th tab)
- Tabs become **Home, Spots, Compare, Profile**. Remove the gear icon from the header.
- Profile shows:
  - Full name (editable).
  - **Rating history** of the logged-in user, newest first: spot name, date, carrier or Wi-Fi, speed, and stars.
  - **Edit**: only the 5 star ratings. Speed test, carrier, and spot cannot be changed. Save `updatedEpochMs`.
  - **Delete**: a real delete from Firestore, after a confirmation dialog ("Delete this rating? This can't be undone."). Users can delete only their own reports.
  - **Permissions** and **About** (moved from Settings).
  - **Log out**, then back to the landing page.
- Firestore rules:
  - `reports` update: only if `resource.data.uid == request.auth.uid` and the only changed keys are the 5 rating fields and `updatedEpochMs`, with stars still 0..5.
  - `reports` delete: only if `resource.data.uid == request.auth.uid`.
  - `users/{uid}`: read if signed in; create/update only if `request.auth.uid == uid`.
  - Creating reports and spots must require a non-anonymous signed-in user from now on.

### 5. Home: carrier filter
- Chips: **All, Globe, Smart, DITO**. Default **All**.
- Recommended Spots and View All are ranked by the rating for the selected carrier (mobile data reports only).
- This filter is **separate** from the Spots filter.

### 6. Spots: carrier filter
- Add a carrier filter (All, Globe, Smart, DITO), default **All**, separate from Home.
- Works together with the existing task filter. Pin color = rating for the selected carrier and task. Pins without ratings for that combination are hidden.

### 7. Spots: location
- Use the **Fused Location Provider** (`play-services-location`, high accuracy): show the last known location right away, then refine.
- Show accuracy in the UI, for example "±12 m".
- Location dot: small blue dot only. **Remove the big accuracy circle** (`MyLocationNewOverlay.setDrawAccuracyEnabled(false)`).
- Explain to us that GPS inside buildings can still be off by 10–50 m.

### 8. Spots: pins
- Classic map pin shape, colored by rating as now (green ≥4.0, orange 3.0–3.9, red <3.0, gray no ratings, navy selected).
- The circle in the middle must be a **transparent hole** (the map shows through it), not white. Draw it with an even-odd path or `PorterDuff.Mode.CLEAR`.
- Keep the pin tip anchored at the exact location.

### 9. Spots: full-screen map
- Add an **expand button (⛶)** on the map.
- Full screen hides the header, the bottom card and the bottom bar. Filters and the my-location button stay.
- Tapping a pin in full screen shows a small card (name, rating, "Compare carriers ›").
- A collapse button and the phone's Back button exit full screen.

### 10. Areas (from our campus test spots, users can add more) + specific spots
- New Firestore collection **`areas`**: name, nameKey, lat, lon, createdBy, createdEpochMs.
- **The first areas come from the spots we added during our campus test.** Each old spot becomes an area with the same name and coordinates. If two old spots are really the same place (for example "SL" and "Student Lounge"), we merge them into one area in the mapping CSV.
- **Users can add new areas** from the Rate screen ("+ New area"). The new area uses the user's current location. Before creating it, check for duplicates by `nameKey` and show "Did you mean…?" for close names, the same way spots work now. A new area needs location on.
- In the Rate screen, the spot name becomes **Area + Detail**:
  - **Area**: auto-selected as the nearest area **within 30 m**. If GPS accuracy is worse than ±50 m, or no area is within 30 m, do not auto-select; the user picks from a dropdown (nearest first) or adds a new area. The user can always change the area.
  - **Detail**: optional free text, for example "tapat ng gym".
  - Saved spot name: `Area – Detail`, or just `Area` if there is no detail.
- The same area can have many spots, for example "SL – tapat ng gym", "SL – tapat ng RGR", "SL – gitna".
- New optional spot fields: `areaId`, `area`, `detail`. Keep `name` and `nameKey` (still used for search and duplicates).
- Spot suggestions and "Did you mean…?" still work on the full name.
- Rules for `areas`: read if signed in; create if signed in with a non-anonymous account and the name is a non-empty string up to 60 characters; no update or delete from the app (we fix mistakes in the Firebase Console).
- **Old spots**: give us a one-time script (firebase-admin) that:
  1. Reads a mapping CSV (`spotId, areaName, detail`). We fill it in from `spots.csv` in the backup. By default `areaName` = the old spot name and `detail` is empty.
  2. Creates one area per unique `areaName`, using the coordinates of the first spot with that name (or the average if there are several).
  3. Updates each old spot with `areaId`, `area`, `detail`, and the new `name`/`nameKey`, keeping the same document ID so its reports stay attached.
  4. Shows a preview first and writes only after we type "yes".
  Run it only after the backup.

### 11. Redirect after submitting
- After the Rate Success screen, go to the **Spots** tab showing the **"Test my connection"** card (`SpotsPanel.Connection`), not the results card with "Add Location".

### 12. Star rating guide
- Students need a basis for their stars. Every star value has a label and a short description for each task.
- Rate screen, inside each task card, under the stars:
  - Before choosing: "Tap a star to rate" (muted text).
  - After choosing: one line with the label and the description for that task, for example "4 · Good: smooth audio and video, rare lag". Background tint by value: green for 4–5, orange for 3, red for 1–2 (same colors as the pins).
- An **(i) icon** next to the "Rate connection quality" title opens a bottom sheet with the full guide (all tasks, 1–5).
- No separate page.
- Labels: 1 Unusable, 2 Poor, 3 Fair, 4 Good, 5 Excellent.
- Descriptions:

| Task | 1 Unusable | 2 Poor | 3 Fair | 4 Good | 5 Excellent |
|---|---|---|---|---|---|
| Streaming (YouTube, TikTok) | Won't play | Keeps buffering even at low quality | Plays at low quality, some buffering | Smooth at 480p–720p, rare buffering | HD with no buffering |
| Online classes (Zoom, Meet) | Can't join | Keeps dropping, audio breaks up | Audio OK, video choppy | Smooth audio and video, rare lag | Smooth video, screen sharing without lag |
| Uploading (Drive, submissions) | Upload fails | Small files are very slow or fail | Small files OK, big files slow | Files up to about 50 MB upload fine | Big files upload fast |
| Downloading (files, apps) | Download fails | Small files are very slow or fail | Small files OK, big files slow | Files up to about 50 MB download fine | Big files download fast |
| Browsing (Google, FB, LMS) | Pages won't load | Very slow, often times out | Loads after a few seconds | Loads quickly | Loads instantly |

- Use the same guide when editing a rating in Profile history.

### 13. Docs and tests
- Update README, UI_SPEC, AGENTS, FIREBASE_SETUP, `firestore.rules`, and unit tests (carrier filter ranking, Wi-Fi exclusion, nearest-area selection, star labels).

## Order of steps

0. Backup of Firestore (`export-firestore.js`)
1. Redirect after submit (#11)
2. Rename to CelluLook (#1)
3. Pins with transparent hole (#8)
4. Location: Fused provider, accuracy text, small dot (#7)
5. Full-screen map (#9)
6. Wi-Fi tests not counted (#2)
7. Home carrier filter (#5)
8. Spots carrier filter (#6)
9. Google login + landing page + `users` (#3)
10. Profile tab with history, edit, delete, log out; Settings moved inside (#4) + rules
11. Create areas from old spots and link them (script, after backup) (#10)
12. Area/Detail on the Rate screen, auto-select, "+ New area" (#10)
13. Star rating guide (#12)
14. Docs, rules and tests (#13)

## What the team still needs to provide

- **Mapping of old spots to areas**: after the backup, I will paste or attach `spots.csv`. **You make the mapping CSV** (`spotId, areaName, detail`): group spots that look like the same place (similar names, or less than about 20 m apart), and split names like "Library 2nd floor" into area "Library" + detail "2nd floor". Show it to me as a table with your reasons, and I will confirm or correct it with my groupmate before the script runs.
- SHA-1 of the debug keystore for Google Sign-In (Android Studio terminal: `./gradlew signingReport`).

Start with a short summary of the plan and any questions about missing information. Then wait for my "go" before step 0.

## Backup script: export-firestore.js

Run from a folder outside the project, next to `serviceAccountKey.json`: `npm install firebase-admin`, then `node export-firestore.js`. It only reads Firestore and saves JSON and CSV files to `firestore-backup`.

```js
const fs = require("fs");
const path = require("path");
const admin = require("firebase-admin");

const keyPath = path.resolve(process.argv[2] || "serviceAccountKey.json");
const outDir = path.resolve(process.argv[3] || "firestore-backup");

admin.initializeApp({ credential: admin.credential.cert(require(keyPath)) });
const db = admin.firestore();

function plain(value) {
  if (value instanceof admin.firestore.Timestamp) return value.toDate().toISOString();
  if (Array.isArray(value)) return value.map(plain);
  if (value && typeof value === "object") {
    return Object.fromEntries(Object.entries(value).map(([k, v]) => [k, plain(v)]));
  }
  return value;
}

function csvCell(value) {
  if (value === null || value === undefined) return "";
  const text = typeof value === "object" ? JSON.stringify(value) : String(value);
  return /[",\n]/.test(text) ? `"${text.replace(/"/g, '""')}"` : text;
}

function writeCsv(file, rows) {
  const headers = [...new Set(rows.flatMap((r) => Object.keys(r)))];
  const lines = [headers.join(","), ...rows.map((r) => headers.map((h) => csvCell(r[h])).join(","))];
  fs.writeFileSync(file, "﻿" + lines.join("\n"));
}

async function dump(name) {
  const snap = await db.collection(name).get();
  return snap.docs.map((d) => ({ id: d.id, ...plain(d.data()) }));
}

async function main() {
  fs.mkdirSync(outDir, { recursive: true });
  const spots = await dump("spots");
  const reports = await dump("reports");

  const spotNames = Object.fromEntries(spots.map((s) => [s.id, s.name]));
  const reportRows = reports
    .map((r) => ({
      spotName: spotNames[r.spotId] || "",
      createdAt: r.createdEpochMs ? new Date(r.createdEpochMs).toISOString() : "",
      ...r,
    }))
    .sort((a, b) => (a.createdEpochMs || 0) - (b.createdEpochMs || 0));

  fs.writeFileSync(path.join(outDir, "spots.json"), JSON.stringify(spots, null, 2));
  fs.writeFileSync(path.join(outDir, "reports.json"), JSON.stringify(reports, null, 2));
  writeCsv(path.join(outDir, "spots.csv"), spots);
  writeCsv(path.join(outDir, "reports.csv"), reportRows);

  console.log(`Saved ${spots.length} spots and ${reports.length} reports to ${outDir}`);
}

main().catch((e) => {
  console.error(e.message);
  process.exit(1);
});
```
