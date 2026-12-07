package service;

import exception.AuthException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
 * maupun dari antarmuka GUI JavaFX.</p>
 */
public class AuthService {
    private final Map<String, Akun> akunByUsername;
    private final Map<String, String> passwordCache;
    private final ArrayList<Akun> daftarAkun;
    private final String storagePath;
    private int customerCounter;

    /**
     * Membuat instance {@code AuthService} in-memory dengan akun bawaan
     * (1 Admin dan 1 Customer) untuk kebutuhan pengujian dan demo.
     */
    public AuthService() {
        this(null);
    }

    /**
     * Membuat instance {@code AuthService} yang memuat dan menyimpan daftar akun
     * ke berkas teks bila {@code storagePath} disediakan.
     *
     * @param storagePath lokasi berkas akun (misalnya {@code data/akun.txt}), atau {@code null} untuk in-memory
     */
    public AuthService(String storagePath) {
        this.akunByUsername = new HashMap<>();
        this.passwordCache = new HashMap<>();
        this.daftarAkun = new ArrayList<>();
        this.storagePath = storagePath;
        this.customerCounter = 1;
        muatAtauInisialisasi();
    }

    private void muatAtauInisialisasi() {
        boolean adaFile = storagePath != null && !storagePath.isBlank() && Files.exists(Path.of(storagePath));
        if (adaFile) {
            muatDariFile();
        }
        boolean berubah = ensureDefaultAkun();
        if (storagePath != null && !storagePath.isBlank() && (!adaFile || berubah)) {
            simpanKeFile();
        }
    }

    private boolean ensureDefaultAkun() {
        boolean berubah = false;
        if (!akunByUsername.containsKey("admin")) {
            Admin admin = new Admin("ADM-001", "admin", "admin123", "Kepala Gudang Armory", "AUTH-ALPHA-01");
            passwordCache.put(admin.getId(), "admin123");
            tambahKeMemori(admin);
            berubah = true;
        }
        if (!akunByUsername.containsKey("customer")) {
            Customer customer = new Customer("CST-001", "customer", "cust123", "Budi Santoso", "LIC-ID-2026-001");
            passwordCache.put(customer.getId(), "cust123");
            tambahKeMemori(customer);
            berubah = true;
        }
        sinkronkanCustomerCounter();
        return berubah;
    }

    private void sinkronkanCustomerCounter() {
        int max = 0;
        for (Akun akun : daftarAkun) {
            if (akun instanceof Customer && akun.getId().startsWith("CST-")) {
                try {
                    int num = Integer.parseInt(akun.getId().substring(4));
                    if (num > max) {
                        max = num;
                    }
                } catch (NumberFormatException ignored) {
                    // Abaikan ID customer kustom yang tidak berpola CST-NNN.
                }
            }
        }
        customerCounter = Math.max(customerCounter, max + 1);
    }

    private void tambahKeMemori(Akun akun) {
        akunByUsername.put(akun.getUsername().toLowerCase(), akun);
        daftarAkun.add(akun);
    }

    /**
     * Mencari akun berdasarkan ID uniknya.
     *
     * @param id ID akun (misalnya {@code CST-001})
     * @return objek {@link Akun} jika ditemukan, atau {@code null} bila tidak ada
     */
    public Akun cariById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (Akun akun : daftarAkun) {
            if (akun.getId().equalsIgnoreCase(id.trim())) {
                return akun;
            }
        }
        return null;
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
        tambahKeMemori(akun);
        sinkronkanCustomerCounter();
        simpanKeFile();
    }

    private void muatDariFile() {
        try {
            for (String line : TextStorage.readDataLines(storagePath)) {
                List<String> parts = TextStorage.decodeFields(line);
                if (parts.size() < 6) {
                    continue;
                }
                String role = parts.get(0).trim().toUpperCase();
                String id = parts.get(1).trim();
                String username = parts.get(2).trim();
                String password = parts.get(3);
                String nama = parts.get(4).trim();
                String ekstra = parts.get(5).trim();
                if (id.isEmpty() || username.isEmpty() || password.length() < 4) {
                    continue;
                }
                if (akunByUsername.containsKey(username.toLowerCase())) {
                    continue;
                }
                if ("ADMIN".equals(role)) {
                    passwordCache.put(id, password);
                    tambahKeMemori(new Admin(id, username, password, nama, ekstra));
                } else if ("CUSTOMER".equals(role)) {
                    passwordCache.put(id, password);
                    tambahKeMemori(new Customer(id, username, password, nama, ekstra));
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Peringatan: gagal memuat data akun (" + e.getMessage() + ")");
        }
    }

    private void simpanKeFile() {
        if (storagePath == null || storagePath.isBlank()) {
            return;
        }
        ArrayList<String> lines = new ArrayList<>();
        lines.add("# Role|ID|Username|Password|NamaLengkap|AtributKhusus");
        for (Akun akun : daftarAkun) {
            String password = bacaPasswordInternal(akun);
            if (akun instanceof Admin admin) {
                lines.add(TextStorage.encodeFields(
                        "ADMIN", admin.getId(), admin.getUsername(), password,
                        admin.getNamaLengkap(), admin.getKodeOtorisasi()));
            } else if (akun instanceof Customer customer) {
                lines.add(TextStorage.encodeFields(
                        "CUSTOMER", customer.getId(), customer.getUsername(), password,
                        customer.getNamaLengkap(), customer.getNomorLisensi()));
            }
        }
        try {
            TextStorage.writeLinesAtomic(storagePath, lines);
        } catch (IOException e) {
            System.err.println("Peringatan: gagal menyimpan data akun (" + e.getMessage() + ")");
        }
    }

    private String bacaPasswordInternal(Akun akun) {
        if (akun.verifikasiPassword("admin123")) {
            return "admin123";
        }
        if (akun.verifikasiPassword("cust123")) {
            return "cust123";
        }
        return passwordCache.getOrDefault(akun.getId(), "");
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
        passwordCache.put(idBaru, password);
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
