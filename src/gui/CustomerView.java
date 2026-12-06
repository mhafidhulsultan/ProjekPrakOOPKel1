package gui;

import app.Main;
import driver.CustomerDriver;
import exception.DataNotFoundException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Barang;
import model.Invoice;
import model.Transaksi;

/**
 * Panel customer JavaFX untuk katalog, keranjang, status transaksi, dan riwayat invoice.
 */
public class CustomerView extends BorderPane {
    private final Main app;
    private final CustomerDriver driver;

    private final ObservableList<Barang> dataKatalog = FXCollections.observableArrayList();
    private final ObservableList<Barang> dataKeranjang = FXCollections.observableArrayList();
    private final ObservableList<Transaksi> dataStatus = FXCollections.observableArrayList();
    private final ObservableList<Invoice> dataInvoice = FXCollections.observableArrayList();

    private final TableView<Barang> tabelKatalog = new TableView<>();
    private final TableView<Barang> tabelKeranjang = new TableView<>();
    private final TableView<Transaksi> tabelStatus = new TableView<>();
    private final ListView<Invoice> daftarInvoice = new ListView<>();
    private final TextArea detailInvoice = new TextArea();

    private final TextField cariField = new TextField();
    private final Spinner<Integer> jumlahSpinner = new Spinner<>(1, 1, 1);
    private final Label infoPilihan = new Label("Pilih barang dari katalog");
    private final Label statusKatalog = new Label();
    private final Label statusKeranjang = new Label();
    private final Label totalKeranjang = new Label("Rp 0");
    private final Label nilaiKeranjang = new Label("0");
    private final Label nilaiTotal = new Label("Rp 0");
    private final Label nilaiInvoice = new Label("0");

    private final Button tambahButton = new Button("Tambah ke keranjang");
    private final Button ubahButton = new Button("Ubah jumlah");
    private final Button hapusButton = new Button("Hapus item");
    private final Button kosongkanButton = new Button("Kosongkan");
    private final Button checkoutButton = new Button("Checkout");

    /**
     * Membuat panel customer.
     *
     * @param armory aplikasi induk untuk navigasi
     * @param app    controller utama
     * @param driver driver customer yang sedang aktif
     */
    public CustomerView(ArmoryApp armory, Main app, CustomerDriver driver) {
        this.app = app;
        this.driver = driver;
        getStyleClass().add("app-root");
        setTop(new VBox(UiKit.header("Panel Customer", driver.getAkun(), armory::logout), buildStatsBar()));
        setCenter(buildTabs());
        refreshSemua();
    }

    private VBox buildStatsBar() {
        HBox strip = new HBox(0,
                UiKit.statCard("Item di keranjang", nilaiKeranjang, false),
                UiKit.statDivider(),
                UiKit.statCard("Total keranjang", nilaiTotal, true),
                UiKit.statDivider(),
                UiKit.statCard("Invoice selesai", nilaiInvoice, false));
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
        Tab tabKeranjang = new Tab("Keranjang", buildKeranjangTab());
        Tab tabStatus = new Tab("Status transaksi", buildStatusTab());
        Tab tabRiwayat = new Tab("Riwayat belanja", buildRiwayatTab());
        tabs.getTabs().addAll(tabKatalog, tabKeranjang, tabStatus, tabRiwayat);
        tabs.getSelectionModel().selectedItemProperty().addListener((observable, oldTab, newTab) -> {
            if (newTab == tabKatalog) {
                refreshKatalog();
            } else if (newTab == tabKeranjang) {
                refreshKeranjang();
            } else if (newTab == tabStatus) {
                refreshStatus();
            } else if (newTab == tabRiwayat) {
                refreshRiwayat();
            }
            updateStats();
        });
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

        HBox toolbar = new HBox(8,
                UiKit.titles("Katalog barang", "Pilih perlengkapan taktis lalu tambahkan ke keranjang"),
                UiKit.spacer(), cariField, reset);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        tabelKatalog.getColumns().setAll(List.of(
                UiKit.codeColumn("ID", Barang::getId, 108),
                UiKit.column("Nama", Barang::getNama, 250),
                UiKit.column("Kategori", Barang::getKategori, 128),
                UiKit.column("Kaliber", Barang::getKaliber, 128),
                UiKit.column("Harga", barang -> Formats.rupiah(barang.getHarga()), 152, Pos.CENTER_RIGHT, true),
                UiKit.column("Stok", barang -> String.valueOf(barang.getStok()), 80, Pos.CENTER_RIGHT, true)));
        tabelKatalog.setItems(dataKatalog);
        UiKit.styleTable(tabelKatalog, "Katalog tidak ditemukan");
        VBox.setVgrow(tabelKatalog, Priority.ALWAYS);
        tabelKatalog.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> perbaruiPilihanKatalog());

