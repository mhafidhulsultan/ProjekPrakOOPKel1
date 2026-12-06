package gui;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.Window;
import model.Barang;

/**
 * Dialog formulir tambah dan edit barang katalog.
 */
final class BarangDialog extends Dialog<Barang> {
    private final Barang existing;
    private final TextField idField = new TextField();
    private final TextField namaField = new TextField();
    private final TextField kategoriField = new TextField();
    private final TextField kaliberField = new TextField();
    private final TextField hargaField = new TextField();
    private final TextField stokField = new TextField();
    private Barang hasil;

    /**
     * Membuat dialog barang.
     *
     * @param owner    jendela induk
     * @param existing barang yang diedit, atau {@code null} untuk menambah barang baru
     */
    BarangDialog(Window owner, Barang existing) {
        this.existing = existing;
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle(existing == null ? "Tambah Barang" : "Edit Barang");
        setHeaderText(existing == null
                ? "Tambahkan barang baru ke katalog"
                : "Perbarui data " + existing.getNama());

        idField.setPromptText("Contoh: WPN-007");
        namaField.setPromptText("Nama barang");
        kategoriField.setPromptText("Contoh: Pistol, Rifle, Shotgun");
        kaliberField.setPromptText("Contoh: 9x19mm");
        hargaField.setPromptText("Contoh: 8500000");
        stokField.setPromptText("Contoh: 12");

        if (existing != null) {
            idField.setText(existing.getId());
            idField.setDisable(true);
            namaField.setText(existing.getNama());
            kategoriField.setText(existing.getKategori());
            kaliberField.setText(existing.getKaliber());
            hargaField.setText(String.format("%.0f", existing.getHarga()));
            stokField.setText(String.valueOf(existing.getStok()));
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(8, 0, 0, 0));
        grid.setPrefWidth(460);
        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(110);
        ColumnConstraints fieldColumn = new ColumnConstraints();
        fieldColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labelColumn, fieldColumn);

        int row = 0;
        tambahBaris(grid, row++, "ID Barang", idField);
        tambahBaris(grid, row++, "Nama", namaField);
        tambahBaris(grid, row++, "Kategori", kategoriField);
        tambahBaris(grid, row++, "Kaliber", kaliberField);
        tambahBaris(grid, row++, "Harga (Rp)", hargaField);
        tambahBaris(grid, row++, "Stok", stokField);

        Label hint = new Label("Isi harga dengan angka tanpa titik, contoh 8500000");
        hint.getStyleClass().add("muted");
        hint.setWrapText(true);
        grid.add(hint, 0, row, 2, 1);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Button ok = (Button) getDialogPane().lookupButton(ButtonType.OK);
        ok.setText(existing == null ? "Tambah" : "Simpan");
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                hasil = bacaForm();
            } catch (IllegalArgumentException e) {
                DialogUtil.error(getOwner(), "Data Tidak Valid", e.getMessage());
                event.consume();
            }
        });
        setResultConverter(buttonType -> buttonType == ButtonType.OK ? hasil : null);
        setOnShown(event -> namaField.requestFocus());
        Css.apply(getDialogPane());
    }

    private void tambahBaris(GridPane grid, int row, String labelText, TextField field) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        grid.add(label, 0, row);
        grid.add(field, 1, row);
    }

    private Barang bacaForm() {
        String id = existing == null ? idField.getText().trim() : existing.getId();
        String nama = namaField.getText().trim();
        String kategori = kategoriField.getText().trim();
        String kaliber = kaliberField.getText().trim();
        if (id.isEmpty()) {
            throw new IllegalArgumentException("ID barang wajib diisi.");
        }
        if (nama.isEmpty()) {
            throw new IllegalArgumentException("Nama barang wajib diisi.");
        }
        if (kategori.isEmpty()) {
            throw new IllegalArgumentException("Kategori barang wajib diisi.");
        }
        if (kaliber.isEmpty()) {
            throw new IllegalArgumentException("Kaliber barang wajib diisi.");
        }
        return new Barang(
                id, nama, kategori, kaliber, parseHarga(hargaField.getText()), parseStok(stokField.getText()));
    }

    private double parseHarga(String input) {
        String bersih = input == null ? "" : input.replaceAll("[^0-9]", "");
        if (bersih.isEmpty()) {
            throw new IllegalArgumentException("Harga wajib diisi dengan angka.");
        }
        try {
            double harga = Double.parseDouble(bersih);
            if (!Double.isFinite(harga)) {
                throw new IllegalArgumentException("Harga terlalu besar.");
            }
            return harga;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Format harga tidak valid.");
        }
    }

    private int parseStok(String input) {
        String bersih = input == null ? "" : input.trim();
        if (bersih.isEmpty()) {
            throw new IllegalArgumentException("Stok wajib diisi.");
        }
        try {
            int stok = Integer.parseInt(bersih);
            if (stok < 0) {
                throw new IllegalArgumentException("Stok tidak boleh negatif.");
            }
            return stok;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa bilangan bulat.");
        }
    }
}
