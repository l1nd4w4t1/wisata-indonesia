"use strict";

const express = require("express");
const router = express.Router();
const {
  recordCommission,
  getCommissions,
} = require("../controllers/commissionsController");

router.post("/record", recordCommission);
router.get("/", getCommissions);

module.exports = router;
