import 'package:material_ui/material_ui.dart';

import '../../../../data/repositories/trip_api.dart';
import '../../cart/view_models/cart_controller.dart';
import '../../cart/views/cart_screen.dart';
import '../view_models/destination_search.dart';
import 'search_screen.dart';

/// Layar utama: tab Telusur dan tab Keranjang.
class TripHomeScreen extends StatefulWidget {
  const TripHomeScreen({
    super.key,
    required this.api,
    required this.cart,
    required this.search,
  });

  final TripApi api;
  final CartController cart;
  final DestinationSearch search;

  @override
  State<TripHomeScreen> createState() => _TripHomeScreenState();
}

class _TripHomeScreenState extends State<TripHomeScreen> {
  int _index = 0;

  @override
  Widget build(BuildContext context) {
    final pages = <Widget>[
      SearchScreen(api: widget.api, cart: widget.cart, search: widget.search),
      CartScreen(api: widget.api, cart: widget.cart),
    ];

    return Scaffold(
      body: SafeArea(child: pages[_index]),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index,
        onDestinationSelected: (i) => setState(() => _index = i),
        destinations: [
          const NavigationDestination(
              icon: Icon(Icons.search), label: 'Telusur'),
          NavigationDestination(
            icon: ListenableBuilder(
              listenable: widget.cart,
              builder: (context, _) => Badge(
                isLabelVisible: !widget.cart.isEmpty,
                label: Text('${widget.cart.totalQuantity}'),
                child: const Icon(Icons.shopping_cart_outlined),
              ),
            ),
            label: 'Keranjang',
          ),
        ],
      ),
    );
  }
}
