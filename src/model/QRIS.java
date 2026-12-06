package model;

/**
 * Implementasi metode pembayaran QRIS.
 * Mewarisi {@link Pembayaran} sehingga dapat diproses secara polimorfik.
 */
public class QRIS extends Pembayaran {

    /**
     * Membuat pembayaran QRIS dengan ID unik.
     *
     * @param id kode unik pembayaran
     */
    public QRIS(String id) {
        super(id);
    }

    @Override
    public String getNamaMetode() {
        return "QRIS";
    }

    @Override
    public boolean prosesPembayaran(double jumlah) {
        return jumlah > 0;
    }
}
