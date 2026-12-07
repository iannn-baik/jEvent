package com.mycompany.jevent.view;

import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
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
import javafx.util.StringConverter;

import com.mycompany.jevent.model.*;
import com.mycompany.jevent.controller.*;
/** Tab admin: melihat dan menghapus peserta yang mendaftar, per event atau semua event. */
public class PesertaTab {
    private final EventManager manager;
    private final ComboBox<Event> cbEvent = new ComboBox<>();
    private final Label lblJumlah = new Label();
    private final TableView<Peserta> tabel = new TableView<>();
    private final FilteredList<Peserta> terfilter;
    private final VBox view;

    public PesertaTab(EventManager manager) {
        this.manager = manager;
        terfilter = new FilteredList<>(manager.getDaftarPeserta(), p -> true);

        cbEvent.setItems(manager.getDaftarEvent());
        cbEvent.setPromptText("Semua event");
        cbEvent.setPrefWidth(340);
        cbEvent.setConverter(new StringConverter<Event>() {
            @Override
            public String toString(Event e) {
                return e == null ? "" : e.getNama() + " (" + UiUtil.FORMAT_TANGGAL.format(e.getTanggal()) + ")";
            }

            @Override
            public Event fromString(String teks) {
                return null;
            }
        });
        cbEvent.valueProperty().addListener((obs, lama, baru) -> segarkan());

        Button btnSemua = new Button("Tampilkan Semua");
        btnSemua.setOnAction(e -> cbEvent.setValue(null));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox filter = new HBox(10, new Label("Event:"), cbEvent, btnSemua, spacer, lblJumlah);
        filter.setAlignment(Pos.CENTER_LEFT);

        UiUtil.tambahKolom(tabel, "Nama Peserta", Peserta::getNama);
        UiUtil.tambahKolom(tabel, "Email", Peserta::getEmail);
        UiUtil.tambahKolom(tabel, "No. HP", Peserta::getNoHp);
        UiUtil.tambahKolom(tabel, "Event", Peserta::getNamaEvent);
        UiUtil.tambahKolom(tabel, "Tgl Daftar", p -> UiUtil.FORMAT_TANGGAL.format(p.getTanggalDaftar()));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Belum ada peserta terdaftar"));
        SortedList<Peserta> urut = new SortedList<>(terfilter);
        urut.comparatorProperty().bind(tabel.comparatorProperty());
        tabel.setItems(urut);
        VBox.setVgrow(tabel, Priority.ALWAYS);

        Button btnHapus = new Button("Hapus Peserta Terpilih");
        btnHapus.getStyleClass().add("tombol-bahaya");
        btnHapus.setOnAction(e -> hapusTerpilih());
        HBox barisAksi = new HBox(btnHapus);
        barisAksi.setAlignment(Pos.CENTER_RIGHT);

        view = new VBox(12, UiUtil.judulSeksi("Peserta Terdaftar"), filter, tabel, barisAksi);
        view.setPadding(new Insets(16));
        segarkan();
    }

    public Node getView() {
        return view;
    }

    /** Menyaring tabel sesuai event yang dipilih (kosong = semua) dan memperbarui jumlahnya. */
    private void segarkan() {
        Event dipilih = cbEvent.getValue();
        terfilter.setPredicate(p -> dipilih == null || p.untukEvent(dipilih));
        lblJumlah.setText("Jumlah peserta: " + terfilter.size());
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
