# Sprint 6 · Squad 1: Custom Trip Builder (Issue #26)

Kode aplikasinya ada di `apps/mobile/` (proyek Flutter `nusantarago_mobile`), bukan di folder ini.
Folder ini berisi dokumentasi sprint. Panduan pemakaian kode ada di `apps/mobile/README.md`.

## Pembagian

| Bagian          | Pemegang | Isi                                                                                                                                                                                                                                                 |
| --------------- | -------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Logika dan data | Linda    | Proyek Flutter, model `CartItem`, `CartController` (tambah, ubah jumlah dan tanggal, hapus, total harga, validasi kapasitas, simpan lokal), klien API TripApi (nearby, pencarian, dan proximity bertipe; pemesanan tiruan), unit test, README setup |
| Tampilan        | Oda      | [ODA: isi, misalnya layar pilih destinasi, penginapan dan kendaraan terdekat, keranjang, ringkasan checkout, navigasi, widget test]                                                                                                                 |

## Status

| Hal                                                                         | Status                                                    |
| --------------------------------------------------------------------------- | --------------------------------------------------------- |
| `CartController` dan `CartItem`                                             | Selesai, sudah di `main`                                  |
| `nearbyDestinations` (`/api/v1/destinations/nearby`)                        | Nyata                                                     |
| `searchDestinations` (`/api/v1/destinations/search`)                        | Klien sesuai kontrak Sprint 4                             |
| `proximity` (`/api/v1/destinations/{id               atau slug}/proximity`) | Klien sesuai kontrak #21, server belum di `main` (tiruan) |
| `createBooking`                                                             | Tiruan, belum ada endpoint                                |
| Layar [ODA: status]                                                         | [ODA: isi]                                                |
=======
| Bagian          | Pemegang | Isi                                                                                                                                                                                                                               |
| --------------- | -------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Logika dan data | Linda    | Proyek Flutter, model `CartItem`, `CartController` (tambah, ubah jumlah dan tanggal, hapus, total harga, validasi kapasitas, simpan lokal), klien API `TripApi` (nearby destinasi nyata, sisanya tiruan), unit test, README setup |
| Tampilan        | Oda      | Layar telusur destinasi (cari, rating, paket), penginapan dan kendaraan terdekat dari destinasi terpilih, keranjang (dikelompokkan per jenis), ringkasan checkout, navigasi, tema, widget test                                                                                               |

## Status

| Hal                                                  | Status                        |
| ---------------------------------------------------- | ----------------------------- | --------------------------------------------------------- |
| `CartController` dan `CartItem`                      | Selesai, sudah di `main`      |
| `nearbyDestinations` (`/api/v1/destinations/nearby`) | Nyata                         |
| `searchDestinations` (`/api/v1/destinations/search`) | Klien sesuai kontrak Sprint 4 |
| `proximity` (`/api/v1/destinations/{id               | slug}/proximity`)             | Klien sesuai kontrak #21, server belum di `main` (tiruan) |
| `createBooking`                                      | Tiruan, belum ada endpoint    |
| Layar telusur, penginapan dan kendaraan, keranjang, checkout | Selesai, memakai data tiruan |
| Pencarian destinasi di layar telusur                 | Tiruan (`MockDestinationSearch`), menunggu `searchDestinations` di `TripApi` |


## Dokumen

- [`docs/komentar_issue_26.md`](docs/komentar_issue_26.md): ringkasan untuk issue #26
- [`docs/skrip_demo.md`](docs/skrip_demo.md)

## Batasan yang diketahui

- Hasil `nearbyDestinations` tidak membawa harga, jadi `unitPrice` harus diambil dari sumber lain.
- Server proximity (#21) belum ada di `main`, jadi penginapan dan kendaraan memakai data tiruan.
- Subtotal penginapan belum menghitung jumlah malam, dan kendaraan belum membedakan harga per hari dan per perjalanan.
