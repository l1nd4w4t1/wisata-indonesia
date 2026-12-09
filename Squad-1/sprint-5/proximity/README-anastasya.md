# Bagian Anastasya (Sprint 5, Squad 1)

Branch: `sprint-5/squad-1-fondasi-penginapan`. PR memakai `Refs #21`, karena Issue ditutup lewat PR Dicho.

## Yang saya kerjakan

Saya mengerjakan lebih dulu karena file bagian Dicho memakai file saya.

1. Kerangka proyek: `package.json`, `.env.example`, `src/db.js`, `src/http-utils.js`, dan `src/proximity/geo-sql.js`. File terakhir berisi rumus titik PostGIS yang dipakai bersama, jadi penginapan dan transportasi menghitung jarak dengan cara yang sama.
2. Validasi dan pencarian destinasi: `validate.js` dan `destination.js`, beserta `test/validate.test.js`.
3. Indeks dan data demo penginapan: `sql/01_index_penginapan.sql` dan `sql/03_seed_penginapan_demo.sql`.
4. Query penginapan terdekat: `accommodations.js` dan `test/accommodations.test.js`.
5. Dokumentasi: `README.md`, file ini, dan folder `docs/`.

Lima commit di branch ini mengikuti urutan itu.

## Cara saya mengeceknya

- `npm test` di folder `proximity`: 21 test lulus.
- Di PostgreSQL dengan PostGIS, saya jalankan `sql/01` dan `sql/03`, lalu menjalankan query penginapan dari titik Tugu Yogyakarta dengan radius 5000 m. Hasilnya Hotel Tugu Plaza (sekitar 92 m) dan Homestay Malioboro (sekitar 965 m), urut dari yang terdekat. Hotel dan villa dari data Squad 4 di Indramayu dan Bogor tidak ikut muncul.

Yang belum saya cek: apakah indeks GIST benar dipakai oleh PostgreSQL. Itu dicek Dicho lewat `sql/05_cek_proximity.sql`.

## Bagian Dicho

Query transportasi, endpoint, test API, dan pengecekan database. Dia mulai setelah PR ini digabung.
