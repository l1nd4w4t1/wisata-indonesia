import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:nusantarago_mobile/domain/models/cart_item.dart';
import 'package:shared_preferences/shared_preferences.dart';

/// Mengelola isi keranjang Custom Trip dan menyimpannya di perangkat.
class CartController extends ChangeNotifier {
  static const storageKey = 'custom_trip_cart';

  final List<CartItem> _items = [];

  List<CartItem> get items => List.unmodifiable(_items);
  bool get isEmpty => _items.isEmpty;

  /// Total jumlah unit (bukan jumlah baris).
  int get totalQuantity => _items.fold(0, (sum, i) => sum + i.quantity);

  /// Total harga dalam Rupiah.
  int get totalPrice => _items.fold(0, (sum, i) => sum + i.subtotal);

  /// Tambah item. Kalau sudah ada (id + tipe sama), jumlahnya ditambah.
  Future<void> add(CartItem item) async {
    final index = _items.indexWhere((i) => i.key == item.key);
    if (index == -1) {
      _items.add(item);
    } else {
      final existing = _items[index];
      _items[index] =
          existing.copyWith(quantity: existing.quantity + item.quantity);
    }
    await _commit();
  }

  /// Ubah jumlah. Jumlah <= 0 menghapus item.
  Future<void> updateQuantity(String key, int quantity) async {
    final index = _items.indexWhere((i) => i.key == key);
    if (index == -1) return;
    if (quantity <= 0) {
      _items.removeAt(index);
    } else {
      _items[index] = _items[index].copyWith(quantity: quantity);
    }
    await _commit();
  }

  Future<void> remove(String key) async {
    _items.removeWhere((i) => i.key == key);
    await _commit();
  }

  Future<void> clear() async {
    _items.clear();
    await _commit();
  }

  /// Muat keranjang yang tersimpan. Data rusak diabaikan (keranjang kosong).
  Future<void> load() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getString(storageKey);
    _items.clear();
    if (raw != null) {
      try {
        final list = jsonDecode(raw) as List<dynamic>;
        _items.addAll(
          list.map((e) => CartItem.fromJson(e as Map<String, dynamic>)),
        );
      } catch (_) {
        _items.clear();
      }
    }
    notifyListeners();
  }

  Future<void> _commit() async {
    notifyListeners();
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(
      storageKey,
      jsonEncode(_items.map((i) => i.toJson()).toList()),
    );
  }
}