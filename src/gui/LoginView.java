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
    private final Button loginButton = new Button("Masuk");

    /**
     * Membuat layar login.
     *
     * @param armory aplikasi induk untuk navigasi
     * @param app    controller utama
     */
    public LoginView(ArmoryApp armory, Main app) {
        this.armory = armory;
        this.app = app;
        getStyleClass().add("auth-root");

        VBox form = buildForm();
        getChildren().add(new AuthLayout(app, form));
        Platform.runLater(usernameField::requestFocus);
    }

    private VBox buildForm() {
        Label title = new Label("Masuk");
        title.getStyleClass().add("form-title");
        Label subtitle = new Label("Gunakan akun admin atau customer untuk melanjutkan");
        subtitle.getStyleClass().add("muted");
        subtitle.setWrapText(true);

        usernameField.setPromptText("admin");
        usernameField.setPrefHeight(40);
        passwordField.setPromptText("Password");
        passwordField.setPrefHeight(40);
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
        Label registerText = new Label("Belum punya akun?");
        registerText.getStyleClass().add("muted");
        HBox registerRow = new HBox(4, registerText, registerLink);
        registerRow.setAlignment(Pos.CENTER_LEFT);

        VBox demo = new VBox(8);
        demo.getStyleClass().add("demo-box");
        Label demoTitle = new Label("Akun demo");
        demoTitle.getStyleClass().add("field-label");
        Button adminDemo = demoButton("Admin  ·  admin / admin123", "admin", "admin123");
        Button customerDemo = demoButton("Customer  ·  customer / cust123", "customer", "cust123");
        demo.getChildren().addAll(demoTitle, adminDemo, customerDemo);
        VBox.setMargin(demo, new Insets(8, 0, 0, 0));

        Label footer = new Label("Data akun tersimpan selama aplikasi berjalan");
        footer.getStyleClass().add("footer-note");
        footer.setWrapText(true);

        VBox form = new VBox(16, title, subtitle,
                UiKit.field("Username", usernameField),
                UiKit.field("Password", passwordField),
                errorLabel, loginButton, registerRow, demo, footer);
        form.getStyleClass().add("auth-form");
        form.setMaxWidth(380);
        form.setAlignment(Pos.TOP_LEFT);
        return form;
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
