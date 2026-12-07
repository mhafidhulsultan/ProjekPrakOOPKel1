package service;

import java.util.concurrent.atomic.AtomicInteger;
import model.Bank;
import model.COD;
import model.Pembayaran;
import model.QRIS;

/**
 * Factory terpusat untuk membuat objek {@link Pembayaran} konkret.
 *
 * <p>Dengan memusatkan pembuatan objek di satu tempat, CLI dan GUI
 * memperoleh perilaku yang sama serta tetap memakai referensi abstrak
 * {@link Pembayaran} (polimorfisme).</p>
 */
public final class PembayaranFactory {
    private static final AtomicInteger COUNTER = new AtomicInteger(1);

    private PembayaranFactory() {
    }

    /**
     * Membuat pembayaran berdasarkan nama metode.
     *
     * @param metode {@code QRIS}, {@code BANK}, atau {@code COD}
     * @return implementasi konkret {@link Pembayaran}
     * @throws IllegalArgumentException jika metode tidak dikenal
     */
    public static Pembayaran buat(String metode) {
        return buat(metode, "BNI");
    }

    /**
     * Membuat pembayaran berdasarkan nama metode dan bank tujuan.
     *
     * @param metode    {@code QRIS}, {@code BANK}, atau {@code COD}
     * @param namaBank  nama bank tujuan untuk metode transfer bank
     * @return implementasi konkret {@link Pembayaran}
     * @throws IllegalArgumentException jika metode tidak dikenal
     */
    public static Pembayaran buat(String metode, String namaBank) {
        String id = String.format("PAY-%04d", COUNTER.getAndIncrement());
        return buatDenganId(id, metode, namaBank);
    }

    /**
     * Memulihkan objek {@link Pembayaran} dari data tersimpan menggunakan ID yang sudah ada.
     *
     * @param id       kode unik pembayaran tersimpan
     * @param metode   {@code QRIS}, {@code BANK}/{@code Transfer Bank}, atau {@code COD}
     * @param namaBank nama bank tujuan untuk metode transfer bank
     * @return implementasi konkret {@link Pembayaran}
     */
    public static Pembayaran buatDenganId(String id, String metode, String namaBank) {
        if (metode == null || metode.trim().isEmpty()) {
            throw new IllegalArgumentException("Metode pembayaran wajib dipilih.");
        }
        switch (metode.trim().toUpperCase()) {
            case "QRIS":
                return new QRIS(id);
            case "BANK":
            case "TRANSFER BANK":
                return new Bank(id, (namaBank == null || namaBank.isBlank()) ? "BNI" : namaBank);
            case "COD":
                return new COD(id);
            default:
                throw new IllegalArgumentException("Metode pembayaran tidak dikenal: " + metode);
        }
    }

    /**
     * Menyelaraskan counter ID pembayaran agar tidak bertabrakan dengan data yang dimuat dari berkas.
     *
     * @param minNextValue nilai minimum counter berikutnya
     */
    public static void sinkronkanCounter(int minNextValue) {
        COUNTER.updateAndGet(current -> Math.max(current, minNextValue));
    }
}
