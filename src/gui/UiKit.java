package gui;

import java.util.Locale;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.Akun;

/**
 * Kumpulan komponen dan helper visual yang dipakai ulang oleh layar admin
 * dan customer agar tampilan JavaFX konsisten.
 */
final class UiKit {
    private UiKit() {
    }

    /**
     * Membuat header aplikasi dengan identitas pengguna dan tombol keluar.
     *
     * @param panelTitle judul panel peran
     * @param akun       akun yang sedang aktif
     * @param onLogout   aksi logout
     * @return header aplikasi
     */
    static HBox header(String panelTitle, Akun akun, Runnable onLogout) {
        Region mark = new Region();
        mark.getStyleClass().add("brand-mark");
        Label brand = new Label("ARMORY");
        brand.getStyleClass().add("brand");
        Label brandMuted = new Label("MARKETPLACE");
        brandMuted.getStyleClass().add("brand-muted");
        HBox brandRow = new HBox(8, mark, brand, brandMuted);
        brandRow.setAlignment(Pos.CENTER_LEFT);

        Label panel = new Label(panelTitle);
        panel.getStyleClass().add("header-subtitle");
        VBox titles = new VBox(4, brandRow, panel);

        Label name = new Label(akun.getNamaLengkap());
        name.getStyleClass().add("user-name");
        Label username = new Label("@" + akun.getUsername());
        username.getStyleClass().add("user-meta");
        VBox identity = new VBox(4, name, username);
        identity.setAlignment(Pos.CENTER_RIGHT);

        Label role = new Label(roleLabel(akun));
        role.getStyleClass().add("role-label");

        Region divider = new Region();
        divider.getStyleClass().add("header-divider");

        Button logout = new Button("Keluar");
        logout.getStyleClass().add("ghost-button");
        logout.setOnAction(event -> onLogout.run());

        HBox header = new HBox(16, titles, spacer(), identity, divider, role, logout);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("app-header");
        header.setPadding(new Insets(16, 32, 16, 32));
        return header;
    }

    private static String roleLabel(Akun akun) {
        String role = akun.getRole();
        if (role == null || role.isBlank()) {
            return "";
        }
        String lower = role.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    /**
     * Membuat spacer fleksibel untuk HBox maupun VBox.
     *
     * @return region kosong yang dapat tumbuh
     */
    static Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        VBox.setVgrow(region, Priority.ALWAYS);
        return region;
    }

    /**
     * Membuat judul layar beserta subjudulnya.
     *
     * @param title    judul utama
     * @param subtitle keterangan pendukung
     * @return kontainer judul
     */
    static VBox titles(String title, String subtitle) {
        Label judul = new Label(title);
        judul.getStyleClass().add("screen-title");
        Label sub = new Label(subtitle);
        sub.getStyleClass().add("muted");
        return new VBox(4, judul, sub);
    }

    /**
     * Membuat satu sel statistik untuk strip angka.
     *
     * @param caption keterangan statistik
     * @param value   label nilai yang akan diubah oleh layar
     * @param accent  {@code true} untuk menonjolkan satu angka utama
     * @return sel statistik
     */
    static VBox statCard(String caption, Label value, boolean accent) {
        value.getStyleClass().add("stat-value");
        if (accent) {
            value.getStyleClass().add("stat-accent");
        }
        Label label = new Label(caption);
        label.getStyleClass().add("stat-label");
        VBox card = new VBox(4, value, label);
        card.getStyleClass().add("stat-card");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    /**
     * Membuat garis pemisah vertikal di antara sel statistik.
     *
     * @return region setinggi strip
     */
    static Region statDivider() {
        Region region = new Region();
        region.getStyleClass().add("stat-divider");
        region.setMinWidth(1);
        region.setPrefWidth(1);
        region.setMaxWidth(1);
        region.setMaxHeight(Double.MAX_VALUE);
        return region;
    }

    /**
     * Membuat satu baris formulir dengan label di atas kontrol.
     *
     * @param labelText teks label
     * @param control   kontrol input
     * @return kontainer baris formulir
     */
    static VBox field(String labelText, Node control) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        if (control instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        VBox box = new VBox(4, label, control);
        box.setFillWidth(true);
        return box;
    }

    /**
     * Membuat tombol dengan style class tertentu.
     *
     * @param text       teks tombol
     * @param styleClass style class tombol
     * @return tombol baru
     */
    static Button button(String text, String styleClass) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        return button;
    }

