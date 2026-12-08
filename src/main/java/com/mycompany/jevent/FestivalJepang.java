package com.mycompany.jevent;

import java.time.LocalDate;

/**
 * Festival budaya Jepang (matsuri).
 * INHERITANCE: "extends Event" artinya class ini mewarisi semua atribut dan method Event,
 * jadi tidak perlu menulis ulang. Yang berbeda hanya kategorinya.
 */
public class FestivalJepang extends Event {

    /** Constructor hanya meneruskan data ke class induk lewat super(...). */
    public FestivalJepang(String nama, LocalDate tanggal, String waktu, String kota, String lokasi,
                long hargaTiket, String penyelenggara, String deskripsi, String poster) {
        super(nama, tanggal, waktu, kota, lokasi, hargaTiket, penyelenggara, deskripsi, poster);
    }

    /** POLYMORPHISM: jawaban khusus untuk jenis event ini. */
    @Override
    public String getKategori() {
        return "Festival Jepang";
    }
}
