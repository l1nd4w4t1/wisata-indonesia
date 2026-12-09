"use strict";

const commissionService = require("../services/commissionService");

function recordCommission(req, res) {
  try {
    const { transaction_id, partner_id, amount, commission_pct } = req.body;

    if (!transaction_id || !partner_id || !amount || !commission_pct) {
      return res.status(400).json({
        error: "transaction_id, partner_id, amount, dan commission_pct wajib diisi",
      });
    }

    const commission = commissionService.recordCommission({
      transactionId: transaction_id,
      partnerId: partner_id,
      amount,
      commissionPct: commission_pct,
    });

    return res.status(201).json(commission);
  } catch (err) {
    if (err.message === "Transaksi sudah tercatat komisi") {
      return res.status(409).json({ error: err.message });
    }
    return res.status(500).json({ error: err.message });
  }
}

function getCommissions(req, res) {
  const filters = {
    partner_id: req.query.partner_id,
    status: req.query.status,
    start_date: req.query.start_date,
    end_date: req.query.end_date,
    page: req.query.page,
    limit: req.query.limit,
  };

  const result = commissionService.getAllCommissions(filters);
  return res.json(result);
}

module.exports = {
  recordCommission,
  getCommissions,
};
