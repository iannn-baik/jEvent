package com.mycompany.jevent;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Event = "cetakan" (class induk) untuk semua jenis event jejepangan.
 *
 * Prinsip yang dipakai di class ini:
 *  - ABSTRACTION   : class dibuat abstract, jadi tidak boleh langsung dibuat dengan new Event(...).
 *                    Yang dibuat adalah anak-anaknya (CosplayEvent, AnimeGathering, dst).
 *  - ENCAPSULATION : semua atribut private; class lain hanya bisa memakai getter/setter.
 *  - POLYMORPHISM  : getKategori() abstract, tiap anak mengisi jawabannya sendiri.
 */
public abstract class Event {

    // ----- data event (private = tidak bisa diubah sembarangan dari luar class) -----
    private String nama;
    private LocalDate tanggal;
    private String waktu;          // contoh: "10:00 - 18:00"
    private String kota;           // kabupaten/kota di Lampung (dipakai untuk filter lokasi)
    private String lokasi;         // nama tempat / alamat
    private long hargaTiket;       // 0 = gratis
    private String penyelenggara;
    private String deskripsi;
    private String poster;         // path file gambar (boleh kosong)
    private int dilihat;           // berapa kali detailnya dibuka, dipakai untuk "Event Populer"

    /** Constructor: mengisi semua data saat object event dibuat. */
    public Event(String nama, LocalDate tanggal, String waktu, String kota, String lokasi,
                 long hargaTiket, String penyelenggara, String deskripsi, String poster) {
        this.nama = nama;
        this.tanggal = tanggal;
        this.waktu = waktu;
        this.kota = kota;
        this.lokasi = lokasi;
        this.hargaTiket = hargaTiket;
        this.penyelenggara = penyelenggara;
        this.deskripsi = deskripsi;
        this.poster = poster == null ? "" : poster; // poster kosong disimpan sebagai ""
    }

    /** POLYMORPHISM: method tanpa isi, wajib di-override oleh setiap subclass. */
    public abstract String getKategori();

    // ----- getter & setter (jalan resmi untuk membaca/mengubah atribut private) -----
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public String getWaktu() { return waktu; }
    public void setWaktu(String waktu) { this.waktu = waktu; }

    public String getKota() { return kota; }
    public void setKota(String kota) { this.kota = kota; }

    public String getLokasi() { return lokasi; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }

    public long getHargaTiket() { return hargaTiket; }
    public void setHargaTiket(long hargaTiket) { this.hargaTiket = hargaTiket; }

    public String getPenyelenggara() { return penyelenggara; }
    public void setPenyelenggara(String penyelenggara) { this.penyelenggara = penyelenggara; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getPoster() { return poster; }
    public void setPoster(String poster) { this.poster = poster == null ? "" : poster; }

    public int getDilihat() { return dilihat; }
    public void setDilihat(int dilihat) { this.dilihat = dilihat; }

    // ----- method turunan: dihitung dari data di atas -----

    /** @return true kalau tanggal event sudah lewat dari hari ini */
    public boolean isSudahLewat() {
        return tanggal.isBefore(LocalDate.now());
    }

    /** @return "Selesai" atau "Akan datang" */
    public String getStatus() {
        return isSudahLewat() ? "Selesai" : "Akan datang";
    }

    /** @return teks harga untuk ditampilkan, misalnya "Gratis" atau "Rp 25.000" */
    public String getHargaTampil() {
        if (hargaTiket == 0) {
            return "Gratis";
        }
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,d", hargaTiket);
    }

    /** Dipakai ComboBox untuk menampilkan event sebagai teks, misalnya "Matsuri Lampung (2027-01-17)". */
    @Override
    public String toString() {
        return nama + " (" + tanggal + ")";
    }
}
