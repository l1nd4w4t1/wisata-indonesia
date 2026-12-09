"use strict";

const Payout = require("../models/Payout");
const Redlock = require("../services/redlockService");

const commissions = [];
const payouts = [];
const redlock = new Redlock();

function setCommissions(list) {
  commissions.length = 0;
  commissions.push(...list);
}

function processPayout(commissionId, partnerId) {
  const commission = commissions.find((c) => c.id === commissionId);
  if (!commission) {
    throw new Error("Komisi tidak ditemukan");
  }
  if (commission.status !== "pending") {
    throw new Error("Komisi sudah dibayarkan atau tidak dapat diproses");
  }

  const lockKey = `payout-${commissionId}`;
  const acquired = redlock.acquire(lockKey, 30000);
  if (!acquired) {
    throw new Error("Komisi sedang diproses oleh transaksi lain");
  }

  try {
    const payout = new Payout({
      commissionId: commission.id,
      partnerId: partnerId,
      payoutAmount: commission.commission_amount,
    });
    payouts.push(payout);

    commission.status = "paid";
    commission.paid_at = new Date().toISOString();
    commission.updated_at = commission.paid_at;

    return payout.toObject();
  } finally {
    redlock.release(lockKey);
  }
}

function getSummary() {
  const totalTerkumpul = commissions.reduce((sum, c) => sum + c.commission_amount, 0);
  const pending = commissions
    .filter((c) => c.status === "pending")
    .reduce((sum, c) => sum + c.commission_amount, 0);
  const sudahDibayar = commissions
    .filter((c) => c.status === "paid")
    .reduce((sum, c) => sum + c.commission_amount, 0);

  return {
    total_komisi_terkumpul: totalTerkumpul,
    pending_payout: pending,
    sudah_dibayar: sudahDibayar,
    total_payout: payouts.length,
  };
}

function getPayouts() {
  return [...payouts];
}

module.exports = {
  setCommissions,
  processPayout,
  getSummary,
  getPayouts,
  commissions,
  payouts,
};
