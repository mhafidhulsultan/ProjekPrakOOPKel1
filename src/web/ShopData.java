package web;

import app.Main;
import driver.AdminDriver;
import driver.CustomerDriver;
import driver.Driver;
import exception.DataNotFoundException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Bank;
import model.Barang;
import model.Invoice;
import model.Transaksi;
import service.LogEntry;
import service.PembayaranFactory;

/** Pemetaan antara formulir web dan operasi katalog, keranjang, serta transaksi milik proyek. */
final class ShopData {
    private ShopData() {
    }

    static Map<String, Object> state(Main app, Driver session) {
        Map<String, Object> result = new HashMap<>();
        result.put("user", null);
        if (session == null) {
            return result;
        }
        var user = session.getAkun();
        result.put("user", Map.of("name", user.getNamaLengkap(), "username", user.getUsername(),
                "role", user.getRole()));
        result.put("products", products(app.getListBarang().getBarang()));
        if (session instanceof CustomerDriver customer) {
            result.put("cart", products(customer.getKeranjang().getBarang()));
            result.put("total", customer.getKeranjang().hitungTotal());
            result.put("orders", customer.lihatTransaksiSaya().stream().map(ShopData::order).toList());
            result.put("invoices", customer.lihatHistoryBelanja().stream().map(ShopData::invoice).toList());
        } else if (session instanceof AdminDriver admin) {
            result.put("orders", admin.getListTransaksi().stream().map(ShopData::order).toList());
            result.put("logs", admin.getRiwayatLog().stream().map(ShopData::log).toList());
        }
        return result;
    }

    private static List<Map<String, Object>> products(List<Barang> items) {
        return items.stream().map(item -> Map.<String, Object>of(
                "id", item.getId(), "name", item.getNama(), "category", item.getKategori(),
                "variant", item.getVarian(), "price", item.getHarga(), "quantity", item.getStok())).toList();
    }

    private static Map<String, Object> order(Transaksi t) {
        String method = t.getPembayaran().getNamaMetode();
        if (t.getPembayaran() instanceof Bank bank) {
            method += " · " + bank.getIdBank();
        }
        return Map.of("id", t.getIdTransaksi(), "date", t.getTanggalTransaksi().toString(),
                "customer", t.getAkun().getNamaLengkap(), "method", method,
                "accepted", t.isDiterima(), "total", t.hitungTotal(), "items", products(t.getBarang()));
    }

    private static Map<String, Object> invoice(Invoice i) {
        return Map.of("id", i.getIdInvoice(), "order", i.getTransaksi().getIdTransaksi(),
                "date", i.getTanggalCetak().toString());
    }

    private static Map<String, String> log(LogEntry l) {
        return Map.of("date", l.getTimestamp().toString(), "category", l.getCategory(),
                "actor", l.getActor(), "action", l.getAction(), "detail", l.getDetail());
    }

    static void apply(Driver driver, String action, Map<String, String> fields) throws DataNotFoundException {
        String id = fields.getOrDefault("id", "").trim();
        if (driver instanceof CustomerDriver customer) {
            switch (action) {
                case "cart-add" -> customer.tambahKeKeranjang(id, integer(fields, "quantity", 1));
                case "cart-set" -> customer.ubahJumlahKeranjang(id, integer(fields, "quantity", 1));
                case "cart-remove" -> customer.hapusDariKeranjang(id);
                case "cart-clear" -> customer.kosongkanKeranjang();
                case "checkout" -> {
                    String method = required(fields, "method");
                    String bank = fields.getOrDefault("bank", "BNI");
                    if (!List.of("QRIS", "BANK", "COD").contains(method)
                            || !List.of("BNI", "BCA", "BRI", "Mandiri").contains(bank)) {
                        throw new IllegalArgumentException("Pilihan pembayaran tidak tersedia.");
                    }
                    customer.checkout(PembayaranFactory.buat(method, bank));
                }
                default -> throw new SecurityException("Aksi ini tidak tersedia untuk pelanggan.");
            }
        } else if (driver instanceof AdminDriver admin) {
            switch (action) {
                case "product-create", "product-edit" -> {
                    String name = required(fields, "name");
                    String category = required(fields, "category");
                    String variant = required(fields, "variant");
                    int stock = integer(fields, "quantity", 0);
                    double price;
                    try {
                        price = Double.parseDouble(required(fields, "price"));
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Masukkan harga rupiah yang valid.");
                    }
                    if (!Double.isFinite(price) || price < 0) {
                        throw new IllegalArgumentException("Harga harus berupa angka nol atau lebih.");
                    }
                    if (action.equals("product-create")) {
                        id = required(fields, "id");
                        admin.tambahBarang(new Barang(id, name, category, variant, price, stock));
                    } else {
                        admin.editBarang(id, name, category, variant, price, stock);
                    }
                }
                case "product-delete" -> admin.hapusBarang(id);
                case "order-accept" -> admin.terimaTransaksi(id);
                default -> throw new SecurityException("Aksi ini tidak tersedia untuk admin.");
            }
        }
    }

    static String required(Map<String, String> fields, String key) {
        String value = fields.getOrDefault(key, "").trim();
        if (value.isEmpty() || value.length() > 160 || value.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Lengkapi formulir dengan teks yang valid.");
        }
        return value;
    }

    private static int integer(Map<String, String> fields, String key, int minimum) {
        try {
            int value = Integer.parseInt(required(fields, key));
            if (value >= minimum) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // Kedua jenis kesalahan menghasilkan petunjuk formulir yang sama.
        }
        throw new IllegalArgumentException("Jumlah harus berupa bilangan bulat antara "
                + minimum + " dan " + Integer.MAX_VALUE + ".");
    }
}
