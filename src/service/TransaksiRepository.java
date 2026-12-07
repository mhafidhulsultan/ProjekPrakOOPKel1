package service;

import driver.AdminDriver;
import driver.CustomerDriver;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.Akun;
import model.Bank;
import model.Barang;
import model.Customer;
import model.Invoice;
import model.Pembayaran;
import model.Transaksi;

/**
 * Repositori persistensi {@link Transaksi} dan {@link Invoice} berbasis berkas teks
 * ({@code data/transaksi.txt}), termasuk snapshot item yang dibeli agar riwayat
 * tidak berubah meskipun katalog diedit atau dihapus di kemudian hari.
 */
public class TransaksiRepository {
    private static final String HEADER =
            "# IdTrx|CustomerId|TanggalTrx|Metode|IdPay|DetailPay|Diterima|IdInvoice|TanggalInvoice|Items";

    private final String filePath;

    /**
     * Membuat instance {@code TransaksiRepository} dengan lokasi berkas default.
     */
    public TransaksiRepository() {
        this("data/transaksi.txt");
    }

    /**
     * Membuat instance {@code TransaksiRepository} dengan lokasi berkas kustom.
     *
     * @param filePath lokasi berkas transaksi
     */
    public TransaksiRepository(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Memuat seluruh transaksi dan invoice dari berkas teks, mengaitkan invoice
     * ke riwayat belanja customer terkait, dan menyelaraskan counter ID.
     *
     * @param authService   layanan akun untuk mencocokkan pemilik transaksi
     * @param listTransaksi daftar transaksi tujuan
     */
    public void muat(AuthService authService, List<Transaksi> listTransaksi) {
        if (filePath == null || filePath.isBlank() || authService == null || listTransaksi == null) {
            return;
        }
        int maxTrx = 0;
        int maxInv = 0;
        int maxPay = 0;

        try {
            for (String line : TextStorage.readDataLines(filePath)) {
                List<String> parts = TextStorage.decodeFields(line);
                if (parts.size() < 10) {
                    continue;
                }
                String idTrx = parts.get(0).trim();
                Akun akun = authService.cariById(parts.get(1).trim());
                if (!(akun instanceof Customer customer) || idTrx.isEmpty()) {
                    continue;
                }
                LocalDateTime tglTrx = parseWaktu(parts.get(2));
                String metode = parts.get(3).trim();
                String idPay = parts.get(4).trim();
                String detailPay = parts.get(5).trim();
                boolean diterima = Boolean.parseBoolean(parts.get(6).trim());
                String idInv = parts.get(7).trim();
                LocalDateTime tglInv = parseWaktu(parts.get(8));
                ArrayList<Barang> items = decodeItems(parts.get(9));
                if (items.isEmpty()) {
                    continue;
                }

                Pembayaran pembayaran;
                try {
                    pembayaran = PembayaranFactory.buatDenganId(idPay, metode, detailPay);
                } catch (IllegalArgumentException e) {
                    continue;
                }

                Transaksi transaksi = new Transaksi(idTrx, customer, items, pembayaran, tglTrx, diterima);
                listTransaksi.add(transaksi);

                if (diterima && !idInv.isEmpty()) {
                    Invoice invoice = new Invoice(idInv, transaksi, pembayaran, tglInv);
                    customer.tambahInvoiceSelesai(invoice);
                    maxInv = Math.max(maxInv, extractNumber(idInv, "INV-"));
                }

                maxTrx = Math.max(maxTrx, extractNumber(idTrx, "TRX-"));
                maxPay = Math.max(maxPay, extractNumber(idPay, "PAY-"));
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Peringatan: gagal memuat data transaksi (" + e.getMessage() + ")");
        }

        CustomerDriver.sinkronkanTransaksiCounter(maxTrx + 1);
        AdminDriver.sinkronkanInvoiceCounter(maxInv + 1);
        PembayaranFactory.sinkronkanCounter(maxPay + 1);
    }

    /**
     * Menyimpan seluruh daftar transaksi beserta invoice terkait secara atomik ke berkas teks.
     *
     * @param listTransaksi daftar seluruh transaksi sistem
     */
    public void simpanSemua(List<Transaksi> listTransaksi) {
        if (filePath == null || filePath.isBlank() || listTransaksi == null) {
            return;
        }
        ArrayList<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Transaksi trx : listTransaksi) {
            Pembayaran pay = trx.getPembayaran();
            String detailPay = (pay instanceof Bank bank) ? bank.getIdBank() : "-";
            Invoice invoice = cariInvoiceUntukTransaksi(trx);
            String idInv = invoice == null ? "" : invoice.getIdInvoice();
            String tglInv = invoice == null ? "" : invoice.getTanggalCetak().toString();
            lines.add(TextStorage.encodeFields(
                    trx.getIdTransaksi(),
                    trx.getAkun().getId(),
                    trx.getTanggalTransaksi().toString(),
                    pay.getNamaMetode(),
                    pay.getId(),
                    detailPay,
                    String.valueOf(trx.isDiterima()),
                    idInv,
                    tglInv,
                    encodeItems(trx.getBarang())));
        }
        try {
            TextStorage.writeLinesAtomic(filePath, lines);
        } catch (IOException e) {
            System.err.println("Peringatan: gagal menyimpan data transaksi (" + e.getMessage() + ")");
        }
    }

    private Invoice cariInvoiceUntukTransaksi(Transaksi transaksi) {
        for (Invoice invoice : transaksi.getAkun().getInvoiceSelesai()) {
            if (invoice.getTransaksi().getIdTransaksi().equalsIgnoreCase(transaksi.getIdTransaksi())) {
                return invoice;
            }
        }
        return null;
    }

    private String encodeItems(List<Barang> items) {
        ArrayList<String> encoded = new ArrayList<>();
        for (Barang item : items) {
            encoded.add(TextStorage.encodeWithDelimiter('~',
                    item.getId(),
                    item.getNama(),
                    item.getKategori(),
                    item.getKaliber(),
                    String.format(Locale.ROOT, "%.0f", item.getHarga()),
                    String.valueOf(item.getStok())));
        }
        return TextStorage.encodeWithDelimiter(';', encoded.toArray(new String[0]));
    }

    private ArrayList<Barang> decodeItems(String raw) {
        ArrayList<Barang> items = new ArrayList<>();
        for (String itemToken : TextStorage.decodeWithDelimiter(';', raw)) {
            if (itemToken.isEmpty()) {
                continue;
            }
            List<String> fields = TextStorage.decodeWithDelimiter('~', itemToken);
            if (fields.size() < 6) {
                continue;
            }
            try {
                double harga = Double.parseDouble(fields.get(4).trim());
                int jumlah = Integer.parseInt(fields.get(5).trim());
                if (jumlah <= 0) {
                    continue;
                }
                items.add(new Barang(fields.get(0), fields.get(1), fields.get(2), fields.get(3), harga, jumlah));
            } catch (IllegalArgumentException ignored) {
                // Lewati item rusak tanpa menggagalkan baris lainnya.
            }
        }
        return items;
    }

    private LocalDateTime parseWaktu(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private int extractNumber(String id, String prefix) {
        if (id == null || !id.startsWith(prefix)) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(prefix.length()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
