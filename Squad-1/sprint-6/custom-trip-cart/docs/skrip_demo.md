# Skrip demo PO: Custom Trip Builder (15 Des 2026)

## Persiapan (sebelum demo)

1. Branch `main` terbaru: `git pull upstream main`.
2. Dari `apps/mobile`: `flutter pub get`, `flutter analyze`, `flutter test`. Semuanya harus bersih.
3. Jalankan aplikasi di perangkat atau emulator: `flutter run` (untuk Windows, nyalakan Developer Mode dulu).
4. Mode data: tiruan (`MockTripApi`), bentuknya mengikuti respons API asli. Server proximity (#21) dan pemesanan belum ada di `main`.
5. Keranjang kosong sebelum mulai (hapus data aplikasi atau tekan kosongkan).

## Skenario

| No  | Langkah                                        | Yang ditunjukkan                        |
| --- | ---------------------------------------------- | --------------------------------------- |
| 1   | Buka layar pilih destinasi                     | Daftar destinasi terdekat dengan jarak  |
| 2   | Tambahkan satu destinasi ke keranjang          | Item masuk, total harga bertambah       |
| 3   | Buka layar penginapan terdekat, tambahkan satu | Item bertipe penginapan, tanggal terisi |
| 4   | Buka layar kendaraan terdekat, tambahkan satu  | Item bertipe transportasi               |
| 5   | Buka keranjang                                 | Tiga item, total harga dan total unit   |
| 6   | Ubah jumlah satu item                          | Subtotal dan total ikut berubah         |
| 7   | Ubah tanggal satu item                         | Tanggal berubah                         |
| 8   | Coba jumlah melebihi kapasitas                 | Ditolak dengan pesan error              |
| 9   | Coba tanggal yang sudah lewat                  | Ditolak dengan pesan error              |
| 10  | Hapus satu item                                | Total berkurang                         |
| 11  | Tutup lalu buka lagi aplikasi                  | Keranjang masih ada (tersimpan lokal)   |
| 12  | Buka ringkasan checkout                        | Daftar item dan total akhir             |

[ODA: sesuaikan nomor langkah dengan alur layar yang sebenarnya.]

## Hal yang perlu disampaikan ke PO

- Klien API sudah mengikuti kontrak nyata: destinasi terdekat (Sprint 2), pencarian dengan paket dan skor (Sprint 4), dan penginapan serta kendaraan terdekat (#21).
- Demo memakai data tiruan karena server proximity belum tersedia di `main`.
- Pemesanan belum benar-benar tersimpan di server.

## Rencana cadangan

- Kalau server tidak bisa dijangkau saat demo, pakai `MockTripApi`.
- Kalau aplikasi gagal jalan, tunjukkan hasil `flutter test` dan rekaman layar yang sudah disiapkan.
