package app;

import driver.AdminDriver;
import driver.CustomerDriver;
import driver.Driver;
import exception.AuthException;
import exception.DataNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import model.Admin;
import model.Akun;
import model.Barang;
import model.Customer;
import model.Invoice;
import model.ListBarang;
import model.Pembayaran;
import model.Transaksi;
import service.AuthService;
import service.KeranjangRepository;
import service.LogService;
import service.PembayaranFactory;
import service.TransaksiRepository;

/**
 * Titik masuk utama ({@code Main}) untuk backend sistem Mamat Gunshop.
 *
 * <p>Mengelola sesi aktif ({@link Akun} dan {@link Driver}) secara polimorfik:
 * saat pengguna melakukan {@link #login(String, String)}, sistem secara otomatis
 * mengarahkan sesi ke {@link AdminDriver} atau {@link CustomerDriver} sesuai peran akun.</p>
 */
public class Main {
    private static final String DEFAULT_CATALOG_PATH = "data/barang.txt";
    private static final String DEFAULT_ACCOUNTS_PATH = "data/akun.txt";
    private static final String DEFAULT_CARTS_PATH = "data/keranjang.txt";
    private static final String DEFAULT_TRANSACTIONS_PATH = "data/transaksi.txt";
    private static final String DEFAULT_LOGIN_LOG_PATH = "data/login_log.txt";
    private static final String DEFAULT_ACTIVITY_LOG_PATH = "data/aktivitas_log.txt";

    private final LogService logService;
    private final AuthService authService;
    private final ListBarang listBarang;
    private final KeranjangRepository keranjangRepo;
    private final TransaksiRepository transaksiRepo;
    private final ArrayList<Transaksi> listTransaksi;

    private Akun akun;
    private Driver driverAkun;

    /**
     * Membuat instance controller utama {@code Main} dan memuat seluruh data
     * persisten (akun, katalog, keranjang, serta transaksi) dari direktori {@code data/}.
     */
    public Main() {
        this.logService = new LogService(DEFAULT_LOGIN_LOG_PATH, DEFAULT_ACTIVITY_LOG_PATH);
        this.authService = new AuthService(DEFAULT_ACCOUNTS_PATH);
        this.listBarang = new ListBarang();
        this.keranjangRepo = new KeranjangRepository(DEFAULT_CARTS_PATH);
        this.transaksiRepo = new TransaksiRepository(DEFAULT_TRANSACTIONS_PATH);
        this.listTransaksi = new ArrayList<>();
        muatKatalogAwal();
        keranjangRepo.muat(authService, listBarang);
        transaksiRepo.muat(authService, listTransaksi);
    }

    /**
     * Memuat katalog barang dari {@code data/barang.txt} jika tersedia.
     */
    private void muatKatalogAwal() {
        try {
            listBarang.muatDariFile(DEFAULT_CATALOG_PATH);
        } catch (IOException e) {
            System.err.println("Peringatan: gagal memuat katalog awal (" + e.getMessage() + ")");
        }
    }

    /**
     * Mengembalikan layanan autentikasi untuk dipakai oleh CLI maupun antarmuka GUI.
     *
     * @return instance {@link AuthService}
     */
    public AuthService getAuthService() {
        return authService;
    }

    /**
     * Mengembalikan layanan pencatatan log login dan aktivitas sistem.
     *
     * @return instance {@link LogService}
     */
    public LogService getLogService() {
        return logService;
    }

    /**
     * Mengembalikan katalog barang bersama.
     *
     * @return instance {@link ListBarang}
     */
    public ListBarang getListBarang() {
        return listBarang;
    }

    /**
     * Mengembalikan daftar transaksi sistem.
     *
     * @return daftar {@link Transaksi}
     */
    public ArrayList<Transaksi> getListTransaksi() {
        return listTransaksi;
    }

    /**
     * Mengembalikan akun yang sedang login, atau {@code null} jika belum login.
     *
     * @return objek {@link Akun} aktif
     */
    public Akun getAkun() {
        return akun;
    }

    /**
     * Mengembalikan driver aktif ({@link AdminDriver} atau {@link CustomerDriver}) secara polimorfik.
     *
     * @return objek {@link Driver} aktif
     */
    public Driver getDriverAkun() {
        return driverAkun;
    }

