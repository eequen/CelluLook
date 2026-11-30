/**
 * One-time repair: reports created before the spot-ID migration still carry
 * old human-readable spotIds. Map them to the current Firestore spot IDs so
 * they appear in History with the right name and count toward spot ratings.
 *
 * Usage: node fix-orphan-reports.js
 */
const { initializeApp, cert } = require('firebase-admin/app');
const { getFirestore } = require('firebase-admin/firestore');
const fs = require('fs');

if (!fs.existsSync('./serviceAccountKey.json')) {
  console.error('serviceAccountKey.json not found');
  process.exit(1);
}

const app = initializeApp({ credential: cert('./serviceAccountKey.json') });
const db = getFirestore(app);

const mapping = {
  'library': 'BORVbDQX1GeVZiX84Ycd',        // Library
  'student-lounge': '3K8uHWRRoPV1o1Jqgd4D', // Student Lounge
  'rgr': 'V5lc3pF4EZhkrh8DwH8z',            // RGR Building
  'cics-lab-2': 'riYDRUGGlK8GwppfLRFx',     // CICS Building
};

(async () => {
  let total = 0;
  for (const [oldId, newId] of Object.entries(mapping)) {
    const snap = await db.collection('reports').where('spotId', '==', oldId).get();
    for (const doc of snap.docs) {
      await doc.ref.update({ spotId: newId });
      total++;
    }
    console.log(`${oldId} -> ${newId}: ${snap.size} report(s)`);
  }
  console.log(`Total updated: ${total}`);
})().catch((e) => { console.error(e); process.exit(1); });
