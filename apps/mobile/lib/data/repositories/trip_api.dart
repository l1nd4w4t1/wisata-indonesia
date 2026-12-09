import '../../domain/models/cart_item.dart';
import '../../domain/models/destination_search.dart';
import '../../domain/models/nearby_destination.dart';
import '../../domain/models/proximity.dart';

class TripApiException implements Exception {
  final String code;
  final String message;
  const TripApiException(this.code, this.message);

  @override
  String toString() => 'TripApiException($code): $message';
}

abstract class TripApi {
  /// GET /api/v1/destinations/nearby (Squad 1 Sprint 2).
  Future<List<NearbyDestination>> nearbyDestinations(
    double lat,
    double lng, {
    int radiusM = 5000,
    int limit = 20,
  });

  /// GET /api/v1/destinations/search (Squad 1 Sprint 4): destinasi + paket + skor.
  Future<SearchPage> searchDestinations(
    String query, {
    int page = 1,
    int limit = 20,
    bool onlyWithPackages = false,
  });

  /// GET /api/v1/destinations/{id|slug}/proximity (Squad 1 Sprint 5, #21):
  /// penginapan dan transportasi terdekat dari satu destinasi.
  Future<ProximityResult> proximity(
    String destinationIdOrSlug, {
    int radiusM = 5000,
    int limit = 10,
    String type = 'all', // all | accommodation | transport
    String? accommodationType,
    String? vehicleType,
  });

  /// Mengembalikan kode booking. Belum ada endpoint.
  Future<String> createBooking(List<CartItem> items);
}