    /**
     * Memproses autentikasi pengguna dan secara polimorfik membentuk {@link Driver}
     * yang sesuai dengan peran akun ({@link Admin} atau {@link Customer}).
     * Method ini dipanggil oleh layer GUI JavaFX maupun CLI.
     *
     * @param username username pengguna
     * @param password password pengguna
     * @return instance {@link Driver} yang siap digunakan
     * @throws AuthException jika kredensial tidak valid
     */
    public Driver login(String username, String password) throws AuthException {
        Driver aktif = bukaSesi(username, password);
        this.driverAkun = aktif;
        this.akun = aktif.getAkun();
        return aktif;
    }

    /**
     * Membuka sesi independen dengan katalog dan repositori bersama untuk satu klien.
     *
     * @param username nama pengguna
     * @param password kata sandi
     * @return driver yang hanya mewakili akun klien ini
     * @throws AuthException jika kredensial atau peran tidak valid
     */
    public Driver bukaSesi(String username, String password) throws AuthException {
        Akun pengguna;
        try {
            pengguna = authService.login(username, password);
        } catch (AuthException e) {
            logService.catatLogin(username, false, e.getMessage());
            throw e;
        }
        logService.catatLogin(pengguna.getUsername(), true, "Login sebagai " + pengguna.getRole());
        if (pengguna instanceof Admin admin) {
            return new AdminDriver(admin, listBarang, listTransaksi, DEFAULT_CATALOG_PATH, transaksiRepo, logService);
        }
        if (pengguna instanceof Customer customer) {
            return new CustomerDriver(customer, listBarang, listTransaksi, DEFAULT_CATALOG_PATH,
                    authService, keranjangRepo, transaksiRepo, logService);
        }
        throw new AuthException("Peran akun tidak dikenali.");
    }

