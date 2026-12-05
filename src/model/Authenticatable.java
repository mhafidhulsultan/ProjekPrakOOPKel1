package model;

/**
 * Interface kontrak autentikasi untuk setiap entitas akun dalam sistem.
 * Memastikan setiap aktor dapat memverifikasi kredensial dan melaporkan perannya.
 */
public interface Authenticatable {

    /**
     * Memverifikasi kecocokan username dan password terhadap kredensial akun.
     *
     * @param username username yang dimasukkan pengguna
     * @param password password yang dimasukkan pengguna
     * @return {@code true} jika kredensial valid
     */
    boolean verifikasiKredensial(String username, String password);

    /**
     * Mengembalikan peran (role) akun dalam sistem, misalnya {@code ADMIN} atau {@code CUSTOMER}.
     *
     * @return nama peran akun
     */
    String getRole();
}
