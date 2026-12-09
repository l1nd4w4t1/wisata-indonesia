# NusantaraGo Mobile App (Flutter)

Aplikasi mobile lintas platform (iOS & Android) untuk wisatawan dan aplikasi pemindai tiket mitra.
Dikelola bersama oleh Squad 1, Squad 2, Squad 3, dan Squad 4.

## Setup (Squad 1, Issue #26)

Prasyarat: Flutter SDK stabil (cek dengan `flutter --version`).

    cd apps/mobile
    flutter pub get
    flutter analyze
    flutter test

Struktur yang sudah ada:

- lib/domain/models/cart_item.dart: model item keranjang
- lib/ui/features/cart/view_models/cart_controller.dart: state keranjang (tambah, ubah jumlah, hapus, total, simpan lokal)
- test/cart_controller_test.dart: unit test keranjang

Catatan: klien API masih memakai data tiruan sampai endpoint penginapan dan transportasi (#21) tersedia.
