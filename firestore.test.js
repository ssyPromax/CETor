const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_cetor_01";
const BOB_UID = "bob_cetor_02";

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

function validProgressPayload(uid = ALICE_UID) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    examLevel: "CET4",
    paperTitle: "2024年6月 四级听力真题（第一套）",
    answeredCount: 2,
    correctCount: 1,
    totalQuestions: 6,
    lastQuestionIndex: 1,
    lastSectionTitle: "Section A 新闻报道 · News Report 1",
    lastAudioPositionMs: 24500,
    answersMap: { q1: "B", q2: "C" },
    completed: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validWrongAnswerPayload(uid = ALICE_UID) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    paperId: "cet4_2024_06_1",
    paperTitle: "2024年6月 四级听力真题（第一套）",
    examLevel: "CET4",
    questionId: "q2",
    questionNumber: 2,
    sectionTitle: "Section A 新闻报道 · News Report 1",
    selectedOption: "C",
    correctOption: "A",
    mastered: false,
    attemptCount: 1,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validVocabPayload(uid = ALICE_UID) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    word: "sustainable",
    phonetic: "/səˈsteɪnəbl/",
    partOfSpeech: "adj.",
    meaningZh: "可持续的；能长期维持的",
    exampleEn: "Cities are investing in sustainable public transit.",
    exampleZh: "城市正在投资可持续公共交通。",
    sourcePaperTitle: "2024年6月 四级听力真题（第一套）",
    mastered: false,
    lookupCount: 1,
    createdAt: ts,
    updatedAt: ts,
  };
}

// --- 1. UNAUTHENTICATED ACCESS DENIAL ---

test("Unauthenticated user cannot read or write any CETor collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("examProgress").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("examProgress")
      .doc("cet4_2024_06_1")
      .set(validProgressPayload())
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("wrongAnswers").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("vocabBook").get()
  );
});

// --- 2. EXAM PROGRESS RULES & KOTLIN PAYLOAD PARITY ---

test("Owner can create, list, partially update, and delete examProgress", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("examProgress")
    .doc("cet4_2024_06_1");

  await assertSucceeds(ref.set(validProgressPayload(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examProgress").get()
  );

  // Partial update: record new answer & position
  await assertSucceeds(
    ref.update({
      answeredCount: 3,
      correctCount: 2,
      lastQuestionIndex: 2,
      lastSectionTitle: "Section B 长对话 · Conversation 1",
      lastAudioPositionMs: 42000,
      answersMap: { q1: "B", q2: "C", q3: "D" },
      completed: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update: audio cursor only
  await assertSucceeds(
    ref.update({
      lastQuestionIndex: 3,
      lastSectionTitle: "Section B 长对话 · Conversation 1",
      lastAudioPositionMs: 55000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(ref.delete());
});

test("ExamProgress rejects cross-user access, ghost fields, @DocumentId id, future timestamps, and invalid counts", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("examProgress")
    .doc("cet4_2024_06_1");

  await assertSucceeds(aliceRef.set(validProgressPayload(ALICE_UID)));

  // Cross-user read & write denied
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("examProgress")
      .doc("cet4_2024_06_1")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("examProgress").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("examProgress")
      .doc("cet4_2024_06_1")
      .update({ lastAudioPositionMs: 1000, updatedAt: new Date(Date.now() - 500) })
  );

  // Reject ghost field ("Shadow Update Test")
  await assertFails(
    aliceRef.update({
      lastAudioPositionMs: 1000,
      updatedAt: new Date(Date.now() - 500),
      isAdmin: true,
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId "id" stored inside document body
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("examProgress")
      .doc("cet4_2023_12_1")
      .set({
        ...validProgressPayload(ALICE_UID),
        id: "cet4_2023_12_1",
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("examProgress")
      .doc("cet6_2024_06_1")
      .set({
        ...validProgressPayload(ALICE_UID),
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  // Reject correctCount > answeredCount
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("examProgress")
      .doc("cet6_2024_06_1")
      .set({
        ...validProgressPayload(ALICE_UID),
        answeredCount: 2,
        correctCount: 5,
      })
  );
});

// --- 3. WRONG ANSWERS RULES & AI ANALYSIS UPDATES ---

test("Owner can create wrongAnswer, save AI analysis, toggle mastery, and re-attempt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("wrongAnswers")
    .doc("cet4_2024_06_1_q2");

  await assertSucceeds(ref.set(validWrongAnswerPayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wrongAnswers").get()
  );

  // Action: Save AI analysis
  await assertSucceeds(
    ref.update({
      errorCategory: "同义替换",
      aiAnalysis: "原文提到 'cut carbon emissions by half'，对应选项 A 的 'halve emissions'。",
      aiKeyTrap: "选项 C 原词复现了 'public budget'，但与题干提问原因不符。",
      aiListeningTip: "听到原因类题干时，重点捕捉 because / due to 后的动词短语同义改写。",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action: Toggle mastered
  await assertSucceeds(
    ref.update({
      mastered: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Action: Re-attempt wrong answer
  await assertSucceeds(
    ref.update({
      selectedOption: "D",
      mastered: false,
      attemptCount: 2,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject mutating immutable paperId / questionId
  await assertFails(
    ref.update({
      paperId: "other_paper",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  await assertSucceeds(ref.delete());
});

// --- 4. VOCAB BOOK RULES ---

test("Owner can create, update, list, and delete vocabBook entries; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("vocabBook")
    .doc("sustainable");

  await assertSucceeds(ref.set(validVocabPayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vocabBook").get()
  );

  await assertSucceeds(
    ref.update({
      mastered: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    ref.update({
      lookupCount: 2,
      meaningZh: "可持续的；环保且能长期维持的",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user access denied
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("vocabBook")
      .doc("sustainable")
      .get()
  );

  // Invalid word ID poisoning rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("vocabBook")
      .doc("bad id!@#")
      .set(validVocabPayload(ALICE_UID))
  );

  await assertSucceeds(ref.delete());
});
