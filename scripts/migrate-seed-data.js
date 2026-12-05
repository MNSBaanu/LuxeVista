// One-time migration for rooms, services and attractions seeded with field names the app
// doesn't read. Keys that only differ by surrounding spaces (e.g. "price ") are matched too.
//
//   rooms:        price -> pricePerNight, beds -> maxOccupancy,
//                 status -> isAvailable (true only for "available"-like values), imageURL -> imageUrl
//   services:     isAvailable / status -> available, "description " -> description
//   attractions:  imageUrl -> imageURL, "location " -> location
//
// It signs in as an Admin account (email and password are typed at the prompt, never stored)
// and writes through the normal security rules. A field the app already uses is never overwritten,
// and the old fields are left in place.
//
// Usage (from this folder):
//   npm install
//   node migrate-seed-data.js            dry run: prints the changes, writes nothing
//   node migrate-seed-data.js --apply    writes the changes

const fs = require('fs');
const path = require('path');
const readline = require('readline');
const { initializeApp } = require('firebase/app');
const { getAuth, signInWithEmailAndPassword, signOut } = require('firebase/auth');
const { getFirestore, collection, getDocs, doc, getDoc, writeBatch } = require('firebase/firestore');

const APPLY = process.argv.includes('--apply');
const AVAILABLE_WORDS = ['available', 'vacant', 'free', 'open'];

function firebaseConfig() {
  const file = path.join(__dirname, '..', 'app', 'google-services.json');
  const json = JSON.parse(fs.readFileSync(file, 'utf8'));
  return {
    apiKey: json.client[0].api_key[0].current_key,
    projectId: json.project_info.project_id,
  };
}

function ask(question, hidden = false) {
  return new Promise((resolve) => {
    const rl = readline.createInterface({ input: process.stdin, output: process.stdout, terminal: true });
    if (hidden) {
      rl._writeToOutput = (s) => rl.output.write(s.includes(question) ? s : '*');
    }
    rl.question(question, (answer) => {
      rl.close();
      if (hidden) process.stdout.write('\n');
      resolve(answer);
    });
  });
}

// Returns the value of a field, also matching keys that differ only by surrounding spaces.
function oldValue(data, name) {
  const key = Object.keys(data).find((k) => k.trim() === name);
  return key === undefined ? undefined : data[key];
}

function toNumber(value) {
  const n = typeof value === 'number' ? value : parseFloat(String(value).replace(/[^0-9.]/g, ''));
  return Number.isFinite(n) ? n : undefined;
}

function toAvailable(status) {
  if (typeof status === 'boolean') return status;
  if (typeof status === 'string') return AVAILABLE_WORDS.includes(status.trim().toLowerCase());
  return undefined;
}

const toText = (v) => (typeof v === 'string' && v.trim() ? v.trim() : undefined);
const toWholeNumber = (v) => { const n = toNumber(v); return n === undefined ? undefined : Math.round(n); };

// collection -> [field the app reads, old field names to take it from (first found wins), converter]
const PLANS = {
  rooms: [
    ['pricePerNight', ['price'], toNumber],
    ['maxOccupancy', ['beds'], toWholeNumber],
    ['isAvailable', ['status'], toAvailable],
    ['imageUrl', ['imageURL'], toText],
  ],
  services: [
    ['available', ['isAvailable', 'status'], toAvailable],
    ['description', ['description'], toText],
  ],
  attractions: [
    ['imageURL', ['imageUrl'], toText],
    ['location', ['location'], toText],
  ],
};

function changesFor(collectionName, data) {
  const changes = {};
  const problems = [];
  for (const [target, sources, convert] of PLANS[collectionName]) {
    if (data[target] !== undefined) continue;
    const source = sources.find((name) => oldValue(data, name) !== undefined);
    if (source === undefined) continue;
    const raw = oldValue(data, source);
    const converted = convert(raw);
    if (converted === undefined) problems.push(`${source}=${JSON.stringify(raw)} could not be converted`);
    else changes[target] = converted;
  }
  return { changes, problems };
}

async function main() {
  const app = initializeApp(firebaseConfig());
  const auth = getAuth(app);
  const db = getFirestore(app);

  console.log(APPLY ? 'APPLY mode: changes will be written.' : 'DRY RUN: nothing will be written. Rerun with --apply to write.');
  const email = (await ask('Admin email: ')).trim();
  const password = await ask('Admin password: ', true);
  const { user } = await signInWithEmailAndPassword(auth, email, password);

  const profile = await getDoc(doc(db, 'users', user.uid));
  if (!profile.exists() || profile.data().role !== 'Admin') {
    throw new Error('This account is not an Admin. Set users/<uid>.role to "Admin" in the Firebase console first.');
  }

  const batch = writeBatch(db);
  let changed = 0;
  for (const collectionName of Object.keys(PLANS)) {
    const snapshot = await getDocs(collection(db, collectionName));
    console.log(`\n${collectionName} (${snapshot.size})`);
    for (const item of snapshot.docs) {
      const data = item.data();
      const { changes, problems } = changesFor(collectionName, data);
      const name = data.name ?? data.title ?? oldValue(data, 'roomNumber') ?? 'unnamed';
      const label = `${item.id} (${name})`;
      if (Object.keys(changes).length === 0 && problems.length === 0) {
        console.log(`  ok        ${label}`);
        continue;
      }
      if (Object.keys(changes).length > 0) {
        changed++;
        batch.update(item.ref, changes);
        console.log(`  update    ${label}: ${JSON.stringify(changes)}`);
      }
      for (const p of problems) console.log(`  CHECK     ${label}: ${p}`);
    }
  }

  console.log(`\n${changed} documents to update.`);
  if (APPLY && changed > 0) {
    await batch.commit();
    console.log('Done: changes written.');
  }
  await signOut(auth);
}

if (require.main !== module) {
  module.exports = { changesFor };
  return;
}

main()
  .then(() => process.exit(0))
  .catch((e) => {
    console.error(`\nFailed: ${e.message}`);
    process.exit(1);
  });
