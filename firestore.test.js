const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_factory_01";
const BOB_UID = "bob_factory_02";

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

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated users cannot read or write any workspace collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("employees").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("work_logs").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("adjustments").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("operators").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauthorized",
      factoryName: "Factory",
      seeded: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Workspace profile create, update, immutability, and shadow field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  // Valid create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "张建国",
      factoryName: "华精智造精密车间",
      seeded: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      seeded: true,
      updatedAt: pastDate(1000),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject cross-user read or write
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      factoryName: "Hijacked",
      updatedAt: pastDate(500),
    })
  );

  // Reject listing /users root collection
  await assertFails(aliceDb.collection("users").get());
});

test("Employees and Processes CRUD, validation bounds, and @DocumentId guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  // Valid employee create (no id key)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("employees").doc("emp_001").set({
      employeeCode: "EMP-001",
      name: "赵大勇",
      workshop: "一车间-CNC",
      position: "高级技工",
      baseSalary: 2800,
      hourlyRate: 28.5,
      overtimeMultiplier: 1.5,
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("employees").doc("emp_001").update({
      hourlyRate: 30.0,
      updatedAt: pastDate(1000),
    })
  );

  // Reject @DocumentId 'id' field in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("employees").doc("emp_002").set({
      id: "emp_002",
      employeeCode: "EMP-002",
      name: "Bad Field",
      workshop: "一车间",
      position: "技工",
      baseSalary: 2000,
      hourlyRate: 25,
      overtimeMultiplier: 1.5,
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("employees").doc("emp_future").set({
      employeeCode: "EMP-003",
      name: "Future",
      workshop: "一车间",
      position: "技工",
      baseSalary: 2000,
      hourlyRate: 25,
      overtimeMultiplier: 1.5,
      active: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid process create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("processes").doc("proc_001").set({
      processCode: "PROC-A01",
      name: "精密铝合金外壳CNC铣削",
      category: "机加工",
      unitPrice: 4.5,
      unitLabel: "件",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List subcollections matches Kotlin repository queries
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("employees").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("processes").get());

  // Cross-user denied
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("employees").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("processes").doc("proc_001").get());
});

test("WorkLogs CRUD, defect <= quantity invariant, date-monthKey consistency", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  const validLog = {
    workDate: "2026-11-18",
    monthKey: "2026-11",
    employeeId: "emp_001",
    employeeName: "赵大勇",
    employeeCode: "EMP-001",
    workshop: "一车间-CNC",
    workMode: "HYBRID",
    processId: "proc_001",
    processName: "精密铝合金外壳CNC铣削",
    quantity: 120,
    defectQuantity: 2,
    unitPrice: 4.5,
    regularHours: 8.0,
    overtimeHours: 2.0,
    hourlyRate: 28.5,
    overtimeMultiplier: 1.5,
    pieceEarnings: 531.0,
    hourlyEarnings: 313.5,
    totalEarnings: 844.5,
    notes: "白班正常生产",
    recordedBy: "张建国",
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("work_logs").doc("log_001").set(validLog)
  );

  // Update quantity and totals
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("work_logs").doc("log_001").update({
      quantity: 130,
      pieceEarnings: 576.0,
      totalEarnings: 889.5,
      updatedAt: pastDate(1000),
    })
  );

  // Reject defectQuantity > quantity
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("work_logs").doc("log_bad_defect").set({
      ...validLog,
      quantity: 10,
      defectQuantity: 15,
    })
  );

  // Reject mismatched monthKey vs workDate
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("work_logs").doc("log_bad_date").set({
      ...validLog,
      workDate: "2026-11-18",
      monthKey: "2026-10",
    })
  );

  // Reject invalid workMode enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("work_logs").doc("log_bad_mode").set({
      ...validLog,
      workMode: "INVALID",
    })
  );

  // Query by monthKey succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("work_logs").where("monthKey", "==", "2026-11").get()
  );

  // Delete succeeds for owner, fails for Bob
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("work_logs").doc("log_001").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("work_logs").doc("log_001").delete());
});

test("Adjustments, Operators RBAC permissions, and immutable AuditLogs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  // Valid subsidy adjustment
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("adjustments").doc("adj_001").set({
      recordDate: "2026-11-15",
      monthKey: "2026-11",
      employeeId: "emp_001",
      employeeName: "赵大勇",
      employeeCode: "EMP-001",
      type: "SUBSIDY",
      category: "全勤奖",
      amount: 300.0,
      reason: "月度满勤无迟到早退",
      operatorName: "张建国",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject zero or negative adjustment amount
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("adjustments").doc("adj_zero").set({
      recordDate: "2026-11-15",
      monthKey: "2026-11",
      employeeId: "emp_001",
      employeeName: "赵大勇",
      employeeCode: "EMP-001",
      type: "DEDUCTION",
      category: "迟到早退",
      amount: 0,
      reason: "无效金额",
      operatorName: "张建国",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid operator account
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("operators").doc("op_admin").set({
      name: "张建国 (厂长)",
      role: "ADMIN",
      pinCode: "1234",
      boundEmployeeId: "",
      canRecordWork: true,
      canEditDeleteWork: true,
      canManageAdjustments: true,
      canViewReports: true,
      canExportExcel: true,
      canManageSystem: true,
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Update granular permission on operator
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("operators").doc("op_admin").update({
      canExportExcel: false,
      updatedAt: pastDate(1000),
    })
  );

  // Reject non-numeric PIN
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("operators").doc("op_bad_pin").set({
      name: "测试",
      role: "CLERK",
      pinCode: "abcd",
      boundEmployeeId: "",
      canRecordWork: true,
      canEditDeleteWork: false,
      canManageAdjustments: false,
      canViewReports: true,
      canExportExcel: false,
      canManageSystem: false,
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Audit log create succeeds, update is strictly forbidden (immutable)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("audit_001").set({
      action: "导出报表",
      detail: "导出 2026-11 月度绩效Excel文件",
      operatorName: "张建国 (厂长)",
      operatorRole: "ADMIN",
      createdAt: created,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("audit_001").update({
      detail: "Tampered",
    })
  );
});
