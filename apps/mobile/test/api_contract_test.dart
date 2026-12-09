import 'dart:convert';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:nusantarago_mobile/data/repositories/http_trip_api.dart';
import 'package:nusantarago_mobile/data/repositories/mock_trip_api.dart';
import 'package:nusantarago_mobile/data/repositories/trip_api.dart';

const proximityBody = {
  'data': {
    'destination': {
      'id': 'd-1',
      'name': 'Tugu Yogyakarta',
      'slug': 'tugu-yogyakarta',
      'latitude': -7.78278,
      'longitude': 110.36708,
    },
    'accommodations': [
      {
        'id': 'a-1',
        'name': '[DEMO] Hotel Tugu Plaza',
        'accommodation_type': 'Hotel',
        'address': 'Jl. Margo Utomo, Yogyakarta',
        'latitude': -7.7835,
        'longitude': 110.3675,
        'distance_m': 92.5,
        'min_price': null,
        'rooms_available': 0,
        'room_types': 1,
        'available': false,
      },
    ],
    'transports': [
      {
        'id': 't-1',
        'service_name': '[DEMO] Rental Mobil Tugu',
        'vehicle_type': 'Mobil',
        'rental_scheme': 'with_driver',
        'capacity': 6,
        'base_price': 600000,
        'price_unit': 'per_day',
        'address': null,
        'latitude': -7.784,
        'longitude': 110.369,
        'distance_m': 251.3,
      },
    ],
  },
  'meta': {'radius_m': 5000},
};

const searchBody = {
  'data': [
    {
      'id': 's-1',
      'name': 'Pantai Manggar Segarasari',
      'slug': 'pantai-manggar-segarasari',
      'rating_avg': 4.5,
      'review_count': 589,
      'latitude': -0.888624,
      'longitude': 115.882829,
      'rekomendasi': {
        'skor': 1,
        'tingkat': 'PRIORITAS',
        'model_version': 'knn-k3-2026-12',
        'bagian_data': 'uji',
      },
      'jumlah_paket': 1,
      'paket': [
        {
          'package_id': 'p-1',
          'title': '[DEMO] Balikpapan Coastal Hopping 1 Hari',
          'package_type': 'open_trip',
          'duration_days': 1,
          'min_pax': 2,
          'max_pax': 10,
          'base_price': 420000,
          'partner_name': 'Budi Tour & Travel',
        },
      ],
    },
  ],
  'meta': {'page': 1, 'limit': 20, 'total': 1, 'q': 'pantai'},
};

HttpTripApi apiWith(MockClientHandler handler) =>
    HttpTripApi(baseUrl: 'http://localhost:3000', client: MockClient(handler));

void main() {
  test('proximity membaca penginapan dan transportasi', () async {
    late Uri captured;
    final api = apiWith((req) async {
      captured = req.url;
      return http.Response(jsonEncode(proximityBody), 200);
    });

    final r = await api.proximity('tugu-yogyakarta', radiusM: 3000, type: 'all');

    expect(captured.path, '/api/v1/destinations/tugu-yogyakarta/proximity');
    expect(captured.queryParameters['radius'], '3000');
    expect(captured.queryParameters['type'], 'all');
    expect(r.destination.name, 'Tugu Yogyakarta');
    expect(r.accommodations.single.minPrice, isNull);
    expect(r.accommodations.single.available, isFalse);
    expect(r.transports.single.basePrice, 600000);
    expect(r.transports.single.priceUnit, 'per_day');
    expect(r.transports.single.address, isNull);
  });

  test('searchDestinations membaca paket, skor, dan meta', () async {
    late Uri captured;
    final api = apiWith((req) async {
      captured = req.url;
      return http.Response(jsonEncode(searchBody), 200);
    });

    final page = await api.searchDestinations('pantai', onlyWithPackages: true);

    expect(captured.path, '/api/v1/destinations/search');
    expect(captured.queryParameters['q'], 'pantai');
    expect(captured.queryParameters['only_with_packages'], 'true');
    expect(page.total, 1);
    final d = page.data.single;
    expect(d.rekomendasi?.tingkat, 'PRIORITAS');
    expect(d.paket.single.basePrice, 420000);
  });

  test('error server menjadi TripApiException', () async {
    final api = apiWith((req) async => http.Response(
          jsonEncode({
            'error': {'code': 'NOT_FOUND', 'message': 'Destinasi tidak ditemukan'}
          }),
          404,
        ));

    expect(
      () => api.proximity('tidak-ada'),
      throwsA(isA<TripApiException>().having((e) => e.code, 'code', 'NOT_FOUND')),
    );
  });

  test('MockTripApi mengembalikan data bertipe', () async {
    final api = MockTripApi();
    final r = await api.proximity('tugu-yogyakarta');
    expect(r.accommodations.where((a) => a.available).length, 1);
    final s = await api.searchDestinations('x', onlyWithPackages: true);
    expect(s.data.every((d) => d.jumlahPaket > 0), isTrue);
  });
}