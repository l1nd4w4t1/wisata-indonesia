import 'package:material_ui/material_ui.dart';

import '../../../../data/repositories/trip_api.dart';
import '../../../../domain/models/cart_item.dart';
import '../../../core/format.dart';
import '../../cart/view_models/cart_controller.dart';
import '../../cart/views/add_to_cart.dart';

/// Satu baris pilihan penginapan atau kendaraan.
class TripOption {
  const TripOption({
    required this.id,
    required this.name,
    required this.subtitle,
    required this.price,
    required this.type,
    this.capacity,
  });

  final String id;
  final String name;
  final String subtitle;
  final int price;
  final int? capacity;
  final CartItemType type;
}

/// Daftar penginapan atau kendaraan terdekat dari sebuah titik,
/// dengan tombol tambah ke keranjang.
class PickListScreen extends StatefulWidget {
  const PickListScreen({
    super.key,
    required this.api,
    required this.cart,
    required this.type,
    required this.lat,
    required this.lng,
  }) : assert(type != CartItemType.destination);

  final TripApi api;
  final CartController cart;
  final CartItemType type;
  final double lat;
  final double lng;

  @override
  State<PickListScreen> createState() => _PickListScreenState();
}

class _PickListScreenState extends State<PickListScreen> {
  late Future<List<TripOption>> _future = _load();

  Future<List<TripOption>> _load() async {
    final raw = widget.type == CartItemType.accommodation
        ? await widget.api.nearbyStays(widget.lat, widget.lng)
        : await widget.api.nearbyTransport(widget.lat, widget.lng);
    return raw.map(_fromMap).toList();
  }

  TripOption _fromMap(Map<String, dynamic> m) {
    final cap = (m['capacity'] as num?)?.toInt();
    final dist = (m['distance_m'] as num?)?.toInt();
    return TripOption(
      id: m['id'].toString(),
      name: m['name'] as String,
      subtitle: [
        if (dist != null) distance(dist),
        if (cap != null) 'kapasitas $cap',
      ].join(' • '),
      price: (m['price'] as num).toInt(),
      capacity: cap,
      type: widget.type,
    );
  }

  @override
  Widget build(BuildContext context) {
    return FutureBuilder<List<TripOption>>(
      future: _future,
      builder: (context, snap) {
        if (snap.connectionState != ConnectionState.done) {
          return const Center(child: CircularProgressIndicator());
        }
        if (snap.hasError) {
          final e = snap.error;
          final msg = e is TripApiException ? e.message : 'Gagal memuat data';
          return Center(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(msg),
                const SizedBox(height: 8),
                FilledButton(
                  onPressed: () => setState(() {
                    _future = _load();
                  }),
                  child: const Text('Coba lagi'),
                ),
              ],
            ),
          );
        }
        final options = snap.data ?? const [];
        if (options.isEmpty) {
          return const Center(child: Text('Belum ada data di sekitar sini'));
        }
        return ListView.separated(
          itemCount: options.length,
          separatorBuilder: (_, _) => const Divider(height: 1),
          itemBuilder: (context, i) {
            final o = options[i];
            return ListTile(
              title: Text(o.name),
              subtitle: Text('${o.subtitle}\n${rupiah(o.price)}'),
              isThreeLine: true,
              trailing: IconButton.filledTonal(
                tooltip: 'Tambah ke keranjang',
                icon: const Icon(Icons.add_shopping_cart),
                onPressed: () => pickDateAndAdd(
                  context,
                  widget.cart,
                  (date) => CartItem(
                    id: o.id,
                    type: o.type,
                    name: o.name,
                    unitPrice: o.price,
                    capacity: o.capacity,
                    date: date,
                  ),
                ),
              ),
            );
          },
        );
      },
    );
  }
}
