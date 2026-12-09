**Sprint 5 · Squad 1 · Issue #26: Antarmuka Custom Trip Builder (Multi-Item Cart di Flutter)**

Kode ada di `apps/mobile/` (Linda: logika dan data, Oda: tampilan). Dokumentasi: `Squad-1/sprint-5/`.

**Logika dan data** (Linda)

- Proyek Flutter `nusantarago_mobile` dengan struktur yang sama dengan proyek Squad 3 (`domain`, `data`, `ui/features/.../view_models`).
- `CartItem`: destinasi, transportasi, atau penginapan, dengan `quantity`, `date`, dan `capacity` (dua yang terakhir opsional).
- `CartController`: tambah item, ubah jumlah, ubah tanggal, hapus, kosongkan, total harga dan total unit, tersimpan di perangkat. Jumlah melebihi kapasitas dan tanggal yang sudah lewat ditolak dengan pesan error.
- `TripApi`: `nearbyDestinations` memanggil `/api/v1/destinations/nearby` (Squad-1 Sprint 2). `nearbyStays`, `nearbyTransport`, dan `createBooking` masih tiruan (`MockTripApi`) karena endpoint #21 belum ada.
- Unit test: `apps/mobile/test/` ([ISI: jumlah tes dari `flutter test`]), dan `flutter analyze` tanpa isu.

**Tampilan** (Oda)

- [ODA: ringkasan layar yang sudah jadi]

**Belum selesai**

- Penginapan dan kendaraan terdekat memakai data tiruan sampai bentuk respons #21 disepakati.
- Hasil destinasi terdekat tidak membawa harga, jadi harga item perlu diambil dari sumber lain.

Cara menjalankan dan memakai: `apps/mobile/README.md`.
