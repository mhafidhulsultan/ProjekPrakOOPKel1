package gui;

import app.Main;
import driver.AdminDriver;
import exception.DataNotFoundException;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Barang;
import model.Invoice;
import model.Transaksi;
import service.LogEntry;

/**
 * Panel admin JavaFX untuk mengelola katalog dan menerima transaksi customer.
 */
public class AdminView extends javafx.scene.layout.BorderPane {
    private final Main app;
    private final AdminDriver driver;

    private final ObservableList<Barang> dataKatalog = FXCollections.observableArrayList();
    private final ObservableList<Transaksi> dataTransaksi = FXCollections.observableArrayList();
    private final ObservableList<LogEntry> dataLog = FXCollections.observableArrayList();
    private final TableView<Barang> tabelKatalog = new TableView<>();
    private final TableView<Transaksi> tabelTransaksi = new TableView<>();
    private final TableView<LogEntry> tabelLog = new TableView<>();
    private final TextField cariField = new TextField();
    private final ComboBox<String> filterStatus = new ComboBox<>(
            FXCollections.observableArrayList("Semua", "Menunggu", "Diterima"));
    private final ComboBox<String> filterLog = new ComboBox<>(
            FXCollections.observableArrayList("Semua", "Login & akun", "Katalog", "Keranjang", "Transaksi"));
    private final TextArea detailArea = new TextArea();
    private final Label statusKatalog = new Label();
    private final Label statusTransaksi = new Label();
    private final Label nilaiBarang = new Label("0");
    private final Label nilaiTransaksi = new Label("0");
    private final Label nilaiPending = new Label("0");
    private final Label nilaiPendapatan = new Label("Rp 0");
    private final Button editButton = new Button("Edit");
    private final Button hapusButton = new Button("Hapus");
    private final Button detailButton = new Button("Lihat detail");
    private final Button terimaButton = new Button("Terima transaksi");

    /**
     * Membuat panel admin.
     *
     * @param armory aplikasi induk untuk navigasi
     * @param app    controller utama
     * @param driver driver admin yang sedang aktif
     */
    public AdminView(ArmoryApp armory, Main app, AdminDriver driver) {
        this.app = app;
        this.driver = driver;
        getStyleClass().add("app-root");
        setTop(new VBox(UiKit.header("Panel Admin", driver.getAkun(), armory::logout), buildStatsBar()));
        setCenter(buildTabs());
        refreshSemua();
    }

    private VBox buildStatsBar() {
        HBox strip = new HBox(0,
                UiKit.statCard("Barang di katalog", nilaiBarang, false),
                UiKit.statDivider(),
                UiKit.statCard("Total transaksi", nilaiTransaksi, false),
                UiKit.statDivider(),
                UiKit.statCard("Menunggu persetujuan", nilaiPending, false),
                UiKit.statDivider(),
                UiKit.statCard("Pendapatan diterima", nilaiPendapatan, true));
        strip.getStyleClass().add("stats-strip");
        VBox wrapper = new VBox(strip);
        wrapper.setPadding(new Insets(16, 32, 8, 32));
        return wrapper;
    }

