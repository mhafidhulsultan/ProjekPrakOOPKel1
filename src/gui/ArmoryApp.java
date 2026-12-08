package gui;

import app.Main;
import driver.AdminDriver;
import driver.CustomerDriver;
import driver.Driver;
import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.concurrent.Worker;
import javafx.print.PrinterJob;
import javafx.scene.control.Alert;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import web.StoreServer;

/**
 * Aplikasi JavaFX Mamat Gunshop.
 *
 * <p>Kelas ini menjadi pengendali navigasi layar: login, registrasi, panel admin,
 * dan panel customer. State aplikasi tetap dipegang oleh {@link Main}.</p>
 */
public class ArmoryApp extends Application {
    private static final double LEBAR = 1180;
    private static final double TINGGI = 800;

    private Stage stage;
    private Main app;
    private StoreServer server;

    /**
     * Membuat instance aplikasi JavaFX {@code ArmoryApp}.
     */
    public ArmoryApp() {
    }

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        primaryStage.setTitle("Mamat Gunshop");
        URL icon = getClass().getResource("/web/ui/assets/mark.png");
        if (icon != null) {
            primaryStage.getIcons().add(new Image(icon.toExternalForm()));
        }
        if (getParameters().getRaw().contains("--native")) {
            app = new Main();
            primaryStage.setMinWidth(1040);
            primaryStage.setMinHeight(700);
            tampilkanLogin();
        } else {
            try {
                server = StoreServer.start(0);
                app = server.getApp();
            } catch (IOException e) {
                throw new IllegalStateException("Antarmuka toko gagal dibuka. " + e.getMessage(), e);
            }
            WebView web = new WebView();
            var engine = web.getEngine();
            engine.setOnAlert(event -> {
                if ("print-invoice".equals(event.getData())) {
                    PrinterJob job = PrinterJob.createPrinterJob();
                    if (job == null) {
                        Alert alert = new Alert(
                                Alert.AlertType.INFORMATION,
                                "Printer tidak tersedia pada perangkat ini.");
                        alert.initOwner(primaryStage);
                        alert.setTitle("Mamat Gunshop");
                        alert.setHeaderText("Cetak invoice");
                        Css.apply(alert.getDialogPane());
                        alert.show();
                    } else if (job.showPrintDialog(primaryStage)) {
                        engine.print(job);
                        job.endJob();
                    }
                }
            });
            engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    engine.executeScript("window.print = function () { window.alert('print-invoice'); }");
                }
            });
            engine.load(server.address().toString());
            primaryStage.setMinWidth(440);
            primaryStage.setMinHeight(500);
            primaryStage.setScene(new Scene(web, LEBAR, TINGGI));
        }
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (server != null) {
            server.close();
        }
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
