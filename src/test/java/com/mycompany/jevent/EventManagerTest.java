package com.mycompany.jevent;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pengujian EventManager (pengelola data event, kategori, dan peserta).
 *
 * "user.home" diarahkan ke folder sementara sehingga data asli pengguna (~/.jevent) tidak tersentuh.
 */
public class EventManagerTest {
    private String homeAsli;
    private EventManager manager;

    @BeforeEach
    void siapkan() throws IOException {
        // Arrange: folder home sementara, lalu kosongkan data contoh supaya hitungan pasti
        homeAsli = System.getProperty("user.home");
        System.setProperty("user.home", Files.createTempDirectory("jevent-home").toString());
        manager = new EventManager();
        manager.getDaftarEvent().clear();
        manager.getDaftarPeserta().clear();
    }

    @AfterEach
    void pulihkan() {
        System.setProperty("user.home", homeAsli);
    }

    private Event buat(String nama, LocalDate tanggal) {
        return new CosplayEvent(nama, tanggal, "10:00", "Metro", "Lokasi", 0, "Panitia", "Deskripsi", "");
    }

    private Event buatDiKota(String nama, String kota, LocalDate tanggal) {
        return new CosplayEvent(nama, tanggal, "10:00", kota, "Lokasi", 0, "Panitia", "Deskripsi", "");
    }

    private Peserta peserta(Event e, String email) {
        return new Peserta(e.getNama(), e.getTanggal(), "Budi", email, "081234567890", LocalDate.now());
    }

    // ---------- pembuatan & penyimpanan ----------

    @Test
    void tanpaFileDataMemakaiDataContoh() throws IOException {
        // Arrange: home yang benar-benar kosong (belum ada folder .jevent)
        System.setProperty("user.home", Files.createTempDirectory("jevent-kosong").toString());

        // Act
        EventManager baru = new EventManager();

        // Assert
        assertEquals(4, baru.getDaftarEvent().size());
        assertEquals(4, baru.getDaftarKategori().size());
        assertEquals(0, baru.getDaftarPeserta().size());
    }

    @Test
    void dataTersimpanDanTerbacaLagiOlehManagerBaru() {
        // Arrange
        Event event = buat("Matsuri", LocalDate.now().plusDays(5));
        manager.tambahEvent(event);
        manager.daftarkan(event, peserta(event, "budi@mail.com"));
        manager.catatDilihat(event);

        // Act: manager baru membaca dari folder yang sama
        EventManager dimuatUlang = new EventManager();

        // Assert
        assertEquals(1, dimuatUlang.getDaftarEvent().size());
        assertEquals("Matsuri", dimuatUlang.getDaftarEvent().get(0).getNama());
        assertEquals(1, dimuatUlang.getDaftarEvent().get(0).getDilihat());
        assertEquals(1, dimuatUlang.getDaftarPeserta().size());
    }

    // ---------- event ----------

    @Test
    void tambahEventMenambahkanKeDaftar() {
        manager.tambahEvent(buat("A", LocalDate.now().plusDays(1)));

        assertEquals(1, manager.getDaftarEvent().size());
    }

    @Test
    void ubahEventMenggantiPadaPosisiYangSamaDanMenjagaDilihat() {
        // Arrange
        Event pertama = buat("Pertama", LocalDate.now().plusDays(1));
        Event lama = buat("Lama", LocalDate.now().plusDays(2));
        manager.tambahEvent(pertama);
        manager.tambahEvent(lama);
        lama.setDilihat(5);
        Event baru = buat("Baru", LocalDate.now().plusDays(3));

        // Act
        manager.ubahEvent(lama, baru);

        // Assert
        assertEquals(2, manager.getDaftarEvent().size());
        assertEquals("Baru", manager.getDaftarEvent().get(1).getNama());
        assertEquals(5, baru.getDilihat());
    }

    @Test
    void ubahEventYangTidakAdaTidakMengubahApaPun() {
        manager.tambahEvent(buat("A", LocalDate.now().plusDays(1)));

        manager.ubahEvent(buat("Tidak Ada", LocalDate.now()), buat("Baru", LocalDate.now()));

        assertEquals(1, manager.getDaftarEvent().size());
        assertEquals("A", manager.getDaftarEvent().get(0).getNama());
    }

    @Test
    void ubahEventMemindahkanPesertaKeEventBaru() {
        Event lama = buat("Nama Lama", LocalDate.now().plusDays(5));
        manager.tambahEvent(lama);
        manager.daftarkan(lama, peserta(lama, "budi@mail.com"));
        Event baru = buat("Nama Baru", LocalDate.now().plusDays(5));

        manager.ubahEvent(lama, baru);

        assertEquals(1, manager.jumlahPeserta(baru));
        assertEquals(0, manager.jumlahPeserta(lama));
    }

