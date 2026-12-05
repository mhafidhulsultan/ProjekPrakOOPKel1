package service;

import exception.AuthException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Admin;
import model.Akun;
import model.Customer;

/**
 * Layanan autentikasi dan manajemen akun pada sistem marketplace.
 * Bertanggung jawab atas proses login berbasis peran (Admin vs Customer),
 * registrasi akun pelanggan baru, serta penyimpanan koleksi {@link Akun}.
 *
 * <p>Dirancang agar dapat dipanggil langsung baik dari {@code Main} (CLI)
 * maupun dari antarmuka GUI (Java Swing / FlatLaf).</p>
 */
public class AuthService {
    private final Map<String, Akun> akunByUsername;
    private final ArrayList<Akun> daftarAkun;
    private int customerCounter;

    /**
     * Membuat instance {@code AuthService} dan mendaftarkan akun bawaan
     * (1 Admin dan 1 Customer) untuk kebutuhan pengujian dan demo.
     */
    public AuthService() {
        this.akunByUsername = new HashMap<>();
        this.daftarAkun = new ArrayList<>();
        this.customerCounter = 1;
        inisialisasiAkunDefault();
    }

    /**
     * Mengisi akun default Admin dan Customer ke dalam repositori memori.
     */
    private void inisialisasiAkunDefault() {
        try {
            daftarkanAkun(new Admin("ADM-001", "admin", "admin123", "Kepala Gudang Armory", "AUTH-ALPHA-01"));
            daftarkanAkun(new Customer("CST-001", "customer", "cust123", "Budi Santoso", "LIC-ID-2026-001"));
            customerCounter = 2;
        } catch (AuthException ignored) {
            // Tidak mungkin terjadi pada inisialisasi awal.
        }
    }

    /**
     * Mendaftarkan objek {@link Akun} baru ke dalam sistem.
     *
     * @param akun objek {@link Admin} atau {@link Customer} yang akan didaftarkan
     * @throws AuthException jika akun null atau username sudah digunakan
     */
    public void daftarkanAkun(Akun akun) throws AuthException {
        if (akun == null) {
            throw new AuthException("Objek akun tidak boleh null.");
        }
        String key = akun.getUsername().toLowerCase();
        if (akunByUsername.containsKey(key)) {
            throw new AuthException("Username '" + akun.getUsername() + "' sudah terdaftar.");
        }
        akunByUsername.put(key, akun);
        daftarAkun.add(akun);
    }

    /**
     * Mendaftarkan akun {@link Customer} baru secara langsung.
     *
     * @param username     username unik pelanggan
     * @param password     password minimal 4 karakter
     * @param namaLengkap  nama lengkap pelanggan
     * @param nomorLisensi nomor lisensi kepemilikan / pembelian
     * @return objek {@link Customer} yang baru dibuat
     * @throws AuthException jika username sudah terdaftar atau input tidak valid
     */
    public Customer registrasiCustomer(String username, String password, String namaLengkap, String nomorLisensi)
            throws AuthException {
        if (username == null || username.trim().isEmpty()) {
            throw new AuthException("Username wajib diisi.");
        }
        if (password == null || password.length() < 4) {
            throw new AuthException("Password minimal terdiri dari 4 karakter.");
        }
        String idBaru = String.format("CST-%03d", customerCounter++);
        Customer customerBaru = new Customer(idBaru, username, password, namaLengkap, nomorLisensi);
        daftarkanAkun(customerBaru);
        return customerBaru;
    }

    /**
     * Melakukan autentikasi pengguna berdasarkan username dan password.
     *
     * @param username username yang dimasukkan
     * @param password password yang dimasukkan
     * @return objek {@link Akun} ({@link Admin} atau {@link Customer}) yang berhasil login
     * @throws AuthException jika input kosong, akun tidak ditemukan, atau password salah
     */
    public Akun login(String username, String password) throws AuthException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new AuthException("Username dan password tidak boleh kosong.");
        }
        Akun akun = akunByUsername.get(username.trim().toLowerCase());
        if (akun == null || !akun.verifikasiKredensial(username, password)) {
            throw new AuthException("Username atau password salah.");
        }
        return akun;
    }

    /**
     * Memeriksa apakah akun yang diberikan memiliki hak akses tertentu.
     *
     * @param akun       akun yang diperiksa
     * @param permission kode hak akses (misalnya {@code EDIT_BARANG} atau {@code CHECKOUT})
     * @return {@code true} jika akun memiliki hak akses tersebut
     */
    public boolean memilikiAkses(Akun akun, String permission) {
        return akun != null && permission != null && akun.getHakAkses().contains(permission);
    }

    /**
     * Mengembalikan seluruh akun yang terdaftar dalam bentuk list baca-saja.
     *
     * @return daftar akun terdaftar
     */
    public List<Akun> getDaftarAkun() {
        return Collections.unmodifiableList(daftarAkun);
    }
}
