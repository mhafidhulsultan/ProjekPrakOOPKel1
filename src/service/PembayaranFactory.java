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
        if (metode == null || metode.trim().isEmpty()) {
            throw new IllegalArgumentException("Metode pembayaran wajib dipilih.");
        }
        String id = String.format("PAY-%04d", COUNTER.getAndIncrement());
        switch (metode.trim().toUpperCase()) {
            case "QRIS":
                return new QRIS(id);
            case "BANK":
            case "TRANSFER BANK":
                return new Bank(id, namaBank);
            case "COD":
                return new COD(id);
            default:
                throw new IllegalArgumentException("Metode pembayaran tidak dikenal: " + metode);
        }
    }
}
