# Armory Marketplace — Aplikasi JavaFX (Kelompok 1)

Sistem perbelanjaan online bertema **Firearms / Tactical Armory Marketplace** berbasis **JavaFX** untuk memenuhi tugas UAS Praktikum Pemrograman Berorientasi Objek (PBO).

Aplikasi memiliki dua peran:

- **Admin** — mengelola katalog barang (tambah, edit, hapus 261 item), melihat transaksi, menerima transaksi, menerbitkan invoice, dan memantau **log aktivitas** (login, katalog, keranjang, transaksi) dengan filter kategori.
- **Customer** — melihat katalog dengan pencarian, mengelola keranjang (tambah/ubah/hapus/kosongkan), checkout dengan metode **QRIS / Transfer Bank / COD**, memantau status transaksi, dan melihat riwayat invoice.

---

## Struktur Folder

```text
ProjekPrakOOPKel1/
├── data/
│   ├── barang.txt            # Katalog barang 261 item (persisten)
│   ├── akun.txt              # Akun admin & customer (persisten)
│   ├── keranjang.txt         # Isi keranjang per customer (persisten)
│   ├── transaksi.txt         # Transaksi + invoice + snapshot item (persisten)
│   ├── login_log.txt         # Riwayat login/logout/registrasi (persisten)
│   └── aktivitas_log.txt     # Riwayat aksi katalog/keranjang/transaksi (persisten)
├── docs/
│   ├── PRD.md                # Product Requirements Document
│   └── SRS.md                # Software Requirements Specification
├── src/
│   ├── app/
│   │   └── Main.java         # Entry point, inisialisasi repositori, routing CLI/GUI
│   ├── model/                # Entitas OOP (Akun, Admin, Customer, Barang, Invoice, Transaksi, Keranjang, Pembayaran)
│   ├── driver/               # Driver per peran (AdminDriver, CustomerDriver)
│   ├── service/              # AuthService, PembayaranFactory, LogService, TransaksiRepository, KeranjangRepository, TextStorage
│   ├── exception/            # AuthException, DataNotFoundException
│   └── gui/                  # JavaFX: ArmoryApp, LoginView, RegisterView, AdminView, CustomerView, BarangDialog, PaymentDialog, DialogUtil, UiKit, Formats, Css, AuthLayout, style.css
├── pom.xml                   # Build Maven (opsional)
├── run.sh                    # Build + run manual dengan JavaFX sistem
├── setup-vscode.sh           # Konfigurasi VS Code untuk classpath JavaFX
└── README.md
```

---

## Kebutuhan

- **JDK 17 atau lebih baru**
- **JavaFX 21+** (modul `javafx.controls`, `javafx.swing` untuk dialog)
- Maven **opsional**; `run.sh` memakai JavaFX SDK/jar yang sudah terpasang sistem

---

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

---

## Akun Default

| Role | Username | Password | ID | Catatan |
| :--- | :--- | :--- | :--- | :--- |
| Admin | `admin` | `admin123` | `ADM-001` | Kode otorisasi `AUTH-ALPHA-01` |
| Customer | `customer` | `cust123` | `CST-001` | Nomor lisensi `LIC-ID-2026-001` |

Customer baru juga dapat didaftarkan melalui layar registrasi (ID otomatis `CST-###`).

---

## Katalog Produk (261 Item)

