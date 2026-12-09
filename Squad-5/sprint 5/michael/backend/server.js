"use strict";

const express = require("express");
const cors = require("cors");
const commissionRoutes = require("./routes/commissions");

const app = express();
const PORT = process.env.PORT || 3001;

app.use(cors());
app.use(express.json());

app.use("/api/v1/commissions", commissionRoutes);

app.get("/health", (_req, res) => {
  res.json({ status: "ok", service: "commissions-backend" });
});

app.listen(PORT, () => {
  console.log(`Commissions backend berjalan di http://localhost:${PORT}`);
});

module.exports = app;
