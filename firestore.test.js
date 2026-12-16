const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_123";
const BOB_UID = "bob_student_456";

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

test("Unauthenticated users: denied read and write across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Guest",
      classNumber: 9,
      targetExamYear: 2028,
      hindiFirst: true,
      onboardingCompleted: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("homework").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("examAttempts").get()
  );
  await assertFails(unauthDb.collection("leaderboard").get());
  await assertFails(
    unauthDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      studentName: "Guest",
      district: "पटना • Patna",
      classNumber: 9,
      examYear: 2028,
      totalPoints: 50,
      testsCompleted: 1,
      averagePercentage: 80.0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("UserProfile: owner CRUD, immutable userId/createdAt, reject future timestamps and ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "अमन कुमार",
      classNumber: 9,
      targetExamYear: 2028,
      hindiFirst: true,
      onboardingCompleted: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      classNumber: 10,
      targetExamYear: 2027,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot mutate createdAt or add ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Future Kid",
      classNumber: 9,
      targetExamYear: 2028,
      hindiFirst: true,
      onboardingCompleted: false,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Cross-user read & write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("CompletedChapters, SavedNotes, Homework, CustomChapters, ExamAttempts: Kotlin payloads & cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // CompletedChapter
  const aliceChapters = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("completedChapters");
  await assertSucceeds(
    aliceChapters.doc("c9_math_06").set({
      userId: ALICE_UID,
      chapterId: "c9_math_06",
      subjectName: "Mathematics",
      completedAt: created,
    })
  );
  await assertSucceeds(aliceChapters.get());

  // Mismatched chapterId rejected
  await assertFails(
    aliceChapters.doc("c9_math_07").set({
      userId: ALICE_UID,
      chapterId: "c9_math_06",
      subjectName: "Mathematics",
      completedAt: created,
    })
  );

  // SavedNote (no @DocumentId `id` field)
  const aliceNotes = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("notes");
  await assertSucceeds(
    aliceNotes.doc("note_1").set({
      userId: ALICE_UID,
      chapterId: "c9_math_06",
      subjectName: "गणित (Mathematics)",
      titleHi: "रेखाएँ और कोण",
      titleEn: "Lines and Angles",
      contentHi: "अभ्यास 8.2 के महत्वपूर्ण प्रमेय",
      contentEn: "Important theorems from Exercise 8.2",
      createdAt: created,
      updatedAt: created,
    })
  );
  // Reject explicit `id` field matching @DocumentId collision prevention
  await assertFails(
    aliceNotes.doc("note_2").set({
      id: "note_2",
      userId: ALICE_UID,
      chapterId: "c9_math_06",
      subjectName: "गणित (Mathematics)",
      titleHi: "Test",
      titleEn: "Test",
      contentHi: "Body",
      contentEn: "Body",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Homework (`completed` boolean field, not `isCompleted`)
  const aliceHw = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("homework");
  await assertSucceeds(
    aliceHw.doc("hw_1").set({
      userId: ALICE_UID,
      title: "अभ्यास 8.2 हल करें",
      subjectName: "गणित (Mathematics)",
      dueDateLabel: "कल तक • Tomorrow",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceHw.doc("hw_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // CustomChapter
  const aliceCustom = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("customChapters");
  await assertSucceeds(
    aliceCustom.doc("cust_1").set({
      userId: ALICE_UID,
      classNumber: 9,
      subjectIdName: "PHYSICS",
      titleHi: "गति के नियम",
      titleEn: "Laws of Motion",
      summaryHi: "सारांश",
      summaryEn: "Summary",
      keyPointsHi: "मुख्य बिंदु",
      keyPointsEn: "Key points",
      createdAt: created,
    })
  );

  // ExamAttempt (immutable once created)
  const aliceAttempts = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("examAttempts");
  await assertSucceeds(
    aliceAttempts.doc("att_1").set({
      userId: ALICE_UID,
      classNumber: 9,
      subjectLabel: "गणित (Mathematics)",
      targetExamYear: 2028,
      totalQuestions: 15,
      correctCount: 13,
      percentage: 86.67,
      durationSeconds: 420,
      createdAt: created,
    })
  );
  // Cannot overwrite correctCount > totalQuestions
  await assertFails(
    aliceAttempts.doc("att_bad").set({
      userId: ALICE_UID,
      classNumber: 9,
      subjectLabel: "गणित (Mathematics)",
      targetExamYear: 2028,
      totalQuestions: 15,
      correctCount: 20,
      percentage: 100.0,
      durationSeconds: 420,
      createdAt: created,
    })
  );
  // ExamAttempts cannot be updated
  await assertFails(
    aliceAttempts.doc("att_1").update({ correctCount: 15 })
  );

  // Bob cannot list, get, or write Alice's private subcollections
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("completedChapters").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("homework").doc("hw_1").delete()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("examAttempts").get()
  );
});

test("Leaderboard: signed-in users can read rankings, can write only their own uid doc, spoofing rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      studentName: "अमन कुमार",
      district: "बिहार • Cloud Rank",
      classNumber: 9,
      examYear: 2028,
      totalPoints: 125,
      testsCompleted: 2,
      averagePercentage: 84.5,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      totalPoints: 185,
      testsCompleted: 3,
      averagePercentage: 88.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Another signed-in student can query the leaderboard (matches Kotlin query)
  await assertSucceeds(
    bobDb
      .collection("leaderboard")
      .orderBy("totalPoints", "desc")
      .limit(50)
      .get()
  );

  // Bob cannot overwrite Alice's leaderboard entry or forge Alice's uid
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      totalPoints: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("leaderboard").doc(BOB_UID).set({
      userId: ALICE_UID,
      studentName: "Spoof",
      district: "बिहार",
      classNumber: 9,
      examYear: 2028,
      totalPoints: 999,
      testsCompleted: 1,
      averagePercentage: 100,
      createdAt: created,
      updatedAt: created,
    })
  );
});
