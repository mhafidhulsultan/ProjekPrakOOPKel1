# Software Requirements Specification (SRS)
## Armory Marketplace — Sistem Perbelanjaan Online Berbasis JavaFX

| Item | Keterangan |
| --- | --- |
| Nama sistem | Armory Marketplace |
| Versi dokumen | 1.0 — Draft |
| Tanggal | 6 Desember 2026 |
| Status | Menunggu review kelompok |
| Penyusun | Kelompok 1 |
| Mata kuliah | Praktikum Pemrograman Berorientasi Objek (PBO) |
| Tenggat UAS | 10 Desember 2026, pukul 11.00 |
| Dokumen terkait | [`PRD`](PRD.md), [`README`](../README.md), [`finalexam.md`](../finalexam.md) |

> **Catatan:** Dokumen ini mendefinisikan kebutuhan perangkat lunak secara rinci. Untuk tujuan produk, persona, prioritas, dan rencana rilis, lihat [`PRD.md`](PRD.md).

---

## 1. Pendahuluan

### 1.1 Tujuan

Dokumen ini menetapkan kebutuhan fungsional dan non-fungsional untuk aplikasi desktop **Armory Marketplace** berbasis **JavaFX**. Dokumen menjadi acuan tunggal bagi tim dalam:

- mengimplementasikan fitur sesuai soal UAS Praktikum PBO,
- menentukan kriteria penerimaan dan pengujian,
- menjaga konsistensi antara tampilan GUI, logika domain, dan penyimpanan data,
- membuktikan pemenuhan konsep OOP yang dinilai (abstraction, interface, inheritance, polymorphism, encapsulation, collection, exception),
- menyiapkan demonstrasi presentasi dan pengumpulan tepat waktu.

### 1.2 Lingkup

Sistem yang dijelaskan adalah aplikasi **desktop single-user** dengan dua peran:

- **Admin** — mengelola katalog barang, melihat transaksi, dan menerima transaksi.
- **Customer** — melihat katalog, mengelola keranjang, checkout, memilih metode pembayaran, dan melihat riwayat belanja.

Ruang lingkup implementasi:

- Antarmuka grafis **JavaFX** sebagai antarmuka utama.
- Logika domain Java yang sudah ada pada package `model`, `driver`, `service`, dan `exception`.
- Katalog barang berbasis file teks `data/barang.txt`.
- Simulasi pembayaran (tanpa payment gateway nyata).
- Autentikasi dan data transaksi disimpan di memori selama aplikasi berjalan.

Di luar lingkup: pembayaran nyata, pengiriman, database server, multi-user konkuren, aplikasi web/mobile, dan verifikasi senjata api nyata.

### 1.3 Definisi & Akronim

| Istilah | Definisi |
| --- | --- |
| **Admin** | Pengguna dengan hak mengelola katalog dan menerima transaksi |
| **Customer** | Pengguna yang berbelanja dan memiliki keranjang serta riwayat invoice |
| **Barang** | Entitas produk dengan ID, nama, kategori, kaliber, harga, dan stok |
| **Katalog** | Kumpulan seluruh `Barang` yang dijual |
| **Keranjang** | Kumpulan barang pilihan customer sebelum checkout |
| **Transaksi** | Pesanan hasil checkout dengan status menunggu/diterima |
| **Invoice** | Bukti pembelian yang dibuat setelah transaksi diterima |
| **Pembayaran** | Abstract class metode pembayaran; subclass: QRIS, Bank, COD |
| **Driver** | Abstract class penggerak logika per peran |
| **FR** | Functional Requirement (kebutuhan fungsional) |
| **NFR** | Non-Functional Requirement (kebutuhan non-fungsional) |
| **UC** | Use Case |
| **AT** | Acceptance Test |
| **MVP** | Minimum Viable Product |
| **DoD** | Definition of Done |
| **GUI** | Graphical User Interface |
| **FXML** | Format layout JavaFX berbasis XML (opsional) |
| **JVM** | Java Virtual Machine |

### 1.4 Referensi

1. `finalexam.md` — Soal UAS Praktikum PBO: *Online Shopping with Java*.
2. `Projek UAS PBO A (Praktikum)-1.pdf` — lampiran soal, termasuk class diagram pada halaman terakhir.
3. `README.md` — deskripsi repositori dan akun default.
4. Source code repositori: `src/model`, `src/driver`, `src/service`, `src/exception`, `src/gui`, `src/app/Main.java`.
5. `data/barang.txt` — data katalog awal.
6. `docs/PRD.md` — Product Requirements Document.

### 1.5 Ikhtisar Dokumen

- **Bagian 2** menjelaskan konteks produk, pengguna, lingkungan, batasan, dan asumsi.
- **Bagian 3** memuat seluruh kebutuhan fungsional per modul.
- **Bagian 4** menjelaskan antarmuka pengguna, file, perangkat lunak, dan perangkat keras.
- **Bagian 5** memuat kebutuhan non-fungsional.
- **Bagian 6** memuat model sistem: use case, class diagram, state machine, dan sequence diagram.
- **Bagian 7** memetakan kebutuhan ke kelas, pengujian, dan kriteria penilaian.
- **Bagian 8** memuat skenario penerimaan.
- **Bagian 9** memuat keputusan teknis dan rencana implementasi.
- **Bagian 10** memuat lampiran operasional.

---

## 2. Deskripsi Umum

### 2.1 Perspektif Produk

Armory Marketplace adalah aplikasi desktop mandiri yang menggantikan antarmuka CLI saat ini dengan GUI JavaFX. Aplikasi tidak bergantung pada server, jaringan, atau database eksternal. Seluruh data katalog dibaca dari dan ditulis ke file teks lokal.

```text
┌──────────────────────────────────────────────┐
│              JavaFX GUI (Presentation)       │
│  Login │ Admin Dashboard │ Customer Dashboard│
└──────────────────────┬───────────────────────┘
                       │ memanggil method domain
┌──────────────────────▼───────────────────────┐
│        Main / Driver (Application Logic)     │
│  AuthService │ AdminDriver │ CustomerDriver  │
└──────────────────────┬───────────────────────┘
                       │ menggunakan
┌──────────────────────▼───────────────────────┐
│            Model Domain (Business)           │
│ Akun │ Barang │ Keranjang │ Transaksi │ ...  │
└──────────────────────┬───────────────────────┘
                       │ baca/tulis
┌──────────────────────▼───────────────────────┐
│           data/barang.txt (Persistence)      │
└──────────────────────────────────────────────┘
```

**Pemisahan tanggung jawab:**

- **GUI** hanya menangani tampilan, input, navigasi, dan menampilkan error.
- **Driver/Main** menangani alur per peran, validasi tingkat aplikasi, dan koordinasi model.
- **Model** menangani aturan bisnis dan struktur data.
- **File** menjadi penyimpanan katalog; bukan database relasional.

### 2.2 Fungsi Utama

1. **Autentikasi** — login dua peran, logout, dan registrasi customer (Should).
2. **Manajemen katalog admin** — tambah, edit, hapus, dan lihat barang.
3. **Manajemen transaksi admin** — lihat seluruh transaksi dan terima transaksi pending.
4. **Belanja customer** — lihat/cari katalog, kelola keranjang, dan checkout.
5. **Pembayaran** — pilih QRIS, Transfer Bank, atau COD secara polimorfik.
6. **Invoice & riwayat** — invoice diterbitkan setelah penerimaan admin dan dapat dilihat customer.
7. **Persistensi katalog** — baca/tulis `data/barang.txt`.
8. **Penanganan error** — validasi input dan exception domain ditampilkan sebagai alert.

### 2.3 Kelas Pengguna

| Kelas pengguna | Deskripsi | Hak akses utama |
| --- | --- | --- |
| **Admin** | Pengelola gudang/katalog | `TAMBAH_BARANG`, `EDIT_BARANG`, `HAPUS_BARANG`, `LIHAT_TRANSAKSI`, `TERIMA_TRANSAKSI` |
| **Customer** | Pembeli | `LIHAT_BARANG`, `KELOLA_KERANJANG`, `CHECKOUT`, `LIHAT_HISTORY_BELANJA` |
| **Evaluator** | Dosen/asisten (bukan pengguna sistem) | Tidak login; menilai demo dan source code |

### 2.4 Lingkungan Operasi

| Aspek | Kebutuhan |
| --- | --- |
| Sistem operasi | Windows 10/11, Linux, atau macOS |
| Runtime | JDK 17 atau lebih baru (disarankan JDK 21 LTS) |
| GUI toolkit | JavaFX 21 LTS |
| Build tool | Maven 3.9+ (disarankan) atau JavaFX SDK manual |
| Memori | Minimal 4 GB RAM |
| Layar | Minimal 1280×720, dapat di-resize |
| Jaringan | Tidak diperlukan (offline) |
| Penyimpanan | File `data/barang.txt` dapat dibaca/ditulis |

### 2.5 Batasan Desain & Implementasi

1. **Wajib JavaFX.** Antarmuka utama tidak boleh menggunakan Swing/AWT.
2. **Mengikuti class diagram soal.** Struktur kelas harus sesuai lampiran soal; jika berbeda, class diagram menjadi acuan.
3. **Tanpa database server.** Katalog menggunakan file teks; data akun/transaksi di memori.
4. **Satu pengguna aktif.** Tidak ada dukungan multi-sesi atau konkurensi.
5. **Pembayaran simulasi.** Tidak ada integrasi payment gateway; `prosesPembayaran` hanya memvalidasi nominal.
6. **Tenggat akademik.** Fitur harus selesai sebelum 10 Desember 2026 pukul 11.00.
7. **Tidak ada data nyata.** Seluruh nama produk, akun, dan transaksi bersifat fiktif.
8. **Tanpa JPMS.** Proyek menggunakan classpath biasa (tanpa `module-info.java`) untuk menyederhanakan setup.

### 2.6 Asumsi & Dependensi

- Aplikasi dijalankan pada satu komputer dengan akses tulis ke folder `data/`.
- File `data/barang.txt` sudah tersedia; jika tidak, aplikasi tetap berjalan dengan katalog kosong dan menampilkan peringatan.
- Pengguna memahami alur dasar belanja online.
- Waktu demo cukup untuk satu sesi; data akun/transaksi tidak harus bertahan setelah restart.
- Dependensi JavaFX dikelola oleh Maven; jika Maven tidak tersedia, JavaFX SDK manual disiapkan.
- Class diagram pada lampiran soal tersedia saat implementasi dan review.

---

## 3. Kebutuhan Fungsional

**Tingkat prioritas:**

