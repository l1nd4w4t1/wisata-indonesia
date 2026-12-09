'use strict';

/**
 * Potongan SQL bersama untuk penginapan dan transportasi.
 *
 * Tabel accommodations dan transport_services (Squad 4) menyimpan koordinat sebagai
 * dua kolom angka (latitude, longitude), bukan kolom geometry. Supaya bisa dihitung
 * dengan PostGIS, keduanya dirangkai menjadi titik geography di dalam query:
 *
 *   ST_MakePoint(longitude, latitude)   <- bujur dulu, baru lintang
 *   ST_SetSRID(..., 4326)               <- sistem koordinat GPS (WGS 84)
 *   ::geography                         <- hitungan dalam METER di permukaan bumi
 *
 * Ekspresi yang SAMA persis dibuat sebagai indeks di sql/01_*.sql dan sql/02_*.sql,
 * sehingga PostgreSQL dapat memakai indeks itu pada ST_DWithin.
 */
function pointGeog(alias) {
  return `ST_SetSRID(ST_MakePoint(${alias}.longitude::float8, ${alias}.latitude::float8), 4326)::geography`;
}

/**
 * Titik pusat pencarian = koordinat destinasi yang sedang dibuka.
 * Parameter $1 selalu id destinasi (uuid).
 */
const ORIGIN_CTE = `origin AS (
  SELECT coordinates::geography AS geog FROM destinations WHERE id = $1::uuid
)`;

/** Jarak dalam meter dibulatkan 1 desimal untuk respons. */
function roundDistance(value) {
  return Math.round(Number(value) * 10) / 10;
}

module.exports = { pointGeog, ORIGIN_CTE, roundDistance };
