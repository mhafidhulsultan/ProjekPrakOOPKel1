package driver;

import exception.DataNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import model.Akun;
import model.Barang;
import model.Customer;
import model.Invoice;
import model.Keranjang;
import model.ListBarang;
import model.Pembayaran;
import model.Transaksi;
import service.AuthService;
import service.KeranjangRepository;
import service.LogService;
import service.TransaksiRepository;

/**
 * Penggerak operasi khusus {@link Customer}.
 * Menangani penelusuran katalog {@link Barang}, pengelolaan {@link Keranjang},
 * proses checkout beserta pemilihan {@link Pembayaran}, dan riwayat belanja ({@link Invoice}).
 */
public class CustomerDriver extends Driver {
    private static int transaksiCounter = 1;

    private final Customer akun;
    private Transaksi transaksi;
    private final ListBarang barang;
    private final ArrayList<Transaksi> listTransaksiSistem;
    private final String catalogFilePath;
    private final AuthService authService;
    private final KeranjangRepository keranjangRepo;
    private final TransaksiRepository transaksiRepo;
    private final LogService logService;

    /**
     * Membuat instance {@code CustomerDriver}.
     *
     * @param akun                akun {@link Customer} yang sedang login
     * @param barang              katalog barang bersama
     * @param listTransaksiSistem antrean transaksi bersama yang dipantau admin
     * @param catalogFilePath     lokasi file teks katalog (opsional, boleh null)
     */
    public CustomerDriver(Customer akun, ListBarang barang,
                          ArrayList<Transaksi> listTransaksiSistem, String catalogFilePath) {
        this(akun, barang, listTransaksiSistem, catalogFilePath, null, null, null, null);
    }

    /**
     * Membuat instance {@code CustomerDriver} lengkap dengan persistensi keranjang,
     * transaksi, dan log aktivitas.
     *
     * @param akun                akun {@link Customer} yang sedang login
     * @param barang              katalog barang bersama
     * @param listTransaksiSistem antrean transaksi bersama yang dipantau admin
     * @param catalogFilePath     lokasi file teks katalog (opsional, boleh null)
     * @param authService         layanan akun untuk sinkronisasi keranjang semua customer (opsional)
     * @param keranjangRepo       repositori persistensi keranjang (opsional)
     * @param transaksiRepo       repositori persistensi transaksi (opsional)
     * @param logService          layanan pencatatan log aktivitas (opsional)
     */
    public CustomerDriver(Customer akun, ListBarang barang,
                          ArrayList<Transaksi> listTransaksiSistem, String catalogFilePath,
                          AuthService authService, KeranjangRepository keranjangRepo,
                          TransaksiRepository transaksiRepo, LogService logService) {
        if (akun == null) {
            throw new IllegalArgumentException("Akun customer tidak boleh null.");
        }
        if (barang == null || listTransaksiSistem == null) {
            throw new IllegalArgumentException("ListBarang dan listTransaksiSistem tidak boleh null.");
        }
        this.akun = akun;
        this.barang = barang;
        this.listTransaksiSistem = listTransaksiSistem;
        this.catalogFilePath = catalogFilePath;
        this.authService = authService;
        this.keranjangRepo = keranjangRepo;
        this.transaksiRepo = transaksiRepo;
        this.logService = logService;
    }

    /**
     * Menyelaraskan counter ID transaksi agar tidak bertabrakan dengan data tersimpan.
     *
     * @param minNextValue nilai minimum counter berikutnya
     */
    public static void sinkronkanTransaksiCounter(int minNextValue) {
        if (minNextValue > transaksiCounter) {
            transaksiCounter = minNextValue;
        }
    }

    /**
     * Konstruktor overloaded {@code CustomerDriver} dengan lokasi katalog default {@code data/barang.txt}.
     *
     * @param akun                akun {@link Customer} yang sedang login
     * @param barang              katalog barang bersama
     * @param listTransaksiSistem antrean transaksi bersama
     */
    public CustomerDriver(Customer akun, ListBarang barang, ArrayList<Transaksi> listTransaksiSistem) {
        this(akun, barang, listTransaksiSistem, "data/barang.txt");
    }

    @Override
    public Akun getAkun() {
        return akun;
    }

    /**
     * Mengembalikan objek {@link Customer} secara spesifik.
     *
     * @return akun customer aktif
     */
    public Customer getCustomer() {
        return akun;
    }