- **Must** — wajib ada pada rilis UAS; kegagalan berarti requirement soal tidak terpenuhi.
- **Should** — penting dan dikerjakan jika waktu memungkinkan.
- **Could** — opsional, tidak mengorbankan fitur Must.

Setiap kebutuhan memiliki kriteria penerimaan yang dapat diuji secara manual melalui GUI.

### 3.1 Autentikasi & Otorisasi

| ID | Kebutuhan | Aktor | Prioritas | Kriteria Penerimaan |
| --- | --- | --- | --- | --- |
| **FR-AUTH-01** | Sistem harus menampilkan layar login saat aplikasi dibuka dan tidak menampilkan dashboard sebelum autentikasi berhasil. | Admin, Customer | Must | Layar login tampil pertama; tombol/menu dashboard tidak dapat diakses tanpa sesi aktif. |
| **FR-AUTH-02** | Sistem harus memvalidasi username dan password melalui `AuthService`; username tidak peka huruf besar/kecil, password peka huruf besar/kecil. | Admin, Customer | Must | Kredensial benar menghasilkan objek `Akun`; kredensial salah menghasilkan `AuthException`. |
| **FR-AUTH-03** | Sistem harus mengarahkan pengguna ke dashboard sesuai peran: Admin ke `AdminDriver`, Customer ke `CustomerDriver`. | Sistem | Must | Login `admin/admin123` membuka dashboard admin; `customer/cust123` membuka dashboard customer. |
| **FR-AUTH-04** | Sistem harus menampilkan pesan error yang jelas tanpa membocorkan apakah username atau password yang salah. | Admin, Customer | Must | Pesan "Username atau password salah." ditampilkan; pengguna tetap di layar login. |
| **FR-AUTH-05** | Sistem harus menyediakan logout yang mengakhiri sesi dan kembali ke layar login. | Admin, Customer | Must | Sesi `Akun`/`Driver` dihapus; layar login tampil; data sesi sebelumnya tidak dapat diakses. |
| **FR-AUTH-06** | Sistem sebaiknya menyediakan registrasi customer baru dengan username unik, password minimal 4 karakter, nama lengkap, dan nomor lisensi. | Calon Customer | Should | Customer baru dapat langsung login; username duplikat dan password < 4 karakter ditolak. |
| **FR-AUTH-07** | Sistem harus menegakkan otorisasi peran di layer controller, bukan hanya menyembunyikan tombol di GUI. | Sistem | Must | Customer tidak dapat memanggil operasi admin; operasi ditolak dengan pesan yang sesuai. |

### 3.2 Manajemen Katalog Admin

| ID | Kebutuhan | Aktor | Prioritas | Kriteria Penerimaan |
| --- | --- | --- | --- | --- |
| **FR-CAT-01** | Admin harus dapat melihat seluruh barang pada tabel dengan kolom ID, nama, kategori, kaliber, harga, dan stok. | Admin | Must | Seluruh barang dari `ListBarang` tampil; katalog kosong menampilkan pesan kosong. |
| **FR-CAT-02** | Admin harus dapat menambah barang baru dengan ID unik, nama, kategori, kaliber, harga ≥ 0, dan stok ≥ 0. | Admin | Must | Barang muncul di tabel, tersimpan di memori dan `data/barang.txt`. |
| **FR-CAT-03** | Admin harus dapat mengedit nama, kategori, kaliber, harga, dan stok barang berdasarkan ID; ID barang tidak boleh diubah. | Admin | Must | Perubahan tampil di tabel dan tersimpan ke file; ID tetap sama. |
| **FR-CAT-04** | Admin harus dapat menghapus barang dengan dialog konfirmasi. | Admin | Must | Konfirmasi "Ya" menghapus barang dari tabel dan file; "Batal" tidak mengubah apa pun. |
| **FR-CAT-05** | Setiap perubahan katalog harus langsung tercermin pada tampilan customer dan tersimpan ke `data/barang.txt`. | Sistem | Must | Setelah tambah/edit/hapus, katalog customer dan file berubah tanpa restart. |
| **FR-CAT-06** | Sistem harus menolak ID duplikat, harga negatif, stok negatif, dan field wajib yang kosong dengan pesan error yang jelas. | Sistem | Must | Tidak ada data yang tersimpan saat validasi gagal; alert error ditampilkan. |

### 3.3 Manajemen Transaksi Admin

| ID | Kebutuhan | Aktor | Prioritas | Kriteria Penerimaan |
| --- | --- | --- | --- | --- |
| **FR-TRX-01** | Admin harus dapat melihat seluruh transaksi dengan ID, tanggal, customer, metode pembayaran, total, dan status. | Admin | Must | Tabel transaksi menampilkan data dari `listTransaksi`; status "Menunggu" atau "Diterima". |
| **FR-TRX-02** | Admin sebaiknya dapat memfilter transaksi berdasarkan status pending/diterima. | Admin | Should | Filter "Pending" hanya menampilkan transaksi belum diterima; "Semua" menampilkan seluruhnya. |
| **FR-TRX-03** | Admin harus dapat menerima transaksi pending; status berubah menjadi diterima dan invoice diterbitkan. | Admin | Must | Status berubah; invoice baru muncul; invoice masuk ke riwayat customer terkait. |
| **FR-TRX-04** | Sistem harus menolak penerimaan transaksi yang tidak ditemukan atau sudah pernah diterima. | Sistem | Must | Pesan error yang sesuai; tidak ada invoice ganda. |
| **FR-TRX-05** | Sistem harus menampilkan invoice setelah penerimaan dan menyimpannya pada riwayat customer. | Sistem | Must | Dialog invoice tampil; invoice dapat dibuka kembali dari riwayat customer. |

### 3.4 Katalog & Keranjang Customer

| ID | Kebutuhan | Aktor | Prioritas | Kriteria Penerimaan |
| --- | --- | --- | --- | --- |
| **FR-SHOP-01** | Customer harus dapat melihat katalog barang beserta harga dan stok terkini. | Customer | Must | Daftar barang tampil; stok yang sudah berkurang akibat checkout ikut terbarui. |
| **FR-SHOP-02** | Customer sebaiknya dapat mencari barang berdasarkan nama atau kategori. | Customer | Should | Pencarian mengembalikan barang yang cocok; kata kunci kosong/tidak ditemukan menampilkan hasil kosong. |
| **FR-SHOP-03** | Customer harus dapat menambahkan barang ke keranjang dengan jumlah > 0 dan total kuantitas tidak melebihi stok katalog. | Customer | Must | Item muncul di keranjang; penambahan berulang mengakumulasi jumlah; melebihi stok ditolak. |
| **FR-SHOP-04** | Customer harus dapat melihat isi keranjang, harga satuan, subtotal per item, dan total belanja. | Customer | Must | Total dihitung dari harga × jumlah seluruh item; format Rupiah. |
| **FR-SHOP-05** | Customer harus dapat mengubah jumlah item dan menghapus item dari keranjang. | Customer | Must | Perubahan jumlah memvalidasi stok; total dihitung ulang; item yang dihapus hilang dari keranjang. |
| **FR-SHOP-06** | Customer harus dapat checkout hanya jika sudah login, keranjang tidak kosong, dan seluruh stok mencukupi. | Customer | Must | Keranjang kosong ditolak; stok kurang ditolak dengan pesan; checkout valid dilanjutkan ke pembayaran. |
| **FR-SHOP-07** | Checkout yang berhasil harus mengurangi stok katalog, mengosongkan keranjang, membuat transaksi pending, dan menyimpan katalog. | Sistem | Must | Stok berkurang sesuai jumlah; keranjang kosong; transaksi muncul di antrean admin; file katalog diperbarui. |
| **FR-SHOP-08** | Checkout yang gagal karena validasi atau pembayaran tidak boleh mengubah stok maupun isi keranjang. | Sistem | Must | Setelah error, stok dan keranjang sama seperti sebelum checkout. |
| **FR-SHOP-09** | Customer harus dapat melihat riwayat invoice setelah admin menerima transaksi; hanya invoice miliknya yang tampil. | Customer | Must | Invoice customer A tidak terlihat oleh customer B; invoice baru muncul setelah penerimaan admin. |

### 3.5 Checkout & Pembayaran

| ID | Kebutuhan | Aktor | Prioritas | Kriteria Penerimaan |
| --- | --- | --- | --- | --- |
| **FR-PAY-01** | Saat checkout, customer harus memilih salah satu metode pembayaran: QRIS, Transfer Bank, atau COD. | Customer | Must | Ketiga opsi tersedia; checkout tidak dapat dilanjutkan tanpa memilih metode. |
| **FR-PAY-02** | `QRIS`, `Bank`, dan `COD` harus merupakan subclass konkret dari abstract class `Pembayaran` dan mengimplementasikan `getNamaMetode()` serta `prosesPembayaran(double)`. | Sistem | Must | Ketiga kelas meng-extend `Pembayaran`; objek dapat diperlakukan sebagai `Pembayaran` (polymorphism). |
| **FR-PAY-03** | Sistem harus menampilkan ringkasan item, total, dan metode pembayaran sebelum konfirmasi checkout. | Customer | Must | Dialog ringkasan tampil; tombol "Konfirmasi" dan "Batal" tersedia. |
| **FR-PAY-04** | Sistem harus membatalkan checkout dan menampilkan pesan jika `prosesPembayaran` mengembalikan `false`. | Sistem | Must | Transaksi tidak dibuat; stok dan keranjang tidak berubah. |
| **FR-PAY-05** | Setiap pembayaran sebaiknya memiliki ID unik yang tercatat pada transaksi dan invoice. | Sistem | Should | Dua transaksi berbeda tidak memiliki ID pembayaran yang sama. |

### 3.6 Invoice & Riwayat

| ID | Kebutuhan | Aktor | Prioritas | Kriteria Penerimaan |
| --- | --- | --- | --- | --- |
| **FR-INV-01** | Invoice harus memuat ID invoice, ID transaksi, tanggal, nama customer, metode pembayaran, rincian item, dan total. | Sistem | Must | Seluruh field tampil dan nilainya sesuai transaksi. |
| **FR-INV-02** | Invoice hanya boleh dibuat setelah admin menerima transaksi. | Sistem | Must | Sebelum penerimaan, invoice tidak ada di riwayat customer. |
| **FR-INV-03** | Invoice harus dapat ditampilkan di GUI dan ditutup tanpa mengubah data. | Admin, Customer | Must | Dialog invoice dapat dibuka/ditutup; data transaksi tidak berubah. |
| **FR-INV-04** | ID invoice harus unik dalam satu sesi aplikasi. | Sistem | Must | Tidak ada dua invoice dengan ID sama. |
| **FR-INV-05** | Invoice harus ditambahkan ke `Customer.invoiceSelesai` dan dapat dibuka kembali dari riwayat. | Sistem | Must | Invoice muncul di halaman riwayat customer terkait dan dapat dilihat detailnya. |

