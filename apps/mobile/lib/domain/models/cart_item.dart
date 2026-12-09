/// Jenis item yang bisa masuk ke keranjang Custom Trip.
enum CartItemType { destination, transport, accommodation }

/// Satu baris di keranjang Custom Trip (destinasi, transportasi, atau penginapan).
class CartItem {
  final String id;
  final CartItemType type;
  final String name;

  /// Harga satuan dalam Rupiah.
  final int unitPrice;
  final int quantity;

  const CartItem({
    required this.id,
    required this.type,
    required this.name,
    required this.unitPrice,
    this.quantity = 1,
  });

  /// Kunci unik: id yang sama boleh ada di tipe berbeda.
  String get key => '${type.name}:$id';

  int get subtotal => unitPrice * quantity;

  CartItem copyWith({int? quantity}) => CartItem(
        id: id,
        type: type,
        name: name,
        unitPrice: unitPrice,
        quantity: quantity ?? this.quantity,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'type': type.name,
        'name': name,
        'unitPrice': unitPrice,
        'quantity': quantity,
      };

  factory CartItem.fromJson(Map<String, dynamic> json) => CartItem(
        id: json['id'] as String,
        type: CartItemType.values.byName(json['type'] as String),
        name: json['name'] as String,
        unitPrice: json['unitPrice'] as int,
        quantity: json['quantity'] as int,
      );
}