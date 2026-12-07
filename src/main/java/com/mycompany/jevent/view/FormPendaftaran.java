package com.mycompany.jevent.view;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

import com.mycompany.jevent.model.*;
import com.mycompany.jevent.controller.*;
/** Form pendaftaran: calon peserta mengisi data diri untuk mengikuti sebuah event. */
public final class FormPendaftaran {

    private FormPendaftaran() { }

    /**
     * Menampilkan form pendaftaran untuk event tertentu.
     *
     * @return true kalau peserta berhasil didaftarkan
     */
    public static boolean tampil(Event event, EventManager manager) {
        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama lengkap");
        TextField tfEmail = new TextField();
        tfEmail.setPromptText("contoh: nama@email.com");
        TextField tfHp = new TextField();
        tfHp.setPromptText("contoh: 081234567890");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.setPadding(new Insets(14));
        form.addRow(0, new Label("Nama Lengkap"), tfNama);
        form.addRow(1, new Label("Email"), tfEmail);
        form.addRow(2, new Label("No. HP / WhatsApp"), tfHp);

        ButtonType tombolDaftar = new ButtonType("Daftar", ButtonBar.ButtonData.OK_DONE);
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Pendaftaran Peserta");
        dialog.setHeaderText("Daftar ke: " + event.getNama());
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(tombolDaftar, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(UiUtil.CSS);
        dialog.setResultConverter(tombol -> tombol == tombolDaftar);

        // Validasi saat tombol Daftar ditekan. Kalau salah, event di-consume supaya form tetap terbuka.
        Button btnDaftar = (Button) dialog.getDialogPane().lookupButton(tombolDaftar);
        btnDaftar.addEventFilter(ActionEvent.ACTION, ev -> {
            String error = Peserta.cekInput(tfNama.getText(), tfEmail.getText(), tfHp.getText());
            if (error != null) {
                UiUtil.peringatan("Data Tidak Valid", error);
                ev.consume();
                return;
            }
            Peserta peserta = new Peserta(event.getNama(), event.getTanggal(), tfNama.getText().trim(),
                    tfEmail.getText().trim(), Peserta.bersihkanHp(tfHp.getText()), LocalDate.now());
            if (!manager.daftarkan(event, peserta)) {
                UiUtil.peringatan("Sudah Terdaftar", "Email ini sudah terdaftar di event ini.");
                ev.consume();
            }
        });

        boolean berhasil = dialog.showAndWait().orElse(false);
        if (berhasil) {
            UiUtil.info("Pendaftaran Berhasil", "Terima kasih, " + tfNama.getText().trim()
                    + "! Kamu terdaftar sebagai peserta \"" + event.getNama() + "\".");
        }
        return berhasil;
    }
}
