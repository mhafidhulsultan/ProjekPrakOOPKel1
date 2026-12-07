package service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.Akun;
import model.Customer;

/**
 * Layanan pencatatan log persisten berbasis berkas teks untuk riwayat login/akun
 * ({@code data/login_log.txt}) dan riwayat aktivitas transaksi/katalog ({@code data/aktivitas_log.txt}).
 */
public class LogService {
    private static final String LOGIN_HEADER = "# Timestamp|Username|Aksi|Keterangan";
    private static final String ACTIVITY_HEADER = "# Timestamp|Kategori|Pengguna|Aksi|Keterangan";

    private final String loginLogPath;
    private final String activityLogPath;

    /**
     * Membuat instance {@code LogService} dengan lokasi berkas log default.
     */
    public LogService() {
        this("data/login_log.txt", "data/aktivitas_log.txt");
    }

    /**
     * Membuat instance {@code LogService} dengan lokasi berkas log kustom.
     *
     * @param loginLogPath    lokasi berkas log login
     * @param activityLogPath lokasi berkas log aktivitas
     */
    public LogService(String loginLogPath, String activityLogPath) {
        this.loginLogPath = loginLogPath;
        this.activityLogPath = activityLogPath;
    }

    /**
     * Mencatat percobaan login (berhasil maupun gagal) ke berkas log login.
     *
     * @param username   username yang dicoba
     * @param berhasil   {@code true} jika login berhasil
     * @param keterangan keterangan status atau alasan gagal
     */
    public void catatLogin(String username, boolean berhasil, String keterangan) {
        String actor = (username == null || username.isBlank()) ? "-" : username.trim();
        String aksi = berhasil ? "LOGIN_BERHASIL" : "LOGIN_GAGAL";
        tulisLoginLog(actor, aksi, keterangan);
    }

    /**
     * Mencatat aktivitas logout pengguna ke berkas log login.
     *
     * @param akun akun yang keluar dari sesi
     */
    public void catatLogout(Akun akun) {
        if (akun == null) {
            return;
        }
        tulisLoginLog(akun.getUsername(), "LOGOUT", "Sesi " + akun.getRole() + " berakhir");
    }

    /**
     * Mencatat pendaftaran akun customer baru ke berkas log login.
     *
     * @param customer akun customer yang baru didaftarkan
     */
    public void catatRegistrasi(Customer customer) {
        if (customer == null) {
            return;
        }
        tulisLoginLog(customer.getUsername(), "REGISTRASI",
                "Akun " + customer.getId() + " (" + customer.getNamaLengkap() + ") dibuat");
    }

    /**
     * Mencatat aktivitas katalog, keranjang, atau transaksi ke berkas log aktivitas.
     *
     * @param kategori   kategori aktivitas ({@code Katalog}, {@code Keranjang}, atau {@code Transaksi})
     * @param aktor      akun pelaku aktivitas
     * @param aksi       kode aksi ringkas
     * @param keterangan rincian kejadian
     */
    public void catatAktivitas(String kategori, Akun aktor, String aksi, String keterangan) {
        if (activityLogPath == null || activityLogPath.isBlank()) {
            return;
        }
        String username = aktor == null ? "-" : aktor.getUsername();
        String line = TextStorage.encodeFields(
                LocalDateTime.now().toString(),
                kategori == null ? "Sistem" : kategori,
                username,
                aksi == null ? "-" : aksi,
                keterangan == null ? "" : keterangan);
        try {
            TextStorage.appendLine(activityLogPath, ACTIVITY_HEADER, line);
        } catch (IOException e) {
            System.err.println("Peringatan: gagal menulis log aktivitas (" + e.getMessage() + ")");
        }
    }

    /**
     * Membaca seluruh catatan log login dari berkas, diurutkan dari yang terbaru.
     *
     * @return daftar entri log login
     */
    public List<LogEntry> bacaLogLogin() {
        ArrayList<LogEntry> entries = new ArrayList<>();
        try {
            for (String line : TextStorage.readDataLines(loginLogPath)) {
                List<String> parts = TextStorage.decodeFields(line);
                if (parts.size() < 4) {
                    continue;
                }
                LocalDateTime waktu = parseWaktu(parts.get(0));
                if (waktu == null) {
                    continue;
                }
                entries.add(new LogEntry(waktu, "Login & akun", parts.get(1), parts.get(2), parts.get(3)));
            }
        } catch (IOException e) {
            System.err.println("Peringatan: gagal membaca log login (" + e.getMessage() + ")");
        }
        entries.sort(Comparator.comparing(LogEntry::getTimestamp).reversed());
        return entries;
    }

    /**
     * Membaca seluruh catatan log aktivitas dari berkas, diurutkan dari yang terbaru.
     *
     * @return daftar entri log aktivitas
     */
    public List<LogEntry> bacaLogAktivitas() {
        ArrayList<LogEntry> entries = new ArrayList<>();
        try {
            for (String line : TextStorage.readDataLines(activityLogPath)) {
                List<String> parts = TextStorage.decodeFields(line);
                if (parts.size() < 5) {
                    continue;
                }
                LocalDateTime waktu = parseWaktu(parts.get(0));
                if (waktu == null) {
                    continue;
                }
                entries.add(new LogEntry(waktu, parts.get(1), parts.get(2), parts.get(3), parts.get(4)));
            }
        } catch (IOException e) {
            System.err.println("Peringatan: gagal membaca log aktivitas (" + e.getMessage() + ")");
        }
        entries.sort(Comparator.comparing(LogEntry::getTimestamp).reversed());
        return entries;
    }

    /**
     * Menggabungkan log login dan log aktivitas menjadi satu riwayat terurut dari yang terbaru.
     *
     * @return daftar seluruh entri log
     */
    public List<LogEntry> bacaSemuaLog() {
        ArrayList<LogEntry> all = new ArrayList<>();
        all.addAll(bacaLogLogin());
        all.addAll(bacaLogAktivitas());
        all.sort(Comparator.comparing(LogEntry::getTimestamp).reversed());
        return all;
    }

    private void tulisLoginLog(String username, String aksi, String keterangan) {
        if (loginLogPath == null || loginLogPath.isBlank()) {
            return;
        }
        String line = TextStorage.encodeFields(
                LocalDateTime.now().toString(),
                username,
                aksi,
                keterangan == null ? "" : keterangan);
        try {
            TextStorage.appendLine(loginLogPath, LOGIN_HEADER, line);
        } catch (IOException e) {
            System.err.println("Peringatan: gagal menulis log login (" + e.getMessage() + ")");
        }
    }

    private LocalDateTime parseWaktu(String text) {
        try {
            return LocalDateTime.parse(text.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