    @Test
    void hapusEventIkutMenghapusPesertanya() {
        Event event = buat("Matsuri", LocalDate.now().plusDays(5));
        Event lain = buat("Lain", LocalDate.now().plusDays(6));
        manager.tambahEvent(event);
        manager.tambahEvent(lain);
        manager.daftarkan(event, peserta(event, "budi@mail.com"));
        manager.daftarkan(lain, peserta(lain, "budi@mail.com"));

        manager.hapusEvent(event);

        assertEquals(1, manager.getDaftarEvent().size());
        assertEquals(1, manager.getDaftarPeserta().size()); // peserta event lain tetap ada
    }

    @Test
    void sudahAdaMengabaikanHurufBesarKecilDanEventYangSedangDiedit() {
        LocalDate tanggal = LocalDate.now().plusDays(5);
        Event event = buat("Matsuri", tanggal);
        manager.tambahEvent(event);

        assertTrue(manager.sudahAda("MATSURI", tanggal, null));
        assertFalse(manager.sudahAda("Matsuri", tanggal, event));            // dirinya sendiri diabaikan
        assertFalse(manager.sudahAda("Matsuri", tanggal.plusDays(1), null)); // tanggal beda
        assertFalse(manager.sudahAda("Lain", tanggal, null));                // nama beda
    }

    @Test
    void catatDilihatMenambahSatuSetiapKali() {
        Event event = buat("A", LocalDate.now().plusDays(1));
        manager.tambahEvent(event);

        manager.catatDilihat(event);
        manager.catatDilihat(event);

        assertEquals(2, event.getDilihat());
    }

    // ---------- query untuk tampilan ----------

    @Test
    void getMendatangUrutTanggalMenghormatiBatasDanMembuangYangLewat() {
        manager.tambahEvent(buat("Lewat", LocalDate.now().minusDays(3)));
        manager.tambahEvent(buat("Jauh", LocalDate.now().plusDays(30)));
        manager.tambahEvent(buat("Dekat", LocalDate.now().plusDays(2)));

        List<Event> satu = manager.getMendatang(1);

        assertEquals(1, satu.size());
        assertEquals("Dekat", satu.get(0).getNama());
        assertEquals(2, manager.getMendatang(10).size()); // event yang sudah lewat tidak ikut
    }

    @Test
    void getMendatangBatasNolMengembalikanDaftarKosong() {
        manager.tambahEvent(buat("A", LocalDate.now().plusDays(1)));

        assertTrue(manager.getMendatang(0).isEmpty());
    }

    @Test
    void getPopulerUrutDariYangPalingSeringDilihat() {
        Event sepi = buat("Sepi", LocalDate.now().plusDays(1));
        Event ramai = buat("Ramai", LocalDate.now().plusDays(2));
        manager.tambahEvent(sepi);
        manager.tambahEvent(ramai);
        manager.catatDilihat(ramai);
        manager.catatDilihat(ramai);
        manager.catatDilihat(sepi);

        List<Event> hasil = manager.getPopuler(2);

        assertEquals("Ramai", hasil.get(0).getNama());
        assertEquals("Sepi", hasil.get(1).getNama());
    }

    @Test
    void getPopulerDenganDilihatSamaMendahulukanTanggalTerdekat() {
        manager.tambahEvent(buat("Jauh", LocalDate.now().plusDays(9)));
        manager.tambahEvent(buat("Dekat", LocalDate.now().plusDays(1)));

        assertEquals("Dekat", manager.getPopuler(2).get(0).getNama());
    }

    @Test
    void getTerbaruMengambilDariYangPalingAkhirDitambahkan() {
        manager.tambahEvent(buat("Pertama", LocalDate.now().plusDays(1)));
        manager.tambahEvent(buat("Kedua", LocalDate.now().plusDays(2)));
        manager.tambahEvent(buat("Ketiga", LocalDate.now().plusDays(3)));

        List<Event> hasil = manager.getTerbaru(2);

        assertEquals(2, hasil.size());
        assertEquals("Ketiga", hasil.get(0).getNama());
        assertEquals("Kedua", hasil.get(1).getNama());
    }

    @Test
    void getTerbaruBatasLebihBesarDariJumlahEventMengembalikanSemua() {
        manager.tambahEvent(buat("Satu-satunya", LocalDate.now().plusDays(1)));

        assertEquals(1, manager.getTerbaru(10).size());
    }

    @Test
    void getPadaTanggalHanyaMengembalikanEventHariItu() {
        LocalDate tanggal = LocalDate.now().plusDays(4);
        manager.tambahEvent(buat("Hari Itu A", tanggal));
        manager.tambahEvent(buat("Hari Itu B", tanggal));
        manager.tambahEvent(buat("Hari Lain", tanggal.plusDays(1)));

        assertEquals(2, manager.getPadaTanggal(tanggal).size());
        assertTrue(manager.getPadaTanggal(tanggal.minusDays(10)).isEmpty());
    }

    // ---------- statistik ----------

