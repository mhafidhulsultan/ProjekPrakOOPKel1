package model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Merepresentasikan akun Administrator pada marketplace senjata api.
 * Mewarisi {@link Akun} dengan hak akses pengelolaan katalog barang
 * (tambah, edit, hapus) dan persetujuan transaksi pelanggan.
 */
public class Admin extends Akun {
    private String kodeOtorisasi;

    /**
     * Membuat instance {@code Admin} baru.
     *
     * @param id            kode unik admin (misalnya {@code ADM-001})
     * @param username      username login admin
     * @param password      password login admin
     * @param namaLengkap   nama lengkap admin
     * @param kodeOtorisasi kode otorisasi internal pengelola gudang senjata
     */
    public Admin(String id, String username, String password, String namaLengkap, String kodeOtorisasi) {
        super(id, username, password, namaLengkap);
        this.kodeOtorisasi = (kodeOtorisasi == null || kodeOtorisasi.trim().isEmpty())
                ? "AUTH-DEFAULT"
                : kodeOtorisasi.trim();
    }

    /**
     * Konstruktor overloaded {@code Admin} tanpa kode otorisasi kustom.
     *
     * @param id          kode unik admin
     * @param username    username login admin
     * @param password    password login admin
     * @param namaLengkap nama lengkap admin
     */
    public Admin(String id, String username, String password, String namaLengkap) {
        this(id, username, password, namaLengkap, "AUTH-DEFAULT");
    }

    /**
     * Mengembalikan kode otorisasi admin.
     *
     * @return kode otorisasi
     */
    public String getKodeOtorisasi() {
        return kodeOtorisasi;
    }

    /**
     * Memperbarui kode otorisasi admin.
     *
     * @param kodeOtorisasi kode otorisasi baru
     */
    public void setKodeOtorisasi(String kodeOtorisasi) {
        if (kodeOtorisasi == null || kodeOtorisasi.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode otorisasi tidak boleh kosong.");
        }
        this.kodeOtorisasi = kodeOtorisasi.trim();
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public List<String> getHakAkses() {
        return Collections.unmodifiableList(Arrays.asList(
                "TAMBAH_BARANG",
                "EDIT_BARANG",
                "HAPUS_BARANG",
                "LIHAT_TRANSAKSI",
                "TERIMA_TRANSAKSI"
        ));
    }

    @Override
    public String tampilkanProfil() {
        return String.format("Admin [%s] %s (@%s) | Otorisasi: %s",
                getId(), getNamaLengkap(), getUsername(), kodeOtorisasi);
    }
}
