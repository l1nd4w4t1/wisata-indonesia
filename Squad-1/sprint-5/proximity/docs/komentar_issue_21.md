# Teks komentar Issue #21

Tempel setiap bagian di komentar Issue dan lampirkan screenshot yang disebut.

## Bagian Anastasya

**[Sprint 5][Squad 1] Fondasi dan sisi penginapan: selesai**

- Validasi parameter `radius`, `limit`, `type`, filter; pencarian destinasi lewat UUID atau slug (hanya `approved`).
- Query penginapan terdekat dengan PostGIS (`ST_DWithin`, `ST_Distance`), indeks GIST tambahan pada `accommodations`, data demo `[DEMO]`.
- Harga termurah hanya dari kamar tersedia; penginapan tanpa koordinat tidak ditampilkan.
- Bukti: screenshot `npm test` (21 lulus, test milik bagian ini).
- PR: `Refs #21`

## Bagian Dicho

**[Sprint 5][Squad 1] Sisi transportasi, endpoint, dan pembuktian: selesai**

- Query transportasi terdekat, indeks GIST pada `transport_services`, data demo.
- Endpoint `GET /api/v1/destinations/{id|slug}/proximity` dengan kode 200/400/404/405/500.
- Bukti: screenshot `sql/05_cek_proximity.sql` (hasil dan EXPLAIN dengan indeks GIST), `npm test` penuh dengan database (43 lulus), `curl` ke Tugu Yogyakarta.
- PR: `Closes #21`

## Catatan untuk Squad Lead

- Tanggal Sprint 5 di Issue (05–19 Jan 2027) berbeda dengan roadmap repo (08–15 Des 2026). Mohon konfirmasi.
- Issue tidak memuat acceptance criteria; kontrak endpoint ada di `README.md` bagian 5.
