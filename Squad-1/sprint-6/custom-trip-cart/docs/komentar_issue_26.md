**Sprint 6 · Squad 1 · Issue #26: Antarmuka Custom Trip Builder (Multi-Item Cart di Flutter)**

Kode ada di `apps/mobile/` (Linda: logika dan data, Oda: tampilan). Dokumentasi: `Squad-1/sprint-6/custom-trip-cart/`.

**Logika dan data** (Linda)

- Proyek Flutter `nusantarago_mobile` dengan struktur yang sama dengan proyek Squad 3 (`domain`, `data`, `ui/features/.../view_models`).
- `CartItem`: destinasi, transportasi, atau penginapan, dengan `quantity`, `date`, dan `capacity` (dua yang terakhir opsional).
- `CartController`: tambah item, ubah jumlah, ubah tanggal, hapus, kosongkan, total harga dan total unit, tersimpan di perangkat. Jumlah melebihi kapasitas dan tanggal yang sudah lewat ditolak dengan pesan error.
- `TripApi`: `nearbyDestinations` memanggil `/api/v1/destinations/nearby` (Squad-1 Sprint 2). `searchDestinations` memanggil `/api/v1/destinations/search` (Squad-1 Sprint 4: destinasi, paket, skor). `proximity` memanggil `/api/v1/destinations/{id|slug}/proximity` (Squad-1 Sprint 5, #21) dan mengembalikan penginapan dan transportasi bertipe. Server proximity belum ada di `main`, jadi `proximity` baru diuji dengan data tiruan (`MockTripApi`) dan contoh respons dari repo. `createBooking` masih tiruan karena belum ada endpoint.
- Unit test: `apps/mobile/test/` (22 tes lulus), dan `flutter analyze` tanpa isu.

**Tampilan** (Oda)

- [ODA: ringkasan layar yang sudah jadi]

**Belum selesai**

- Server proximity (#21) belum ada di `main`, jadi penginapan dan kendaraan terdekat memakai data tiruan. Klien sudah mengikuti kontrak dan contoh respons #21.
- Pemetaan penginapan, kendaraan, dan paket ke `CartItem` menunggu kesepakatan dengan Oda (jumlah malam dan satuan harga per hari atau per perjalanan belum dihitung).
- Hasil destinasi terdekat tidak membawa harga, jadi harga item perlu diambil dari sumber lain.

Cara menjalankan dan memakai: `apps/mobile/README.md`.
