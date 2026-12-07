package driver;

import java.util.List;
import model.Akun;

/**
 * Kelas abstrak penggerak ({@code Driver}) yang mendefinisikan kontrak polimorfik
 * untuk alur kerja masing-masing peran ({@link AdminDriver} dan {@link CustomerDriver}).
 *
 * <p>Penerapan <b>Abstraction</b> dan <b>Polymorphism</b> memungkinkan {@code Main}
 * maupun antarmuka GUI memanggil operasi dasar secara seragam melalui referensi {@code Driver}.</p>
 */
public abstract class Driver {

    /**
     * Konstruktor dasar untuk subclass {@code Driver}.
     */
    protected Driver() {
    }

    /**
     * Mengembalikan akun yang sedang aktif pada sesi driver ini.
     *
     * @return objek {@link Akun} aktif
     */
    public abstract Akun getAkun();

    /**
     * Mengembalikan judul peran atau panel untuk ditampilkan pada header CLI/GUI.
     *
     * @return judul panel driver
     */
    public abstract String getRoleTitle();

    /**
     * Mengembalikan daftar pilihan menu yang tersedia bagi peran ini.
     *
     * @return daftar teks menu
     */
    public abstract List<String> getMenuOptions();

    /**
     * Menampilkan menu interaktif peran aktif ke output standar.
     */
    public void tampilkanMenu() {
        System.out.println("\n=== " + getRoleTitle() + " ===");
        System.out.println("Aktif: " + getAkun().tampilkanProfil());
        List<String> opsi = getMenuOptions();
        for (int i = 0; i < opsi.size(); i++) {
            System.out.println((i + 1) + ". " + opsi.get(i));
        }
        System.out.println("0. Logout");
    }
}
