package com.mycompany.jevent;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;

/**
 * Tab admin "Tambah / Kelola Event": form input + tabel daftar event.
 *
 * Satu form dipakai untuk dua mode:
 *   - TAMBAH : sedangDiedit == null
 *   - EDIT   : sedangDiedit berisi event yang sedang diubah
 *
 * Alur tombol Simpan: cekForm() (validasi) -> buat object lewat EventFactory -> simpan lewat EventManager.
 */
public class EventTab {
    private static final String POSTER_KOSONG = "Belum ada poster";

    private final EventManager manager;
    private final ScrollPane view = new ScrollPane();

    // ---- komponen form (satu komponen untuk satu isian) ----
    private final Label lblModeForm = new Label("Tambah Event Baru");
    private final TextField tfNama = new TextField();
    private final ComboBox<String> cbKategori = new ComboBox<>();
    private final DatePicker dpTanggal = new DatePicker();
    private final TextField tfWaktu = new TextField();
    private final ComboBox<String> cbKota = new ComboBox<>();
    private final TextField tfLokasi = new TextField();
    private final TextField tfHarga = new TextField();
    private final TextField tfPenyelenggara = new TextField();
    private final TextArea taDeskripsi = new TextArea();
    private final Label lblPoster = new Label(POSTER_KOSONG);
    private final Button btnSimpan = new Button("Simpan Event");
    private final TableView<Event> tabel = new TableView<>();

    private Event sedangDiedit;     // null = mode tambah
    private File posterBaru;        // poster yang baru dipilih admin (belum disalin)
    private String posterLama = ""; // poster milik event yang sedang diedit

    public EventTab(EventManager manager) {
        this.manager = manager;
        siapkanKomponen();

        lblModeForm.getStyleClass().add("judul-seksi");
        VBox isi = new VBox(12, lblModeForm, buatForm(), new Separator(),
                UiUtil.judulSeksi("Daftar Event (klik dua kali untuk edit)"), buatTabel(), buatBarisAksi());
        isi.setPadding(new Insets(16));
        view.setContent(isi);
        view.setFitToWidth(true);
    }

    public Node getView() {
        return view;
    }

    // ==================== MEMBANGUN TAMPILAN ====================

    /** Mengisi pilihan, teks petunjuk (prompt), dan tombol Simpan. */
    private void siapkanKomponen() {
        cbKategori.setItems(manager.getDaftarKategori());
        cbKategori.setPromptText("Pilih kategori");
        cbKota.getItems().setAll(EventFactory.DAFTAR_KOTA);
        cbKota.setPromptText("Pilih kabupaten/kota");
        dpTanggal.setPromptText("Pilih tanggal");
        tfNama.setPromptText("Contoh: Lampung Cosplay Day");
        tfWaktu.setPromptText("Contoh: 10:00 - 18:00");
        tfLokasi.setPromptText("Contoh: Mal Boemi Kedaton");
        tfHarga.setPromptText("Isi 0 jika gratis");
        tfPenyelenggara.setPromptText("Nama komunitas / panitia");
        taDeskripsi.setPromptText("Deskripsi kegiatan");
        taDeskripsi.setPrefRowCount(3);
        taDeskripsi.setWrapText(true);

        // supaya kotak pilihan melebar mengikuti kolomnya
        cbKategori.setMaxWidth(Double.MAX_VALUE);
        cbKota.setMaxWidth(Double.MAX_VALUE);
        dpTanggal.setMaxWidth(Double.MAX_VALUE);

        btnSimpan.getStyleClass().add("tombol-utama");
        btnSimpan.setOnAction(e -> simpanEvent()); // klik Simpan -> jalankan simpanEvent()
    }

    /** Menyusun form dalam GridPane: 4 kolom = (label, isian, label, isian). */
    private GridPane buatForm() {
        Button btnPoster = new Button("Pilih Poster...");
        btnPoster.setOnAction(e -> pilihPoster());
        Button btnHapusPoster = new Button("Hapus Poster");
        btnHapusPoster.setOnAction(e -> {
            posterBaru = null;
            posterLama = "";
            lblPoster.setText(POSTER_KOSONG);
        });
        HBox barisPoster = new HBox(10, btnPoster, btnHapusPoster, lblPoster);
        barisPoster.setAlignment(Pos.CENTER_LEFT);

        Button btnReset = new Button("Reset / Batal Edit");
        btnReset.setOnAction(e -> resetForm());

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.getColumnConstraints().addAll(kolomLabel(), kolomIsi(), kolomLabel(), kolomIsi());
        form.addRow(0, new Label("Nama Event"), tfNama, new Label("Kategori"), cbKategori);
        form.addRow(1, new Label("Tanggal"), dpTanggal, new Label("Waktu (WIB)"), tfWaktu);
        form.addRow(2, new Label("Kab./Kota"), cbKota, new Label("Lokasi"), tfLokasi);
        form.addRow(3, new Label("Harga Tiket (Rp)"), tfHarga, new Label("Penyelenggara"), tfPenyelenggara);
        form.add(new Label("Deskripsi"), 0, 4);
        form.add(taDeskripsi, 1, 4, 3, 1);   // add(node, kolom, baris, lebarKolom, tinggiBaris)
        form.add(new Label("Poster"), 0, 5);
        form.add(barisPoster, 1, 5, 3, 1);
        form.add(new HBox(10, btnSimpan, btnReset), 1, 6, 3, 1);
        return form;
    }

