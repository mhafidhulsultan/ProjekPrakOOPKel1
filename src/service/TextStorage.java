package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper terpusat untuk pembacaan, penulisan atomik, penambahan baris log,
 * serta escaping delimiter pipa ({@code |}) pada berkas teks penyimpanan.
 */
public final class TextStorage {
    private static final Object LOG_LOCK = new Object();

    private TextStorage() {
    }

    /**
     * Mengodekan array field menjadi satu baris teks terpisah tanda pipa ({@code |})
     * dengan escaping aman untuk backslash, pipa, dan newline.
     *
     * @param fields nilai kolom secara berurutan
     * @return baris teks terenkode
     */
    public static String encodeFields(String... fields) {
        return encodeWithDelimiter('|', fields);
    }

    /**
     * Memecah satu baris teks terpisah tanda pipa ({@code |}) menjadi array field asli.
     *
     * @param line baris teks dari berkas
     * @return daftar nilai kolom hasil decode
     */
    public static List<String> decodeFields(String line) {
        return decodeWithDelimiter('|', line);
    }

    /**
     * Mengodekan array field dengan delimiter kustom secara aman.
     *
     * @param delimiter karakter pemisah
     * @param fields    nilai kolom
     * @return string hasil encode
     */
    public static String encodeWithDelimiter(char delimiter, String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(delimiter);
            }
            String value = fields[i] == null ? "" : fields[i];
            for (int j = 0; j < value.length(); j++) {
                char c = value.charAt(j);
                if (c == '\\') {
                    sb.append("\\\\");
                } else if (c == delimiter) {
                    sb.append('\\').append(delimiter);
                } else if (c == '\n') {
                    sb.append("\\n");
                } else if (c == '\r') {
                    sb.append("\\r");
                } else {
                    sb.append(c);
                }
            }
        }
        return sb.toString();
    }

    /**
     * Memecah teks dengan delimiter kustom yang dikodekan oleh {@link #encodeWithDelimiter(char, String...)}.
     *
     * @param delimiter karakter pemisah
     * @param line      teks sumber
     * @return daftar nilai kolom
     */
    public static List<String> decodeWithDelimiter(char delimiter, String line) {
        ArrayList<String> result = new ArrayList<>();
        if (line == null) {
            return result;
        }
        StringBuilder current = new StringBuilder();
        boolean escaping = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaping) {
                if (c == 'n') {
                    current.append('\n');
                } else if (c == 'r') {
                    current.append('\r');
                } else {
                    current.append(c);
                }
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == delimiter) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (escaping) {
            current.append('\\');
        }
        result.add(current.toString());
        return result;
    }

    /**
     * Membaca seluruh baris non-komentar dari berkas teks UTF-8.
     * Mengembalikan daftar kosong jika berkas belum ada.
     *
     * @param filePath lokasi berkas
     * @return daftar baris data
     * @throws IOException jika terjadi kegagalan baca
     */
    public static List<String> readDataLines(String filePath) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        if (filePath == null || filePath.isBlank()) {
            return lines;
        }
        File file = new File(filePath);
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                lines.add(trimmed);
            }
        }
        return lines;
    }

    /**
     * Menulis seluruh baris ke berkas teks secara atomik menggunakan berkas sementara.
     *
     * @param filePath lokasi berkas tujuan
     * @param lines    seluruh baris yang akan ditulis (termasuk komentar header jika ada)
     * @throws IOException jika terjadi kegagalan tulis
     */
    public static void writeLinesAtomic(String filePath, List<String> lines) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            return;
        }
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null) {
            Files.createDirectories(parent.toPath());
        }
        File temp = new File(file.getAbsolutePath() + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp.toPath(), StandardCharsets.UTF_8)) {
            for (String line : lines) {
                writer.write(line);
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

    /**
     * Menambahkan satu baris baru ke berkas log secara sinkron dan membuat header jika berkas baru.
     *
     * @param filePath   lokasi berkas log
     * @param headerLine baris komentar header bila berkas baru dibuat
     * @param line       baris catatan yang akan ditambahkan
     * @throws IOException jika terjadi kegagalan tulis
     */
    public static void appendLine(String filePath, String headerLine, String line) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            return;
        }
        synchronized (LOG_LOCK) {
            File file = new File(filePath);
            File parent = file.getParentFile();
            if (parent != null) {
                Files.createDirectories(parent.toPath());
            }
            boolean isNew = !file.exists() || file.length() == 0;
            try (BufferedWriter writer = Files.newBufferedWriter(
                    file.toPath(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                if (isNew && headerLine != null && !headerLine.isBlank()) {
                    writer.write(headerLine);
                    writer.newLine();
                }
                writer.write(line);
                writer.newLine();
            }
        }
    }
}
