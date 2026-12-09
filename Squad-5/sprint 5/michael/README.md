# Komponen Backend: Pencatatan Ledger Komisi & Laporan (Issue #25)

Lokasi: `Squad-5/sprint 5/michael/`

## Struktur Direktori

```
michael/
├── backend/
│   ├── server.js                 # Entry point Express (PORT 3001)
│   ├── models/Commission.js      # Skema platform_commissions (double-entry)
│   ├── services/commissionService.js  # Logika bisnis komisi
│   ├── controllers/commissionsController.js  # Handler endpoint
│   ├── routes/commissions.js     # Router Express
│   ├── tests/commissions.test.js # Uji unit (assert Node.js)
│   ├── package.json
│   └── README.html
└── frontend/
    ├── package.json
    └── pages/commissions.jsx     # Halaman laporan komisi (React + filter + export CSV)
```

## Endpoint Backend

| Method | Endpoint                     | Deskripsi                              |
| ------ | ---------------------------- | -------------------------------------- |
| GET    | `/health`                    | Cek status server                      |
| POST   | `/api/v1/commissions/record` | Catat komisi baru (double-entry)       |
| GET    | `/api/v1/commissions`        | Daftar komisi dengan filter & paginasi |

### Contoh Payload POST

```json
{
  "transaction_id": "txn-001",
  "partner_id": "mitra-01",
  "amount": 1000000,
  "commission_pct": 10
}
```

### Contoh Respons

```json
{
  "id": "abc123",
  "transaction_id": "txn-001",
  "partner_id": "mitra-01",
  "amount": 1000000,
  "commission_pct": 10,
  "commission_amount": 100000,
  "status": "pending",
  "created_at": "2026-12-08T10:00:00.000Z",
  "updated_at": "2026-12-08T10:00:00.000Z"
}
```

## Cara Menjalankan Backend

Masuk ke folder `backend` relatif dari lokasi repo Anda, lalu jalankan:

```bash
cd backend
npm install
npm start          # Menjalankan server di http://localhost:3001
npm test           # Menjalankan uji unit
```

## Cara Menjalankan Frontend

Buka file `frontend/pages/commissions.jsx` langsung di browser (menggunakan live server atau serve), pastikan backend sudah berjalan di `http://localhost:3001`.

## Integrasi dengan Komponen Payout & Dasbor

Backend menyediakan endpoint `GET /api/v1/commissions` yang mengembalikan format:

```json
{
  "data": [...],
  "total": 25,
  "page": 1,
  "limit": 10
}
```

Data ini siap dikonsumsi oleh komponen payout & dasbor. Sepakati nama field dan status (`pending`, `paid`, `failed`) sebelum integrasi.

## Checklist Verifikasi

- [ ] Uji unit backend lolos (7 test case)
- [ ] Endpoint POST record berhasil membuat entri komisi
- [ ] Endpoint GET list dapat difilter per partner, status, tanggal
- [ ] Double-entry balance terjaga (commission_amount dihitung otomatis)
- [ ] Frontend menampilkan tabel komisi dengan filter
- [ ] Tombol Export CSV berfungsi
- [ ] Format JSON siap untuk integrasi komponen payout

## Tanggal Jatuh Tempo

15 Desember 2026 (Sprint 5)
