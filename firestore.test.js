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
const CHARLIE_UID = "charlie_789";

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

test("Unauthenticated users cannot read or write profiles, leaderboard, or rooms", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("leaderboard").where("publicVisible", "==", true).get());
  await assertFails(unauthDb.collection("rooms").doc("TP4829").get());
});

test("User profile enforces ownership, PII isolation, and schema bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Royal",
      email: "alice@example.com",
      friendCode: "TPALIC1",
      coins: 100000,
      xp: 0,
      level: 1,
      gamesPlayed: 0,
      gamesWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update on coins & boundEmail succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 105000,
      boundEmail: "alerts@example.com",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read Alice's PII profile or mutate it
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 0, updatedAt: new Date(Date.now() - 1000) }));

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 106000,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Leaderboard enforces filtered query alignment and owner-only writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Royal",
      friendCode: "TPALIC1",
      coins: 100000,
      level: 2,
      gamesWon: 3,
      publicVisible: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    bobDb.collection("leaderboard").where("publicVisible", "==", true).limit(50).get()
  );

  // Unfiltered query rejected
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot overwrite Alice's leaderboard entry
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      coins: 999999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Multiplayer room supports host creation, friend join, member turn updates, and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  const aliceSeat = {
    uid: ALICE_UID,
    name: "Alice",
    coins: 100000,
    cards: [],
    seen: false,
    folded: false,
    currentBet: 0,
    handRank: "",
  };

  await assertSucceeds(
    aliceDb.collection("rooms").doc("TP4829").set({
      roomCode: "TP4829",
      hostId: ALICE_UID,
      gameMode: "3 Patti Poker",
      status: "waiting",
      bootAmount: 500,
      pot: 0,
      currentStake: 500,
      roundNumber: 0,
      turnUid: ALICE_UID,
      winnerUid: "",
      winnerName: "",
      winnerHand: "",
      memberUids: [ALICE_UID],
      seats: [aliceSeat],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob joins waiting room by room code
  const bobSeat = {
    uid: BOB_UID,
    name: "Bob",
    coins: 100000,
    cards: [],
    seen: false,
    folded: false,
    currentBet: 0,
    handRank: "",
  };
  await assertSucceeds(
    bobDb.collection("rooms").doc("TP4829").update({
      memberUids: [ALICE_UID, BOB_UID],
      seats: [aliceSeat, bobSeat],
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Non-member Charlie cannot hijack gameplay state
  await assertFails(
    charlieDb.collection("rooms").doc("TP4829").update({
      status: "playing",
      pot: 5000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Member Alice starts game
  await assertSucceeds(
    aliceDb.collection("rooms").doc("TP4829").update({
      status: "playing",
      pot: 1000,
      roundNumber: 1,
      turnUid: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Member query for own rooms succeeds; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("rooms").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(bobDb.collection("rooms").get());

  // Terminal state lock
  await assertSucceeds(
    aliceDb.collection("rooms").doc("TP4829").update({
      status: "finished",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("rooms").doc("TP4829").update({
      pot: 9999,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
