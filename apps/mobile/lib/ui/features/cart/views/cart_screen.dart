import 'package:material_ui/material_ui.dart';

import '../../../../data/repositories/trip_api.dart';
import '../../../../domain/models/cart_item.dart';
import '../../../core/format.dart';
import '../view_models/cart_controller.dart';
import 'checkout_screen.dart';

String _groupLabel(CartItemType t) => switch (t) {
      CartItemType.destination => 'Destinasi',
      CartItemType.accommodation => 'Penginapan',
      CartItemType.transport => 'Transportasi',
    };

class CartScreen extends StatelessWidget {
  const CartScreen({super.key, required this.api, required this.cart});

  final TripApi api;
  final CartController cart;

  /// Pesan peringatan dari validasi controller (kapasitas, tanggal lewat).
  void _showError(BuildContext context, String? error) {
    if (error == null) return;
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(content: Text(error)));
  }

  Future<void> _changeQty(BuildContext context, CartItem item, int delta) async {
    final error = await cart.updateQuantity(item.key, item.quantity + delta);
    if (!context.mounted) return;
    _showError(context, error);
  }

  Future<void> _changeDate(BuildContext context, CartItem item) async {
    final now = DateTime.now();
    // firstDate sengaja dibuka ke belakang supaya aturan "tanggal tidak boleh
    // lewat" dari CartController bisa didemokan.
    final date = await showDatePicker(
      context: context,
      initialDate: item.date ?? now,
      firstDate: now.subtract(const Duration(days: 365)),
      lastDate: now.add(const Duration(days: 365)),
    );
    if (date == null) return;
    final error = await cart.updateDate(item.key, date);
    if (!context.mounted) return;
    _showError(context, error);
  }

  Widget _tile(BuildContext context, CartItem item) {
    return Column(
      children: [
        ListTile(
          title: Text(item.name),
          subtitle: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text('${rupiah(item.unitPrice)} × ${item.quantity} = '
                  '${rupiah(item.subtotal)}'),
              TextButton.icon(
                style: TextButton.styleFrom(
                    padding: EdgeInsets.zero, minimumSize: const Size(0, 32)),
                icon: const Icon(Icons.event, size: 18),
                label: Text(
                    item.date == null ? 'Pilih tanggal' : dateLabel(item.date!)),
                onPressed: () => _changeDate(context, item),
              ),
            ],
          ),
          trailing: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              IconButton(
                tooltip: 'Kurangi',
                icon: const Icon(Icons.remove_circle_outline),
                onPressed: () => _changeQty(context, item, -1),
              ),
              Text('${item.quantity}'),
              IconButton(
                tooltip: 'Tambah',
                icon: const Icon(Icons.add_circle_outline),
                onPressed: () => _changeQty(context, item, 1),
              ),
              IconButton(
                tooltip: 'Hapus',
                icon: const Icon(Icons.delete_outline),
                onPressed: () => cart.remove(item.key),
              ),
            ],
          ),
        ),
        const Divider(height: 1),
      ],
    );
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: cart,
      builder: (context, _) {
        if (cart.isEmpty) {
          return const Center(child: Text('Keranjang masih kosong'));
        }

        // Item dikelompokkan per jenis.
        final rows = <Widget>[];
        for (final type in CartItemType.values) {
          final group = cart.items.where((i) => i.type == type).toList();
          if (group.isEmpty) continue;
          final groupTotal = group.fold<int>(0, (sum, i) => sum + i.subtotal);
          rows.add(Padding(
            padding: const EdgeInsets.fromLTRB(16, 16, 16, 4),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(_groupLabel(type),
                    style: Theme.of(context).textTheme.titleMedium),
                Text(rupiah(groupTotal)),
              ],
            ),
          ));
          rows.addAll(group.map((i) => _tile(context, i)));
        }

        return Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 16, 16, 0),
              child: Align(
                alignment: Alignment.centerLeft,
                child: Text('Keranjang',
                    style: Theme.of(context).textTheme.titleLarge),
              ),
            ),
            Expanded(child: ListView(children: rows)),
            Padding(
              padding: const EdgeInsets.all(16),
              child: Row(
                children: [
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text('${cart.totalQuantity} unit'),
                        Text(rupiah(cart.totalPrice),
                            style: Theme.of(context).textTheme.titleMedium),
                      ],
                    ),
                  ),
                  FilledButton(
                    onPressed: () => Navigator.of(context).push(
                      MaterialPageRoute<void>(
                        builder: (_) => CheckoutScreen(api: api, cart: cart),
                      ),
                    ),
                    child: const Text('Checkout'),
                  ),
                ],
              ),
            ),
          ],
        );
      },
    );
  }
}
