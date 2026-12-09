const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any FinControl collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      amount: 25.5,
      type: "EXPENSE",
      categoryId: "cat_food",
      dateMillis: Date.now(),
      yearMonth: "2026-12",
      year: 2026,
      paymentMethod: "CARD",
      note: "Lunch",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile: owner create, partial update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      profileRole: "Personal",
      languageCode: "en",
      currencyCode: "USD",
      monthlyTargetBudget: 2500.0,
      seededDefaults: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice M.",
      profileRole: "Household",
      languageCode: "ur",
      currencyCode: "EUR",
      monthlyTargetBudget: 3000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid currency, invalid languageCode, and ghost fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currencyCode: "XYZ",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      languageCode: "xx",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ currencyCode: "GBP" }));
  await assertFails(aliceDb.collection("users").get());
});

test("Categories: owner CRUD, immutable createdAt, and validation bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("categories").doc("cat_groceries").set({
      name: "Groceries",
      type: "EXPENSE",
      iconKey: "shopping_cart",
      colorHex: 0xFF0E5A43,
      sortOrder: 1,
      archived: false,
      recurring: true,
      loan: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("categories").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("categories").doc("cat_groceries").update({
      name: "Organic Groceries",
      loan: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject non-boolean recurring flag
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("categories").doc("cat_groceries").update({
      recurring: "yes",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Reject @DocumentId id field injection and future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("categories").doc("cat_bad").set({
      id: "cat_bad",
      name: "Bad",
      type: "EXPENSE",
      iconKey: "tag",
      colorHex: 0xFF0E5A43,
      sortOrder: 2,
      archived: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("categories").doc("cat_future").set({
      name: "Future",
      type: "EXPENSE",
      iconKey: "tag",
      colorHex: 0xFF0E5A43,
      sortOrder: 2,
      archived: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user list blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("categories").get()
  );
});

test("Monthly budgets: owner create, update, and negative amount rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("budgets").doc("2026-12_cat_groceries").set({
      yearMonth: "2026-12",
      categoryId: "cat_groceries",
      allocatedAmount: 550.5,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("budgets").doc("2026-12_cat_groceries").update({
      allocatedAmount: 600,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject negative budget and immutable yearMonth mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("budgets").doc("2026-12_cat_groceries").update({
      allocatedAmount: -10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("budgets").doc("2026-12_cat_groceries").update({
      yearMonth: "2027-01",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Transactions: owner create, year query, update, delete, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      amount: 42.75,
      type: "EXPENSE",
      categoryId: "cat_groceries",
      dateMillis: 1796472000000,
      yearMonth: "2026-12",
      year: 2026,
      paymentMethod: "CARD",
      note: "Weekly market",
      recurring: false,
      loan: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Matches Kotlin query: transactions.whereEqualTo("year", 2026)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").where("year", "==", 2026).get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      amount: 48.0,
      note: "Weekly market + snacks",
      recurring: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject non-boolean loan flag
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      loan: "true",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Reject zero or negative amount
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      amount: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user delete blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").delete()
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").delete()
  );
});
