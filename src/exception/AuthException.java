package exception;

/**
 * Exception khusus yang dilempar ketika terjadi kegagalan autentikasi
 * atau pelanggaran otorisasi akses (misalnya login gagal, kredensial kosong,
 * atau akun tidak memiliki hak akses untuk aksi tertentu).
 */
public class AuthException extends Exception {

    /**
     * Membuat instance {@code AuthException} dengan pesan kesalahan.
     *
     * @param message penjelasan kesalahan autentikasi atau otorisasi
     */
    public AuthException(String message) {
        super(message);
    }

    /**
     * Membuat instance {@code AuthException} dengan pesan kesalahan dan penyebabnya.
     *
     * @param message penjelasan kesalahan autentikasi atau otorisasi
     * @param cause   exception asal yang menyebabkan kegagalan ini
     */
    public AuthException(String message, Throwable cause) {
        super(message, cause);
    }
}
