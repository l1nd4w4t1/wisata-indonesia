'use strict';

const UUID_RE = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const SLUG_RE = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;

/**
 * Pengguna boleh memakai id (UUID) atau slug destinasi di URL.
 * Mengembalikan { kind: 'id' | 'slug', value } atau null bila bentuknya tidak valid.
 * Pemeriksaan bentuk dilakukan di sini supaya teks sembarang tidak sampai ke database
 * (kolom id bertipe uuid akan error bila diberi teks bukan UUID).
 */
function parseDestinationRef(raw) {
  if (typeof raw !== 'string') return null;
  const text = raw.trim();
  if (UUID_RE.test(text)) return { kind: 'id', value: text.toLowerCase() };
  if (text.length <= 250 && SLUG_RE.test(text)) return { kind: 'slug', value: text };
  return null;
}

// Hanya destinasi approved yang boleh dibuka wisatawan.
const FIND_BY_ID_SQL = `
SELECT id, name, slug, latitude, longitude
FROM destinations
WHERE status = 'approved' AND id = $1::uuid
`;

const FIND_BY_SLUG_SQL = `
SELECT id, name, slug, latitude, longitude
FROM destinations
WHERE status = 'approved' AND slug = $1::text
`;

async function findDestination(db, ref) {
  const sql = ref.kind === 'id' ? FIND_BY_ID_SQL : FIND_BY_SLUG_SQL;
  const result = await db.query(sql, [ref.value]);
  if (result.rows.length === 0) return null;
  const row = result.rows[0];
  return {
    id: row.id,
    name: row.name,
    slug: row.slug,
    latitude: Number(row.latitude),
    longitude: Number(row.longitude),
  };
}

module.exports = { parseDestinationRef, findDestination, FIND_BY_ID_SQL, FIND_BY_SLUG_SQL };
