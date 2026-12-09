import 'dart:convert';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:nusantarago_mobile/data/repositories/http_trip_api.dart';
import 'package:nusantarago_mobile/data/repositories/trip_api.dart';
import 'package:nusantarago_mobile/domain/models/nearby_destination.dart';

Map<String, dynamic> sample({Object? rating = 4.5, Object? address = 'Yogyakarta'}) => {
      'id': 'abc',
      'name': 'Jalan Malioboro',
      'slug': 'jalan-malioboro',
      'category_id': 1,
      'address': address,
      'rating_avg': rating,
      'latitude': -7.79,
      'longitude': 110.36,
      'distance_m': 499.0,
    };

void main() {
  test('fromJson membaca semua field', () {
    final d = NearbyDestination.fromJson(sample());
    expect(d.name, 'Jalan Malioboro');
    expect(d.ratingAvg, 4.5);
    expect(d.distanceM, 499.0);
  });

  test('rating dan alamat boleh null', () {
    final d = NearbyDestination.fromJson(sample(rating: null, address: null));
    expect(d.ratingAvg, isNull);
    expect(d.address, isNull);
  });

  test('nearbyDestinations mengirim parameter dan membaca data', () async {
    late Uri captured;
    final client = MockClient((req) async {
      captured = req.url;
      return http.Response(
        jsonEncode({
          'data': [sample()],
          'meta': {'count': 1},
        }),
        200,
      );
    });
    final api = HttpTripApi(baseUrl: 'http://localhost:3000', client: client);
    final list =
        await api.nearbyDestinations(-7.7889, 110.3633, radiusM: 5000, limit: 10);

    expect(list.length, 1);
    expect(captured.path, '/api/v1/destinations/nearby');
    expect(captured.queryParameters['radius'], '5000');
    expect(captured.queryParameters['limit'], '10');
  });

  test('error 400 menjadi TripApiException', () async {
    final client = MockClient((req) async => http.Response(
          jsonEncode({
            'error': {'code': 'INVALID_PARAMS', 'message': 'Parameter tidak valid'}
          }),
          400,
        ));
    final api = HttpTripApi(baseUrl: 'http://localhost:3000', client: client);

    expect(
      () => api.nearbyDestinations(0, 0),
      throwsA(isA<TripApiException>()
          .having((e) => e.code, 'code', 'INVALID_PARAMS')),
    );
  });
}