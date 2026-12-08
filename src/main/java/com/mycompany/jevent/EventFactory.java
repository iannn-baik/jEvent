package com.mycompany.jevent;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pabrik event (FACTORY PATTERN): menerima nama kategori, lalu membuat object subclass Event
 * yang tepat. Dengan begini class lain (misalnya form admin) tidak perlu tahu ada berapa
 * subclass; cukup memanggil EventFactory.buat(...).
 *
 * Isi class ini static semua dan constructor-nya private, jadi tidak perlu (dan tidak bisa) di-new.
 */
public final class EventFactory {

    /** Kategori bawaan aplikasi. */
    public static final List<String> KATEGORI_BAWAAN =
            List.of("Cosplay", "Anime Gathering", "Festival Jepang", "Kompetisi Cosplay");

    /** Kabupaten/kota di Provinsi Lampung (dipakai untuk pilihan lokasi dan filter). */
    public static final List<String> DAFTAR_KOTA = List.of(
            "Bandar Lampung", "Metro", "Lampung Selatan", "Lampung Tengah", "Lampung Utara",
            "Lampung Barat", "Lampung Timur", "Way Kanan", "Tulang Bawang", "Tanggamus",
            "Pesawaran", "Pringsewu", "Mesuji", "Tulang Bawang Barat", "Pesisir Barat");

    // Batas jam & menit yang valid (konstanta bernama, bukan angka "ajaib" di tengah kode)
    private static final int JAM_MAKSIMAL = 23;
    private static final int MENIT_MAKSIMAL = 59;

    /**
     * Pola jam: "10:00" atau "10.00", boleh berbentuk rentang "10:00 - 17:00".
     * Grup 1,2 = jam & menit mulai; grup 3,4 = jam & menit selesai (opsional).
     */
    private static final Pattern POLA_WAKTU =
            Pattern.compile("^(\\d{1,2})[:.](\\d{2})(?:\\s*-\\s*(\\d{1,2})[:.](\\d{2}))?$");

    private EventFactory() { }

    /**
     * Membuat event sesuai kategorinya.
     *
     * @return CosplayEvent / AnimeGathering / FestivalJepang / KompetisiCosplay,
     *         atau EventUmum untuk kategori buatan admin
     */
    public static Event buat(String kategori, String nama, LocalDate tanggal, String waktu,
                             String kota, String lokasi, long harga, String penyelenggara,
                             String deskripsi, String poster) {
        switch (kategori) {
            case "Cosplay":
                return new CosplayEvent(nama, tanggal, waktu, kota, lokasi, harga, penyelenggara, deskripsi, poster);
            case "Anime Gathering":
                return new AnimeGathering(nama, tanggal, waktu, kota, lokasi, harga, penyelenggara, deskripsi, poster);
            case "Festival Jepang":
                return new FestivalJepang(nama, tanggal, waktu, kota, lokasi, harga, penyelenggara, deskripsi, poster);
            case "Kompetisi Cosplay":
                return new KompetisiCosplay(nama, tanggal, waktu, kota, lokasi, harga, penyelenggara, deskripsi, poster);
            default: // kategori buatan admin
                return new EventUmum(kategori, nama, tanggal, waktu, kota, lokasi, harga, penyelenggara, deskripsi, poster);
        }
    }

    /**
     * Merapikan input waktu, misalnya "10.00-17.00" menjadi "10:00 - 17:00".
     *
     * @param input teks yang diketik admin
     * @return waktu yang sudah rapi, atau null kalau formatnya tidak valid
     */
    public static String normalisasiWaktu(String input) {
        Matcher m = POLA_WAKTU.matcher(input.trim());
        if (!m.matches()) {
            return null;
        }
        String mulai = formatJam(m.group(1), m.group(2));
        if (mulai == null) {
            return null;
        }
        if (m.group(3) == null) { // hanya ada jam mulai
            return mulai;
        }
        String selesai = formatJam(m.group(3), m.group(4));
        if (selesai == null) {
            return null;
        }
        return mulai + " - " + selesai;
    }

    /** Mengecek jam & menit lalu memformatnya jadi "HH:mm". Mengembalikan null kalau di luar batas. */
    private static String formatJam(String jamText, String menitText) {
        int jam = Integer.parseInt(jamText);
        int menit = Integer.parseInt(menitText);
        if (jam > JAM_MAKSIMAL || menit > MENIT_MAKSIMAL) {
            return null;
        }
        return String.format("%02d:%02d", jam, menit);
    }
}
