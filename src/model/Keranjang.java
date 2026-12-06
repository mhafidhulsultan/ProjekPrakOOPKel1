package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Merepresentasikan keranjang belanja milik seorang {@link Customer}.
 * Menyimpan daftar {@link Barang} beserta kuantitas yang dipilih sebelum checkout.
 */
public class Keranjang {
    private final ArrayList<Barang> barang;

    /**
     * Membuat instance {@code Keranjang} kosong.
     */
    public Keranjang() {
        this.barang = new ArrayList<>();
    }

    /**
     * Mengembalikan daftar item di keranjang sebagai list baca-saja.
     *
     * @return daftar barang dalam keranjang
     */
    public List<Barang> getBarang() {
        return Collections.unmodifiableList(barang);
    }

    /**
     * Menambahkan barang ke dalam keranjang. Jika ID barang sudah ada,
     * jumlahnya akan diakumulasikan.
     *
     * @param item   barang dari katalog
     * @param jumlah jumlah unit yang ditambahkan
     */
    public void tambahBarang(Barang item, int jumlah) {
        if (item == null || jumlah <= 0) {
            throw new IllegalArgumentException("Barang tidak valid atau jumlah harus lebih dari 0.");
        }
        for (Barang existing : barang) {
            if (existing.getId().equalsIgnoreCase(item.getId())) {
                existing.setStok(existing.getStok() + jumlah);
                return;
            }
        }
        barang.add(new Barang(item, jumlah));
    }

    /**
     * Mengubah jumlah item yang sudah ada di keranjang.
     *
     * @param idBarang kode barang yang jumlahnya diubah
     * @param jumlah   jumlah baru, harus lebih dari 0
     * @throws IllegalArgumentException jika jumlah tidak valid atau barang tidak ada di keranjang
     */
    public void ubahJumlah(String idBarang, int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0.");
        }
        for (Barang item : barang) {
            if (item.getId().equalsIgnoreCase(idBarang)) {
                item.setStok(jumlah);
                return;
            }
        }
        throw new IllegalArgumentException("Barang dengan ID '" + idBarang + "' tidak ada di keranjang.");
    }

    /**
     * Menghapus barang dari keranjang berdasarkan ID.
     *
     * @param idBarang kode barang yang ingin dihapus
     * @return {@code true} jika barang berhasil dihapus, {@code false} jika tidak ditemukan
     */
    public boolean hapusBarang(String idBarang) {
        return barang.removeIf(item -> item.getId().equalsIgnoreCase(idBarang));
    }

    /**
     * Menghitung total harga seluruh barang yang ada di keranjang.
     *
     * @return total nilai belanja
     */
    public double hitungTotal() {
        double total = 0.0;
        for (Barang item : barang) {
            total += item.getHarga() * item.getStok();
        }
        return total;
    }

    /**
     * Memeriksa apakah keranjang dalam keadaan kosong.
     *
     * @return {@code true} jika tidak ada barang di keranjang
     */
    public boolean isKosong() {
        return barang.isEmpty();
    }

    /**
     * Mengosongkan seluruh isi keranjang setelah checkout berhasil.
     */
    public void kosongkan() {
        barang.clear();
    }

    /**
     * Membuat salinan daftar barang di keranjang untuk dicatat pada {@link Transaksi}.
     *
     * @return salinan {@code ArrayList<Barang>}
     */
    public ArrayList<Barang> salinIsiKeranjang() {
        ArrayList<Barang> salinan = new ArrayList<>();
        for (Barang item : barang) {
            salinan.add(new Barang(item, item.getStok()));
        }
        return salinan;
    }
}
