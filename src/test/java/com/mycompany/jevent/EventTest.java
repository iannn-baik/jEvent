package com.mycompany.jevent;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Pengujian Event dan subclass-nya: status, harga tampil, polimorfisme, dan setter. */
public class EventTest {

    /** Membuat event cosplay untuk bahan uji. */
    private Event buat(LocalDate tanggal, long harga) {
        return new CosplayEvent("Event Uji", tanggal, "10:00", "Metro", "Lokasi Uji", harga,
                "Panitia", "Deskripsi", null);
    }

    // ---------- status ----------

    @Test
    void eventKemarinSudahLewat() {
        // Arrange
        Event event = buat(LocalDate.now().minusDays(1), 0);

        // Act + Assert
        assertTrue(event.isSudahLewat());
        assertEquals("Selesai", event.getStatus());
    }

    @Test
    void eventBesokBelumLewat() {
        Event event = buat(LocalDate.now().plusDays(1), 0);

        assertFalse(event.isSudahLewat());
        assertEquals("Akan datang", event.getStatus());
    }

    @Test
    void eventHariIniBelumDianggapLewat() {
        // kasus batas: tanggal event = hari ini
        Event event = buat(LocalDate.now(), 0);

        assertFalse(event.isSudahLewat());
    }

    // ---------- harga ----------

    @Test
    void hargaNolDitampilkanGratis() {
        assertEquals("Gratis", buat(LocalDate.now(), 0).getHargaTampil());
    }

    @Test
    void hargaTampilMemakaiFormatRupiah() {
        assertEquals("Rp 25.000", buat(LocalDate.now(), 25000).getHargaTampil());
        assertEquals("Rp 1.500.000", buat(LocalDate.now(), 1500000).getHargaTampil());
    }

    @Test
    void hargaTerkecilBukanNolBukanGratis() {
        // kasus batas: 1 rupiah sudah dianggap berbayar
        assertEquals("Rp 1", buat(LocalDate.now(), 1).getHargaTampil());
    }

    // ---------- poster ----------

    @Test
    void posterNullDisimpanSebagaiTeksKosong() {
        assertEquals("", buat(LocalDate.now(), 0).getPoster());
    }

    @Test
    void setPosterNullMenjadiTeksKosong() {
        Event event = buat(LocalDate.now(), 0);
        event.setPoster("poster.png");

        event.setPoster(null);

        assertEquals("", event.getPoster());
    }

    // ---------- polimorfisme ----------

    @Test
    void setiapSubclassPunyaKategoriSendiri() {
        LocalDate t = LocalDate.now();
        assertEquals("Cosplay", new CosplayEvent("a", t, "10:00", "Metro", "l", 0, "p", "d", "").getKategori());
        assertEquals("Anime Gathering", new AnimeGathering("a", t, "10:00", "Metro", "l", 0, "p", "d", "").getKategori());
        assertEquals("Festival Jepang", new FestivalJepang("a", t, "10:00", "Metro", "l", 0, "p", "d", "").getKategori());
        assertEquals("Kompetisi Cosplay", new KompetisiCosplay("a", t, "10:00", "Metro", "l", 0, "p", "d", "").getKategori());
    }

    @Test
    void eventUmumMemakaiKategoriYangDiberikan() {
        Event event = new EventUmum("Workshop Jepang", "a", LocalDate.now(), "10:00", "Metro", "l", 0, "p", "d", "");

        assertEquals("Workshop Jepang", event.getKategori());
    }

    // ---------- getter, setter, toString ----------

    @Test
    void constructorMengisiSemuaAtribut() {
        LocalDate tanggal = LocalDate.of(2027, 1, 17);

        Event event = new FestivalJepang("Matsuri", tanggal, "09:00 - 21:00", "Bandar Lampung",
                "Universitas Lampung", 15000, "Panitia Matsuri", "Festival budaya", "poster.png");

        assertEquals("Matsuri", event.getNama());
        assertEquals(tanggal, event.getTanggal());
        assertEquals("09:00 - 21:00", event.getWaktu());
        assertEquals("Bandar Lampung", event.getKota());
        assertEquals("Universitas Lampung", event.getLokasi());
        assertEquals(15000L, event.getHargaTiket());
        assertEquals("Panitia Matsuri", event.getPenyelenggara());
        assertEquals("Festival budaya", event.getDeskripsi());
        assertEquals("poster.png", event.getPoster());
        assertEquals(0, event.getDilihat());
    }

    @Test
    void setterMengubahAtribut() {
        Event event = buat(LocalDate.now(), 0);

        event.setNama("Nama Baru");
        event.setTanggal(LocalDate.of(2030, 5, 5));
        event.setWaktu("08:00");
        event.setKota("Metro");
        event.setLokasi("Tempat Baru");
        event.setHargaTiket(5000);
        event.setPenyelenggara("Panitia Baru");
        event.setDeskripsi("Deskripsi Baru");
        event.setDilihat(7);

        assertEquals("Nama Baru", event.getNama());
        assertEquals(LocalDate.of(2030, 5, 5), event.getTanggal());
        assertEquals("08:00", event.getWaktu());
        assertEquals("Metro", event.getKota());
        assertEquals("Tempat Baru", event.getLokasi());
        assertEquals(5000L, event.getHargaTiket());
        assertEquals("Panitia Baru", event.getPenyelenggara());
        assertEquals("Deskripsi Baru", event.getDeskripsi());
        assertEquals(7, event.getDilihat());
    }

    @Test
    void toStringBerisiNamaDanTanggal() {
        Event event = new CosplayEvent("Matsuri", LocalDate.of(2027, 1, 17), "10:00", "Metro",
                "l", 0, "p", "d", "");

        assertEquals("Matsuri (2027-01-17)", event.toString());
    }
}
