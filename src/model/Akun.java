package model;

import exception.AuthException;
import java.util.List;

/**
 * Kelas abstrak dasar untuk seluruh akun pengguna pada sistem marketplace.
 * Menerapkan prinsip <b>Abstraction</b> dan <b>Encapsulation</b> untuk melindungi
 * data sensitif seperti {@code id}, {@code username}, dan {@code password}.
 */
public abstract class Akun implements Authenticatable {
    private final String id;
    private String username;
    private String password;
    private String namaLengkap;

    /**
     * Membuat instance {@code Akun} baru dengan validasi data dasar.
     *
     * @param id          kode unik akun (misalnya {@code ADM-001} atau {@code CST-001})
     * @param username    nama pengguna untuk login
     * @param password    kata sandi akun (minimal 4 karakter)
     * @param namaLengkap nama lengkap pemilik akun
     */
    protected Akun(String id, String username, String password, String namaLengkap) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID akun tidak boleh kosong.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password minimal terdiri dari 4 karakter.");
        }
        this.id = id.trim();
        this.username = username.trim();
        this.password = password;
        this.namaLengkap = (namaLengkap == null || namaLengkap.trim().isEmpty())
                ? this.username
                : namaLengkap.trim();
    }

    /**
     * Mengembalikan ID unik akun (bersifat immutable setelah dibuat).
     *
     * @return ID akun
     */
    public String getId() {
        return id;
    }

    /**
     * Mengembalikan username akun.
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Mengubah username akun dengan validasi tidak kosong.
     *
     * @param username username baru
     */
    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        this.username = username.trim();
    }

    /**
     * Mengembalikan nama lengkap pemilik akun.
     *
     * @return nama lengkap
     */
    public String getNamaLengkap() {
        return namaLengkap;
    }

    /**
     * Memperbarui nama lengkap pemilik akun.
     *
     * @param namaLengkap nama lengkap baru
     */
    public void setNamaLengkap(String namaLengkap) {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap tidak boleh kosong.");
        }
        this.namaLengkap = namaLengkap.trim();
    }

    /**
     * Memverifikasi apakah password masukan sesuai dengan password akun.
     * Password tidak diekspos secara langsung lewat getter demi menjaga enkapsulasi.
     *
     * @param inputPassword password yang akan diperiksa
     * @return {@code true} jika cocok
     */
    public boolean verifikasiPassword(String inputPassword) {
        return inputPassword != null && this.password.equals(inputPassword);
    }

    /**
     * Mengubah password akun setelah memverifikasi password lama.
     *
     * @param passwordLama password saat ini
     * @param passwordBaru password baru (minimal 4 karakter)
     * @throws AuthException jika password lama salah atau password baru tidak valid
     */
    public void ubahPassword(String passwordLama, String passwordBaru) throws AuthException {
        if (!verifikasiPassword(passwordLama)) {
            throw new AuthException("Password lama tidak sesuai.");
        }
        if (passwordBaru == null || passwordBaru.length() < 4) {
            throw new AuthException("Password baru minimal harus 4 karakter.");
        }
        this.password = passwordBaru;
    }

    @Override
    public boolean verifikasiKredensial(String username, String password) {
        return username != null
                && this.username.equalsIgnoreCase(username.trim())
                && verifikasiPassword(password);
    }

    /**
     * Mengembalikan daftar hak akses yang dimiliki oleh jenis akun ini.
     *
     * @return daftar deskripsi hak akses
     */
    public abstract List<String> getHakAkses();

    /**
     * Mengembalikan ringkasan profil akun sesuai peran masing-masing (polimorfik).
     *
     * @return string profil akun
     */
    public abstract String tampilkanProfil();

    @Override
    public String toString() {
        return String.format("[%s] %s (%s - %s)", id, namaLengkap, username, getRole());
    }
}