| Kategori | Jumlah | Contoh |
| :--- | :--- | :--- |
| **Pistols** | 40+ | Glock 19/17/43X, SIG P320/P365/P226, HK VP9/USP/P30L/P7, CZ Shadow 2/P-10, FN 509/Five-seveN, Beretta 92X/APX, 1911 series (Colt, Kimber, Wilson, Nighthawk, Springfield, SIG) |
| **Rifles** | 80+ | AR-15 (BCM, DD, LMT, KAC, FN, HK, SIG, CZ, IWI, Steyr, FN, Robinson, Adams, POF), .308/7.62 (SCAR 17, MR762, SR-25, MWS, M1A, SA58, Galil ACE), AK platform (M70, SAM7, WASR, AK-103/12/15), Bullpup (Tavor X95/7, AUG, FS2000, MDR, RFB, RDB), HK G36, SIG SG 550, Beretta ARX160, VHS-2 |
| **Shotguns** | 12+ | Remington 870, Mossberg 590/940, Benelli M4/M3/Vinci, Franchi SPAS-12, Kel-Tec KSG, UTAS UTS-15, Beretta 1301, Stoeger M3000, Retay PT25 |
| **SMGs** | 11+ | HK MP5/MP5K/MP7/UMP45, FN P90, CZ Scorpion EVO 3, SIG MPX, B&T APC9, Kriss Vector, MasterPiece MPA, Taurus CTT40, Beretta PMX |
| **Sniper Rifles** | 20+ | .308 (AI AT, TRG-22, 700 PCR, B-14 HMR, T3x TAC, RPR, 110 BA, MPR, HAVAK), .338 Lapua (MRAD, AXMC, TRG M10, MSR), .300 PRC (ClymR), .50 BMG (M82A1/M107A1, AX50, TAC-50, BFG-50A, AR-50), .375 CheyTac (HTI) |
| **Machine Guns** | 10+ | M249 SAW, M240B, HK MG4/MG5, FN MAG/Minimi, HK21, PKM, M2HB, Mk 19 |
| **Ammunition** | 25+ | 9mm (FMJ/JHP/+P+), 5.56 (M855/M193/MK262), 7.62 (M80/M118LR), .308 Match, .338 Lapua, .50 BMG (Ball/AMAX), 12ga (Buck/Slug), 5.7, 4.6, .45 ACP, .40 S&W, .300 BLK (supersonic/subsonic), 7.62×39, 5.45×39, .300 PRC, .300 Win Mag |
| **Accessories** | 100+ | Optics (Aimpoint, EOTech, Trijicon VCOG, Nightforce, Vortex, Primary Arms, Holosun, Sig, Leupold), Mounts (Scalarworks, Geissele, ADM), Lights (SureFire, Modlite, Cloud, Streamlight), Triggers (Geissele, TriggerTech, Hipertouch, CMC), Stocks (Magpul, BCM, LUTH-AR), Grips (Magpul, BCM, Geissele), CH (Radian, Geissele, BCM), Suppressors (SilencerCo, Dead Air, SureFire, Griffin, OSS), Magazines (PMAG, Lancer, Hexmag, BCM, Drums, MP5/MPX/Scorpion/P90/MP7), BCGs (Mil-spec, BCM, Geissele, LMT, Faxon, Toolcraft), Barrels (Ballistic Advantage, Faxon, Criterion, Rosco, Geissele), Muzzle Devices (SureFire, Dead Air, Griffin, SilencerCo, VSeven, Precision Armament), Slings (Magpul, BFG, Ferro, Haley), Armor (Spiritus LV119, Crye JPC, HSGI, Condor, Hesco, RMA, LTC), Apparel (Crye G3, Vertx, 5.11), Gloves (Mechanix), Eyewear (Oakley, ESS, Revision), Hearing (SureFire EP4, Peltor ComTac, Ops-Core AMP, Walker's), GPS (Garmin Tactix/Instinct), Ballistics (Kestrel 5700, AB Link, Hornady 4DOF, Strelok), Rangefinder (Sig Kilo 2400) |

### Foto Produk

Setiap item katalog ditampilkan dengan foto pada kartu produk
(`src/web/ui/assets/products/<ID>.jpg`, kanvas 904×508). Foto berasal dari
**Wikimedia Commons** dengan lisensi bebas (CC BY, CC BY-SA, CC0, atau domain
publik). Daftar lengkap sumber, lisensi, dan kreator setiap foto tercatat di
[`data/foto-sumber.txt`](data/foto-sumber.txt).

Sebagian item memakai foto model yang persis; item lain memakai foto
brand/kategori terdekat (misalnya varian Glock memakai foto Glock, amunisi
memakai foto kaliber yang sama) agar gambar tetap relevan dengan nama barang.

---

## Alur Demo Singkat

1. **Login sebagai customer** → buka tab *Katalog Barang* → cari/tambahkan item ke keranjang (mis. `WPN-001` Glock 19 ×2, `WPN-003` M4A1 ×1)
2. Buka tab **Keranjang** → ubah jumlah / hapus / kosongkan jika perlu → klik **Checkout**
3. Pilih metode pembayaran (**QRIS** / **Transfer Bank** pilih bank / **COD**) → **Bayar**
4. Transaksi dibuat (`TRX-####`), status **MENUNGGU PERSETUJUAN**, keranjang dikosongkan, stok katalog berkurang
5. **Logout**, lalu **login sebagai admin**
6. Buka tab **Transaksi** → pilih transaksi → klik **Terima transaksi** → konfirmasi
7. Invoice diterbitkan (`INV-####`), masuk ke riwayat customer, log aktivitas tercetak
6. **Login kembali sebagai customer** → buka tab **Riwayat Belanja** → pilih invoice → lihat detail lengkap
7. (Opsional) Buka tab **Log aktivitas** di panel admin → filter kategori *Katalog / Keranjang / Transaksi / Login & akun*

---

## Persistensi Data (Semua File Teks UTF-8)

| File | Isi | Format |
| :--- | :--- | :--- |
| `data/barang.txt` | 261 item katalog | `ID\|Nama\|Kategori\|Kaliber\|Harga\|Stok` |
| `data/akun.txt` | Admin & Customer | `Role\|ID\|Username\|Password\|NamaLengkap\|AtributKhusus` |
| `data/keranjang.txt` | Item per customer | `CustomerId\|BarangId\|Jumlah` |
| `data/transaksi.txt` | Transaksi + invoice + **snapshot item** | `IdTrx\|CustomerId\|TanggalTrx\|Metode\|IdPay\|DetailPay\|Diterima\|IdInvoice\|TanggalInvoice\|Items(~;\~)` |
| `data/login_log.txt` | Login/logout/registrasi | `Timestamp\|Username\|Aksi\|Keterangan` |
| `data/aktivitas_log.txt` | Aksi katalog/keranjang/transaksi | `Timestamp\|Kategori\|Pengguna\|Aksi\|Keterangan` |

- Penulisan **atomik** via file `.tmp` + `REPLACE_EXISTING` (tidak korup saat crash)
- Escape delimiter `|` aman (`\|`, `\\`, `\n`, `\r`)
- Counter ID (`TRX-`, `INV-`, `PAY-`) disinkronkan otomatis saat startup dari data yang ada
- Snapshot item pada transaksi: riwayat tidak berubah walau katalog diedit/dihapus kemudian

---

## Dokumentasi

- [PRD](docs/PRD.md) — tujuan produk, persona, prioritas, rencana rilis, status implementasi, catatan teknis
- [SRS](docs/SRS.md) — 59 kebutuhan fungsional, 35 non-fungsional, use case, model sistem, 24 acceptance test, struktur GUI, arsitektur persistensi

---

## Catatan Implementasi (Untuk Penilaian)

- **OOP & Polimorfisme**: `Pembayaran` (abstract) → `QRIS`, `Bank`, `COD` (concrete subclass), dibuat via `PembayaranFactory`; `Driver` (base) → `AdminDriver`, `CustomerDriver`; `Akun` → `Admin`, `Customer`
- **Abstraction & Interface**: `Driver` mendefinisikan kontrak peran; `AuthService` memisahkan autentikasi dari logika bisnis; Repository pattern untuk persistensi
- **Collection**: `ObservableList` untuk binding tabel JavaFX, `ArrayList`/`HashMap` untuk storage in-memory, `List`/`Map` interface di API publik
- **Exception**: `AuthException` (login/registrasi), `DataNotFoundException` (CRUD), validasi `IllegalArgumentException`/`IllegalStateException` di driver & GUI
- **GUI JavaFX**: Programmatic (tanpa FXML), single CSS (`style.css`) untuk tema "armory ledger" (netral hangat + aksen kuningan), font mono (`JetBrainsMono Nerd Font`) untuk kode & angka, 9 layar (Login, Register, Admin 3-tab, Customer 4-tab), dialog modal untuk form & konfirmasi
- **Javadoc**: Seluruh kelas publik (`model`, `driver`, `service`, `exception`, `gui`, `app`) dilengkapi Javadoc bahasa Indonesia; generate via `mvn javadoc:javadoc`
- **Build**: `run.sh` (manual, OpenJFX sistem), `pom.xml` (Maven + JavaFX plugin), `setup-vscode.sh` (IDE support)

---

## Catatan Akademik

> Seluruh data, nama produk, dan transaksi dalam aplikasi ini bersifat **fiktif** dan hanya digunakan untuk memenuhi tugas UAS Praktikum PBO. Tidak ada hubungan dengan entitas, merek, atau regulasi dunia nyata.

---

**Branch kerja:** `feat/javafx-gui` (PR #2) — *main* juga updated (commit `4c0d9fc`)