    /**
     * Menerapkan pengaturan dasar pada tabel.
     *
     * @param table tabel yang akan ditata
     */
    static void styleTable(TableView<?> table) {
        styleTable(table, "Belum ada data");
    }

    /**
     * Menerapkan pengaturan dasar pada tabel beserta teks placeholder.
     *
     * @param table           tabel yang akan ditata
     * @param placeholderText teks saat tabel kosong
     */
    static void styleTable(TableView<?> table, String placeholderText) {
        table.getStyleClass().add("armory-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label placeholder = new Label(placeholderText);
        placeholder.getStyleClass().add("muted");
        table.setPlaceholder(placeholder);
    }

    /**
     * Membuat kolom tabel berbasis teks.
     *
     * @param <T>       tipe baris
     * @param title     judul kolom
     * @param getter    pengambil nilai teks
     * @param width     lebar awal kolom
     * @param alignment perataan sel
     * @param mono      {@code true} untuk angka atau kode dengan font mono
     * @return kolom tabel
     */
    static <T> TableColumn<T, String> column(String title, Function<T, String> getter,
                                             double width, Pos alignment, boolean mono) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new ReadOnlyStringWrapper(getter.apply(data.getValue())));
        column.setCellFactory(c -> {
            TableCell<T, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item);
                    setAlignment(alignment);
                }
            };
            if (mono) {
                cell.getStyleClass().add("mono");
            }
            return cell;
        });
        column.setPrefWidth(width);
        return column;
    }

    /**
     * Membuat kolom tabel berbasis teks.
     *
     * @param <T>       tipe baris
     * @param title     judul kolom
     * @param getter    pengambil nilai teks
     * @param width     lebar awal kolom
     * @param alignment perataan sel
     * @return kolom tabel
     */
    static <T> TableColumn<T, String> column(String title, Function<T, String> getter,
                                             double width, Pos alignment) {
        return column(title, getter, width, alignment, false);
    }

    /**
     * Membuat kolom tabel rata kiri.
     *
     * @param <T>    tipe baris
     * @param title  judul kolom
     * @param getter pengambil nilai teks
     * @param width  lebar awal kolom
     * @return kolom tabel
     */
    static <T> TableColumn<T, String> column(String title, Function<T, String> getter, double width) {
        return column(title, getter, width, Pos.CENTER_LEFT);
    }

    /**
     * Membuat kolom kode identitas dengan font mono dan aksen kuningan.
     *
     * @param <T>    tipe baris
     * @param title  judul kolom
     * @param getter pengambil teks kode
     * @param width  lebar awal kolom
     * @return kolom kode tabel
     */
    static <T> TableColumn<T, String> codeColumn(String title, Function<T, String> getter, double width) {
        TableColumn<T, String> column = column(title, getter, width, Pos.CENTER_LEFT, true);
        column.setCellFactory(c -> {
            TableCell<T, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item);
                    setAlignment(Pos.CENTER_LEFT);
                }
            };
            cell.getStyleClass().addAll("mono", "code-cell");
            return cell;
        });
        return column;
    }

    /**
     * Membuat kolom status dengan titik status dan label tenang.
     *
     * @param <T>      tipe baris
     * @param title    judul kolom
     * @param accepted penentu apakah baris sudah diterima
     * @param width    lebar awal kolom
     * @return kolom status
     */
    static <T> TableColumn<T, String> statusColumn(String title, Function<T, Boolean> accepted, double width) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                Boolean.TRUE.equals(accepted.apply(data.getValue())) ? "Diterima" : "Menunggu"));
        column.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                boolean diterima = "Diterima".equals(item);
                Region dot = new Region();
                dot.getStyleClass().addAll("status-dot", diterima ? "dot-accepted" : "dot-pending");
                Label text = new Label(item);
                text.getStyleClass().add("status-text");
                HBox box = new HBox(8, dot, text);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
                setText(null);
            }
        });
        column.setPrefWidth(width);
        return column;
    }

    /**
     * Menampilkan pesan status sementara pada label.
     *
     * @param label   label status
     * @param message pesan yang ditampilkan
     * @param success {@code true} untuk pesan sukses, {@code false} untuk kesalahan
     */
    static void setStatus(Label label, String message, boolean success) {
        label.setText(message == null ? "" : message);
        label.getStyleClass().removeAll("status-success", "status-error");
        label.getStyleClass().add(success ? "status-success" : "status-error");
        boolean visible = message != null && !message.isBlank();
        label.setVisible(visible);
        label.setManaged(visible);
    }
}
