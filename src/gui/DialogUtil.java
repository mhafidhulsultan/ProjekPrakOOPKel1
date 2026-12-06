package gui;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextArea;
import javafx.stage.Window;
import model.Invoice;
import model.Transaksi;

/**
 * Helper dialog informasi, konfirmasi, invoice, dan rincian transaksi.
 */
final class DialogUtil {
    private DialogUtil() {
    }

    /**
     * Menampilkan dialog informasi.
     *
     * @param owner   jendela induk
     * @param header  judul ringkas
     * @param content isi pesan
     */
    static void info(Window owner, String header, String content) {
        tampilkan(owner, Alert.AlertType.INFORMATION, header, content);
    }

    /**
     * Menampilkan dialog kesalahan.
     *
     * @param owner   jendela induk
     * @param header  judul ringkas
     * @param content isi pesan
     */
    static void error(Window owner, String header, String content) {
        tampilkan(owner, Alert.AlertType.ERROR, header, content);
    }

    /**
     * Menampilkan dialog konfirmasi Ya/Tidak.
     *
     * @param owner   jendela induk
     * @param header  judul ringkas
     * @param content isi pesan
     * @return {@code true} jika pengguna memilih Ya
     */
    static boolean confirm(Window owner, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(owner);
        alert.setTitle("Armory Marketplace");
        alert.setHeaderText(header);
        alert.setContentText(content);
        Css.apply(alert.getDialogPane());
        alert.getDialogPane().setPrefWidth(460);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get().getButtonData() == ButtonBar.ButtonData.OK_DONE;
    }

    /**
     * Menampilkan invoice yang baru diterbitkan.
     *
     * @param owner   jendela induk
     * @param invoice invoice yang ditampilkan
     */
    static void invoice(Window owner, Invoice invoice) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle("Invoice " + invoice.getIdInvoice());
        dialog.setHeaderText("Transaksi diterima - invoice berhasil diterbitkan");
        dialog.getDialogPane().setContent(area(invoice.formatInvoice()));
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        Css.apply(dialog.getDialogPane());
        dialog.showAndWait();
    }

    /**
     * Menampilkan rincian satu transaksi.
     *
     * @param owner     jendela induk
     * @param transaksi transaksi yang ditampilkan
     */
    static void detailTransaksi(Window owner, Transaksi transaksi) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle("Detail " + transaksi.getIdTransaksi());
        dialog.setHeaderText("Rincian transaksi " + transaksi.getIdTransaksi());
        dialog.getDialogPane().setContent(area(Formats.detailTransaksi(transaksi)));
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        Css.apply(dialog.getDialogPane());
        dialog.showAndWait();
    }

    private static void tampilkan(Window owner, Alert.AlertType type, String header, String content) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setTitle("Armory Marketplace");
        alert.setHeaderText(header);
        alert.setContentText(content);
        Css.apply(alert.getDialogPane());
        alert.getDialogPane().setPrefWidth(460);
        alert.showAndWait();
    }

    private static TextArea area(String text) {
        TextArea area = new TextArea(text);
        area.setEditable(false);
        area.setWrapText(false);
        area.setPrefColumnCount(54);
        area.setPrefRowCount(18);
        area.getStyleClass().add("invoice-area");
        return area;
    }
}
