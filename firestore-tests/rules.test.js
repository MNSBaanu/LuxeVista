const fs = require('fs');
const path = require('path');
const { initializeTestEnvironment, assertSucceeds, assertFails } = require('@firebase/rules-unit-testing');
const { doc, setDoc, getDoc, updateDoc, deleteDoc, collection, query, where, getDocs, Timestamp, writeBatch, deleteField } = require('firebase/firestore');

const DAY = 24 * 60 * 60 * 1000;
let env;

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-luxevista',
    firestore: { rules: fs.readFileSync(path.join(__dirname, '..', 'firestore.rules'), 'utf8') },
  });
});
after(async () => env.cleanup());

beforeEach(async () => {
  await env.clearFirestore();
  await env.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await setDoc(doc(db, 'users/admin1'), { email: 'a@x.com', role: 'Admin', username: 'admin' });
    await setDoc(doc(db, 'users/guest1'), { email: 'g1@x.com', role: 'Guest', username: 'g1' });
    await setDoc(doc(db, 'users/guest2'), { email: 'g2@x.com', role: 'Guest', username: 'g2' });
    await setDoc(doc(db, 'rooms/room1'), { name: 'Deluxe', pricePerNight: 15000, isAvailable: true });
    await setDoc(doc(db, 'services/spa1'), { name: 'Spa', price: 5000, available: true });
    await setDoc(doc(db, 'bookings/b1'), bookingData({ id: 'b1', userId: 'guest1' }));
    await setDoc(doc(db, 'rooms/held1'), { name: 'Suite', pricePerNight: 20000, isAvailable: false, heldBy: 'b1' });
    await setDoc(doc(db, 'rooms/legacy1'), { name: 'Old', pricePerNight: 10000, isAvailable: false });
  });
});

const admin = () => env.authenticatedContext('admin1').firestore();
const guest = () => env.authenticatedContext('guest1').firestore();
const guest2 = () => env.authenticatedContext('guest2').firestore();
const anon = () => env.unauthenticatedContext().firestore();

function bookingData(overrides = {}) {
  const start = new Date(2030, 0, 10, 9, 30);
  const end = new Date(start.getTime() + 3 * DAY);
  return {
    id: 'b-new', userId: 'guest1', itemId: 'room1', itemType: 'room', itemName: 'Deluxe',
    startDate: Timestamp.fromDate(start), endDate: Timestamp.fromDate(end),
    totalPrice: 45000, status: 'pending', createdAt: Timestamp.now(), ...overrides,
  };
}

// The app's write: create the booking and lock its room/service in one batch.
function book(db, data, { lock = true, heldBy } = {}) {
  const batch = writeBatch(db);
  batch.set(doc(db, `bookings/${data.id}`), data);
  if (lock) {
    const coll = data.itemType === 'service' ? 'services' : 'rooms';
    const field = data.itemType === 'service' ? 'available' : 'isAvailable';
    batch.update(doc(db, `${coll}/${data.itemId}`), { [field]: false, heldBy: heldBy ?? data.id });
  }
  return batch.commit();
}

// The app's write: end a booking and release the item it holds in one batch.
function endBooking(db, bookingId, status, itemPath) {
  const batch = writeBatch(db);
  batch.update(doc(db, `bookings/${bookingId}`), { status });
  batch.update(doc(db, itemPath), { isAvailable: true, heldBy: deleteField() });
  return batch.commit();
}

describe('users', () => {
  it('lets a new user register as Guest', async () => {
    await assertSucceeds(setDoc(doc(env.authenticatedContext('new1').firestore(), 'users/new1'),
      { email: 'n@x.com', role: 'Guest', username: 'n' }));
  });
  it('blocks registering as Admin', async () => {
    await assertFails(setDoc(doc(env.authenticatedContext('new1').firestore(), 'users/new1'),
      { email: 'n@x.com', role: 'Admin', username: 'n' }));
  });
  it('blocks registering someone else', async () => {
    await assertFails(setDoc(doc(guest(), 'users/guest2x'), { email: 'n@x.com', role: 'Guest', username: 'n' }));
  });
  it('blocks a guest promoting themselves to Admin', async () => {
    await assertFails(updateDoc(doc(guest(), 'users/guest1'), { role: 'Admin' }));
  });
  it('lets a guest update their own photo', async () => {
    await assertSucceeds(updateDoc(doc(guest(), 'users/guest1'), { imageUrl: 'https://img/x.jpg' }));
  });
  it('blocks reading other users but allows own profile and admin', async () => {
    await assertSucceeds(getDoc(doc(guest(), 'users/guest1')));
    await assertFails(getDoc(doc(guest(), 'users/guest2')));
    await assertSucceeds(getDoc(doc(admin(), 'users/guest2')));
  });
  it('lets an admin list guests', async () => {
    await assertSucceeds(getDocs(query(collection(admin(), 'users'), where('role', '==', 'Guest'))));
    await assertFails(getDocs(query(collection(guest(), 'users'), where('role', '==', 'Guest'))));
  });
});

