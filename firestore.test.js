const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_decidely_1";
const BOB_UID = "bob_decidely_2";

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

test("Unauthenticated users cannot read or write any DECIDELY user data", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection(`users/${ALICE_UID}/saved`).get());
  await assertFails(db.doc(`users/${ALICE_UID}/profile/main`).get());
  await assertFails(
    db.doc(`users/${ALICE_UID}/expenses/exp_1`).set({
      userId: ALICE_UID,
      title: "Groceries",
      bucket: "NEEDS",
      amountInr: 1200,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and partially update profile; invalid enums and future timestamps fail", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const profileRef = db.doc(`users/${ALICE_UID}/profile/main`);

  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      displayName: "Aarav Sharma",
      email: "aarav@example.com",
      language: "EN",
      themeMode: "SYSTEM",
      monthlyBudgetInr: 50000,
      defaultPriority: "BALANCED",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    profileRef.update({
      language: "HI",
      themeMode: "DARK",
      monthlyBudgetInr: 60000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field rejected
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Invalid language enum rejected
  await assertFails(
    profileRef.update({
      language: "FR",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Future timestamp rejected
  await assertFails(
    db.doc(`users/${ALICE_UID}/profile/alt`).set({
      userId: ALICE_UID,
      displayName: "Test",
      email: "t@example.com",
      language: "EN",
      themeMode: "LIGHT",
      monthlyBudgetInr: 10000,
      defaultPriority: "VALUE",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user access to profile, saved comparisons, history, favorites, and expenses is denied", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/saved/cmp_1`).set({
      userId: ALICE_UID,
      templateId: "ac_vs_cooler",
      title: "AC vs Air Cooler",
      categoryId: "products",
      winnerName: "1.5T Inverter AC",
      winnerScore: 81.5,
      optionNames: ["1.5T Inverter AC", "Desert Air Cooler"],
      weightsSummary: "Balanced",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.doc(`users/${ALICE_UID}/saved/cmp_1`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/saved`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/saved/cmp_1`).delete());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/history/h_1`).set({
      userId: ALICE_UID,
      entryType: "COMPARISON",
      title: "Spoof",
      summary: "Spoofed entry",
      categoryId: "products",
      createdAt: now,
    })
  );
});

test("Owner can manage saved comparisons, history, favorites, and expenses with Kotlin payloads", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  // History
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/history/hist_1`).set({
      userId: ALICE_UID,
      entryType: "CALCULATOR",
      title: "EMI Calculator",
      summary: "Monthly EMI ₹21,494 on ₹10,00,000",
      categoryId: "money",
      detailKey: "emi",
      createdAt: now,
    })
  );
  await assertSucceeds(db.collection(`users/${ALICE_UID}/history`).get());

  // Favorites
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/favorites/fav_1`).set({
      userId: ALICE_UID,
      optionKey: "ev_hatchback",
      name: "Compact EV Hatchback",
      categoryId: "vehicles",
      priceInr: 1099000,
      sourceLabel: "Demo Benchmark",
      createdAt: now,
    })
  );

  // Expense create & update
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/expenses/exp_1`).set({
      userId: ALICE_UID,
      title: "Electricity Bill",
      bucket: "NEEDS",
      amountInr: 2850,
      note: "Summer usage",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    db.doc(`users/${ALICE_UID}/expenses/exp_1`).update({
      amountInr: 3100,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject `@DocumentId` field `id` in payload
  await assertFails(
    db.doc(`users/${ALICE_UID}/favorites/fav_2`).set({
      id: "fav_2",
      userId: ALICE_UID,
      optionKey: "bad",
      name: "Bad",
      categoryId: "money",
      priceInr: 100,
      sourceLabel: "Demo",
      createdAt: now,
    })
  );

  // List empty subcollection succeeds
  await assertSucceeds(db.collection(`users/${ALICE_UID}/expenses`).get());
});