### 3.7 Persistensi & Data

| ID | Kebutuhan | Aktor | Prioritas | Kriteria Penerimaan |
| --- | --- | --- | --- | --- |
| **FR-DATA-01** | Sistem harus memuat katalog dari `data/barang.txt` saat startup; jika file tidak ada, katalog kosong dan aplikasi tetap berjalan dengan peringatan. | Sistem | Must | File valid dimuat; file tidak ada tidak menyebabkan crash. |
| **FR-DATA-02** | Sistem harus membaca format `ID\|Nama\|Kategori\|Kaliber\|Harga\|Stok`, mengabaikan baris kosong/komentar, dan melewati baris tidak valid dengan peringatan. | Sistem | Must | File contoh dimuat benar; baris rusak tidak menghentikan aplikasi. |
| **FR-DATA-03** | Sistem harus menyimpan katalog ke `data/barang.txt` setelah admin menambah/mengedit/menghapus barang dan setelah checkout berhasil. | Sistem | Must | File berubah sesuai aksi; data terbaca kembali setelah restart. |
| **FR-DATA-04** | Data akun, transaksi, dan invoice harus bertahan selama aplikasi berjalan. | Sistem | Must | Logout/login kembali tidak kehilangan transaksi atau invoice dalam sesi yang sama. |
| **FR-DATA-05** | Data akun dan transaksi sebaiknya bertahan setelah aplikasi ditutup dan dibuka kembali. | Sistem | Should | Restart aplikasi mempertahankan akun hasil registrasi dan riwayat transaksi. |
| **FR-DATA-06** | Sistem sebaiknya menangani file yang tidak dapat dibaca atau formatnya rusak dengan peringatan, tanpa crash. | Sistem | Should | File korup menghasilkan pesan; aplikasi tetap dapat digunakan. |
| **FR-DATA-07** | Sistem sebaiknya menghasilkan ID transaksi/invoice yang unik meskipun aplikasi di-restart. | Sistem | Should | Tidak ada ID duplikat setelah beberapa kali restart. |

### 3.8 Antarmuka GUI & Navigasi

| ID | Kebutuhan | Aktor | Prioritas | Kriteria Penerimaan |
| --- | --- | --- | --- | --- |
| **FR-UI-01** | Antarmuka utama harus menggunakan JavaFX; tidak boleh menggunakan Swing/AWT untuk layar utama. | Sistem | Must | Aplikasi berjalan sebagai JavaFX `Application`; tidak ada `JFrame`/`JDialog`. |
| **FR-UI-02** | Sistem harus menyediakan layar login dengan field username, password, tombol login, dan opsi registrasi (Should). | Admin, Customer | Must | Login berhasil/gagal memberi umpan balik yang jelas. |
| **FR-UI-03** | Sistem harus menyediakan dashboard admin dengan akses ke katalog, transaksi, dan logout. | Admin | Must | Ketiga area dapat diakses dari navigasi yang konsisten. |
| **FR-UI-04** | Sistem harus menyediakan dashboard customer dengan akses ke katalog, keranjang, checkout, riwayat, dan logout. | Customer | Must | Seluruh area dapat diakses tanpa kembali ke login. |
| **FR-UI-05** | Form tambah/edit barang harus memvalidasi input dan menampilkan pesan error di dekat field atau sebagai alert. | Admin | Must | Input tidak valid tidak dapat disimpan. |
| **FR-UI-06** | Sistem harus menampilkan dialog konfirmasi untuk aksi destruktif: hapus barang, checkout, terima transaksi, dan logout. | Admin, Customer | Must | Aksi hanya dijalankan setelah konfirmasi; "Batal" membatalkan. |
| **FR-UI-07** | Sistem harus menampilkan alert sukses/error yang informatif setelah aksi. | Admin, Customer | Must | Pesan sesuai hasil aksi; tidak ada stack trace. |
| **FR-UI-08** | Tabel/daftar harus menampilkan harga dan total dalam format Rupiah. | Admin, Customer | Must | Contoh: `Rp 8.500.000`; tidak ada `8500000.0` di UI. |
| **FR-UI-09** | Tampilan sebaiknya konsisten (CSS), dapat di-resize, dan nyaman pada minimal 1280×720. | Admin, Customer | Should | Layout tidak terpotong pada ukuran minimum; gaya konsisten. |
| **FR-UI-10** | Navigasi sebaiknya mendukung keyboard dengan indikator fokus yang jelas. | Admin, Customer | Should | Tab/Enter dapat digunakan pada form dan tombol utama. |

### 3.9 Validasi & Penanganan Kesalahan

| ID | Kebutuhan | Aktor | Prioritas | Kriteria Penerimaan |
| --- | --- | --- | --- | --- |
| **FR-ERR-01** | Sistem harus memvalidasi seluruh input pengguna dan menampilkan pesan dalam Bahasa Indonesia. | Sistem | Must | Input kosong, angka negatif, jumlah 0, dan format angka salah ditolak dengan pesan. |
| **FR-ERR-02** | Exception domain (`AuthException`, `DataNotFoundException`, `IllegalArgumentException`, `IllegalStateException`, `IOException`) harus ditangkap di batas GUI dan ditampilkan sebagai alert; tidak ada stack trace ke pengguna. | Sistem | Must | Skenario error menampilkan alert; konsol boleh memuat detail teknis. |
| **FR-ERR-03** | Kegagalan operasi file harus menghasilkan peringatan dan aplikasi tetap berjalan; data di memori tidak boleh hilang diam-diam. | Sistem | Must | `IOException` ditangani; pengguna diberi tahu; aplikasi tidak crash. |
| **FR-ERR-04** | Operasi checkout dan penerimaan transaksi tidak boleh meninggalkan state setengah jadi. | Sistem | Must | Gagal bayar/validasi tidak mengubah stok, keranjang, atau status transaksi. |
| **FR-ERR-05** | Sistem sebaiknya mencatat detail teknis error ke konsol atau file log untuk debugging. | Sistem | Should | Error memiliki jejak yang dapat diperiksa pengembang. |

---

## 4. Kebutuhan Antarmuka Eksternal

### 4.1 Antarmuka Pengguna (JavaFX)

| Layar | Aktor | Komponen utama | Aksi utama |
| --- | --- | --- | --- |
| **Login** | Admin, Customer | `TextField` username, `PasswordField`, tombol Login, tautan/tombol Registrasi | Autentikasi, navigasi ke registrasi |
| **Registrasi** (Should) | Calon Customer | Field username, password, nama, nomor lisensi; tombol Daftar/Batal | Membuat akun customer baru |
| **Dashboard Admin** | Admin | Sidebar (Katalog, Transaksi), header profil, tombol Logout | Navigasi antararea admin |
| **Kelola Katalog** | Admin | `TableView<Barang>`, tombol Tambah/Edit/Hapus, `TextField` pencarian (Should) | CRUD barang |
| **Form Barang** | Admin | Field ID, nama, kategori, kaliber, harga, stok; tombol Simpan/Batal | Validasi dan simpan barang |
| **Kelola Transaksi** | Admin | `TableView<Transaksi>`, filter status (Should), tombol Terima, tombol Lihat Invoice | Melihat dan menerima transaksi |
| **Dialog Invoice** | Admin, Customer | Area teks invoice, tombol Tutup/Cetak (Should) | Menampilkan bukti pembelian |
| **Dashboard Customer** | Customer | Sidebar (Katalog, Keranjang, Riwayat), header profil, tombol Logout | Navigasi antararea customer |
| **Katalog Customer** | Customer | Grid/`TableView<Barang>`, field pencarian (Should), tombol Tambah ke Keranjang | Menjelajah dan memilih barang |
| **Keranjang** | Customer | `TableView` item, `Spinner` jumlah, tombol Ubah/Hapus, total, tombol Checkout | Mengatur belanja |
| **Checkout / Pembayaran** | Customer | Ringkasan item, total, `ComboBox` metode, tombol Konfirmasi/Batal | Memilih pembayaran dan membuat transaksi |
| **Riwayat Belanja** | Customer | `TableView<Invoice>` atau daftar kartu, tombol Lihat Detail | Melihat invoice selesai |

**Ketentuan umum UI:**

- Menggunakan layout JavaFX (`BorderPane`, `VBox`, `HBox`, `TableView`, `Dialog`, `Alert`).
- Gaya visual dari satu file CSS; tidak ada style inline yang tersebar.
- Semua label, tombol, dan pesan error dalam Bahasa Indonesia.
- Harga dan total menggunakan format Rupiah.
- Aksi destruktif selalu meminta konfirmasi.
- Tombol dinonaktifkan saat aksi tidak valid (misalnya Checkout saat keranjang kosong).
- Ukuran minimum jendela 1280×720; layout menyesuaikan saat di-resize.

### 4.2 Antarmuka File

| Aspek | Keterangan |
| --- | --- |
| Nama file | `data/barang.txt` |
| Format | Teks UTF-8, satu barang per baris, pemisah `\|` |
| Header | `# ID\|Nama\|Kategori\|Kaliber\|Harga\|Stok` |
| Baris komentar | Diawali `#`, diabaikan saat pembacaan |
| Baris kosong | Diabaikan |
| Operasi baca | Saat startup dan/atau sebelum menampilkan katalog |
| Operasi tulis | Setelah admin CRUD dan setelah checkout berhasil |
| Penanganan error baca | File tidak ada → katalog kosong + peringatan; baris rusak → dilewati |
| Penanganan error tulis | `IOException` → alert peringatan; aplikasi tetap berjalan |
| Lokasi | Relatif terhadap direktori kerja aplikasi |

**Contoh isi file:**

```text
# ID|Nama|Kategori|Kaliber|Harga|Stok
WPN-001|Glock 19 Gen5|Pistol|9x19mm|8500000|12
WPN-002|SIG Sauer P320|Pistol|9x19mm|9750000|8
WPN-003|Colt M4A1 Carbine|Rifle|5.56x45mm|24500000|5
```

**Aturan data:**

- `ID` unik, disarankan berformat `WPN-###`.
- `Harga` berupa angka non-negatif tanpa pemisah ribuan.
- `Stok` berupa bilangan bulat non-negatif.
- Nama/kategori/kaliber tidak boleh kosong.

### 4.3 Antarmuka Perangkat Lunak

