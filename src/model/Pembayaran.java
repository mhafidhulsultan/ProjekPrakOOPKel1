package model;

/**
 * Kelas abstrak yang merepresentasikan metode pembayaran pada sistem marketplace.
 * Implementasi konkret (seperti QRIS, Bank, dan COD) mewarisi kelas ini.
 */
public abstract class Pembayaran {
    private final String id;

    /**
     * Membuat instance {@code Pembayaran} dengan ID transaksi pembayaran.
     *
     * @param id kode unik pembayaran
     */
    protected Pembayaran(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID pembayaran tidak boleh kosong.");
        }
        this.id = id;
    }

    /**
     * Mengembalikan ID unik pembayaran.
     *
     * @return ID pembayaran
     */
    public String getId() {
        return id;
    }

    /**
     * Mengembalikan nama metode pembayaran (misalnya QRIS, Transfer Bank, COD).
     *
     * @return nama metode pembayaran
     */
    public abstract String getNamaMetode();

    /**
     * Memproses pembayaran sebesar nominal tertentu secara polimorfik.
     *
     * @param jumlah nominal pembayaran yang harus dibayar
     * @return {@code true} jika pembayaran valid dan diproses
     */
    public abstract boolean prosesPembayaran(double jumlah);

    @Override
    public String toString() {
        return getNamaMetode() + " (ID: " + id + ")";
    }
}
