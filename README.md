# Armory Marketplace — Aplikasi JavaFX (Kelompok 1)

Sistem perbelanjaan online bertema **Firearms / Tactical Armory Marketplace** berbasis **JavaFX** untuk memenuhi tugas UAS Praktikum Pemrograman Berorientasi Objek (PBO).

Aplikasi memiliki dua peran:

- **Admin** — mengelola katalog barang (tambah, edit, hapus), melihat transaksi, menerima transaksi, dan menerbitkan invoice.
- **Customer** — melihat katalog, mencari barang, mengelola keranjang, checkout dengan metode QRIS/Bank/COD, memantau status transaksi, dan melihat riwayat invoice.

## Struktur Folder

```text
ProjekPrakOOPKel1/
├── data/
│   └── barang.txt              # Katalog barang (persisten)
├── docs/
│   ├── PRD.md                  # Product Requirements Document
│   └── SRS.md                  # Software Requirements Specification
├── src/
│   ├── app/
│   │   └── Main.java           # Entry point & pemegang state aplikasi
│   ├── model/                  # Entitas OOP (Akun, Admin, Customer, Barang, dll.)
│   ├── driver/                 # Driver per peran (AdminDriver, CustomerDriver)
│   ├── service/                # AuthService, PembayaranFactory
│   ├── exception/              # AuthException, DataNotFoundException
│   └── gui/                    # JavaFX: ArmoryApp, LoginView, AdminView, CustomerView, dll.
├── pom.xml                     # Build Maven (opsional)
└── run.sh                      # Build + run manual dengan JavaFX sistem
```

## Kebutuhan

- **JDK 17 atau lebih baru**
- **JavaFX 21+** (modul `javafx.controls`)
- Maven **opsional**; `run.sh` dapat memakai JavaFX SDK/jar yang sudah terpasang

## Menjalankan Aplikasi

### Cara cepat (Linux dengan OpenJFX terpasang)

```bash
./run.sh
```

Script akan mengompilasi `src/`, menyalin stylesheet, lalu membuka GUI JavaFX.

Jika JavaFX tidak berada di lokasi default, arahkan sendiri:

```bash
JAVAFX_MODULE_PATH=/path/to/javafx-sdk/lib \
JAVAFX_LIB_PATH=/path/to/javafx-sdk/lib \
./run.sh
```

### Mode CLI (opsional, untuk demonstrasi backend)

```bash
./run.sh --cli
```

### Dengan Maven

```bash
mvn clean javafx:run
```

Generate Javadoc:

```bash
mvn javadoc:javadoc
```

### VS Code (opsional)

Ekstensi Java di VS Code tidak otomatis mengetahui lokasi JavaFX jika proyek dibuka sebagai folder biasa. Jalankan:

```bash
./setup-vscode.sh
```

lalu buka Command Palette → **Developer: Reload Window**. Script menulis `.vscode/settings.json` dengan path JavaFX yang terdeteksi.

Jika JavaFX tidak berada di `/usr/share/java/java-openjfx`:

```bash
JAVAFX_MODULE_PATH=/path/to/javafx-sdk/lib ./setup-vscode.sh
```

Alternatif: impor `pom.xml` sebagai proyek Maven agar dependensi JavaFX dikelola Maven.

## Akun Default

| Role | Username | Password |
| :--- | :--- | :--- |
| Admin | `admin` | `admin123` |
| Customer | `customer` | `cust123` |

Customer baru juga dapat didaftarkan melalui layar registrasi.

## Alur Demo Singkat

1. Login sebagai **customer**, buka katalog, tambahkan barang ke keranjang.
2. Buka tab **Keranjang**, ubah jumlah bila perlu, lalu **Checkout**.
3. Pilih metode pembayaran (QRIS, Transfer Bank, atau COD).
4. Logout, lalu login sebagai **admin**.
5. Buka tab **Transaksi**, pilih transaksi, klik **Terima Transaksi**.
6. Invoice muncul dan otomatis masuk ke riwayat customer.
7. Login kembali sebagai customer dan buka **Riwayat Belanja**.

## Dokumentasi

- [PRD](docs/PRD.md) — tujuan produk, persona, prioritas, rencana rilis, dan status implementasi.
- [SRS](docs/SRS.md) — kebutuhan fungsional/non-fungsional, use case, model sistem, dan acceptance test.

## Catatan Implementasi

- GUI dibangun sepenuhnya dengan **JavaFX** (tanpa Swing/AWT).
- `QRIS`, `Bank`, dan `COD` merupakan subclass konkret dari abstract class `Pembayaran`; objek dibuat melalui `PembayaranFactory` agar polimorfisme terlihat jelas.
- Katalog disimpan ke `data/barang.txt` dengan penulisan atomik (file sementara lalu `move`).
- Akun, transaksi, dan invoice masih disimpan **in-memory** selama aplikasi berjalan. Persistensi akun/transaksi berada pada prioritas *Should*.
- ID transaksi dan invoice memakai counter statis; aman untuk demo satu sesi.

> **Catatan akademik:** Seluruh data, nama produk, dan transaksi dalam aplikasi ini bersifat fiktif dan hanya digunakan untuk memenuhi tugas UAS Praktikum PBO.
