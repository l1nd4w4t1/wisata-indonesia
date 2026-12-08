# NusantaraGo — Wizard Tour Package Builder (Android)

Versi aplikasi Android dari prototipe web wizard NusantaraGo (SPK Squad 3).
Dibangun dengan Java + XML, satu Activity, gaya proyek Android Studio standar
(mengikuti setup proyek Pet Adoption Shelter: AGP 8.5.2, Gradle 9.5.0,
compileSdk/targetSdk 34, minSdk 24, Material 3).

## Isi aplikasi

- 8 langkah wizard: Jenis Trip → Destinasi → Durasi & Peserta → Budget →
  Penginapan → Transportasi → Layanan Tambahan → Ringkasan.
- Panel SPK selalu tampil: segmen terdeteksi (aturan R1–R4 dari data mining
  Sprint 3), estimasi per orang vs budget, dan status budget.
- Langkah 5: kategori "Homestay / Guesthouse" membuka panel Upgrade
  Homestay / Glamping — 18 properti contoh (2 homestay + 1 glamping per
  destinasi), harga per unit per malam dibagi peserta, penanda
  "Rekomendasi SPK", dan saran bundling sekali klik (Issue #23).
- Peringatan sistem: kombinasi cenderung Private Trip, estimasi melebihi
  budget, bundling pemandu→makan (76%), kendaraan rombongan, asuransi.
- Langkah 8: ringkasan + rincian biaya + jejak aturan (rule trace) +
  kotak "Keputusan & Rekomendasi SPK" (vonis + skor /100 dari 3 komponen
  berbobot: budget 40%, layanan–segmen 30%, konsistensi trip 30%).
- Tombol Salin Ringkasan (clipboard) dan Bagikan (share) di ringkasan.
  (Di versi web ada tombol Unduh file .txt; di Android diganti Bagikan.)

## Catatan

- Semua nama homestay/glamping, harga, dan rating adalah DATA CONTOH.
- Foto destinasi versi web tidak dibawa (file terlalu berat untuk APK);
  diganti blok inisial berwarna.
- Logika (segmen, estimasi, skor SPK) sama persis dengan versi web yang
  sudah diuji; proyek ini dicek statis (referensi layout/resource valid),
  tetapi belum di-compile di mesin pembuat — silakan build di Android Studio.
