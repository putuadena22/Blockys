const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_blokys_1";
const BOB_UID = "bob_blokys_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts) {
  return {
    userId: uid,
    username: "AcilKid",
    email: "alice@example.com",
    educationLevel: "SD",
    grade: "Grade 4",
    curriculum: "Kurikulum Merdeka",
    preferredSubjects: ["Math", "Biology", "Physics", "Computing", "Bahasa Indonesia", "IPS", "Pancasila"],
    preferredLanguage: "Bahasa Indonesia",
    companionName: "Acil",
    xp: 0,
    coins: 50,
    dailyPoints: 0,
    currentStreak: 0,
    longestStreak: 0,
    equippedAccessories: [],
    ownedCosmetics: ["shirt_lightbulb"],
    activeUsageSeconds: 0,
    restUntilEpochMs: 0,
    claimedQuests: [],
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("group_messages").where("removed", "==", false).get());
  await assertFails(
    unauthDb.collection("group_messages").doc("msg_1").set({
      userId: ALICE_UID,
      senderName: "Alice",
      educationLevel: "SD",
      content: "Hello!",
      removed: false,
      createdAt: ts,
    })
  );
});

test("User profile: owner create, partial update, cross-user denial, and shadow field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));

  // Partial update on allowed mutable fields including custom language & all 12 subjects
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 120,
      coins: 80,
      activeUsageSeconds: 45,
      preferredLanguage: "Basa Bali",
      preferredSubjects: [
        "Math", "English", "Science", "Biology", "Physics", "Computing",
        "Bahasa Indonesia", "IPS", "Pancasila", "Geography", "History", "Coding"
      ],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject empty/1-char preferredLanguage
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "x",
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

  // Reject shadow/ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user PII read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      coins: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Learning subcollections: quiz_attempts, flashcard_decks, daily_activity_logs, ai_conversations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  // Quiz attempt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("quiz_1").set({
      userId: ALICE_UID,
      subject: "Math",
      topic: "Fractions",
      score: 4,
      totalQuestions: 5,
      incorrectQuestions: ["1/2 + 1/3 = ? | Correct: 5/6 | Yours: 2/5"],
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").get());

  // Flashcard deck create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcard_decks").doc("deck_1").set({
      userId: ALICE_UID,
      subject: "Science",
      deckName: "Solar System",
      masteredCards: 1,
      totalCards: 3,
      cards: ["Mercury||Closest planet to the Sun", "Mars||The Red Planet", "Jupiter||Largest planet"],
      lastReviewedAt: ts,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcard_decks").doc("deck_1").update({
      masteredCards: 2,
      lastReviewedAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Daily activity log keyed by date
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("daily_activity_logs").doc("2026-12-03").set({
      userId: ALICE_UID,
      activityDate: "2026-12-03",
      activityType: "quiz",
      createdAt: ts,
    })
  );

  // Private AI conversation & message
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_conversations").doc("conv_1").set({
      userId: ALICE_UID,
      title: "Help with Fractions",
      subject: "Math",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("ai_conversations")
      .doc("conv_1")
      .collection("messages")
      .doc("m_1")
      .set({
        userId: ALICE_UID,
        conversationId: "conv_1",
        role: "assistant",
        content: "Let's find a common denominator!",
        suggestedActions: ["Explain This Topic", "Generate Flashcards"],
        createdAt: ts,
      })
  );
  // Bob cannot read Alice's private AI chat
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("ai_conversations").doc("conv_1").collection("messages").get()
  );
});

test("Community group_messages, blocked_users, and message_reports enforce query alignment and isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("group_messages").doc("g_1").set({
      userId: ALICE_UID,
      senderName: "AcilKid",
      educationLevel: "SD",
      content: "Anyone studying Math today?",
      removed: false,
      createdAt: ts,
    })
  );

  // Filtered query succeeds; unfiltered query fails
  await assertSucceeds(aliceDb.collection("group_messages").where("removed", "==", false).get());
  await assertFails(aliceDb.collection("group_messages").get());

  // Bob cannot delete or edit Alice's group message
  await assertFails(bobDb.collection("group_messages").doc("g_1").update({ removed: true }));
  await assertFails(bobDb.collection("group_messages").doc("g_1").delete());

  // Bob can block Alice and report the message
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("blocked_users").doc(ALICE_UID).set({
      userId: BOB_UID,
      blockedUserId: ALICE_UID,
      blockedName: "AcilKid",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("message_reports").doc("rep_1").set({
      messageId: "g_1",
      reporterId: BOB_UID,
      reason: "Spam",
      status: "pending",
      createdAt: ts,
    })
  );

  // Reporter can query own reports; cannot list all reports or spoof reporterId
  await assertSucceeds(bobDb.collection("message_reports").where("reporterId", "==", BOB_UID).get());
  await assertFails(bobDb.collection("message_reports").get());
  await assertFails(aliceDb.collection("message_reports").where("reporterId", "==", BOB_UID).get());
});
