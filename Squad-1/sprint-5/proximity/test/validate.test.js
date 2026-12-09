'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');

const { parseProximityParams } = require('../src/proximity/validate');
const { parseDestinationRef } = require('../src/proximity/destination');
const { pointGeog } = require('../src/proximity/geo-sql');

const params = (obj) => parseProximityParams(new URLSearchParams(obj));

// ---------- Validasi parameter ----------

test('validasi: semua parameter opsional, default radius 5000, limit 10, type all', () => {
  const r = params({});
  assert.equal(r.ok, true);
  assert.deepEqual(r.value, {
    radius: 5000, limit: 10, type: 'all', accommodationType: null, vehicleType: null,
  });
});

test('validasi: radius 1..50000 saja', () => {
  assert.equal(params({ radius: '1' }).ok, true);
  assert.equal(params({ radius: '50000' }).ok, true);
  for (const bad of ['0', '-5', '50001', 'abc', '', '1e999']) {
    const r = params({ radius: bad });
    assert.equal(r.ok, false, `radius=${bad} harus ditolak`);
    assert.equal(r.details[0].field, 'radius');
  }
});

test('validasi: limit bilangan bulat 1..50', () => {
  assert.equal(params({ limit: '50' }).ok, true);
  for (const bad of ['0', '51', '2.5', 'x', '']) {
    assert.equal(params({ limit: bad }).ok, false, `limit=${bad} harus ditolak`);
  }
});

test('validasi: type hanya all, accommodation, transport (huruf besar diterima)', () => {
  assert.equal(params({ type: 'Transport' }).value.type, 'transport');
  assert.equal(params({ type: 'accommodation' }).ok, true);
  assert.equal(params({ type: 'hotel' }).ok, false);
  assert.equal(params({ type: '' }).ok, false);
});

test('validasi: filter jenis dipangkas spasinya, kosong atau terlalu panjang ditolak', () => {
  assert.equal(params({ accommodation_type: '  Homestay ' }).value.accommodationType, 'Homestay');
  assert.equal(params({ vehicle_type: 'Mobil' }).value.vehicleType, 'Mobil');
  assert.equal(params({ accommodation_type: '   ' }).ok, false);
  assert.equal(params({ vehicle_type: 'x'.repeat(51) }).ok, false);
});

test('validasi: semua kesalahan dilaporkan sekaligus per field', () => {
  const r = params({ radius: '0', limit: '0', type: 'x' });
  assert.equal(r.ok, false);
  assert.deepEqual(r.details.map((d) => d.field).sort(), ['limit', 'radius', 'type']);
});

// ---------- Rujukan destinasi di URL ----------

test('rujukan destinasi: UUID dikenali sebagai id (huruf kecil)', () => {
  const ref = parseDestinationRef('F7F2C917-C9D4-400A-A7DF-693F79EBEFC8');
  assert.deepEqual(ref, { kind: 'id', value: 'f7f2c917-c9d4-400a-a7df-693f79ebefc8' });
});

test('rujukan destinasi: slug yang valid dikenali sebagai slug', () => {
  assert.deepEqual(parseDestinationRef('tugu-yogyakarta'), { kind: 'slug', value: 'tugu-yogyakarta' });
  assert.deepEqual(parseDestinationRef('candi-borobudur-2'), { kind: 'slug', value: 'candi-borobudur-2' });
});

test('rujukan destinasi: teks sembarang, spasi, titik koma, dan SQL ditolak', () => {
  for (const bad of ['', ' ', 'Tugu Jogja', "tugu';DROP TABLE destinations;--", 'a/b', '-tugu', 'tugu-', 'TUGU',
    'x'.repeat(251), null, undefined, 42]) {
    assert.equal(parseDestinationRef(bad), null, `${String(bad)} harus ditolak`);
  }
});

// ---------- Potongan SQL bersama ----------

test('rujukan destinasi: teks mirip UUID tetapi bukan UUID dianggap slug (aman, hasilnya 404 di database)', () => {
  assert.deepEqual(parseDestinationRef('f7f2c917-c9d4-400a-a7df-693f79ebefcz'),
    { kind: 'slug', value: 'f7f2c917-c9d4-400a-a7df-693f79ebefcz' });
});

test('pointGeog: bujur dulu, lalu lintang, SRID 4326, geography, memakai alias tabel', () => {
  assert.equal(
    pointGeog('a'),
    'ST_SetSRID(ST_MakePoint(a.longitude::float8, a.latitude::float8), 4326)::geography',
  );
});