| Komponen | Kebutuhan |
| --- | --- |
| Java | JDK 17+ (disarankan JDK 21 LTS) |
| JavaFX | JavaFX 21 LTS (`javafx-controls`, `javafx-fxml` bila memakai FXML) |
| Build | Maven 3.9+ dengan `javafx-maven-plugin`; `sourceDirectory` diarahkan ke `src` |
| Testing | JUnit 5 (opsional/Should) |
| Dokumentasi | `maven-javadoc-plugin` atau perintah `javadoc` |
| Version control | Git + GitHub |
| IDE | Bebas (IntelliJ IDEA, VS Code, Eclipse) |

**Perintah yang diharapkan:**

```bash
mvn clean javafx:run          # menjalankan aplikasi
mvn clean test                # menjalankan unit test (jika ada)
mvn javadoc:javadoc           # menghasilkan HTML Javadoc
```

### 4.4 Antarmuka Perangkat Keras

| Perangkat | Kebutuhan |
| --- | --- |
| Prosesor | Dual-core 2 GHz atau lebih |
| RAM | Minimal 4 GB |
| Layar | Minimal 1280×720 |
| Input | Keyboard dan mouse |
| Penyimpanan | Ruang untuk source code, JavaFX, dan file katalog |

Tidak ada perangkat khusus (printer, scanner, sensor) yang diperlukan. Cetak invoice dilakukan melalui ekspor file atau dialog cetak sistem (Should).

---

## 5. Kebutuhan Non-Fungsional

| ID | Kategori | Kebutuhan | Target / Kriteria |
| --- | --- | --- | --- |
| **NFR-PERF-01** | Kinerja | Aplikasi harus siap digunakan dalam waktu wajar. | Startup ≤ 5 detik pada komputer laboratorium. |
| **NFR-PERF-02** | Kinerja | Aksi lokal (muat katalog, tambah ke keranjang, checkout) harus responsif. | ≤ 1 detik untuk katalog ≤ 1.000 barang. |
| **NFR-PERF-03** | Kinerja | UI tidak boleh freeze saat operasi file. | Operasi file singkat; jika perlu, tampilkan indikator sibuk. |
| **NFR-USA-01** | Usability | Seluruh teks antarmuka menggunakan Bahasa Indonesia. | Tidak ada label utama berbahasa Inggris. |
| **NFR-USA-02** | Usability | Harga dan total menggunakan format Rupiah. | `Rp 8.500.000`. |
| **NFR-USA-03** | Usability | Aksi destruktif meminta konfirmasi. | Hapus barang, checkout, terima transaksi, logout. |
| **NFR-USA-04** | Usability | Setiap aksi memberi umpan balik. | Alert sukses/error atau perubahan UI yang terlihat. |
| **NFR-USA-05** | Usability | Navigasi keyboard tersedia. | Tab/Enter berfungsi pada form dan tombol utama. |
| **NFR-REL-01** | Reliability | Aplikasi tidak boleh crash karena input/file tidak valid. | Exception ditangkap; alert ditampilkan. |
| **NFR-REL-02** | Reliability | Checkout harus atomik terhadap validasi dan pembayaran. | Gagal validasi/bayar → stok dan keranjang tidak berubah. |
| **NFR-REL-03** | Reliability | Kegagalan simpan file tidak boleh menghilangkan data memori diam-diam. | Peringatan ditampilkan; state aplikasi tetap konsisten. |
| **NFR-REL-04** | Reliability | Data yang ditampilkan harus konsisten dengan state domain. | Setelah CRUD/checkout, tabel dan file diperbarui. |
| **NFR-SEC-01** | Security | Otorisasi peran diperiksa di controller. | Customer tidak dapat menjalankan operasi admin. |
| **NFR-SEC-02** | Security | Password tidak ditampilkan di UI, log, atau pesan error. | Hanya field password tertutup; tidak ada password di log. |
| **NFR-SEC-03** | Security | Password minimal 4 karakter. | Validasi saat registrasi dan ubah password. |
| **NFR-PORT-01** | Portability | Aplikasi berjalan di Windows, Linux, dan macOS. | Diuji minimal di satu OS lab dan satu OS pengembangan. |
| **NFR-PORT-02** | Portability | Runtime sesuai JDK/JavaFX yang didokumentasikan. | JDK 17+ dan JavaFX 21 LTS. |
| **NFR-MAINT-01** | Maintainability | Struktur package jelas dan sesuai tanggung jawab. | `model`, `driver`, `service`, `exception`, `gui`. |
| **NFR-MAINT-02** | Maintainability | Kelas dan method publik memiliki Javadoc. | `mvn javadoc:javadoc` berhasil. |
| **NFR-MAINT-03** | Maintainability | Penamaan konsisten dan mengikuti konvensi Java. | CamelCase untuk kelas, camelCase untuk method/variabel. |
| **NFR-MAINT-04** | Maintainability | Logika bisnis tidak diduplikasi di GUI. | GUI memanggil driver/model. |
| **NFR-MAINT-05** | Maintainability | Build dapat direproduksi. | `mvn clean javafx:run` berhasil dari checkout bersih. |
| **NFR-DOC-01** | Dokumentasi | README memuat cara build/run, akun default, dan tautan dokumen. | README diperbarui sebelum freeze. |
| **NFR-DOC-02** | Dokumentasi | PRD dan SRS tersedia dan sesuai implementasi. | Dokumen di-commit dan direview. |
| **NFR-DOC-03** | Dokumentasi | Javadoc HTML dihasilkan. | Folder `javadoc/` atau `target/site/apidocs` tersedia. |
| **NFR-COMP-01** | Kepatuhan OOP | Abstraction diterapkan. | Abstract class `Akun`, `Driver`, `Pembayaran`. |
| **NFR-COMP-02** | Kepatuhan OOP | Interface diterapkan. | `Authenticatable` diimplementasikan oleh `Akun`. |
| **NFR-COMP-03** | Kepatuhan OOP | Inheritance diterapkan. | `Admin`/`Customer` extends `Akun`; driver dan pembayaran memiliki subclass. |
| **NFR-COMP-04** | Kepatuhan OOP | Polymorphism diterapkan. | `Main.login` mengembalikan `Driver`; `Pembayaran` dipanggil melalui referensi abstrak. |
| **NFR-COMP-05** | Kepatuhan OOP | Encapsulation diterapkan. | Field private, getter/setter bervalidasi, list unmodifiable. |
| **NFR-COMP-06** | Kepatuhan OOP | Collection digunakan. | `ArrayList`, `HashMap`, `List` pada akun, katalog, keranjang, transaksi. |
| **NFR-COMP-07** | Kepatuhan OOP | Exception digunakan. | `AuthException`, `DataNotFoundException`, exception validasi. |
| **NFR-SCALE-01** | Skala | Aplikasi mendukung satu pengguna aktif dan katalog kecil. | ≤ 1.000 barang; tanpa konkurensi. |
| **NFR-ACCESS-01** | Aksesibilitas | Kontras teks dan latar memadai. | Teks utama mudah dibaca; tidak mengandalkan warna saja. |
| **NFR-ACCESS-02** | Aksesibilitas | Layout nyaman pada layar lab. | Minimal 1280×720; dapat di-resize. |

---

## 6. Model Sistem

### 6.1 Aktor & Daftar Use Case

| ID | Use Case | Aktor | Prioritas | Kebutuhan terkait |
| --- | --- | --- | --- | --- |
| **UC-01** | Login | Admin, Customer | Must | FR-AUTH-01..05, FR-AUTH-07 |
| **UC-02** | Registrasi Customer | Calon Customer | Should | FR-AUTH-06 |
| **UC-03** | Kelola Barang (CRUD) | Admin | Must | FR-CAT-01..06, FR-DATA-03 |
| **UC-04** | Lihat & Cari Katalog | Customer | Must | FR-SHOP-01..02 |
| **UC-05** | Kelola Keranjang | Customer | Must | FR-SHOP-03..05 |
| **UC-06** | Checkout & Pilih Pembayaran | Customer | Must | FR-SHOP-06..08, FR-PAY-01..05 |
| **UC-07** | Lihat Daftar Transaksi | Admin | Must | FR-TRX-01..02 |
| **UC-08** | Terima Transaksi & Terbitkan Invoice | Admin | Must | FR-TRX-03..05, FR-INV-01..05 |
| **UC-09** | Lihat Riwayat Belanja | Customer | Must | FR-SHOP-09, FR-INV-03, FR-INV-05 |
| **UC-10** | Logout | Admin, Customer | Must | FR-AUTH-05 |

### 6.2 Detail Use Case

#### UC-01 — Login

- **Aktor:** Admin, Customer.
- **Prasyarat:** Aplikasi terbuka dan layar login ditampilkan.
- **Alur utama:**
  1. Pengguna memasukkan username dan password.
  2. Pengguna menekan tombol **Login**.
  3. Sistem memanggil `AuthService.login(username, password)`.
  4. Sistem memeriksa tipe `Akun` yang dikembalikan.
  5. Sistem membuat `AdminDriver` atau `CustomerDriver` dan membuka dashboard yang sesuai.
- **Alur alternatif:**
  - **A1** — Username/password kosong: tampilkan pesan "Username dan password tidak boleh kosong."
  - **A2** — Kredensial salah: tampilkan pesan "Username atau password salah." dan tetap di layar login.
  - **A3** — Peran tidak dikenali: tampilkan pesan error; sesi tidak dibuat.
- **Pasca kondisi:** Sesi `Akun` dan `Driver` aktif; dashboard peran tampil.
- **Kebutuhan terkait:** FR-AUTH-01..05, FR-AUTH-07, FR-ERR-01..02.

#### UC-03 — Kelola Barang

- **Aktor:** Admin.
- **Prasyarat:** Admin sudah login.
- **Alur utama:**
  1. Admin membuka menu **Katalog**.
  2. Sistem menampilkan tabel seluruh barang.
  3. Admin memilih **Tambah**, **Edit**, atau **Hapus**.
  4. Untuk tambah/edit, admin mengisi form dan menekan **Simpan**.
  5. Sistem memvalidasi input (ID unik, harga ≥ 0, stok ≥ 0, field wajib).
  6. Sistem memperbarui `ListBarang` dan menyimpan ke `data/barang.txt`.
  7. Sistem menyegarkan tabel dan menampilkan alert sukses.
- **Alur alternatif:**
  - **A1** — ID duplikat: tampilkan error; data tidak disimpan.
  - **A2** — Harga/stok negatif atau field kosong: tampilkan error; data tidak disimpan.
  - **A3** — Hapus dibatalkan pada dialog konfirmasi: tidak ada perubahan.
  - **A4** — Gagal menyimpan file: tampilkan peringatan; data di memori tetap diperbarui dan pengguna diberi tahu.
