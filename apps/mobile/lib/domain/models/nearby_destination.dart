class NearbyDestination {
  final String id;
  final String name;
  final String slug;
  final int? categoryId;
  final String? address;
  final double? ratingAvg;
  final double latitude;
  final double longitude;
  final double distanceM;

  const NearbyDestination({
    required this.id,
    required this.name,
    required this.slug,
    this.categoryId,
    this.address,
    this.ratingAvg,
    required this.latitude,
    required this.longitude,
    required this.distanceM,
  });

  factory NearbyDestination.fromJson(Map<String, dynamic> j) => NearbyDestination(
        id: j['id'].toString(),
        name: j['name'] as String,
        slug: j['slug'] as String,
        categoryId: (j['category_id'] as num?)?.toInt(),
        address: j['address'] as String?,
        ratingAvg: (j['rating_avg'] as num?)?.toDouble(),
        latitude: (j['latitude'] as num).toDouble(),
        longitude: (j['longitude'] as num).toDouble(),
        distanceM: (j['distance_m'] as num).toDouble(),
      );
}