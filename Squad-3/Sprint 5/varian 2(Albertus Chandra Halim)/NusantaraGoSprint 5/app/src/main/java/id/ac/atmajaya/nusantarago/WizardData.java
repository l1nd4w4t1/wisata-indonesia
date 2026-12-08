package id.ac.atmajaya.nusantarago;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data statis wizard NusantaraGo — sama persis dengan versi web
 * (destinasi, penginapan, transportasi, layanan, homestay/glamping).
 * Semua harga adalah data contoh untuk demo kelas.
 */
public class WizardData {

    public static class TripType {
        public final String id, name, desc, points;
        public TripType(String id, String name, String desc, String points) {
            this.id = id; this.name = name; this.desc = desc; this.points = points;
        }
    }

    public static class Destination {
        public final String id, name, area, desc;
        public final long base;
        public Destination(String id, String name, String area, long base, String desc) {
            this.id = id; this.name = name; this.area = area; this.base = base; this.desc = desc;
        }
    }

    /** Pilihan berharga per orang (hotel & transportasi). */
    public static class Option {
        public final String id, name, desc;
        public final long price;
        public final boolean priv;
        public Option(String id, String name, long price, String desc, boolean priv) {
            this.id = id; this.name = name; this.price = price; this.desc = desc; this.priv = priv;
        }
    }

    public static class Service {
        public final String id, name, desc, per;
        public final long price;
        public Service(String id, String name, long price, String per, String desc) {
            this.id = id; this.name = name; this.price = price; this.per = per; this.desc = desc;
        }
    }

    /** Homestay / glamping mitra — harga per unit per malam. type: "homestay" | "glamping". */
    public static class Stay {
        public final String id, dest, type, name, host, rating, desc;
        public final long price;
        public final int cap;
        public Stay(String id, String dest, String type, String name, String host,
                    long price, int cap, String rating, String desc) {
            this.id = id; this.dest = dest; this.type = type; this.name = name; this.host = host;
            this.price = price; this.cap = cap; this.rating = rating; this.desc = desc;
        }
    }

    public static final List<TripType> TRIP_TYPES = Arrays.asList(
            new TripType("open", "Open Trip",
                    "Digabung dengan peserta lain di luar grupmu. Jadwal & kuota tetap dari penyelenggara, biaya transportasi dibagi ramai-ramai.",
                    "Mulai 1 orang bisa daftar · Harga per orang paling ringan"),
            new TripType("private", "Private Trip",
                    "Satu kendaraan, satu pemandu, khusus grupmu saja. Tanggal, ritme, dan fasilitas bebas diatur sesuai budget.",
                    "Minimal 2 orang ideal · Fleksibel untuk keluarga & rombongan")
    );

    public static final List<Destination> DESTINATIONS = Arrays.asList(
            new Destination("bali", "Bali", "Bali", 350000,
                    "Pura, pantai selatan, Ubud & budaya — destinasi paling lengkap untuk semua segmen."),
            new Destination("yogya", "Yogyakarta", "DI Yogyakarta & Magelang", 250000,
                    "Borobudur, Prambanan, Malioboro & wisata budaya Jawa — favorit segmen Hemat & Menengah."),
            new Destination("bromo", "Bromo — Malang", "Jawa Timur", 275000,
                    "Sunrise Bromo, lautan pasir, dan city tour Malang. Klasik untuk Open Trip."),
            new Destination("labuan", "Labuan Bajo", "Nusa Tenggara Timur", 650000,
                    "Pulau Padar, Komodo & sailing trip phinisi — destinasi unggulan segmen Premium."),
            new Destination("lombok", "Lombok & Gili", "Nusa Tenggara Barat", 300000,
                    "Gili Trawangan, Senggigi & kaki Rinjani — pantai jernih dengan harga lebih bersahabat dari Bali."),
            new Destination("bandung", "Bandung", "Jawa Barat", 200000,
                    "Kawah Putih, Lembang & wisata kuliner — pilihan trip singkat dari Jakarta.")
    );

    public static final List<Option> HOTELS = Arrays.asList(
            new Option("hostel", "Hostel / Dormitory", 75000, "Kamar bersama, cocok backpacker.", false),
            new Option("homestay", "Homestay / Guesthouse", 150000, "Rumah warga / guesthouse lokal, sarapan sederhana.", false),
            new Option("b3", "Hotel Bintang 3", 300000, "AC, sarapan, lokasi strategis di pusat kota.", false),
            new Option("b4", "Hotel Bintang 4", 550000, "Kolam renang, sarapan lengkap, kamar lebih luas.", true),
            new Option("b5", "Hotel Bintang 5", 950000, "Fasilitas premium, spa & layanan 24 jam.", true),
            new Option("villa", "Villa Privat", 800000, "Satu villa utuh untuk grupmu, kolam privat.", true),
            new Option("resort", "Resort Tepi Pantai / Alam", 1100000, "Akses langsung ke pantai / alam, aktivitas in-house.", true)
    );

