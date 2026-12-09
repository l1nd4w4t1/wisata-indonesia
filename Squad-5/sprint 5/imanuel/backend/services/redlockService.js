"use strict";

class Redlock {
  constructor() {
    this.locks = new Map();
  }

  acquire(key, ttlMs = 30000) {
    const now = Date.now();
    const existing = this.locks.get(key);
    if (existing && existing > now) {
      return false;
    }
    this.locks.set(key, now + ttlMs);
    return true;
  }

  release(key) {
    this.locks.delete(key);
  }
}

module.exports = Redlock;
