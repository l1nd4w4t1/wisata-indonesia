# Sprint 5 · Squad 1 · Radius Mapping Penginapan dan Transportasi Terdekat

Issue: **[Sprint 5][Squad 1] Radius Mapping Penginapan & Transportasi Terdekat dari Objek Wisata** (Epic: Proximity Exploration, 5 SP, #21)

Pengerjaan: **Anastasya Geovani Manurung** dan **Cornelius Dicho Dharmawan**. Squad Lead: Oda Kartika Nuringtyasanti.

## 1. Tugasnya apa, dalam bahasa sehari-hari

Bayangkan wisatawan sedang membuka halaman **Candi Prambanan**. Dia ingin tahu: "Di sekitar sini ada penginapan apa? Ada tempat sewa motor atau mobil, tidak?"

Tugas kita membuat satu alamat API yang menjawab itu:

```
GET /api/v1/destinations/{id-atau-slug}/proximity?radius=5000
```

Artinya: "Tolong carikan penginapan dan layanan transportasi dalam jarak 5000 meter dari destinasi ini, urut dari yang paling dekat."

Cara kerjanya:

1. Kita ambil titik koordinat destinasi dari tabel `destinations` (punya Squad 1, Sprint 1).
2. Kita ambil titik koordinat penginapan dan transportasi dari tabel punya Squad 4 (`accommodations`, `transport_services`).
3. Database PostGIS menghitung jarak dalam meter dan membuang yang di luar radius.
4. Hasilnya dikirim sebagai JSON, lengkap dengan jarak, harga termurah, dan apakah masih ada kamar kosong.

Tabel Squad 4 **tidak kita ubah**. Kita hanya membaca, dan menambah dua indeks supaya pencarian cepat.

## 2. Pembagian kerja (adil, sekitar 50 banding 50)

Dihitung dari jumlah baris file yang dimiliki masing-masing (kode, test, SQL, dan dokumen kerja).

| Anastasya (± 645 baris) | Baris | Dicho (± 615 baris) | Baris |
|---|---|---|---|
| `package.json`, `.env.example` | 20 | `src/proximity/transports.js` | 60 |
| `src/db.js`, `src/http-utils.js` | 35 | `src/proximity/handler.js` | 59 |
| `src/proximity/geo-sql.js` | 34 | `src/server.js` | 53 |
| `src/proximity/validate.js` | 87 | `sql/02_index_transport.sql` | 14 |
| `src/proximity/destination.js` | 47 | `sql/04_seed_transport_demo.sql` | 23 |
| `src/proximity/accommodations.js` | 76 | `sql/05_cek_proximity.sql` | 67 |
| `sql/01_index_penginapan.sql` | 17 | `test/transports.test.js` | 57 |
| `sql/03_seed_penginapan_demo.sql` | 68 | `test/proximity-api.test.js` | 171 |
| `test/validate.test.js` | 90 | `test/proximity.integration.test.js` | 111 |
| `test/accommodations.test.js` | 84 | | |
| `docs/contoh_respons_api_proximity.json` | 87 | | |
| **Total** | **645** | **Total** | **615** |

Selain baris di atas, tugas non-kode juga dibagi:

- **Anastasya**: `README.md` ini, `README-anastasya.md`, `docs/PANDUAN-GIT-SPRINT5.md`, update `Squad-1/README.md`, bagian penginapan di komentar Issue.
- **Dicho**: `README-dicho.md`, bagian transportasi di komentar Issue, menjalankan `sql/05_cek_proximity.sql` dan mengambil screenshot, menutup Issue (`Closes #21`).

Logikanya: Anastasya memegang **fondasi + sisi penginapan** (validasi input, pencarian destinasi, rumus geo bersama, query penginapan). Dicho memegang **sisi transportasi + endpoint + pembuktian** (query transportasi, handler, server, test API, pengecekan di database).

Urutan kerja: Anastasya selesai dulu karena file Dicho memakai file Anastasya (`geo-sql.js`, `validate.js`, `accommodations.js`). Dicho boleh menyiapkan file miliknya di laptop sambil menunggu, lalu commit setelah PR Anastasya digabung.

## 3. Isi folder

```
Squad-1/sprint-5/proximity/
├── package.json  .env.example  README*.md
├── src/
│   ├── server.js                 # server HTTP, rute, penanganan error
│   ├── db.js  http-utils.js
│   └── proximity/
│       ├── validate.js           # cek radius, limit, type, filter
│       ├── destination.js        # UUID atau slug, cari destinasi approved
│       ├── geo-sql.js            # rumus titik PostGIS yang dipakai bersama
│       ├── accommodations.js     # query penginapan
│       ├── transports.js         # query transportasi
│       └── handler.js            # menggabungkan semuanya jadi respons
├── sql/   01-02 indeks, 03-04 data demo, 05 pengecekan
├── test/  5 file test
└── docs/  contoh respons, panduan Git, teks komentar Issue
```

## 4. Cara menjalankan (setup Sprint 5)

Syarat: Node.js 20.6 atau lebih baru, PostgreSQL dengan PostGIS, dan database `nusantarago` yang sudah berisi skema Squad 1 Sprint 1.

1. Pastikan skema Squad 4 sudah ada di database: jalankan file `Squad 4/Sprint 1/akomodasi & transportasi.sql` dari repo (sekali saja, jika tabel `accommodations` belum ada).
2. Jalankan SQL Sprint 5 **berurutan**:
   ```
   psql "<DATABASE_URL>" -f sql/01_index_penginapan.sql
   psql "<DATABASE_URL>" -f sql/02_index_transport.sql
   psql "<DATABASE_URL>" -f sql/03_seed_penginapan_demo.sql
   psql "<DATABASE_URL>" -f sql/04_seed_transport_demo.sql
   ```
   Semua aman dijalankan ulang (idempotent). Data demo diberi awalan `[DEMO]`.
3. Siapkan aplikasi:
   ```
   copy .env.example .env      # lalu isi DATABASE_URL
   npm install
   npm test                    # 37 lulus, 6 dilewati kalau belum ada DATABASE_URL
   npm start                   # jalan di http://localhost:3200
   ```
4. Coba:
   ```
   curl.exe "http://localhost:3200/api/v1/destinations/tugu-yogyakarta/proximity?radius=5000"
   ```
5. Untuk test integrasi penuh, isi `DATABASE_URL` di terminal lalu `npm test` lagi (6 test tambahan ikut jalan).

## 5. Kontrak endpoint

`GET /api/v1/destinations/{id|slug}/proximity`

| Parameter | Default | Aturan |
|---|---|---|
| `radius` | 5000 | meter, 1 sampai 50000 |
| `limit` | 10 | 1 sampai 50, berlaku **per jenis** |
| `type` | `all` | `all`, `accommodation`, `transport` |
| `accommodation_type` | kosong | filter jenis penginapan (tidak peka huruf besar/kecil) |
| `vehicle_type` | kosong | filter jenis kendaraan |

Kode respons: `200` sukses, `400` (`INVALID_DESTINATION` atau `INVALID_PARAMS`), `404` (`DESTINATION_NOT_FOUND`, termasuk destinasi yang belum `approved`), `405` selain GET, `500` tanpa membocorkan detail. Contoh respons lengkap ada di `docs/contoh_respons_api_proximity.json`.

Aturan data: penginapan atau transport tanpa koordinat **tidak ditampilkan**. `min_price` hanya dihitung dari kamar yang masih tersedia. Jarak dibulatkan 1 desimal (meter).

## 6. Hasil yang diharapkan dari data demo

| Destinasi | Radius | Penginapan | Transportasi |
|---|---|---|---|
| Tugu Yogyakarta | 5000 m | Hotel Tugu Plaza ± 93 m (kamar habis), Homestay Malioboro ± 970 m | Mobil Tugu ± 251 m, Motor Malioboro ± 812 m, Bus ± 2039 m |
| Tugu Yogyakarta | 10000 m | tambah Homestay Kotagede ± 6166 m | sama |
| Candi Prambanan | 3000 m | Villa ± 527 m | Jip ± 199 m |
| Pantai Parangtritis | 3000 m | Homestay ± 407 m | Motor ± 139 m |

Selisih kecil (di bawah 0,5%) antara rumus PostGIS dan hitungan lain itu normal.

## 7. Apa yang sudah dan belum dibuktikan

Sudah diuji (di lingkungan pembuatan): 43 test (37 unit, 6 integrasi lewat database PostgreSQL 16 sungguhan dengan skema Squad 1 dan DDL Squad 4). Yang diperiksa: urutan jarak, filter radius cocok dengan hitungan haversine independen, koordinat kosong terbuang, kamar habis, filter huruf besar/kecil, limit, akses lewat UUID dan slug, 404 untuk destinasi pending, 400 untuk input aneh termasuk percobaan SQL injection. 10 dari 10 "mutasi" (sengaja merusak kode) tertangkap test.

**Belum terbukti, harus dicek di laptop kalian:**

- Fungsi PostGIS asli (`ST_DWithin`, `ST_Distance`). Di lingkungan pembuatan dipakai pengganti sederhana karena PostGIS tidak tersedia. Rumusnya standar, tetapi buktikan dengan `sql/05_cek_proximity.sql`.
- Apakah indeks GIST benar dipakai (lihat bagian EXPLAIN di file 05; harus muncul `idx_accommodations_geog_gist` dan `idx_transport_services_geog_gist`).
- Pengikatan parameter oleh modul `pg` asli.

Lampirkan screenshot hasil `npm test` (dengan `DATABASE_URL`), `05_cek_proximity.sql`, dan `curl` ke komentar Issue.

## 8. Batasan dan catatan

- Penginapan Squad 4 tidak punya kolom terhubung ke destinasi, jadi pencarian murni berdasarkan jarak koordinat.
- Radius dihitung garis lurus, bukan jarak tempuh jalan.
- Tanggal Sprint 5 di Issue (05–19 Jan 2027) berbeda dengan roadmap repo (08–15 Des 2026). Tanyakan ke Oda mana yang berlaku.
- Issue tidak punya acceptance criteria. Dokumen ini mengikuti deskripsi Issue; jika dosen punya modul khusus untuk Sprint 5, kabari agar disesuaikan.