- **Pasca kondisi:** Katalog dan file konsisten; perubahan terlihat oleh customer.
- **Kebutuhan terkait:** FR-CAT-01..06, FR-DATA-02..03, FR-ERR-01..03.

#### UC-06 — Checkout & Pilih Pembayaran

- **Aktor:** Customer.
- **Prasyarat:** Customer sudah login dan keranjang tidak kosong.
- **Alur utama:**
  1. Customer membuka **Keranjang** dan memeriksa item, jumlah, serta total.
  2. Customer menekan **Checkout**.
  3. Sistem menampilkan ringkasan checkout dan pilihan metode pembayaran.
  4. Customer memilih **QRIS**, **Transfer Bank**, atau **COD**.
  5. Customer menekan **Konfirmasi**.
  6. Sistem memvalidasi ulang ketersediaan stok seluruh item.
  7. Sistem memanggil `prosesPembayaran(total)` pada metode yang dipilih.
  8. Jika berhasil, sistem mengurangi stok, membuat `Transaksi` pending, mengosongkan keranjang, dan menyimpan katalog.
  9. Sistem menampilkan alert bahwa transaksi menunggu persetujuan admin.
- **Alur alternatif:**
  - **A1** — Keranjang kosong: tampilkan "Keranjang masih kosong. Tambahkan barang sebelum checkout."
  - **A2** — Stok tidak mencukupi: tampilkan nama barang dan sisa stok; checkout dibatalkan.
  - **A3** — Pembayaran gagal: tampilkan pesan; stok dan keranjang tidak berubah.
  - **A4** — Gagal menyimpan file: tampilkan peringatan; transaksi tetap tercatat di memori.
- **Pasca kondisi:** Transaksi pending masuk ke antrean admin; stok berkurang; keranjang kosong.
- **Kebutuhan terkait:** FR-SHOP-03..08, FR-PAY-01..05, FR-ERR-01..04.

#### UC-08 — Terima Transaksi & Terbitkan Invoice

- **Aktor:** Admin.
- **Prasyarat:** Admin sudah login dan terdapat transaksi pending.
- **Alur utama:**
  1. Admin membuka menu **Transaksi**.
  2. Sistem menampilkan tabel transaksi beserta status.
  3. Admin memilih transaksi pending dan menekan **Terima**.
  4. Sistem meminta konfirmasi.
  5. Admin mengonfirmasi.
  6. Sistem menandai transaksi sebagai diterima.
  7. Sistem membuat `Invoice` dengan ID unik.
  8. Sistem menambahkan invoice ke `invoiceSelesai` milik customer terkait.
  9. Sistem menampilkan dialog invoice.
- **Alur alternatif:**
  - **A1** — Transaksi tidak ditemukan: tampilkan error.
  - **A2** — Transaksi sudah diterima: tampilkan error; tidak ada invoice baru.
  - **A3** — Admin membatalkan konfirmasi: tidak ada perubahan.
- **Pasca kondisi:** Status transaksi diterima; invoice tersedia di riwayat customer.
- **Kebutuhan terkait:** FR-TRX-01..05, FR-INV-01..05, FR-ERR-02, FR-ERR-04.

#### UC-09 — Lihat Riwayat Belanja

- **Aktor:** Customer.
- **Prasyarat:** Customer sudah login.
- **Alur utama:**
  1. Customer membuka menu **Riwayat Belanja**.
  2. Sistem menampilkan daftar invoice milik customer.
  3. Customer memilih invoice dan menekan **Lihat Detail**.
  4. Sistem menampilkan dialog invoice lengkap.
  5. Customer menutup dialog.
- **Alur alternatif:**
  - **A1** — Belum ada invoice: tampilkan pesan "Belum ada transaksi selesai."
- **Pasca kondisi:** Tidak ada data yang berubah.
- **Kebutuhan terkait:** FR-SHOP-09, FR-INV-03, FR-INV-05.

### 6.3 Model Domain (Class Diagram)

Diagram berikut adalah realisasi kelas saat ini dan target perbaikan hierarki pembayaran. Jika berbeda dengan class diagram pada lampiran soal, **class diagram soal menjadi acuan**.

```mermaid
classDiagram
    class Authenticatable {
        <<interface>>
        +verifikasiKredensial(username, password) boolean
        +getRole() String
    }

    class Akun {
        <<abstract>>
        -String id
        -String username
        -String password
        -String namaLengkap
        +verifikasiPassword(password) boolean
        +ubahPassword(passwordLama, passwordBaru) void
        +getHakAkses() List~String~
        +tampilkanProfil() String
    }

    class Admin {
        -String kodeOtorisasi
        +getRole() String
        +getHakAkses() List~String~
    }

    class Customer {
        -String nomorLisensi
        -Keranjang keranjang
        -List~Invoice~ invoiceSelesai
        +getKeranjang() Keranjang
        +tambahInvoiceSelesai(invoice) void
        +getInvoiceSelesai() List~Invoice~
    }

    class Keranjang {
        -List~Barang~ barang
        +tambahBarang(item, jumlah) void
        +hapusBarang(id) boolean
        +hitungTotal() double
        +kosongkan() void
        +salinIsiKeranjang() List~Barang~
    }

    class Barang {
        -String id
        -String nama
        -String kategori
        -String kaliber
        -double harga
        -int stok
        +kurangiStok(jumlah) void
        +toFileFormat() String
    }

    class ListBarang {
        -List~Barang~ barang
        +tambahBarang(item) void
        +cariById(id) Barang
        +cariBarang(kataKunci) List~Barang~
        +hapusById(id) void
        +muatDariFile(path) void
        +simpanKeFile(path) void
    }

    class Transaksi {
        -String idTransaksi
        -Customer akun
        -List~Barang~ barang
        -Pembayaran pembayaran
        -LocalDateTime tanggalTransaksi
        -boolean diterima
        +hitungTotal() double
    }

    class Invoice {
        -String idInvoice
        -Transaksi transaksi
        -Pembayaran pembayaran
        -LocalDateTime tanggalCetak
        +formatInvoice() String
    }

    class Pembayaran {
        <<abstract>>
        -String id
        +getNamaMetode() String
        +prosesPembayaran(jumlah) boolean
    }

    class QRIS
    class Bank {
        -String idBank
    }
    class COD

    class Driver {
        <<abstract>>
        +getAkun() Akun
        +getRoleTitle() String
        +getMenuOptions() List~String~
        +tampilkanMenu() void
    }

    class AdminDriver {
        -Admin akun
        -ListBarang listBarang
        -List~Transaksi~ listTransaksi
        +tambahBarang(barang) void
        +editBarang(id, nama, kategori, kaliber, harga, stok) void
        +hapusBarang(id) void
        +terimaTransaksi(id) Invoice
    }

    class CustomerDriver {
        -Customer akun
        -ListBarang barang
        -List~Transaksi~ listTransaksiSistem
        +tambahKeKeranjang(id, jumlah) void
        +checkout(pembayaran) Transaksi
        +lihatHistoryBelanja() List~Invoice~
    }

    class AuthService {
        -Map~String,Akun~ akunByUsername
        -List~Akun~ daftarAkun
        +login(username, password) Akun
        +registrasiCustomer(username, password, nama, lisensi) Customer
        +memilikiAkses(akun, permission) boolean
    }

    class Main {
        -AuthService authService
        -ListBarang listBarang
        -List~Transaksi~ listTransaksi
        -Akun akun
        -Driver driverAkun
        +login(username, password) Driver
        +logout() void
    }

    Authenticatable <|.. Akun
    Akun <|-- Admin
    Akun <|-- Customer
    Customer *-- Keranjang
    Customer o-- Invoice
    Keranjang o-- Barang
    ListBarang o-- Barang
    Transaksi --> Customer
    Transaksi o-- Barang
    Transaksi --> Pembayaran
    Invoice --> Transaksi
    Invoice --> Pembayaran
    Pembayaran <|-- QRIS
    Pembayaran <|-- Bank
    Pembayaran <|-- COD
    Driver <|-- AdminDriver
    Driver <|-- CustomerDriver
    AdminDriver --> ListBarang
    AdminDriver --> Transaksi
    CustomerDriver --> ListBarang
    CustomerDriver --> Transaksi
    AuthService o-- Akun
    Main --> AuthService
    Main --> ListBarang
    Main --> Transaksi
    Main --> Driver
```

**Catatan model:**

- `Akun` adalah abstract class yang mengimplementasikan interface `Authenticatable`.
- `Admin` dan `Customer` mewarisi `Akun` dan mengimplementasikan method abstrak `getHakAkses()` serta `tampilkanProfil()`.
- `Customer` memiliki satu `Keranjang` dan daftar `Invoice` selesai.
- `Transaksi` menyimpan snapshot barang yang dibeli, bukan referensi langsung ke keranjang.
- `Pembayaran` adalah abstract class; `QRIS`, `Bank`, dan `COD` adalah subclass konkret.
- `Driver` adalah abstract class untuk logika per peran; `Main` melakukan routing polimorfik.
- `ListBarang` dan `Keranjang` menyimpan `Barang`; pada keranjang, atribut `stok` dari salinan barang merepresentasikan **jumlah yang dipilih**.

#### 6.3.1 Kamus Data

| Entitas | Atribut | Tipe | Aturan | Contoh |
| --- | --- | --- | --- | --- |
| **Barang** | `id` | String | Unik, tidak kosong, disarankan `WPN-###` | `WPN-001` |
| | `nama` | String | Tidak kosong | `Glock 19 Gen5` |
| | `kategori` | String | Tidak kosong | `Pistol` |
| | `kaliber` | String | Tidak kosong | `9x19mm` |
| | `harga` | double | ≥ 0, dalam Rupiah | `8500000` |
| | `stok` | int | ≥ 0 | `12` |
| **Akun** | `id` | String | Unik, tidak kosong | `ADM-001`, `CST-001` |
| | `username` | String | Unik (case-insensitive), tidak kosong | `admin` |
| | `password` | String | Minimal 4 karakter; tidak ditampilkan | `admin123` |
| | `namaLengkap` | String | Tidak kosong | `Kepala Gudang Armory` |
| | `role` | String | `ADMIN` atau `CUSTOMER` | `ADMIN` |
| **Admin** | `kodeOtorisasi` | String | Tidak kosong | `AUTH-ALPHA-01` |
| **Customer** | `nomorLisensi` | String | Tidak kosong; default `LIC-UNVERIFIED` | `LIC-ID-2026-001` |
| | `keranjang` | Keranjang | Satu keranjang per customer | — |
| | `invoiceSelesai` | List&lt;Invoice&gt; | Boleh kosong | — |
| **Keranjang** | `barang` | List&lt;Barang&gt; | Salinan barang; `stok` = jumlah dipilih | `Glock 19 × 2` |
| **Transaksi** | `idTransaksi` | String | Unik dalam sesi | `TRX-0001` |
| | `akun` | Customer | Tidak null | `Budi Santoso` |
| | `barang` | List&lt;Barang&gt; | Snapshot item, tidak kosong | — |
| | `pembayaran` | Pembayaran | Tidak null | `QRIS` |
| | `tanggalTransaksi` | LocalDateTime | Waktu checkout | `2026-12-06 14:30:00` |
| | `diterima` | boolean | Default `false` | `false` |
| **Invoice** | `idInvoice` | String | Unik dalam sesi | `INV-0001` |
| | `transaksi` | Transaksi | Tidak null | `TRX-0001` |
| | `pembayaran` | Pembayaran | Tidak null | `QRIS` |
| | `tanggalCetak` | LocalDateTime | Waktu penerimaan admin | `2026-12-06 15:00:00` |
| **Pembayaran** | `id` | String | Unik, tidak kosong | `QRIS-12345` |
| | `namaMetode` | String | Ditentukan subclass | `QRIS` |

