package model;

import java.util.Locale;
import service.TextStorage;

/**
 * Merepresentasikan entitas barang (senjata api / perlengkapan taktis)
 * yang dijual pada sistem marketplace.
 */
public class Barang {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    private String id;
    private String nama;
    private String kategori;
    private String kaliber;
    private double harga;
    private int stok;

    /**
     * Membuat instance {@code Barang} baru.
     *
     * @param id       kode unik barang (misalnya {@code WPN-001})
     * @param nama     nama senjata atau produk
     * @param kategori kategori produk (misalnya Pistol, Rifle, Shotgun)
     * @param kaliber  spesifikasi kaliber senjata
     * @param harga    harga satuan barang dalam Rupiah
     * @param stok     jumlah stok tersedia
     */
    public Barang(String id, String nama, String kategori, String kaliber, double harga, int stok) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga barang tidak boleh negatif.");
        }
        if (stok < 0) {
            throw new IllegalArgumentException("Stok barang tidak boleh negatif.");
        }
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.kaliber = kaliber;
        this.harga = harga;
        this.stok = stok;
    }

    /**
     * Membuat salinan {@code Barang} dengan jumlah stok tertentu (misalnya item di keranjang).
     *
     * @param sumber barang asal
     * @param jumlah jumlah unit yang diambil
     */
    public Barang(Barang sumber, int jumlah) {
        this(sumber.id, sumber.nama, sumber.kategori, sumber.kaliber, sumber.harga, jumlah);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getKaliber() {
        return kaliber;
    }

    public void setKaliber(String kaliber) {
        this.kaliber = kaliber;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga barang tidak boleh negatif.");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok barang tidak boleh negatif.");
        }
        this.stok = stok;
    }

    /**
     * Mengurangi stok barang ketika terjadi pembelian.
     *
     * @param jumlah jumlah unit yang dikurangi
     * @throws IllegalArgumentException jika jumlah tidak valid atau melebihi stok
     */
    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (jumlah > this.stok) {
            throw new IllegalArgumentException("Stok tidak mencukupi untuk " + this.nama + ".");
        }
        this.stok -= jumlah;
    }

    /**
     * Mengonversi data barang ke format baris teks untuk penyimpanan file {@code barang.txt}.
     *
     * @return representasi string terpisah tanda pipa ({@code |})
     */
    public String toFileFormat() {
        return TextStorage.encodeFields(
                id,
                nama,
                kategori,
                kaliber,
                String.format(Locale.ROOT, "%.0f", harga),
                String.valueOf(stok));
    }

    @Override
    public String toString() {
        return String.format(INDONESIA, "[%s] %s (%s | %s) - Rp %,.0f | Stok: %d",
                id, nama, kategori, kaliber, harga, stok);
    }
}
