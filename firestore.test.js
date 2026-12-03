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

function validUserProfilePayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    playerName: "Dompteur Nova",
    avatarElement: "FEU",
    xp: 120,
    shards: 320,
    passTier: "GRATUIT",
    wins: 0,
    matchesPlayed: 0,
    winStreak: 0,
    unlockedCardIds: ["pyro_imp", "cryo_wisp", "terra_sprout", "shadow_stalker", "pyro_drake", "cryo_lynx"],
    deckCardIds: ["pyro_imp", "cryo_wisp", "terra_sprout", "shadow_stalker", "pyro_drake", "cryo_lynx"],
    cardLevels: { pyro_imp: 1, cryo_wisp: 1 },
    claimedFreeTiers: [],
    claimedPremiumTiers: [],
    createdAt: now,
    updatedAt: now,
  };
}

function validWaitingDuelPayload(hostUid, now = new Date(Date.now() - 2000)) {
  return {
    roomCode: "AM-4829",
    hostUid,
    hostName: "Dompteur Alice",
    guestUid: "",
    guestName: "",
    participantUids: [hostUid],
    status: "waiting",
    winnerUid: "",
    turnUid: hostUid,
    turnNumber: 1,
    hostHp: 25,
    guestHp: 25,
    hostMana: 3,
    guestMana: 3,
    hostMaxMana: 3,
    guestMaxMana: 3,
    hostBoard: [],
    guestBoard: [],
    hostDeckIds: ["pyro_imp", "cryo_wisp", "terra_sprout", "shadow_stalker", "pyro_drake", "cryo_lynx"],
    guestDeckIds: [],
    lastActionLog: "Salon créé. En attente d'un adversaire...",
    lastEmote: "",
    lastEmoteSenderUid: "",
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

test("Unauthenticated user cannot read or write users or duels", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("duels").where("status", "==", "waiting").get());
  await assertFails(unauthDb.collection("duels").doc("duel_1").set(validWaitingDuelPayload(ALICE_UID)));
});

test("User profile: owner create, partial update, cross-user denial, and ghost field denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserProfilePayload(ALICE_UID, created)));

  // Partial update on shards, xp, passTier
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      shards: 920,
      xp: 350,
      passTier: "ELITE",
      claimedFreeTiers: [1, 2],
      claimedPremiumTiers: [1],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validUserProfilePayload(BOB_UID, new Date(Date.now() + 60000)))
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ shards: 999999, updatedAt: new Date(Date.now() - 500) }));
});

test("Match history subcollection: owner create & list succeed, cross-user & updates fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_1").set({
      userId: ALICE_UID,
      opponentName: "Archimage Kael",
      modeLabel: "Arène IA",
      won: true,
      xpEarned: 140,
      shardsEarned: 95,
      turns: 6,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("matches").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("matches").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_1").update({ xpEarned: 9999 })
  );
});

