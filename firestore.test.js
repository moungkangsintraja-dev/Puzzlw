const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_author_123";
const BOB_UID = "bob_author_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ts() {
  return new Date(Date.now() - 2000);
}

function validDocPayload(uid, overrides = {}) {
  return {
    userId: uid,
    title: "Ode to Quietude",
    content: "In velvet dusk the ink awakens.",
    category: "Poems",
    tags: ["nocturne", "lyric"],
    isFavourite: false,
    isPinned: false,
    isTrashed: false,
    wordCount: 6,
    characterCount: 33,
    createdAt: ts(),
    updatedAt: ts(),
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

test("Unauthenticated caller cannot read or write documents", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("documents").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("documents")
      .doc("doc_1")
      .set(validDocPayload(ALICE_UID))
  );
});

test("Authenticated user can create and read own literary document", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("documents")
    .doc("poem_1");

  await assertSucceeds(docRef.set(validDocPayload(ALICE_UID)));
  await assertSucceeds(docRef.get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("documents").get()
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's documents", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("documents")
      .doc("secret_poem")
      .set(validDocPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("documents")
      .doc("secret_poem")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("documents")
      .doc("secret_poem")
      .set(validDocPayload(BOB_UID))
  );
});

test("Shadow update with ghost field is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("documents")
    .doc("doc_ghost");
  await assertSucceeds(docRef.set(validDocPayload(ALICE_UID)));

  await assertFails(docRef.update({ isAdmin: true, updatedAt: ts() }));
});

test("Invalid category enum or spoofed userId is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("documents")
      .doc("bad_cat")
      .set(validDocPayload(ALICE_UID, { category: "InvalidGenre" }))
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("documents")
      .doc("spoof_uid")
      .set(validDocPayload(BOB_UID))
  );
});

test("Owner can update mutable document fields without mutating createdAt or userId", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("documents")
    .doc("mutable_doc");
  const initial = validDocPayload(ALICE_UID);
  await assertSucceeds(docRef.set(initial));

  await assertSucceeds(
    docRef.update({
      title: "Revised Ode",
      isFavourite: true,
      updatedAt: ts(),
    })
  );

  await assertFails(
    docRef.update({
      createdAt: new Date(Date.now() - 10000),
      updatedAt: ts(),
    })
  );
});

test("User profile enforces dailyWordGoal bounds and owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      displayName: "Eleanor Vance",
      email: "eleanor@example.com",
      dailyWordGoal: 1000,
      totalWordsWritten: 0,
      createdAt: ts(),
      updatedAt: ts(),
    })
  );

  await assertFails(
    profileRef.update({
      dailyWordGoal: 5,
      updatedAt: ts(),
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Notebooks, StoryElements, and Preferences enforce schema and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notebooks")
      .doc("nb_1")
      .set({
        userId: ALICE_UID,
        name: "Autumn Anthology",
        description: null,
        accentColor: "burgundy",
        createdAt: ts(),
        updatedAt: ts(),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("storyElements")
      .doc("se_1")
      .set({
        userId: ALICE_UID,
        elementType: "PLOT_OUTLINE",
        title: "The Velvet Clockwork",
        genre: "Gothic Mystery",
        themes: ["Memory", "Obsession"],
        summary: "An archivist uncovers letters from the past.",
        detailsJson: "[]",
        createdAt: ts(),
        updatedAt: ts(),
      })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("storyElements")
      .doc("se_bad")
      .set({
        userId: ALICE_UID,
        elementType: "INVALID_TYPE",
        title: "Invalid",
        themes: [],
        summary: "Bad",
        detailsJson: "{}",
        createdAt: ts(),
        updatedAt: ts(),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("preferences")
      .doc("settings")
      .set({
        userId: ALICE_UID,
        themeMode: "DARK_ACADEMIA",
        editorFont: "Lora",
        fontSizeSp: 18,
        lineSpacingMultiplier: 1.6,
        paragraphSpacingDp: 12,
        pageColorMode: "THEME_DEFAULT",
        showSidebarOnWide: true,
        pageViewEnabled: true,
        updatedAt: ts(),
      })
  );
});
