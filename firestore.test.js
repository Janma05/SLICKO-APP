const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_slicko_101";
const BOB_UID = "bob_slicko_202";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

function validUserSnapshot(uid) {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Yuva Kishore",
    email: "yuva.kishore@gmail.com",
    walletBalanceInr: 650,
    slickoCoins: 180,
    selectedPinCode: "560041",
    appLanguage: "EN",
    wishlistSlugs: ["nike-air-force-1", "boat-airdopes-141"],
    createdAt: past,
    updatedAt: past,
  };
}

function validTrialBag(uid, status = "PACKING") {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    pinCode: "560041",
    hubName: "Jayanagar Dark Store",
    slotLabel: "Express 60-Min (Today)",
    depositInr: 199,
    status,
    itemSlugs: ["levis-terracotta-overshirt", "nike-air-force-1"],
    keptSlugs: [],
    createdAt: past,
    updatedAt: past,
  };
}

function validSharedLook(ownerId, token = "SLK-LOOK-2026", publicPoll = true) {
  const past = new Date(Date.now() - 2000);
  return {
    ownerId,
    token,
    title: "Bengaluru Festive Look Poll",
    createdBy: "Yuva",
    publicPoll,
    items: [
      {
        productSlug: "levis-terracotta-overshirt",
        title: "Levi's Terracotta Overshirt",
        brand: "Levi's",
        variantLabel: "L • Terracotta",
        priceInr: 2499,
        loveVotes: 4,
        skipVotes: 1,
      },
    ],
    comments: [
      {
        id: "c1",
        author: "Aarav",
        note: "Terracotta looks fire for evening!",
        timestamp: "Just now",
      },
    ],
    createdAt: past,
    updatedAt: past,
  };
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserSnapshot(ALICE_UID)));
  await assertFails(unauthDb.collection("shared_looks").doc("SLK-LOOK-2026").get());
  await assertFails(unauthDb.collection("shared_looks").doc("SLK-LOOK-2026").set(validSharedLook(ALICE_UID)));
});

test("User cloud snapshot: owner create, partial update, cross-user & ghost-field denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserSnapshot(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update of mutable fields succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      walletBalanceInr: 1150,
      appLanguage: "KN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Ghost field injection fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Future timestamp fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      walletBalanceInr: 900,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      walletBalanceInr: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Trial bags subcollection: owner CRUD, list, terminal SETTLED lock & cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("trial_bags").doc("bag_01").set(validTrialBag(ALICE_UID))
  );

  // Owner list query succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("trial_bags").get()
  );

  // Cross-user list and get denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("trial_bags").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("trial_bags").doc("bag_01").get()
  );

  // Transition to SETTLED succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("trial_bags").doc("bag_01").update({
      status: "SETTLED",
      keptSlugs: ["levis-terracotta-overshirt"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Subsequent mutation after SETTLED terminal state is locked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("trial_bags").doc("bag_01").update({
      status: "PACKING",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Shared looks poll: owner query alignment, public friend voting, private isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Owner creates public poll
  await assertSucceeds(
    aliceDb.collection("shared_looks").doc("SLK-LOOK-2026").set(validSharedLook(ALICE_UID, "SLK-LOOK-2026", true))
  );

  // Owner creates private poll
  await assertSucceeds(
    aliceDb.collection("shared_looks").doc("SLK-PRIVATE-99").set(validSharedLook(ALICE_UID, "SLK-PRIVATE-99", false))
  );

  // Owner filtered query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("shared_looks").where("ownerId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("shared_looks").get());

  // Friend can read public poll and cast a vote/comment update
  await assertSucceeds(bobDb.collection("shared_looks").doc("SLK-LOOK-2026").get());
  await assertSucceeds(
    bobDb.collection("shared_looks").doc("SLK-LOOK-2026").update({
      items: [
        {
          productSlug: "levis-terracotta-overshirt",
          title: "Levi's Terracotta Overshirt",
          brand: "Levi's",
          variantLabel: "L • Terracotta",
          priceInr: 2499,
          loveVotes: 5,
          skipVotes: 1,
        },
      ],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Friend CANNOT hijack title, ownerId, or delete public poll
  await assertFails(
    bobDb.collection("shared_looks").doc("SLK-LOOK-2026").update({
      title: "Hijacked Title",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("shared_looks").doc("SLK-LOOK-2026").delete());

  // Friend CANNOT read private poll
  await assertFails(bobDb.collection("shared_looks").doc("SLK-PRIVATE-99").get());
});
