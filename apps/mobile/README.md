# NusantaraGo Mobile App (Flutter)

Aplikasi mobile lintas platform (iOS & Android) untuk wisatawan dan aplikasi pemindai tiket mitra.
Dikelola bersama oleh Squad 1, Squad 2, Squad 3, dan Squad 4.

## Setup (Squad 1, Issue #26)

Prerequisite: stable Flutter SDK (check with `flutter --version`).

    cd apps/mobile
    flutter pub get
    flutter analyze
    flutter test

Current structure:

- `lib/domain/models/cart_item.dart`: cart item model
- `lib/ui/features/cart/view_models/cart_controller.dart`: cart state (add, change quantity, remove, total, local storage)
- `test/cart_controller_test.dart`: unit tests for the cart

Note: the API client is not built yet. It waits for the accommodation and transport endpoints (#21), so mock data is used for now.
