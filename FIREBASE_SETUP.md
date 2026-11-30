# Firebase setup

Firebase project ID: `wifind-696a3`. Follow these steps on a new laptop or a new Firebase project.

## 1. Add the Android app
1. Firebase Console > Project settings > Your apps > Android, package name `com.wifind.app`.
2. Download `google-services.json` and put it in `app/`.
3. **Do not commit it.** It is already in `.gitignore`.

## 2. Turn on sign-in methods
Firebase Console > Authentication > Sign-in method:
- **Google**: Enabled
- **Anonymous**: Enabled (used for guests)

## 3. Add your SHA-1 (needed for Google Sign-In)
Each laptop has its own debug SHA-1.
1. In the project root run: `.\gradlew signingReport`
2. Copy the `SHA1` of the `debug` variant.
3. Firebase Console > Project settings > Your apps > Add fingerprint.
4. Download `google-services.json` again and replace the old one.

## 4. Create Firestore
Firebase Console > Firestore Database > Create database (production mode). The app enables the offline cache by itself.

## 5. Publish the rules
Every time `firestore.rules` changes:
1. Firebase Console > Firestore Database > Rules.
2. Paste the full content of `firestore.rules`.
3. Click **Publish**.

To check what is live: `node scripts/check-deployed-rules.js` (needs `serviceAccountKey.json`).

## 6. Optional: Node scripts
1. Firebase Console > Project settings > Service accounts > Generate new private key.
2. Save it as `serviceAccountKey.json` in the project root. **Never commit it.**
3. `npm install`, then see the Scripts table in `README.md`.

## Collections
| Collection | Fields |
|---|---|
| `spots/{id}` | name, nameKey, lat, lon, knownBssids, areaId, area, detail, createdBy, createdEpochMs |
| `reports/{id}` | spotId, uid, carrier, networkGen, transport, downloadMbps, latencyMs, cellDbm, wifi fields, ratingStreaming, ratingOnlineClasses, ratingUpload, ratingDownload, ratingBrowsing, createdEpochMs, updatedEpochMs, serverTime |
| `areas/{id}` | name, nameKey, lat, lon, createdBy, createdEpochMs |
| `users/{uid}` | firstName, lastName, displayName, createdAt, updatedAt |

## Troubleshooting
- **Google sign-in fails or closes right away**: the SHA-1 of this laptop is missing in Firebase (step 3), or `google-services.json` is old.
- **Guest cannot browse**: Anonymous sign-in is not enabled (step 2).
- **"Missing or insufficient permissions"** when rating or editing a name: the latest `firestore.rules` is not published (step 5).