### 6.4 State Machine Transaksi

```mermaid
stateDiagram-v2
    [*] --> KeranjangKosong
    KeranjangKosong --> KeranjangTerisi: tambah barang
    KeranjangTerisi --> KeranjangTerisi: ubah jumlah / hapus item
    KeranjangTerisi --> MenungguPersetujuan: checkout + pembayaran berhasil
    KeranjangTerisi --> KeranjangTerisi: checkout gagal
    MenungguPersetujuan --> Diterima: admin menerima
    Diterima --> [*]: invoice tersedia
```

**Aturan status:**

- Transaksi baru selalu berstatus **menunggu persetujuan** (`diterima = false`).
- Hanya admin yang dapat mengubah status menjadi **diterima** (`diterima = true`).
- Invoice dibuat bersamaan dengan perubahan status; tidak ada invoice untuk transaksi pending.
- Penerimaan ganda ditolak.

### 6.5 Sequence Diagram — Checkout

```mermaid
sequenceDiagram
    actor C as Customer
    participant UI as CheckoutView
    participant CD as CustomerDriver
    participant K as Keranjang
    participant LB as ListBarang
    participant P as Pembayaran
    participant TS as listTransaksi

    C->>UI: Pilih metode dan konfirmasi
    UI->>CD: checkout(pembayaran)
    CD->>K: isKosong()
    alt Keranjang kosong
        K-->>CD: true
        CD-->>UI: IllegalStateException
        UI-->>C: Alert error
    else Keranjang terisi
        CD->>K: getBarang()
        loop Setiap item
            CD->>LB: cariById(id)
            LB-->>CD: Barang katalog
            CD->>CD: Validasi stok
        end
        CD->>K: hitungTotal()
        CD->>P: prosesPembayaran(total)
        alt Pembayaran gagal
            P-->>CD: false
            CD-->>UI: IllegalStateException
            UI-->>C: Alert error
        else Pembayaran berhasil
            loop Setiap item
                CD->>LB: kurangiStok(jumlah)
            end
            CD->>TS: add(transaksi)
            CD->>K: kosongkan()
            CD->>LB: simpanKeFile(path)
            CD-->>UI: Transaksi
            UI-->>C: Alert menunggu persetujuan
        end
    end
```

### 6.6 Sequence Diagram — Terima Transaksi

```mermaid
sequenceDiagram
    actor A as Admin
    participant UI as AdminView
    participant AD as AdminDriver
    participant TS as listTransaksi
    participant T as Transaksi
    participant I as Invoice
    participant CU as Customer

    A->>UI: Pilih transaksi dan Terima
    UI->>AD: terimaTransaksi(id)
    AD->>TS: Cari transaksi
    alt Tidak ditemukan
        AD-->>UI: DataNotFoundException
        UI-->>A: Alert error
    else Sudah diterima
        AD-->>UI: IllegalStateException
        UI-->>A: Alert error
    else Valid
        AD->>T: setDiterima(true)
        AD->>I: new Invoice(id, transaksi, pembayaran)
        AD->>CU: tambahInvoiceSelesai(invoice)
        AD-->>UI: Invoice
        UI-->>A: Dialog invoice
    end
```

---

## 7. Matriks Keterlacakan

### 7.1 Kebutuhan → Use Case → Kelas → Pengujian

| Kelompok kebutuhan | Use Case | Kelas / method utama | Acceptance Test | Kriteria penilaian |
| --- | --- | --- | --- | --- |
| FR-AUTH-01..07 | UC-01, UC-02, UC-10 | `AuthService.login`, `AuthService.registrasiCustomer`, `Main.login`, `Akun`, `Authenticatable` | AT-01..04, AT-23 | Interface, polymorphism, exception |
| FR-CAT-01..06 | UC-03 | `AdminDriver`, `ListBarang`, `Barang` | AT-05..08, AT-21 | Encapsulation, collection, exception |
| FR-TRX-01..05 | UC-07, UC-08 | `AdminDriver`, `Transaksi`, `Invoice` | AT-17..19 | Encapsulation, exception |
| FR-SHOP-01..09 | UC-04, UC-05, UC-06, UC-09 | `CustomerDriver`, `Keranjang`, `ListBarang`, `Customer` | AT-09..16, AT-20 | Collection, encapsulation |
| FR-PAY-01..05 | UC-06 | `Pembayaran`, `QRIS`, `Bank`, `COD` | AT-14..16 | Abstraction, inheritance, polymorphism |
| FR-INV-01..05 | UC-08, UC-09 | `Invoice`, `Customer` | AT-18..20 | Encapsulation |
| FR-DATA-01..07 | Semua | `ListBarang`, `AuthService`, `Main` | AT-21, AT-22 | Exception, collection |
| FR-UI-01..10 | Semua | `gui.*` (JavaFX) | AT-01..24 | GUI, usability |
| FR-ERR-01..05 | Semua | `exception.*`, utility alert GUI | AT-03, AT-08, AT-11, AT-13, AT-16, AT-19, AT-22 | Exception |
| NFR-COMP-01..07 | Semua | Seluruh model/driver | Code review | 30 poin source code |
| NFR-DOC-01..03 | — | Javadoc, README, PRD, SRS | AT-24 | 10 poin dokumentasi |

### 7.2 Pemetaan ke Kriteria Penilaian Soal

| Kriteria soal | Bobot | Bukti implementasi | Lokasi utama |
| --- | --- | --- | --- |
| Pengumpulan tepat waktu | 10 | Submit sebelum 10 Des 2026, 11.00 | Classroom |
| Presentasi | 50 | Demo end-to-end + penjelasan kode | Skenario demo PRD |
| Abstraction, polymorphism, inheritance, encapsulation | 10 | `Akun`, `Driver`, `Pembayaran` abstract; subclass; method override; field private | `src/model`, `src/driver` |
| Abstraction/interface | 10 | Interface `Authenticatable`; abstract class | `src/model/Authenticatable.java`, `Akun.java`, `Pembayaran.java`, `Driver.java` |
| Collection | 5 | `ArrayList`, `HashMap`, `List`, `Collections.unmodifiableList` | `AuthService`, `ListBarang`, `Keranjang`, `CustomerDriver` |
| Exception | 5 | `AuthException`, `DataNotFoundException`, validasi `IllegalArgumentException`/`IllegalStateException`, penanganan GUI | `src/exception`, `src/app/Main.java`, GUI |
| Dokumentasi Javadoc & kerapian | 10 | Javadoc seluruh API publik, penamaan konsisten, struktur package | `src/**/*.java`, `docs/` |

---

## 8. Kriteria Penerimaan & Skenario Uji

Pengujian dilakukan secara manual melalui GUI JavaFX pada lingkungan yang sudah ditentukan. Setiap skenario harus lulus sebelum freeze.

### 8.1 Tabel Acceptance Test

| ID | Skenario | Langkah Ringkas | Hasil yang Diharapkan | FR |
| --- | --- | --- | --- | --- |
| **AT-01** | Login admin valid | Buka aplikasi → isi `admin/admin123` → Login | Dashboard admin tampil; menu katalog/transaksi tersedia | FR-AUTH-01..03 |
| **AT-02** | Login customer valid | Buka aplikasi → isi `customer/cust123` → Login | Dashboard customer tampil; menu katalog/keranjang/riwayat tersedia | FR-AUTH-01..03 |
| **AT-03** | Login tidak valid | Isi username/password salah atau kosong → Login | Pesan error tampil; tetap di layar login; tidak ada sesi | FR-AUTH-04, FR-ERR-01..02 |
| **AT-04** | Logout | Login sebagai admin/customer → klik Logout → konfirmasi | Kembali ke layar login; sesi sebelumnya tidak dapat diakses | FR-AUTH-05 |
| **AT-05** | Tambah barang | Admin → Katalog → Tambah → isi data valid → Simpan | Barang muncul di tabel dan `data/barang.txt` | FR-CAT-02, FR-CAT-05, FR-DATA-03 |
| **AT-06** | Edit barang | Admin → Katalog → pilih barang → Edit → ubah harga/stok → Simpan | Data berubah di tabel dan file; ID tetap | FR-CAT-03, FR-CAT-05 |
| **AT-07** | Hapus barang | Admin → Katalog → pilih barang → Hapus → konfirmasi | Barang hilang dari tabel dan file; "Batal" tidak mengubah apa pun | FR-CAT-04 |
| **AT-08** | Validasi katalog | Tambah barang dengan ID duplikat, harga negatif, atau field kosong | Error tampil; data tidak tersimpan | FR-CAT-06, FR-ERR-01 |
| **AT-09** | Lihat katalog customer | Login customer → Katalog | Daftar barang tampil dengan harga Rupiah dan stok terkini | FR-SHOP-01, FR-UI-08 |
| **AT-10** | Tambah ke keranjang | Customer → Katalog → pilih barang → jumlah 2 → Tambah | Item muncul di keranjang; menambah lagi mengakumulasi jumlah | FR-SHOP-03..04 |
| **AT-11** | Jumlah melebihi stok | Tambah barang dengan jumlah > stok | Pesan "Stok tidak mencukupi" tampil; keranjang tidak berubah | FR-SHOP-03, FR-ERR-01 |
| **AT-12** | Ubah/hapus keranjang | Customer → Keranjang → ubah jumlah/hapus item | Subtotal dan total dihitung ulang; item hilang saat dihapus | FR-SHOP-04..05 |
| **AT-13** | Checkout keranjang kosong | Customer → Keranjang kosong → Checkout | Pesan "Keranjang masih kosong" tampil; tidak ada transaksi | FR-SHOP-06 |
| **AT-14** | Checkout QRIS berhasil | Isi keranjang → Checkout → pilih QRIS → Konfirmasi | Transaksi pending dibuat; stok berkurang; keranjang kosong; file tersimpan | FR-SHOP-06..08, FR-PAY-01..03 |
| **AT-15** | Checkout Bank/COD | Ulangi checkout dengan Transfer Bank dan COD | Metode yang dipilih tercatat pada transaksi | FR-PAY-01..02 |
| **AT-16** | Pembayaran gagal | Gunakan stub/metode yang mengembalikan `false` → Konfirmasi | Checkout dibatalkan; stok dan keranjang tidak berubah | FR-PAY-04, FR-ERR-04 |
| **AT-17** | Lihat transaksi admin | Login admin → Transaksi | Tabel menampilkan ID, tanggal, customer, metode, total, status | FR-TRX-01 |
| **AT-18** | Terima transaksi | Admin → Transaksi → pilih pending → Terima → konfirmasi | Status diterima; invoice tampil; invoice masuk riwayat customer | FR-TRX-03..05, FR-INV-01..05 |
| **AT-19** | Terima dua kali | Terima transaksi yang sudah diterima | Pesan "sudah pernah diterima" tampil; tidak ada invoice baru | FR-TRX-04, FR-ERR-02 |
| **AT-20** | Riwayat customer | Login customer → Riwayat Belanja | Hanya invoice milik customer yang tampil; detail dapat dibuka | FR-SHOP-09, FR-INV-03..05 |
| **AT-21** | Persistensi katalog | Ubah katalog → tutup aplikasi → buka lagi | Perubahan katalog masih ada | FR-DATA-01..03 |
| **AT-22** | File hilang/rusak | Jalankan aplikasi tanpa `data/barang.txt` atau dengan baris rusak | Peringatan tampil; aplikasi tetap berjalan; katalog kosong/valid dimuat | FR-DATA-01..02, FR-DATA-06, FR-ERR-03 |
| **AT-23** | Pemisahan peran | Login customer → coba akses operasi admin | Operasi ditolak; customer tidak dapat mengubah katalog/menerima transaksi | FR-AUTH-07, NFR-SEC-01 |
| **AT-24** | Build, GUI, dan Javadoc | Jalankan `mvn clean javafx:run` dan `mvn javadoc:javadoc` | Aplikasi JavaFX terbuka; Javadoc terbentuk tanpa error | FR-UI-01, NFR-MAINT-02, NFR-DOC-03 |