test("Real-time Duels: host create, waiting query, guest join, active play, terminal lock, and outsider rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Host creates waiting duel
  await assertSucceeds(
    aliceDb.collection("duels").doc("duel_am4829").set(validWaitingDuelPayload(ALICE_UID, created))
  );

  // Filtered waiting query succeeds; unfiltered query fails
  await assertSucceeds(bobDb.collection("duels").where("status", "==", "waiting").get());
  await assertFails(bobDb.collection("duels").get());

  // Guest (Bob) joins waiting room
  await assertSucceeds(
    bobDb.collection("duels").doc("duel_am4829").update({
      guestUid: BOB_UID,
      guestName: "Dompteur Bob",
      guestBoard: [],
      guestDeckIds: ["pyro_imp", "cryo_wisp", "terra_sprout", "shadow_stalker", "pyro_drake", "cryo_lynx"],
      guestHp: 25,
      guestMana: 3,
      guestMaxMana: 3,
      participantUids: [ALICE_UID, BOB_UID],
      status: "active",
      turnUid: ALICE_UID,
      turnNumber: 1,
      lastActionLog: "Dompteur Bob rejoint l'arène !",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Outsider (Charlie) cannot read or modify active duel
  await assertFails(charlieDb.collection("duels").doc("duel_am4829").get());
  await assertFails(
    charlieDb.collection("duels").doc("duel_am4829").update({
      hostHp: 0,
      status: "finished",
      winnerUid: CHARLIE_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Host plays a monster and ends turn
  await assertSucceeds(
    aliceDb.collection("duels").doc("duel_am4829").update({
      hostMana: 2,
      hostBoard: [
        {
          slotIndex: 0,
          cardId: "pyro_imp",
          name: "Braise-Griffe",
          element: "FEU",
          attack: 2,
          defense: 2,
          maxDefense: 2,
          ability: "FURIE",
          canAttack: true,
          artKey: "pyro",
        },
      ],
      turnUid: BOB_UID,
      turnNumber: 2,
      lastActionLog: "Alice invoque Braise-Griffe !",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Finish match
  await assertSucceeds(
    bobDb.collection("duels").doc("duel_am4829").update({
      hostHp: 0,
      status: "finished",
      winnerUid: BOB_UID,
      lastActionLog: "Dompteur Bob remporte le duel !",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: no updates allowed after finished
  await assertFails(
    aliceDb.collection("duels").doc("duel_am4829").update({
      winnerUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Public player search & Level-20 Guides/Guilds enforce ownership and Level 20 gate", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Alice Level 12, Bob Level 20
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set({
      userId: ALICE_UID,
      playerName: "Alice",
      avatarElement: "FEU",
      avatarId: "pyro",
      frameStyle: "SOLAR_CROWN",
      titleTag: "Dompteur",
      playerLevel: 12,
      wins: 8,
      guildName: "",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("players").doc(BOB_UID).set({
      userId: BOB_UID,
      playerName: "Bob",
      avatarElement: "GLACE",
      avatarId: "cryo",
      frameStyle: "FROST_HALO",
      titleTag: "Champion",
      playerLevel: 20,
      wins: 30,
      guildName: "Gardiens du Givre",
      updatedAt: now,
    })
  );

  // Any signed-in user can search/list players, but cannot spoof another player's profile
  await assertSucceeds(aliceDb.collection("players").get());
  await assertFails(aliceDb.collection("players").doc(BOB_UID).update({ playerLevel: 1, updatedAt: now }));

  // Alice (Level 12 < 20) CANNOT create a guide/guild even if spoofing authorLevel=20
  await assertFails(
    aliceDb.collection("guides").doc("guide_fake").set({
      authorUid: ALICE_UID,
      authorName: "Alice",
      authorLevel: 20,
      kind: "GUILDE",
      title: "Fake Guild",
      element: "FEU",
      content: "Not level 20 yet.",
      memberUids: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob (Level 20) CAN create a guide/guild, and Alice can read & join it
  await assertSucceeds(
    bobDb.collection("guides").doc("guide_frost").set({
      authorUid: BOB_UID,
      authorName: "Bob",
      authorLevel: 20,
      kind: "GUILDE",
      title: "Gardiens du Givre",
      element: "GLACE",
      content: "Deck contrôle avec 3 cartes Nv.40.",
      memberUids: [BOB_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("guides").get());
  await assertSucceeds(
    aliceDb.collection("guides").doc("guide_frost").update({
      memberUids: [BOB_UID, ALICE_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Wave Mobile Money orders: enforce 300/500/700 FCFA, recipient 0150604314, block self-verification, and allow verified merchant approval", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext(CHARLIE_UID, { email: "marwanafolabi@gmail.com", email_verified: false }).firestore();
  const merchantDb = testEnv.authenticatedContext("merchant_owner", { email: "marwanafolabi@gmail.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  const validOrder = {
    userId: ALICE_UID,
    playerName: "Alice",
    kind: "CARD",
    itemId: "ignis_rex",
    itemTitle: "Ignis Rex",
    amountFcfa: 300,
    shardAmount: 0,
    recipientWaveNumber: "0150604314",
    senderWaveNumber: "0708091011",
    waveTransactionRef: "TX99887766",
    waveSessionId: "",
    waveLaunchUrl: "",
    status: "pending_verification",
    fulfilled: false,
    createdAt: now,
    updatedAt: now,
  };

  // Owner creates pending 300 FCFA order to 0150604314 (Wave) and 0712607092 (Orange Money)
  await assertSucceeds(aliceDb.collection("wave_orders").doc("wave_1").set(validOrder));
  await assertSucceeds(
    aliceDb.collection("wave_orders").doc("orange_1").set({
      ...validOrder,
      recipientWaveNumber: "0712607092",
      waveTransactionRef: "OM11223344",
    })
  );

  // Reject price tampering (e.g. 50 FCFA or 100 FCFA)
  await assertFails(
    aliceDb.collection("wave_orders").doc("wave_bad_price").set({
      ...validOrder,
      amountFcfa: 50,
    })
  );

  // Reject wrong recipient number
  await assertFails(
    aliceDb.collection("wave_orders").doc("wave_bad_num").set({
      ...validOrder,
      recipientWaveNumber: "0700000000",
    })
  );

  // Reject self-verified creation
  await assertFails(
    aliceDb.collection("wave_orders").doc("wave_spoof").set({
      ...validOrder,
      status: "verified",
      fulfilled: true,
    })
  );

  // Reject client self-approval on their own order
  await assertFails(
    aliceDb.collection("wave_orders").doc("wave_1").update({
      status: "verified",
      fulfilled: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject unverified email pretending to be merchant
  await assertFails(
    unverifiedAdminDb.collection("wave_orders").doc("wave_1").update({
      status: "verified",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read Alice's Wave order
  await assertFails(bobDb.collection("wave_orders").doc("wave_1").get());

  // Verified merchant (marwanafolabi@gmail.com) CAN list pending orders and approve
  await assertSucceeds(merchantDb.collection("wave_orders").where("status", "==", "pending_verification").get());
  await assertSucceeds(
    merchantDb.collection("wave_orders").doc("wave_1").update({
      status: "verified",
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // After merchant approval, owner CAN mark fulfilled=true
  await assertSucceeds(
    aliceDb.collection("wave_orders").doc("wave_1").update({
      fulfilled: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Adventure Presence & 15-City progress: enforce ownership, valid cityId, coordinate bounds, and user progress updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Alice enters Solara city
  await assertSucceeds(
    aliceDb.collection("adventure_presence").doc(ALICE_UID).set({
      userId: ALICE_UID,
      playerName: "Alice",
      cityId: "solara",
      posX: 0.48,
      posY: 0.62,
      avatarId: "pyro",
      frameStyle: "SOLAR_CROWN",
      avatarElement: "FEU",
      playerLevel: 5,
      emote: "👋",
      updatedAt: now,
    })
  );

  // Alice travels to 15th city Elysia
  await assertSucceeds(
    aliceDb.collection("adventure_presence").doc(ALICE_UID).update({
      cityId: "elysia",
      updatedAt: new Date(Date.now() - 1200),
    })
  );

  // Bob can observe all players in Solara
  await assertSucceeds(bobDb.collection("adventure_presence").where("cityId", "==", "solara").get());

  // Bob cannot spoof or move Alice's avatar
  await assertFails(
    bobDb.collection("adventure_presence").doc(ALICE_UID).update({
      posX: 0.9,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid cityId or out-of-bounds coordinates
  await assertFails(
    bobDb.collection("adventure_presence").doc(BOB_UID).set({
      userId: BOB_UID,
      playerName: "Bob",
      cityId: "unknown_city",
      posX: 0.5,
      posY: 0.5,
      avatarId: "cryo",
      frameStyle: "FROST_HALO",
      avatarElement: "GLACE",
      playerLevel: 3,
      emote: "",
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("adventure_presence").doc(BOB_UID).set({
      userId: BOB_UID,
      playerName: "Bob",
      cityId: "pyroforge",
      posX: 1.5,
      posY: 0.5,
      avatarId: "cryo",
      frameStyle: "FROST_HALO",
      avatarElement: "GLACE",
      playerLevel: 3,
      emote: "",
      updatedAt: now,
    })
  );

  // User can persist clearedCities and collectedChestCities
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserProfilePayload(ALICE_UID, now)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      clearedCities: ["solara", "pyroforge", "elysia"],
      collectedChestCities: ["solara", "elysia"],
      shards: 380,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

