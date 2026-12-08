package model;

import java.util.Locale;
import service.TextStorage;

/**
 * Merepresentasikan entitas barang katalog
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
     * @param id       kode unik barang (misalnya {@code PHN-001})
     * @param nama     nama produk
     * @param kategori kategori produk (misalnya Flagship, Foldable, Compact)
     * @param kaliber  varian dalam kolom keempat katalog
     * @param harga    harga satuan barang dalam Rupiah
     * @param stok     jumlah stok tersedia
     */
    public Barang(String id, String nama, String kategori, String kaliber, double harga, int stok) {
        if (!Double.isFinite(harga) || harga < 0) {
            throw new IllegalArgumentException("Harga barang harus berupa angka nol atau lebih.");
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

    /**
     * Mengembalikan kode unik barang.
     *
     * @return ID barang
     */
    public String getId() {
        return id;
    }

    /**
     * Mengubah kode unik barang.
     *
     * @param id ID barang baru
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Mengembalikan nama barang.
     *
     * @return nama barang
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengubah nama barang.
     *
     * @param nama nama barang baru
     */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /**
     * Mengembalikan kategori barang.
     *
     * @return kategori barang
     */
    public String getKategori() {
        return kategori;
    }

    /**
     * Mengubah kategori barang.
     *
     * @param kategori kategori barang baru
     */
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    /**
     * Mengembalikan spesifikasi kaliber barang.
     *
     * @return kaliber barang
     */
    public String getKaliber() {
        return kaliber;
    }

    /**
     * Mengembalikan varian produk pada kolom keempat katalog.
     * @return keterangan varian
     */
    public String getVarian() {
        return getKaliber();
    }

    /**
     * Mengubah spesifikasi kaliber barang.
     *
     * @param kaliber kaliber baru
     */
    public void setKaliber(String kaliber) {
        this.kaliber = kaliber;
    }

    /**
     * Mengembalikan harga satuan barang dalam Rupiah.
     *
     * @return harga satuan
     */
    public double getHarga() {
        return harga;
    }

    /**
     * Memperbarui harga satuan barang.
     *
     * @param harga harga baru (tidak boleh negatif)
     */
    public void setHarga(double harga) {
        if (!Double.isFinite(harga) || harga < 0) {
            throw new IllegalArgumentException("Harga barang harus berupa angka nol atau lebih.");
        }
        this.harga = harga;
    }

    /**
     * Mengembalikan jumlah stok barang yang tersedia.
     *
     * @return jumlah stok
     */
    public int getStok() {
        return stok;
    }

    /**
     * Memperbarui jumlah stok barang.
     *
     * @param stok jumlah stok baru (tidak boleh negatif)
     */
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
