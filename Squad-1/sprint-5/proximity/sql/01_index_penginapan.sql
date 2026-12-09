-- Sprint 5 · Squad 1 · Indeks spasial untuk tabel accommodations (milik Squad 4)
--
-- Prasyarat: PostGIS aktif dan tabel accommodations sudah dibuat
--            (jalankan dulu "Squad 4/Sprint 1/akomodasi & transportasi.sql").
--
-- Tabel accommodations menyimpan koordinat sebagai dua kolom angka (latitude, longitude).
-- Indeks di bawah dibuat pada ekspresi titik geography yang SAMA PERSIS dengan yang dipakai
-- query (src/proximity/geo-sql.js), supaya ST_DWithin memakai indeks dan tidak memeriksa semua baris.
--
-- Perintah ini hanya MENAMBAH indeks (tidak mengubah kolom atau data) dan aman dijalankan berulang kali.
--
-- Jalankan:  psql "<DATABASE_URL>" -f sql/01_index_penginapan.sql

CREATE INDEX IF NOT EXISTS idx_accommodations_geog_gist
  ON accommodations
  USING gist ((ST_SetSRID(ST_MakePoint(longitude::float8, latitude::float8), 4326)::geography))
  WHERE latitude IS NOT NULL AND longitude IS NOT NULL;
