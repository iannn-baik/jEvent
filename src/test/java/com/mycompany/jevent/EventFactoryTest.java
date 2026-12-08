package com.mycompany.jevent;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Pengujian EventFactory: pembuatan event per kategori, perapian format waktu, dan konstanta. */
public class EventFactoryTest {

    private Event buat(String kategori) {
        return EventFactory.buat(kategori, "Event Uji", LocalDate.of(2027, 1, 1), "10:00",
                "Metro", "Lokasi", 0, "Panitia", "Deskripsi", "");
    }

    // ---------- buat() ----------

    @Test
    void kategoriBawaanMenghasilkanSubclassYangTepat() {
        assertTrue(buat("Cosplay") instanceof CosplayEvent);
        assertTrue(buat("Anime Gathering") instanceof AnimeGathering);
        assertTrue(buat("Festival Jepang") instanceof FestivalJepang);
        assertTrue(buat("Kompetisi Cosplay") instanceof KompetisiCosplay);
    }

    @Test
    void kategoriBuatanAdminMenghasilkanEventUmum() {
        Event event = buat("Workshop Jepang");

        assertTrue(event instanceof EventUmum);
        assertEquals("Workshop Jepang", event.getKategori());
    }

    @Test
    void namaKategoriHurufKecilDianggapKategoriBuatanAdmin() {
        // kasus batas: pencocokan kategori bawaan peka huruf besar/kecil
        assertTrue(buat("cosplay") instanceof EventUmum);
    }

    @Test
    void dataEventDiteruskanDenganBenar() {
        Event event = buat("Cosplay");

        assertEquals("Event Uji", event.getNama());
        assertEquals(LocalDate.of(2027, 1, 1), event.getTanggal());
        assertEquals("Metro", event.getKota());
    }

    @Test
    void kategoriNullMelemparNullPointerException() {
        // Perilaku saat ini: kategori null tidak dicek, sehingga switch melempar NullPointerException
        assertThrows(NullPointerException.class, () -> buat(null));
    }

    // ---------- normalisasiWaktu() ----------

    @Test
    void waktuTunggalDirapikan() {
        assertEquals("10:00", EventFactory.normalisasiWaktu("10:00"));
        assertEquals("10:00", EventFactory.normalisasiWaktu("10.00"));
        assertEquals("09:05", EventFactory.normalisasiWaktu("9:05"));
    }

    @Test
    void waktuRentangDirapikan() {
        assertEquals("10:00 - 17:00", EventFactory.normalisasiWaktu("10.00-17.00"));
        assertEquals("10:00 - 17:00", EventFactory.normalisasiWaktu("  10:00   -   17:00  "));
    }

    @Test
    void waktuKasusBatasJamDanMenit() {
        assertEquals("00:00", EventFactory.normalisasiWaktu("0:00"));    // batas bawah valid
        assertEquals("23:59", EventFactory.normalisasiWaktu("23:59"));   // batas atas valid
        assertNull(EventFactory.normalisasiWaktu("24:00"));              // jam melewati batas
        assertNull(EventFactory.normalisasiWaktu("10:60"));              // menit melewati batas
        assertNull(EventFactory.normalisasiWaktu("10:00 - 24:00"));      // jam selesai melewati batas
        assertNull(EventFactory.normalisasiWaktu("10:00 - 12:99"));      // menit selesai melewati batas
    }

    @Test
    void waktuFormatSalahMengembalikanNull() {
        assertNull(EventFactory.normalisasiWaktu("abc"));
        assertNull(EventFactory.normalisasiWaktu(""));
        assertNull(EventFactory.normalisasiWaktu("1000"));
        assertNull(EventFactory.normalisasiWaktu("10:00 -"));
    }

    @Test
    void waktuNullMelemparNullPointerException() {
        // Perilaku saat ini: input null tidak dicek lebih dulu
        assertThrows(NullPointerException.class, () -> EventFactory.normalisasiWaktu(null));
    }

    // ---------- konstanta ----------

    @Test
    void daftarKategoriBawaanBerisiEmpatKategori() {
        assertEquals(4, EventFactory.KATEGORI_BAWAAN.size());
        assertTrue(EventFactory.KATEGORI_BAWAAN.contains("Cosplay"));
        assertTrue(EventFactory.KATEGORI_BAWAAN.contains("Kompetisi Cosplay"));
    }

    @Test
    void daftarKotaBerisiKabupatenKotaLampung() {
        assertEquals(15, EventFactory.DAFTAR_KOTA.size());
        assertTrue(EventFactory.DAFTAR_KOTA.contains("Bandar Lampung"));
        assertTrue(EventFactory.DAFTAR_KOTA.contains("Metro"));
    }
}
