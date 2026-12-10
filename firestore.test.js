const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const BUYER_UID = "buyer_ali_123";
const SELLER_UID = "seller_bilal_456";
const ADMIN_UID = "admin_usman_800";
const SPOOF_UID = "spoof_attacker_999";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: "greenproperties800@gmail.com",
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext(SPOOF_UID, {
    email: "greenproperties800@gmail.com",
    email_verified: false,
  });
}

function sampleSocietyPayload(now) {
  return {
    name: "AL REHMAN GARDEN PHASE 2",
    city: "Lahore",
    description: "LDA Approved Society on Sharaqpur Road",
    comingSoon: false,
    approvalAuthority: "LDA Approved",
    nocNumber: "LDA/DMP-II/3248",
    registryOffice: "Main Sharaqpur Road, Lahore",
    helpline: "+923008006322",
    agentName: "Usman Malik",
    agentPhone: "+923008006322",
    agentDesignation: "Senior Society Desk Lead",
    developedBlocks: ["Block A", "Block B"],
    underDevelopedBlocks: ["Overseas Enclave"],
    residentialTypes: ["PLOT", "HOUSE"],
    commercialTypes: ["PLOT", "SHOP", "PLAZA"],
    residentialSizes: ["3 Marla", "5 Marla", "10 Marla"],
    commercialSizes: ["2 Marla", "4 Marla"],
    allowSell: true,
    allowRent: true,
    requirePlotNumber: true,
    showInstallmentBreakdown: true,
    requireMapPin: true,
    requirePhotos: true,
    createdAt: now,
    updatedAt: now,
  };
}

function samplePropertyPayload(ownerId, status, now) {
  return {
    ownerId,
    societyId: "arg2",
    societyName: "AL REHMAN GARDEN PHASE 2",
    purpose: "SELL",
    blockTier: "DEVELOPED",
    blockName: "Block B",
    zone: "RESIDENTIAL",
    propertyType: "HOUSE",
    sizeLabel: "5 Marla",
    plotNumber: "House 142-B",
    pricePkr: 16500000,
    landCostPkr: 0,
    developmentChargesPkr: 0,
    totalBookingPricePkr: 0,
    paidAmountPkr: 0,
    latitude: 31.6088,
    longitude: 74.2254,
    mapsUrl: "https://maps.google.com/?q=31.6088,74.2254",
    description: "Brand new 5 Marla house",
    mediaCount: 1,
    approvalStatus: status,
    disapprovalTags: [],
    disapprovalReason: "",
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("societies").get());
  await assertFails(unauthDb.collection("properties").where("approvalStatus", "==", "APPROVED").get());
  await assertFails(unauthDb.collection("leads").get());
  await assertFails(unauthDb.collection("users").doc(BUYER_UID).get());
});

