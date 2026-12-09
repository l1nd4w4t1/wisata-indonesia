# Komponen Payout & Dasbor (Issue #25)

Lokasi: `Squad-5/sprint 5/imanuel/`

## Struktur Direktori

```
imanuel/
├── backend/
│   ├── server.js                 # Entry point Express (PORT 3002)
│   ├── models/Payout.js          # Skema pencairan komisi
│   ├── services/payoutService.js # Logika validasi bagi hasil & payout
│   ├── services/redlockService.js# Penguncian payout atomic (Redlock)
│   ├── controllers/payoutController.js  # Handler endpoint
│   ├── routes/payout.js          # Router Express: POST /process
│   ├── routes/commissionSummary.js # Router Express: GET /summary
│   ├── tests/payout.test.js      # Uji unit (assert Node.js)
│   ├── package.json
│   └── README.html
└── frontend/
    ├── package.json
    └── pages/payout-dashboard.jsx# Dasbor komisi & antre payout (React)
```

## Endpoint Backend

| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| GET | `/health` | Cek status server |
| GET | `/api/v1/commissions/summary` | Ringkasan komisi terkumpul, pending, sudah dibayar |
| POST | `/api/v1/payouts/process` | Proses pencairan komisi pending |

### Contoh Payload POST

```json
{
  "commission_id": "c1",
  "partner_id": "mitra-01"
}
```

### Contoh Respons

```json
{
  "id": "abc123",
  "commission_id": "c1",
  "partner_id": "mitra-01",
  "payout_amount": 100000,
  "status": "pending",
  "paid_at": null,
  "created_at": "2026-12-08T10:00:00.000Z",
  "updated_at": "2026-12-08T10:00:00.000Z"
}
```

## Cara Menjalankan Backend

Masuk ke folder `backend` relatif dari lokasi repo Anda, lalu jalankan:

```bash
cd backend
npm install
npm start          # Menjalankan server di http://localhost:3002
npm test           # Menjalankan uji unit
```

## Cara Menjalankan Frontend

Buka file `frontend/pages/payout-dashboard.jsx` di browser (dengan live server atau `serve`), pastikan backend sudah berjalan di `http://localhost:3002` dan komponen backend (port 3001) juga aktif.

## Integrasi dengan Komponen Backend (Ledger Komisi)

Komponen ini mengkonsumsi data komisi dari komponen backend melalui:

- `GET http://localhost:3001/api/v1/commissions?status=pending` — daftar komisi untuk antre payout
- `GET http://localhost:3001/api/v1/commissions/summary` — ringkasan komisi (jika disediakan oleh komponen backend)

Data yang diterima: `transaction_id`, `partner_id`, `amount`, `commission_pct`, `commission_amount`, `status`, `created_at`.

Sepakati nama field dan status (`pending`, `paid`, `failed`) bersama komponen backend sebelum integrasi.

## Checklist Verifikasi

- [ ] Uji unit backend lolos (6 test case)
- [ ] Endpoint GET summary mengembalikan total komisi terkumpul, pending, sudah dibayar
- [ ] Endpoint POST process berhasil mengubah status komisi dari pending ke paid
- [ ] Redlock mencegah duplikasi payout pada komisi yang sama
- [ ] Dasbor React menampilkan ringkasan komisi dan antre pending
- [ ] Tombol Proses Payout berfungsi dan memperbarui status

## Tanggal Jatuh Tempo

15 Desember 2026 (Sprint 5)
