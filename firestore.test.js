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

function sampleWriting(authorId, visibility = "PUBLIC", overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    authorId,
    authorName: "Areeba Siddiqui",
    authorPenName: "سحر",
    title: "شام کے آنگن میں چراغ",
    body: "ہم نے کاغذ پہ تری یاد کے سائے رکھے",
    languageCode: "UR",
    genreId: "GHAZAL",
    moodTag: "شام",
    visibility,
    readTimeMinutes: 1,
    applauseCount: 0,
    commentsCount: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

test("Unauthenticated users cannot read or write profiles or writings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("writings").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("writings").doc("w_1").set(sampleWriting(ALICE_UID))
  );
});

test("User profile isolation and strict schema validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Areeba",
      penName: "سحر",
      bio: "Bilingual writer",
      preferredLanguage: "BOTH",
      specialty: "Poet & Storyteller",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: new Date(Date.now() - 1000) })
  );

  // Immutable createdAt cannot be overwritten
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Areeba Updated",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Areeba S.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Public writings visible to all signed-in writers; private drafts owner-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Create public writing with optional coverImageData
  await assertSucceeds(
    aliceDb.collection("writings").doc("pub_1").set(
      sampleWriting(ALICE_UID, "PUBLIC", {
        coverImageData: "data:image/jpeg;base64,/9j/4AAQSkZJRg==",
      })
    )
  );
  // Create private draft
  await assertSucceeds(
    aliceDb.collection("writings").doc("draft_1").set(sampleWriting(ALICE_UID, "PRIVATE"))
  );

  // Bob can query PUBLIC feed and read pub_1
  await assertSucceeds(bobDb.collection("writings").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(bobDb.collection("writings").doc("pub_1").get());

  // Bob CANNOT read Alice's private draft or run unfiltered list query
  await assertFails(bobDb.collection("writings").doc("draft_1").get());
  await assertFails(bobDb.collection("writings").get());

  // Alice can query her own writings (including drafts)
  await assertSucceeds(aliceDb.collection("writings").where("authorId", "==", ALICE_UID).get());
});

test("Reject invalid ID field, shadow fields, future timestamps, and non-owner edits", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Reject @DocumentId 'id' inside write map
  await assertFails(
    aliceDb.collection("writings").doc("bad_1").set({
      id: "bad_1",
      ...sampleWriting(ALICE_UID),
    })
  );

  // Reject ghost/shadow field
  await assertFails(
    aliceDb.collection("writings").doc("bad_2").set({
      ...sampleWriting(ALICE_UID),
      isVerified: true,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("writings").doc("bad_3").set(
      sampleWriting(ALICE_UID, "PUBLIC", {
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
    )
  );

  await assertSucceeds(aliceDb.collection("writings").doc("pub_2").set(sampleWriting(ALICE_UID)));

  // Bob cannot edit or delete Alice's writing
  await assertFails(
    bobDb.collection("writings").doc("pub_2").update({
      title: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("writings").doc("pub_2").delete());
});

test("Applause toggle, comments creation, and per-user bookmarks/applauses subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(aliceDb.collection("writings").doc("pub_3").set(sampleWriting(ALICE_UID)));

  // Bob applauds (+1) and tracks in /users/bob/applauses/pub_3
  await assertSucceeds(bobDb.collection("writings").doc("pub_3").update({ applauseCount: 1 }));
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("applauses").doc("pub_3").set({
      writingId: "pub_3",
      createdAt: ts,
    })
  );

  // Reject jumping applauseCount by +5
  await assertFails(bobDb.collection("writings").doc("pub_3").update({ applauseCount: 6 }));

  // Bob bookmarks pub_3
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("bookmarks").doc("pub_3").set({
      pieceId: "pub_3",
      createdAt: ts,
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("bookmarks").get());

  // Bob adds comment and increments commentsCount by +1
  await assertSucceeds(
    bobDb.collection("writings").doc("pub_3").collection("comments").doc("c_1").set({
      authorId: BOB_UID,
      authorName: "Bob",
      authorPenName: "راہی",
      writingAuthorId: ALICE_UID,
      visibility: "PUBLIC",
      content: "واہ! خوبصورت شعر",
      scriptUrdu: true,
      createdAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("writings").doc("pub_3").update({ commentsCount: 1 }));

  // Bob can query comments on pub_3 matching visibility
  await assertSucceeds(
    bobDb.collection("writings").doc("pub_3").collection("comments").where("visibility", "==", "PUBLIC").get()
  );
  // Alice cannot delete Bob's comment
  await assertFails(
    aliceDb.collection("writings").doc("pub_3").collection("comments").doc("c_1").delete()
  );
  // Bob can delete his own comment
  await assertSucceeds(
    bobDb.collection("writings").doc("pub_3").collection("comments").doc("c_1").delete()
  );
});
