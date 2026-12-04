// One-time migration for rooms seeded with the old field names.
//
//   price / "price "  -> pricePerNight
//   beds              -> maxOccupancy
//   status            -> isAvailable (true only for "available"-like values)
//   imageURL          -> imageUrl
//
// It signs in as an Admin account (email and password are typed at the prompt, never stored)
// and writes through the normal security rules. A field the app already uses is never overwritten,
// and the old fields are left in place.
//
// Usage (from this folder):
//   npm install
//   node migrate-rooms.js            dry run: prints the changes, writes nothing
//   node migrate-rooms.js --apply    writes the changes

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

function changesFor(data) {
  const changes = {};
  const problems = [];
  const plan = [
    ['pricePerNight', 'price', toNumber],
    ['maxOccupancy', 'beds', (v) => { const n = toNumber(v); return n === undefined ? undefined : Math.round(n); }],
    ['isAvailable', 'status', toAvailable],
    ['imageUrl', 'imageURL', (v) => (typeof v === 'string' && v.trim() ? v.trim() : undefined)],
  ];
  for (const [target, source, convert] of plan) {
    if (data[target] !== undefined) continue;
    const raw = oldValue(data, source);
    if (raw === undefined) continue;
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

  const rooms = await getDocs(collection(db, 'rooms'));
  const batch = writeBatch(db);
  let changed = 0;
  for (const room of rooms.docs) {
    const data = room.data();
    const { changes, problems } = changesFor(data);
    const label = `${room.id} (${data.name ?? oldValue(data, 'roomNumber') ?? 'unnamed'})`;
    if (Object.keys(changes).length === 0 && problems.length === 0) {
      console.log(`  ok        ${label}`);
      continue;
    }
    if (Object.keys(changes).length > 0) {
      changed++;
      batch.update(room.ref, changes);
      console.log(`  update    ${label}: ${JSON.stringify(changes)}`);
    }
    for (const p of problems) console.log(`  CHECK     ${label}: ${p}`);
  }

  console.log(`\n${rooms.size} rooms, ${changed} to update.`);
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
