package com.mycompany.jevent;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.time.LocalDate;

/**
 * Jendela form pendaftaran: calon peserta mengisi nama, email, dan no. HP untuk ikut sebuah event.
 *
 * Alur: tombol "Daftar" -> validasi (Peserta.cekInput) -> simpan lewat EventManager.
 * Kalau ada yang salah, muncul Alert dan form TETAP terbuka supaya user bisa memperbaiki.
 */
public class FormPendaftaran {
    private final Event event;            // event yang mau diikuti
    private final EventManager manager;   // tempat menyimpan data peserta
    private final Stage jendela = new Stage();

    private final TextField tfNama = new TextField();
    private final TextField tfEmail = new TextField();
    private final TextField tfHp = new TextField();

    private boolean berhasil = false;     // berubah jadi true kalau pendaftaran sukses

    /**
     * @param event   event yang akan diikuti
     * @param manager pengelola data
     * @param pemilik jendela yang membuka form ini (supaya form tampil di atasnya)
     */
    public FormPendaftaran(Event event, EventManager manager, Window pemilik) {
        this.event = event;
        this.manager = manager;

        Label judul = new Label("Daftar ke: " + event.getNama());
        judul.getStyleClass().add("judul-seksi");

        tfNama.setPromptText("Nama lengkap");
        tfEmail.setPromptText("contoh: nama@email.com");
        tfHp.setPromptText("contoh: 081234567890");

        // GridPane = tata letak kotak-kotak (baris & kolom). addRow(baris, kolom0, kolom1, ...)
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.addRow(0, new Label("Nama Lengkap"), tfNama);
        form.addRow(1, new Label("Email"), tfEmail);
        form.addRow(2, new Label("No. HP / WhatsApp"), tfHp);

        // EVENT HANDLING: setOnAction = "kalau tombol diklik, jalankan kode ini"
        Button btnDaftar = new Button("Daftar");
        btnDaftar.getStyleClass().add("tombol-utama");
        btnDaftar.setOnAction(e -> proses());
        Button btnBatal = new Button("Batal");
        btnBatal.setOnAction(e -> jendela.close());

        VBox isi = new VBox(14, judul, form, new HBox(10, btnDaftar, btnBatal));
        isi.setPadding(new Insets(20));

        Scene scene = new Scene(isi);
        scene.getStylesheets().add(UiUtil.CSS);
        jendela.setScene(scene);
        jendela.setTitle("Pendaftaran Peserta");
        jendela.initOwner(pemilik);
        jendela.initModality(Modality.APPLICATION_MODAL); // jendela lain tidak bisa diklik dulu
    }

    /**
     * Menampilkan form dan menunggu sampai ditutup.
     *
     * @return true kalau peserta berhasil didaftarkan
     */
    public boolean tampilkan() {
        jendela.showAndWait();
        return berhasil;
    }

    /** Dipanggil saat tombol Daftar diklik: validasi dulu, baru simpan. */
    private void proses() {
        // 1) VALIDASI isian
        String error = Peserta.cekInput(tfNama.getText(), tfEmail.getText(), tfHp.getText());
        if (error != null) {
            UiUtil.peringatan("Data Tidak Valid", error);
            return; // form tetap terbuka
        }

        // 2) SIMPAN. daftarkan() mengembalikan false kalau email sudah terdaftar di event ini
        Peserta peserta = new Peserta(event.getNama(), event.getTanggal(), tfNama.getText().trim(),
                tfEmail.getText().trim(), Peserta.bersihkanHp(tfHp.getText()), LocalDate.now());
        if (!manager.daftarkan(event, peserta)) {
            UiUtil.peringatan("Sudah Terdaftar", "Email ini sudah terdaftar di event ini.");
            return;
        }

        // 3) SELESAI
        berhasil = true;
        UiUtil.info("Pendaftaran Berhasil", "Terima kasih, " + peserta.getNama()
                + "! Kamu terdaftar sebagai peserta \"" + event.getNama() + "\".");
        jendela.close();
    }
}
