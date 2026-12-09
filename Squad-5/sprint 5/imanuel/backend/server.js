"use strict";

const express = require("express");
const cors = require("cors");
const payoutRoutes = require("./routes/payout");
const commissionSummaryRoutes = require("./routes/commissionSummary");

const app = express();
const PORT = process.env.PORT || 3002;

app.use(cors());
app.use(express.json());

app.use("/api/v1/payouts", payoutRoutes);
app.use("/api/v1/commissions", commissionSummaryRoutes);

app.get("/health", (_req, res) => {
  res.json({ status: "ok", service: "payout-backend" });
});

app.listen(PORT, () => {
  console.log(`Payout backend berjalan di http://localhost:${PORT}`);
});

module.exports = app;
