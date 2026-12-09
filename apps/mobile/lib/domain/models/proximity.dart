import 'json_helpers.dart';

class ProximityDestination {
  final String id;
  final String name;
  final String slug;
  final double latitude;
  final double longitude;

  const ProximityDestination({
    required this.id,
    required this.name,
    required this.slug,
    required this.latitude,
    required this.longitude,
  });

  factory ProximityDestination.fromJson(Map<String, dynamic> j) =>
      ProximityDestination(
        id: j['id'].toString(),
        name: j['name'] as String,
        slug: j['slug'] as String,
        latitude: asDouble(j['latitude']),
        longitude: asDouble(j['longitude']),
      );
}

class Accommodation {
  final String id;
  final String name;
  final String accommodationType;
  final String? address;
  final double latitude;
  final double longitude;
  final double distanceM;

  /// Harga kamar termurah; null kalau tidak ada kamar tersedia.
  final int? minPrice;
  final int roomsAvailable;
  final int roomTypes;
  final bool available;

  const Accommodation({
    required this.id,
    required this.name,
    required this.accommodationType,
    this.address,
    required this.latitude,
    required this.longitude,
    required this.distanceM,
    this.minPrice,
    required this.roomsAvailable,
    required this.roomTypes,
    required this.available,
  });

  factory Accommodation.fromJson(Map<String, dynamic> j) => Accommodation(
        id: j['id'].toString(),
        name: j['name'] as String,
        accommodationType: j['accommodation_type'] as String,
        address: j['address'] as String?,
        latitude: asDouble(j['latitude']),
        longitude: asDouble(j['longitude']),
        distanceM: asDouble(j['distance_m']),
        minPrice: j['min_price'] == null ? null : asInt(j['min_price']),
        roomsAvailable: asInt(j['rooms_available']),
        roomTypes: asInt(j['room_types']),
        available: j['available'] as bool,
      );
}

class TransportService {
  final String id;
  final String serviceName;
  final String vehicleType;

  /// Contoh: with_driver, without_driver.
  final String rentalScheme;

  /// Jumlah kursi kendaraan (info, bukan batas jumlah unit).
  final int capacity;
  final int basePrice;

  /// per_day atau per_trip.
  final String priceUnit;
  final String? address;
  final double latitude;
  final double longitude;
  final double distanceM;

  const TransportService({
    required this.id,
    required this.serviceName,
    required this.vehicleType,
    required this.rentalScheme,
    required this.capacity,
    required this.basePrice,
    required this.priceUnit,
    this.address,
    required this.latitude,
    required this.longitude,
    required this.distanceM,
  });

  factory TransportService.fromJson(Map<String, dynamic> j) => TransportService(
        id: j['id'].toString(),
        serviceName: j['service_name'] as String,
        vehicleType: j['vehicle_type'] as String,
        rentalScheme: j['rental_scheme'] as String,
        capacity: asInt(j['capacity']),
        basePrice: asInt(j['base_price']),
        priceUnit: j['price_unit'] as String,
        address: j['address'] as String?,
        latitude: asDouble(j['latitude']),
        longitude: asDouble(j['longitude']),
        distanceM: asDouble(j['distance_m']),
      );
}

class ProximityResult {
  final ProximityDestination destination;
  final List<Accommodation> accommodations;
  final List<TransportService> transports;

  const ProximityResult({
    required this.destination,
    required this.accommodations,
    required this.transports,
  });

  factory ProximityResult.fromJson(Map<String, dynamic> body) {
    final data = body['data'] as Map<String, dynamic>;
    return ProximityResult(
      destination: ProximityDestination.fromJson(
          data['destination'] as Map<String, dynamic>),
      accommodations: ((data['accommodations'] as List?) ?? const [])
          .map((e) => Accommodation.fromJson(e as Map<String, dynamic>))
          .toList(),
      transports: ((data['transports'] as List?) ?? const [])
          .map((e) => TransportService.fromJson(e as Map<String, dynamic>))
          .toList(),
    );
  }
}