    public static final List<Option> TRANSPORTS = Arrays.asList(
            new Option("motor", "Motor Sewa", 75000, "Per orang satu motor, paling fleksibel untuk 1–2 orang.", false),
            new Option("kereta", "Kereta Api + Lokal", 180000, "Antar kota dengan kereta, sambung transport lokal.", false),
            new Option("mobil", "Mobil + Sopir", 150000, "Biaya dibagi isi mobil (4–5 orang).", false),
            new Option("elf", "Elf / Minibus", 120000, "Untuk 8–15 orang, standar rombongan.", false),
            new Option("bus", "Bus Pariwisata", 100000, "Untuk rombongan besar 20 orang ke atas.", true),
            new Option("pesawat", "Pesawat (antar kota)", 400000, "Amortisasi tiket pesawat dibagi per hari trip.", true)
    );

    public static final List<Service> SERVICES = Arrays.asList(
            new Service("guide", "Pemandu Wisata", 85000, "hari", "Pemandu lokal berlisensi menemani selama trip."),
            new Service("meal", "Paket Makan", 120000, "hari", "3x makan per hari di rumah makan pilihan."),
            new Service("ticket", "Tiket Objek Wisata", 90000, "hari", "Tiket masuk destinasi utama sesuai itinerary."),
            new Service("doc", "Dokumentasi Foto/Video", 60000, "hari", "Fotografer + file edit siap unggah."),
            new Service("activity", "Aktivitas Tambahan", 100000, "hari", "Snorkeling, ATV, rafting, dsb. sesuai destinasi."),
            new Service("insurance", "Asuransi Perjalanan", 45000, "trip", "Sekali bayar per trip, perlindungan medis & keterlambatan.")
    );

    public static final List<Stay> STAYS = Arrays.asList(
            new Stay("hs-bali-1", "bali", "homestay", "Omah Kayu Ubud", "Keluarga Made Wirawan", 320000, 4, "4,9",
                    "Rumah kayu di tengah sawah Ubud, sarapan rumahan, dapur bersama, antar-jemput lokal."),
            new Stay("hs-bali-2", "bali", "homestay", "Pondok Sari Sanur", "Ibu Ayu Lestari", 260000, 3, "4,7",
                    "Dekat Pantai Sanur, taman tropis, sarapan, sewa sepeda termasuk."),
            new Stay("gl-bali-1", "bali", "glamping", "Glamping Lakeside Buyan", "Keluarga Putu Astawa", 550000, 2, "4,9",
                    "Tenda safari tepi Danau Buyan, kasur premium, kamar mandi dalam, sarapan termasuk."),
            new Stay("hs-yogya-1", "yogya", "homestay", "Omah Prawirotaman", "Pak Bambang Sutrisno", 175000, 4, "4,8",
                    "Kawasan Prawirotaman, sarapan jawa, halaman luas, dekat Malioboro."),
            new Stay("hs-yogya-2", "yogya", "homestay", "Ndalem Kotagede", "Keluarga Hj. Ratna", 150000, 5, "4,7",
                    "Rumah joglo di Kotagede, pengalaman membatik bareng tuan rumah."),
            new Stay("gl-yogya-1", "yogya", "glamping", "Glamping Menoreh", "Pak Agus Widarto", 400000, 2, "4,8",
                    "Tenda mewah di perbukitan Menoreh, dek privat, sarapan, api unggun malam hari."),
            new Stay("hs-bromo-1", "bromo", "homestay", "Omah Cemoro Lawang", "Pak Slamet Riyadi", 225000, 4, "4,8",
                    "Selangkah ke gerbang Bromo, sarapan dini hari sebelum sunrise, selimut tebal."),
            new Stay("hs-bromo-2", "bromo", "homestay", "Pondok Tengger Sukapura", "Keluarga Suku Tengger", 200000, 6, "4,6",
                    "Rumah warga Tengger, cocok rombongan, dapur bersama dan perapian."),
            new Stay("gl-bromo-1", "bromo", "glamping", "Glamping Tengger View", "Keluarga Pak Winarno", 450000, 2, "4,8",
                    "Tenda glamping menghadap kaldera, pemanas ruangan, sarapan dini hari sebelum sunrise."),
            new Stay("hs-labuan-1", "labuan", "homestay", "Rumah Pesisir Melo", "Ibu Maria Goreti", 380000, 4, "4,7",
                    "Di desa Melo, pemandangan laut, makan malam ikan bakar dari tuan rumah."),
            new Stay("hs-labuan-2", "labuan", "homestay", "Pondok Wae Cicu", "Pak Fransiskus Jeman", 340000, 5, "4,6",
                    "Dekat pantai Wae Cicu, sarapan, bisa bantu atur sewa kapal ke pulau."),
            new Stay("gl-labuan-1", "labuan", "glamping", "Glamping Melo Beach", "Ibu Maria Goreti", 650000, 2, "4,9",
                    "Tenda premium tepi pantai Melo, dek pandang sunset, makan malam seafood tersedia."),
            new Stay("hs-lombok-1", "lombok", "homestay", "Bale Sasak Senggigi", "Keluarga Lalu Wirawan", 240000, 4, "4,8",
                    "Rumah adat Sasak dekat Senggigi, sarapan, antar ke pelabuhan Bangsal."),
            new Stay("hs-lombok-2", "lombok", "homestay", "Omah Gili Trawangan", "Ibu Baiq Nurhayati", 290000, 3, "4,7",
                    "Di dalam pulau Gili Trawangan, sepeda termasuk, jauh dari keramaian bar."),
            new Stay("gl-lombok-1", "lombok", "glamping", "Glamping Sembalun", "Keluarga Haji Lalu Mahrup", 500000, 2, "4,8",
                    "Tenda mewah di kaki Rinjani, udara sejuk, sarapan, pemandu trekking ringan."),
            new Stay("hs-bandung-1", "bandung", "homestay", "Imah Lembang", "Keluarga Asep Saepudin", 210000, 5, "4,8",
                    "Udara sejuk Lembang, kebun stroberi petik sendiri, sarapan sunda."),
            new Stay("hs-bandung-2", "bandung", "homestay", "Rumah Kayu Ciwidey", "Ibu Euis Komariah", 185000, 4, "4,6",
                    "Dekat Kawah Putih, perapian, cocok untuk keluarga dan grup kecil."),
            new Stay("gl-bandung-1", "bandung", "glamping", "Glamping Situ Patenggang", "Keluarga Dedi Supriadi", 375000, 2, "4,8",
                    "Tenda tepi danau Patenggang, perahu dayung, sarapan, cocok pasangan dan keluarga kecil.")
    );