describe('rooms, services, attractions', () => {
  it('requires sign-in to read', async () => {
    await assertFails(getDoc(doc(anon(), 'rooms/room1')));
    await assertSucceeds(getDoc(doc(guest(), 'rooms/room1')));
  });
  it('only admins create, edit or delete rooms', async () => {
    await assertFails(setDoc(doc(guest(), 'rooms/r2'), { name: 'x', pricePerNight: 1, isAvailable: true }));
    await assertSucceeds(setDoc(doc(admin(), 'rooms/r2'), { name: 'x', pricePerNight: 1, isAvailable: true }));
    await assertFails(updateDoc(doc(guest(), 'rooms/room1'), { pricePerNight: 1 }));
    await assertFails(deleteDoc(doc(guest(), 'rooms/room1')));
    await assertSucceeds(deleteDoc(doc(admin(), 'rooms/room1')));
  });
  it('blocks a guest flipping availability outside a booking write', async () => {
    await assertFails(updateDoc(doc(guest(), 'rooms/room1'), { isAvailable: false }));
    await assertFails(updateDoc(doc(guest(), 'rooms/room1'), { isAvailable: false, heldBy: 'b1' }));
    await assertFails(updateDoc(doc(guest(), 'services/spa1'), { available: false }));
    await assertFails(updateDoc(doc(guest(), 'rooms/held1'), { isAvailable: true, heldBy: deleteField() }));
    await assertFails(updateDoc(doc(guest(), 'services/spa1'), { price: 1 }));
  });
  it('only admins write attractions', async () => {
    await assertFails(setDoc(doc(guest(), 'attractions/a1'), { title: 'Pool' }));
    await assertSucceeds(setDoc(doc(admin(), 'attractions/a1'), { title: 'Pool' }));
    await assertSucceeds(getDoc(doc(guest(), 'attractions/a1')));
  });
});

