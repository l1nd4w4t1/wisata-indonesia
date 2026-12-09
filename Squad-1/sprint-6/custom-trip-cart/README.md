# Sprint 6 · Squad 1: Custom Trip Builder (Issue #26)

Kode aplikasinya ada di `apps/mobile/` (proyek Flutter `nusantarago_mobile`), bukan di folder ini.
Folder ini berisi dokumentasi sprint. Panduan pemakaian kode ada di `apps/mobile/README.md`.

## Pembagian

| Bagian          | Pemegang | Isi                                                                                                                                                                                                                               |
| --------------- | -------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Logika dan data | Linda    | Proyek Flutter, model `CartItem`, `CartController` (tambah, ubah jumlah dan tanggal, hapus, total harga, validasi kapasitas, simpan lokal), klien API `TripApi` (nearby destinasi nyata, sisanya tiruan), unit test, README setup |
| Tampilan        | Oda      | Layar telusur destinasi (cari, rating, paket), penginapan dan kendaraan terdekat dari destinasi terpilih, keranjang (dikelompokkan per jenis), ringkasan checkout, navigasi, tema, widget test                                                                                               |

## Status

| Hal                                                  | Status                        |
| ---------------------------------------------------- | ----------------------------- |
| `CartController` dan `CartItem`                      | Selesai, sudah di `main`      |
| `nearbyDestinations` (`/api/v1/destinations/nearby`) | Nyata                         |
| `nearbyStays`, `nearbyTransport`                     | Tiruan, menunggu endpoint #21 |
| `createBooking`                                      | Tiruan, belum ada endpoint    |
| Layar telusur, penginapan dan kendaraan, keranjang, checkout | Selesai, memakai data tiruan |
| Pencarian destinasi di layar telusur                 | Tiruan (`MockDestinationSearch`), menunggu `searchDestinations` di `TripApi` |

## Dokumen

- [`docs/komentar_issue_26.md`](docs/komentar_issue_26.md): ringkasan untuk issue #26
- [`docs/skrip_demo.md`](docs/skrip_demo.md): skenario demo PO tanggal 15 Des 2026

## Batasan yang diketahui

- Hasil `nearbyDestinations` tidak membawa harga, jadi `unitPrice` harus diambil dari sumber lain.
- Bentuk respons penginapan dan kendaraan belum ditetapkan, jadi `MockTripApi` hanya contoh bentuk.
