import 'package:material_ui/material_ui.dart';

import '../../../../domain/models/cart_item.dart';
import '../view_models/cart_controller.dart';

/// Minta tanggal, tambahkan ke keranjang, lalu tampilkan hasilnya di SnackBar
/// (pesan error dari controller kalau ditolak).
Future<void> pickDateAndAdd(
  BuildContext context,
  CartController cart,
  CartItem Function(DateTime date) build,
) async {
  final now = DateTime.now();
  final today = DateTime(now.year, now.month, now.day);
  final date = await showDatePicker(
    context: context,
    initialDate: today,
    firstDate: today,
    lastDate: today.add(const Duration(days: 365)),
    helpText: 'Pilih tanggal',
  );
  if (date == null || !context.mounted) return;

  final item = build(date);
  final error = await cart.add(item);
  if (!context.mounted) return;
  ScaffoldMessenger.of(context)
    ..hideCurrentSnackBar()
    ..showSnackBar(
      SnackBar(content: Text(error ?? '${item.name} masuk keranjang')),
    );
}
