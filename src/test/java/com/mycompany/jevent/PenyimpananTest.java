package com.mycompany.jevent;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pengujian Penyimpanan (baca/tulis file).
 *
 * Penyimpanan menyimpan data di folder "user.home"/.jevent. Supaya data asli pengguna tidak
 * tersentuh, setiap tes mengarahkan "user.home" ke folder sementara, lalu memulihkannya.
 */
public class PenyimpananTest {
    private String homeAsli;
    private Path homeSementara;
    private Penyimpanan penyimpanan;

    @BeforeEach
    void siapkan() throws IOException {
        // Arrange: arahkan user.home ke folder sementara SEBELUM Penyimpanan dibuat
        homeAsli = System.getProperty("user.home");
        homeSementara = Files.createTempDirectory("jevent-home");
        System.setProperty("user.home", homeSementara.toString());
        penyimpanan = new Penyimpanan();
    }

    @AfterEach
    void pulihkan() {
        System.setProperty("user.home", homeAsli);
    }

    private Event buatEvent(String nama, String deskripsi) {
        return EventFactory.buat("Cosplay", nama, LocalDate.of(2027, 3, 3), "10:00 - 17:00",
                "Metro", "Gedung Serbaguna", 25000, "Panitia", deskripsi, "");
    }

    // ---------- adaData() ----------

    @Test
    void adaDataFalseSebelumAdaYangDisimpan() {
        assertFalse(penyimpanan.adaData());
    }

    @Test
    void adaDataTrueSetelahDisimpan() throws IOException {
        penyimpanan.simpan(List.of(buatEvent("A", "d")), List.of("Cosplay"));

        assertTrue(penyimpanan.adaData());
    }

    // ---------- event ----------

    @Test
    void eventTersimpanDanTerbacaKembaliLengkap() throws IOException {
        // Arrange
        Event asli = buatEvent("Lampung Cosplay Day", "Deskripsi biasa");
        asli.setDilihat(9);

        // Act
        penyimpanan.simpan(List.of(asli), List.of("Cosplay"));
        List<Event> hasil = penyimpanan.muatEvent();

        // Assert
        assertEquals(1, hasil.size());
        Event dibaca = hasil.get(0);
        assertTrue(dibaca instanceof CosplayEvent);
        assertEquals("Lampung Cosplay Day", dibaca.getNama());
        assertEquals(LocalDate.of(2027, 3, 3), dibaca.getTanggal());
        assertEquals("10:00 - 17:00", dibaca.getWaktu());
        assertEquals("Metro", dibaca.getKota());
        assertEquals("Gedung Serbaguna", dibaca.getLokasi());
        assertEquals(25000L, dibaca.getHargaTiket());
        assertEquals("Panitia", dibaca.getPenyelenggara());
        assertEquals("Deskripsi biasa", dibaca.getDeskripsi());
        assertEquals(9, dibaca.getDilihat());
    }

    @Test
    void karakterKhususDiDeskripsiTidakMerusakFile() throws IOException {
        // TAB, baris baru, dan backslash adalah karakter yang bisa merusak format file TSV
        String deskripsi = "Baris satu\nBaris dua\tdengan tab dan \\ backslash";

        penyimpanan.simpan(List.of(buatEvent("Uji Karakter", deskripsi)), List.of("Cosplay"));
        List<Event> hasil = penyimpanan.muatEvent();

        assertEquals(1, hasil.size());
        assertEquals(deskripsi, hasil.get(0).getDeskripsi());
    }

    @Test
    void kategoriBuatanAdminTerbacaSebagaiEventUmum() throws IOException {
        Event asli = EventFactory.buat("Workshop Jepang", "Belajar Ikebana", LocalDate.of(2027, 3, 3),
                "10:00", "Metro", "Aula", 0, "Panitia", "d", "");

        penyimpanan.simpan(List.of(asli), List.of("Workshop Jepang"));
        Event dibaca = penyimpanan.muatEvent().get(0);

        assertTrue(dibaca instanceof EventUmum);
        assertEquals("Workshop Jepang", dibaca.getKategori());
    }

    @Test
    void banyakEventTersimpanDenganUrutanSama() throws IOException {
        penyimpanan.simpan(List.of(buatEvent("Pertama", "d"), buatEvent("Kedua", "d"), buatEvent("Ketiga", "d")),
                List.of("Cosplay"));

        List<Event> hasil = penyimpanan.muatEvent();

        assertEquals(3, hasil.size());
        assertEquals("Pertama", hasil.get(0).getNama());
        assertEquals("Ketiga", hasil.get(2).getNama());
    }

