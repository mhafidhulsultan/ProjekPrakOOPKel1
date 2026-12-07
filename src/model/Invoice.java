package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Merepresentasikan bukti pembelian ({@code Invoice}) yang diterbitkan setelah
 * {@link Transaksi} diterima oleh admin dan dimasukkan ke riwayat belanja {@link Customer}.
 */
public class Invoice {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    private final String idInvoice;
    private final Transaksi transaksi;
    private final Pembayaran pembayaran;
    private final LocalDateTime tanggalCetak;

    /**
     * Membuat instance {@code Invoice} baru untuk transaksi yang telah disetujui.
     *
     * @param idInvoice  kode unik invoice
     * @param transaksi  transaksi terkait
     * @param pembayaran metode pembayaran yang digunakan
     */
    public Invoice(String idInvoice, Transaksi transaksi, Pembayaran pembayaran) {
        this(idInvoice, transaksi, pembayaran, LocalDateTime.now());
    }

    /**
     * Membuat instance {@code Invoice} dengan waktu cetak tersimpan (untuk pemulihan dari berkas).
     *
     * @param idInvoice    kode unik invoice
     * @param transaksi    transaksi terkait
     * @param pembayaran   metode pembayaran yang digunakan
     * @param tanggalCetak waktu penerbitan invoice asli
     */
    public Invoice(String idInvoice, Transaksi transaksi, Pembayaran pembayaran, LocalDateTime tanggalCetak) {
        if (idInvoice == null || idInvoice.trim().isEmpty()) {
            throw new IllegalArgumentException("ID invoice tidak boleh kosong.");
        }
        if (transaksi == null || pembayaran == null) {
            throw new IllegalArgumentException("Transaksi dan pembayaran tidak boleh null.");
        }
        this.idInvoice = idInvoice;
        this.transaksi = transaksi;
        this.pembayaran = pembayaran;
        this.tanggalCetak = tanggalCetak == null ? LocalDateTime.now() : tanggalCetak;
    }

    /**
     * Mengembalikan kode unik invoice.
     *
     * @return ID invoice
     */
    public String getIdInvoice() {
        return idInvoice;
    }

    /**
     * Mengembalikan transaksi yang diterbitkan pada invoice ini.
     *
     * @return objek {@link Transaksi}
     */
    public Transaksi getTransaksi() {
        return transaksi;
    }

    /**
     * Mengembalikan metode pembayaran yang dipakai pada transaksi ini.
     *
     * @return objek {@link Pembayaran}
     */
    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    /**
     * Mengembalikan waktu penerbitan invoice.
     *
     * @return tanggal dan waktu cetak invoice
     */
    public LocalDateTime getTanggalCetak() {
        return tanggalCetak;
    }

    /**
     * Menghasilkan teks struk/invoice lengkap untuk ditampilkan pada CLI maupun GUI.
     *
     * @return teks ringkasan invoice
     */
    public String formatInvoice() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("            INVOICE PEMBELIAN           \n");
        sb.append("========================================\n");
        sb.append("ID Invoice   : ").append(idInvoice).append("\n");
        sb.append("ID Transaksi : ").append(transaksi.getIdTransaksi()).append("\n");
        sb.append("Tanggal      : ").append(tanggalCetak.format(FORMATTER)).append("\n");
        sb.append("Customer     : ").append(transaksi.getAkun().getNamaLengkap()).append("\n");
        sb.append("Pembayaran   : ").append(pembayaran.toString()).append("\n");
        sb.append("----------------------------------------\n");
        for (Barang item : transaksi.getBarang()) {
            double subtotal = item.getHarga() * item.getStok();
            sb.append(String.format(INDONESIA, "- %s x%d @ Rp %,.0f = Rp %,.0f%n",
                    item.getNama(), item.getStok(), item.getHarga(), subtotal));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format(INDONESIA, "TOTAL BAYAR  : Rp %,.0f%n", transaksi.hitungTotal()));
        sb.append("========================================");
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format(INDONESIA, "[%s] Transaksi %s | %s | Total: Rp %,.0f",
                idInvoice, transaksi.getIdTransaksi(), pembayaran.getNamaMetode(), transaksi.hitungTotal());
    }
}
