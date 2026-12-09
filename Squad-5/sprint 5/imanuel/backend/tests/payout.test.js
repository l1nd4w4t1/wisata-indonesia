"use strict";

const assert = require("assert");
const payoutService = require("../services/payoutService");
const Payout = require("../models/Payout");
const Redlock = require("../services/redlockService");

let passed = 0;
let failed = 0;

function test(name, fn) {
  try {
    fn();
    console.log("PASS:", name);
    passed++;
  } catch (err) {
    console.log("FAIL:", name, "-", err.message);
    failed++;
  }
}

function reset() {
  payoutService.payouts.length = 0;
  payoutService.commissions.length = 0;
}

function seedCommissions() {
  payoutService.setCommissions([
    {
      id: "c1",
      transaction_id: "txn-001",
      partner_id: "mitra-01",
      amount: 1000000,
      commission_pct: 10,
      commission_amount: 100000,
      status: "pending",
      created_at: new Date().toISOString(),
    },
    {
      id: "c2",
      transaction_id: "txn-002",
      partner_id: "mitra-02",
      amount: 2000000,
      commission_pct: 10,
      commission_amount: 200000,
      status: "pending",
      created_at: new Date().toISOString(),
    },
    {
      id: "c3",
      transaction_id: "txn-003",
      partner_id: "mitra-03",
      amount: 500000,
      commission_pct: 10,
      commission_amount: 50000,
      status: "paid",
      created_at: new Date().toISOString(),
    },
  ]);
}

test("Payout objek memiliki status default pending", () => {
  const p = new Payout({ commissionId: "c1", partnerId: "p1", payoutAmount: 100000 });
  assert.strictEqual(p.status, "pending");
});

test("processPayout membuat entri pencairan", () => {
  reset();
  seedCommissions();
  const payout = payoutService.processPayout("c1", "mitra-01");
  assert.strictEqual(payout.commission_id, "c1");
  assert.strictEqual(payout.partner_id, "mitra-01");
  assert.strictEqual(payout.payout_amount, 100000);
  assert.strictEqual(payout.status, "pending");
  assert.strictEqual(payoutService.payouts.length, 1);
});

test("processPayout menolak komisi yang tidak ditemukan", () => {
  reset();
  seedCommissions();
  assert.throws(() => {
    payoutService.processPayout("c999", "mitra-01");
  }, /Komisi tidak ditemukan/);
});

test("processPayout menolak komisi yang sudah dibayarkan", () => {
  reset();
  seedCommissions();
  payoutService.processPayout("c1", "mitra-01");
  assert.throws(() => {
    payoutService.processPayout("c1", "mitra-01");
  }, /sudah dibayarkan/);
});

test("getSummary mengembalikan total komisi terkumpul, pending, dan sudah dibayarkan", () => {
  reset();
  seedCommissions();
  payoutService.processPayout("c1", "mitra-01");
  const summary = payoutService.getSummary();
  assert.strictEqual(summary.total_komisi_terkumpul, 350000);
  assert.strictEqual(summary.pending_payout, 200000);
  assert.strictEqual(summary.sudah_dibayar, 150000);
});

test("Redlock mencegah duplikasi kunci pada kunci yang sama", () => {
  const lock = new Redlock();
  const acquired1 = lock.acquire("payout-c1", 5000);
  assert.strictEqual(acquired1, true);
  const acquired2 = lock.acquire("payout-c1", 5000);
  assert.strictEqual(acquired2, false);
  lock.release("payout-c1");
  const acquired3 = lock.acquire("payout-c1", 5000);
  assert.strictEqual(acquired3, true);
});

console.log(`\nHasil: ${passed} lulus, ${failed} gagal`);
process.exit(failed > 0 ? 1 : 0);
