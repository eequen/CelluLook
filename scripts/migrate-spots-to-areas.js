/**
 * One-time migration: one area per campus spot, with coordinates.
 * Already run. Kept for reference.
 *
 * Input: area-mapping.csv  (spotId,spotName,areaName,detail)
 *   - Default: areaName = spot name, detail empty (one area per spot).
 *   - To merge two spots into one area, give them the same areaName
 *     (and put the difference in "detail").
 *
 * What it does:
 *   1. Reads the CSV and the live spots from Firestore.
 *   2. Creates one area per unique areaName (coords = average of its spots).
 *   3. Updates each spot: areaId, area, detail, name, nameKey (same doc ID,
 *      so reports stay attached).
 *   4. Deletes the old "migration-script" areas that nothing uses anymore.
 *   5. Shows a PREVIEW first and writes only after you type "yes".
 *
 * Run (from the project root): node scripts/migrate-spots-to-areas.js
 */
const { initializeApp, cert } = require('firebase-admin/app');
const { getFirestore } = require('firebase-admin/firestore');
const fs = require('fs');
const path = require('path');
const readline = require('readline');
const csv = require('csv-parser');

const KEY_PATH = path.join(__dirname, '..', 'serviceAccountKey.json');
const CSV_PATH = path.join(__dirname, 'area-mapping.csv');

// Same rule as Area.keyOf / Spot.keyOf in the app.
const keyOf = (s) => s.trim().toLowerCase().replace(/\s+/g, ' ');
const slug = (s) => keyOf(s).replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');

function readCsv(p) {
  return new Promise((res, rej) => {
    const rows = [];
    fs.createReadStream(p).pipe(csv())
      .on('data', (r) => rows.push(r)).on('end', () => res(rows)).on('error', rej);
  });
}
function ask(q) {
  const rl = readline.createInterface({ input: process.stdin, output: process.stdout });
  return new Promise((res) => rl.question(q, (a) => { rl.close(); res(a.trim()); }));
}

async function main() {
  if (!fs.existsSync(KEY_PATH)) { console.error('Missing ' + KEY_PATH); process.exit(1); }
  if (!fs.existsSync(CSV_PATH)) { console.error('Missing ' + CSV_PATH); process.exit(1); }
  const db = getFirestore(initializeApp({ credential: cert(KEY_PATH) }));

  const rows = await readCsv(CSV_PATH);
  const spotSnap = await db.collection('spots').get();
  const spots = new Map(spotSnap.docs.map((d) => [d.id, d.data()]));

  // Group spots by area name.
  const groups = new Map(); // areaKey -> { name, spots: [{id, data, detail}] }
  for (const r of rows) {
    const areaName = (r.areaName || '').trim();
    const data = spots.get((r.spotId || '').trim());
    if (!areaName) { console.error('Empty areaName for ' + r.spotId); process.exit(1); }
    if (areaName.length > 50) { console.error('Area name over 50 chars: ' + areaName); process.exit(1); }
    if (!data) { console.error('Spot not found in Firestore: ' + r.spotId); process.exit(1); }
    if (typeof data.lat !== 'number' || typeof data.lon !== 'number') {
      console.error('Spot has no coordinates: ' + data.name); process.exit(1);
    }
    const k = keyOf(areaName);
    if (!groups.has(k)) groups.set(k, { name: areaName, spots: [] });
    groups.get(k).spots.push({ id: r.spotId.trim(), data, detail: (r.detail || '').trim() });
  }

  const newAreaIds = new Set();
  const plan = [];
  for (const [k, g] of groups) {
    const lat = g.spots.reduce((a, s) => a + s.data.lat, 0) / g.spots.length;
    const lon = g.spots.reduce((a, s) => a + s.data.lon, 0) / g.spots.length;
    const first = g.spots.reduce((a, s) => (s.data.createdEpochMs < a.data.createdEpochMs ? s : a));
    const id = 'area-' + slug(g.name);
    newAreaIds.add(id);
    plan.push({
      id, name: g.name, nameKey: k, lat, lon,
      createdBy: first.data.createdBy, createdEpochMs: first.data.createdEpochMs, spots: g.spots,
    });
  }

  // Old areas created by the previous migration and no longer used.
  const areaSnap = await db.collection('areas').get();
  const toDelete = areaSnap.docs.filter(
    (d) => d.data().createdBy === 'migration-script' && !newAreaIds.has(d.id));

  console.log('\n=== PREVIEW ===');
  for (const a of plan) {
    console.log(`AREA ${a.id}  "${a.name}"  (${a.lat.toFixed(6)}, ${a.lon.toFixed(6)})`);
    for (const s of a.spots) {
      const full = s.detail ? `${a.name} – ${s.detail}` : a.name;
      console.log(`   spot ${s.id}: "${s.data.name}" -> "${full}"`);
    }
  }
  toDelete.forEach((d) => console.log(`DELETE old area ${d.id} "${d.data().name}"`));
  console.log(`\n${plan.length} areas, ${rows.length} spots, ${toDelete.length} old areas to delete.`);

  if ((await ask('Type "yes" to write to Firestore: ')) !== 'yes') {
    console.log('Cancelled. Nothing was written.'); process.exit(0);
  }

  const batch = db.batch();
  for (const a of plan) {
    batch.set(db.collection('areas').doc(a.id), {
      name: a.name, nameKey: a.nameKey, lat: a.lat, lon: a.lon,
      createdBy: a.createdBy, createdEpochMs: a.createdEpochMs,
    });
    for (const s of a.spots) {
      const full = s.detail ? `${a.name} – ${s.detail}` : a.name;
      batch.update(db.collection('spots').doc(s.id), {
        areaId: a.id, area: a.name, detail: s.detail, name: full, nameKey: keyOf(full),
      });
    }
  }
  toDelete.forEach((d) => batch.delete(d.ref));
  await batch.commit();
  console.log('Done.');
  process.exit(0);
}
main().catch((e) => { console.error(e); process.exit(1); });
