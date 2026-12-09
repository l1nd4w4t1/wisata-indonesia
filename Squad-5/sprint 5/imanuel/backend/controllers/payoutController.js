"use strict";

const payoutService = require("../services/payoutService");

function processPayout(req, res) {
  try {
    const { commission_id, partner_id } = req.body;

    if (!commission_id || !partner_id) {
      return res.status(400).json({
        error: "commission_id dan partner_id wajib diisi",
      });
    }

    const payout = payoutService.processPayout(commission_id, partner_id);
    return res.status(201).json(payout);
  } catch (err) {
    if (
      err.message === "Komisi tidak ditemukan" ||
      err.message === "Komisi sudah dibayarkan atau tidak dapat diproses" ||
      err.message === "Komisi sedang diproses oleh transaksi lain"
    ) {
      return res.status(409).json({ error: err.message });
    }
    return res.status(500).json({ error: err.message });
  }
}

function getSummary(req, res) {
  const summary = payoutService.getSummary();
  return res.json(summary);
}

module.exports = {
  processPayout,
  getSummary,
};
