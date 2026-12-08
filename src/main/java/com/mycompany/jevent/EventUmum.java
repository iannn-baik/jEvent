package com.mycompany.jevent;

import java.time.LocalDate;

/**
 * Event dengan kategori buatan admin (di luar 4 kategori bawaan).
 * INHERITANCE: tetap anak dari Event, tapi nama kategorinya disimpan sebagai atribut
 * karena bisa berbeda-beda (misalnya "Workshop Jepang").
 */
public class EventUmum extends Event {
    private final String kategori;

    public EventUmum(String kategori, String nama, LocalDate tanggal, String waktu, String kota,
                     String lokasi, long hargaTiket, String penyelenggara, String deskripsi,
                     String poster) {
        super(nama, tanggal, waktu, kota, lokasi, hargaTiket, penyelenggara, deskripsi, poster);
        this.kategori = kategori;
    }

    /** POLYMORPHISM: mengembalikan kategori yang disimpan, bukan teks tetap. */
    @Override
    public String getKategori() {
        return kategori;
    }
}
