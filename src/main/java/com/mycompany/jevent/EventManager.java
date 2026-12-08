package com.mycompany.jevent;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Pusat pengelolaan data: event, kategori, dan peserta.
 * Dipakai oleh tampilan pengunjung maupun admin, jadi semua data hanya ada di SATU tempat.
 *
 * Prinsip yang dipakai:
 *  - SINGLE RESPONSIBILITY: class ini hanya mengurus DATA. Menyimpan ke file diserahkan ke
 *    Penyimpanan, menampilkan ke layar diserahkan ke class View.
 *  - COMPOSITION ("has-a"): EventManager PUNYA sebuah Penyimpanan, bukan mewarisinya.
 *  - ObservableList (milik JavaFX): kalau isi list berubah, tabel/daftar di layar ikut berubah
 *    otomatis, tanpa kita memperbarui tampilan satu per satu.
 */
public class EventManager {
    // Tiga daftar utama aplikasi
    private final ObservableList<Event> daftarEvent = FXCollections.observableArrayList();
    private final ObservableList<String> daftarKategori = FXCollections.observableArrayList();
    private final ObservableList<Peserta> daftarPeserta = FXCollections.observableArrayList();

    private final Penyimpanan penyimpanan = new Penyimpanan();

    /** Saat aplikasi dibuka: muat data dari file; kalau belum ada / rusak, pakai data contoh. */
    public EventManager() {
        if (penyimpanan.adaData()) {
            try {
                daftarKategori.addAll(penyimpanan.muatKategori());
                daftarEvent.addAll(penyimpanan.muatEvent());
                daftarPeserta.addAll(penyimpanan.muatPeserta());
                return; // data berhasil dimuat, selesai
            } catch (IOException ex) {
                System.err.println("Gagal membaca data, memakai data contoh: " + ex.getMessage());
                daftarKategori.clear();
                daftarEvent.clear();
                daftarPeserta.clear();
            }
        }
        isiDataAwal();
        simpan();
    }

    // ================= EVENT =================

    /** Menambah event baru lalu menyimpannya ke file. */
    public void tambahEvent(Event event) {
        daftarEvent.add(event);
        simpan();
    }

    /**
     * Mengganti event lama dengan versi baru (posisinya di daftar tetap).
     * Peserta event lama ikut dipindahkan ke event baru supaya datanya tidak hilang.
     */
    public void ubahEvent(Event lama, Event baru) {
        int posisi = daftarEvent.indexOf(lama);
        if (posisi < 0) {
            return; // event tidak ditemukan
        }
        baru.setDilihat(lama.getDilihat());
        for (Peserta p : daftarPeserta) {
            if (p.untukEvent(lama)) {
                p.pindahKe(baru);
            }
        }
        daftarEvent.set(posisi, baru);
        simpan();
    }

    /** Menghapus event beserta semua pesertanya. */
    public void hapusEvent(Event event) {
        daftarEvent.remove(event);
        daftarPeserta.removeIf(p -> p.untukEvent(event)); // hapus semua peserta event ini
        simpan();
    }

    /**
     * Mengecek apakah sudah ada event dengan nama & tanggal yang sama.
     *
     * @param abaikan event yang sedang diedit (supaya tidak dianggap bentrok dengan dirinya sendiri)
     */
    public boolean sudahAda(String nama, LocalDate tanggal, Event abaikan) {
        for (Event e : daftarEvent) {
            boolean sama = e.getNama().equalsIgnoreCase(nama) && e.getTanggal().equals(tanggal);
            if (sama && e != abaikan) {
                return true;
            }
        }
        return false;
    }

    /** Menambah hitungan "dilihat" (dipakai untuk menentukan event populer). */
    public void catatDilihat(Event event) {
        event.setDilihat(event.getDilihat() + 1);
        simpan();
    }

    public ObservableList<Event> getDaftarEvent() {
        return daftarEvent;
    }

    // ================= QUERY UNTUK TAMPILAN =================

    /** Event yang belum lewat, diurutkan dari tanggal terdekat, maksimal sebanyak batas. */
    public List<Event> getMendatang(int batas) {
        List<Event> hasil = new ArrayList<>();
        for (Event e : daftarEvent) {
            if (!e.isSudahLewat()) {
                hasil.add(e);
            }
        }
        hasil.sort(Comparator.comparing(Event::getTanggal));
        return ambilAwal(hasil, batas);
    }

    /** Event yang paling sering dilihat (kalau sama, yang tanggalnya lebih dekat didahulukan). */
    public List<Event> getPopuler(int batas) {
        List<Event> hasil = new ArrayList<>(daftarEvent);
        hasil.sort(Comparator.comparingInt(Event::getDilihat).reversed()
                .thenComparing(Event::getTanggal));
        return ambilAwal(hasil, batas);
    }

    /** Event yang paling baru ditambahkan admin (dibaca dari urutan paling belakang). */
    public List<Event> getTerbaru(int batas) {
        List<Event> hasil = new ArrayList<>();
        for (int i = daftarEvent.size() - 1; i >= 0 && hasil.size() < batas; i--) {
            hasil.add(daftarEvent.get(i));
        }
        return hasil;
    }

    /** Semua event yang berlangsung pada tanggal tertentu (untuk kalender). */
    public List<Event> getPadaTanggal(LocalDate tanggal) {
        List<Event> hasil = new ArrayList<>();
        for (Event e : daftarEvent) {
            if (e.getTanggal().equals(tanggal)) {
                hasil.add(e);
            }
        }
        return hasil;
    }

