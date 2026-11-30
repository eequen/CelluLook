/**
 * Export Firestore data for backup (Step 0)
 * 
 * Usage:
 * 1. Download serviceAccountKey.json from Firebase Console
 * 2. Place in project root
 * 3. Run: node export-firestore.js
 * 
 * Outputs: spots.json, reports.json, areas.json, users.json
 */

const { initializeApp, cert } = require('firebase-admin/app');
const { getFirestore } = require('firebase-admin/firestore');
const fs = require('fs');
const path = require('path');

const SERVICE_ACCOUNT_PATH = './serviceAccountKey.json';
const OUTPUT_DIR = './firestore-backup';

if (!fs.existsSync(SERVICE_ACCOUNT_PATH)) {
  console.error(`❌ Service account key not found at ${SERVICE_ACCOUNT_PATH}`);
  console.error('Download from Firebase Console > Project Settings > Service Accounts > Generate New Private Key');
  process.exit(1);
}

const app = initializeApp({
  credential: cert(SERVICE_ACCOUNT_PATH),
});

const db = getFirestore(app);

async function exportCollection(collectionName, outputFile) {
  console.log(`📥 Exporting ${collectionName}...`);
  const snapshot = await db.collection(collectionName).get();
  const data = [];
  snapshot.docs.forEach(doc => {
    data.push({ id: doc.id, ...doc.data() });
  });
  fs.writeFileSync(path.join(OUTPUT_DIR, outputFile), JSON.stringify(data, null, 2));
  console.log(`  ✅ Exported ${data.length} documents to ${outputFile}`);
  return data;
}

async function main() {
  // Create output directory
  if (!fs.existsSync(OUTPUT_DIR)) {
    fs.mkdirSync(OUTPUT_DIR, { recursive: true });
  }

  console.log('🔄 Starting Firestore backup...\n');

  await exportCollection('spots', 'spots.json');
  await exportCollection('reports', 'reports.json');
  await exportCollection('areas', 'areas.json');
  await exportCollection('users', 'users.json');

  console.log('\n✅ Backup complete! Files saved to:', OUTPUT_DIR);
  console.log('\nNext steps:');
  console.log('1. Create spots.csv from spots.json with area mappings');
  console.log('2. Run: node migrate-spots-to-areas.js');
  console.log('3. Deploy firestore.rules to Firebase Console');

  process.exit(0);
}

main().catch(err => {
  console.error('❌ Export failed:', err);
  process.exit(1);
});