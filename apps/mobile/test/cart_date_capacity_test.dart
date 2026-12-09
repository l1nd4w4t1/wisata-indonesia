import 'package:flutter_test/flutter_test.dart';
import 'package:nusantarago_mobile/domain/models/cart_item.dart';
import 'package:nusantarago_mobile/ui/features/cart/view_models/cart_controller.dart';
import 'package:shared_preferences/shared_preferences.dart';

CartItem stay({int qty = 1, int? capacity, DateTime? date}) => CartItem(
      id: 'stay-1',
      type: CartItemType.accommodation,
      name: 'Homestay contoh',
      unitPrice: 250000,
      quantity: qty,
      capacity: capacity,
      date: date,
    );

CartController newController() =>
    CartController(now: () => DateTime(2026, 12, 10));

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  setUp(() {
    SharedPreferences.setMockInitialValues({});
  });

  test('toJson dan fromJson membawa tanggal dan kapasitas', () {
    final item = stay(qty: 2, capacity: 4, date: DateTime(2026, 12, 20));
    final back = CartItem.fromJson(item.toJson());
    expect(back.date, DateTime(2026, 12, 20));
    expect(back.capacity, 4);
    expect(back.quantity, 2);
  });

  test('data lama tanpa tanggal dan kapasitas tetap terbaca', () {
    final back = CartItem.fromJson({
      'id': 'stay-1',
      'type': 'accommodation',
      'name': 'Homestay contoh',
      'unitPrice': 250000,
      'quantity': 1,
    });
    expect(back.date, isNull);
    expect(back.capacity, isNull);
  });

  test('add menolak jumlah melebihi kapasitas', () async {
    final c = newController();
    final err = await c.add(stay(qty: 5, capacity: 4));
    expect(err, isNotNull);
    expect(c.isEmpty, isTrue);
  });

  test('add yang menggabung item menolak kalau total melebihi kapasitas',
      () async {
    final c = newController();
    expect(await c.add(stay(qty: 3, capacity: 4)), isNull);
    final err = await c.add(stay(qty: 2, capacity: 4));
    expect(err, isNotNull);
    expect(c.items.first.quantity, 3);
  });

  test('add menolak tanggal yang sudah lewat', () async {
    final c = newController();
    final err = await c.add(stay(date: DateTime(2026, 12, 1)));
    expect(err, isNotNull);
    expect(c.isEmpty, isTrue);
  });

  test('updateQuantity menghormati kapasitas', () async {
    final c = newController();
    await c.add(stay(qty: 1, capacity: 4));
    expect(await c.updateQuantity('accommodation:stay-1', 4), isNull);
    expect(c.items.first.quantity, 4);
    expect(await c.updateQuantity('accommodation:stay-1', 5), isNotNull);
    expect(c.items.first.quantity, 4);
  });

  test('updateDate mengubah tanggal dan menolak tanggal lewat', () async {
    final c = newController();
    await c.add(stay(date: DateTime(2026, 12, 20)));
    expect(
      await c.updateDate('accommodation:stay-1', DateTime(2026, 12, 25)),
      isNull,
    );
    expect(c.items.first.date, DateTime(2026, 12, 25));
    expect(
      await c.updateDate('accommodation:stay-1', DateTime(2026, 12, 1)),
      isNotNull,
    );
    expect(c.items.first.date, DateTime(2026, 12, 25));
  });

  test('tanggal dan kapasitas ikut tersimpan lalu dimuat ulang', () async {
    final a = newController();
    await a.add(stay(qty: 2, capacity: 4, date: DateTime(2026, 12, 20)));
    final b = newController();
    await b.load();
    expect(b.items.length, 1);
    expect(b.items.first.date, DateTime(2026, 12, 20));
    expect(b.items.first.capacity, 4);
  });
}