'use strict';

const { pointGeog, ORIGIN_CTE, roundDistance } = require('./geo-sql');

/**
 * Penginapan (hotel, villa, homestay, dst.) dalam radius dari sebuah destinasi.
 *
 * Parameter:
 *   $1 = id destinasi (uuid)
 *   $2 = radius (meter)
 *   $3 = limit
 *   $4 = jenis penginapan atau NULL (tanpa membedakan huruf besar/kecil)
 *
 * Info kamar diambil dari accommodation_rooms:
 *   min_price       harga kamar termurah YANG MASIH TERSEDIA (NULL bila semua penuh)
 *   rooms_available jumlah kamar tersedia dari semua tipe
 *   room_types      jumlah tipe kamar
 */
const ACCOMMODATIONS_SQL = `
WITH ${ORIGIN_CTE}
SELECT
  a.accommodation_id,
  a.name,
  a.accommodation_type,
  a.address,
  a.latitude,
  a.longitude,
  ST_Distance(${pointGeog('a')}, o.geog) AS distance_m,
  r.min_price,
  r.rooms_available,
  r.room_types
FROM accommodations a
CROSS JOIN origin o
LEFT JOIN LATERAL (
  SELECT
    MIN(ar.base_price) FILTER (WHERE ar.available_rooms > 0) AS min_price,
    COALESCE(SUM(ar.available_rooms), 0) AS rooms_available,
    COUNT(*) AS room_types
  FROM accommodation_rooms ar
  WHERE ar.accommodation_id = a.accommodation_id
) r ON TRUE
WHERE a.latitude IS NOT NULL
  AND a.longitude IS NOT NULL
  AND ST_DWithin(${pointGeog('a')}, o.geog, $2::float8)
  AND ($4::text IS NULL OR lower(a.accommodation_type) = lower($4::text))
ORDER BY distance_m ASC, a.accommodation_id ASC
LIMIT $3::int
`;

function toNumberOrNull(value) {
  return value === null || value === undefined ? null : Number(value);
}

function mapAccommodation(row) {
  const roomsAvailable = Number(row.rooms_available);
  return {
    id: row.accommodation_id,
    name: row.name,
    accommodation_type: row.accommodation_type,
    address: row.address,
    latitude: Number(row.latitude),
    longitude: Number(row.longitude),
    distance_m: roundDistance(row.distance_m),
    min_price: toNumberOrNull(row.min_price),
    rooms_available: roomsAvailable,
    room_types: Number(row.room_types),
    available: roomsAvailable > 0,
  };
}

async function findAccommodations(db, { destinationId, radius, limit, accommodationType }) {
  const result = await db.query(ACCOMMODATIONS_SQL, [destinationId, radius, limit, accommodationType]);
  return result.rows.map(mapAccommodation);
}

module.exports = { ACCOMMODATIONS_SQL, findAccommodations, mapAccommodation };
