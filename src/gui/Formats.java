package gui;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import model.Barang;
import model.Transaksi;

/**
 * Pemformat angka, tanggal, dan teks rincian transaksi untuk seluruh layar GUI.
 */
final class Formats {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final NumberFormat RUPIAH = NumberFormat.getNumberInstance(INDONESIA);
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", INDONESIA);

    static {
        RUPIAH.setMinimumFractionDigits(0);
        RUPIAH.setMaximumFractionDigits(0);
    }

    private Formats() {
    }

    /**
     * Memformat nominal menjadi teks Rupiah tanpa desimal.
     *
     * @param nilai nominal dalam Rupiah
     * @return teks seperti {@code Rp 8.500.000}
     */
    static String rupiah(double nilai) {
        return "Rp " + RUPIAH.format(nilai);
    }

    /**
     * Memformat tanggal dan waktu transaksi.
     *
     * @param waktu waktu transaksi
     * @return teks tanggal singkat Indonesia
     */
    static String tanggal(LocalDateTime waktu) {
        return waktu == null ? "-" : TANGGAL.format(waktu);
    }

    /**
     * Menyusun rincian transaksi multi-baris untuk dialog detail.
     *
     * @param transaksi transaksi yang ditampilkan
     * @return teks rincian transaksi
     */
    static String detailTransaksi(Transaksi transaksi) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID Transaksi : ").append(transaksi.getIdTransaksi()).append('\n');
        sb.append("Tanggal      : ").append(tanggal(transaksi.getTanggalTransaksi())).append('\n');
        sb.append("Customer     : ").append(transaksi.getAkun().getNamaLengkap())
                .append(" (@").append(transaksi.getAkun().getUsername()).append(")\n");
        sb.append("Metode       : ").append(transaksi.getPembayaran().getNamaMetode())
                .append(" (").append(transaksi.getPembayaran().getId()).append(")\n");
        sb.append("Status       : ")
                .append(transaksi.isDiterima() ? "Diterima" : "Menunggu persetujuan")
                .append('\n');
        sb.append("--------------------------------------------------\n");
        for (Barang item : transaksi.getBarang()) {
            double subtotal = item.getHarga() * item.getStok();
            sb.append(String.format("- %s x%d @ %s = %s%n",
                    item.getNama(), item.getStok(), rupiah(item.getHarga()), rupiah(subtotal)));
        }
        sb.append("--------------------------------------------------\n");
        sb.append("Total        : ").append(rupiah(transaksi.hitungTotal())).append('\n');
        return sb.toString();
    }
}
