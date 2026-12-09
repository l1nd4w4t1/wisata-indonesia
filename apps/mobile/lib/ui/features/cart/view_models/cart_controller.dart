import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:nusantarago_mobile/domain/models/cart_item.dart';
import 'package:shared_preferences/shared_preferences.dart';

/// Mengelola isi keranjang Custom Trip dan menyimpannya di perangkat.
///
/// Method yang mengubah keranjang dan bisa ditolak (`add`, `updateQuantity`,
/// `updateDate`) mengembalikan pesan error, atau `null` kalau berhasil.
class CartController extends ChangeNotifier {
  CartController({DateTime Function()? now}) : _now = now ?? DateTime.now;

  static const storageKey = 'custom_trip_cart';

  final DateTime Function() _now;
  final List<CartItem> _items = [];

  List<CartItem> get items => List.unmodifiable(_items);
  bool get isEmpty => _items.isEmpty;

  /// Total jumlah unit (bukan jumlah baris).
  int get totalQuantity => _items.fold(0, (sum, i) => sum + i.quantity);

  /// Total harga dalam Rupiah.
  int get totalPrice => _items.fold(0, (sum, i) => sum + i.subtotal);

  /// Tambah item. Kalau sudah ada (id + tipe sama), jumlahnya ditambah.
  /// Ditolak kalau jumlah melebihi kapasitas atau tanggal sudah lewat.
  Future<String?> add(CartItem item) async {
    final index = _items.indexWhere((i) => i.key == item.key);
    final candidate = index == -1
        ? item
        : _items[index].copyWith(
            quantity: _items[index].quantity + item.quantity,
          );
    final error = _checkDate(item.date) ?? _checkQuantity(candidate);
    if (error != null) return error;
    if (index == -1) {
      _items.add(candidate);
    } else {
      _items[index] = candidate;
    }
    await _commit();
    return null;
  }

  /// Ubah jumlah. Jumlah <= 0 menghapus item.
  /// Ditolak kalau melebihi kapasitas.
  Future<String?> updateQuantity(String key, int quantity) async {
    final index = _items.indexWhere((i) => i.key == key);
    if (index == -1) return 'Item tidak ditemukan.';
    if (quantity <= 0) {
      _items.removeAt(index);
      await _commit();
      return null;
    }
    final candidate = _items[index].copyWith(quantity: quantity);
    final error = _checkQuantity(candidate);
    if (error != null) return error;
    _items[index] = candidate;
    await _commit();
    return null;
  }

  /// Ubah tanggal. Ditolak kalau tanggal sudah lewat.
  Future<String?> updateDate(String key, DateTime date) async {
    final index = _items.indexWhere((i) => i.key == key);
    if (index == -1) return 'Item tidak ditemukan.';
    final error = _checkDate(date);
    if (error != null) return error;
    _items[index] = _items[index].copyWith(date: date);
    await _commit();
    return null;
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

  String? _checkQuantity(CartItem item) {
    if (item.quantity < 1) return 'Jumlah minimal 1.';
    final cap = item.capacity;
    if (cap != null && item.quantity > cap) {
      return 'Jumlah melebihi kapasitas ($cap).';
    }
    return null;
  }

  String? _checkDate(DateTime? date) {
    if (date == null) return null;
    final n = _now();
    final today = DateTime(n.year, n.month, n.day);
    final picked = DateTime(date.year, date.month, date.day);
    if (picked.isBefore(today)) return 'Tanggal tidak boleh sudah lewat.';
    return null;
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