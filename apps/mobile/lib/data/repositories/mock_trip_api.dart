import '../../domain/models/cart_item.dart';
import '../../domain/models/nearby_destination.dart';
import 'trip_api.dart';

/// Data tiruan. Bentuk penginapan dan transportasi hanya contoh,
/// ganti setelah respons endpoint #21 disepakati.
class MockTripApi implements TripApi {
  @override
  Future<List<NearbyDestination>> nearbyDestinations(
    double lat,
    double lng, {
    int radiusM = 5000,
    int limit = 20,
  }) async =>
      const [
        NearbyDestination(
            id: 'dest-1', name: 'Jalan Malioboro', slug: 'jalan-malioboro',
            address: 'Yogyakarta', ratingAvg: 4.6,
            latitude: -7.7928, longitude: 110.3658, distanceM: 499),
        NearbyDestination(
            id: 'dest-2', name: 'Tugu Yogyakarta', slug: 'tugu-yogyakarta',
            address: 'Yogyakarta', ratingAvg: 4.5,
            latitude: -7.7828, longitude: 110.3671, distanceM: 798),
      ];

  @override
  Future<List<Map<String, dynamic>>> nearbyStays(double lat, double lng) async => [
        {'type': 'accommodation', 'id': 'stay-1', 'name': 'Homestay contoh',
         'price': 250000, 'capacity': 2, 'distance_m': 800},
      ];

  @override
  Future<List<Map<String, dynamic>>> nearbyTransport(double lat, double lng) async => [
        {'type': 'transport', 'id': 'tr-1', 'name': 'Mobil dengan sopir (contoh)',
         'scheme': 'with_driver', 'price': 600000, 'capacity': 4, 'distance_m': 1200},
      ];

  @override
  Future<String> createBooking(List<CartItem> items) async => 'NGO-MOCK-0001';
}