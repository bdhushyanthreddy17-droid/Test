const test = require('node:test');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'gen-lang-client-0292775864';
const DATABASE_ID = 'ai-studio-android-raithuse-b833be75-4187-4b4a-abed-a67fac74ba79';
const RULES = fs.readFileSync('firestore.rules', 'utf8');

const FARMER_A = 'farmer_a_uid';
const FARMER_B = 'farmer_b_uid';
const BUYER_A = 'buyer_a_uid';
const BUYER_B = 'buyer_b_uid';

function nowTs() {
  return new Date(Date.now() - 1000);
}

function futureTs() {
  return new Date(Date.now() + 3600 * 1000);
}

function validUser(uid, role = 'FARMER', overrides = {}) {
  const ts = nowTs();
  return {
    userId: uid,
    fullName: role === 'FARMER' ? 'Ramesh Reddy' : 'Suresh Traders',
    role,
    mobileNumber: '9876543210',
    village: 'Tirupati, Andhra Pradesh',
    aadhaarLast4: '1234',
    aadhaarHash: 'a'.repeat(64),
    aadhaarVerified: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validProduct(farmerId, cropCategory = 'PADDY', overrides = {}) {
  const ts = nowTs();
  return {
    farmerId,
    farmerName: 'Ramesh Reddy',
    cropCategory,
    title: cropCategory === 'MIRCHI' ? 'Guntur Teja Mirchi' : cropCategory === 'MANGO' ? 'Banganapalli Mango' : 'BPT Sona Masoori Paddy',
    titleTe: 'తాజా పంట',
    pricePerKg: cropCategory === 'MIRCHI' ? 180 : cropCategory === 'MANGO' ? 95 : 42,
    quantityKg: 500,
    village: 'Chandragiri',
    status: 'AVAILABLE',
    description: 'Fresh harvest near Tirupati',
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validOrder(buyerId, farmerId, productId, cropCategory = 'PADDY', unitPrice = 42, quantityKg = 100, overrides = {}) {
  const ts = nowTs();
  return {
    buyerId,
    buyerName: 'Suresh Traders',
    farmerId,
    productId,
    productTitle: 'BPT Sona Masoori Paddy',
    cropCategory,
    quantityKg,
    unitPrice,
    totalAmount: unitPrice * quantityKg,
    deliveryVillage: 'Renigunta',
    status: 'PLACED',
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

let testEnv;

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      databaseId: DATABASE_ID,
      rules: RULES,
      host: '127.0.0.1',
      port: 8085,
    },
  });
});

test.after(async () => {
  if (testEnv) await testEnv.cleanup();
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

async function seedBaseData() {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection('users').doc(FARMER_A).set(validUser(FARMER_A, 'FARMER'));
    await db.collection('users').doc(FARMER_B).set(validUser(FARMER_B, 'FARMER', { fullName: 'Venkat Naidu' }));
    await db.collection('users').doc(BUYER_A).set(validUser(BUYER_A, 'BUYER'));
    await db.collection('users').doc(BUYER_B).set(validUser(BUYER_B, 'BUYER', { fullName: 'Lakshmi Mills' }));

    await db.collection('products').doc('prod_paddy').set(validProduct(FARMER_A, 'PADDY'));
    await db.collection('products').doc('prod_mirchi').set(validProduct(FARMER_A, 'MIRCHI'));
    await db.collection('products').doc('prod_mango').set(validProduct(FARMER_B, 'MANGO'));
    await db.collection('products').doc('prod_sold_out').set(validProduct(FARMER_A, 'PADDY', { status: 'SOLD_OUT', quantityKg: 0 }));

    await db.collection('orders').doc('order_1').set(validOrder(BUYER_A, FARMER_A, 'prod_paddy', 'PADDY', 42, 100));
  });
}

test('Unauthenticated users are denied reads and writes across all collections', async () => {
  await seedBaseData();
  const anon = testEnv.unauthenticatedContext().firestore();

  await assertFails(anon.collection('users').doc(FARMER_A).get());
  await assertFails(anon.collection('users').get());
  await assertFails(anon.collection('products').doc('prod_paddy').get());
  await assertFails(anon.collection('products').where('status', '==', 'AVAILABLE').get());
  await assertFails(anon.collection('orders').doc('order_1').get());
  await assertFails(anon.collection('users').doc('new_u').set(validUser('new_u', 'BUYER')));
});

test('User profile: owner can register/read/update/delete; role & createdAt immutable; cross-user denied', async () => {
  await seedBaseData();
  const farmerDb = testEnv.authenticatedContext(FARMER_A).firestore();
  const otherDb = testEnv.authenticatedContext(BUYER_A).firestore();
  const newUid = 'new_farmer_uid';
  const newDb = testEnv.authenticatedContext(newUid).firestore();

  // Registration create succeeds
  await assertSucceeds(newDb.collection('users').doc(newUid).set(validUser(newUid, 'FARMER')));

  // Reject mismatched path vs userId, invalid mobile, future timestamp, ghost field, or @DocumentId 'id'
  await assertFails(newDb.collection('users').doc('other_id').set(validUser('other_id', 'FARMER')));
  await assertFails(newDb.collection('users').doc(newUid).set(validUser(newUid, 'FARMER', { mobileNumber: '12345' })));
  await assertFails(newDb.collection('users').doc(newUid).set(validUser(newUid, 'FARMER', { createdAt: futureTs() })));
  await assertFails(newDb.collection('users').doc(newUid).set(validUser(newUid, 'FARMER', { isAdmin: true })));
  await assertFails(newDb.collection('users').doc(newUid).set(validUser(newUid, 'FARMER', { id: newUid })));

  // Owner read & scoped list succeed
  await assertSucceeds(farmerDb.collection('users').doc(FARMER_A).get());
  await assertSucceeds(farmerDb.collection('users').where('userId', '==', FARMER_A).get());

  // Cross-user read & blanket list denied
  await assertFails(otherDb.collection('users').doc(FARMER_A).get());
  await assertFails(otherDb.collection('users').get());

  // Owner update allowed fields succeeds
  await assertSucceeds(farmerDb.collection('users').doc(FARMER_A).update({
    village: 'Puttur, Andhra Pradesh',
    updatedAt: nowTs(),
  }));

  // Role escalation denied on update
  await assertFails(otherDb.collection('users').doc(BUYER_A).update({
    role: 'FARMER',
    updatedAt: nowTs(),
  }));

  // Immutable createdAt change denied
  await assertFails(farmerDb.collection('users').doc(FARMER_A).update({
    createdAt: new Date(Date.now() - 50000),
    updatedAt: nowTs(),
  }));

  // Owner delete succeeds; cross-user delete denied
  await assertFails(otherDb.collection('users').doc(FARMER_A).delete());
  await assertSucceeds(newDb.collection('users').doc(newUid).delete());
});

test('Products (paddy, mirchi, mango): farmers CRUD own; buyers can only read available; cross-farmer blocked', async () => {
  await seedBaseData();
  const farmerADb = testEnv.authenticatedContext(FARMER_A).firestore();
  const farmerBDb = testEnv.authenticatedContext(FARMER_B).firestore();
  const buyerADb = testEnv.authenticatedContext(BUYER_A).firestore();

  // Farmer A creates paddy, mirchi, mango
  await assertSucceeds(farmerADb.collection('products').doc('new_paddy').set(validProduct(FARMER_A, 'PADDY')));
  await assertSucceeds(farmerADb.collection('products').doc('new_mirchi').set(validProduct(FARMER_A, 'MIRCHI')));
  await assertSucceeds(farmerADb.collection('products').doc('new_mango').set(validProduct(FARMER_A, 'MANGO')));

  // Buyer CANNOT create a product
  await assertFails(buyerADb.collection('products').doc('buyer_fake').set(validProduct(BUYER_A, 'PADDY')));

  // Farmer A CANNOT spoof Farmer B's ID
  await assertFails(farmerADb.collection('products').doc('spoof').set(validProduct(FARMER_B, 'PADDY')));

  // Reject negative price, invalid category, ghost field
  await assertFails(farmerADb.collection('products').doc('bad_price').set(validProduct(FARMER_A, 'PADDY', { pricePerKg: -5 })));
  await assertFails(farmerADb.collection('products').doc('bad_cat').set(validProduct(FARMER_A, 'WHEAT')));
  await assertFails(farmerADb.collection('products').doc('ghost').set(validProduct(FARMER_A, 'PADDY', { phone: '9999999999' })));

  // Buyer can query AVAILABLE products and view individual available doc
  await assertSucceeds(buyerADb.collection('products').where('status', '==', 'AVAILABLE').get());
  await assertSucceeds(buyerADb.collection('products').doc('prod_paddy').get());

  // Buyer CANNOT run unfiltered list or view another farmer's SOLD_OUT item
  await assertFails(buyerADb.collection('products').get());
  await assertFails(buyerADb.collection('products').doc('prod_sold_out').get());

  // Owner farmer CAN view and query their own SOLD_OUT item
  await assertSucceeds(farmerADb.collection('products').where('farmerId', '==', FARMER_A).get());
  await assertSucceeds(farmerADb.collection('products').doc('prod_sold_out').get());

  // Farmer A updates & deletes own; Farmer B denied
  await assertSucceeds(farmerADb.collection('products').doc('prod_paddy').update({
    pricePerKg: 45,
    updatedAt: nowTs(),
  }));
  await assertFails(farmerBDb.collection('products').doc('prod_paddy').update({
    pricePerKg: 10,
    updatedAt: nowTs(),
  }));
  await assertFails(farmerBDb.collection('products').doc('prod_paddy').delete());
  await assertSucceeds(farmerADb.collection('products').doc('new_mango').delete());
});

test('Orders: strict parent verification, privacy isolation, status workflow & terminal state locks', async () => {
  await seedBaseData();
  const farmerADb = testEnv.authenticatedContext(FARMER_A).firestore();
  const farmerBDb = testEnv.authenticatedContext(FARMER_B).firestore();
  const buyerADb = testEnv.authenticatedContext(BUYER_A).firestore();
  const buyerBDb = testEnv.authenticatedContext(BUYER_B).firestore();

  // Valid buyer order succeeds
  await assertSucceeds(
    buyerADb.collection('orders').doc('order_mirchi').set(
      validOrder(BUYER_A, FARMER_A, 'prod_mirchi', 'MIRCHI', 180, 50)
    )
  );

  // Price tampering denied
  await assertFails(
    buyerADb.collection('orders').doc('order_tamper').set(
      validOrder(BUYER_A, FARMER_A, 'prod_mirchi', 'MIRCHI', 1, 50)
    )
  );

  // Ordering sold-out product or non-existent product denied
  await assertFails(
    buyerADb.collection('orders').doc('order_sold').set(
      validOrder(BUYER_A, FARMER_A, 'prod_sold_out', 'PADDY', 42, 10)
    )
  );
  await assertFails(
    buyerADb.collection('orders').doc('order_missing').set(
      validOrder(BUYER_A, FARMER_A, 'non_existent', 'PADDY', 42, 10)
    )
  );

  // Self-order denied
  await assertFails(
    farmerADb.collection('orders').doc('order_self').set(
      validOrder(FARMER_A, FARMER_A, 'prod_paddy', 'PADDY', 42, 10)
    )
  );

  // Cross-user privacy: Buyer B and Farmer B CANNOT read order_1
  await assertSucceeds(buyerADb.collection('orders').doc('order_1').get());
  await assertSucceeds(farmerADb.collection('orders').doc('order_1').get());
  await assertSucceeds(buyerADb.collection('orders').where('buyerId', '==', BUYER_A).get());
  await assertSucceeds(farmerADb.collection('orders').where('farmerId', '==', FARMER_A).get());

  await assertFails(buyerBDb.collection('orders').doc('order_1').get());
  await assertFails(farmerBDb.collection('orders').doc('order_1').get());
  await assertFails(buyerBDb.collection('orders').get());

  // Buyer CANNOT jump status to CONFIRMED/COMPLETED
  await assertFails(buyerADb.collection('orders').doc('order_1').update({
    status: 'CONFIRMED',
    updatedAt: nowTs(),
  }));

  // Farmer confirms -> completes; terminal state lock prevents re-opening
  await assertSucceeds(farmerADb.collection('orders').doc('order_1').update({
    status: 'CONFIRMED',
    updatedAt: nowTs(),
  }));
  // Buyer cannot cancel after farmer confirmed
  await assertFails(buyerADb.collection('orders').doc('order_1').update({
    status: 'CANCELLED',
    updatedAt: nowTs(),
  }));
  await assertSucceeds(farmerADb.collection('orders').doc('order_1').update({
    status: 'COMPLETED',
    updatedAt: nowTs(),
  }));
  await assertFails(farmerADb.collection('orders').doc('order_1').update({
    status: 'CANCELLED',
    updatedAt: nowTs(),
  }));

  // Buyer can cancel & delete a PLACED order they own
  await assertSucceeds(buyerADb.collection('orders').doc('order_mirchi').update({
    status: 'CANCELLED',
    updatedAt: nowTs(),
  }));
  // Cannot reopen cancelled order
  await assertFails(buyerADb.collection('orders').doc('order_mirchi').update({
    status: 'PLACED',
    updatedAt: nowTs(),
  }));
});

test('Login logs firewall: only masked/hashed verified OTP entries allowed; append-only and strictly owner-only', async () => {
  await seedBaseData();
  const farmerADb = testEnv.authenticatedContext(FARMER_A).firestore();
  const otherDb = testEnv.authenticatedContext(BUYER_A).firestore();
  const anonDb = testEnv.unauthenticatedContext().firestore();

  const validLog = {
    userId: FARMER_A,
    authMethod: 'AADHAAR_MOBILE_OTP',
    maskedAadhaar: 'XXXX-XXXX-4321',
    aadhaarHash: 'b'.repeat(64),
    maskedMobile: 'XXXXXX3210',
    otpVerified: true,
    createdAt: nowTs(),
  };

  // Owner can create & read own verified masked login log
  await assertSucceeds(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').doc('log_1').set(validLog));
  await assertSucceeds(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').doc('log_1').get());
  await assertSucceeds(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').get());

  // Firewall blocks raw Aadhaar, raw mobile, unverified flag, bad hash, ghost field, future timestamp
  await assertFails(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').doc('raw_aadhaar').set({
    ...validLog,
    maskedAadhaar: '234567894321',
  }));
  await assertFails(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').doc('raw_mobile').set({
    ...validLog,
    maskedMobile: '9876543210',
  }));
  await assertFails(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').doc('unverified').set({
    ...validLog,
    otpVerified: false,
  }));
  await assertFails(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').doc('bad_hash').set({
    ...validLog,
    aadhaarHash: 'not-a-sha256',
  }));
  await assertFails(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').doc('future_ts').set({
    ...validLog,
    createdAt: futureTs(),
  }));
  await assertFails(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').doc('ghost').set({
    ...validLog,
    rawOtp: '123456',
  }));

  // Firewall blocks updates and deletes (immutable audit trail)
  await assertFails(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').doc('log_1').update({
    maskedMobile: 'XXXXXX9999',
  }));
  await assertFails(farmerADb.collection('users').doc(FARMER_A).collection('loginLogs').doc('log_1').delete());

  // Firewall blocks other users and unauthenticated clients
  await assertFails(otherDb.collection('users').doc(FARMER_A).collection('loginLogs').doc('log_1').get());
  await assertFails(otherDb.collection('users').doc(FARMER_A).collection('loginLogs').get());
  await assertFails(otherDb.collection('users').doc(FARMER_A).collection('loginLogs').doc('spoof').set(validLog));
  await assertFails(anonDb.collection('users').doc(FARMER_A).collection('loginLogs').doc('log_1').get());

  // Firewall blocks forged aadhaarVerified=true without valid last4 and SHA-256 hash
  await assertFails(
    testEnv.authenticatedContext('forged_uid').firestore()
      .collection('users').doc('forged_uid')
      .set(validUser('forged_uid', 'FARMER', { aadhaarLast4: '', aadhaarHash: '', aadhaarVerified: true }))
  );

  // Firewall blocks anonymous provider tokens even when auth != null
  const anonymousProviderDb = testEnv.authenticatedContext('anon_uid', {
    firebase: { sign_in_provider: 'anonymous' },
  }).firestore();
  await assertFails(anonymousProviderDb.collection('products').where('status', '==', 'AVAILABLE').get());
  await assertFails(anonymousProviderDb.collection('users').doc('anon_uid').set(validUser('anon_uid', 'BUYER', { aadhaarLast4: '', aadhaarHash: '', aadhaarVerified: false })));
});


