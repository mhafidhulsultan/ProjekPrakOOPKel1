package exception;

/**
 * Exception khusus yang dilempar ketika data yang dicari (seperti barang,
 * transaksi, atau akun) tidak ditemukan dalam sistem.
 */
public class DataNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Membuat instance {@code DataNotFoundException} dengan pesan kesalahan.
     *
     * @param message penjelasan data apa yang tidak ditemukan
     */
    public DataNotFoundException(String message) {
        super(message);
    }

    /**
     * Membuat instance {@code DataNotFoundException} dengan pesan dan penyebabnya.
     *
     * @param message penjelasan data apa yang tidak ditemukan
     * @param cause   exception asal yang menyebabkan kegagalan ini
     */
    public DataNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
