# Projek Praktikum OOP Kelompok 1 — Firearms Marketplace (Java)

Sistem perbelanjaan online bertema **Firearms / Tactical Armory Marketplace** berbasis Java untuk memenuhi tugas UAS Praktikum Pemrograman Berorientasi Objek (PBO).

## Struktur Folder

```text
ProjekPrakOOPKel1/
├── data/
│   └── barang.txt           # File teks katalog barang (terkoneksi dengan sistem)
├── docs/
│   ├── PRD.md               # Product Requirements Document
│   └── SRS.md               # Software Requirements Specification
└── src/
    ├── Main.java            # Entry point sistem & routing login polimorfik
    ├── model/               # Entitas OOP (Akun, Admin, Customer, Barang, dll.)
    ├── driver/              # Controller/Driver per peran (Driver, AdminDriver, CustomerDriver)
    ├── service/             # Layanan autentikasi (AuthService)
    ├── exception/           # Custom Exception (AuthException, DataNotFoundException)
    └── gui/                 # Folder antarmuka GUI JavaFX (dalam pengembangan)
```

## Dokumentasi

- [PRD](docs/PRD.md) — tujuan produk, persona, prioritas, rencana rilis, dan status implementasi.
- [SRS](docs/SRS.md) — kebutuhan fungsional/non-fungsional, use case, model sistem, dan acceptance test.

## Status Pengembangan

- ✅ Model domain, autentikasi, driver admin/customer, katalog file, dan CLI.
- 🟡 Perbaikan hierarki pembayaran (`QRIS`/`Bank`/`COD`) dan setup Maven + JavaFX.
- 🔴 Antarmuka GUI JavaFX.

## Cara Kompilasi dan Menjalankan (CLI Saat Ini)

```powershell
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

> Untuk rencana build dan menjalankan GUI JavaFX, lihat [SRS bagian 9.2](docs/SRS.md#92-setup-maven--javafx).

## Akun Default (Testing)

| Role | Username | Password |
| :--- | :--- | :--- |
| Admin | `admin` | `admin123` |
| Customer | `customer` | `cust123` |
