const { test, before, after, beforeEach } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'gen-lang-client-0115014745';
const ADMIN_EMAIL = 'shiponroy079@gmail.com';
const ADMIN_UID = 'admin_uid_1';
const PATIENT_UID = 'patient_uid_1';
const OTHER_UID = 'patient_uid_2';

let testEnv;

function tsNow() {
  return new Date(Date.now() - 1000);
}

function makeDoctor(overrides = {}) {
  return {
    name: 'ডা. করিম উদ্দিন',
    degree: 'MBBS, FCPS',
    specialty: 'মেডিসিন',
    bmdcNumber: 'A-12345',
    hospital: 'মাইজদী হাসপাতাল',
    chamber: 'চেম্বার ১',
    address: 'মাইজদী কোর্ট',
    upazila: 'নোয়াখালী সদর (মাইজদী)',
    sittingDays: 'শনি - বৃহঃ',
    scheduleTime: 'বিকাল ৪টা - রাত ৮টা',
    fee: 800,
    commission: 100,
    phone: '01711111111',
    photoUrl: '',
    active: true,
    createdAt: tsNow(),
    updatedAt: tsNow(),
    ...overrides,
  };
}

function makePatient(uid = PATIENT_UID, overrides = {}) {
  return {
    userId: uid,
    name: 'রহিম মিয়া',
    mobile: '01812345678',
    nid: '1234567890',
    age: 32,
    gender: 'পুরুষ',
    district: 'নোয়াখালী',
    upazila: 'নোয়াখালী সদর (মাইজদী)',
    address: 'মাইজদী বাজার',
    purpose: 'জ্বর ও কাশি দেখানোর জন্য',
    blocked: false,
    createdAt: tsNow(),
    updatedAt: tsNow(),
    ...overrides,
  };
}

function makeBooking(uid = PATIENT_UID, overrides = {}) {
  return {
    userId: uid,
    serialNumber: 'SL-001',
    patientId: uid,
    patientName: 'রহিম মিয়া',
    patientMobile: '01812345678',
    doctorId: 'doc_1',
    doctorName: 'ডা. করিম উদ্দিন',
    doctorSpecialty: 'মেডিসিন',
    hospitalName: 'মাইজদী হাসপাতাল',
    date: '2026-12-31',
    problemDescription: 'তিন দিন ধরে জ্বর',
    fee: 800,
    commission: 100,
    paymentMethod: 'চেম্বারে পেমেন্ট',
    transactionId: '',
    status: 'আবেদন এসেছে',
    createdAt: tsNow(),
    updatedAt: tsNow(),
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync('firestore.rules', 'utf8');
  const [host, port] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host,
      port: Number(port),
    },
  });
});

after(async () => {
  await testEnv?.cleanup();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

function adminCtx() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function patientCtx(uid = PATIENT_UID) {
  return testEnv.authenticatedContext(uid, {
    email: `${uid}@example.com`,
    email_verified: true,
  });
}

test('unauthenticated users cannot read or write any collection', async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection('doctors').doc('doc_1').get());
  await assertFails(db.collection('patients').doc(PATIENT_UID).get());
  await assertFails(db.collection('bookings').doc('b_1').get());
  await assertFails(db.collection('public_settings').doc('app').get());
  await assertFails(db.collection('doctors').doc('doc_1').set(makeDoctor()));
});

test('admin can manage doctors, inactive doctors hidden from patients', async () => {
  const aDb = adminCtx().firestore();
  const pDb = patientCtx().firestore();

  await assertSucceeds(aDb.collection('doctors').doc('doc_active').set(makeDoctor({ active: true })));
  await assertSucceeds(aDb.collection('doctors').doc('doc_inactive').set(makeDoctor({ active: false })));

  // Patient cannot write doctor
  await assertFails(pDb.collection('doctors').doc('doc_bad').set(makeDoctor()));

  // Patient can read active doctor, cannot read inactive doctor
  await assertSucceeds(pDb.collection('doctors').doc('doc_active').get());
  await assertFails(pDb.collection('doctors').doc('doc_inactive').get());

  // Patient filtered list succeeds; unfiltered list fails
  await assertSucceeds(pDb.collection('doctors').where('active', '==', true).get());
  await assertFails(pDb.collection('doctors').get());

  // Admin can list all doctors including inactive
  await assertSucceeds(aDb.collection('doctors').get());
});