    public static final Map<String, String> SEGMENT_DESC = new HashMap<>();
    public static final Map<String, List<String>> AUTO_BUNDLE = new HashMap<>();
    static {
        SEGMENT_DESC.put("Rombongan", "Grup besar — efisiensi kendaraan besar & paket layanan lengkap paling terasa di segmen ini.");
        SEGMENT_DESC.put("Premium", "Budget longgar & durasi panjang — pengalaman eksklusif jadi prioritas.");
        SEGMENT_DESC.put("Hemat", "Budget ketat — fokus ke destinasi & tiket, layanan seperlunya.");
        SEGMENT_DESC.put("Menengah", "Seimbang antara harga & kenyamanan — segmen terbesar di data.");
        AUTO_BUNDLE.put("Rombongan", Arrays.asList("guide", "meal", "ticket", "doc", "insurance"));
        AUTO_BUNDLE.put("Premium", Arrays.asList("guide", "meal", "ticket", "activity", "insurance"));
        AUTO_BUNDLE.put("Menengah", Arrays.asList("meal", "ticket"));
        AUTO_BUNDLE.put("Hemat", new ArrayList<>());
    }

    public static Destination findDest(String id) {
        if (id == null) return null;
        for (Destination d : DESTINATIONS) if (d.id.equals(id)) return d;
        return null;
    }

    public static Option findHotel(String id) {
        if (id == null) return null;
        for (Option o : HOTELS) if (o.id.equals(id)) return o;
        return null;
    }

    public static Option findTransport(String id) {
        if (id == null) return null;
        for (Option o : TRANSPORTS) if (o.id.equals(id)) return o;
        return null;
    }

    public static Service findService(String id) {
        if (id == null) return null;
        for (Service s : SERVICES) if (s.id.equals(id)) return s;
        return null;
    }

    public static Stay findStay(String id) {
        if (id == null) return null;
        for (Stay s : STAYS) if (s.id.equals(id)) return s;
        return null;
    }

    public static List<Stay> staysFor(String destId) {
        List<Stay> out = new ArrayList<>();
        if (destId == null) return out;
        for (Stay s : STAYS) if (s.dest.equals(destId)) out.add(s);
        return out;
    }
}
