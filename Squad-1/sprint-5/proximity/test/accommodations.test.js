'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const { ACCOMMODATIONS_SQL, findAccommodations, mapAccommodation } = require('../src/proximity/accommodations');

const squash = (s) => s.replace(/\s+/g, ' ');

test('SQL penginapan: ST_DWithin pada titik geography, urut jarak terdekat, ada LIMIT', () => {
  const sql = squash(ACCOMMODATIONS_SQL);
  assert.match(sql, /ST_DWithin\(ST_SetSRID\(ST_MakePoint\(a\.longitude::float8, a\.latitude::float8\), 4326\)::geography, o\.geog, \$2::float8\)/);
  assert.match(sql, /ORDER BY distance_m ASC, a\.accommodation_id ASC/);
  assert.match(sql, /LIMIT \$3::int/);
});

test('SQL penginapan: baris tanpa koordinat dikecualikan', () => {
  const sql = squash(ACCOMMODATIONS_SQL);
  assert.match(sql, /a\.latitude IS NOT NULL/);
  assert.match(sql, /a\.longitude IS NOT NULL/);
});

test('SQL penginapan: harga mulai hanya dari kamar yang masih tersedia', () => {
  const sql = squash(ACCOMMODATIONS_SQL);
  assert.match(sql, /MIN\(ar\.base_price\) FILTER \(WHERE ar\.available_rooms > 0\)/);
  assert.match(sql, /LEFT JOIN LATERAL/); // penginapan tanpa kamar tetap tampil
});

test('SQL penginapan: titik pusat diambil dari destinasi lewat id', () => {
  const sql = squash(ACCOMMODATIONS_SQL);
  assert.match(sql, /SELECT coordinates::geography AS geog FROM destinations WHERE id = \$1::uuid/);
});

test('SQL penginapan: filter jenis tidak membedakan huruf besar/kecil', () => {
  assert.match(squash(ACCOMMODATIONS_SQL), /\$4::text IS NULL OR lower\(a\.accommodation_type\) = lower\(\$4::text\)/);
});

test('indeks di sql/01 memakai ekspresi yang sama dengan query (syarat agar indeks terpakai)', () => {
  const index = fs.readFileSync(path.join(__dirname, '..', 'sql', '01_index_penginapan.sql'), 'utf8');
  assert.match(index, /USING gist \(\(ST_SetSRID\(ST_MakePoint\(longitude::float8, latitude::float8\), 4326\)::geography\)\)/);
  assert.match(index, /WHERE latitude IS NOT NULL AND longitude IS NOT NULL/);
});

test('findAccommodations mengirim argumen (id, radius, limit, jenis) dengan urutan benar', async () => {
  let captured;
  const db = { query: async (sql, args) => { captured = args; return { rows: [] }; } };
  await findAccommodations(db, { destinationId: 'abc', radius: 3000, limit: 5, accommodationType: 'Homestay' });
  assert.deepEqual(captured, ['abc', 3000, 5, 'Homestay']);
  await findAccommodations(db, { destinationId: 'abc', radius: 3000, limit: 5, accommodationType: null });
  assert.deepEqual(captured, ['abc', 3000, 5, null]);
});

test('mapAccommodation: angka dari string DB menjadi angka, jarak dibulatkan 1 desimal', () => {
  const row = {
    accommodation_id: 'id-1', name: '[DEMO] Homestay Malioboro', accommodation_type: 'Homestay',
    address: 'Jl. Pasar Kembang', latitude: '-7.7915000', longitude: '110.3668000',
    distance_m: 970.1234, min_price: '250000.00', rooms_available: '4', room_types: '2',
  };
  assert.deepEqual(mapAccommodation(row), {
    id: 'id-1', name: '[DEMO] Homestay Malioboro', accommodation_type: 'Homestay', address: 'Jl. Pasar Kembang',
    latitude: -7.7915, longitude: 110.3668, distance_m: 970.1,
    min_price: 250000, rooms_available: 4, room_types: 2, available: true,
  });
});

test('mapAccommodation: semua kamar penuh -> available=false dan min_price null', () => {
  const m = mapAccommodation({
    accommodation_id: 'id-2', name: 'Hotel', accommodation_type: 'Hotel', address: 'x',
    latitude: '1', longitude: '2', distance_m: 10, min_price: null, rooms_available: '0', room_types: '1',
  });
  assert.equal(m.available, false);
  assert.equal(m.min_price, null);
});

test('mapAccommodation: penginapan tanpa data kamar -> tetap tampil, tidak tersedia', () => {
  const m = mapAccommodation({
    accommodation_id: 'id-3', name: 'Baru', accommodation_type: 'Homestay', address: 'x',
    latitude: '1', longitude: '2', distance_m: 10, min_price: null, rooms_available: 0, room_types: 0,
  });
  assert.equal(m.available, false);
  assert.equal(m.room_types, 0);
});
