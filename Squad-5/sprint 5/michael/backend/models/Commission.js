"use strict";

class Commission {
  constructor({ transactionId, partnerId, amount, commissionPct }) {
    this.id = Date.now().toString(36) + Math.random().toString(36).slice(2, 7);
    this.transaction_id = transactionId;
    this.partner_id = partnerId;
    this.amount = parseFloat(amount);
    this.commission_pct = parseFloat(commissionPct);
    this.commission_amount = parseFloat((this.amount * (this.commission_pct / 100)).toFixed(2));
    this.status = "pending";
    this.created_at = new Date().toISOString();
    this.updated_at = this.created_at;
  }

  toObject() {
    return {
      id: this.id,
      transaction_id: this.transaction_id,
      partner_id: this.partner_id,
      amount: this.amount,
      commission_pct: this.commission_pct,
      commission_amount: this.commission_amount,
      status: this.status,
      created_at: this.created_at,
      updated_at: this.updated_at,
    };
  }
}

module.exports = Commission;
