**Sprint 5 · Squad 1 · Issue #26: Antarmuka Custom Trip Builder (Multi-Item Cart di Flutter)**

Kode ada di `apps/mobile/` (Linda: logika dan data, Oda: tampilan). Dokumentasi: `Squad-1/sprint-5/`.

**Logika dan data** (Linda)

- Proyek Flutter `nusantarago_mobile` dengan struktur yang sama dengan proyek Squad 3 (`domain`, `data`, `ui/features/.../view_models`).
- `CartItem`: destinasi, transportasi, atau penginapan, dengan `quantity`, `date`, dan `capacity` (dua yang terakhir opsional).
- `CartController`: tambah item, ubah jumlah, ubah tanggal, hapus, kosongkan, total harga dan total unit, tersimpan di perangkat. Jumlah melebihi kapasitas dan tanggal yang sudah lewat ditolak dengan pesan error.
- `TripApi`: `nearbyDestinations` memanggil `/api/v1/destinations/nearby` (Squad-1 Sprint 2). `nearbyStays`, `nearbyTransport`, dan `createBooking` masih tiruan (`MockTripApi`) karena endpoint #21 belum ada.
- Unit test: `apps/mobile/test/` ([ISI: jumlah tes dari `flutter test`]), dan `flutter analyze` tanpa isu.

**Tampilan** (Oda)

- Layar telusur destinasi: kolom pencarian, hasil (nama, rating, paket), tombol tambah tiket ke keranjang, keadaan loading, kosong, dan error.
- Penginapan dan kendaraan terdekat dari destinasi yang dipilih: jarak, harga, kapasitas, tombol tambah (tanggal dipilih saat menambah).
- Keranjang: item dikelompokkan per jenis, ubah jumlah dan tanggal, hapus, ringkasan total, pesan peringatan dari validasi controller.
- Ringkasan checkout dengan tombol pesan yang memanggil `createBooking`, lalu keranjang dikosongkan.
- Navigasi bawah (Telusur, Keranjang), tema Material 3, widget test di `apps/mobile/test/trip_screens_test.dart`.
- Pencarian memakai `MockDestinationSearch` sementara, sampai `TripApi` punya fungsi pencarian.

**Belum selesai**

- Penginapan dan kendaraan terdekat memakai data tiruan sampai bentuk respons #21 disepakati.
- Hasil destinasi terdekat tidak membawa harga, jadi harga item perlu diambil dari sumber lain.

Cara menjalankan dan memakai: `apps/mobile/README.md`.
