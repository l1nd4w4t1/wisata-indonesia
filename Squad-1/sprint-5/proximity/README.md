# Sprint 5 Squad 1: Penginapan dan Transportasi Terdekat

Issue #21, Epic Proximity Exploration. Dikerjakan Anastasya Geovani Manurung dan Cornelius Dicho Dharmawan.

## Tujuan

Wisatawan yang sedang melihat satu destinasi bisa tahu penginapan dan layanan transportasi apa saja yang ada di sekitarnya, dari yang paling dekat. Jaraknya dihitung pakai PostGIS dan hasilnya diambil lewat satu endpoint:

```
GET /api/v1/destinations/{id atau slug}/proximity?radius=5000
```

Data penginapan dan transportasi diambil dari tabel Squad 4 (`accommodations`, `accommodation_rooms`, `transport_services`). Tabel itu tidak kami ubah, kami hanya menambah indeks GIST supaya pencarian radius lebih cepat.

## Pembagian

Anastasya mengerjakan kerangka proyek, validasi parameter, pencarian destinasi, query penginapan, indeks dan data demo penginapan, serta dokumentasi.

Dicho mengerjakan query transportasi, endpoint (`handler.js` dan `server.js`), indeks dan data demo transportasi, test API dan integrasi, serta pengecekan di database (`sql/05_cek_proximity.sql`).

Bagian Dicho masuk lewat PR terpisah setelah PR ini digabung, karena file-nya memakai `geo-sql.js`, `validate.js`, `destination.js`, dan `accommodations.js` dari PR ini.

## Isi folder (bagian PR ini)

```
proximity/
  package.json, .env.example
  src/db.js, src/http-utils.js
  src/proximity/geo-sql.js          rumus titik PostGIS yang dipakai bersama
  src/proximity/validate.js         cek radius, limit, type, dan filter
  src/proximity/destination.js      cari destinasi dari UUID atau slug
  src/proximity/accommodations.js   query penginapan terdekat
  sql/01_index_penginapan.sql       indeks GIST
  sql/03_seed_penginapan_demo.sql   data demo, namanya diawali [DEMO]
  test/                             test validasi dan penginapan
  docs/                             contoh respons dan catatan lain
```

## Cara menjalankan

Butuh Node.js 20.6 ke atas dan PostgreSQL dengan PostGIS. Skema Squad 1 (Sprint 1) dan tabel Squad 4 harus sudah ada di database.

```
psql -d <database> -f sql/01_index_penginapan.sql
psql -d <database> -f sql/03_seed_penginapan_demo.sql
npm install
npm test
```

SQL-nya aman dijalankan ulang. Server dan endpoint lengkap ada di bagian Dicho.

## Parameter

- `radius`: dalam meter, default 5000, boleh 1 sampai 50000.
- `limit`: default 10 per jenis, boleh 1 sampai 50.
- `type`: `all`, `accommodation`, atau `transport`.
- `accommodation_type` dan `vehicle_type`: filter opsional, tidak peka huruf besar kecil.

Penginapan atau transportasi yang tidak punya koordinat tidak ditampilkan. Harga termurah (`min_price`) hanya dihitung dari kamar yang masih tersedia.

## Hasil pengujian (bagian penginapan)

`npm test` di folder ini: 21 test lulus.

Query penginapan juga dicoba langsung di PostgreSQL dengan PostGIS, dari titik Tugu Yogyakarta dengan radius 5000 m:

- [DEMO] Hotel Tugu Plaza, sekitar 92 m, kamar sedang habis
- [DEMO] Homestay Malioboro, sekitar 965 m, harga mulai 250.000, 4 kamar tersedia

Hotel Nusantara (Indramayu) dan Villa Puncak Indah (Bogor) dari data Squad 4 tidak muncul karena jauh dari Yogyakarta.

## Catatan

- Jarak dihitung garis lurus, bukan jarak lewat jalan.
- Penginapan di Squad 4 tidak punya kolom yang menghubungkannya ke destinasi, jadi pencarian murni berdasarkan koordinat.
