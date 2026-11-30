/**
 * Migration script: Assign areas to existing spots based on spots.csv
 * 
 * Usage:
 * 1. Export spots from Firestore: node export-firestore.js (produces spots.json)
 * 2. Prepare spots.csv with columns: spotId,spotName,areaName,areaId
 * 3. Run: node migrate-spots-to-areas.js
 * 
 * This script:
 * - Reads spots.csv (spotId, areaName, areaId)
 * - Creates/updates areas in Firestore
 * - Updates each spot with areaId, area name, and empty detail
 */

const { initializeApp, cert } = require('firebase-admin/app');
const { getFirestore } = require('firebase-admin/firestore');
const fs = require('fs');
const path = require('path');
const csv = require('csv-parser');

// CONFIGURATION
const SERVICE_ACCOUNT_PATH = './serviceAccountKey.json';
const SPOTS_CSV_PATH = './spots.csv';
const FIRESTORE_COLLECTION_SPOTS = 'spots';
const FIRESTORE_COLLECTION_AREAS = 'areas';

// Initialize Firebase Admin
if (!fs.existsSync(SERVICE_ACCOUNT_PATH)) {
  console.error(`❌ Service account key not found at ${SERVICE_ACCOUNT_PATH}`);
  console.error('Download from Firebase Console > Project Settings > Service Accounts > Generate New Private Key');
  process.exit(1);
}

const app = initializeApp({
  credential: cert(SERVICE_ACCOUNT_PATH),
});

const db = getFirestore(app);

// Parse CSV
function parseCSV(filePath) {
  return new Promise((resolve, reject) => {
    const results = [];
    fs.createReadStream(filePath)
      .pipe(csv())
      .on('data', (row) => results.push(row))
      .on('end', () => resolve(results))
      .on('error', reject);
  });
}

async function main() {
  console.log('🔄 Starting area migration...\n');

  // 1. Read CSV mapping
  if (!fs.existsSync(SPOTS_CSV_PATH)) {
    console.error(`❌ CSV file not found at ${SPOTS_CSV_PATH}`);
    console.error('Create spots.csv with columns: spotId,spotName,areaName,areaId');
    process.exit(1);
  }

  const mappings = await parseCSV(SPOTS_CSV_PATH);
  console.log(`📄 Loaded ${mappings.length} spot-area mappings from CSV\n`);

  // 2. Group by areaId to create areas first
  const areaMap = new Map(); // areaId -> { name, spots: [] }
  for (const m of mappings) {
    if (!m.areaId || !m.areaName) {
      console.warn(`⚠️  Skipping row with missing areaId/areaName: ${JSON.stringify(m)}`);
      continue;
    }
    if (!areaMap.has(m.areaId)) {
      areaMap.set(m.areaId, { name: m.areaName, spots: [] });
    }
    areaMap.get(m.areaId).spots.push(m);
  }

  // 3. Create/update areas in Firestore
  console.log('📍 Creating/updating areas...');
  const areaRefs = new Map(); // areaId -> DocumentReference
  for (const [areaId, areaData] of areaMap.entries()) {
    const areaRef = db.collection(FIRESTORE_COLLECTION_AREAS).doc(areaId);
    const snap = await areaRef.get();
    if (!snap.exists) {
      await areaRef.set({
        name: areaData.name,
        nameKey: areaData.name.toLowerCase().replace(/\s+/g, ''),
        lat: null,
        lon: null,
        createdBy: 'migration-script',
        createdEpochMs: Date.now(),
      });
      console.log(`  ✅ Created area: ${areaData.name} (${areaId})`);
    } else {
      await areaRef.update({ name: areaData.name, nameKey: areaData.name.toLowerCase().replace(/\s+/g, '') });
      console.log(`  🔄 Updated area: ${areaData.name} (${areaId})`);
    }
    areaRefs.set(areaId, areaRef);
  }

  // 4. Update spots with area info
  console.log('\n📍 Updating spots with area assignments...');
  const batch = db.batch();
  let updated = 0;

  for (const m of mappings) {
    if (!m.spotId || !m.areaId) continue;

    const spotRef = db.collection(FIRESTORE_COLLECTION_SPOTS).doc(m.spotId);
    const areaRef = areaRefs.get(m.areaId);

    if (!areaRef) {
      console.warn(`⚠️  Area ref not found for spot ${m.spotId}, area ${m.areaId}`);
      continue;
    }

    batch.update(spotRef, {
      areaId: m.areaId,
      area: m.areaName,
      detail: '',
    });
    updated++;

    // Commit in batches of 400 (Firestore batch limit is 500)
    if (updated % 400 === 0) {
      await batch.commit();
      console.log(`  📦 Committed batch of ${updated} spots...`);
    }
  }

  await batch.commit();
  console.log(`\n✅ Migration complete! Updated ${updated} spots.`);

  // 5. Verify
  console.log('\n🔍 Verifying migration...');
  const verifySnap = await db.collection(FIRESTORE_COLLECTION_SPOTS)
    .where('areaId', '!=', null)
    .limit(15)
    .get();
  console.log(`Sample of updated spots:`);
  verifySnap.docs.forEach(doc => {
    const d = doc.data();
    console.log(`  - ${d.name}: area="${d.area}" (${d.areaId})`);
  });

  // Count areas
  const areasSnap = await db.collection(FIRESTORE_COLLECTION_AREAS).get();
  console.log(`\n📊 Total areas created: ${areasSnap.size}`);
  areasSnap.docs.forEach(doc => {
    const d = doc.data();
    console.log(`  - ${d.name} (${doc.id})`);
  });

  process.exit(0);
}

main().catch(err => {
  console.error('❌ Migration failed:', err);
  process.exit(1);
});