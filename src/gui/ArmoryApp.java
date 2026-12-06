package gui;

import app.Main;
import driver.AdminDriver;
import driver.CustomerDriver;
import driver.Driver;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Aplikasi JavaFX Armory Marketplace.
 *
 * <p>Kelas ini menjadi pengendali navigasi layar: login, registrasi, panel admin,
 * dan panel customer. State aplikasi tetap dipegang oleh {@link Main}.</p>
 */
public class ArmoryApp extends Application {
    private static final double LEBAR = 1180;
    private static final double TINGGI = 800;

    private Stage stage;
    private Main app;

    /**
     * Membuat instance aplikasi JavaFX {@code ArmoryApp}.
     */
    public ArmoryApp() {
    }

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.app = new Main();
        primaryStage.setTitle("Armory Marketplace");
        primaryStage.setMinWidth(1040);
        primaryStage.setMinHeight(700);
        tampilkanLogin();
        primaryStage.show();
    }

    /**
     * Meluncurkan aplikasi JavaFX dari method {@code main}.
     *
     * @param args argumen aplikasi
     */
    public static void launchApp(String[] args) {
        launch(args);
    }

    /**
     * Mengembalikan controller utama aplikasi.
     *
     * @return instance {@link Main}
     */
    public Main getApp() {
        return app;
    }

    /**
     * Menampilkan layar login dan mengakhiri sesi sebelumnya.
     */
    public void tampilkanLogin() {
        app.logout();
        gantiRoot(new LoginView(this, app));
    }

    /**
     * Menampilkan layar registrasi customer.
     */
    public void tampilkanRegistrasi() {
        gantiRoot(new RegisterView(this, app));
    }

    /**
     * Menampilkan panel sesuai tipe driver hasil login secara polimorfik.
     *
     * @param driver driver admin atau customer
     * @throws IllegalArgumentException jika tipe driver tidak dikenali
     */
    public void tampilkanDashboard(Driver driver) {
        if (driver instanceof AdminDriver adminDriver) {
            gantiRoot(new AdminView(this, app, adminDriver));
        } else if (driver instanceof CustomerDriver customerDriver) {
            gantiRoot(new CustomerView(this, app, customerDriver));
        } else {
            throw new IllegalArgumentException("Peran driver tidak dikenali.");
        }
    }

    /**
     * Mengakhiri sesi aktif dan kembali ke layar login.
     */
    public void logout() {
        app.logout();
        tampilkanLogin();
    }

    private void gantiRoot(Parent root) {
        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, LEBAR, TINGGI);
            String css = Css.stylesheet();
            if (css != null) {
                scene.getStylesheets().add(css);
            }
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
        stage.setWidth(LEBAR);
        stage.setHeight(TINGGI);
    }

    /**
     * Entry point alternatif saat kelas ini dijalankan langsung.
     *
     * @param args argumen aplikasi
     */
    public static void main(String[] args) {
        launch(args);
    }
}
