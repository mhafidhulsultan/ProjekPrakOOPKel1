package model;

import exception.DataNotFoundException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mengelola koleksi seluruh {@link Barang} yang tersedia di marketplace,
 * termasuk pencarian, penambahan, pembaruan, penghapusan, serta sinkronisasi
 * dengan berkas teks katalog ({@code data/barang.txt}).
 */
public class ListBarang {
    private final ArrayList<Barang> barang;

    /**
     * Membuat instance {@code ListBarang} kosong.
     */
    public ListBarang() {
        this.barang = new ArrayList<>();
    }

    /**
     * Mengembalikan daftar barang dalam bentuk list baca-saja agar enkapsulasi terjaga.
     *
     * @return daftar barang yang tersedia
     */
    public List<Barang> getBarang() {
        return Collections.unmodifiableList(barang);
    }

    /**
     * Menambahkan barang baru ke katalog.
     *
     * @param item objek {@link Barang} yang akan ditambahkan
     * @throws IllegalArgumentException jika ID barang sudah terdaftar
     */
    public void tambahBarang(Barang item) {
        if (item == null) {
            throw new IllegalArgumentException("Objek barang tidak boleh null.");
        }
        for (Barang existing : barang) {
            if (existing.getId().equalsIgnoreCase(item.getId())) {
                throw new IllegalArgumentException("Barang dengan ID " + item.getId() + " sudah ada.");
            }
        }
        barang.add(item);
    }

    /**
     * Mencari barang berdasarkan ID uniknya.
     *
     * @param id kode barang yang dicari
     * @return objek {@link Barang} yang ditemukan
     * @throws DataNotFoundException jika barang dengan ID tersebut tidak ditemukan
     */
    public Barang cariById(String id) throws DataNotFoundException {
        for (Barang item : barang) {
            if (item.getId().equalsIgnoreCase(id)) {
                return item;
            }
        }
        throw new DataNotFoundException("Barang dengan ID '" + id + "' tidak ditemukan.");
    }

    /**
     * Mencari barang berdasarkan kata kunci nama atau kategori (method overloading).
     *
     * @param kataKunci teks yang dicocokkan pada nama atau kategori barang
     * @return daftar barang yang cocok
     */
    public ArrayList<Barang> cariBarang(String kataKunci) {
        ArrayList<Barang> hasil = new ArrayList<>();
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return hasil;
        }
        String keyword = kataKunci.trim().toLowerCase();
        for (Barang item : barang) {
            if (item.getNama().toLowerCase().contains(keyword)
                    || item.getKategori().toLowerCase().contains(keyword)) {
                hasil.add(item);
            }
        }
        return hasil;
    }

    /**
     * Menghapus barang berdasarkan ID.
     *
     * @param id kode barang yang akan dihapus
     * @throws DataNotFoundException jika barang tidak ditemukan
     */
    public void hapusById(String id) throws DataNotFoundException {
        Barang target = cariById(id);
        barang.remove(target);
    }

    /**
     * Memuat daftar barang dari file teks dengan format {@code ID|Nama|Kategori|Kaliber|Harga|Stok}.
     *
     * @param filePath lokasi file katalog (misalnya {@code data/barang.txt})
     * @throws IOException jika gagal membaca file
     */
    public void muatDariFile(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        ArrayList<Barang> hasil = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length != 6) {
                    System.err.println("Peringatan: baris katalog tidak valid (jumlah kolom): " + line);
                    continue;
                }
                String id = parts[0].trim();
                String nama = parts[1].trim();
                String kategori = parts[2].trim();
                String kaliber = parts[3].trim();
                if (id.isEmpty() || nama.isEmpty() || kategori.isEmpty() || kaliber.isEmpty()) {
                    System.err.println("Peringatan: baris katalog tidak valid (field kosong): " + line);
                    continue;
                }
                try {
                    double harga = Double.parseDouble(parts[4].trim());
                    int stok = Integer.parseInt(parts[5].trim());
                    hasil.add(new Barang(id, nama, kategori, kaliber, harga, stok));
                } catch (IllegalArgumentException e) {
                    System.err.println("Peringatan: baris katalog tidak valid (nilai): " + line);
                }
            }
        }
        barang.clear();
        barang.addAll(hasil);
    }

    /**
     * Menyimpan seluruh daftar barang ke file teks.
     *
     * @param filePath lokasi file tujuan
     * @throws IOException jika gagal menulis file
     */
    public void simpanKeFile(String filePath) throws IOException {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null) {
            Files.createDirectories(parent.toPath());
        }
        File temp = new File(file.getAbsolutePath() + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp.toPath(), StandardCharsets.UTF_8)) {
            writer.write("# ID|Nama|Kategori|Kaliber|Harga|Stok");
            writer.newLine();
            for (Barang item : barang) {
                writer.write(item.toFileFormat());
                writer.newLine();
            }
        }
        try {
            Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Files.deleteIfExists(temp.toPath());
            throw e;
        }
    }
}
