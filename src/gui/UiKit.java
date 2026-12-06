package gui;

import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
        Label brand = new Label("ARMORY");
        brand.getStyleClass().add("brand");
        Label brandAccent = new Label("MARKETPLACE");
        brandAccent.getStyleClass().add("brand-accent");
        HBox brandRow = new HBox(8, brand, brandAccent);
        brandRow.setAlignment(Pos.BASELINE_LEFT);

        Label panel = new Label(panelTitle);
        panel.getStyleClass().add("header-subtitle");
        VBox titles = new VBox(2, brandRow, panel);

        Label name = new Label(akun.getNamaLengkap());
        name.getStyleClass().add("user-name");
        Label username = new Label("@" + akun.getUsername());
        username.getStyleClass().add("user-meta");
        VBox identity = new VBox(2, name, username);
        identity.setAlignment(Pos.CENTER_RIGHT);

        Label role = new Label(akun.getRole());
        role.getStyleClass().add("role-badge");

        Button logout = new Button("Keluar");
        logout.getStyleClass().add("ghost-button");
        logout.setOnAction(event -> onLogout.run());

        HBox header = new HBox(16, titles, spacer(), identity, role, logout);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("app-header");
        header.setPadding(new Insets(16, 28, 16, 28));
        return header;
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
        return new VBox(2, judul, sub);
    }

    /**
     * Membuat kartu statistik dengan label nilai yang dapat diperbarui.
     *
     * @param caption    keterangan statistik
     * @param value      label nilai yang akan diubah oleh layar
     * @param valueStyle style class tambahan untuk nilai
     * @return kartu statistik
     */
    static VBox statCard(String caption, Label value, String valueStyle) {
        value.getStyleClass().addAll("stat-value", valueStyle);
        Label label = new Label(caption);
        label.getStyleClass().add("stat-label");
        VBox card = new VBox(2, value, label);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(12, 18, 12, 18));
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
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
        table.getStyleClass().add("armory-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label placeholder = new Label("Belum ada data.");
        placeholder.getStyleClass().add("muted");
        table.setPlaceholder(placeholder);
    }

    /**
     * Membuat kolom tabel berbasis teks.
     *
     * @param <T>      tipe baris
     * @param title    judul kolom
     * @param getter   pengambil nilai teks
     * @param width    lebar awal kolom
     * @param alignment perataan sel
     * @return kolom tabel
     */
    static <T> TableColumn<T, String> column(String title, Function<T, String> getter,
                                             double width, Pos alignment) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new ReadOnlyStringWrapper(getter.apply(data.getValue())));
        column.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setAlignment(alignment);
            }
        });
        column.setPrefWidth(width);
        return column;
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
     * Membuat kolom status dengan badge berwarna.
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
                Boolean.TRUE.equals(accepted.apply(data.getValue())) ? "DITERIMA" : "MENUNGGU"));
        column.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label badge = new Label(item);
                badge.getStyleClass().addAll("badge",
                        "DITERIMA".equals(item) ? "badge-accepted" : "badge-pending");
                setGraphic(badge);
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