    /**
     * Mengembalikan transaksi terakhir yang dibuat pada sesi ini.
     *
     * @return transaksi terakhir, atau {@code null} jika belum checkout
     */
    public Transaksi getTransaksiTerakhir() {
        return transaksi;
    }

    @Override
    public String getRoleTitle() {
        return "PANEL CUSTOMER - ARMORY MARKETPLACE";
    }

    @Override
    public List<String> getMenuOptions() {
        return Collections.unmodifiableList(Arrays.asList(
                "Lihat Daftar Barang",
                "Tambah Barang ke Keranjang",
                "Lihat Keranjang Belanja",
                "Checkout & Pilih Metode Pembayaran",
                "Lihat History Belanja (Invoice Selesai)"
        ));
    }

    /**
     * Mengembalikan daftar seluruh barang yang dijual pada marketplace.
     *
     * @return daftar barang tersedia
     */
    public List<Barang> lihatDaftarBarang() {
        return barang.getBarang();
    }

    /**
     * Mencari barang berdasarkan kata kunci nama atau kategori.
     *
     * @param kataKunci kata kunci pencarian
     * @return daftar barang yang cocok
     */
    public ArrayList<Barang> cariBarang(String kataKunci) {
        return barang.cariBarang(kataKunci);
    }

    /**
     * Memasukkan barang dari katalog ke dalam {@link Keranjang} milik customer.
     *
     * @param idBarang kode unik barang di katalog
     * @param jumlah   jumlah unit yang ingin dibeli
     * @throws DataNotFoundException    jika ID barang tidak ditemukan di katalog
     * @throws IllegalArgumentException jika jumlah tidak valid atau melebihi stok
     */
    public void tambahKeKeranjang(String idBarang, int jumlah) throws DataNotFoundException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0.");
        }
        Barang itemKatalog = barang.cariById(idBarang);
        int jumlahDiKeranjang = 0;
        for (Barang item : akun.getKeranjang().getBarang()) {
            if (item.getId().equalsIgnoreCase(idBarang)) {
                jumlahDiKeranjang = item.getStok();
                break;
            }
        }
        if (jumlahDiKeranjang + jumlah > itemKatalog.getStok()) {
            throw new IllegalArgumentException("Stok tidak mencukupi. Sisa stok: " + itemKatalog.getStok());
        }
        akun.getKeranjang().tambahBarang(itemKatalog, jumlah);
        simpanKeranjang();
        catat("Keranjang", "KERANJANG_TAMBAH", itemKatalog.getId() + " x" + jumlah);
    }

    /**
     * Mengubah jumlah item yang sudah ada di keranjang customer.
     *
     * @param idBarang kode barang yang jumlahnya diubah
     * @param jumlah   jumlah baru
     * @throws DataNotFoundException    jika barang tidak ada di katalog
     * @throws IllegalArgumentException jika jumlah tidak valid atau melebihi stok
     */
    public void ubahJumlahKeranjang(String idBarang, int jumlah) throws DataNotFoundException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0.");
        }
        Barang itemKatalog = barang.cariById(idBarang);
        if (jumlah > itemKatalog.getStok()) {
            throw new IllegalArgumentException("Stok tidak mencukupi. Sisa stok: " + itemKatalog.getStok());
        }
        akun.getKeranjang().ubahJumlah(idBarang, jumlah);
        simpanKeranjang();
        catat("Keranjang", "KERANJANG_UBAH", itemKatalog.getId() + " -> x" + jumlah);
    }

    /**
     * Menghapus barang tertentu dari keranjang customer.
     *
     * @param idBarang kode barang yang akan dihapus
     * @return {@code true} jika berhasil dihapus
     */
    public boolean hapusDariKeranjang(String idBarang) {
        boolean terhapus = akun.getKeranjang().hapusBarang(idBarang);
        if (terhapus) {
            simpanKeranjang();
            catat("Keranjang", "KERANJANG_HAPUS", idBarang);
        }
        return terhapus;
    }

    /**
     * Mengosongkan seluruh isi keranjang customer.
     */
    public void kosongkanKeranjang() {
        if (!akun.getKeranjang().isKosong()) {
            akun.getKeranjang().kosongkan();
            simpanKeranjang();
            catat("Keranjang", "KERANJANG_KOSONG", "Seluruh item keranjang dihapus");
        }
    }

    /**
     * Mengembalikan {@link Keranjang} milik customer aktif.
     *
     * @return keranjang belanja
     */
    public Keranjang getKeranjang() {
        return akun.getKeranjang();
    }

    /**
     * Melakukan checkout seluruh isi keranjang dengan metode pembayaran yang dipilih,
     * mengurangi stok katalog, dan mengirimkan {@link Transaksi} ke antrean admin.
     *
     * @param metodePembayaran implementasi konkret {@link Pembayaran} (QRIS, Bank, atau COD)
     * @return objek {@link Transaksi} yang baru dibuat
     * @throws DataNotFoundException    jika salah satu barang di keranjang tidak lagi tersedia di katalog
     * @throws IllegalStateException    jika keranjang kosong atau pembayaran ditolak
     */
    public Transaksi checkout(Pembayaran metodePembayaran) throws DataNotFoundException {
        Keranjang keranjang = akun.getKeranjang();
        if (keranjang.isKosong()) {
            throw new IllegalStateException("Keranjang masih kosong. Tambahkan barang sebelum checkout.");
        }
        if (metodePembayaran == null) {
            throw new IllegalArgumentException("Metode pembayaran harus dipilih.");
        }

        // Validasi ketersediaan stok seluruh item terlebih dahulu sebelum mengurangi stok.
        List<Barang> itemKeranjang = keranjang.getBarang();
        for (Barang item : itemKeranjang) {
            Barang katalogItem = barang.cariById(item.getId());
            if (item.getStok() > katalogItem.getStok()) {
                throw new IllegalStateException("Stok '" + katalogItem.getNama()
                        + "' tidak mencukupi (tersisa " + katalogItem.getStok() + ").");
            }
        }

        double totalBayar = keranjang.hitungTotal();
        if (!metodePembayaran.prosesPembayaran(totalBayar)) {
            throw new IllegalStateException(
                    "Pembayaran melalui " + metodePembayaran.getNamaMetode() + " gagal diproses.");
        }

        for (Barang item : itemKeranjang) {
            Barang katalogItem = barang.cariById(item.getId());
            katalogItem.kurangiStok(item.getStok());
        }

        String idTransaksi = String.format("TRX-%04d", transaksiCounter++);
        ArrayList<Barang> itemDibeli = keranjang.salinIsiKeranjang();
        Transaksi transaksiBaru = new Transaksi(idTransaksi, akun, itemDibeli, metodePembayaran);

        this.transaksi = transaksiBaru;
        listTransaksiSistem.add(transaksiBaru);
        keranjang.kosongkan();
        simpanKatalogJikaTersedia();
        simpanKeranjang();
        if (transaksiRepo != null) {
            transaksiRepo.simpanSemua(listTransaksiSistem);
        }
        catat("Transaksi", "CHECKOUT",
                idTransaksi + " · " + metodePembayaran.getNamaMetode()
                        + " · " + itemDibeli.size() + " jenis barang");

        return transaksiBaru;
    }

    /**
     * Mengembalikan daftar riwayat belanja ({@link Invoice}) yang telah diterima oleh admin.
     *
     * @return daftar invoice selesai milik customer
     */
    public List<Invoice> lihatHistoryBelanja() {
        return akun.getInvoiceSelesai();
    }

    /**
     * Mengembalikan seluruh transaksi milik customer aktif, baik yang masih
     * menunggu persetujuan maupun yang sudah diterima admin.
     *
     * @return daftar transaksi milik customer
     */
    public List<Transaksi> lihatTransaksiSaya() {
        ArrayList<Transaksi> hasil = new ArrayList<>();
        for (Transaksi trx : listTransaksiSistem) {
            if (trx.getAkun().getId().equalsIgnoreCase(akun.getId())) {
                hasil.add(trx);
            }
        }
        return Collections.unmodifiableList(hasil);
    }

    private void simpanKatalogJikaTersedia() {
        if (catalogFilePath == null || catalogFilePath.trim().isEmpty()) {
            return;
        }
        try {
            barang.simpanKeFile(catalogFilePath);
        } catch (IOException e) {
            System.err.println("Peringatan: gagal menyimpan pembaruan stok ke " + catalogFilePath);
        }
    }

    private void simpanKeranjang() {
        if (keranjangRepo != null && authService != null) {
            keranjangRepo.simpanSemua(authService);
        }
    }

    private void catat(String kategori, String aksi, String keterangan) {
        if (logService != null) {
            logService.catatAktivitas(kategori, akun, aksi, keterangan);
        }
    }
}
