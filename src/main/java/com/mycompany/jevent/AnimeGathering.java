package com.mycompany.jevent;

import java.time.LocalDate;

/**
 * Event kumpul-kumpul penggemar anime.
 * INHERITANCE: "extends Event" artinya class ini mewarisi semua atribut dan method Event,
 * jadi tidak perlu menulis ulang. Yang berbeda hanya kategorinya.
 */
public class AnimeGathering extends Event {

    /** Constructor hanya meneruskan data ke class induk lewat super(...). */
    public AnimeGathering(String nama, LocalDate tanggal, String waktu, String kota, String lokasi,
                long hargaTiket, String penyelenggara, String deskripsi, String poster) {
        super(nama, tanggal, waktu, kota, lokasi, hargaTiket, penyelenggara, deskripsi, poster);
    }

    /** POLYMORPHISM: jawaban khusus untuk jenis event ini. */
    @Override
    public String getKategori() {
        return "Anime Gathering";
    }
}
