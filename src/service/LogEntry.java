package service;

import java.time.LocalDateTime;

/**
 * Merepresentasikan satu entri log (login/autentikasi atau aktivitas sistem)
 * yang tersimpan pada berkas log teks.
 */
public class LogEntry {
    private final LocalDateTime timestamp;
    private final String category;
    private final String actor;
    private final String action;
    private final String detail;

    /**
     * Membuat entri log baru.
     *
     * @param timestamp waktu kejadian
     * @param category  kategori log (misalnya {@code Login & akun}, {@code Katalog}, {@code Transaksi})
     * @param actor     username pelaku atau target
     * @param action    kode aksi ringkas
     * @param detail    keterangan tambahan
     */
    public LogEntry(LocalDateTime timestamp, String category, String actor, String action, String detail) {
        this.timestamp = timestamp;
        this.category = category;
        this.actor = actor;
        this.action = action;
        this.detail = detail;
    }

    /**
     * Mengembalikan waktu kejadian log.
     *
     * @return tanggal dan waktu kejadian
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Mengembalikan kategori log.
     *
     * @return kategori log
     */
    public String getCategory() {
        return category;
    }

    /**
     * Mengembalikan username aktor atau subjek log.
     *
     * @return username aktor
     */
    public String getActor() {
        return actor;
    }

    /**
     * Mengembalikan kode aksi log.
     *
     * @return kode aksi
     */
    public String getAction() {
        return action;
    }

    /**
     * Mengembalikan keterangan detail log.
     *
     * @return keterangan log
     */
    public String getDetail() {
        return detail;
    }
}
