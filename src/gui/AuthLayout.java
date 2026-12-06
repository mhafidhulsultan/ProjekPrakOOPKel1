package gui;

import app.Main;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Barang;

/**
 * Kerangka layar autentikasi: panel kiri berisi identitas dan cuplikan katalog,
 * panel kanan berisi formulir.
 */
final class AuthLayout extends HBox {
    private static final int MAKS_ITEM_LEDGER = 3;

    AuthLayout(Main app, Node form) {
        getStyleClass().add("auth-root");
        VBox left = buildLeft(app);
        StackPane right = new StackPane(form);
        right.getStyleClass().add("auth-right");
        right.setPrefWidth(520);
        right.setMinWidth(480);
        right.setMaxWidth(560);
        right.setPadding(new Insets(40));
        HBox.setHgrow(left, Priority.ALWAYS);
        getChildren().addAll(left, right);
    }

    private VBox buildLeft(Main app) {
        Region mark = new Region();
        mark.getStyleClass().add("brand-mark");
        Label brand = new Label("ARMORY");
        brand.getStyleClass().add("auth-brand");
        Label brandMuted = new Label("MARKETPLACE");
        brandMuted.getStyleClass().add("auth-brand-muted");
        HBox brandRow = new HBox(8, mark, brand, brandMuted);
        brandRow.setAlignment(Pos.CENTER_LEFT);

        Label overline = new Label("Katalog dan transaksi");
        overline.getStyleClass().add("auth-overline");
        Label headline = new Label("Meja kerja untuk katalog perlengkapan taktis");
        headline.getStyleClass().add("auth-headline");
        headline.setWrapText(true);
        headline.setMaxWidth(440);
        Label tagline = new Label(
                "Kelola stok, keranjang, dan persetujuan transaksi dari satu aplikasi desktop");
        tagline.getStyleClass().add("auth-tagline");
        tagline.setWrapText(true);
        tagline.setMaxWidth(420);
        VBox copy = new VBox(8, overline, headline, tagline);
        VBox.setMargin(copy, new Insets(40, 0, 32, 0));

        VBox ledger = buildLedger(app);
        VBox.setVgrow(ledger, Priority.NEVER);

        Label footer = new Label("UAS Praktikum PBO · Kelompok 1");
        footer.getStyleClass().add("footer-note");

        VBox left = new VBox(0, brandRow, copy, ledger, UiKit.spacer(), footer);
        left.getStyleClass().add("auth-left");
        left.setPadding(new Insets(40));
        left.setMinWidth(480);
        left.setMaxWidth(Double.MAX_VALUE);
        return left;
    }

    private VBox buildLedger(Main app) {
        VBox panel = new VBox(0);
        panel.getStyleClass().add("ledger");
        panel.setMaxWidth(440);

        List<Barang> barang = app.getListBarang().getBarang();
        Label title = new Label("Katalog saat ini");
        title.getStyleClass().add("ledger-title");
        Label count = new Label(barang.size() + " item");
        count.getStyleClass().addAll("ledger-meta", "mono");
        HBox header = new HBox(8, title, UiKit.spacer(), count);
        header.getStyleClass().add("ledger-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 16, 12, 16));
        panel.getChildren().add(header);

        int tampil = Math.min(MAKS_ITEM_LEDGER, barang.size());
        for (int i = 0; i < tampil; i++) {
            if (i > 0) {
                panel.getChildren().add(hairline());
            }
            panel.getChildren().add(barisLedger(barang.get(i)));
        }
        if (barang.isEmpty()) {
            Label kosong = new Label("Katalog belum tersedia");
            kosong.getStyleClass().add("ledger-meta");
            kosong.setPadding(new Insets(12, 16, 12, 16));
            panel.getChildren().add(kosong);
        }

        int totalUnit = 0;
        for (Barang item : barang) {
            totalUnit += item.getStok();
        }
        Label total = new Label(barang.size() + " barang · " + totalUnit + " unit");
        total.getStyleClass().addAll("ledger-meta", "mono");
        HBox footer = new HBox(total);
        footer.getStyleClass().add("ledger-footer");
        footer.setAlignment(Pos.CENTER_LEFT);
        panel.getChildren().addAll(hairline(), footer);
        return panel;
    }

    private HBox barisLedger(Barang item) {
        Label id = new Label(item.getId());
        id.getStyleClass().addAll("ledger-id", "mono");
        id.setMinWidth(64);

        Label nama = new Label(item.getNama());
        nama.getStyleClass().add("ledger-name");
        Label meta = new Label(item.getKategori() + " · " + item.getKaliber());
        meta.getStyleClass().add("ledger-meta");
        VBox identity = new VBox(4, nama, meta);

        Label harga = new Label(Formats.rupiah(item.getHarga()));
        harga.getStyleClass().addAll("ledger-price", "mono");
        harga.setAlignment(Pos.CENTER_RIGHT);
        harga.setMinWidth(100);

        HBox row = new HBox(12, id, identity, harga);
        row.getStyleClass().add("ledger-row");
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(identity, Priority.ALWAYS);
        return row;
    }

    private Region hairline() {
        Region line = new Region();
        line.getStyleClass().add("hairline");
        return line;
    }
}