    private ColumnConstraints kolomLabel() {
        ColumnConstraints kolom = new ColumnConstraints();
        kolom.setMinWidth(95);                // kolom label lebar tetap
        return kolom;
    }

    private ColumnConstraints kolomIsi() {
        ColumnConstraints kolom = new ColumnConstraints();
        kolom.setHgrow(Priority.ALWAYS);      // kolom isian mengambil sisa ruang
        return kolom;
    }

    private TableView<Event> buatTabel() {
        UiUtil.tambahKolom(tabel, "Nama Event", Event::getNama);
        UiUtil.tambahKolom(tabel, "Kategori", Event::getKategori);
        UiUtil.tambahKolom(tabel, "Tanggal", e -> UiUtil.FORMAT_TANGGAL.format(e.getTanggal()));
        UiUtil.tambahKolom(tabel, "Waktu", Event::getWaktu);
        UiUtil.tambahKolom(tabel, "Kab./Kota", Event::getKota);
        UiUtil.tambahKolom(tabel, "Harga", Event::getHargaTampil);
        UiUtil.tambahKolom(tabel, "Status", Event::getStatus);

        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Belum ada event"));
        tabel.setItems(manager.getDaftarEvent()); // list ini "hidup": tabel ikut berubah otomatis
        tabel.setPrefHeight(240);
        tabel.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {         // klik dua kali = edit
                editTerpilih();
            }
        });
        return tabel;
    }

    private HBox buatBarisAksi() {
        Button btnEdit = new Button("Edit Event Terpilih");
        btnEdit.setOnAction(e -> editTerpilih());
        Button btnHapus = new Button("Hapus Event Terpilih");
        btnHapus.getStyleClass().add("tombol-bahaya");
        btnHapus.setOnAction(e -> hapusTerpilih());
        HBox baris = new HBox(10, btnEdit, btnHapus);
        baris.setAlignment(Pos.CENTER_RIGHT);
        return baris;
    }

    // ==================== SIMPAN ====================

    /** Dipanggil tombol Simpan: validasi -> buat event -> simpan (tambah atau ubah). */
    private void simpanEvent() {
        // 1) VALIDASI: semua pemeriksaan dikumpulkan di cekForm()
        String error = cekForm();
        if (error != null) {
            UiUtil.peringatan("Data Tidak Valid", error);
            return;
        }

        // 2) Siapkan poster (menyalin file bisa gagal, jadi diberi try-catch)
        String poster = tentukanPoster();
        if (poster == null) {
            return; // pesan kesalahan sudah ditampilkan
        }

        // 3) Buat object Event lewat Factory (subclass-nya dipilih otomatis dari kategori)
        String nama = tfNama.getText().trim();
        Event baru = EventFactory.buat(cbKategori.getValue(), nama, dpTanggal.getValue(),
                EventFactory.normalisasiWaktu(tfWaktu.getText()), cbKota.getValue(),
                tfLokasi.getText().trim(), ambilHarga(), tfPenyelenggara.getText().trim(),
                taDeskripsi.getText().trim(), poster);

        // 4) Simpan: mode tambah atau mode edit
        if (sedangDiedit == null) {
            manager.tambahEvent(baru);
            UiUtil.info("Berhasil", "Event \"" + nama + "\" berhasil ditambahkan.");
        } else {
            manager.ubahEvent(sedangDiedit, baru);
            UiUtil.info("Berhasil", "Event \"" + nama + "\" berhasil diperbarui.");
        }
        resetForm();
    }

    /**
     * Memeriksa seluruh isian form.
     *
     * @return pesan kesalahan pertama yang ditemukan, atau null kalau semua isian valid
     */
    private String cekForm() {
        // a) kolom wajib tidak boleh kosong
        if (tfNama.getText().isBlank() || cbKategori.getValue() == null || dpTanggal.getValue() == null
                || tfWaktu.getText().isBlank() || cbKota.getValue() == null || tfLokasi.getText().isBlank()
                || tfHarga.getText().isBlank() || tfPenyelenggara.getText().isBlank()
                || taDeskripsi.getText().isBlank()) {
            return "Semua kolom wajib diisi (poster boleh dikosongkan).";
        }
        // b) format jam harus benar
        if (EventFactory.normalisasiWaktu(tfWaktu.getText()) == null) {
            return "Format waktu salah. Contoh: 10:00 atau 10:00 - 17:00";
        }
        // c) harga harus angka dan tidak negatif (TRY-CATCH untuk input yang bukan angka)
        try {
            if (ambilHarga() < 0) {
                return "Harga tiket tidak boleh negatif.";
            }
        } catch (NumberFormatException ex) {
            return "Harga tiket harus berupa angka, contoh: 25000";
        }
        // d) tidak boleh ada event ganda (nama + tanggal sama)
        if (manager.sudahAda(tfNama.getText().trim(), dpTanggal.getValue(), sedangDiedit)) {
            return "Event dengan nama dan tanggal yang sama sudah terdaftar.";
        }
        return null; // semua aman
    }

    /**
     * Membaca harga dari kolom harga. Tulisan seperti "Rp 25.000" dibersihkan dulu.
     *
     * @throws NumberFormatException kalau isinya bukan angka
     */
    private long ambilHarga() {
        return Long.parseLong(tfHarga.getText().trim().replaceAll("(?i)rp|[.\\s]", ""));
    }

    /** @return path poster yang dipakai, atau null (setelah menampilkan pesan) kalau gagal disalin. */
    private String tentukanPoster() {
        if (posterBaru == null) {
            return posterLama; // tidak ada poster baru: pakai yang lama (atau kosong)
        }
        try {
            return manager.salinPoster(posterBaru);
        } catch (IOException ex) {
            UiUtil.kesalahan("Poster Gagal Disimpan", ex.getMessage());
            return null;
        }
    }

    private void pilihPoster() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih Poster Event");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = fc.showOpenDialog(tabel.getScene().getWindow());
        if (file != null) {
            posterBaru = file;
            lblPoster.setText(file.getName());
        }
    }

    // ==================== EDIT / HAPUS / RESET ====================

    /** @return event yang dipilih di tabel, atau null (setelah menampilkan pesan) kalau belum memilih. */
    private Event eventTerpilih(String aksi) {
        Event e = tabel.getSelectionModel().getSelectedItem();
        if (e == null) {
            UiUtil.peringatan("Belum Memilih", "Pilih dulu event yang ingin " + aksi + " dari tabel.");
        }
        return e;
    }

    /** Memasukkan data event terpilih ke form lalu mengubah form ke mode edit. */
    private void editTerpilih() {
        Event e = eventTerpilih("diedit");
        if (e == null) {
            return;
        }
        sedangDiedit = e;
        posterBaru = null;
        posterLama = e.getPoster();

        tfNama.setText(e.getNama());
        cbKategori.setValue(e.getKategori());
        dpTanggal.setValue(e.getTanggal());
        tfWaktu.setText(e.getWaktu());
        cbKota.setValue(e.getKota());
        tfLokasi.setText(e.getLokasi());
        tfHarga.setText(String.valueOf(e.getHargaTiket()));
        tfPenyelenggara.setText(e.getPenyelenggara());
        taDeskripsi.setText(e.getDeskripsi());
        lblPoster.setText(posterLama.isEmpty() ? POSTER_KOSONG : new File(posterLama).getName());

        lblModeForm.setText("Edit Event: " + e.getNama());
        btnSimpan.setText("Simpan Perubahan");
    }

    private void hapusTerpilih() {
        Event e = eventTerpilih("dihapus");
        if (e == null) {
            return;
        }
        int peserta = manager.jumlahPeserta(e);
        String catatan = peserta > 0 ? "\n" + peserta + " data peserta event ini juga akan terhapus." : "";
        if (UiUtil.konfirmasi("Konfirmasi Hapus", "Hapus event \"" + e.getNama() + "\"?" + catatan)) {
            manager.hapusEvent(e);
            if (e == sedangDiedit) {
                resetForm();
            }
        }
    }

    /** Mengosongkan form dan mengembalikannya ke mode tambah. */
    private void resetForm() {
        sedangDiedit = null;
        posterBaru = null;
        posterLama = "";
        tfNama.clear();
        tfWaktu.clear();
        tfLokasi.clear();
        tfHarga.clear();
        tfPenyelenggara.clear();
        taDeskripsi.clear();
        cbKategori.setValue(null);
        cbKota.setValue(null);
        dpTanggal.setValue(null);
        lblPoster.setText(POSTER_KOSONG);
        lblModeForm.setText("Tambah Event Baru");
        btnSimpan.setText("Simpan Event");
    }
}