### 8.2 Checklist Pengujian Tambahan

- [ ] Tidak ada jendela Swing/AWT pada aplikasi utama.
- [ ] Semua harga di UI berformat Rupiah.
- [ ] Semua pesan error berbahasa Indonesia dan tidak menampilkan stack trace.
- [ ] Tombol Checkout nonaktif saat keranjang kosong.
- [ ] Dialog konfirmasi muncul untuk hapus barang, checkout, terima transaksi, dan logout.
- [ ] Tabel dan layout tidak terpotong pada 1280×720.
- [ ] Aplikasi dapat di-resize tanpa komponen tumpang tindih.
- [ ] File `data/barang.txt` dapat dibaca setelah aplikasi ditutup.
- [ ] Tidak ada password yang tercetak di log.
- [ ] Javadoc dapat dibuka di browser.

---

## 9. Keputusan Teknis & Rencana Implementasi

### 9.1 Perbaikan Hierarki Pembayaran (Prioritas 1)

**Masalah awal:** `Pembayaran` adalah abstract class, tetapi `QRIS`, `Bank`, dan `COD` masih menggunakan `implements Pembayaran` dan signature method yang berbeda. Kelas-kelas tersebut tidak dapat dikompilasi jika dirujuk.

**Status:** Selesai — ketiga kelas kini `extends Pembayaran`, dan `service.PembayaranFactory` menggantikan anonymous class pada `Main`.

**Keputusan:** Ubah ketiga kelas menjadi subclass konkret `Pembayaran`, lalu hapus anonymous class pada `Main.buatPembayaranSementara()`.

```java
// QRIS.java
public class QRIS extends Pembayaran {
    public QRIS(String id) {
        super(id);
    }

    @Override
    public String getNamaMetode() {
        return "QRIS";
    }

    @Override
    public boolean prosesPembayaran(double jumlah) {
        return jumlah > 0;
    }
}
```

```java
// Bank.java
public class Bank extends Pembayaran {
    private final String idBank;

    public Bank(String id, String idBank) {
        super(id);
        this.idBank = idBank;
    }

    @Override
    public String getNamaMetode() {
        return "Transfer Bank";
    }

    @Override
    public boolean prosesPembayaran(double jumlah) {
        return jumlah > 0 && idBank != null && !idBank.isBlank();
    }
}
```

```java
// COD.java
public class COD extends Pembayaran {
    public COD(String id) {
        super(id);
    }

    @Override
    public String getNamaMetode() {
        return "COD";
    }

    @Override
    public boolean prosesPembayaran(double jumlah) {
        return jumlah > 0;
    }
}
```

**Dampak:** `Pembayaran` dapat digunakan secara polimorfik; GUI cukup memegang referensi `Pembayaran` dan memanggil `prosesPembayaran()` tanpa mengetahui kelas konkretnya. Ini memperkuat bukti abstraction, inheritance, dan polymorphism untuk penilaian.

### 9.2 Setup Maven & JavaFX

**Keputusan:** Gunakan Maven agar dependensi JavaFX dan Javadoc terkelola. Pertahankan struktur `src/` yang ada dengan mengatur `sourceDirectory`, sehingga tidak perlu memindahkan seluruh package ke `src/main/java`.

Contoh potongan `pom.xml`:

```xml
<properties>
  <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  <maven.compiler.release>17</maven.compiler.release>
  <javafx.version>21.0.5</javafx.version>
</properties>

<dependencies>
  <dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-controls</artifactId>
    <version>${javafx.version}</version>
  </dependency>
  <!-- Tambahkan javafx-fxml jika memakai FXML -->
</dependencies>

<build>
  <sourceDirectory>src</sourceDirectory>
  <resources>
    <resource>
      <directory>src</directory>
      <includes>
        <include>**/*.css</include>
        <include>**/*.fxml</include>
      </includes>
    </resource>
  </resources>
  <plugins>
    <plugin>
      <groupId>org.openjfx</groupId>
      <artifactId>javafx-maven-plugin</artifactId>
      <version>0.0.8</version>
      <configuration>
        <mainClass>app.Main</mainClass>
      </configuration>
    </plugin>
  </plugins>
</build>
```

**Catatan:**

- `mainClass` mengarah ke `app.Main`; `Main.main()` meluncurkan `gui.ArmoryApp` secara default dan tetap mendukung mode CLI melalui argumen `--cli`.
- Jika FXML digunakan, tambahkan dependensi `javafx-fxml` dan `FXMLLoader`. Implementasi saat ini membangun UI secara programatik, sehingga dependensi FXML belum diperlukan.
- Jika Maven tidak tersedia di lab, gunakan `run.sh` yang memakai JavaFX SDK/jar sistem dengan `--module-path ... --add-modules javafx.controls`.
- `pom.xml` pada repositori sudah memakai konfigurasi ini dan menyalin `src/gui/style.css` sebagai resource.

### 9.3 Struktur Package GUI

Struktur aktual:

```text
src/gui/
├── ArmoryApp.java       # extends javafx.application.Application, navigasi layar
├── LoginView.java       # layar login + akun demo
├── RegisterView.java    # registrasi customer
├── AdminView.java       # tab katalog & transaksi admin
├── CustomerView.java    # tab katalog, keranjang, status, riwayat
├── BarangDialog.java    # formulir tambah/edit barang
├── PaymentDialog.java   # pemilihan QRIS / Bank / COD
├── DialogUtil.java      # alert, konfirmasi, invoice, detail transaksi
├── UiKit.java           # header, kartu statistik, kolom tabel, badge
├── Formats.java         # format Rupiah dan tanggal Indonesia
├── Css.java             # pemuat stylesheet
└── style.css            # tema taktis gelap
```

**Aturan:**

- View tidak mengandung logika bisnis; view memanggil `AdminDriver`/`CustomerDriver` dan `AuthService`.
- Exception domain (`AuthException`, `DataNotFoundException`, `IllegalArgumentException`, `IllegalStateException`) ditangkap di view dan diterjemahkan menjadi dialog berbahasa Indonesia.
- `Formats` memusatkan format Rupiah dan tanggal agar konsisten.
- CSS dimuat sekali pada `Scene` utama dan diterapkan juga pada dialog.

### 9.4 Routing & Sesi

```java
// Di LoginController
try {
    Driver driver = app.login(username, password);
    if (driver instanceof AdminDriver admin) {
        showAdminDashboard(admin);
    } else if (driver instanceof CustomerDriver customer) {
        showCustomerDashboard(customer);
    } else {
        AlertUtil.error("Peran akun tidak dikenali.");
    }
} catch (AuthException e) {
    AlertUtil.error(e.getMessage());
}
```

- **Catatan implementasi:** `Main` sudah dipindahkan ke package `app` (`src/app/Main.java`), sehingga dapat diimpor oleh `gui.ArmoryApp`. Perintah CLI menjadi `javac -d out -sourcepath src src/app/Main.java` dan `java -cp out app.Main --cli`.
- `Main` tetap menjadi pemegang state aplikasi: `AuthService`, `ListBarang`, `List<Transaksi>`, `Akun`, dan `Driver`.
- Logout memanggil `app.logout()` lalu menampilkan `LoginView`.
- Gunakan satu `Stage` utama dan ganti root/scene; hindari membuka banyak window admin/customer sekaligus.
- Jangan menyimpan password di objek view atau log.

### 9.5 Perbaikan Validasi Keranjang

**Masalah:** `CustomerDriver.tambahKeKeranjang()` memeriksa `jumlah > stok`, tetapi belum memperhitungkan jumlah barang yang sudah ada di keranjang. Akibatnya, penambahan berulang dapat melebihi stok sampai checkout.

**Status:** Selesai — `Keranjang.ubahJumlah()` ditambahkan, `CustomerDriver.tambahKeKeranjang()` memvalidasi akumulasi, dan GUI memakai label **Jumlah**.

**Keputusan:**

1. Tambahkan method `Keranjang.ubahJumlah(String idBarang, int jumlah)` dengan validasi jumlah > 0.
2. Di `CustomerDriver.tambahKeKeranjang()`, hitung kuantitas yang sudah ada lalu bandingkan totalnya dengan stok katalog.
3. Di GUI, label kolom kuantitas adalah **"Jumlah"**, bukan "Stok", karena salinan `Barang` di keranjang memakai atribut `stok` sebagai jumlah.

