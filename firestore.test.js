const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const TEACHER_A = "teacher_alice";
const TEACHER_B = "teacher_bob";
const ADMIN_UID = "admin_maxwell";
const ADMIN_EMAIL = "maxwelllomnyak@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast() {
  return new Date(Date.now() - 2000);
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write marketplace data", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("resources").get());
  await assertFails(db.collection("orders").get());
  await assertFails(db.collection("users").doc(TEACHER_A).get());
});

test("Teacher profile isolation and role escalation prevention", async () => {
  const aliceDb = testEnv.authenticatedContext(TEACHER_A, { email: "alice@school.ac.ke", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(TEACHER_B, { email: "bob@school.ac.ke", email_verified: true }).firestore();
  const ts = nowPast();

  // Valid teacher profile create
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).set({
      userId: TEACHER_A,
      displayName: "Alice Wanjiku",
      email: "alice@school.ac.ke",
      role: "teacher",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cannot self-assign admin role
  await assertFails(
    bobDb.collection("users").doc(TEACHER_B).set({
      userId: TEACHER_B,
      displayName: "Bob",
      email: "bob@school.ac.ke",
      role: "admin",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read Alice's profile (PII isolation)
  await assertFails(bobDb.collection("users").doc(TEACHER_A).get());

  // Alice cannot escalate own role on update
  await assertFails(
    aliceDb.collection("users").doc(TEACHER_A).update({
      role: "admin",
      updatedAt: nowPast(),
    })
  );
});

test("Admin publishes resource; non-admin cannot create or delete; email spoofing blocked", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_A, { email: "alice@school.ac.ke", email_verified: true }).firestore();
  const ts = nowPast();

  const resPayload = {
    title: "Grade 4 Mathematics Scheme of Work",
    description: "Term 1 scheme template authored by Educators Forum.",
    educationLevel: "Primary",
    grade: "Grade 4",
    learningArea: "Mathematics",
    strand: "Numbers",
    subStrand: "Whole Numbers",
    term: "Term 1",
    academicYear: "2026",
    category: "Schemes of work",
    author: "Educators Forum Team",
    copyrightLicence: "Educators Forum Single-Teacher Licence",
    fileType: "PDF",
    fileSize: "420 KB",
    priceKes: 5,
    verificationStatus: "VERIFIED",
    featured: true,
    version: "1.0",
    downloadCount: 0,
    uploadedBy: ADMIN_UID,
    createdAt: ts,
    updatedAt: ts,
  };

  await assertFails(spoofDb.collection("resources").doc("res_1").set(resPayload));
  await assertFails(teacherDb.collection("resources").doc("res_1").set({ ...resPayload, uploadedBy: TEACHER_A }));
  await assertSucceeds(adminDb.collection("resources").doc("res_1").set(resPayload));
  await assertSucceeds(teacherDb.collection("resources").doc("res_1").get());
  await assertFails(teacherDb.collection("resources").doc("res_1").delete());
});

test("M-Pesa payment security: teachers cannot self-verify orders or forge purchases", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(TEACHER_A, { email: "alice@school.ac.ke", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(TEACHER_B, { email: "bob@school.ac.ke", email_verified: true }).firestore();
  const ts = nowPast();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("resources").doc("res_1").set({
      title: "Lesson Plan Template",
      description: "Editable CBC/CBE lesson plan template.",
      educationLevel: "Primary",
      grade: "Grade 4",
      learningArea: "English",
      term: "Term 1",
      academicYear: "2026",
      category: "Lesson plans",
      author: "Lerte Maxwell",
      copyrightLicence: "Educators Forum Licence",
      fileType: "DOCX",
      fileSize: "180 KB",
      priceKes: 5,
      verificationStatus: "VERIFIED",
      featured: false,
      version: "1.0",
      downloadCount: 0,
      uploadedBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // Valid manual QR order starts strictly as PENDING_VERIFICATION
  await assertSucceeds(
    aliceDb.collection("orders").doc("order_1").set({
      userId: TEACHER_A,
      userEmail: "alice@school.ac.ke",
      resourceId: "res_1",
      resourceTitle: "Lesson Plan Template",
      amountKes: 5,
      paymentMethod: "QR_MANUAL",
      mpesaCode: "SJK4X9P2LM",
      status: "PENDING_VERIFICATION",
      orderRef: "EF-1001",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Teacher CANNOT create a pre-verified order
  await assertFails(
    aliceDb.collection("orders").doc("order_fake").set({
      userId: TEACHER_A,
      userEmail: "alice@school.ac.ke",
      resourceId: "res_1",
      resourceTitle: "Lesson Plan Template",
      amountKes: 5,
      paymentMethod: "QR_MANUAL",
      mpesaCode: "FAKE123",
      status: "VERIFIED",
      orderRef: "EF-1002",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Teacher CANNOT self-verify order
  await assertFails(
    aliceDb.collection("orders").doc("order_1").update({
      status: "VERIFIED",
      updatedAt: nowPast(),
    })
  );

  // Teacher CANNOT forge a purchase entitlement
  await assertFails(
    aliceDb.collection("purchases").doc(`${TEACHER_A}_res_1`).set({
      userId: TEACHER_A,
      resourceId: "res_1",
      resourceTitle: "Lesson Plan Template",
      orderId: "order_1",
      amountKes: 5,
      createdAt: ts,
    })
  );

  // Bob cannot view Alice's order; unfiltered list fails for teacher
  await assertFails(bobDb.collection("orders").doc("order_1").get());
  await assertFails(aliceDb.collection("orders").get());
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", TEACHER_A).get());

  // Verified admin CAN approve order & unlock purchase
  await assertSucceeds(
    adminDb.collection("orders").doc("order_1").update({
      status: "VERIFIED",
      adminNote: "Confirmed M-Pesa statement",
      updatedAt: nowPast(),
    })
  );
  await assertSucceeds(
    adminDb.collection("purchases").doc(`${TEACHER_A}_res_1`).set({
      userId: TEACHER_A,
      resourceId: "res_1",
      resourceTitle: "Lesson Plan Template",
      orderId: "order_1",
      amountKes: 5,
      createdAt: nowPast(),
    })
  );
  await assertSucceeds(aliceDb.collection("purchases").where("userId", "==", TEACHER_A).get());
  await assertFails(bobDb.collection("purchases").doc(`${TEACHER_A}_res_1`).get());
});

test("Community posts and teacher-scoped AI drafts work securely", async () => {
  const aliceDb = testEnv.authenticatedContext(TEACHER_A, { email: "alice@school.ac.ke", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(TEACHER_B, { email: "bob@school.ac.ke", email_verified: true }).firestore();
  const ts = nowPast();

  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("ai_drafts").doc("draft_1").set({
      userId: TEACHER_A,
      toolType: "Lesson Plan",
      title: "Grade 4 Fractions Lesson",
      grade: "Grade 4",
      learningArea: "Mathematics",
      strand: "Numbers",
      subStrand: "Fractions",
      content: "AI-Assisted Draft...",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(TEACHER_A).collection("ai_drafts").get());
  await assertFails(bobDb.collection("users").doc(TEACHER_A).collection("ai_drafts").get());

  await assertSucceeds(
    aliceDb.collection("community_posts").doc("post_1").set({
      authorId: TEACHER_A,
      authorName: "Alice Wanjiku",
      category: "Teaching Ideas",
      title: "Practical CBC group activities",
      body: "Sharing simple low-cost manipulatives for Grade 4 fractions.",
      likesCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("community_posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: nowPast(),
    })
  );
  await assertFails(bobDb.collection("community_posts").doc("post_1").delete());
  await assertSucceeds(aliceDb.collection("community_posts").doc("post_1").delete());
});
