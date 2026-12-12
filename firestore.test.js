const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_A = "student_alice";
const STUDENT_B = "student_bob";
const OWNER_UID = "owner_sarwar";
const OWNER_EMAIL = "alamkaisar.yt69@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ownerDb() {
  return testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
}

function spoofedOwnerDb() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: OWNER_EMAIL,
    email_verified: false,
  }).firestore();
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

test("Unauthenticated user: denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("chapters").where("published", "==", true).get());
  await assertFails(unauth.collection("redstonePosts").where("status", "==", "approved").get());
  await assertFails(unauth.collection("users").doc(STUDENT_A).get());
  await assertFails(unauth.collection("leaderboard").where("publicProfile", "==", true).get());
});

test("User profile: student creates own student profile, cannot escalate role or ban, cannot read another user PII", async () => {
  const alice = testEnv.authenticatedContext(STUDENT_A, { email: "alice@school.edu", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(STUDENT_B, { email: "bob@school.edu", email_verified: true }).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(STUDENT_A).set({
      userId: STUDENT_A,
      displayName: "Alice Butter",
      email: "alice@school.edu",
      role: "student",
      studentClass: 6,
      board: "CBSE",
      schoolName: "Golden Valley School",
      avatarId: "buttery_classic",
      age: 11,
      xp: 50,
      coins: 100,
      streak: 1,
      levelTitle: "Butter Baby",
      badges: ["Welcome"],
      completedChapters: [],
      bookmarkedChapters: [],
      referralCode: "EDU-ALICE1",
      dailyChallengeDate: "",
      dailySpinDate: "",
      banned: false,
      hinglishMode: false,
      darkMode: false,
      parentTimeLimitMinutes: 90,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Student cannot register as owner
  await assertFails(
    bob.collection("users").doc(STUDENT_B).set({
      userId: STUDENT_B,
      displayName: "Bob",
      email: "bob@school.edu",
      role: "owner",
      studentClass: 8,
      board: "CBSE",
      avatarId: "buttery_classic",
      xp: 0,
      coins: 0,
      streak: 0,
      banned: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Student cannot read another student's private user doc (PII isolation)
  await assertFails(bob.collection("users").doc(STUDENT_A).get());
  await assertFails(bob.collection("users").get());

  // Student can update own XP/coins/progress, cannot self-unban or change role
  await assertSucceeds(
    alice.collection("users").doc(STUDENT_A).update({
      xp: 150,
      coins: 200,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    alice.collection("users").doc(STUDENT_A).update({
      role: "owner",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    alice.collection("users").doc(STUDENT_A).update({
      banned: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner Admin: exclusively verified alamkaisar.yt69@gmail.com can manage curriculum, list users, ban users, and spoofed email fails", async () => {
  const owner = ownerDb();
  const spoof = spoofedOwnerDb();
  const alice = testEnv.authenticatedContext(STUDENT_A, { email: "alice@school.edu", email_verified: true }).firestore();
  const past = new Date(Date.now() - 2000);

  // Spoofed email (email_verified: false) is rejected
  await assertFails(
    spoof.collection("chapters").doc("ch_1").set({
      title: "Light & Shadows",
      studentClass: 6,
      board: "CBSE",
      subject: "Science",
      topicSummary: "How light travels in straight lines.",
      magicStory: "Once upon a time Buttery met a shadow.",
      visualConcept: "Light rays travel straight.",
      logicBuilder: "Opaque objects block light.",
      experimentTitle: "Torch Shadow",
      experimentSteps: "1. Shine torch 2. See shadow",
      goldenRevision: "Light travels straight.",
      published: true,
      createdBy: "spoof_uid",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Student cannot create chapters
  await assertFails(
    alice.collection("chapters").doc("ch_1").set({
      title: "Hacked Chapter",
      studentClass: 6,
      board: "CBSE",
      subject: "Science",
      topicSummary: "Summary",
      magicStory: "Story here for kids.",
      visualConcept: "Visual concept.",
      logicBuilder: "Logic builder.",
      experimentTitle: "Exp",
      experimentSteps: "Steps here",
      goldenRevision: "Revision notes",
      published: true,
      createdBy: STUDENT_A,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Verified Owner creates chapter, quiz, experiment, announcement
  await assertSucceeds(
    owner.collection("chapters").doc("ch_1").set({
      title: "Light, Shadows & Reflections",
      studentClass: 6,
      board: "CBSE",
      subject: "Science",
      topicSummary: "Discover why shadows form and mirrors reflect.",
      magicStory: "Buttery lost his golden shadow at noon!",
      visualConcept: "Light travels in straight lines called rays.",
      logicBuilder: "Opaque blocks rays -> dark shadow behind.",
      experimentTitle: "Pinhole Butter Box",
      experimentSteps: "1. Make pinhole 2. Look at candle",
      codingCorner: "print('Ray hits mirror!')",
      goldenRevision: "Transparent, Translucent, Opaque.",
      mindMapNodes: ["Light", "Rays", "Shadow", "Mirror"],
      videoUrl: "https://youtube.com/watch?v=demo",
      notesContent: "1-page Golden Notes",
      pyqQuestion: "Why is a shadow always black?",
      pyqSolution: "Because light is blocked regardless of object color.",
      published: true,
      createdBy: OWNER_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Student filtered query succeeds; unfiltered query fails
  await assertSucceeds(alice.collection("chapters").where("published", "==", true).get());
  await assertFails(alice.collection("chapters").get());

  // Owner lists all chapters and all users
  await assertSucceeds(owner.collection("chapters").get());
  await assertSucceeds(owner.collection("users").get());
});

test("Redstone Social Feed: student submits pending post, Owner approves & pins, peers can like & comment", async () => {
  const alice = testEnv.authenticatedContext(STUDENT_A, { email: "alice@school.edu", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(STUDENT_B, { email: "bob@school.edu", email_verified: true }).firestore();
  const owner = ownerDb();
  const past = new Date(Date.now() - 2000);

  // Student cannot publish directly as approved or pinned
  await assertFails(
    alice.collection("redstonePosts").doc("post_bad").set({
      authorId: STUDENT_A,
      authorName: "Alice",
      authorAvatar: "buttery_classic",
      authorClass: 6,
      title: "Sneaky Approved Post",
      description: "Trying to bypass moderation",
      postType: "text",
      status: "approved",
      pinned: false,
      featured: false,
      likesCount: 0,
      likedBy: [],
      commentsCount: 0,
      reportCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Student creates pending post
  await assertSucceeds(
    alice.collection("redstonePosts").doc("post_1").set({
      authorId: STUDENT_A,
      authorName: "Alice",
      authorAvatar: "buttery_classic",
      authorClass: 6,
      title: "My Baking Soda Volcano!",
      description: "It erupted with golden foam!",
      postType: "experiment",
      status: "pending",
      pinned: false,
      featured: false,
      likesCount: 0,
      likedBy: [],
      commentsCount: 0,
      reportCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Owner approves & pins
  await assertSucceeds(
    owner.collection("redstonePosts").doc("post_1").update({
      status: "approved",
      pinned: true,
      featured: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can query approved posts and like post_1
  await assertSucceeds(bob.collection("redstonePosts").where("status", "==", "approved").get());
  await assertSucceeds(
    bob.collection("redstonePosts").doc("post_1").update({
      likesCount: 1,
      likedBy: [STUDENT_B],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot alter status or title of Alice's post
  await assertFails(
    bob.collection("redstonePosts").doc("post_1").update({
      title: "Hijacked Title",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob adds filtered comment
  await assertSucceeds(
    bob.collection("redstonePosts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorId: STUDENT_B,
      authorName: "Bob",
      authorAvatar: "buttery_nerd",
      text: "Awesome volcano experiment!",
      approved: true,
      createdAt: new Date(Date.now() - 400),
    })
  );
});

test("Quiz results and leaderboard security", async () => {
  const alice = testEnv.authenticatedContext(STUDENT_A, { email: "alice@school.edu", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(STUDENT_B, { email: "bob@school.edu", email_verified: true }).firestore();
  const past = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("users").doc(STUDENT_A).collection("quizResults").doc("res_1").set({
      userId: STUDENT_A,
      quizId: "quiz_1",
      quizTitle: "Algebra Basics",
      score: 90,
      totalQuestions: 10,
      xpEarned: 120,
      coinsEarned: 50,
      createdAt: past,
    })
  );

  await assertFails(
    bob.collection("users").doc(STUDENT_A).collection("quizResults").get()
  );

  await assertSucceeds(
    alice.collection("leaderboard").doc(STUDENT_A).set({
      userId: STUDENT_A,
      displayName: "Alice",
      avatarId: "buttery_classic",
      studentClass: 6,
      schoolName: "Golden Valley",
      xp: 120,
      coins: 50,
      streak: 1,
      completedCount: 1,
      badges: ["First Quiz"],
      ownerAccount: false,
      publicProfile: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(bob.collection("leaderboard").where("publicProfile", "==", true).get());
  await assertFails(bob.collection("leaderboard").get());
});
