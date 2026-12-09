"use strict";

class Payout {
  constructor({ commissionId, partnerId, payoutAmount }) {
    this.id = Date.now().toString(36) + Math.random().toString(36).slice(2, 7);
    this.commission_id = commissionId;
    this.partner_id = partnerId;
    this.payout_amount = parseFloat(payoutAmount);
    this.status = "pending";
    this.paid_at = null;
    this.created_at = new Date().toISOString();
    this.updated_at = this.created_at;
  }

  toObject() {
    return {
      id: this.id,
      commission_id: this.commission_id,
      partner_id: this.partner_id,
      payout_amount: this.payout_amount,
      status: this.status,
      paid_at: this.paid_at,
      created_at: this.created_at,
      updated_at: this.updated_at,
    };
  }
}

module.exports = Payout;
