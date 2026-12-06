package driver;

import exception.DataNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import model.Admin;
import model.Akun;
import model.Barang;
import model.Invoice;
import model.ListBarang;
import model.Transaksi;

/**
 * Penggerak operasi khusus {@link Admin}.
 * Mengelola CRUD katalog {@link Barang} (tambah, edit, hapus) serta
 * peninjauan dan persetujuan {@link Transaksi} dari pelanggan.
 */
public class AdminDriver extends Driver {
    private static int invoiceCounter = 1;

    private final Admin akun;
    private final ListBarang listBarang;
    private final ArrayList<Transaksi> listTransaksi;
    private final String catalogFilePath;

    /**
     * Membuat instance {@code AdminDriver}.
     *
     * @param akun            akun {@link Admin} yang sedang login
     * @param listBarang      katalog barang bersama
     * @param listTransaksi   daftar transaksi bersama
     * @param catalogFilePath lokasi file teks katalog (opsional, boleh null jika tanpa auto-save)
     */
    public AdminDriver(Admin akun, ListBarang listBarang, ArrayList<Transaksi> listTransaksi, String catalogFilePath) {
        if (akun == null) {
            throw new IllegalArgumentException("Akun admin tidak boleh null.");
        }
        if (listBarang == null || listTransaksi == null) {
            throw new IllegalArgumentException("ListBarang dan listTransaksi tidak boleh null.");
        }
        this.akun = akun;
        this.listBarang = listBarang;
        this.listTransaksi = listTransaksi;
        this.catalogFilePath = catalogFilePath;
    }

    /**
     * Konstruktor overloaded {@code AdminDriver} dengan lokasi katalog default {@code data/barang.txt}.
     *
     * @param akun          akun {@link Admin} yang sedang login
     * @param listBarang    katalog barang bersama
     * @param listTransaksi daftar transaksi bersama
     */
    public AdminDriver(Admin akun, ListBarang listBarang, ArrayList<Transaksi> listTransaksi) {
        this(akun, listBarang, listTransaksi, "data/barang.txt");
    }

    @Override
    public Akun getAkun() {
        return akun;
    }

    /**
     * Mengembalikan objek {@link Admin} secara spesifik.
     *
     * @return akun admin aktif
     */
    public Admin getAdmin() {
        return akun;
    }

    @Override
    public String getRoleTitle() {
        return "PANEL ADMIN - ARMORY MARKETPLACE";
    }

    @Override
    public List<String> getMenuOptions() {
        return Collections.unmodifiableList(Arrays.asList(
                "Lihat Daftar Barang",
                "Tambah Barang Baru",
                "Edit Barang",
                "Hapus Barang",
                "Lihat Daftar Transaksi",
                "Terima Transaksi Pelanggan"
        ));
    }

    /**
     * Mengembalikan katalog barang yang dikelola admin.
     *
     * @return objek {@link ListBarang}
     */
    public ListBarang getListBarang() {
        return listBarang;
    }

    /**
     * Mengembalikan seluruh transaksi dalam bentuk list baca-saja.
     *
     * @return daftar transaksi
     */
    public List<Transaksi> getListTransaksi() {
        return Collections.unmodifiableList(listTransaksi);
    }

    /**
     * Mengembalikan daftar transaksi yang masih menunggu persetujuan admin.
     *
     * @return daftar transaksi berstatus pending
     */
    public ArrayList<Transaksi> getTransaksiPending() {
        ArrayList<Transaksi> pending = new ArrayList<>();
        for (Transaksi trx : listTransaksi) {
            if (!trx.isDiterima()) {
                pending.add(trx);
            }
        }
        return pending;
    }

    /**
     * Menambahkan barang baru ke katalog dan menyinkronkan ke file katalog bila dikonfigurasi.
     *
     * @param barang objek {@link Barang} baru
     */
    public void tambahBarang(Barang barang) {
        listBarang.tambahBarang(barang);
        simpanKatalogJikaTersedia();
    }

    /**
     * Memperbarui informasi barang yang sudah ada berdasarkan ID.
     *
     * @param idBarang     kode barang yang ingin diubah
     * @param namaBaru     nama barang baru
     * @param kategoriBaru kategori baru
     * @param kaliberBaru  kaliber baru
     * @param hargaBaru    harga satuan baru
     * @param stokBaru     jumlah stok baru
     * @throws DataNotFoundException jika barang dengan ID tersebut tidak ditemukan
     */
    public void editBarang(String idBarang, String namaBaru, String kategoriBaru,
                           String kaliberBaru, double hargaBaru, int stokBaru) throws DataNotFoundException {
        Barang target = listBarang.cariById(idBarang);
        if (namaBaru != null && !namaBaru.trim().isEmpty()) {
            target.setNama(namaBaru.trim());
        }
        if (kategoriBaru != null && !kategoriBaru.trim().isEmpty()) {
            target.setKategori(kategoriBaru.trim());
        }
        if (kaliberBaru != null && !kaliberBaru.trim().isEmpty()) {
            target.setKaliber(kaliberBaru.trim());
        }
        target.setHarga(hargaBaru);
        target.setStok(stokBaru);
        simpanKatalogJikaTersedia();
    }

    /**
     * Menghapus barang dari katalog berdasarkan ID.
     *
     * @param idBarang kode barang yang akan dihapus
     * @throws DataNotFoundException jika barang tidak ditemukan
     */
    public void hapusBarang(String idBarang) throws DataNotFoundException {
        listBarang.hapusById(idBarang);
        simpanKatalogJikaTersedia();
    }

    /**
     * Menerima transaksi pelanggan berdasarkan ID transaksi, mencetak {@link Invoice},
     * dan memasukkannya ke {@code invoiceSelesai} pada akun {@link model.Customer} terkait.
     *
     * @param idTransaksi kode unik transaksi yang akan diterima
     * @return objek {@link Invoice} yang baru diterbitkan
     * @throws DataNotFoundException jika transaksi tidak ditemukan
     * @throws IllegalStateException jika transaksi sudah pernah diterima sebelumnya
     */
    public Invoice terimaTransaksi(String idTransaksi) throws DataNotFoundException {
        Transaksi target = null;
        for (Transaksi trx : listTransaksi) {
            if (trx.getIdTransaksi().equalsIgnoreCase(idTransaksi)) {
                target = trx;
                break;
            }
        }
        if (target == null) {
            throw new DataNotFoundException("Transaksi dengan ID '" + idTransaksi + "' tidak ditemukan.");
        }
        if (target.isDiterima()) {
            throw new IllegalStateException("Transaksi '" + idTransaksi + "' sudah pernah diterima.");
        }

        target.setDiterima(true);
        String idInvoice = String.format("INV-%04d", invoiceCounter++);
        Invoice invoice = new Invoice(idInvoice, target, target.getPembayaran());
        target.getAkun().tambahInvoiceSelesai(invoice);
        return invoice;
    }

    private void simpanKatalogJikaTersedia() {
        if (catalogFilePath == null || catalogFilePath.trim().isEmpty()) {
            return;
        }
        try {
            listBarang.simpanKeFile(catalogFilePath);
        } catch (IOException e) {
            System.err.println(
                    "Peringatan: gagal menyimpan katalog ke " + catalogFilePath + " (" + e.getMessage() + ")");
        }
    }
}