        infoPilihan.getStyleClass().add("muted");
        infoPilihan.setMaxWidth(420);
        Label jumlahLabel = new Label("Jumlah");
        jumlahLabel.getStyleClass().add("field-label");
        jumlahSpinner.setPrefWidth(88);
        jumlahSpinner.setEditable(false);
        tambahButton.getStyleClass().add("primary-button");
        tambahButton.setDisable(true);
        tambahButton.setOnAction(event -> tambahKeKeranjang());

        statusKatalog.getStyleClass().add("status-info");
        HBox actions = new HBox(12, statusKatalog, UiKit.spacer(),
                infoPilihan, jumlahLabel, jumlahSpinner, tambahButton);
        actions.getStyleClass().add("action-bar");
        actions.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(toolbar, tabelKatalog, actions);
        return root;
    }

    private VBox buildKeranjangTab() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(16, 32, 24, 32));

        Button refresh = UiKit.button("Muat ulang", "ghost-button");
        refresh.setOnAction(event -> refreshKeranjang());
        HBox toolbar = new HBox(8,
                UiKit.titles("Keranjang belanja", "Periksa jumlah barang sebelum checkout"),
                UiKit.spacer(), refresh);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        tabelKeranjang.getColumns().setAll(List.of(
                UiKit.codeColumn("ID", Barang::getId, 108),
                UiKit.column("Nama", Barang::getNama, 280),
                UiKit.column("Harga", barang -> Formats.rupiah(barang.getHarga()), 152, Pos.CENTER_RIGHT, true),
                UiKit.column("Jumlah", barang -> String.valueOf(barang.getStok()), 88, Pos.CENTER_RIGHT, true),
                UiKit.column("Subtotal", barang -> Formats.rupiah(barang.getHarga() * barang.getStok()),
                        160, Pos.CENTER_RIGHT, true)));
        tabelKeranjang.setItems(dataKeranjang);
        UiKit.styleTable(tabelKeranjang, "Keranjang masih kosong");
        VBox.setVgrow(tabelKeranjang, Priority.ALWAYS);

        ubahButton.getStyleClass().add("secondary-button");
        hapusButton.getStyleClass().add("danger-button");
        kosongkanButton.getStyleClass().add("ghost-button");
        checkoutButton.getStyleClass().add("primary-button");
        ubahButton.setDisable(true);
        hapusButton.setDisable(true);
        tabelKeranjang.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    ubahButton.setDisable(newValue == null);
                    hapusButton.setDisable(newValue == null);
                });
        ubahButton.setOnAction(event -> ubahJumlah());
        hapusButton.setOnAction(event -> hapusItem());
        kosongkanButton.setOnAction(event -> kosongkanKeranjang());
        checkoutButton.setOnAction(event -> checkout());

        Label totalCaption = new Label("Total belanja");
        totalCaption.getStyleClass().add("total-caption");
        totalKeranjang.getStyleClass().add("total-label");
        VBox totalBox = new VBox(4, totalCaption, totalKeranjang);
        totalBox.setAlignment(Pos.CENTER_RIGHT);

        statusKeranjang.getStyleClass().add("status-info");
        HBox actions = new HBox(12, statusKeranjang, UiKit.spacer(),
                totalBox, ubahButton, hapusButton, kosongkanButton, checkoutButton);
        actions.getStyleClass().add("action-bar");
        actions.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(toolbar, tabelKeranjang, actions);
        return root;
    }

    private VBox buildStatusTab() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(16, 32, 24, 32));

        Button refresh = UiKit.button("Muat ulang", "ghost-button");
        refresh.setOnAction(event -> refreshStatus());
        HBox toolbar = new HBox(8,
                UiKit.titles("Status transaksi", "Pantau transaksi yang menunggu persetujuan admin"),
                UiKit.spacer(), refresh);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        tabelStatus.getColumns().setAll(List.of(
                UiKit.codeColumn("ID", Transaksi::getIdTransaksi, 104),
                UiKit.column("Tanggal", transaksi -> Formats.tanggal(transaksi.getTanggalTransaksi()),
                        160, Pos.CENTER_LEFT, true),
                UiKit.column("Metode", transaksi -> transaksi.getPembayaran().getNamaMetode(), 132),
                UiKit.column("Total", transaksi -> Formats.rupiah(transaksi.hitungTotal()),
                        152, Pos.CENTER_RIGHT, true),
                UiKit.statusColumn("Status", Transaksi::isDiterima, 120)));
        tabelStatus.setItems(dataStatus);
        UiKit.styleTable(tabelStatus, "Belum ada transaksi");
        VBox.setVgrow(tabelStatus, Priority.ALWAYS);

        Label info = new Label("Transaksi berstatus Menunggu berubah menjadi Diterima setelah disetujui admin. "
                + "Invoice tersedia di tab Riwayat belanja.");
        info.getStyleClass().add("muted");
        info.setWrapText(true);

        root.getChildren().addAll(toolbar, tabelStatus, info);
        return root;
    }

    private VBox buildRiwayatTab() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(16, 32, 24, 32));

        Button refresh = UiKit.button("Muat ulang", "ghost-button");
        refresh.setOnAction(event -> refreshRiwayat());
        HBox toolbar = new HBox(8,
                UiKit.titles("Riwayat belanja", "Invoice diterbitkan setelah admin menerima transaksi"),
                UiKit.spacer(), refresh);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Label listTitle = new Label("Daftar invoice");
        listTitle.getStyleClass().add("section-title");
        daftarInvoice.setItems(dataInvoice);
        daftarInvoice.setPlaceholder(new Label("Belum ada transaksi selesai"));
        daftarInvoice.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Invoice item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Label id = new Label(item.getIdInvoice());
                id.getStyleClass().addAll("list-title", "mono", "code-cell");
                Label meta = new Label(Formats.tanggal(item.getTanggalCetak()) + " · "
                        + Formats.rupiah(item.getTransaksi().hitungTotal()));
                meta.getStyleClass().addAll("list-meta", "mono");
                setGraphic(new VBox(4, id, meta));
                setText(null);
            }
        });
        daftarInvoice.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> tampilkanInvoice(newValue));
        VBox.setVgrow(daftarInvoice, Priority.ALWAYS);
        VBox left = new VBox(8, listTitle, daftarInvoice);

        Label detailTitle = new Label("Detail invoice");
        detailTitle.getStyleClass().add("section-title");
        detailInvoice.setEditable(false);
        detailInvoice.setWrapText(false);
        detailInvoice.getStyleClass().add("invoice-area");
        detailInvoice.setPromptText("Pilih invoice");
        VBox.setVgrow(detailInvoice, Priority.ALWAYS);
        VBox right = new VBox(8, detailTitle, detailInvoice);

        SplitPane split = new SplitPane(left, right);
        split.setDividerPositions(0.36);
        VBox.setVgrow(split, Priority.ALWAYS);

        root.getChildren().addAll(toolbar, split);
        return root;
    }

    private void refreshSemua() {
        refreshKatalog();
        refreshKeranjang();
        refreshStatus();
        refreshRiwayat();
        updateStats();
    }

    private void refreshKatalog() {
        String keyword = cariField.getText();
        List<Barang> hasil = (keyword == null || keyword.isBlank())
                ? driver.lihatDaftarBarang()
                : driver.cariBarang(keyword);
        dataKatalog.setAll(hasil);
        perbaruiPilihanKatalog();
    }

    private void refreshKeranjang() {
        dataKeranjang.setAll(driver.getKeranjang().getBarang());
        totalKeranjang.setText(Formats.rupiah(driver.getKeranjang().hitungTotal()));
        boolean kosong = driver.getKeranjang().isKosong();
        checkoutButton.setDisable(kosong);
        kosongkanButton.setDisable(kosong);
        ubahButton.setDisable(true);
        hapusButton.setDisable(true);
    }

    private void refreshStatus() {
        dataStatus.clear();
        List<Transaksi> semua = driver.lihatTransaksiSaya();
        for (int i = semua.size() - 1; i >= 0; i--) {
            dataStatus.add(semua.get(i));
        }
    }

    private void refreshRiwayat() {
        dataInvoice.clear();
        List<Invoice> semua = driver.lihatHistoryBelanja();
        for (int i = semua.size() - 1; i >= 0; i--) {
            dataInvoice.add(semua.get(i));
        }
        if (dataInvoice.isEmpty()) {
            detailInvoice.setText("Belum ada transaksi selesai. Invoice muncul setelah admin menerima transaksi Anda.");
        } else {
            daftarInvoice.getSelectionModel().selectFirst();
            tampilkanInvoice(daftarInvoice.getSelectionModel().getSelectedItem());
        }
    }

    private void updateStats() {
        int jumlahItem = 0;
        for (Barang item : driver.getKeranjang().getBarang()) {
            jumlahItem += item.getStok();
        }
        nilaiKeranjang.setText(String.valueOf(jumlahItem));
        nilaiTotal.setText(Formats.rupiah(driver.getKeranjang().hitungTotal()));
        nilaiInvoice.setText(String.valueOf(driver.lihatHistoryBelanja().size()));
    }

    private void perbaruiPilihanKatalog() {
        Barang selected = tabelKatalog.getSelectionModel().getSelectedItem();
        if (selected == null) {
            infoPilihan.setText("Pilih barang dari katalog");
            tambahButton.setDisable(true);
            jumlahSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1, 1));
            return;
        }
        int diKeranjang = jumlahDiKeranjang(selected.getId());
        int sisa = selected.getStok() - diKeranjang;
        String info = selected.getNama() + " · stok " + selected.getStok();
        if (diKeranjang > 0) {
            info += " · " + diKeranjang + " di keranjang";
        }
        infoPilihan.setText(info);
        if (sisa <= 0) {
            tambahButton.setDisable(true);
            jumlahSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1, 1));
        } else {
            tambahButton.setDisable(false);
            jumlahSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, sisa, 1));
        }
    }

    private int jumlahDiKeranjang(String idBarang) {
        for (Barang item : driver.getKeranjang().getBarang()) {
            if (item.getId().equalsIgnoreCase(idBarang)) {
                return item.getStok();
            }
        }
        return 0;
    }

    private void tambahKeKeranjang() {
        Barang selected = tabelKatalog.getSelectionModel().getSelectedItem();
        if (selected == null || !punyaAkses("KELOLA_KERANJANG")) {
            return;
        }
        int jumlah = jumlahSpinner.getValue();
        try {
            driver.tambahKeKeranjang(selected.getId(), jumlah);
            refreshSemua();
            tabelKatalog.getSelectionModel().select(selected);
            perbaruiPilihanKatalog();
            UiKit.setStatus(statusKatalog,
                    jumlah + " x " + selected.getNama() + " ditambahkan ke keranjang.", true);
        } catch (DataNotFoundException e) {
            DialogUtil.error(getScene().getWindow(), "Gagal Menambah ke Keranjang", e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            DialogUtil.error(getScene().getWindow(), "Gagal Menambah ke Keranjang", e.getMessage());
        }
    }

    private void ubahJumlah() {
        Barang selected = tabelKeranjang.getSelectionModel().getSelectedItem();
        if (selected == null || !punyaAkses("KELOLA_KERANJANG")) {
            return;
        }
        int stokKatalog = 0;
        for (Barang item : driver.lihatDaftarBarang()) {
            if (item.getId().equalsIgnoreCase(selected.getId())) {
                stokKatalog = item.getStok();
                break;
            }
        }
        TextInputDialog dialog = new TextInputDialog(String.valueOf(selected.getStok()));
        dialog.initOwner(getScene().getWindow());
        dialog.setTitle("Ubah Jumlah");
        dialog.setHeaderText("Ubah jumlah " + selected.getNama());
        dialog.setContentText("Jumlah baru (maksimal " + stokKatalog + "):");
        Css.apply(dialog.getDialogPane());
        dialog.showAndWait().ifPresent(input -> {
            try {
                int jumlah = Integer.parseInt(input.trim());
                driver.ubahJumlahKeranjang(selected.getId(), jumlah);
                refreshSemua();
                UiKit.setStatus(statusKeranjang,
                        "Jumlah " + selected.getNama() + " diubah menjadi " + jumlah + ".", true);
            } catch (NumberFormatException e) {
                DialogUtil.error(getScene().getWindow(), "Jumlah Tidak Valid", "Jumlah harus berupa angka.");
            } catch (DataNotFoundException e) {
                DialogUtil.error(getScene().getWindow(), "Gagal Mengubah Jumlah", e.getMessage());
            } catch (IllegalArgumentException e) {
                DialogUtil.error(getScene().getWindow(), "Gagal Mengubah Jumlah", e.getMessage());
            }
        });
    }

    private void hapusItem() {
        Barang selected = tabelKeranjang.getSelectionModel().getSelectedItem();
        if (selected == null || !punyaAkses("KELOLA_KERANJANG")) {
            return;
        }
        boolean yakin = DialogUtil.confirm(getScene().getWindow(), "Hapus Item",
                "Hapus '" + selected.getNama() + "' dari keranjang?");
        if (!yakin) {
            return;
        }
        driver.hapusDariKeranjang(selected.getId());
        refreshSemua();
        UiKit.setStatus(statusKeranjang, "'" + selected.getNama() + "' dihapus dari keranjang.", true);
    }

    private void kosongkanKeranjang() {
        if (driver.getKeranjang().isKosong() || !punyaAkses("KELOLA_KERANJANG")) {
            return;
        }
        boolean yakin = DialogUtil.confirm(getScene().getWindow(), "Kosongkan Keranjang",
                "Hapus semua barang dari keranjang?");
        if (!yakin) {
            return;
        }
        driver.kosongkanKeranjang();
        refreshSemua();
        UiKit.setStatus(statusKeranjang, "Keranjang dikosongkan.", true);
    }

    private void checkout() {
        if (driver.getKeranjang().isKosong()) {
            DialogUtil.info(getScene().getWindow(), "Keranjang Kosong",
                    "Keranjang masih kosong. Tambahkan barang sebelum checkout.");
            return;
        }
        if (!punyaAkses("CHECKOUT")) {
            return;
        }
        PaymentDialog dialog = new PaymentDialog(getScene().getWindow(), driver.getKeranjang().hitungTotal());
        dialog.showAndWait().ifPresent(pembayaran -> {
            try {
                Transaksi transaksi = driver.checkout(pembayaran);
                refreshSemua();
                DialogUtil.info(getScene().getWindow(), "Checkout Berhasil",
                        "Transaksi " + transaksi.getIdTransaksi() + " berhasil dibuat.\n"
                                + "Total: " + Formats.rupiah(transaksi.hitungTotal()) + "\n"
                                + "Metode: " + transaksi.getPembayaran().getNamaMetode() + "\n\n"
                                + "Transaksi menunggu persetujuan admin. Invoice akan muncul di tab Riwayat Belanja.");
            } catch (DataNotFoundException e) {
                DialogUtil.error(getScene().getWindow(), "Checkout Gagal", e.getMessage());
            } catch (IllegalStateException | IllegalArgumentException e) {
                DialogUtil.error(getScene().getWindow(), "Checkout Gagal", e.getMessage());
            }
        });
    }

    private void tampilkanInvoice(Invoice invoice) {
        if (invoice == null) {
            detailInvoice.setText("Pilih invoice untuk melihat rinciannya");
        } else {
            detailInvoice.setText(invoice.formatInvoice());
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
