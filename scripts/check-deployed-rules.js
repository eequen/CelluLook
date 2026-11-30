// Prints the Firestore rules that are live in Firebase, to compare with firestore.rules.
// Usage (from the project root): node scripts/check-deployed-rules.js
const path = require('path');
const { GoogleAuth } = require('google-auth-library');

(async () => {
  const auth = new GoogleAuth({
    keyFilename: path.join(__dirname, '..', 'serviceAccountKey.json'),
    scopes: ['https://www.googleapis.com/auth/cloud-platform'],
  });
  const token = await auth.getAccessToken();
  const base = 'https://firebaserules.googleapis.com/v1/projects/wifind-696a3';
  const rel = await (await fetch(`${base}/releases`, {
    headers: { Authorization: `Bearer ${token}` },
  })).json();
  console.log('releases:', JSON.stringify(rel, null, 2).slice(0, 2000));
  const active = (rel.releases || [])[0];
  if (active) {
    const rs = await (await fetch(`${base}/rulesets/${active.rulesetName.split('/').pop()}`, {
      headers: { Authorization: `Bearer ${token}` },
    })).json();
    console.log('ruleset:', JSON.stringify(rs, null, 2).slice(0, 6000));
  }
})().catch((e) => { console.error(e); process.exit(1); });
