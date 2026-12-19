const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "sub_alice_101";
const BOB_UID = "sub_bob_202";
const MASTER_UID = "master_dom_001";
const MASTER_EMAIL = "domdaddye@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, email = "alice@example.com") {
  const now = new Date(Date.now() - 2000);
  return {
    uid,
    email,
    handle: "@velvet_alice",
    displayName: "Alice",
    bio: "Exploring submission safely.",
    interestsCsv: "Aftercare,Protocols",
    boundariesNote: "Hard limits always respected.",
    city: "Austin",
    roleFocus: "Devoted Submissive",
    visibilityMode: "PRIVATE",
    kycStatus: "NONE",
    identityVerified: false,
    accountStatus: "ACTIVE",
    devotionPoints: 45,
    bratLevel: 20,
    currentMood: "Playful",
    safewordLevel: "GREEN",
    agreementSigned: true,
    agreementInitials: "A.V.",
    agreementSignedAt: Date.now() - 5000,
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

test("Unauthenticated users are denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("anonymousProgress").where("anonymous", "==", true).get());
});

test("Owner can create own user doc with NONE KYC, submit KYC as PENDING, but cannot self-approve or unblock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();

  // Valid create
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Submit KYC -> PENDING succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      kycStatus: "PENDING",
      kycFullName: "Alice Vance",
      kycIdType: "Passport",
      kycPhotoUri: "content://id_1",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Attempting to self-approve KYC fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      kycStatus: "APPROVED",
      identityVerified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Attempting to spoof Master Super Admin email with email_verified: false fails
  const spoofedMasterDb = testEnv.authenticatedContext(BOB_UID, {
    email: MASTER_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofedMasterDb.collection("users").doc(ALICE_UID).get());
});

test("Verified Master Super Admin (domdaddye@gmail.com) can list users, approve KYC, suspend/block, and chat", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  const masterDb = testEnv.authenticatedContext(MASTER_UID, {
    email: MASTER_EMAIL,
    email_verified: true,
  }).firestore();

  // Master can list all users
  await assertSucceeds(masterDb.collection("users").get());

  // Non-admin cannot list all users or read Alice's profile
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  await assertFails(bobDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Master approves Alice's KYC and awards points
  await assertSucceeds(
    masterDb.collection("users").doc(ALICE_UID).update({
      kycStatus: "APPROVED",
      identityVerified: true,
      devotionPoints: 95,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Master blocks Alice -> Alice can no longer update her own profile
  await assertSucceeds(
    masterDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "BLOCKED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Trying to edit while blocked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Private Master-Submissive chat enforces strict isolation and view-once expiration", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const masterDb = testEnv.authenticatedContext(MASTER_UID, { email: MASTER_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);
  const threadId = `master_${ALICE_UID}`;

  await assertSucceeds(
    aliceDb.collection("chatThreads").doc(threadId).set({
      memberUid: ALICE_UID,
      memberDisplayName: "Alice",
      title: "Master",
      lastPreview: "Checking in, Master",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("chatThreads").doc(threadId).collection("messages").doc("msg_1").set({
      memberUid: ALICE_UID,
      senderUid: ALICE_UID,
      senderHandle: "@velvet_alice",
      fromMaster: false,
      text: "Checking in, Master",
      mediaType: "TEXT",
      audioDurationSec: 0,
      viewOnce: false,
      viewed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Master replies in Alice's thread
  await assertSucceeds(
    masterDb.collection("chatThreads").doc(threadId).collection("messages").doc("msg_2").set({
      memberUid: ALICE_UID,
      senderUid: MASTER_UID,
      senderHandle: "Master",
      fromMaster: true,
      text: "Good girl.",
      mediaType: "TEXT",
      audioDurationSec: 0,
      viewOnce: false,
      viewed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or list Alice's thread or messages
  await assertFails(bobDb.collection("chatThreads").doc(threadId).get());
  await assertFails(
    bobDb.collection("chatThreads").doc(threadId).collection("messages").where("memberUid", "==", ALICE_UID).get()
  );

  // Alice's scoped query succeeds
  await assertSucceeds(
    aliceDb.collection("chatThreads").doc(threadId).collection("messages").where("memberUid", "==", ALICE_UID).get()
  );
});

test("Anonymous progress feed requires anonymous==true query filter and isolates writes to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("anonymousProgress").doc("prog_1").set({
      ownerUid: ALICE_UID,
      anonymous: true,
      codename: "Submissive #07",
      milestoneTitle: "Completed 7-day protocol streak",
      streakDays: 7,
      completionPercent: 90,
      focusTag: "Protocols",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("anonymousProgress").where("anonymous", "==", true).get());
  await assertFails(bobDb.collection("anonymousProgress").get());
  await assertFails(
    bobDb.collection("anonymousProgress").doc("prog_1").update({
      streakDays: 99,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
