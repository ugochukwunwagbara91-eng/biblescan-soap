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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any BibleScan SOAP collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(db.collection("users").doc(ALICE_UID).collection("soap_entries").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("soap_entries").doc("john_3_16").set({
      userId: ALICE_UID,
      reference: "John 3:16",
      book: "John",
      chapter: 3,
      verseStart: 16,
      verseEnd: 16,
      scriptureText: "For God so loved the world...",
      source: "Manual",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(db.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("profile").doc("stats").get());
});

test("Owner can create, update, list, and delete SOAP entries; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  const entryRef = aliceDb.collection("users").doc(ALICE_UID).collection("soap_entries").doc("john_3_16");
  await assertSucceeds(
    entryRef.set({
      userId: ALICE_UID,
      reference: "John 3:16",
      book: "John",
      chapter: 3,
      verseStart: 16,
      verseEnd: 16,
      scriptureText: "For God so loved the world, that he gave his only begotten Son...",
      observationGuide: "Heart of the Gospel.",
      observationNote: "God moved first in love.",
      applicationGuide: "Show kindness today.",
      applicationNote: "Encourage a coworker.",
      prayerGuide: "Father, thank You.",
      prayerNote: "Help me love others.",
      contextSummary: "Jesus and Nicodemus.",
      keyWords: "Loved, Gave",
      godCharacter: "Generous",
      promiseOrCommand: "Everlasting life",
      source: "Camera",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List own subcollection
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("soap_entries").get());

  // Partial update keeping createdAt immutable
  await assertSucceeds(
    entryRef.update({
      applicationNote: "Call my brother with encouragement.",
      updatedAt: updated,
    })
  );

  // Reject future timestamp
  await assertFails(
    entryRef.update({
      applicationNote: "Tampered time",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject unexpected shadow field
  await assertFails(
    entryRef.update({
      isAdmin: true,
      updatedAt: updated,
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("soap_entries").doc("john_3_16").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("soap_entries").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("soap_entries").doc("john_3_16").delete());

  // Owner can delete
  await assertSucceeds(entryRef.delete());
});

test("Owner can sync favorites and reading stats; invalid values rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("psalms_23_1").set({
      userId: ALICE_UID,
      reference: "Psalms 23:1",
      book: "Psalms",
      chapter: 23,
      verseStart: 1,
      verseEnd: 1,
      scriptureText: "The LORD is my shepherd; I shall not want.",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("stats").set({
      userId: ALICE_UID,
      currentStreak: 3,
      bestStreak: 7,
      totalStudies: 12,
      lastStudyEpochDay: 20813,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject invalid docId on profile
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("other").set({
      userId: ALICE_UID,
      currentStreak: 1,
      bestStreak: 1,
      totalStudies: 1,
      lastStudyEpochDay: 20813,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject negative streak
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("stats").update({
      currentStreak: -5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