Contoh validasi:

```java
int jumlahDiKeranjang = akun.getKeranjang().getBarang().stream()
        .filter(item -> item.getId().equalsIgnoreCase(idBarang))
        .mapToInt(Barang::getStok)
        .findFirst()
        .orElse(0);

if (jumlahDiKeranjang + jumlah > itemKatalog.getStok()) {
    throw new IllegalArgumentException(
            "Stok tidak mencukupi. Sisa stok: " + itemKatalog.getStok());
}
```

### 9.6 ID Generation

- **MVP:** pertahankan format `TRX-####`, `INV-####`, `CST-###` dengan static counter selama satu sesi.
- **Perbaikan Should:** inisialisasi counter dari data yang sudah ada (jika transaksi/akun dipersistenkan), atau gunakan kombinasi tanggal + counter, misalnya `TRX-20261206-0001`.
- **Jangan** menggunakan `System.currentTimeMillis()` sendirian untuk ID yang ditampilkan, karena formatnya panjang dan kurang ramah dibaca.
- Pastikan invoice dan transaksi tidak berbagi counter yang sama.

### 9.7 Persistensi

| Data | Prioritas | Media | Catatan |
| --- | --- | --- | --- |
| Katalog barang | Must | `data/barang.txt` | Baca saat startup; tulis setelah CRUD/checkout |
| Akun | Should | `data/akun.txt` (opsional) | Jika tidak, akun hasil registrasi hilang setelah restart |
| Transaksi | Should | `data/transaksi.txt` (opsional) | Diperlukan untuk riwayat lintas restart |
| Invoice | Should | Turunan transaksi | Dapat direkonstruksi dari transaksi |

**Saran penulisan aman:** tulis ke file sementara (`.tmp`), lalu pindahkan/replace ke file tujuan. Ini mengurangi risiko file katalog korup jika aplikasi berhenti saat menulis.

### 9.8 Javadoc & Pengujian

- Javadoc untuk `QRIS`, `Bank`, `COD`, `PembayaranFactory`, dan kelas GUI sudah dilengkapi.
- Pastikan seluruh kelas dan method publik memiliki `@param`, `@return`, dan `@throws` yang relevan.
- Jalankan `mvn javadoc:javadoc`; perbaiki warning/error sebelum freeze.
- Unit test JUnit 5 direkomendasikan untuk:
  - `AuthService.login()` dan `registrasiCustomer()`,
  - `Keranjang.tambahBarang()`, `hitungTotal()`, `kosongkan()`,
  - `ListBarang.muatDariFile()` dan `simpanKeFile()`,
  - `CustomerDriver.checkout()` dengan stub `Pembayaran`.
- Pengujian GUI dilakukan manual dengan tabel AT pada bagian 8.

### 9.9 Urutan Implementasi yang Disarankan

| Urutan | Pekerjaan | Estimasi | Gate |
| --- | --- | --- | --- |
| 1 | Perbaiki hierarki `Pembayaran` dan hapus anonymous factory | 30 menit | `javac`/Maven compile sukses |
| 2 | Tambahkan Maven, JavaFX, `gui.ArmoryApp`, layar login kosong | 2 jam | `mvn javafx:run` membuka jendela |
| 3 | Login, routing peran, logout | 2 jam | AT-01..04 |
| 4 | Dashboard admin + CRUD katalog | 3 jam | AT-05..08 |
| 5 | Katalog customer + keranjang | 3 jam | AT-09..12 |
| 6 | Checkout + pembayaran + transaksi pending | 3 jam | AT-13..16 |
| 7 | Daftar transaksi admin + terima + invoice | 2 jam | AT-17..19 |
| 8 | Riwayat customer + styling CSS | 2 jam | AT-20 |
| 9 | Pengujian, Javadoc, README, dokumentasi | 3 jam | AT-21..24 |

Total estimasi: ±20,5 jam kerja tim. Bagi berdasarkan layar/modul, bukan berdasarkan lapisan, agar setiap anggota memiliki deliverable yang jelas.

---

## 10. Lampiran

### 10.1 Akun Default

| Role | Username | Password | ID | Catatan |
| --- | --- | --- | --- | --- |
| Admin | `admin` | `admin123` | `ADM-001` | Kode otorisasi `AUTH-ALPHA-01` |
| Customer | `customer` | `cust123` | `CST-001` | Nomor lisensi `LIC-ID-2026-001` |

Akun tambahan hasil registrasi menggunakan ID `CST-###` berikutnya.

### 10.2 Katalog Pesan Error

| Pesan | Pemicu | Penanganan UI |
| --- | --- | --- |
| `Username dan password tidak boleh kosong.` | Login dengan field kosong | Inline/alert; fokus ke field kosong |
| `Username atau password salah.` | Kredensial tidak cocok | Alert error; tetap di login |
| `Username '...' sudah terdaftar.` | Registrasi username duplikat | Alert error; field username difokuskan |
| `Password minimal terdiri dari 4 karakter.` | Registrasi/ubah password | Inline error |
| `Barang dengan ID '...' tidak ditemukan.` | Edit/hapus/checkout barang hilang | Alert; segarkan tabel |
| `Stok tidak mencukupi. Sisa stok: ...` | Tambah ke keranjang melebihi stok | Alert; jumlah dikembalikan |
| `Keranjang masih kosong. Tambahkan barang sebelum checkout.` | Checkout keranjang kosong | Alert; tombol checkout nonaktif |
| `Stok '...' tidak mencukupi (tersisa ...).` | Checkout dengan stok berubah | Alert; keranjang tidak dikosongkan |
| `Pembayaran melalui ... gagal diproses.` | `prosesPembayaran` mengembalikan `false` | Alert; checkout dibatalkan |
| `Transaksi dengan ID '...' tidak ditemukan.` | Admin menerima ID tidak ada | Alert; segarkan tabel |
| `Transaksi '...' sudah pernah diterima.` | Penerimaan ganda | Alert; tombol terima nonaktif |
| `Harga barang tidak boleh negatif.` | Input harga negatif | Inline error; simpan ditolak |
| `Stok barang tidak boleh negatif.` | Input stok negatif | Inline error; simpan ditolak |
| `Jumlah pengurangan stok harus lebih dari 0.` | Operasi stok internal tidak valid | Alert; log teknis |
| `Pilihan metode pembayaran tidak valid.` | Metode tidak dipilih/tidak dikenal | Alert; kembali ke pilihan metode |

### 10.3 Format `data/barang.txt`

```text
# ID|Nama|Kategori|Kaliber|Harga|Stok
WPN-001|Glock 19 Gen5|Pistol|9x19mm|8500000|12
WPN-002|SIG Sauer P320|Pistol|9x19mm|9750000|8
WPN-003|Colt M4A1 Carbine|Rifle|5.56x45mm|24500000|5
WPN-004|Remington 870 Tactical|Shotgun|12 Gauge|13200000|7
WPN-005|HK MP5A3|SMG|9x19mm|28000000|4
WPN-006|Barrett M82A1|Sniper Rifle|.50 BMG|95000000|2
```

**Aturan parsing:**

1. Trim setiap baris.
2. Lewati baris kosong dan baris berawalan `#`.
3. Split dengan `\\|`; harus menghasilkan tepat 6 bagian.
4. Parse harga sebagai `double` dan stok sebagai `int`.
5. Jika parsing gagal, lewati baris dan catat peringatan; jangan hentikan aplikasi.
6. Simpan kembali dengan header yang sama dan format `%.0f` untuk harga.

### 10.4 Checklist Pengumpulan

- [ ] Source code lengkap di `src/`.
- [ ] `data/barang.txt` ada dan berisi katalog.
- [ ] `pom.xml` ada (jika Maven) dan build berhasil dari checkout bersih.
- [ ] README memuat cara build/run, akun default, dan link GitHub.
- [ ] `docs/PRD.md` dan `docs/SRS.md` ada.
- [ ] Javadoc HTML tersedia (opsional tetapi disarankan).
- [ ] Tidak ada folder `target/`, `out/`, `.idea/`, atau file `.class`.
- [ ] Zip diberi nama `ProjekPrakOOPKel1.zip`.
- [ ] Link GitHub dicantumkan di README dan Classroom.
- [ ] Submit sebelum **10 Desember 2026, 11.00**.
- [ ] Bukti kontribusi anggota terlihat di riwayat commit GitHub.

### 10.5 Checklist Review OOP

- [ ] **Abstraction:** `Akun`, `Driver`, dan `Pembayaran` adalah abstract class.
- [ ] **Interface:** `Authenticatable` dideklarasikan dan diimplementasikan oleh `Akun`.
- [ ] **Inheritance:** `Admin`/`Customer` extends `Akun`; `AdminDriver`/`CustomerDriver` extends `Driver`; `QRIS`/`Bank`/`COD` extends `Pembayaran`.
- [ ] **Polymorphism:** `Main.login()` mengembalikan `Driver`; method `tampilkanProfil()`, `getNamaMetode()`, dan `prosesPembayaran()` dipanggil melalui referensi abstrak/interface.
- [ ] **Encapsulation:** field private; getter/setter memvalidasi; list dikembalikan sebagai `unmodifiableList`.
- [ ] **Collection:** `ArrayList`, `HashMap`, `List` digunakan pada akun, katalog, keranjang, dan transaksi.
- [ ] **Exception:** `AuthException` dan `DataNotFoundException` digunakan; exception validasi ditangani di GUI.
- [ ] **Javadoc:** seluruh kelas/method publik terdokumentasi.
- [ ] **Class diagram:** struktur kelas sesuai lampiran soal; perbedaan didokumentasikan.

### 10.6 Perintah Build & Verifikasi

```bash
# 1. Kompilasi dan jalankan GUI
mvn clean javafx:run

# 2. Jalankan unit test (jika ada)
mvn clean test

# 3. Hasilkan Javadoc
mvn javadoc:javadoc

# 4. Verifikasi manual (opsional, tanpa Maven)
./run.sh
# Mode CLI:
./run.sh --cli
```

**Verifikasi akhir sebelum submit:**

1. Hapus folder `target/` dan `out/`.
2. Jalankan `mvn clean javafx:run` dari kondisi bersih.
3. Jalankan seluruh AT pada bagian 8.
4. Periksa `data/barang.txt` setelah CRUD/checkout.
5. Buat zip dan uji ekstrak di folder lain.
6. Unggah ke Classroom sebelum tenggat.

---

**Akhir dokumen.**
