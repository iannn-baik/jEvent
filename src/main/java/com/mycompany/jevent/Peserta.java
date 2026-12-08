package com.mycompany.jevent;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Data satu peserta yang mendaftar ke sebuah event.
 *
 * ENCAPSULATION: atribut private, hanya bisa dibaca lewat getter.
 * Validasi isian pendaftaran (cekInput) ditaruh di sini, bukan di tampilan, karena aturan
 * "email harus valid" adalah aturan data. Dengan begitu mudah dites dan dipakai ulang.
 */
public class Peserta {
    private static final Pattern POLA_EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern POLA_HP = Pattern.compile("^(\\+62|62|0)8\\d{7,11}$");

    // Event ditandai dengan nama + tanggal (admin tidak bisa membuat dua event yang sama persis)
    private String namaEvent;
    private LocalDate tanggalEvent;
    private final String nama;
    private final String email;
    private final String noHp;
    private final LocalDate tanggalDaftar;

    public Peserta(String namaEvent, LocalDate tanggalEvent, String nama, String email,
                   String noHp, LocalDate tanggalDaftar) {
        this.namaEvent = namaEvent;
        this.tanggalEvent = tanggalEvent;
        this.nama = nama;
        this.email = email;
        this.noHp = noHp;
        this.tanggalDaftar = tanggalDaftar;
    }

    /**
     * Memeriksa data pendaftaran.
     *
     * @param nama  nama lengkap calon peserta
     * @param email alamat email
     * @param noHp  nomor HP / WhatsApp (boleh memakai spasi atau tanda -)
     * @return pesan kesalahan, atau null kalau semua data valid
     */
    public static String cekInput(String nama, String email, String noHp) {
        if (nama == null || nama.isBlank()) {
            return "Nama lengkap wajib diisi.";
        }
        if (email == null || !POLA_EMAIL.matcher(email.trim()).matches()) {
            return "Format email tidak valid, contoh: nama@email.com";
        }
        if (noHp == null || !POLA_HP.matcher(bersihkanHp(noHp)).matches()) {
            return "Nomor HP tidak valid, contoh: 081234567890";
        }
        return null;
    }

    /** Membuang spasi dan tanda - dari nomor HP. */
    public static String bersihkanHp(String noHp) {
        return noHp.replaceAll("[\\s-]", "");
    }

    /** True kalau peserta ini terdaftar di event tersebut. */
    public boolean untukEvent(Event event) {
        return namaEvent.equals(event.getNama()) && tanggalEvent.equals(event.getTanggal());
    }

    /** Memindahkan peserta ke data event baru (dipakai saat admin mengedit nama/tanggal event). */
    public void pindahKe(Event event) {
        namaEvent = event.getNama();
        tanggalEvent = event.getTanggal();
    }

    public String getNamaEvent() { return namaEvent; }
    public LocalDate getTanggalEvent() { return tanggalEvent; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }
    public String getNoHp() { return noHp; }
    public LocalDate getTanggalDaftar() { return tanggalDaftar; }
}
