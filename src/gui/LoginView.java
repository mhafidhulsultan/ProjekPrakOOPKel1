package gui;

import app.Main;
import driver.Driver;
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

/**
 * Layar login dengan pemilihan akun demo dan tautan registrasi customer.
 */
public class LoginView extends StackPane {
    private final ArmoryApp armory;
    private final Main app;
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label errorLabel = new Label();
    private final Button loginButton = new Button("MASUK");

    /**
     * Membuat layar login.
     *
     * @param armory aplikasi induk untuk navigasi
     * @param app    controller utama
     */
    public LoginView(ArmoryApp armory, Main app) {
        this.armory = armory;
        this.app = app;
        getStyleClass().add("login-root");
        setAlignment(Pos.CENTER);
        setPadding(new Insets(32));

        VBox card = new VBox(14);
        card.getStyleClass().add("login-card");
        card.setMaxWidth(460);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setPadding(new Insets(34, 38, 30, 38));

        Label eyebrow = new Label("SISTEM PERBELANJAAN TAKTIS");
        eyebrow.getStyleClass().add("eyebrow");

        Label brand = new Label("ARMORY");
        brand.getStyleClass().add("login-brand");
        Label brandAccent = new Label("MARKETPLACE");
        brandAccent.getStyleClass().add("login-brand-accent");
        VBox brandRow = new VBox(-4, brand, brandAccent);
        brandRow.setAlignment(Pos.CENTER_LEFT);

        Label tagline = new Label(
                "Kelola katalog, belanja perlengkapan taktis, dan setujui transaksi dalam satu aplikasi desktop.");
        tagline.getStyleClass().add("muted");
        tagline.setWrapText(true);

        Label formTitle = new Label("Masuk ke Akun");
        formTitle.getStyleClass().add("section-title");
        VBox.setMargin(formTitle, new Insets(6, 0, 0, 0));

        usernameField.setPromptText("Username");
        usernameField.setPrefHeight(42);
        passwordField.setPromptText("Password");
        passwordField.setPrefHeight(42);
        passwordField.setOnAction(event -> lakukanLogin());

        errorLabel.getStyleClass().add("status-error");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        loginButton.getStyleClass().add("primary-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(44);
        loginButton.setDefaultButton(true);
        loginButton.setOnAction(event -> lakukanLogin());

        Hyperlink registerLink = new Hyperlink("Daftar sebagai customer");
        registerLink.getStyleClass().add("link");
        registerLink.setOnAction(event -> armory.tampilkanRegistrasi());
        HBox registerRow = new HBox(4, new Label("Belum punya akun?"), registerLink);
        registerRow.setAlignment(Pos.CENTER);

        VBox demo = new VBox(6);
        demo.getStyleClass().add("demo-box");
        Label demoTitle = new Label("AKUN DEMO");
        demoTitle.getStyleClass().add("eyebrow");
        Button adminDemo = demoButton("Admin  -  admin / admin123", "admin", "admin123");
        Button customerDemo = demoButton("Customer  -  customer / cust123", "customer", "cust123");
        demo.getChildren().addAll(demoTitle, adminDemo, customerDemo);

        Label footer = new Label("UAS Praktikum PBO - Kelompok 1 - JavaFX");
        footer.getStyleClass().add("footer-note");

        card.getChildren().addAll(eyebrow, brandRow, tagline, formTitle, usernameField, passwordField,
                errorLabel, loginButton, registerRow, demo, footer);
        getChildren().add(card);
        Platform.runLater(usernameField::requestFocus);
    }

    private Button demoButton(String text, String username, String password) {
        Button button = new Button(text);
        button.getStyleClass().add("demo-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> {
            usernameField.setText(username);
            passwordField.setText(password);
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            passwordField.requestFocus();
        });
        return button;
    }

    private void lakukanLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            tampilkanError("Username dan password wajib diisi.");
            return;
        }
        loginButton.setDisable(true);
        try {
            Driver driver = app.login(username, password);
            armory.tampilkanDashboard(driver);
        } catch (AuthException e) {
            tampilkanError(e.getMessage());
        } catch (RuntimeException e) {
            tampilkanError("Terjadi kesalahan: " + e.getMessage());
        } finally {
            loginButton.setDisable(false);
        }
    }

    private void tampilkanError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
