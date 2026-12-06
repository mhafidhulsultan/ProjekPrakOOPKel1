package model;

/**
 * Implementasi metode pembayaran transfer bank.
 * Mewarisi {@link Pembayaran} dan menyimpan identitas bank tujuan.
 */
public class Bank extends Pembayaran {
    private final String idBank;

    /**
     * Membuat pembayaran transfer bank dengan ID unik dan nama bank tujuan.
     *
     * @param id     kode unik pembayaran
     * @param idBank nama atau kode bank tujuan
     * @throws IllegalArgumentException jika {@code idBank} kosong
     */
    public Bank(String id, String idBank) {
        super(id);
        if (idBank == null || idBank.isBlank()) {
            throw new IllegalArgumentException("ID bank tidak boleh kosong.");
        }
        this.idBank = idBank.trim();
    }

    /**
     * Mengembalikan nama atau kode bank tujuan.
     *
     * @return identitas bank
     */
    public String getIdBank() {
        return idBank;
    }

    @Override
    public String getNamaMetode() {
        return "Transfer Bank";
    }

    @Override
    public boolean prosesPembayaran(double jumlah) {
        return jumlah > 0;
    }
}
