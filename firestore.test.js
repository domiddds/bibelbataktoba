const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_user";
const ADMIN_EMAIL = "d4stkr@gmail.com";
const READER_UID = "reader_user";
const OTHER_UID = "other_user";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write content or favorites", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("bible_verses").where("published", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(READER_UID).collection("favorites").get());
  await assertFails(unauthDb.collection("sheet_sources").get());
});

test("Verified admin email can manage sheet_sources and publish content; unverified email spoofing fails", async () => {
  const past = new Date(Date.now() - 2000);
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const sourcePayload = {
    name: "Injil Yohanes",
    targetType: "BIBLE_BOOK",
    subCategory: "JHN",
    csvUrl: "https://docs.google.com/spreadsheets/d/example/pub?output=csv",
    rowCount: 10,
    lastStatus: "OK",
    lastSyncedAt: past,
    createdAt: past,
    updatedAt: past,
  };

  await assertSucceeds(adminDb.collection("sheet_sources").doc("src_jhn").set(sourcePayload));
  await assertSucceeds(adminDb.collection("sheet_sources").get());
  await assertFails(spoofDb.collection("sheet_sources").doc("src_spoof").set(sourcePayload));
  await assertFails(spoofDb.collection("sheet_sources").get());

  // Published daily reading write & update
  await assertSucceeds(adminDb.collection("daily_readings").doc("2026-12-29").set({
    dateKey: "2026-12-29",
    sundayCycle: "B",
    weekdayCycle: "II",
    season: "Oktaf Natal",
    color: "PUTIH",
    rank: "Oktaf",
    titleId: "Hari Kelima dalam Oktaf Natal",
    firstRef: "1Yoh 2:3-11",
    psalmRef: "Mzm 96:1-2a, 2b-3, 5b-6",
    gospelRef: "Luk 2:22-35",
    published: true,
    updatedAt: past,
  }));

  // Reject future timestamp
  await assertFails(adminDb.collection("daily_readings").doc("2026-12-30").set({
    dateKey: "2026-12-30",
    sundayCycle: "B",
    weekdayCycle: "II",
    color: "PUTIH",
    titleId: "Hari Keenam dalam Oktaf Natal",
    published: true,
    updatedAt: new Date(Date.now() + 60000),
  }));
});

test("Readers can query published content but cannot read sheet_sources or mutate shared content", async () => {
  const past = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("hymns").doc("betk_1").set({
      book: "BETK",
      number: "1",
      orderIndex: 1,
      category: "Pembukaan",
      title: "Puji ma Jahowa",
      verses: "1. Puji ma Jahowa, ale tondingku.",
      languageCode: "bt",
      published: true,
      updatedAt: past,
    });
    await db.collection("sheet_sources").doc("src_1").set({
      name: "BETK",
      targetType: "HYMNBOOK",
      csvUrl: "https://docs.google.com/spreadsheets/d/example/pub?output=csv",
      createdAt: past,
      updatedAt: past,
    });
  });

  const readerDb = testEnv.authenticatedContext(READER_UID).firestore();
  await assertSucceeds(readerDb.collection("hymns").where("published", "==", true).get());
  await assertFails(readerDb.collection("sheet_sources").get());
  await assertFails(readerDb.collection("hymns").doc("betk_1").update({ title: "Tampered" }));
  await assertFails(readerDb.collection("announcements").doc("ann_1").set({
    category: "Info",
    pinned: false,
    dateLabel: "29 Des 2026",
    title: "Unauthorized",
    body: "Nope",
    published: true,
    createdAt: past,
    updatedAt: past,
  }));
});

test("Owner isolation on user favorites and Rosary/Novena progress", async () => {
  const past = new Date(Date.now() - 2000);
  const readerDb = testEnv.authenticatedContext(READER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  await assertSucceeds(
    readerDb.collection("users").doc(READER_UID).collection("favorites").doc("fav_1").set({
      userId: READER_UID,
      targetType: "VERSE",
      targetId: "JHN_1_1",
      citation: "Yoh 1:1",
      snippet: "Pada mulanya adalah Firman.",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update preserves createdAt
  await assertSucceeds(
    readerDb.collection("users").doc(READER_UID).collection("favorites").doc("fav_1").update({
      note: "Ayat renungan pagi",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field & cross-user access
  await assertFails(
    readerDb.collection("users").doc(READER_UID).collection("favorites").doc("fav_1").update({
      extraField: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(otherDb.collection("users").doc(READER_UID).collection("favorites").get());
  await assertFails(otherDb.collection("users").doc(READER_UID).collection("favorites").doc("fav_1").delete());

  // Progress tracking
  await assertSucceeds(
    readerDb.collection("users").doc(READER_UID).collection("progress").doc("novena_natal").set({
      userId: READER_UID,
      trackType: "NOVENA",
      trackKey: "novena_natal",
      currentStep: 3,
      totalSteps: 9,
      updatedAt: past,
    })
  );
  await assertFails(otherDb.collection("users").doc(READER_UID).collection("progress").doc("novena_natal").get());
});
