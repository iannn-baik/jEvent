package com.mycompany.jevent;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Tab admin "Peserta Event": melihat siapa saja yang mendaftar, per event atau semua event,
 * dan menghapus peserta. Hanya mengurus TAMPILAN; datanya diambil dari EventManager.
 */
public class PesertaTab {
    private final EventManager manager;
    private final ComboBox<Event> cbEvent = new ComboBox<>();   // pilihan event (kosong = semua)
    private final Label lblJumlah = new Label();
    private final TableView<Peserta> tabel = new TableView<>();
    private final VBox view;

    public PesertaTab(EventManager manager) {
        this.manager = manager;

        // Pilihan event. Teks di dalam ComboBox diambil dari Event.toString()
        cbEvent.setItems(manager.getDaftarEvent());
        cbEvent.setPromptText("Semua event");
        cbEvent.setPrefWidth(340);
        cbEvent.setOnAction(e -> segarkan()); // ganti pilihan -> tabel dimuat ulang

        Button btnSemua = new Button("Tampilkan Semua");
        btnSemua.setOnAction(e -> cbEvent.setValue(null));

        Region spacer = new Region();         // pengisi ruang kosong supaya lblJumlah ke kanan
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox filter = new HBox(10, new Label("Event:"), cbEvent, btnSemua, spacer, lblJumlah);
        filter.setAlignment(Pos.CENTER_LEFT);

        // Kolom tabel: judul kolom + cara mengambil isinya dari object Peserta
        UiUtil.tambahKolom(tabel, "Nama Peserta", Peserta::getNama);
        UiUtil.tambahKolom(tabel, "Email", Peserta::getEmail);
        UiUtil.tambahKolom(tabel, "No. HP", Peserta::getNoHp);
        UiUtil.tambahKolom(tabel, "Event", Peserta::getNamaEvent);
        UiUtil.tambahKolom(tabel, "Tgl Daftar", p -> UiUtil.FORMAT_TANGGAL.format(p.getTanggalDaftar()));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Belum ada peserta terdaftar"));
        VBox.setVgrow(tabel, Priority.ALWAYS);

        Button btnHapus = new Button("Hapus Peserta Terpilih");
        btnHapus.getStyleClass().add("tombol-bahaya");
        btnHapus.setOnAction(e -> hapusTerpilih());
        HBox barisAksi = new HBox(btnHapus);
        barisAksi.setAlignment(Pos.CENTER_RIGHT);

        view = new VBox(12, UiUtil.judulSeksi("Peserta Terdaftar"), filter, tabel, barisAksi);
        view.setPadding(new Insets(16));
        segarkan(); // isi tabel pertama kali
    }

    public Node getView() {
        return view;
    }

    /** Mengisi ulang tabel sesuai event yang dipilih (kosong = semua) dan memperbarui jumlahnya. */
    private void segarkan() {
        List<Peserta> data = manager.getPeserta(cbEvent.getValue());
        tabel.setItems(FXCollections.observableArrayList(data));
        lblJumlah.setText("Jumlah peserta: " + data.size());
    }

    private void hapusTerpilih() {
        Peserta p = tabel.getSelectionModel().getSelectedItem();
        if (p == null) {
            UiUtil.peringatan("Belum Memilih", "Pilih dulu peserta yang ingin dihapus dari tabel.");
        } else if (UiUtil.konfirmasi("Konfirmasi Hapus", "Hapus peserta \"" + p.getNama() + "\"?")) {
            manager.hapusPeserta(p);
            segarkan();
        }
    }
}
