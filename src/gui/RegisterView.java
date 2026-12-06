package gui;

import app.Main;
import exception.AuthException;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Customer;

/**
 * Layar registrasi customer baru.
 */
public class RegisterView extends StackPane {
    private final ArmoryApp armory;
    private final Main app;
    private final TextField usernameField = new TextField();
    private final TextField namaField = new TextField();
    private final TextField lisensiField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final PasswordField konfirmasiField = new PasswordField();
    private final Label errorLabel = new Label();
    private final Button daftarButton = new Button("DAFTAR");

    /**
     * Membuat layar registrasi.
     *
     * @param armory aplikasi induk untuk navigasi
     * @param app    controller utama
     */
    public RegisterView(ArmoryApp armory, Main app) {
        this.armory = armory;
        this.app = app;
        getStyleClass().add("login-root");
        setAlignment(Pos.CENTER);
        setPadding(new Insets(28));

        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setMaxWidth(500);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setPadding(new Insets(30, 38, 28, 38));

        Label eyebrow = new Label("PENDAFTARAN CUSTOMER");
        eyebrow.getStyleClass().add("eyebrow");
        Label title = new Label("Buat Akun Baru");
        title.getStyleClass().add("screen-title");
        Label subtitle = new Label("Akun customer dapat melihat katalog, mengelola keranjang, dan checkout.");
        subtitle.getStyleClass().add("muted");
        subtitle.setWrapText(true);

        usernameField.setPromptText("Username unik");
        namaField.setPromptText("Nama lengkap");
        lisensiField.setPromptText("Nomor lisensi (opsional)");
        passwordField.setPromptText("Password minimal 4 karakter");
        konfirmasiField.setPromptText("Ulangi password");

        errorLabel.getStyleClass().add("status-error");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        daftarButton.getStyleClass().add("primary-button");
        daftarButton.setMaxWidth(Double.MAX_VALUE);
        daftarButton.setPrefHeight(42);
        daftarButton.setDefaultButton(true);
        daftarButton.setOnAction(event -> lakukanRegistrasi());

        Hyperlink kembali = new Hyperlink("Kembali ke login");
        kembali.getStyleClass().add("link");
        kembali.setOnAction(event -> armory.tampilkanLogin());
        HBox kembaliRow = new HBox(4, new Label("Sudah punya akun?"), kembali);
        kembaliRow.setAlignment(Pos.CENTER);

        Label footer = new Label("Data akun disimpan selama aplikasi berjalan (in-memory).");
        footer.getStyleClass().add("footer-note");
        footer.setWrapText(true);

        card.getChildren().addAll(eyebrow, title, subtitle,
                fieldLabel("Username"), usernameField,
                fieldLabel("Nama Lengkap"), namaField,
                fieldLabel("Nomor Lisensi"), lisensiField,
                fieldLabel("Password"), passwordField,
                fieldLabel("Konfirmasi Password"), konfirmasiField,
                errorLabel, daftarButton, kembaliRow, footer);
        getChildren().add(card);
        Platform.runLater(usernameField::requestFocus);
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    private void lakukanRegistrasi() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String nama = namaField.getText() == null ? "" : namaField.getText().trim();
        String lisensi = lisensiField.getText() == null ? "" : lisensiField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        String konfirmasi = konfirmasiField.getText() == null ? "" : konfirmasiField.getText();

        if (username.isEmpty() || nama.isEmpty() || password.isEmpty() || konfirmasi.isEmpty()) {
            tampilkanError("Username, nama lengkap, dan password wajib diisi.");
            return;
        }
        if (password.length() < 4) {
            tampilkanError("Password minimal terdiri dari 4 karakter.");
            return;
        }
        if (!password.equals(konfirmasi)) {
            tampilkanError("Konfirmasi password tidak sama.");
            return;
        }

        daftarButton.setDisable(true);
        try {
            Customer customer = app.registrasiCustomer(username, password, nama, lisensi);
            DialogUtil.info(getScene().getWindow(), "Registrasi Berhasil",
                    "Akun customer @" + customer.getUsername() + " berhasil dibuat.\n"
                            + "Silakan masuk menggunakan username dan password tersebut.");
            armory.tampilkanLogin();
        } catch (AuthException e) {
            tampilkanError(e.getMessage());
        } catch (RuntimeException e) {
            tampilkanError("Terjadi kesalahan: " + e.getMessage());
        } finally {
            daftarButton.setDisable(false);
        }
    }

    private void tampilkanError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
