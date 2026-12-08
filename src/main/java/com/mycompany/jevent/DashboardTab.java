package com.mycompany.jevent;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Map;

/**
 * Tab admin "Dashboard": ringkasan angka (jumlah event, kategori, peserta), grafik batang
 * sederhana per kategori/lokasi, dan daftar kegiatan terdekat. Hanya MEMBACA data dari EventManager.
 */
public class DashboardTab {
    private static final int JUMLAH_AKAN_DATANG = 5; // berapa kegiatan terdekat yang ditampilkan

    private final EventManager manager;
    private final ScrollPane view = new ScrollPane();

    public DashboardTab(EventManager manager) {
        this.manager = manager;

        long total = manager.getDaftarEvent().size();
        long mendatang = 0;                          // hitung event yang belum lewat
        for (Event e : manager.getDaftarEvent()) {
            if (!e.isSudahLewat()) {
                mendatang++;
            }
        }

        HBox stat = new HBox(14,
                kartuStat("Total Event", total),
                kartuStat("Akan Datang", mendatang),
                kartuStat("Sudah Selesai", total - mendatang),
                kartuStat("Jumlah Kategori", manager.getDaftarKategori().size()),
                kartuStat("Total Peserta", manager.getDaftarPeserta().size()));

        VBox perKategori = blokStatistik("Event per Kategori", manager.hitungPerKategori(), total);
        VBox perKota = blokStatistik("Event per Lokasi", manager.hitungPerKota(), total);
        HBox.setHgrow(perKategori, Priority.ALWAYS);
        HBox.setHgrow(perKota, Priority.ALWAYS);

        VBox isi = new VBox(20, stat, new HBox(24, perKategori, perKota), blokAkanDatang());
        isi.setPadding(new Insets(20));
        view.setContent(isi);
        view.setFitToWidth(true);
    }

    public Node getView() {
        return view;
    }

    private VBox blokAkanDatang() {
        VBox blok = new VBox(6, UiUtil.judulSeksi("Kegiatan yang Akan Datang"));
        if (manager.getMendatang(JUMLAH_AKAN_DATANG).isEmpty()) {
            blok.getChildren().add(new Label("Tidak ada kegiatan mendatang."));
        }
        for (Event e : manager.getMendatang(JUMLAH_AKAN_DATANG)) {
            blok.getChildren().add(new Label(UiUtil.FORMAT_TANGGAL.format(e.getTanggal())
                    + "  -  " + e.getNama() + " (" + e.getKota() + ")"
                    + "  |  Peserta: " + manager.jumlahPeserta(e)));
        }
        return blok;
    }

    private VBox kartuStat(String label, long nilai) {
        Label angka = new Label(String.valueOf(nilai));
        angka.getStyleClass().add("stat-angka");
        Label teks = new Label(label);
        teks.getStyleClass().add("stat-label");
        VBox kartu = new VBox(2, angka, teks);
        kartu.getStyleClass().add("kartu-stat");
        kartu.setAlignment(Pos.CENTER);
        kartu.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(kartu, Priority.ALWAYS);
        return kartu;
    }

    private VBox blokStatistik(String judul, Map<String, Long> data, long total) {
        VBox blok = new VBox(8, UiUtil.judulSeksi(judul));
        if (data.isEmpty()) {
            blok.getChildren().add(new Label("Belum ada data."));
        }
        for (Map.Entry<String, Long> en : data.entrySet()) {
            Label nama = new Label(en.getKey());
            nama.setPrefWidth(150);
            nama.setMinWidth(150);
            ProgressBar bar = new ProgressBar(total == 0 ? 0 : en.getValue() / (double) total);
            bar.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(bar, Priority.ALWAYS);
            HBox baris = new HBox(10, nama, bar, new Label(String.valueOf(en.getValue())));
            baris.setAlignment(Pos.CENTER_LEFT);
            blok.getChildren().add(baris);
        }
        return blok;
    }
}