test('unverified bootstrap email is NOT treated as admin', async () => {
  const unverifiedDb = testEnv.authenticatedContext('fake_admin', {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(unverifiedDb.collection('doctors').doc('doc_1').set(makeDoctor()));
  await assertFails(unverifiedDb.collection('patients').get());
});

test('patients can register own profile, cannot self-block or list others', async () => {
  const pDb = patientCtx(PATIENT_UID).firestore();
  const otherDb = patientCtx(OTHER_UID).firestore();
  const aDb = adminCtx().firestore();

  // Cannot register with blocked=true
  await assertFails(pDb.collection('patients').doc(PATIENT_UID).set(makePatient(PATIENT_UID, { blocked: true })));

  // Valid registration succeeds
  await assertSucceeds(pDb.collection('patients').doc(PATIENT_UID).set(makePatient(PATIENT_UID)));

  // Owner can read own profile; other patient cannot
  await assertSucceeds(pDb.collection('patients').doc(PATIENT_UID).get());
  await assertFails(otherDb.collection('patients').doc(PATIENT_UID).get());

  // Patient cannot list patients collection; admin can
  await assertFails(pDb.collection('patients').get());
  await assertSucceeds(aDb.collection('patients').get());

  // Patient cannot change blocked flag; admin can
  await assertFails(pDb.collection('patients').doc(PATIENT_UID).update({ blocked: true, updatedAt: tsNow() }));
  await assertSucceeds(aDb.collection('patients').doc(PATIENT_UID).update({ blocked: true, updatedAt: tsNow() }));
});

test('booking flow: patient creates, cancels pending, cannot self-confirm or create when blocked', async () => {
  const aDb = adminCtx().firestore();
  const pDb = patientCtx(PATIENT_UID).firestore();
  const otherDb = patientCtx(OTHER_UID).firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const sDb = ctx.firestore();
    await sDb.collection('doctors').doc('doc_1').set(makeDoctor());
    await sDb.collection('patients').doc(PATIENT_UID).set(makePatient(PATIENT_UID));
    await sDb.collection('public_settings').doc('app').set({
      appName: 'নোয়াখালী স্বাস্থ্যসেবা',
      commissionPerSerial: 50,
      chamberPaymentEnabled: true,
      bkashEnabled: true,
      nagadEnabled: true,
      rocketEnabled: false,
      showDiseasesSection: true,
      showHospitalsSection: true,
      showCallButton: true,
      allowPatientCancel: true,
      updatedAt: tsNow(),
    });
  });

  // Cannot create booking with non-pending status
  await assertFails(pDb.collection('bookings').doc('b_bad').set(makeBooking(PATIENT_UID, { status: 'কনফার্ম' })));

  // Cannot create booking for nonexistent doctor
  await assertFails(pDb.collection('bookings').doc('b_nodoc').set(makeBooking(PATIENT_UID, { doctorId: 'missing' })));

  // Valid booking succeeds
  await assertSucceeds(pDb.collection('bookings').doc('b_1').set(makeBooking(PATIENT_UID)));

  // Other patient cannot read or list
  await assertFails(otherDb.collection('bookings').doc('b_1').get());
  await assertFails(pDb.collection('bookings').get());
  await assertSucceeds(pDb.collection('bookings').where('userId', '==', PATIENT_UID).get());
  await assertSucceeds(aDb.collection('bookings').get());

  // Patient cannot self-confirm
  await assertFails(pDb.collection('bookings').doc('b_1').update({ status: 'কনফার্ম', updatedAt: tsNow() }));

  // Patient can cancel own pending booking
  await assertSucceeds(pDb.collection('bookings').doc('b_1').update({ status: 'বাতিল', updatedAt: tsNow() }));

  // Admin can confirm booking
  await assertSucceeds(aDb.collection('bookings').doc('b_1').update({ status: 'কনফার্ম', updatedAt: tsNow() }));

  // Blocked patient cannot create new booking
  await assertSucceeds(aDb.collection('patients').doc(PATIENT_UID).update({ blocked: true, updatedAt: tsNow() }));
  await assertFails(pDb.collection('bookings').doc('b_2').set(makeBooking(PATIENT_UID)));
});

test('counters enforce +1 sequential increments only', async () => {
  const pDb = patientCtx().firestore();
  await assertFails(pDb.collection('counters').doc('bookings').set({ lastNumber: 5, updatedAt: tsNow() }));
  await assertSucceeds(pDb.collection('counters').doc('bookings').set({ lastNumber: 1, updatedAt: tsNow() }));
  await assertFails(pDb.collection('counters').doc('bookings').update({ lastNumber: 3, updatedAt: tsNow() }));
  await assertSucceeds(pDb.collection('counters').doc('bookings').update({ lastNumber: 2, updatedAt: tsNow() }));
});

test('private_settings restricted strictly to admins', async () => {
  const aDb = adminCtx().firestore();
  const pDb = patientCtx().firestore();

  await assertSucceeds(aDb.collection('private_settings').doc('admin').set({
    adminPasswordHash: 'abc123hash',
    updatedAt: tsNow(),
  }));
  await assertFails(pDb.collection('private_settings').doc('admin').get());
  await assertSucceeds(aDb.collection('private_settings').doc('admin').get());
});