describe('bookings', () => {
  it('lets a guest book a room at the real price', async () => {
    await assertSucceeds(book(guest(), bookingData()));
  });
  it('blocks a wrong room price', async () => {
    await assertFails(book(guest(), bookingData({ totalPrice: 1 })));
  });
  it('blocks zero or negative nights', async () => {
    const start = new Date(2030, 0, 10);
    await assertFails(book(guest(), bookingData({
      startDate: Timestamp.fromDate(start), endDate: Timestamp.fromDate(start), totalPrice: 0 })));
  });
  it('accepts a booking that spans a DST change (23h day) the way the app prices it', async () => {
    const start = new Date(Date.UTC(2030, 2, 9, 12));
    const end = new Date(start.getTime() + 2 * DAY - 3600 * 1000); // 47h => 1 night
    await assertSucceeds(book(guest(), bookingData({
      startDate: Timestamp.fromDate(start), endDate: Timestamp.fromDate(end), totalPrice: 15000 })));
  });
  it('checks service price', async () => {
    const ok = bookingData({ itemId: 'spa1', itemType: 'service', itemName: 'Spa', totalPrice: 5000 });
    await assertFails(book(guest(), { ...ok, id: 'b-new2', totalPrice: 10 }));
    await assertSucceeds(book(guest(), ok));
  });
  it('blocks booking for someone else, unknown fields or a non-pending status', async () => {
    await assertFails(book(guest(), bookingData({ userId: 'guest2' })));
    await assertFails(book(guest(), bookingData({ extra: true })));
    await assertFails(book(guest(), bookingData({ status: 'approved' })));
    await assertFails(book(anon(), bookingData()));
  });
  it('blocks a booking that does not lock its item, or locks one already held', async () => {
    await assertFails(book(guest(), bookingData(), { lock: false }));
    await assertFails(book(guest(), bookingData(), { heldBy: 'someone-else' }));
    await assertFails(book(guest(), bookingData({ itemId: 'held1', totalPrice: 60000 })));
    const db = guest();
    const batch = writeBatch(db);
    batch.set(doc(db, 'bookings/b-other'), bookingData({ id: 'b-new' }));
    batch.update(doc(db, 'rooms/room1'), { isAvailable: false, heldBy: 'b-other' });
    await assertFails(batch.commit());
  });
  it('blocks past dates, end before start, or a fake item name', async () => {
    const past = new Date(Date.now() - 3 * DAY);
    await assertFails(book(guest(), bookingData({
      startDate: Timestamp.fromDate(past), endDate: Timestamp.fromDate(new Date(past.getTime() + 3 * DAY)) })));
    const svc = { itemId: 'spa1', itemType: 'service', itemName: 'Spa', totalPrice: 5000 };
    const start = new Date(2030, 0, 10, 9, 30);
    await assertFails(book(guest(), bookingData({ ...svc,
      startDate: Timestamp.fromDate(start), endDate: Timestamp.fromDate(start) })));
    await assertFails(book(guest(), bookingData({ itemName: 'Presidential Suite' })));
  });
  it('lets guests read only their own bookings', async () => {
    await assertSucceeds(getDoc(doc(guest(), 'bookings/b1')));
    await assertFails(getDoc(doc(guest2(), 'bookings/b1')));
    await assertSucceeds(getDocs(query(collection(guest(), 'bookings'), where('userId', '==', 'guest1'))));
    await assertFails(getDocs(collection(guest(), 'bookings')));
    await assertSucceeds(getDocs(collection(admin(), 'bookings')));
  });
  it('lets a guest cancel their own booking but nothing else', async () => {
    await assertSucceeds(updateDoc(doc(guest(), 'bookings/b1'), { status: 'cancelled' }));
    await assertFails(updateDoc(doc(guest(), 'bookings/b1'), { status: 'approved' }));
    await assertFails(updateDoc(doc(guest(), 'bookings/b1'), { totalPrice: 1 }));
    await assertFails(updateDoc(doc(guest2(), 'bookings/b1'), { status: 'cancelled' }));
  });
  it('lets a guest cancel and release the item their booking holds', async () => {
    await assertFails(endBooking(guest2(), 'b1', 'cancelled', 'rooms/held1'));
    await assertSucceeds(endBooking(guest(), 'b1', 'cancelled', 'rooms/held1'));
  });
  it('blocks a guest releasing an item held by a booking that has not ended', async () => {
    const db = guest();
    const batch = writeBatch(db);
    batch.update(doc(db, 'rooms/held1'), { isAvailable: true, heldBy: deleteField() });
    await assertFails(batch.commit());
  });
  it('lets only admins release an item locked by an older app version', async () => {
    await assertFails(endBooking(guest(), 'b1', 'cancelled', 'rooms/legacy1'));
    await assertSucceeds(endBooking(admin(), 'b1', 'rejected', 'rooms/legacy1'));
  });
  it('lets admins check out an approved booking and free the item', async () => {
    await assertSucceeds(updateDoc(doc(admin(), 'bookings/b1'), { status: 'approved' }));
    await assertSucceeds(endBooking(admin(), 'b1', 'completed', 'rooms/held1'));
  });
  it('lets admins approve, reject and delete', async () => {
    await assertSucceeds(updateDoc(doc(admin(), 'bookings/b1'), { status: 'approved' }));
    await assertSucceeds(updateDoc(doc(admin(), 'bookings/b1'), { status: 'rejected' }));
    await assertFails(deleteDoc(doc(guest(), 'bookings/b1')));
    await assertSucceeds(deleteDoc(doc(admin(), 'bookings/b1')));
  });
});

describe('everything else', () => {
  it('is denied by default', async () => {
    await assertFails(getDoc(doc(admin(), 'secrets/s1')));
    await assertFails(setDoc(doc(admin(), 'secrets/s1'), { a: 1 }));
  });
});
