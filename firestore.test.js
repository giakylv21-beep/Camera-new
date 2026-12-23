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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(userId, now = new Date(Date.now() - 5000)) {
  return {
    userId,
    displayName: "Photographer Alice",
    email: "alice@example.com",
    activeRollNumber: 1,
    themeMode: "DARK",
    aspectRatio: "RATIO_FULL",
    gridType: "RULE_OF_THIRDS",
    dateStampEnabled: true,
    shutterSoundEnabled: true,
    autoAdvanceFilm: true,
    leftHandedToolbar: false,
    createdAt: now,
    updatedAt: now,
  };
}

function validCritique(userId, localFrameId = 1, now = new Date(Date.now() - 5000)) {
  return {
    userId,
    localFrameId,
    rollNumber: 1,
    frameIndex: 1,
    focalLengthLabel: "1x",
    apertureLabel: "f/2.0",
    filmStockName: "RAW",
    gridUsedName: "Quy tắc 1/3",
    dateStamped: true,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated users cannot read or write profiles or film critiques", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("film_critiques").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("film_critiques")
      .doc("frame_1")
      .set(validCritique(ALICE_UID))
  );
});

test("Owner can create, read, and partially update their own UserProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeRollNumber: 2,
      themeMode: "LIGHT",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Listing users collection is forbidden for PII isolation
  await assertFails(aliceDb.collection("users").get());

  // Shadow update with ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Invalid theme enum, future timestamp, and cross-user profile access fail", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set(validProfile(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      activeRollNumber: 9,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID),
      themeMode: "TRUE_DARK_OLED",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID),
      createdAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can create, list, update AI critique fields, and delete film_critiques", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("film_critiques");

  // Empty subcollection list must succeed
  await assertSucceeds(col.get());

  // Valid create matching Kotlin payload (no @DocumentId `id` field)
  await assertSucceeds(col.doc("frame_1").set(validCritique(ALICE_UID, 1, created)));

  // List query matching Kotlin repository
  await assertSucceeds(col.orderBy("updatedAt", "desc").get());

  // Partial update adding Gemini AI critique result
  await assertSucceeds(
    col.doc("frame_1").update({
      aiScore: 86,
      aiRuleDetected: "Quy tắc 1/3",
      aiLightingNote: "Ánh sáng xiên mềm mại, giữ chi tiết vùng tối tốt.",
      aiStrengths: ["Bố cục gọn", "Đường chân trời cân bằng"],
      aiImprovements: ["Dịch nhẹ máy sang trái"],
      aiNextShotTip: "Thử hạ thấp góc máy hơn 10cm.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid score out of bounds
  await assertFails(
    col.doc("frame_1").update({
      aiScore: 150,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject extra @DocumentId field `id` on create
  await assertFails(
    col.doc("frame_2").set({
      ...validCritique(ALICE_UID, 2, created),
      id: "frame_2",
    })
  );

  // Reject cross-user read/write
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const bobRef = bobDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("film_critiques")
    .doc("frame_1");
  await assertFails(bobRef.get());
  await assertFails(bobRef.update({ aiScore: 10, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobRef.delete());

  // Owner delete succeeds
  await assertSucceeds(col.doc("frame_1").delete());
});
