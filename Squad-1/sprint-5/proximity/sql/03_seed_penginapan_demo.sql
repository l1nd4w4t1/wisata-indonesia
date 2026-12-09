-- Sprint 5 · Squad 1 · Data demo: destinasi dan penginapan di sekitar Yogyakarta
--
-- Prasyarat: schema.sql Sprint 1 dan "Squad 4/Sprint 1/akomodasi & transportasi.sql" sudah dijalankan.
-- Aman dijalankan berulang kali. Nama penginapan berawalan "[DEMO]" supaya tidak tertukar
-- dengan data asli Squad 4; data ini hanya untuk menguji endpoint.
--
-- Jalankan:  psql "<DATABASE_URL>" -f sql/03_seed_penginapan_demo.sql

BEGIN;

INSERT INTO provinces (id, name) VALUES
  (34, 'DI Yogyakarta')
ON CONFLICT DO NOTHING;

INSERT INTO regencies (id, province_id, name) VALUES
  (3402, 34, 'Kabupaten Bantul'),
  (3404, 34, 'Kabupaten Sleman'),
  (3471, 34, 'Kota Yogyakarta')
ON CONFLICT DO NOTHING;

INSERT INTO categories (name, slug) VALUES
  ('Wisata Budaya', 'wisata-budaya'),
  ('Wisata Alam', 'wisata-alam')
ON CONFLICT DO NOTHING;

-- Destinasi (sama dengan data contoh Sprint 2 bila sudah dijalankan: tidak ada yang ganda)
INSERT INTO destinations (name, slug, province_id, regency_id, category_id, coordinates, status, address)
SELECT v.name, v.slug, r.province_id, r.id, c.id,
       ST_SetSRID(ST_MakePoint(v.lng, v.lat), 4326),
       v.status::destination_status, v.address
FROM (VALUES
  ('Tugu Yogyakarta',     'tugu-yogyakarta',     3471, 'wisata-budaya', 110.36708, -7.78278, 'approved', 'Jl. Jenderal Sudirman, Yogyakarta'),
  ('Candi Prambanan',     'candi-prambanan',     3404, 'wisata-budaya', 110.49150, -7.75200, 'approved', 'Jl. Raya Solo - Yogyakarta, Sleman'),
  ('Pantai Parangtritis', 'pantai-parangtritis', 3402, 'wisata-alam',   110.32940, -8.02560, 'approved', 'Parangtritis, Kretek, Bantul'),
  -- Belum disetujui: endpoint harus membalas 404 untuk destinasi ini
  ('Usulan Warga Sprint 5', 'usulan-warga-sprint-5', 3471, 'wisata-budaya', 110.36400, -7.79000, 'pending', NULL)
) AS v(name, slug, regency_id, cat_slug, lng, lat, status, address)
JOIN regencies r ON r.id = v.regency_id
JOIN categories c ON c.slug = v.cat_slug
ON CONFLICT (slug) DO NOTHING;

-- Penginapan. Baris terakhir sengaja TANPA koordinat: tidak boleh pernah muncul di hasil.
INSERT INTO accommodations (name, accommodation_type, address, latitude, longitude, description)
VALUES
  ('[DEMO] Homestay Malioboro',   'Homestay', 'Jl. Pasar Kembang, Yogyakarta',   -7.7915000, 110.3668000, 'Homestay keluarga dekat Malioboro.'),
  ('[DEMO] Hotel Tugu Plaza',     'Hotel',    'Jl. Margo Utomo, Yogyakarta',     -7.7835000, 110.3675000, 'Hotel di sebelah Tugu (semua kamar penuh pada data demo).'),
  ('[DEMO] Homestay Kotagede',    'Homestay', 'Jl. Kemasan, Kotagede',           -7.8290000, 110.3980000, 'Homestay di kawasan perak Kotagede.'),
  ('[DEMO] Villa Prambanan',      'Villa',    'Jl. Raya Prambanan, Sleman',      -7.7565000, 110.4930000, 'Villa dekat Candi Prambanan.'),
  ('[DEMO] Homestay Parangtritis','Homestay', 'Jl. Parangtritis, Bantul',        -8.0230000, 110.3320000, 'Homestay warga dekat pantai.'),
  ('[DEMO] Homestay Tanpa Koordinat', 'Homestay', 'Alamat belum dipetakan',      NULL,       NULL,        'Data lama tanpa titik peta.')
ON CONFLICT ON CONSTRAINT uq_accommodation_name_address DO NOTHING;

-- Kamar: (nama penginapan, tipe, kapasitas, total kamar, kamar tersedia, harga dasar)
INSERT INTO accommodation_rooms (accommodation_id, room_type, capacity, total_rooms, available_rooms, base_price)
SELECT a.accommodation_id, v.room_type, v.capacity, v.total_rooms, v.available_rooms, v.base_price
FROM (VALUES
  ('[DEMO] Homestay Malioboro',   'Kamar Standard', 2, 6, 4, 250000),
  ('[DEMO] Homestay Malioboro',   'Kamar Keluarga', 4, 2, 0, 400000),
  ('[DEMO] Hotel Tugu Plaza',     'Deluxe',         2, 10, 0, 650000),
  ('[DEMO] Homestay Kotagede',    'Kamar Standard', 2, 3, 3, 200000),
  ('[DEMO] Villa Prambanan',      'Villa 2 Kamar',  4, 4, 2, 900000),
  ('[DEMO] Homestay Parangtritis','Kamar Standard', 2, 5, 5, 175000),
  ('[DEMO] Homestay Parangtritis','Kamar Keluarga', 5, 2, 1, 350000)
) AS v(accommodation_name, room_type, capacity, total_rooms, available_rooms, base_price)
JOIN accommodations a ON a.name = v.accommodation_name
ON CONFLICT ON CONSTRAINT uq_accommodation_room_type DO NOTHING;

COMMIT;
