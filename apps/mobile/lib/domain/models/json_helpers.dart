double asDouble(dynamic v) => v is num ? v.toDouble() : double.parse(v.toString());

int asInt(dynamic v) => v is num ? v.toInt() : num.parse(v.toString()).toInt();