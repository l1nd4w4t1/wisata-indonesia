import 'package:material_ui/material_ui.dart';

import '../../../../data/repositories/trip_api.dart';
import '../../../../domain/models/cart_item.dart';
import '../../cart/view_models/cart_controller.dart';
import '../view_models/destination_search.dart';
import 'pick_list_screen.dart';

/// Penginapan dan kendaraan terdekat dari destinasi yang dipilih.
class DestinationNearbyScreen extends StatelessWidget {
  const DestinationNearbyScreen({
    super.key,
    required this.api,
    required this.cart,
    required this.destination,
  });

  final TripApi api;
  final CartController cart;
  final DestinationResult destination;

  @override
  Widget build(BuildContext context) {
    return DefaultTabController(
      length: 2,
      child: Scaffold(
        appBar: AppBar(
          title: Text(destination.name),
          bottom: const TabBar(
            tabs: [Tab(text: 'Penginapan'), Tab(text: 'Kendaraan')],
          ),
        ),
        body: TabBarView(
          children: [
            PickListScreen(
              api: api,
              cart: cart,
              type: CartItemType.accommodation,
              lat: destination.latitude,
              lng: destination.longitude,
            ),
            PickListScreen(
              api: api,
              cart: cart,
              type: CartItemType.transport,
              lat: destination.latitude,
              lng: destination.longitude,
            ),
          ],
        ),
      ),
    );
  }
}
