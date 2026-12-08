package com.mycompany.jevent;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/** Halaman admin: kerangka (header + tab). Isi tiap tab ada di class-nya masing-masing. */
public class AdminView {
    private final BorderPane view = new BorderPane();

    public AdminView(EventManager manager, Admin admin, Runnable keluar) {
        view.setTop(buatHeader(admin, keluar));
        view.setCenter(buatTabPane(manager));
    }

    public Node getView() {
        return view;
    }

    private HBox buatHeader(Admin admin, Runnable keluar) {
        Label judul = new Label("Dashboard Admin");
        judul.getStyleClass().add("judul-seksi");
        Label user = new Label("Masuk sebagai: " + admin.getUsername());
        Button btnKeluar = new Button("Logout");
        btnKeluar.setOnAction(e -> keluar.run());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(12, judul, spacer, user, btnKeluar);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 16, 10, 16));
        return bar;
    }

    private TabPane buatTabPane(EventManager manager) {
        Tab tabDashboard = new Tab("Dashboard", new DashboardTab(manager).getView());
        tabDashboard.setOnSelectionChanged(e -> {
            if (tabDashboard.isSelected()) {
                tabDashboard.setContent(new DashboardTab(manager).getView()); // segarkan statistik
            }
        });
        Tab tabEvent = new Tab("Tambah / Kelola Event", new EventTab(manager).getView());
        Tab tabPeserta = new Tab("Peserta Event", new PesertaTab(manager).getView());
        Tab tabKategori = new Tab("Manajemen Kategori", new KategoriTab(manager).getView());

        TabPane tabPane = new TabPane(tabDashboard, tabEvent, tabPeserta, tabKategori);
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tabPane;
    }
}
