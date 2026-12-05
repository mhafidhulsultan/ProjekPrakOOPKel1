# Projek Praktikum OOP Kelompok 1 — Firearms Marketplace (Java)

Sistem perbelanjaan online bertema **Firearms / Tactical Armory Marketplace** berbasis Java untuk memenuhi tugas UAS Praktikum Pemrograman Berorientasi Objek (PBO).

## Struktur Folder

```text
ProjekPrakOOPKel1/
├── data/
│   └── barang.txt           # File teks katalog barang (terkoneksi dengan sistem)
└── src/
    ├── Main.java            # Entry point sistem & routing login polimorfik
    ├── model/               # Entitas OOP (Akun, Admin, Customer, Barang, dll.)
    ├── driver/              # Controller/Driver per peran (Driver, AdminDriver, CustomerDriver)
    ├── service/             # Layanan autentikasi (AuthService)
    ├── exception/           # Custom Exception (AuthException, DataNotFoundException)
    └── gui/                 # Folder antarmuka GUI (Java Swing / FlatLaf)
```

## Cara Kompilasi dan Menjalankan

```powershell
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

## Akun Default (Testing)

| Role | Username | Password |
| :--- | :--- | :--- |
| Admin | `admin` | `admin123` |
| Customer | `customer` | `cust123` |
