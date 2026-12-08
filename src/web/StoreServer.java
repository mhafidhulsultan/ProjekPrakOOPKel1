package web;

import app.Main;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import driver.Driver;
import exception.AuthException;
import exception.DataNotFoundException;
import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server demo lokal yang menyajikan antarmuka yang sama bagi browser dan JavaFX. */
public final class StoreServer implements AutoCloseable {
    private static final String COOKIE = "mamat_session";
    private static final int FORM_LIMIT = 16_384;
    private final Map<String, Driver> sessions = new HashMap<>();
    private final HttpServer http;
    private final FileChannel channel;
    private final FileLock lock;
    private final Main app;

    private StoreServer(int port) throws IOException {
        Path data = Path.of("data");
        Files.createDirectories(data);
        channel = FileChannel.open(data.resolve(".web.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            lock = channel.tryLock();
            if (lock == null) {
                throw new IOException("Proyek sedang dibuka. Gunakan jendela yang sudah aktif.");
            }
            app = new Main();
            http = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        } catch (IOException | RuntimeException e) {
            channel.close();
            throw e;
        }
        http.createContext("/", this::handle);
        // Dispatcher bawaan melayani aksi secara berurutan untuk repositori file bersama.
        http.start();
    }

    /**
     * Menjalankan server pada loopback.
     * @param port port lokal, atau nol untuk memilih port kosong
     * @return server aktif
     * @throws IOException jika data atau port tidak dapat dibuka
     */
    public static StoreServer start(int port) throws IOException {
        return new StoreServer(port);
    }

    /**
     * Alamat lokal antarmuka.
     * @return URI dengan port yang sudah terikat
     */
    public URI address() {
        return URI.create("http://127.0.0.1:" + http.getAddress().getPort() + "/");
    }

    /**
     * Controller milik proses ini yang digunakan bersama GUI dan sesi browser.
     * @return backend aktif
     */
    public Main getApp() {
        return app;
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            if (!address().getAuthority().equals(exchange.getRequestHeaders().getFirst("Host"))) {
                error(exchange, 403, "Alamat lokal tidak cocok.");
                return;
            }
            String path = exchange.getRequestURI().getPath();
            if (!path.startsWith("/api/")) {
                serveAsset(exchange, path);
                return;
            }
            try {
                api(exchange, path.substring(5));
            } catch (AuthException e) {
                error(exchange, 400, e.getMessage());
            } catch (DataNotFoundException e) {
                error(exchange, 404, e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                error(exchange, 400, e.getMessage());
            } catch (SecurityException e) {
                error(exchange, 403, e.getMessage());
            }
        } finally {
            exchange.close();
        }
    }

    private void api(HttpExchange x, String action) throws IOException, AuthException, DataNotFoundException {
        String token = sessionToken(x);
        Driver session = sessions.get(token);
        if ("state".equals(action) && "GET".equals(x.getRequestMethod())) {
            json(x, 200, ShopData.state(app, session));
            return;
        }
        if (!"POST".equals(x.getRequestMethod())) {
            error(x, 405, "Metode tidak didukung.");
            return;
        }
        if (!"1".equals(x.getRequestHeaders().getFirst("X-Mamat-Request"))) {
            error(x, 403, "Formulir tidak valid. Muat ulang halaman.");
            return;
        }
        byte[] raw = x.getRequestBody().readNBytes(FORM_LIMIT + 1);
        if (raw.length > FORM_LIMIT) {
            error(x, 413, "Formulir terlalu besar.");
            return;
        }
        Map<String, String> form = new HashMap<>();
        for (String pair : new String(raw, StandardCharsets.UTF_8).split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                form.put(decode(parts[0]), decode(parts[1]));
            }
        }
        switch (action) {
            case "login" -> {
                session = app.bukaSesi(ShopData.required(form, "username"), form.getOrDefault("password", ""));
                sessions.remove(token);
                String fresh = UUID.randomUUID().toString();
                sessions.put(fresh, session);
                cookie(x, fresh, "");
            }
            case "register" -> {
                String password = form.getOrDefault("password", "");
                if (password.length() < 4 || password.length() > 128
                        || password.chars().anyMatch(Character::isISOControl)) {
                    throw new IllegalArgumentException("Panjang kata sandi harus 4–128 karakter.");
                }
                app.registrasiCustomer(ShopData.required(form, "username"), password,
                        ShopData.required(form, "name"), "");
            }
            case "logout" -> {
                if (session != null) {
                    app.getLogService().catatLogout(session.getAkun());
                }
                sessions.remove(token);
                cookie(x, "", "; Max-Age=0");
                session = null;
            }
            default -> {
                if (session == null) {
                    error(x, 401, "Masuk kembali untuk melanjutkan.");
                    return;
                }
                ShopData.apply(session, action, form);
            }
        }
        json(x, 200, ShopData.state(app, session));
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static String sessionToken(HttpExchange x) {
        String cookies = x.getRequestHeaders().getFirst("Cookie");
        if (cookies != null) {
            for (String part : cookies.split(";")) {
                String value = part.trim();
                if (value.startsWith(COOKIE + "=")) {
                    return value.substring(COOKIE.length() + 1);
                }
            }
        }
        return "";
    }

    private static void cookie(HttpExchange x, String token, String suffix) {
        x.getResponseHeaders().set("Set-Cookie", COOKIE + "=" + token + "; Path=/; HttpOnly; SameSite=Strict" + suffix);
    }

    private void serveAsset(HttpExchange x, String requested) throws IOException {
        if (!"GET".equals(x.getRequestMethod())) {
            error(x, 405, "Metode tidak didukung.");
            return;
        }
        String path = "/".equals(requested) ? "/index.html" : requested;
        if (!(path.equals("/index.html") || path.equals("/app.js") || path.equals("/style.css")
                || path.matches("/assets/(products/)?[A-Za-z0-9_-]+\\.(jpg|png|ico|woff2)"))) {
            error(x, 404, "Berkas tidak ditemukan.");
            return;
        }
        try (InputStream in = StoreServer.class.getResourceAsStream("/web/ui" + path)) {
            if (in == null) {
                error(x, 404, "Berkas tidak ditemukan.");
                return;
            }
            byte[] bytes = in.readAllBytes();
            String ext = path.substring(path.lastIndexOf('.') + 1);
            String type = switch (ext) {
                case "html" -> "text/html; charset=utf-8";
                case "js" -> "application/javascript; charset=utf-8";
                case "css" -> "text/css; charset=utf-8";
                case "jpg" -> "image/jpeg";
                case "woff2" -> "font/woff2";
                case "ico" -> "image/x-icon";
                default -> "image/png";
            };
            x.getResponseHeaders().set("Content-Security-Policy",
                    "default-src 'self'; script-src 'self'; style-src 'self'; "
                    + "img-src 'self' data:; object-src 'none'; base-uri 'none'; frame-ancestors 'none'");
            if (!path.equals("/index.html")) {
                x.getResponseHeaders().set("Cache-Control", "private, max-age=0, must-revalidate");
            }
            send(x, 200, type, bytes);
        }
    }

    private static void error(HttpExchange x, int code, String message) throws IOException {
        json(x, code, Map.of("error", message == null ? "Aksi belum berhasil." : message));
    }

    private static void json(HttpExchange x, int code, Object value) throws IOException {
        send(x, code, "application/json; charset=utf-8", Json.encode(value).getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange x, int code, String type, byte[] bytes) throws IOException {
        x.getResponseHeaders().set("Content-Type", type);
        x.sendResponseHeaders(code, bytes.length);
        x.getResponseBody().write(bytes);
    }

    @Override
    public void close() {
        http.stop(0);
        try {
            lock.release();
            channel.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * Memulai versi browser dan mencetak alamat jika browser tidak terbuka otomatis.
     * @param args opsi --no-open untuk pengujian dan --port=N untuk port tertentu
     */
    public static void main(String[] args) {
        int port = Arrays.stream(args).filter(a -> a.startsWith("--port=")).findFirst()
                .map(a -> Integer.parseInt(a.substring(7))).orElse(0);
        try {
            StoreServer server = start(port);
            Runtime.getRuntime().addShutdownHook(new Thread(server::close));
            System.out.println("Mamat Gunshop  " + server.address());
            System.out.println("Biarkan terminal ini terbuka. Tekan Ctrl+C untuk menutup aplikasi.");
            if (!Arrays.asList(args).contains("--no-open") && Desktop.isDesktopSupported()) {
                try {
                    Desktop.getDesktop().browse(server.address());
                } catch (UnsupportedOperationException | IOException e) {
                    System.out.println("Buka alamat di atas pada browser Anda.");
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Server demo gagal dimulai. " + e.getMessage(), e);
        }
    }
}