    @Test
    void barisRusakDilewatiSisanyaTetapDimuat() throws IOException {
        // Arrange: satu event valid, lalu tambahkan baris pendek dan baris dengan tanggal rusak
        penyimpanan.simpan(List.of(buatEvent("Valid", "d")), List.of("Cosplay"));
        Path file = homeSementara.resolve(".jevent").resolve("events.tsv");
        String barisTanggalRusak = String.join("\t", "Cosplay", "Rusak", "BUKAN-TANGGAL", "10:00", "Metro",
                "Lokasi", "0", "Panitia", "d", "", "0");
        Files.writeString(file, "baris terlalu pendek\n" + barisTanggalRusak + "\n",
                StandardCharsets.UTF_8, StandardOpenOption.APPEND);

        // Act
        List<Event> hasil = penyimpanan.muatEvent();

        // Assert
        assertEquals(1, hasil.size());
        assertEquals("Valid", hasil.get(0).getNama());
    }

    // ---------- kategori ----------

    @Test
    void kategoriTersimpanDanTerbacaKembali() throws IOException {
        penyimpanan.simpan(List.of(), List.of("Cosplay", "Workshop Jepang"));

        assertEquals(List.of("Cosplay", "Workshop Jepang"), penyimpanan.muatKategori());
    }

    @Test
    void barisKategoriKosongDiabaikan() throws IOException {
        penyimpanan.simpan(List.of(), List.of("Cosplay"));
        Path file = homeSementara.resolve(".jevent").resolve("kategori.txt");
        Files.writeString(file, "\n   \nAnime Gathering\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);

        assertEquals(List.of("Cosplay", "Anime Gathering"), penyimpanan.muatKategori());
    }

    // ---------- peserta ----------

    @Test
    void muatPesertaTanpaFileMengembalikanDaftarKosong() throws IOException {
        assertTrue(penyimpanan.muatPeserta().isEmpty());
    }

    @Test
    void pesertaTersimpanDanTerbacaKembali() throws IOException {
        Peserta asli = new Peserta("Matsuri", LocalDate.of(2027, 1, 17), "Budi Santoso", "budi@mail.com",
                "081234567890", LocalDate.of(2026, 12, 1));

        penyimpanan.simpanPeserta(List.of(asli));
        List<Peserta> hasil = penyimpanan.muatPeserta();

        assertEquals(1, hasil.size());
        Peserta dibaca = hasil.get(0);
        assertEquals("Matsuri", dibaca.getNamaEvent());
        assertEquals(LocalDate.of(2027, 1, 17), dibaca.getTanggalEvent());
        assertEquals("Budi Santoso", dibaca.getNama());
        assertEquals("budi@mail.com", dibaca.getEmail());
        assertEquals("081234567890", dibaca.getNoHp());
        assertEquals(LocalDate.of(2026, 12, 1), dibaca.getTanggalDaftar());
    }

    @Test
    void daftarPesertaKosongMenghasilkanFileKosong() throws IOException {
        penyimpanan.simpanPeserta(List.of());

        assertTrue(penyimpanan.muatPeserta().isEmpty());
    }

    @Test
    void barisPesertaRusakDilewati() throws IOException {
        Peserta asli = new Peserta("Matsuri", LocalDate.of(2027, 1, 17), "Budi", "budi@mail.com",
                "081234567890", LocalDate.of(2026, 12, 1));
        penyimpanan.simpanPeserta(List.of(asli));
        Path file = homeSementara.resolve(".jevent").resolve("peserta.tsv");
        String barisRusak = String.join("\t", "Matsuri", "BUKAN-TANGGAL", "Ani", "ani@mail.com", "082222222222", "2026-12-02");
        Files.writeString(file, "pendek\n" + barisRusak + "\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);

        List<Peserta> hasil = penyimpanan.muatPeserta();

        assertEquals(1, hasil.size());
        assertEquals("Budi", hasil.get(0).getNama());
    }

    // ---------- poster ----------

    @Test
    void salinPosterMenyalinFileDanMembersihkanNamaFile() throws IOException {
        // Arrange: file asal dengan nama berisi spasi dan tanda seru
        Path asal = Files.createTempDirectory("jevent-asal").resolve("poster saya!.png");
        Files.writeString(asal, "isi gambar");

        // Act
        String hasil = penyimpanan.salinPoster(asal.toFile());

        // Assert
        File salinan = new File(hasil);
        assertTrue(salinan.isFile());
        assertEquals("isi gambar", Files.readString(salinan.toPath()));
        assertTrue(salinan.getName().endsWith("poster_saya_.png"));
        assertTrue(salinan.getParentFile().getName().equals("poster"));
    }

    @Test
    void salinPosterFileTidakAdaMelemparIOException() {
        File tidakAda = new File("file-yang-tidak-ada.png");

        assertThrows(IOException.class, () -> penyimpanan.salinPoster(tidakAda));
    }
}
