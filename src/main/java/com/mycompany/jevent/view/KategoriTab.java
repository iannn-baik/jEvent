package com.mycompany.jevent.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import com.mycompany.jevent.model.*;
import com.mycompany.jevent.controller.*;
/** Tab admin: menambah dan menghapus kategori event. */
public class KategoriTab {
    private final EventManager manager;
    private final ListView<String> daftar;
    private final TextField tfKategori = new TextField();
    private final VBox view;

    public KategoriTab(EventManager manager) {
        this.manager = manager;
        daftar = new ListView<>(manager.getDaftarKategori());
        VBox.setVgrow(daftar, Priority.ALWAYS);

        tfKategori.setPromptText("Nama kategori baru, contoh: Workshop Jepang");
        tfKategori.setOnAction(e -> tambahKategori());
        HBox.setHgrow(tfKategori, Priority.ALWAYS);

        Button btnTambah = new Button("Tambah Kategori");
        btnTambah.getStyleClass().add("tombol-utama");
        btnTambah.setOnAction(e -> tambahKategori());

        Button btnHapus = new Button("Hapus Kategori Terpilih");
        btnHapus.getStyleClass().add("tombol-bahaya");
        btnHapus.setOnAction(e -> hapusTerpilih());

        view = new VBox(12, UiUtil.judulSeksi("Manajemen Kategori"),
                new HBox(10, tfKategori, btnTambah), daftar, btnHapus);
        view.setPadding(new Insets(20));
        view.setMaxWidth(560);
    }

    public Node getView() {
        return view;
    }

    private void tambahKategori() {
        if (manager.tambahKategori(tfKategori.getText())) {
            tfKategori.clear();
        } else {
            UiUtil.peringatan("Kategori Tidak Valid", "Nama kategori kosong atau sudah ada.");
        }
    }

    private void hapusTerpilih() {
        String dipilih = daftar.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            UiUtil.peringatan("Belum Memilih", "Pilih dulu kategori yang ingin dihapus.");
        } else if (manager.kategoriDipakai(dipilih)) {
            UiUtil.peringatan("Kategori Masih Dipakai", "Kategori \"" + dipilih
                    + "\" masih dipakai oleh event. Ubah atau hapus event tersebut terlebih dahulu.");
        } else {
            manager.hapusKategori(dipilih);
        }
    }
}
