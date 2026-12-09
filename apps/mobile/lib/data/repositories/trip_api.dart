import '../../domain/models/cart_item.dart';
import '../../domain/models/nearby_destination.dart';

class TripApiException implements Exception {
  final String code;
  final String message;
  const TripApiException(this.code, this.message);

  @override
  String toString() => 'TripApiException($code): $message';
}

abstract class TripApi {
  Future<List<NearbyDestination>> nearbyDestinations(
    double lat,
    double lng, {
    int radiusM = 5000,
    int limit = 20,
  });

  // Bentuk respons dua fungsi ini belum disepakati (menunggu #21).
  Future<List<Map<String, dynamic>>> nearbyStays(double lat, double lng);
  Future<List<Map<String, dynamic>>> nearbyTransport(double lat, double lng);

  /// Mengembalikan kode booking.
  Future<String> createBooking(List<CartItem> items);
}