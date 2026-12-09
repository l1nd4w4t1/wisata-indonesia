"use strict";

const assert = require("assert");
const commissionService = require("../services/commissionService");
const Commission = require("../models/Commission");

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

function resetCommissions() {
  commissionService.commissions.length = 0;
}

test("menghitung commission_amount dengan benar", () => {
  const c = new Commission({
    transactionId: "t1",
    partnerId: "p1",
    amount: 1000000,
    commissionPct: 10,
  });
  assert.strictEqual(c.commission_amount, 100000);
});

test("status default adalah pending", () => {
  const c = new Commission({
    transactionId: "t2",
    partnerId: "p2",
    amount: 500000,
    commissionPct: 5,
  });
  assert.strictEqual(c.status, "pending");
});

test("recordCommission menyimpan dan mengembalikan entri", () => {
  resetCommissions();
  const result = commissionService.recordCommission({
    transactionId: "t3",
    partnerId: "p3",
    amount: 2000000,
    commissionPct: 15,
  });
  assert.strictEqual(result.transaction_id, "t3");
  assert.strictEqual(result.partner_id, "p3");
  assert.strictEqual(result.amount, 2000000);
  assert.strictEqual(result.commission_pct, 15);
  assert.strictEqual(result.commission_amount, 300000);
  assert.strictEqual(result.status, "pending");
  assert.strictEqual(commissionService.commissions.length, 1);
});

test("recordCommission menolak transaksi duplikat", () => {
  commissionService.recordCommission({
    transactionId: "t4",
    partnerId: "p4",
    amount: 100000,
    commissionPct: 10,
  });
  assert.throws(() => {
    commissionService.recordCommission({
      transactionId: "t4",
      partnerId: "p4",
      amount: 100000,
      commissionPct: 10,
    });
  });
});

test("getAllCommissions filter berdasarkan status", () => {
  resetCommissions();
  commissionService.recordCommission({
    transactionId: "t5",
    partnerId: "p5",
    amount: 100000,
    commissionPct: 10,
  });
  commissionService.recordCommission({
    transactionId: "t6",
    partnerId: "p6",
    amount: 200000,
    commissionPct: 10,
  });
  commissionService.commissions[0].status = "paid";

  const pending = commissionService.getAllCommissions({ status: "pending" });
  assert.strictEqual(pending.data.length, 1);
  assert.strictEqual(pending.data[0].status, "pending");

  const paid = commissionService.getAllCommissions({ status: "paid" });
  assert.strictEqual(paid.data.length, 1);
  assert.strictEqual(paid.data[0].status, "paid");
});

test("getAllCommissions filter berdasarkan partner_id", () => {
  resetCommissions();
  commissionService.recordCommission({
    transactionId: "t7",
    partnerId: "partner-a",
    amount: 100000,
    commissionPct: 10,
  });
  commissionService.recordCommission({
    transactionId: "t8",
    partnerId: "partner-b",
    amount: 200000,
    commissionPct: 10,
  });

  const result = commissionService.getAllCommissions({ partner_id: "partner-a" });
  assert.strictEqual(result.data.length, 1);
  assert.strictEqual(result.data[0].partner_id, "partner-a");
});

test("getAllCommissions paginasi benar", () => {
  resetCommissions();
  for (let i = 1; i <= 25; i++) {
    commissionService.recordCommission({
      transactionId: `t${i}`,
      partnerId: `p${i}`,
      amount: i * 100000,
      commissionPct: 10,
    });
  }
  const page1 = commissionService.getAllCommissions({ page: 1, limit: 10 });
  assert.strictEqual(page1.data.length, 10);
  assert.strictEqual(page1.total, 25);
  assert.strictEqual(page1.page, 1);
});

console.log(`\nHasil: ${passed} lulus, ${failed} gagal`);
process.exit(failed > 0 ? 1 : 0);
