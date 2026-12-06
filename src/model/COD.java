package model;

/**
 * Implementasi metode pembayaran Cash on Delivery (COD).
 * Mewarisi {@link Pembayaran} sehingga dapat diproses secara polimorfik.
 */
public class COD extends Pembayaran {

    /**
     * Membuat pembayaran COD dengan ID unik.
     *
     * @param id kode unik pembayaran
     */
    public COD(String id) {
        super(id);
    }

    @Override
    public String getNamaMetode() {
        return "COD";
    }

    @Override
    public boolean prosesPembayaran(double jumlah) {
        return jumlah > 0;
    }
}
