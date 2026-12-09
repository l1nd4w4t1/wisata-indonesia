# Bagian Anastasya · Sprint 5 Squad 1

Fokus: **fondasi + sisi penginapan**. Kerjakan dan gabungkan lebih dulu, karena file Dicho memakai file-mu.

## File milikmu

| Tahap | File |
|---|---|
| 1. Kerangka | `package.json`, `.env.example`, `src/db.js`, `src/http-utils.js`, `src/proximity/geo-sql.js` |
| 2. Validasi | `src/proximity/validate.js`, `src/proximity/destination.js`, `test/validate.test.js` |
| 3. Indeks dan data demo | `sql/01_index_penginapan.sql`, `sql/03_seed_penginapan_demo.sql` |
| 4. Query penginapan | `src/proximity/accommodations.js`, `test/accommodations.test.js` |
| 5. Dokumen | `README.md`, `README-anastasya.md`, `docs/PANDUAN-GIT-SPRINT5.md`, `docs/contoh_respons_api_proximity.json`, `Squad-1/README.md` (update) |

## Alur kerja

1. Update repo, buat branch `sprint-5/squad-1-fondasi-penginapan` dari `main`.
2. Salin file ke `Squad-1/sprint-5/proximity/` (dari zip).
3. Per tahap: `git add` **file tahap itu saja** (jangan `git add .`), lalu commit.
4. Jalankan `npm install` dan `npm test` sebelum push (harus 21 lulus).
5. Jalankan `sql/01` dan `sql/03` di database, ambil screenshot hasil `npm test`.
6. Push, buka Pull Request, minta review Oda dan Dicho. Tulis `Refs #21` (bukan `Closes`).
7. Setelah 2 approval, merge. Beri tahu Dicho supaya dia `git pull`.

Perintah lengkap ada di `docs/PANDUAN-GIT-SPRINT5.md`.

## Komentar Issue (bagian kamu)

Isi dari `docs/komentar_issue_21.md` bagian Anastasya, plus screenshot `npm test`.
