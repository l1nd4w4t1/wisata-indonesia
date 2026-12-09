# NusantaraGo Mobile App (Flutter)

Aplikasi mobile lintas platform (iOS & Android) untuk wisatawan dan aplikasi pemindai tiket mitra.
Dikelola bersama oleh Squad 1, Squad 2, Squad 3, dan Squad 4.

## Setup (Squad 1, Issue #26)

Prasyarat: Flutter SDK versi stabil (cek dengan `flutter --version`).

    cd apps/mobile
    flutter pub get
    flutter analyze
    flutter test

Catatan: klien API untuk destinasi terdekat sudah tersedia. Panggilan penginapan, transportasi, dan pemesanan menunggu endpoint #21, jadi untuk bagian itu dipakai data tiruan.

## Panduan pemakaian untuk layar (Issue #26)

### Struktur

| Berkas                                                  | Fungsi                                                          |
| ------------------------------------------------------- | --------------------------------------------------------------- |
| `lib/domain/models/cart_item.dart`                      | Satu baris keranjang (destinasi, transportasi, atau penginapan) |
| `lib/ui/features/cart/view_models/cart_controller.dart` | State keranjang, disimpan di perangkat                          |
| `lib/domain/models/nearby_destination.dart`             | Hasil pencarian destinasi terdekat                              |
| `lib/data/repositories/trip_api.dart`                   | Antarmuka API dan `TripApiException`                            |
| `lib/data/repositories/mock_trip_api.dart`              | Data tiruan untuk layar dan demo                                |
| `lib/data/repositories/http_trip_api.dart`              | Klien API yang sebenarnya                                       |
| `test/cart_controller_test.dart`                        | Unit test keranjang                                             |

### Keranjang (`CartController`)

`CartController` adalah `ChangeNotifier`. Panggil `load()` sekali saat layar mulai, supaya keranjang yang tersimpan ikut terbaca.

| Kebutuhan layar             | Fungsi atau properti                                           |
| --------------------------- | -------------------------------------------------------------- |
| Muat keranjang tersimpan    | `await load()`                                                 |
| Tambah item                 | `await add(item)`; kalau `key` sama, jumlahnya ditambah        |
| Ubah jumlah                 | `await updateQuantity(key, jumlah)`; jumlah ≤ 0 menghapus item |
| Hapus item                  | `await remove(key)`                                            |
| Kosongkan keranjang         | `await clear()`                                                |
| Daftar item                 | `items` (tidak bisa diubah langsung)                           |
| Keranjang kosong?           | `isEmpty`                                                      |
| Total unit                  | `totalQuantity`                                                |
| Total harga (Rupiah, `int`) | `totalPrice`                                                   |

`CartItem` punya `id`, `type` (`CartItemType.destination`, `transport`, atau `accommodation`), `name`, `unitPrice` (Rupiah), dan `quantity` (default 1). `key` berbentuk `tipe:id`, jadi id yang sama boleh ada di tipe berbeda. Gunakan `key` untuk `updateQuantity` dan `remove`.

```dart
final cart = CartController();
await cart.load();

await cart.add(const CartItem(
  id: 'stay-1',
  type: CartItemType.accommodation,
  name: 'Homestay contoh',
  unitPrice: 250000,
));

// Di widget, layar ikut diperbarui saat keranjang berubah:
ListenableBuilder(
  listenable: cart,
  builder: (context, _) => Text('Total: ${cart.totalPrice}'),
);
```

### API (`TripApi`)

Layar cukup bergantung pada `TripApi`. Pilih implementasinya di satu tempat:

```dart
// Demo dan pengembangan layar (tanpa backend):
final TripApi api = MockTripApi();

// Backend sungguhan (alamat diminta ke tim backend):
// final TripApi api = HttpTripApi(baseUrl: 'http://<alamat-backend>');

final destinasi = await api.nearbyDestinations(-7.7889, 110.3633, radiusM: 5000, limit: 20);
```

| Fungsi                                           | Status                                                                       |
| ------------------------------------------------ | ---------------------------------------------------------------------------- |
| `nearbyDestinations(lat, lng, {radiusM, limit})` | Nyata (`/api/v1/destinations/nearby`) dan tiruan                             |
| `nearbyStays(lat, lng)`                          | Tiruan saja; `HttpTripApi` melempar `NOT_AVAILABLE` sampai endpoint #21 siap |
| `nearbyTransport(lat, lng)`                      | Tiruan saja; sama seperti di atas                                            |
| `createBooking(items)`                           | Tiruan saja (kode `NGO-MOCK-0001`)                                           |

Kesalahan dari server dilempar sebagai `TripApiException` (punya `code` dan `message`), jadi layar cukup menangkapnya dan menampilkan pesannya.

### Catatan

- Hasil `nearbyDestinations` **tidak membawa harga**. Harga untuk `CartItem.unitPrice` harus diambil dari sumber lain (data tiket atau paket).
- Data penginapan dan kendaraan di `MockTripApi` hanya contoh bentuk, berisi `id`, `name`, `price`, dan `capacity`. Sesuaikan setelah respons endpoint #21 disepakati.
- Keranjang belum menyimpan tanggal kunjungan dan belum memvalidasi kapasitas (pekerjaan lanjutan).
- Jalankan tes: `flutter test` dari folder `apps/mobile`.
