package gui;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Window;
import model.Pembayaran;
import service.PembayaranFactory;

/**
 * Dialog pemilihan metode pembayaran saat checkout customer.
 */
final class PaymentDialog extends Dialog<Pembayaran> {
    private final RadioButton qris = new RadioButton("QRIS");
    private final RadioButton bank = new RadioButton("Transfer Bank");
    private final RadioButton cod = new RadioButton("COD");
    private final ComboBox<String> bankCombo = new ComboBox<>(
            FXCollections.observableArrayList("BNI", "BRI", "BCA", "Mandiri"));

    /**
     * Membuat dialog pembayaran.
     *
     * @param owner jendela induk
     * @param total total nominal yang harus dibayar
     */
    PaymentDialog(Window owner, double total) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Pembayaran");
        setHeaderText("Pilih metode pembayaran");

        ToggleGroup group = new ToggleGroup();
        qris.setToggleGroup(group);
        bank.setToggleGroup(group);
        cod.setToggleGroup(group);
        qris.setSelected(true);

        bankCombo.setValue("BNI");
        bankCombo.setPrefWidth(160);
        bankCombo.setDisable(true);
        bank.selectedProperty().addListener((observable, oldValue, selected) ->
                bankCombo.setDisable(!selected));

        Label totalCaption = new Label("TOTAL PEMBAYARAN");
        totalCaption.getStyleClass().add("total-caption");
        Label totalValue = new Label(Formats.rupiah(total));
        totalValue.getStyleClass().add("total-label");
        VBox totalBox = new VBox(2, totalCaption, totalValue);
        totalBox.getStyleClass().add("payment-total");
        totalBox.setPadding(new Insets(14, 16, 14, 16));

        Label methodTitle = new Label("Metode Pembayaran");
        methodTitle.getStyleClass().add("section-title");

        Label qrisDesc = description("Pindai kode QRIS melalui aplikasi pembayaran.");
        Label bankDesc = description("Transfer ke rekening bank tujuan, lalu konfirmasi ke admin.");
        Label codDesc = description("Bayar tunai saat barang diterima.");

        HBox bankRow = new HBox(10, bank, bankCombo);
        bankRow.setAlignment(Pos.CENTER_LEFT);

        Label note = new Label("Simulasi pembayaran untuk tugas praktikum. Tidak terhubung ke payment gateway sungguhan.");
        note.getStyleClass().add("muted");
        note.setWrapText(true);

        VBox content = new VBox(10,
                totalBox,
                new Separator(),
                methodTitle,
                qris, qrisDesc,
                bankRow, bankDesc,
                cod, codDesc,
                new Separator(),
                note);
        content.setPadding(new Insets(4, 0, 0, 0));
        content.setPrefWidth(430);

        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Button ok = (Button) getDialogPane().lookupButton(ButtonType.OK);
        ok.setText("Bayar");
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            if (bank.isSelected() && (bankCombo.getValue() == null || bankCombo.getValue().isBlank())) {
                DialogUtil.error(getOwner(), "Metode Belum Lengkap", "Pilih bank tujuan transfer.");
                event.consume();
            }
        });
        setResultConverter(buttonType -> {
            if (buttonType != ButtonType.OK) {
                return null;
            }
            if (qris.isSelected()) {
                return PembayaranFactory.buat("QRIS");
            }
            if (bank.isSelected()) {
                return PembayaranFactory.buat("BANK", bankCombo.getValue());
            }
            return PembayaranFactory.buat("COD");
        });
        setOnShown(event -> qris.requestFocus());
        Css.apply(getDialogPane());
    }

    private Label description(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("muted");
        label.setWrapText(true);
        label.setPadding(new Insets(0, 0, 0, 24));
        return label;
    }
}
