package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Merepresentasikan akun Pelanggan ({@code Customer}) pada marketplace senjata api.
 * Mewarisi {@link Akun} serta memiliki {@link Keranjang} belanja dan riwayat
 * {@link Invoice} yang telah selesai ({@code invoiceSelesai}).
 */
public class Customer extends Akun {
    private final Keranjang keranjang;
    private final ArrayList<Invoice> invoiceSelesai;
    private String nomorLisensi;

    /**
     * Membuat instance {@code Customer} baru dengan keranjang kosong dan riwayat invoice kosong.
     *
     * @param id           kode unik pelanggan (misalnya {@code CST-001})
     * @param username     username login pelanggan
     * @param password     password login pelanggan
     * @param namaLengkap  nama lengkap pelanggan
     * @param nomorLisensi nomor lisensi kepemilikan / izin pembelian
     */
    public Customer(String id, String username, String password, String namaLengkap, String nomorLisensi) {
        super(id, username, password, namaLengkap);
        this.keranjang = new Keranjang();
        this.invoiceSelesai = new ArrayList<>();
        this.nomorLisensi = (nomorLisensi == null || nomorLisensi.trim().isEmpty())
                ? "LIC-UNVERIFIED"
                : nomorLisensi.trim();
    }

    /**
     * Konstruktor overloaded {@code Customer} tanpa nomor lisensi kustom.
     *
     * @param id          kode unik pelanggan
     * @param username    username login pelanggan
     * @param password    password login pelanggan
     * @param namaLengkap nama lengkap pelanggan
     */
    public Customer(String id, String username, String password, String namaLengkap) {
        this(id, username, password, namaLengkap, "LIC-STANDARD");
    }

    /**
     * Mengembalikan objek {@link Keranjang} milik pelanggan.
     *
     * @return keranjang belanja pelanggan
     */
    public Keranjang getKeranjang() {
        return keranjang;
    }

    /**
     * Mengembalikan daftar riwayat {@link Invoice} yang telah disetujui admin
     * sebagai list baca-saja.
     *
     * @return daftar invoice selesai
     */
    public List<Invoice> getInvoiceSelesai() {
        return Collections.unmodifiableList(invoiceSelesai);
    }

    /**
     * Menambahkan {@link Invoice} baru ke riwayat belanja selesai milik pelanggan.
     * Dipanggil saat admin menerima transaksi pelanggan.
     *
     * @param invoice invoice yang sudah tercetak
     */
    public void tambahInvoiceSelesai(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice tidak boleh null.");
        }
        this.invoiceSelesai.add(invoice);
    }

    /**
     * Mengembalikan nomor lisensi pelanggan.
     *
     * @return nomor lisensi
     */
    public String getNomorLisensi() {
        return nomorLisensi;
    }

    /**
     * Memperbarui nomor lisensi pelanggan.
     *
     * @param nomorLisensi nomor lisensi baru
     */
    public void setNomorLisensi(String nomorLisensi) {
        if (nomorLisensi == null || nomorLisensi.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor lisensi tidak boleh kosong.");
        }
        this.nomorLisensi = nomorLisensi.trim();
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }

    @Override
    public List<String> getHakAkses() {
        return Collections.unmodifiableList(Arrays.asList(
                "LIHAT_BARANG",
                "KELOLA_KERANJANG",
                "CHECKOUT",
                "LIHAT_HISTORY_BELANJA"
        ));
    }

    @Override
    public String tampilkanProfil() {
        return String.format("Customer [%s] %s (@%s) | Lisensi: %s | Transaksi Selesai: %d",
                getId(), getNamaLengkap(), getUsername(), nomorLisensi, invoiceSelesai.size());
    }
}
