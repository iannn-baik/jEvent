package com.mycompany.jevent;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Pengujian Peserta: validasi isian pendaftaran dan pencocokan dengan event. */
public class PesertaTest {

    private Event buatEvent(String nama, LocalDate tanggal) {
        return new CosplayEvent(nama, tanggal, "10:00", "Metro", "Lokasi", 0, "Panitia", "Deskripsi", "");
    }

    // ---------- cekInput() ----------

    @Test
    void dataValidMengembalikanNull() {
        assertNull(Peserta.cekInput("Budi Santoso", "budi@mail.com", "081234567890"));
    }

    @Test
    void nomorHpBolehMemakaiSpasiStripDanAwalan62() {
        assertNull(Peserta.cekInput("Budi", "budi@mail.com", "0812-3456 7890"));
        assertNull(Peserta.cekInput("Budi", "budi@mail.com", "6281234567890"));
        assertNull(Peserta.cekInput("Budi", "budi@mail.com", "+6281234567890"));
    }

    @Test
    void kasusBatasPanjangNomorHp() {
        assertNull(Peserta.cekInput("Budi", "budi@mail.com", "081234567"));           // 9 karakter: terpendek
        assertNotNull(Peserta.cekInput("Budi", "budi@mail.com", "08123456"));          // 8 karakter: kependekan
        assertNull(Peserta.cekInput("Budi", "budi@mail.com", "0812345678901"));       // 13 karakter: terpanjang
        assertNotNull(Peserta.cekInput("Budi", "budi@mail.com", "08123456789012"));    // 14 karakter: kepanjangan
    }

    @Test
    void namaKosongAtauHanyaSpasiDitolak() {
        assertEquals("Nama lengkap wajib diisi.", Peserta.cekInput("", "budi@mail.com", "081234567890"));
        assertEquals("Nama lengkap wajib diisi.", Peserta.cekInput("   ", "budi@mail.com", "081234567890"));
        assertEquals("Nama lengkap wajib diisi.", Peserta.cekInput(null, "budi@mail.com", "081234567890"));
    }

    @Test
    void emailTidakValidDitolak() {
        String pesan = "Format email tidak valid, contoh: nama@email.com";

        assertEquals(pesan, Peserta.cekInput("Budi", "budimail.com", "081234567890"));  // tanpa @
        assertEquals(pesan, Peserta.cekInput("Budi", "budi@@mail.com", "081234567890")); // dua @
        assertEquals(pesan, Peserta.cekInput("Budi", "budi@mail", "081234567890"));      // tanpa domain akhir
        assertEquals(pesan, Peserta.cekInput("Budi", "", "081234567890"));
        assertEquals(pesan, Peserta.cekInput("Budi", null, "081234567890"));
    }

    @Test
    void emailDenganSpasiDiAwalAkhirDiterima() {
        assertNull(Peserta.cekInput("Budi", "  budi@mail.com  ", "081234567890"));
    }

    @Test
    void nomorHpTidakValidDitolak() {
        String pesan = "Nomor HP tidak valid, contoh: 081234567890";

        assertEquals(pesan, Peserta.cekInput("Budi", "budi@mail.com", "abc"));
        assertEquals(pesan, Peserta.cekInput("Budi", "budi@mail.com", "071234567890")); // bukan awalan 08
        assertEquals(pesan, Peserta.cekInput("Budi", "budi@mail.com", ""));
        assertEquals(pesan, Peserta.cekInput("Budi", "budi@mail.com", null));
    }

    @Test
    void urutanPemeriksaanNamaLaluEmailLaluHp() {
        // semua salah: yang dilaporkan pertama adalah nama
        assertEquals("Nama lengkap wajib diisi.", Peserta.cekInput("", "x", "x"));
        // nama benar, email dan hp salah: yang dilaporkan email
        assertEquals("Format email tidak valid, contoh: nama@email.com", Peserta.cekInput("Budi", "x", "x"));
    }

    // ---------- bersihkanHp() ----------

    @Test
    void bersihkanHpMembuangSpasiDanStrip() {
        assertEquals("081234567890", Peserta.bersihkanHp("0812-3456 7890"));
        assertEquals("081234567890", Peserta.bersihkanHp("081234567890"));
    }

    @Test
    void bersihkanHpNullMelemparNullPointerException() {
        // Perilaku saat ini: null tidak dicek (cekInput sudah memeriksa null sebelum memanggilnya)
        assertThrows(NullPointerException.class, () -> Peserta.bersihkanHp(null));
    }

    // ---------- untukEvent() dan pindahKe() ----------

    @Test
    void untukEventMencocokkanNamaDanTanggal() {
        // Arrange
        LocalDate tanggal = LocalDate.of(2027, 5, 5);
        Peserta peserta = new Peserta("Matsuri", tanggal, "Budi", "budi@mail.com", "081234567890", LocalDate.now());

        // Assert
        assertTrue(peserta.untukEvent(buatEvent("Matsuri", tanggal)));
        assertFalse(peserta.untukEvent(buatEvent("Matsuri", tanggal.plusDays(1)))); // tanggal beda
        assertFalse(peserta.untukEvent(buatEvent("Event Lain", tanggal)));          // nama beda
    }

    @Test
    void pindahKeMengikutiNamaDanTanggalEventBaru() {
        // Arrange
        LocalDate tanggal = LocalDate.of(2027, 5, 5);
        Peserta peserta = new Peserta("Nama Lama", tanggal, "Budi", "budi@mail.com", "081234567890", LocalDate.now());
        Event baru = buatEvent("Nama Baru", tanggal.plusDays(2));

        // Act
        peserta.pindahKe(baru);

        // Assert
        assertTrue(peserta.untukEvent(baru));
        assertEquals("Nama Baru", peserta.getNamaEvent());
        assertEquals(tanggal.plusDays(2), peserta.getTanggalEvent());
    }

    @Test
    void getterMengembalikanDataYangDiberikan() {
        LocalDate daftar = LocalDate.of(2026, 12, 1);
        Peserta peserta = new Peserta("Matsuri", LocalDate.of(2027, 1, 1), "Budi", "budi@mail.com",
                "081234567890", daftar);

        assertEquals("Budi", peserta.getNama());
        assertEquals("budi@mail.com", peserta.getEmail());
        assertEquals("081234567890", peserta.getNoHp());
        assertEquals(daftar, peserta.getTanggalDaftar());
    }
}
