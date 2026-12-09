'use strict';

// Batas parameter pencarian. Diletakkan di satu tempat supaya mudah diubah.
const DEFAULT_RADIUS_M = 5000;
const MAX_RADIUS_M = 50000;
const DEFAULT_LIMIT = 10;
const MAX_LIMIT = 50;
const MAX_FILTER_LENGTH = 50;
const TYPES = ['all', 'accommodation', 'transport'];

function toNumber(raw) {
  if (raw === null || raw === undefined || raw.trim() === '') return NaN;
  return Number(raw);
}

/**
 * Memeriksa query string dari GET /api/v1/destinations/{id|slug}/proximity
 *
 * radius              opsional, meter, 1..50000 (default 5000)
 * limit               opsional, jumlah maksimal PER JENIS (penginapan dan transportasi), 1..50 (default 10)
 * type                opsional: all | accommodation | transport (default all)
 * accommodation_type  opsional, mis. "Homestay" (tanpa membedakan huruf besar/kecil)
 * vehicle_type        opsional, mis. "Mobil" (tanpa membedakan huruf besar/kecil)
 *
 * Mengembalikan { ok: true, value } atau { ok: false, details: [...] }.
 */
function parseProximityParams(searchParams) {
  const details = [];

  let radius = DEFAULT_RADIUS_M;
  if (searchParams.has('radius')) {
    radius = toNumber(searchParams.get('radius'));
    if (!Number.isFinite(radius) || radius < 1 || radius > MAX_RADIUS_M) {
      details.push({ field: 'radius', message: `radius (meter) harus angka antara 1 dan ${MAX_RADIUS_M}` });
    }
  }

  let limit = DEFAULT_LIMIT;
  if (searchParams.has('limit')) {
    limit = toNumber(searchParams.get('limit'));
    if (!Number.isInteger(limit) || limit < 1 || limit > MAX_LIMIT) {
      details.push({ field: 'limit', message: `limit harus bilangan bulat antara 1 dan ${MAX_LIMIT}` });
    }
  }

  let type = 'all';
  if (searchParams.has('type')) {
    type = (searchParams.get('type') || '').trim().toLowerCase();
    if (!TYPES.includes(type)) {
      details.push({ field: 'type', message: `type harus salah satu dari: ${TYPES.join(', ')}` });
    }
  }

  const filters = {};
  for (const field of ['accommodation_type', 'vehicle_type']) {
    filters[field] = null;
    if (searchParams.has(field)) {
      const text = (searchParams.get(field) || '').trim();
      if (text.length === 0 || text.length > MAX_FILTER_LENGTH) {
        details.push({ field, message: `${field} harus berisi 1 sampai ${MAX_FILTER_LENGTH} karakter` });
      } else {
        filters[field] = text;
      }
    }
  }

  if (details.length > 0) return { ok: false, details };
  return {
    ok: true,
    value: {
      radius,
      limit,
      type,
      accommodationType: filters.accommodation_type,
      vehicleType: filters.vehicle_type,
    },
  };
}

module.exports = {
  parseProximityParams,
  DEFAULT_RADIUS_M,
  MAX_RADIUS_M,
  DEFAULT_LIMIT,
  MAX_LIMIT,
  TYPES,
};
