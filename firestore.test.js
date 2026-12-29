const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_lexicon_123";
const BOB_UID = "bob_lexicon_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function sampleVocab(userId, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId,
    word: "exacerbate",
    pos: "v.",
    ipa: "/ɪɡˈzæs.ə.beɪt/",
    definition: "To make a problem, bad situation, or negative feeling worse.",
    example: "Rapid urbanisation can exacerbate traffic congestion.",
    collocations: "exacerbate the problem",
    categoryIndex: 1,
    categoryName: "Cause, Effect & Impact",
    finished: false,
    custom: false,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function sampleSettings(userId, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId,
    glassThemeMode: "aurora",
    accentCode: "US",
    speechSpeed: 1.0,
    spellStreak: 0,
    bestStreak: 0,
    seeded: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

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

test("Unauthenticated users cannot read or write vocab or settings", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection(`users/${ALICE_UID}/vocab`).get());
  await assertFails(
    db.doc(`users/${ALICE_UID}/vocab/word_1`).set(sampleVocab(ALICE_UID))
  );
  await assertFails(db.doc(`users/${ALICE_UID}/settings/studio`).get());
  await assertFails(
    db.doc(`users/${ALICE_UID}/settings/studio`).set(sampleSettings(ALICE_UID))
  );
});

test("Owner can create, read, list, update finished flag, and delete own vocab", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = db.doc(`users/${ALICE_UID}/vocab/seed_01`);

  await assertSucceeds(ref.set(sampleVocab(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(db.collection(`users/${ALICE_UID}/vocab`).get());

  // Partial update mirroring Kotlin setFinished()
  await assertSucceeds(
    ref.update({
      finished: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field injection ("Shadow Update")
  await assertFails(
    db.doc(`users/${ALICE_UID}/vocab/seed_02`).set(
      sampleVocab(ALICE_UID, { id: "seed_02" })
    )
  );
  await assertFails(
    ref.update({
      custom: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    ref.update({
      finished: false,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Cross-user access is strictly denied for vocab and settings", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const admin = ctx.firestore();
    await admin.doc(`users/${BOB_UID}/vocab/bob_1`).set(sampleVocab(BOB_UID));
    await admin
      .doc(`users/${BOB_UID}/settings/studio`)
      .set(sampleSettings(BOB_UID));
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(alice.doc(`users/${BOB_UID}/vocab/bob_1`).get());
  await assertFails(alice.collection(`users/${BOB_UID}/vocab`).get());
  await assertFails(
    alice.doc(`users/${BOB_UID}/vocab/bob_1`).update({
      finished: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(alice.doc(`users/${BOB_UID}/vocab/bob_1`).delete());
  await assertFails(alice.doc(`users/${BOB_UID}/settings/studio`).get());
});

test("Owner can manage synced settings with enum and bound enforcement", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = db.doc(`users/${ALICE_UID}/settings/studio`);

  await assertSucceeds(ref.set(sampleSettings(ALICE_UID)));
  await assertSucceeds(
    ref.update({
      glassThemeMode: "crystal",
      accentCode: "UK",
      speechSpeed: 1.25,
      spellStreak: 5,
      bestStreak: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid theme enum
  await assertFails(
    ref.update({
      glassThemeMode: "neon_invalid",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid accent code
  await assertFails(
    ref.update({
      accentCode: "AU",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Negative streak rejected
  await assertFails(
    ref.update({
      spellStreak: -1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