    /**
     * Menjalankan alur login interaktif berbasis konsol (CLI) sesuai kontrak Class Diagram.
     */
    public void login() {
        Scanner scanner = new Scanner(System.in);
        boolean berjalan = true;

        System.out.println("============================================");
        System.out.println("   MAMAT GUNSHOP - BACKEND CLI DEMO    ");
        System.out.println("============================================");

        while (berjalan) {
            System.out.println("\n1. Login");
            System.out.println("2. Registrasi Customer Baru");
            System.out.println("0. Keluar Aplikasi");
            System.out.print("Pilih menu: ");
            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1":
                    prosesLoginCli(scanner);
                    break;
                case "2":
                    prosesRegistrasiCli(scanner);
                    break;
                case "0":
                    berjalan = false;
                    System.out.println("Terima kasih telah menggunakan Mamat Gunshop.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }

    /**
     * Mendaftarkan akun customer baru dari layer GUI maupun CLI.
     *
     * @param username     username unik pelanggan
     * @param password     password minimal 4 karakter
     * @param namaLengkap  nama lengkap pelanggan
     * @param nomorLisensi nomor anggota pelanggan
     * @return objek {@link Customer} yang baru dibuat
     * @throws AuthException jika username sudah terdaftar atau input tidak valid
     */
    public Customer registrasiCustomer(String username, String password, String namaLengkap, String nomorLisensi)
            throws AuthException {
        Customer customer = authService.registrasiCustomer(username, password, namaLengkap, nomorLisensi);
        logService.catatRegistrasi(customer);
        return customer;
    }

    /**
     * Mengakhiri sesi akun dan driver yang sedang aktif.
     */
    public void logout() {
        if (this.akun != null) {
            logService.catatLogout(this.akun);
        }
        this.akun = null;
        this.driverAkun = null;
    }

    private void prosesLoginCli(Scanner scanner) {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            Driver driver = login(username, password);
            System.out.println("Login berhasil sebagai " + akun.getRole() + " (" + akun.getNamaLengkap() + ").");
            if (driver instanceof AdminDriver) {
                jalankanMenuAdmin((AdminDriver) driver, scanner);
            } else if (driver instanceof CustomerDriver) {
                jalankanMenuCustomer((CustomerDriver) driver, scanner);
            }
        } catch (AuthException e) {
            System.out.println("[AUTH ERROR] " + e.getMessage());
        }
    }

    private void prosesRegistrasiCli(Scanner scanner) {
        System.out.print("Username baru  : ");
        String username = scanner.nextLine();
        System.out.print("Password baru  : ");
        String password = scanner.nextLine();
        System.out.print("Nama lengkap   : ");
        String nama = scanner.nextLine();
        System.out.print("Nomor anggota  : ");
        String lisensi = scanner.nextLine();

        try {
            Customer baru = authService.registrasiCustomer(username, password, nama, lisensi);
            System.out.println("Registrasi berhasil: " + baru.tampilkanProfil());
        } catch (AuthException e) {
            System.out.println("[REGISTRASI GAGAL] " + e.getMessage());
        }
    }

    private void jalankanMenuAdmin(AdminDriver adminDriver, Scanner scanner) {
        boolean aktif = true;
        while (aktif) {
            adminDriver.tampilkanMenu();
            System.out.print("Pilih aksi admin: ");
            String pilihan = scanner.nextLine().trim();

            try {
                switch (pilihan) {
                    case "1":
                        tampilkanDaftarBarang(adminDriver.getListBarang().getBarang());
                        break;
                    case "2":
                        System.out.print("ID Barang (cth PHN-007): ");
                        String id = scanner.nextLine().trim();
                        System.out.print("Nama Barang: ");
                        String nama = scanner.nextLine().trim();
                        System.out.print("Kategori: ");
                        String kategori = scanner.nextLine().trim();
                        System.out.print("Varian: ");
                        String kaliber = scanner.nextLine().trim();
                        System.out.print("Harga: ");
                        double harga = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("Stok: ");
                        int stok = Integer.parseInt(scanner.nextLine().trim());
                        adminDriver.tambahBarang(new Barang(id, nama, kategori, kaliber, harga, stok));
                        System.out.println("Barang berhasil ditambahkan.");
                        break;
                    case "3":
                        System.out.print("ID Barang yang diedit: ");
                        String idEdit = scanner.nextLine().trim();
                        System.out.print("Nama Baru: ");
                        String namaBaru = scanner.nextLine().trim();
                        System.out.print("Kategori Baru: ");
                        String katBaru = scanner.nextLine().trim();
                        System.out.print("Varian Baru: ");
                        String kalBaru = scanner.nextLine().trim();
                        System.out.print("Harga Baru: ");
                        double hargaBaru = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("Stok Baru: ");
                        int stokBaru = Integer.parseInt(scanner.nextLine().trim());
                        adminDriver.editBarang(idEdit, namaBaru, katBaru, kalBaru, hargaBaru, stokBaru);
                        System.out.println("Barang berhasil diperbarui.");
                        break;
                    case "4":
                        System.out.print("ID Barang yang dihapus: ");
                        String idHapus = scanner.nextLine().trim();
                        adminDriver.hapusBarang(idHapus);
                        System.out.println("Barang berhasil dihapus.");
                        break;
                    case "5":
                        List<Transaksi> semua = adminDriver.getListTransaksi();
                        if (semua.isEmpty()) {
                            System.out.println("Belum ada transaksi.");
                        } else {
                            for (Transaksi trx : semua) {
                                System.out.println(trx);
                            }
                        }
                        break;
                    case "6":
                        System.out.print("Masukkan ID Transaksi yang diterima: ");
                        String idTrx = scanner.nextLine().trim();
                        Invoice invoice = adminDriver.terimaTransaksi(idTrx);
                        System.out.println("Transaksi diterima! Invoice diterbitkan:");
                        System.out.println(invoice.formatInvoice());
                        break;
                    case "0":
                        logout();
                        aktif = false;
                        System.out.println("Logout berhasil.");
                        break;
                    default:
                        System.out.println("Pilihan tidak valid.");
                }
            } catch (DataNotFoundException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void jalankanMenuCustomer(CustomerDriver customerDriver, Scanner scanner) {
        boolean aktif = true;
        while (aktif) {
            customerDriver.tampilkanMenu();
            System.out.print("Pilih aksi customer: ");
            String pilihan = scanner.nextLine().trim();

            try {
                switch (pilihan) {
                    case "1":
                        tampilkanDaftarBarang(customerDriver.lihatDaftarBarang());
                        break;
                    case "2":
                        System.out.print("Masukkan ID Barang: ");
                        String idBarang = scanner.nextLine().trim();
                        System.out.print("Jumlah beli: ");
                        int jumlah = Integer.parseInt(scanner.nextLine().trim());
                        customerDriver.tambahKeKeranjang(idBarang, jumlah);
                        System.out.println("Barang berhasil ditambahkan ke keranjang.");
                        break;
                    case "3":
                        List<Barang> isi = customerDriver.getKeranjang().getBarang();
                        if (isi.isEmpty()) {
                            System.out.println("Keranjang belanja masih kosong.");
                        } else {
                            for (Barang item : isi) {
                                System.out.printf(Locale.forLanguageTag("id-ID"),
                                        "- [%s] %s x%d (Rp %,.0f)%n",
                                        item.getId(), item.getNama(), item.getStok(), item.getHarga() * item.getStok());
                            }
                            System.out.printf(Locale.forLanguageTag("id-ID"),
                                    "Total sementara: Rp %,.0f%n", customerDriver.getKeranjang().hitungTotal());
                        }
                        break;
                    case "4":
                        System.out.println("Pilih Metode Pembayaran: 1. QRIS | 2. Bank | 3. COD");
                        System.out.print("Pilihan: ");
                        String metode = scanner.nextLine().trim();
                        Pembayaran pembayaran = buatPembayaran(metode);
                        Transaksi trx = customerDriver.checkout(pembayaran);
                        System.out.println("Checkout berhasil! Menunggu persetujuan admin.");
                        System.out.println(trx);
                        break;
                    case "5":
                        List<Invoice> history = customerDriver.lihatHistoryBelanja();
                        if (history.isEmpty()) {
                            System.out.println("Belum ada transaksi selesai.");
                        } else {
                            for (Invoice inv : history) {
                                System.out.println(inv.formatInvoice());
                            }
                        }
                        break;
                    case "0":
                        logout();
                        aktif = false;
                        System.out.println("Logout berhasil.");
                        break;
                    default:
                        System.out.println("Pilihan tidak valid.");
                }
            } catch (DataNotFoundException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void tampilkanDaftarBarang(List<Barang> daftar) {
        if (daftar.isEmpty()) {
            System.out.println("Katalog barang kosong.");
            return;
        }
        System.out.println("\n--- Katalog Mamat Gunshop ---");
        for (Barang item : daftar) {
            System.out.println(item);
        }
    }

    /**
     * Membuat objek pembayaran konkret sesuai pilihan menu CLI.
     * Pemilihan dilakukan secara polimorfik melalui referensi {@link Pembayaran}.
     *
     * @param pilihan kode metode pembayaran ({@code 1} QRIS, {@code 2} Bank, {@code 3} COD)
     * @return implementasi {@link Pembayaran} yang sesuai
     * @throws IllegalArgumentException jika pilihan tidak dikenal
     */
    private Pembayaran buatPembayaran(String pilihan) {
        switch (pilihan) {
            case "1":
                return PembayaranFactory.buat("QRIS");
            case "2":
                return PembayaranFactory.buat("BANK", "BNI");
            case "3":
                return PembayaranFactory.buat("COD");
            default:
                throw new IllegalArgumentException("Pilihan metode pembayaran tidak valid.");
        }
    }

    /**
     * Entry point aplikasi. Secara default membuka antarmuka JavaFX.
     * Gunakan argumen {@code --cli} untuk menjalankan demo berbasis konsol.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg)) {
                new Main().login();
                return;
            }
        }
        if (java.util.Arrays.asList(args).contains("--web")) {
            web.StoreServer.main(args);
            return;
        }
        // JavaFX hanya diperlukan pada peluncuran desktop. Mode web cukup menggunakan JDK.
        try {
            Class.forName("gui.ArmoryApp").getMethod("launchApp", String[].class).invoke(null, (Object) args);
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new IllegalStateException("JavaFX gagal dibuka. Gunakan Buka-Web.bat atau ./run.sh --web.", e);
        }
    }
}