    private TabPane buildTabs() {
        TabPane tabs = new TabPane();
        tabs.getStyleClass().add("armory-tabs");
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        Tab tabKatalog = new Tab("Katalog barang", buildKatalogTab());
        Tab tabTransaksi = new Tab("Transaksi", buildTransaksiTab());
        Tab tabLog = new Tab("Log aktivitas", buildLogTab());
        tabs.getTabs().addAll(tabKatalog, tabTransaksi, tabLog);
        tabs.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldTab, newTab) -> refreshSemua());
        return tabs;
    }

    private VBox buildKatalogTab() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(16, 32, 24, 32));

        cariField.setPromptText("Cari barang");
        cariField.setPrefWidth(240);
        cariField.textProperty().addListener((observable, oldValue, newValue) -> refreshKatalog());

        Button reset = UiKit.button("Reset", "ghost-button");
        reset.setOnAction(event -> {
            cariField.clear();
            refreshKatalog();
        });
        Button tambah = UiKit.button("Tambah barang", "primary-button");
        tambah.setOnAction(event -> tambahBarang());

        HBox toolbar = new HBox(8,
                UiKit.titles("Manajemen katalog", "Tambah, ubah, dan hapus barang yang dijual"),
                UiKit.spacer(), cariField, reset, tambah);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        tabelKatalog.getColumns().setAll(List.of(
                UiKit.codeColumn("ID", Barang::getId, 108),
                UiKit.column("Nama", Barang::getNama, 240),
                UiKit.column("Kategori", Barang::getKategori, 120),
                UiKit.column("Kaliber", Barang::getKaliber, 120),
                UiKit.column("Harga", barang -> Formats.rupiah(barang.getHarga()), 152, Pos.CENTER_RIGHT, true),
                UiKit.column("Stok", barang -> String.valueOf(barang.getStok()), 80, Pos.CENTER_RIGHT, true)));
        tabelKatalog.setItems(dataKatalog);
        UiKit.styleTable(tabelKatalog, "Katalog tidak ditemukan");
        VBox.setVgrow(tabelKatalog, Priority.ALWAYS);

        editButton.getStyleClass().add("secondary-button");
        hapusButton.getStyleClass().add("danger-button");
        editButton.setDisable(true);
        hapusButton.setDisable(true);
        tabelKatalog.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    editButton.setDisable(newValue == null);
                    hapusButton.setDisable(newValue == null);
                });
        editButton.setOnAction(event -> editBarang());
        hapusButton.setOnAction(event -> hapusBarang());
        tabelKatalog.setRowFactory(table -> {
            TableRow<Barang> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    editBarang();
                }
            });
            return row;
        });

        statusKatalog.getStyleClass().add("status-info");
        HBox actions = new HBox(12, statusKatalog, UiKit.spacer(), editButton, hapusButton);
        actions.getStyleClass().add("action-bar");
        actions.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(toolbar, tabelKatalog, actions);
        return root;
    }

    private VBox buildTransaksiTab() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(16, 32, 24, 32));

        filterStatus.setValue("Semua");
        filterStatus.setOnAction(event -> refreshTransaksi());
        Button refresh = UiKit.button("Muat ulang", "ghost-button");
        refresh.setOnAction(event -> refreshSemua());

        HBox toolbar = new HBox(8,
                UiKit.titles("Transaksi masuk", "Tinjau dan setujui transaksi dari pelanggan"),
                UiKit.spacer(), filterStatus, refresh);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        tabelTransaksi.getColumns().setAll(List.of(
                UiKit.codeColumn("ID", Transaksi::getIdTransaksi, 104),
                UiKit.column("Tanggal", transaksi -> Formats.tanggal(transaksi.getTanggalTransaksi()),
                        160, Pos.CENTER_LEFT, true),
                UiKit.column("Pelanggan", transaksi -> transaksi.getAkun().getNamaLengkap(), 180),
                UiKit.column("Metode", transaksi -> transaksi.getPembayaran().getNamaMetode(), 120),
                UiKit.column("Total", transaksi -> Formats.rupiah(transaksi.hitungTotal()),
                        144, Pos.CENTER_RIGHT, true),
                UiKit.statusColumn("Status", Transaksi::isDiterima, 120)));
        tabelTransaksi.setItems(dataTransaksi);
        UiKit.styleTable(tabelTransaksi, "Belum ada transaksi");
        tabelTransaksi.setPrefHeight(280);
        VBox.setVgrow(tabelTransaksi, Priority.ALWAYS);

        Label detailTitle = new Label("Rincian transaksi");
        detailTitle.getStyleClass().add("section-title");
        detailArea.setEditable(false);
        detailArea.setWrapText(false);
        detailArea.setPrefRowCount(5);
        detailArea.setPromptText("Pilih transaksi untuk melihat rincian item");
        detailArea.getStyleClass().add("invoice-area");
        VBox detailPanel = new VBox(8, detailTitle, detailArea);

        detailButton.getStyleClass().add("secondary-button");
        terimaButton.getStyleClass().add("primary-button");
        detailButton.setDisable(true);
        terimaButton.setDisable(true);
        tabelTransaksi.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    detailButton.setDisable(newValue == null);
                    terimaButton.setDisable(newValue == null || newValue.isDiterima());
                    detailArea.setText(newValue == null ? "" : Formats.detailTransaksi(newValue));
                });
        detailButton.setOnAction(event -> lihatDetail());
        terimaButton.setOnAction(event -> terimaTransaksi());
        tabelTransaksi.setRowFactory(table -> {
            TableRow<Transaksi> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    lihatDetail();
                }
            });
            return row;
        });

        statusTransaksi.getStyleClass().add("status-info");
        HBox actions = new HBox(12, statusTransaksi, UiKit.spacer(), detailButton, terimaButton);
        actions.getStyleClass().add("action-bar");
        actions.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(toolbar, tabelTransaksi, detailPanel, actions);
        return root;
    }

    private VBox buildLogTab() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(16, 32, 24, 32));

        filterLog.setValue("Semua");
        filterLog.setOnAction(event -> refreshLog());
        Button refresh = UiKit.button("Muat ulang", "ghost-button");
        refresh.setOnAction(event -> refreshLog());

        HBox toolbar = new HBox(8,
                UiKit.titles("Log aktivitas", "Riwayat login, pengelolaan katalog, keranjang, dan transaksi"),
                UiKit.spacer(), filterLog, refresh);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        tabelLog.getColumns().setAll(List.of(
                UiKit.column("Waktu", entry -> Formats.tanggal(entry.getTimestamp()),
                        156, Pos.CENTER_LEFT, true),
                UiKit.column("Kategori", LogEntry::getCategory, 120),
                UiKit.column("Pengguna", LogEntry::getActor, 120, Pos.CENTER_LEFT, true),
                UiKit.codeColumn("Aksi", LogEntry::getAction, 168),
                UiKit.column("Keterangan", LogEntry::getDetail, 340)));
        tabelLog.setItems(dataLog);
        UiKit.styleTable(tabelLog, "Belum ada catatan log");
        VBox.setVgrow(tabelLog, Priority.ALWAYS);

        root.getChildren().addAll(toolbar, tabelLog);
        return root;
    }

    private void refreshSemua() {
        refreshKatalog();
        refreshTransaksi();
        refreshLog();
        updateStats();
    }

    private void refreshKatalog() {
        String keyword = cariField.getText();
        List<Barang> hasil = (keyword == null || keyword.isBlank())
                ? driver.getListBarang().getBarang()
                : driver.getListBarang().cariBarang(keyword);
        dataKatalog.setAll(hasil);
    }

    private void refreshTransaksi() {
        String filter = filterStatus.getValue();
        ArrayList<Transaksi> hasil = new ArrayList<>();
        for (Transaksi transaksi : driver.getListTransaksi()) {
            if ("Menunggu".equals(filter) && transaksi.isDiterima()) {
                continue;
            }
            if ("Diterima".equals(filter) && !transaksi.isDiterima()) {
                continue;
            }
            hasil.add(transaksi);
        }
        dataTransaksi.setAll(hasil);
    }

    private void refreshLog() {
        String kategori = filterLog.getValue();
        ArrayList<LogEntry> hasil = new ArrayList<>();
        for (LogEntry entry : driver.getRiwayatLog()) {
            if (kategori != null && !"Semua".equals(kategori) && !kategori.equals(entry.getCategory())) {
                continue;
            }
            hasil.add(entry);
        }
        dataLog.setAll(hasil);
    }

    private void updateStats() {
        nilaiBarang.setText(String.valueOf(driver.getListBarang().getBarang().size()));
        nilaiTransaksi.setText(String.valueOf(driver.getListTransaksi().size()));
        int pending = 0;
        double pendapatan = 0;
        for (Transaksi transaksi : driver.getListTransaksi()) {
            if (transaksi.isDiterima()) {
                pendapatan += transaksi.hitungTotal();
            } else {
                pending++;
            }
        }
        nilaiPending.setText(String.valueOf(pending));
        nilaiPendapatan.setText(Formats.rupiah(pendapatan));
    }

    private void tambahBarang() {
        if (!punyaAkses("TAMBAH_BARANG")) {
            return;
        }
        BarangDialog dialog = new BarangDialog(getScene().getWindow(), null);
        dialog.showAndWait().ifPresent(barang -> {
            try {
                driver.tambahBarang(barang);
                refreshSemua();
                tabelKatalog.getSelectionModel().select(barang);
                UiKit.setStatus(statusKatalog,
                        "Barang '" + barang.getNama() + "' berhasil ditambahkan.", true);
            } catch (RuntimeException e) {
                DialogUtil.error(getScene().getWindow(), "Gagal Menambah Barang", e.getMessage());
            }
        });
    }

    private void editBarang() {
        Barang selected = tabelKatalog.getSelectionModel().getSelectedItem();
        if (selected == null || !punyaAkses("EDIT_BARANG")) {
            return;
        }
        BarangDialog dialog = new BarangDialog(getScene().getWindow(), selected);
        dialog.showAndWait().ifPresent(barang -> {
            try {
                driver.editBarang(barang.getId(), barang.getNama(), barang.getKategori(),
                        barang.getKaliber(), barang.getHarga(), barang.getStok());
                refreshSemua();
                tabelKatalog.getSelectionModel().select(selected);
                UiKit.setStatus(statusKatalog,
                        "Barang '" + barang.getNama() + "' berhasil diperbarui.", true);
            } catch (DataNotFoundException e) {
                DialogUtil.error(getScene().getWindow(), "Gagal Mengedit Barang", e.getMessage());
            } catch (RuntimeException e) {
                DialogUtil.error(getScene().getWindow(), "Gagal Mengedit Barang", e.getMessage());
            }
        });
    }

    private void hapusBarang() {
        Barang selected = tabelKatalog.getSelectionModel().getSelectedItem();
        if (selected == null || !punyaAkses("HAPUS_BARANG")) {
            return;
        }
        boolean yakin = DialogUtil.confirm(getScene().getWindow(), "Hapus Barang",
                "Hapus '" + selected.getNama() + "' (" + selected.getId() + ") dari katalog?");
        if (!yakin) {
            return;
        }
        try {
            driver.hapusBarang(selected.getId());
            refreshSemua();
            UiKit.setStatus(statusKatalog,
                    "Barang '" + selected.getNama() + "' berhasil dihapus.", true);
        } catch (DataNotFoundException e) {
            DialogUtil.error(getScene().getWindow(), "Gagal Menghapus Barang", e.getMessage());
        } catch (RuntimeException e) {
            DialogUtil.error(getScene().getWindow(), "Gagal Menghapus Barang", e.getMessage());
        }
    }

    private void lihatDetail() {
        Transaksi selected = tabelTransaksi.getSelectionModel().getSelectedItem();
        if (selected != null) {
            DialogUtil.detailTransaksi(getScene().getWindow(), selected);
        }
    }

    private void terimaTransaksi() {
        Transaksi selected = tabelTransaksi.getSelectionModel().getSelectedItem();
        if (selected == null || selected.isDiterima() || !punyaAkses("TERIMA_TRANSAKSI")) {
            return;
        }
        boolean yakin = DialogUtil.confirm(getScene().getWindow(), "Terima Transaksi",
                "Terima transaksi " + selected.getIdTransaksi() + " dari "
                        + selected.getAkun().getNamaLengkap() + "?\n"
                        + "Total: " + Formats.rupiah(selected.hitungTotal()) + "\n\n"
                        + "Invoice akan diterbitkan dan masuk ke riwayat belanja pelanggan.");
        if (!yakin) {
            return;
        }
        try {
            Invoice invoice = driver.terimaTransaksi(selected.getIdTransaksi());
            refreshSemua();
            UiKit.setStatus(statusTransaksi,
                    "Transaksi " + selected.getIdTransaksi() + " diterima. Invoice "
                            + invoice.getIdInvoice() + " diterbitkan.", true);
            DialogUtil.invoice(getScene().getWindow(), invoice);
        } catch (DataNotFoundException e) {
            DialogUtil.error(getScene().getWindow(), "Gagal Menerima Transaksi", e.getMessage());
        } catch (IllegalStateException e) {
            DialogUtil.error(getScene().getWindow(), "Transaksi Sudah Diterima", e.getMessage());
        } catch (RuntimeException e) {
            DialogUtil.error(getScene().getWindow(), "Gagal Menerima Transaksi", e.getMessage());
        }
    }

    private boolean punyaAkses(String permission) {
        boolean punya = app.getAuthService().memilikiAkses(driver.getAkun(), permission);
        if (!punya) {
            DialogUtil.error(getScene().getWindow(), "Akses Ditolak",
                    "Akun ini tidak memiliki hak akses " + permission + ".");
        }
        return punya;
    }
}
