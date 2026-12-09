import 'dart:convert';
import 'package:http/http.dart' as http;
import '../../domain/models/cart_item.dart';
import '../../domain/models/destination_search.dart';
import '../../domain/models/nearby_destination.dart';
import '../../domain/models/proximity.dart';
import 'trip_api.dart';

class HttpTripApi implements TripApi {
  HttpTripApi({
    required this.baseUrl,
    String? searchBaseUrl,
    String? proximityBaseUrl,
    http.Client? client,
  })  : searchBaseUrl = searchBaseUrl ?? baseUrl,
        proximityBaseUrl = proximityBaseUrl ?? baseUrl,
        _client = client ?? http.Client();

  /// Dipakai untuk nearby (Sprint 2).
  final String baseUrl;
  final String searchBaseUrl;
  final String proximityBaseUrl;
  final http.Client _client;

  Future<Map<String, dynamic>> _getJson(Uri uri) async {
    final res = await _client.get(uri);

    Map<String, dynamic>? body;
    try {
      body = jsonDecode(utf8.decode(res.bodyBytes)) as Map<String, dynamic>;
    } on FormatException {
      body = null;
    }

    if (res.statusCode != 200) {
      final err = body?['error'] as Map<String, dynamic>?;
      throw TripApiException(
        (err?['code'] as String?) ?? 'HTTP_${res.statusCode}',
        (err?['message'] as String?) ?? 'Permintaan gagal',
      );
    }
    if (body == null) {
      throw const TripApiException('BAD_RESPONSE', 'Respons bukan JSON yang valid');
    }
    return body;
  }

  @override
  Future<List<NearbyDestination>> nearbyDestinations(
    double lat,
    double lng, {
    int radiusM = 5000,
    int limit = 20,
  }) async {
    final uri = Uri.parse('$baseUrl/api/v1/destinations/nearby').replace(
      queryParameters: {
        'lat': '$lat',
        'lng': '$lng',
        'radius': '$radiusM',
        'limit': '$limit',
      },
    );
    final body = await _getJson(uri);
    return ((body['data'] as List?) ?? const [])
        .map((e) => NearbyDestination.fromJson(e as Map<String, dynamic>))
        .toList();
  }

  @override
  Future<SearchPage> searchDestinations(
    String query, {
    int page = 1,
    int limit = 20,
    bool onlyWithPackages = false,
  }) async {
    final uri = Uri.parse('$searchBaseUrl/api/v1/destinations/search').replace(
      queryParameters: {
        'q': query,
        'page': '$page',
        'limit': '$limit',
        if (onlyWithPackages) 'only_with_packages': 'true',
      },
    );
    return SearchPage.fromJson(await _getJson(uri));
  }

  @override
  Future<ProximityResult> proximity(
    String destinationIdOrSlug, {
    int radiusM = 5000,
    int limit = 10,
    String type = 'all',
    String? accommodationType,
    String? vehicleType,
  }) async {
    final uri = Uri.parse(
      '$proximityBaseUrl/api/v1/destinations/${Uri.encodeComponent(destinationIdOrSlug)}/proximity',
    ).replace(
      queryParameters: {
        'radius': '$radiusM',
        'limit': '$limit',
        'type': type,
        'accommodation_type': ?accommodationType,
        'vehicle_type': ?vehicleType,
      },
    );
    return ProximityResult.fromJson(await _getJson(uri));
  }

  @override
  Future<String> createBooking(List<CartItem> items) =>
      throw const TripApiException(
          'NOT_AVAILABLE', 'Endpoint pemesanan belum tersedia');
}