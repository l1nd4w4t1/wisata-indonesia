"use strict";

const express = require("express");
const router = express.Router();
const { getSummary } = require("../controllers/payoutController");

router.get("/summary", getSummary);

module.exports = router;
