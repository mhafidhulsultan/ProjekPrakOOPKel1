package service;

import exception.DataNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Akun;
import model.Barang;
import model.Customer;
import model.ListBarang;

/**
 * Repositori persistensi isi {@link model.Keranjang} tiap {@link Customer}
 * pada berkas teks ({@code data/keranjang.txt}).
 */
public class KeranjangRepository {
    private static final String HEADER = "# CustomerId|BarangId|Jumlah";

    private final String filePath;

    /**
     * Membuat instance {@code KeranjangRepository} dengan lokasi berkas default.
     */
    public KeranjangRepository() {
        this("data/keranjang.txt");
    }

    /**
     * Membuat instance {@code KeranjangRepository} dengan lokasi berkas kustom.
     *
     * @param filePath lokasi berkas keranjang
     */
    public KeranjangRepository(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Memuat isi keranjang seluruh customer dari berkas teks.
     * Jumlah item yang melebihi stok katalog akan disesuaikan otomatis.
     *
     * @param authService layanan akun untuk mencari objek {@link Customer}
     * @param listBarang  katalog barang untuk memvalidasi item dan stok
     */
    public void muat(AuthService authService, ListBarang listBarang) {
        if (filePath == null || filePath.isBlank() || authService == null || listBarang == null) {
            return;
        }
        try {
            for (String line : TextStorage.readDataLines(filePath)) {
                List<String> parts = TextStorage.decodeFields(line);
                if (parts.size() < 3) {
                    continue;
                }
                Akun akun = authService.cariById(parts.get(0).trim());
                if (!(akun instanceof Customer customer)) {
                    continue;
                }
                String barangId = parts.get(1).trim();
                int jumlah;
                try {
                    jumlah = Integer.parseInt(parts.get(2).trim());
                } catch (NumberFormatException e) {
                    continue;
                }
                if (jumlah <= 0) {
                    continue;
                }
                try {
                    Barang katalogItem = listBarang.cariById(barangId);
                    int validQty = Math.min(jumlah, katalogItem.getStok());
                    if (validQty > 0) {
                        customer.getKeranjang().tambahBarang(katalogItem, validQty);
                    }
                } catch (DataNotFoundException ignored) {
                    // Barang sudah dihapus dari katalog; lewati secara aman.
                }
            }
        } catch (IOException e) {
            System.err.println("Peringatan: gagal memuat data keranjang (" + e.getMessage() + ")");
        }
    }

    /**
     * Menyimpan isi keranjang seluruh customer terdaftar secara atomik ke berkas teks.
     *
     * @param authService layanan akun yang menyimpan daftar seluruh customer
     */
    public void simpanSemua(AuthService authService) {
        if (filePath == null || filePath.isBlank() || authService == null) {
            return;
        }
        ArrayList<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Akun akun : authService.getDaftarAkun()) {
            if (akun instanceof Customer customer) {
                for (Barang item : customer.getKeranjang().getBarang()) {
                    lines.add(TextStorage.encodeFields(
                            customer.getId(),
                            item.getId(),
                            String.valueOf(item.getStok())));
                }
            }
        }
        try {
            TextStorage.writeLinesAtomic(filePath, lines);
        } catch (IOException e) {
            System.err.println("Peringatan: gagal menyimpan data keranjang (" + e.getMessage() + ")");
        }
    }
}