test("User profile isolation and strict anti-admin-escalation", async () => {
  const now = new Date(Date.now() - 2000);
  const buyerDb = testEnv.authenticatedContext(BUYER_UID, { email: "ali@example.pk", email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext(SELLER_UID, { email: "bilal@example.pk", email_verified: true }).firestore();

  // Regular user cannot self-assign ADMIN role
  await assertFails(
    buyerDb.collection("users").doc(BUYER_UID).set({
      userId: BUYER_UID,
      displayName: "Ali",
      email: "ali@example.pk",
      phone: "+923001112233",
      phoneVerified: true,
      role: "ADMIN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Regular user can create BUYER profile
  await assertSucceeds(
    buyerDb.collection("users").doc(BUYER_UID).set({
      userId: BUYER_UID,
      displayName: "Ali",
      email: "ali@example.pk",
      phone: "+923001112233",
      phoneVerified: true,
      role: "BUYER",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read and list rejected
  await assertFails(sellerDb.collection("users").doc(BUYER_UID).get());
  await assertFails(sellerDb.collection("users").get());
});

test("Email spoofing with email_verified=false is rejected for Admin actions", async () => {
  const now = new Date(Date.now() - 2000);
  const spoofDb = spoofedAdminContext().firestore();
  await assertFails(spoofDb.collection("societies").doc("arg2").set(sampleSocietyPayload(now)));
});

test("Verified Admin can create societies and audit properties; Seller Escrow PII stays isolated", async () => {
  const now = new Date(Date.now() - 5000);
  const adminDb = adminContext().firestore();
  const sellerDb = testEnv.authenticatedContext(SELLER_UID, { email: "bilal@example.pk", email_verified: true }).firestore();
  const buyerDb = testEnv.authenticatedContext(BUYER_UID, { email: "ali@example.pk", email_verified: true }).firestore();

  await assertSucceeds(adminDb.collection("societies").doc("arg2").set(sampleSocietyPayload(now)));

  // Seller cannot self-approve
  await assertFails(
    sellerDb.collection("properties").doc("prop_1").set(samplePropertyPayload(SELLER_UID, "APPROVED", now))
  );

  // Seller cannot submit RENT + PLOT
  const badRentPlot = { ...samplePropertyPayload(SELLER_UID, "PENDING", now), purpose: "RENT", propertyType: "PLOT" };
  await assertFails(sellerDb.collection("properties").doc("prop_bad").set(badRentPlot));

  // Seller submits valid PENDING property + private contact
  await assertSucceeds(
    sellerDb.collection("properties").doc("prop_1").set(samplePropertyPayload(SELLER_UID, "PENDING", now))
  );
  await assertSucceeds(
    sellerDb.collection("properties").doc("prop_1").collection("privateContact").doc("seller").set({
      ownerId: SELLER_UID,
      sellerName: "Bilal",
      sellerPhone: "+923004112233",
      sellerEmail: "bilal@example.pk",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Buyer CANNOT read PENDING property or private seller contact
  await assertFails(buyerDb.collection("properties").doc("prop_1").get());
  await assertFails(buyerDb.collection("properties").doc("prop_1").collection("privateContact").doc("seller").get());

  // Admin approves property
  await assertSucceeds(
    adminDb.collection("properties").doc("prop_1").update({
      approvalStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Buyer can query APPROVED listings, STILL cannot read private seller contact!
  await assertSucceeds(buyerDb.collection("properties").where("approvalStatus", "==", "APPROVED").get());
  await assertFails(buyerDb.collection("properties").doc("prop_1").collection("privateContact").doc("seller").get());

  // Admin CAN read private seller contact
  await assertSucceeds(adminDb.collection("properties").doc("prop_1").collection("privateContact").doc("seller").get());

  // Buyer creates Escrow Lead; cannot list other users' leads
  await assertSucceeds(
    buyerDb.collection("leads").doc("lead_1").set({
      buyerId: BUYER_UID,
      buyerName: "Ali",
      buyerPhone: "+923001112233",
      buyerEmail: "ali@example.pk",
      propertyId: "prop_1",
      propertySummary: "5 Marla HOUSE • Block B",
      societyName: "AL REHMAN GARDEN PHASE 2",
      message: "Schedule viewing",
      status: "NEW",
      adminNotes: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(buyerDb.collection("leads").where("buyerId", "==", BUYER_UID).get());
  await assertFails(buyerDb.collection("leads").get());
  await assertFails(sellerDb.collection("leads").doc("lead_1").get());
});

test("Admin security config strictly enforces official +923008006322 recovery phone", async () => {
  const now = new Date(Date.now() - 1000);
  const adminDb = adminContext().firestore();
  const pinHash = "a".repeat(64);

  await assertFails(
    adminDb.collection("adminSecurity").doc("config").set({
      pinHash,
      recoveryPhone: "+923001111111",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("adminSecurity").doc("config").set({
      pinHash,
      recoveryPhone: "+923008006322",
      updatedAt: now,
    })
  );
});
