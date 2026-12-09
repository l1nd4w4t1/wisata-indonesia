"use strict";

const Commission = require("../models/Commission");

const commissions = [];

function recordCommission(data) {
  const existing = commissions.find(
    (c) => c.transaction_id === data.transactionId
  );
  if (existing) {
    throw new Error("Transaksi sudah tercatat komisi");
  }

  const commission = new Commission(data);
  commissions.push(commission);
  return commission.toObject();
}

function getAllCommissions(filters = {}) {
  let result = [...commissions];

  if (filters.partner_id) {
    result = result.filter((c) => c.partner_id === filters.partner_id);
  }
  if (filters.status) {
    result = result.filter((c) => c.status === filters.status);
  }
  if (filters.start_date) {
    result = result.filter((c) => c.created_at >= filters.start_date);
  }
  if (filters.end_date) {
    result = result.filter((c) => c.created_at <= filters.end_date);
  }

  const page = parseInt(filters.page) || 1;
  const limit = parseInt(filters.limit) || 100;
  const start = (page - 1) * limit;
  const paginated = result.slice(start, start + limit);

  return {
    data: paginated,
    total: result.length,
    page,
    limit,
  };
}

function getCommissionById(id) {
  return commissions.find((c) => c.id === id) || null;
}

module.exports = {
  recordCommission,
  getAllCommissions,
  getCommissionById,
  commissions,
};
