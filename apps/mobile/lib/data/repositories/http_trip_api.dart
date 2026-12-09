import 'dart:convert';
import 'package:http/http.dart' as http;
import '../../domain/models/cart_item.dart';
import '../../domain/models/nearby_destination.dart';
import 'trip_api.dart';

class HttpTripApi implements TripApi {
  HttpTripApi({required this.baseUrl, http.Client? client})
      : _client = client ?? http.Client();

  final String baseUrl;
  final http.Client _client;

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
    final data = (body?['data'] as List?) ?? const [];
    return data
        .map((e) => NearbyDestination.fromJson(e as Map<String, dynamic>))
        .toList();
  }

  @override
  Future<List<Map<String, dynamic>>> nearbyStays(double lat, double lng) =>
      throw const TripApiException(
          'NOT_AVAILABLE', 'Endpoint penginapan (#21) belum tersedia');

  @override
  Future<List<Map<String, dynamic>>> nearbyTransport(double lat, double lng) =>
      throw const TripApiException(
          'NOT_AVAILABLE', 'Endpoint transportasi (#21) belum tersedia');

  @override
  Future<String> createBooking(List<CartItem> items) =>
      throw const TripApiException(
          'NOT_AVAILABLE', 'Endpoint pemesanan belum tersedia');
}