    /** Jumlah event per kategori (kategori yang belum punya event tetap tampil dengan nilai 0). */
    public Map<String, Long> hitungPerKategori() {
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (String k : daftarKategori) {
            hasil.put(k, 0L);
        }
        for (Event e : daftarEvent) {
            hasil.merge(e.getKategori(), 1L, Long::sum); // tambah 1 ke hitungan kategori itu
        }
        return hasil;
    }

    /** Jumlah event per kabupaten/kota (urut abjad). */
    public Map<String, Long> hitungPerKota() {
        Map<String, Long> hasil = new TreeMap<>();
        for (Event e : daftarEvent) {
            hasil.merge(e.getKota(), 1L, Long::sum);
        }
        return hasil;
    }

    /** Mengambil paling banyak 'batas' item pertama dari sebuah daftar. */
    private List<Event> ambilAwal(List<Event> daftar, int batas) {
        return new ArrayList<>(daftar.subList(0, Math.min(batas, daftar.size())));
    }

    // ================= KATEGORI =================

    public ObservableList<String> getDaftarKategori() {
        return daftarKategori;
    }

    /** @return false kalau nama kosong atau sudah ada (huruf besar/kecil dianggap sama). */
    public boolean tambahKategori(String nama) {
        String bersih = nama.trim();
        if (bersih.isEmpty()) {
            return false;
        }
        for (String k : daftarKategori) {
            if (k.equalsIgnoreCase(bersih)) {
                return false;
            }
        }
        daftarKategori.add(bersih);
        simpan();
        return true;
    }

    /** True kalau masih ada event yang memakai kategori ini (kategori yang dipakai tidak boleh dihapus). */
    public boolean kategoriDipakai(String kategori) {
        for (Event e : daftarEvent) {
            if (e.getKategori().equals(kategori)) {
                return true;
            }
        }
        return false;
    }

    public void hapusKategori(String kategori) {
        daftarKategori.remove(kategori);
        simpan();
    }

    // ================= PESERTA =================

    public ObservableList<Peserta> getDaftarPeserta() {
        return daftarPeserta;
    }

    /** Daftar peserta untuk satu event. Kalau event bernilai null, semua peserta dikembalikan. */
    public List<Peserta> getPeserta(Event event) {
        List<Peserta> hasil = new ArrayList<>();
        for (Peserta p : daftarPeserta) {
            if (event == null || p.untukEvent(event)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public int jumlahPeserta(Event event) {
        return getPeserta(event).size();
    }

    /**
     * Mendaftarkan peserta ke sebuah event.
     *
     * @return false kalau email tersebut sudah terdaftar di event yang sama
     */
    public boolean daftarkan(Event event, Peserta peserta) {
        for (Peserta p : getPeserta(event)) {
            if (p.getEmail().equalsIgnoreCase(peserta.getEmail())) {
                return false;
            }
        }
        daftarPeserta.add(peserta);
        simpan();
        return true;
    }

    public void hapusPeserta(Peserta peserta) {
        daftarPeserta.remove(peserta);
        simpan();
    }

    // ================= PENYIMPANAN =================

    /** Menyalin file poster ke folder data aplikasi dan mengembalikan path barunya. */
    public String salinPoster(File file) throws IOException {
        return penyimpanan.salinPoster(file);
    }

    /** Menyimpan semua data ke file. Dipanggil setiap kali ada perubahan. */
    public void simpan() {
        try {
            penyimpanan.simpan(daftarEvent, daftarKategori);
            penyimpanan.simpanPeserta(daftarPeserta);
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan data: " + ex.getMessage());
        }
    }

    /** Data contoh yang dipakai saat aplikasi pertama kali dijalankan. */
    private void isiDataAwal() {
        daftarKategori.addAll(EventFactory.KATEGORI_BAWAAN);

        daftarEvent.add(new CosplayEvent("Lampung Cosplay Day", LocalDate.of(2026, 12, 6),
                "10:00 - 18:00", "Bandar Lampung", "Mal Boemi Kedaton", 25000,
                "Komunitas Cosplay Lampung",
                "Hari berkumpulnya para cosplayer Lampung. Ada parade, photo session, dan bazar merchandise.",
                ""));
        daftarEvent.add(new AnimeGathering("Wibu Gathering Lampung", LocalDate.of(2026, 12, 20),
                "13:00 - 17:00", "Bandar Lampung", "Taman Gajah", 0,
                "Komunitas Anime Lampung",
                "Kumpul santai penggemar anime: nonton bareng, tukar koleksi, dan kuis berhadiah.",
                ""));
        daftarEvent.add(new FestivalJepang("Matsuri Lampung", LocalDate.of(2027, 1, 17),
                "09:00 - 21:00", "Bandar Lampung", "Universitas Lampung", 15000,
                "Panitia Matsuri Lampung",
                "Festival budaya Jepang dengan kuliner, pertunjukan musik, dan workshop budaya.",
                ""));
        daftarEvent.add(new KompetisiCosplay("Lampung Cosplay Contest", LocalDate.of(2027, 2, 14),
                "10:00 - 16:00", "Metro", "Gedung Pertemuan Kota Metro", 20000,
                "Komunitas Cosplay Lampung",
                "Kompetisi cosplay kategori individu dan grup dengan hadiah menarik.",
                ""));
    }
}
