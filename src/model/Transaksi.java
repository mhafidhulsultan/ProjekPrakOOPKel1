package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Merepresentasikan transaksi checkout yang dibuat oleh {@link Customer}
 * dan menunggu persetujuan dari {@link Admin}.
 */
public class Transaksi {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    private final String idTransaksi;
    private final Customer akun;
    private final ArrayList<Barang> barang;
    private final Pembayaran pembayaran;
    private final LocalDateTime tanggalTransaksi;
    private boolean diterima;

    /**
     * Membuat instance {@code Transaksi} baru dari hasil checkout pelanggan.
     *
     * @param idTransaksi kode unik transaksi
     * @param akun        pelanggan yang melakukan checkout
     * @param barang      daftar barang yang dibeli
     * @param pembayaran  metode pembayaran yang dipilih
     */
    public Transaksi(String idTransaksi, Customer akun, ArrayList<Barang> barang, Pembayaran pembayaran) {
        this(idTransaksi, akun, barang, pembayaran, LocalDateTime.now(), false);
    }

    /**
     * Membuat instance {@code Transaksi} dengan waktu dan status tersimpan (untuk pemulihan dari berkas).
     *
     * @param idTransaksi      kode unik transaksi
     * @param akun             pelanggan yang melakukan checkout
     * @param barang           daftar barang yang dibeli
     * @param pembayaran       metode pembayaran yang dipilih
     * @param tanggalTransaksi waktu transaksi asli
     * @param diterima         status persetujuan admin
     */
    public Transaksi(String idTransaksi, Customer akun, ArrayList<Barang> barang,
                     Pembayaran pembayaran, LocalDateTime tanggalTransaksi, boolean diterima) {
        if (idTransaksi == null || idTransaksi.trim().isEmpty()) {
            throw new IllegalArgumentException("ID transaksi tidak boleh kosong.");
        }
        if (akun == null) {
            throw new IllegalArgumentException("Akun customer tidak boleh null.");
        }
        if (barang == null || barang.isEmpty()) {
            throw new IllegalArgumentException("Daftar barang transaksi tidak boleh kosong.");
        }
        if (pembayaran == null) {
            throw new IllegalArgumentException("Metode pembayaran harus dipilih.");
        }
        this.idTransaksi = idTransaksi;
        this.akun = akun;
        this.barang = new ArrayList<>(barang);
        this.pembayaran = pembayaran;
        this.tanggalTransaksi = tanggalTransaksi == null ? LocalDateTime.now() : tanggalTransaksi;
        this.diterima = diterima;
    }

    /**
     * Mengembalikan kode unik transaksi.
     *
     * @return ID transaksi
     */
    public String getIdTransaksi() {
        return idTransaksi;
    }

    /**
     * Mengembalikan akun pelanggan pemilik transaksi.
     *
     * @return objek {@link Customer}
     */
    public Customer getAkun() {
        return akun;
    }

    /**
     * Mengembalikan daftar barang yang dibeli sebagai list baca-saja.
     *
     * @return daftar barang transaksi
     */
    public List<Barang> getBarang() {
        return Collections.unmodifiableList(barang);
    }

    /**
     * Mengembalikan metode pembayaran yang digunakan pada transaksi ini.
     *
     * @return objek {@link Pembayaran}
     */
    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    /**
     * Mengembalikan waktu pembuatan transaksi.
     *
     * @return tanggal dan waktu transaksi
     */
    public LocalDateTime getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    /**
     * Memeriksa apakah transaksi sudah diterima oleh admin.
     *
     * @return {@code true} jika transaksi sudah diterima
     */
    public boolean isDiterima() {
        return diterima;
    }

    /**
     * Mengubah status persetujuan transaksi oleh admin.
     *
     * @param diterima {@code true} jika transaksi diterima
     */
    public void setDiterima(boolean diterima) {
        this.diterima = diterima;
    }

    /**
     * Menghitung total nominal seluruh item pada transaksi.
     *
     * @return total biaya transaksi
     */
    public double hitungTotal() {
        double total = 0.0;
        for (Barang item : barang) {
            total += item.getHarga() * item.getStok();
        }
        return total;
    }

    @Override
    public String toString() {
        String status = diterima ? "DITERIMA" : "MENUNGGU PERSETUJUAN";
        return String.format(INDONESIA, "[%s] %s | Customer: %s | Metode: %s | Total: Rp %,.0f | Status: %s",
                idTransaksi,
                tanggalTransaksi.format(FORMATTER),
                akun.getNamaLengkap(),
                pembayaran.getNamaMetode(),
                hitungTotal(),
                status);
    }
}
