package gui;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import javafx.scene.control.DialogPane;

/**
 * Pemuat stylesheet JavaFX dengan fallback ke lokasi sumber saat dijalankan
 * langsung dari direktori proyek.
 */
final class Css {
    private static String cached;

    private Css() {
    }

    /**
     * Mengembalikan URL stylesheet aplikasi, atau {@code null} jika tidak ditemukan.
     *
     * @return URL stylesheet
     */
    static String stylesheet() {
        if (cached != null) {
            return cached.isEmpty() ? null : cached;
        }
        URL url = Css.class.getResource("/gui/style.css");
        if (url == null) {
            Path path = Path.of("src", "gui", "style.css");
            if (Files.exists(path)) {
                try {
                    url = path.toUri().toURL();
                } catch (MalformedURLException ignored) {
                    // Stylesheet tetap opsional; aplikasi berjalan dengan tema bawaan JavaFX.
                }
            }
        }
        cached = url == null ? "" : url.toExternalForm();
        return url == null ? null : cached;
    }

    /**
     * Menerapkan stylesheet dan style class dasar pada dialog.
     *
     * @param pane dialog pane yang akan ditata
     */
    static void apply(DialogPane pane) {
        String css = stylesheet();
        if (css != null && !pane.getStylesheets().contains(css)) {
            pane.getStylesheets().add(css);
        }
        if (!pane.getStyleClass().contains("armory-dialog")) {
            pane.getStyleClass().add("armory-dialog");
        }
    }
}