    @Test
    void hitungPerKategoriMenyertakanKategoriYangBelumPunyaEvent() {
        manager.tambahEvent(buat("A", LocalDate.now().plusDays(1)));
        manager.tambahEvent(buat("B", LocalDate.now().plusDays(2)));

        Map<String, Long> hasil = manager.hitungPerKategori();

        assertEquals(2L, (long) hasil.get("Cosplay"));
        assertEquals(0L, (long) hasil.get("Anime Gathering"));
    }

    @Test
    void hitungPerKotaDiurutkanAbjad() {
        manager.tambahEvent(buatDiKota("A", "Metro", LocalDate.now().plusDays(1)));
        manager.tambahEvent(buatDiKota("B", "Bandar Lampung", LocalDate.now().plusDays(2)));
        manager.tambahEvent(buatDiKota("C", "Metro", LocalDate.now().plusDays(3)));

        Map<String, Long> hasil = manager.hitungPerKota();

        assertEquals(List.of("Bandar Lampung", "Metro"), new ArrayList<>(hasil.keySet()));
        assertEquals(2L, (long) hasil.get("Metro"));
    }

    // ---------- kategori ----------

    @Test
    void tambahKategoriBaruBerhasil() {
        int awal = manager.getDaftarKategori().size();

        assertTrue(manager.tambahKategori("  Workshop Jepang  "));

        assertEquals(awal + 1, manager.getDaftarKategori().size());
        assertTrue(manager.getDaftarKategori().contains("Workshop Jepang")); // spasi dipangkas
    }

    @Test
    void tambahKategoriKosongAtauDuplikatDitolak() {
        int awal = manager.getDaftarKategori().size();

        assertFalse(manager.tambahKategori(""));
        assertFalse(manager.tambahKategori("   "));
        assertFalse(manager.tambahKategori("cosplay"));  // huruf besar/kecil dianggap sama
        assertEquals(awal, manager.getDaftarKategori().size());
    }

    @Test
    void kategoriDipakaiHanyaTrueKalauAdaEventYangMemakainya() {
        manager.tambahEvent(buat("A", LocalDate.now().plusDays(1)));

        assertTrue(manager.kategoriDipakai("Cosplay"));
        assertFalse(manager.kategoriDipakai("Anime Gathering"));
    }

    @Test
    void hapusKategoriMenghilangkanDariDaftar() {
        manager.hapusKategori("Anime Gathering");

        assertFalse(manager.getDaftarKategori().contains("Anime Gathering"));
    }

    // ---------- peserta ----------

    @Test
    void daftarkanPesertaBerhasilLaluEmailGandaDitolak() {
        Event event = buat("Matsuri", LocalDate.now().plusDays(5));
        manager.tambahEvent(event);

        assertTrue(manager.daftarkan(event, peserta(event, "budi@mail.com")));
        assertFalse(manager.daftarkan(event, peserta(event, "BUDI@mail.com"))); // huruf besar dianggap sama
        assertEquals(1, manager.jumlahPeserta(event));
    }

    @Test
    void emailYangSamaBolehDaftarDiEventLain() {
        Event a = buat("Event A", LocalDate.now().plusDays(5));
        Event b = buat("Event B", LocalDate.now().plusDays(6));
        manager.tambahEvent(a);
        manager.tambahEvent(b);

        assertTrue(manager.daftarkan(a, peserta(a, "budi@mail.com")));
        assertTrue(manager.daftarkan(b, peserta(b, "budi@mail.com")));
    }

    @Test
    void getPesertaNullMengembalikanSemuaDanPerEventHanyaMiliknya() {
        Event a = buat("Event A", LocalDate.now().plusDays(5));
        Event b = buat("Event B", LocalDate.now().plusDays(6));
        manager.tambahEvent(a);
        manager.tambahEvent(b);
        manager.daftarkan(a, peserta(a, "satu@mail.com"));
        manager.daftarkan(a, peserta(a, "dua@mail.com"));
        manager.daftarkan(b, peserta(b, "tiga@mail.com"));

        assertEquals(3, manager.getPeserta(null).size());
        assertEquals(2, manager.getPeserta(a).size());
        assertEquals(1, manager.getPeserta(b).size());
    }

    @Test
    void hapusPesertaMengurangiJumlah() {
        Event event = buat("Matsuri", LocalDate.now().plusDays(5));
        manager.tambahEvent(event);
        Peserta p = peserta(event, "budi@mail.com");
        manager.daftarkan(event, p);

        manager.hapusPeserta(p);

        assertEquals(0, manager.jumlahPeserta(event));
    }

    // ---------- poster ----------

    @Test
    void salinPosterMengembalikanPathFileSalinan() throws IOException {
        File asal = File.createTempFile("poster", ".png");
        asal.deleteOnExit();
        Files.writeString(asal.toPath(), "isi");

        String hasil = manager.salinPoster(asal);

        assertTrue(new File(hasil).isFile());
    }

    @Test
    void salinPosterFileTidakAdaMelemparIOException() {
        assertThrows(IOException.class, () -> manager.salinPoster(new File("tidak-ada.png")));
    }
}
