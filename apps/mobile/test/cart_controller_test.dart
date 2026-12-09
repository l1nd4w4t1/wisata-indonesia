import 'package:flutter_test/flutter_test.dart';
import 'package:nusantarago_mobile/domain/models/cart_item.dart';
import 'package:nusantarago_mobile/ui/features/cart/view_models/cart_controller.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  const candi = CartItem(
    id: 'd1',
    type: CartItemType.destination,
    name: 'Candi Borobudur',
    unitPrice: 50000,
  );
  const hotel = CartItem(
    id: 'a1',
    type: CartItemType.accommodation,
    name: 'Homestay Borobudur',
    unitPrice: 250000,
    quantity: 2,
  );

  setUp(() => SharedPreferences.setMockInitialValues({}));

  test('menambah item dan menghitung total', () async {
    final c = CartController();
    await c.add(candi);
    await c.add(hotel);
    expect(c.items.length, 2);
    expect(c.totalQuantity, 3);
    expect(c.totalPrice, 50000 + 500000);
  });

  test('item yang sama menambah jumlah, bukan baris baru', () async {
    final c = CartController();
    await c.add(candi);
    await c.add(candi);
    expect(c.items.length, 1);
    expect(c.items.first.quantity, 2);
  });

  test('updateQuantity <= 0 menghapus item', () async {
    final c = CartController();
    await c.add(candi);
    await c.updateQuantity(candi.key, 0);
    expect(c.isEmpty, true);
  });

  test('remove dan clear', () async {
    final c = CartController();
    await c.add(candi);
    await c.add(hotel);
    await c.remove(candi.key);
    expect(c.items.length, 1);
    await c.clear();
    expect(c.isEmpty, true);
  });

  test('keranjang tersimpan dan bisa dimuat ulang', () async {
    final c1 = CartController();
    await c1.add(candi);
    await c1.add(hotel);

    final c2 = CartController();
    await c2.load();
    expect(c2.items.length, 2);
    expect(c2.totalPrice, c1.totalPrice);
  });

  test('data tersimpan yang rusak diabaikan', () async {
    SharedPreferences.setMockInitialValues(
      {CartController.storageKey: 'bukan json'},
    );
    final c = CartController();
    await c.load();
    expect(c.isEmpty, true);
  });
}