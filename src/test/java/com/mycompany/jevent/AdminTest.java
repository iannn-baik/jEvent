package com.mycompany.jevent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Pengujian Admin: pengecekan login. */
public class AdminTest {
    private final Admin admin = new Admin("admin", "rahasia123");

    @Test
    void kredensialBenarDiterima() {
        assertTrue(admin.verifikasi("admin", "rahasia123"));
    }

    @Test
    void passwordSalahDitolak() {
        assertFalse(admin.verifikasi("admin", "salah"));
    }

    @Test
    void usernameSalahDitolak() {
        assertFalse(admin.verifikasi("orang", "rahasia123"));
    }

    @Test
    void pengecekanMembedakanHurufBesarKecil() {
        assertFalse(admin.verifikasi("Admin", "rahasia123"));
        assertFalse(admin.verifikasi("admin", "RAHASIA123"));
    }

    @Test
    void inputKosongDitolak() {
        assertFalse(admin.verifikasi("", ""));
        assertFalse(admin.verifikasi(null, null));
    }

    @Test
    void getUsernameMengembalikanUsername() {
        assertEquals("admin", admin.getUsername());
    }
}
