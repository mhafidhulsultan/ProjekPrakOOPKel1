package gui;

import app.Main;
import exception.AuthException;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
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
    private final Button daftarButton = new Button("Buat akun");

    /**
     * Membuat layar registrasi.
     *
     * @param armory aplikasi induk untuk navigasi
     * @param app    controller utama
     */
    public RegisterView(ArmoryApp armory, Main app) {
        this.armory = armory;
        this.app = app;
        getStyleClass().add("auth-root");

        VBox form = buildForm();
        getChildren().add(new AuthLayout(app, form));
        Platform.runLater(usernameField::requestFocus);
    }

    private VBox buildForm() {
        Label title = new Label("Buat akun customer");
        title.getStyleClass().add("form-title");
        Label subtitle = new Label("Akun baru dapat melihat katalog dan melakukan checkout");
        subtitle.getStyleClass().add("muted");
        subtitle.setWrapText(true);

        usernameField.setPromptText("Username unik");
        usernameField.setPrefHeight(40);
        namaField.setPromptText("Nama lengkap");
        namaField.setPrefHeight(40);
        lisensiField.setPromptText("Nomor lisensi (opsional)");
        lisensiField.setPrefHeight(40);
        passwordField.setPromptText("Minimal 4 karakter");
        passwordField.setPrefHeight(40);
        konfirmasiField.setPromptText("Ulangi password");
        konfirmasiField.setPrefHeight(40);

        errorLabel.getStyleClass().add("status-error");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        daftarButton.getStyleClass().add("primary-button");
        daftarButton.setMaxWidth(Double.MAX_VALUE);
        daftarButton.setPrefHeight(44);
        daftarButton.setDefaultButton(true);
        daftarButton.setOnAction(event -> lakukanRegistrasi());

        Hyperlink kembali = new Hyperlink("Masuk");
        kembali.getStyleClass().add("link");
        kembali.setOnAction(event -> armory.tampilkanLogin());
        Label kembaliText = new Label("Sudah punya akun?");
        kembaliText.getStyleClass().add("muted");
        HBox kembaliRow = new HBox(4, kembaliText, kembali);
        kembaliRow.setAlignment(Pos.CENTER_LEFT);

        Label footer = new Label("Data akun hanya tersimpan selama aplikasi berjalan");
        footer.getStyleClass().add("footer-note");
        footer.setWrapText(true);

        VBox form = new VBox(12, title, subtitle,
                UiKit.field("Username", usernameField),
                UiKit.field("Nama lengkap", namaField),
                UiKit.field("Nomor lisensi", lisensiField),
                UiKit.field("Password", passwordField),
                UiKit.field("Konfirmasi password", konfirmasiField),
                errorLabel, daftarButton, kembaliRow, footer);
        form.getStyleClass().add("auth-form");
        form.setMaxWidth(380);
        form.setAlignment(Pos.TOP_LEFT);
        return form;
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
            DialogUtil.info(getScene().getWindow(), "Registrasi berhasil",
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
