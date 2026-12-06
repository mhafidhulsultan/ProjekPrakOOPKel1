# Product Requirements Document (PRD)
## Armory Marketplace — Marketplace Senjata Taktis Berbasis JavaFX

| Item | Keterangan |
| --- | --- |
| Nama produk | Armory Marketplace |
| Jenis produk | Aplikasi desktop simulasi belanja online |
| Platform | Desktop (JavaFX) |
| Bahasa pemrograman | Java (JDK 17+) |
| Kelompok | Kelompok 1 |
| Mata kuliah | Praktikum Pemrograman Berorientasi Objek (PBO) |
| Versi dokumen | 1.0 — Draft |
| Tanggal | 6 Desember 2026 |
| Tenggat UAS | 10 Desember 2026, pukul 11.00 |
| Status | Menunggu review kelompok |
| Dokumen terkait | [`SRS`](SRS.md), [`README`](../README.md), [`finalexam.md`](../finalexam.md) |

> **Catatan akademik:** Seluruh data, nama produk, dan transaksi dalam aplikasi ini bersifat fiktif dan hanya digunakan untuk memenuhi tugas UAS Praktikum PBO. Aplikasi tidak melakukan penjualan senjata api nyata dan tidak terhubung ke payment gateway sungguhan.

---

## 1. Ringkasan Produk

**Armory Marketplace** adalah aplikasi desktop berbasis **JavaFX** yang mensimulasikan sistem perbelanjaan online bertema toko perlengkapan taktis. Aplikasi memiliki dua peran pengguna:

- **Admin** mengelola katalog barang (tambah, edit, hapus), melihat transaksi masuk, dan menerima transaksi pelanggan.
- **Customer** melihat katalog, memasukkan barang ke keranjang, melakukan checkout, memilih metode pembayaran, dan melihat riwayat belanja berupa invoice setelah transaksi diterima admin.

Produk ini merupakan kelanjutan dari backend CLI yang sudah ada di repositori. Fokus rilis UAS adalah **mengganti antarmuka utama menjadi JavaFX**, merapikan hierarki pembayaran, dan memastikan seluruh alur pada soal UAS dapat didemonstrasikan dari awal sampai akhir.

### 1.1 Visi Produk

> Dalam empat hari, Kelompok 1 menghasilkan aplikasi marketplace JavaFX yang memenuhi seluruh kebutuhan wajib soal, lulus seluruh skenario penerimaan, mudah dipresentasikan, dan menunjukkan penerapan konsep OOP secara nyata.

### 1.2 Mengapa JavaFX

- Soal UAS mewajibkan antarmuka **GUI**; JavaFX memberikan tampilan yang lebih modern dibanding Swing.
- JavaFX mendukung **CSS**, **TableView**, **Dialog**, dan **Alert** yang cocok untuk kebutuhan admin dan customer.
- JavaFX 21 LTS berjalan di atas JDK 17+ sehingga relatif aman untuk lingkungan laboratorium.
- Pemisahan tampilan dan logika domain dapat dipertahankan: kelas `model`, `driver`, dan `service` yang sudah ada tetap dipakai, sedangkan `gui` menjadi lapisan presentasi.

---

## 2. Latar Belakang & Masalah

Soal UAS meminta sistem perbelanjaan online berbasis Java dengan GUI, autentikasi dua peran, pengelolaan barang oleh admin, transaksi pelanggan, pemilihan metode pembayaran, dan invoice. Saat ini repositori sudah memiliki:

- model domain dan logika bisnis yang lengkap,
- layanan autentikasi berbasis peran,
- antarmuka CLI untuk demonstrasi alur,
- katalog barang pada `data/barang.txt`.

Temuan awal yang menjadi dasar rilis ini (status per 6 Desember 2026):

1. **GUI belum ada.** Folder `src/gui` masih kosong, sedangkan soal mewajibkan GUI. **Status: selesai** — GUI JavaFX sudah tersedia di `src/gui`.
2. **Kelas pembayaran tidak konsisten.** `QRIS`, `Bank`, dan `COD` masih ditulis sebagai implementasi interface, sedangkan `Pembayaran` adalah abstract class. **Status: selesai** — ketiganya kini `extends Pembayaran` dan dibuat melalui `PembayaranFactory`.
3. **Belum ada build tool.** Proyek masih dikompilasi manual dengan `javac`. **Status: selesai sebagian** — `pom.xml` dan `run.sh` tersedia; Maven bersifat opsional.
4. **Belum ada dokumen acuan.** Tanpa PRD dan SRS, prioritas pekerjaan berisiko tidak konsisten. **Status: selesai** — PRD dan SRS sudah dibuat.
5. **Waktu terbatas.** Tenggat pengumpulan adalah 10 Desember 2026 pukul 11.00, sehingga lingkup harus dikunci dan fitur "nice to have" tidak boleh mengorbankan fitur wajib.

PRD ini menetapkan **apa yang dibangun dan mengapa**, sedangkan rincian perilaku sistem ada di [`SRS.md`](SRS.md).

---

## 3. Tujuan & Metrik Keberhasilan

| ID | Tujuan | Metrik | Target | Cara Verifikasi |
| --- | --- | --- | --- | --- |
| G1 | Memenuhi seluruh kebutuhan wajib soal UAS | Persentase kebutuhan fungsional prioritas **Must** yang terimplementasi | 100% | Matriks keterlacakan SRS + demo |
| G2 | Memaksimalkan nilai source code | Skor kriteria OOP (abstraction, interface, inheritance, polymorphism, encapsulation, collection, exception) | 30/30 | Code review + checklist SRS |
| G3 | Lulus presentasi | Skor presentasi | 50/50 | Demo script + gladi bersih |
| G4 | Dokumentasi lengkap | Skor dokumentasi dan kerapian | 10/10 | Javadoc, README, PRD, SRS |
| G5 | Pengumpulan tepat waktu | Waktu submit di Classroom | Sebelum 10 Des 2026, 11.00 | Timestamp Classroom |
| G6 | Kualitas alur utama | Skenario penerimaan yang lulus | 100% | Tabel AT pada SRS |

**North star metric:** satu alur lengkap **login customer → pilih barang → keranjang → checkout → pilih pembayaran → admin menerima transaksi → invoice muncul di riwayat customer** berjalan tanpa error pada aplikasi JavaFX.

---

## 4. Pengguna & Stakeholder

| Peran | Deskripsi | Kebutuhan utama | Titik nyeri saat ini |
| --- | --- | --- | --- |
| **Admin** | Pengelola katalog dan persetujuan transaksi | CRUD barang cepat, melihat antrean transaksi, menerbitkan invoice | Harus mengetik menu CLI; tidak ada tabel/visual feedback |
| **Customer** | Pembeli yang memiliki akun dan lisensi fiktif | Melihat katalog, mengatur keranjang, checkout, memilih pembayaran, melihat riwayat | Alur CLI kurang intuitif; tidak ada tampilan katalog yang menarik |
| **Dosen / Asisten** | Evaluator tugas UAS | Memverifikasi seluruh requirement soal dan konsep OOP | Perlu melihat bukti implementasi dengan cepat saat presentasi |
| **Tim Kelompok 1** | Pengembang dan penyusun laporan | Lingkup jelas, pembagian tugas, kriteria selesai | Waktu singkat, risiko merge conflict, setup JavaFX |

### 4.1 Persona Ringkas

**Raka — Admin Gudang (24 tahun).** Ingin menambah stok senjata baru dan menyetujui pesanan tanpa banyak klik. Ia peduli pada kejelasan status transaksi dan bukti invoice.

**Budi — Customer (21 tahun).** Ingin menjelajahi katalog, membandingkan harga, memasukkan beberapa barang ke keranjang, lalu checkout dengan metode favoritnya. Ia ingin melihat riwayat pembelian setelah admin menyetujui pesanan.

**Evaluator — Dosen/Asisten.** Ingin melihat bahwa aplikasi memenuhi alur soal, menggunakan GUI, dan menerapkan abstraction, interface, inheritance, polymorphism, encapsulation, collection, serta exception dengan benar.

---

## 5. Lingkup Produk

### 5.1 In Scope — MVP (Must)

- Login untuk dua peran: **Admin** dan **Customer**.
- Routing otomatis ke dashboard sesuai peran.
- Logout dan kembali ke layar login.
- Admin: melihat katalog, menambah, mengedit, dan menghapus barang.
- Admin: melihat seluruh transaksi dan menerima transaksi yang masih pending.
- Customer: melihat katalog dan mencari barang.
- Customer: menambah barang ke keranjang, melihat keranjang, mengubah jumlah, dan menghapus item.
- Customer: checkout dengan validasi stok dan keranjang tidak kosong.
- Customer: memilih metode pembayaran **QRIS**, **Transfer Bank**, atau **COD**.
- Invoice otomatis diterbitkan saat admin menerima transaksi dan masuk ke riwayat customer.
- Katalog dimuat dari dan disimpan ke `data/barang.txt`.
- Antarmuka utama menggunakan **JavaFX** (bukan Swing).
- Validasi input dan penanganan error yang informatif.
- Javadoc untuk kelas dan method publik.
- Dokumentasi README, PRD, dan SRS.

### 5.2 Should — Dikerjakan Jika Waktu Memungkinkan

- Registrasi customer baru dari layar login.
- Filter transaksi pending/ diterima pada dashboard admin.
- Pencarian barang berdasarkan nama atau kategori.
- Persistensi akun dan transaksi ke file sehingga bertahan setelah restart.
- Ekspor atau cetak invoice ke file teks/PDF.
- Unit test domain dengan JUnit 5.
- Tema visual konsisten dengan CSS dan dukungan keyboard navigation.

### 5.3 Could — Di Luar Target Utama

- Gambar produk pada katalog.
- Mode gelap/terang yang dapat dipilih pengguna.
- Penyimpanan berbasis SQLite.
- Hashing password.
- Notifikasi atau suara saat transaksi masuk.

### 5.4 Out of Scope — Tidak Dikerjakan

- Payment gateway nyata (Midtrans, Xendit, dan sejenisnya).
- Penjualan atau verifikasi senjata api nyata.
- Pengiriman, kurir, dan pelacakan logistik.
- Multi-admin, multi-cabang, atau pengguna konkuren.
- Aplikasi web atau mobile.
- Integrasi database server (MySQL/PostgreSQL).
- Fitur diskon, kupon, atau loyalitas pelanggan.

> **Catatan tentang "database":** Soal meminta file teks katalog yang terkoneksi dengan sistem. Pada proyek ini, `data/barang.txt` berperan sebagai sumber data katalog yang dibaca dan ditulis oleh aplikasi. Tidak ada database server terpisah.

### 5.5 Prioritas MoSCoW

| Prioritas | Arti | Contoh |
| --- | --- | --- |
| **Must** | Wajib selesai sebelum pengumpulan | Login, CRUD admin, checkout, invoice, GUI JavaFX |
| **Should** | Penting, dikerjakan setelah Must | Registrasi, pencarian, persistensi akun/transaksi |
| **Could** | Nice to have | Gambar produk, SQLite, hashing password |
| **Won't** | Tidak dikerjakan pada rilis ini | Payment gateway nyata, pengiriman, aplikasi web |

---

## 6. Alur Pengguna Utama

Alur berikut adalah alur wajib yang harus dapat didemonstrasikan pada presentasi.

```mermaid
flowchart TD
    A[Buka Aplikasi] --> B[Layar Login]
    B -->|Kredensial valid| C{Role?}
    B -->|Kredensial salah| B
    C -->|Admin| D[Dashboard Admin]
    C -->|Customer| E[Dashboard Customer]
    D --> F[Lihat Katalog]
    F --> G[Tambah / Edit / Hapus Barang]
    D --> H[Lihat Transaksi]
    H --> I[Terima Transaksi]
    I --> J[Invoice Terbit]
    E --> K[Lihat / Cari Katalog]
    K --> L[Tambah ke Keranjang]
    L --> M[Kelola Keranjang]
    M --> N[Checkout]
    N --> O[Pilih Metode Pembayaran]
    O --> P[Transaksi Menunggu Persetujuan]
    P --> H
    J --> Q[Riwayat Belanja Customer]
    D --> R[Logout]
    E --> R
    R --> B
```

### 6.1 Alur End-to-End (Sesuai Soal)

1. Pengguna membuka aplikasi dan melihat layar login.
2. Pengguna login sebagai **Customer**.
3. Customer melihat daftar barang yang dijual.
4. Customer memasukkan satu atau beberapa barang ke keranjang.
5. Customer melakukan checkout dari isi keranjang.
6. Customer memilih metode pembayaran (QRIS, Transfer Bank, atau COD).
7. Sistem membuat transaksi berstatus **menunggu persetujuan** dan mengurangi stok.
8. Customer logout, lalu **Admin** login.
9. Admin melihat transaksi yang masuk dan menerima transaksi tersebut.
10. Sistem mencetak invoice dan menambahkannya ke riwayat belanja customer.
11. Customer login kembali dan melihat invoice pada halaman riwayat belanja.

### 6.2 Alur Admin

1. Login sebagai admin.
2. Melihat katalog pada tabel.
3. Menambah barang baru melalui form.
4. Mengedit barang yang sudah ada.
5. Menghapus barang dengan dialog konfirmasi.
6. Membuka daftar transaksi.
7. Menerima transaksi pending dan melihat invoice.
8. Logout.

### 6.3 Alur Customer

1. Login sebagai customer.
2. Melihat dan mencari barang.
3. Menambahkan barang ke keranjang dengan jumlah tertentu.
4. Mengubah jumlah atau menghapus item dari keranjang.
5. Checkout dan memilih metode pembayaran.
6. Melihat status transaksi (menunggu persetujuan).
7. Setelah admin menerima, membuka riwayat belanja dan melihat invoice.
8. Logout.

---

## 7. Kebutuhan Fungsional (Epics)

Kebutuhan di bawah ini adalah ringkasan produk. Definisi rinci, aktor, prasyarat, dan kriteria penerimaan per ID ada di [`SRS.md`](SRS.md) bagian 3.

### 7.1 Epic AUTH — Autentikasi & Sesi

| ID | User Story | Prioritas | Kriteria Penerimaan Ringkas |
| --- | --- | --- | --- |
| US-AUTH-01 | Sebagai pengguna, saya ingin login dengan username dan password agar hanya pengguna terdaftar yang dapat mengakses sistem. | Must | Kredensial valid membuka dashboard; kredensial salah menampilkan pesan error dan tetap di layar login. |
| US-AUTH-02 | Sebagai sistem, saya ingin mengarahkan pengguna ke dashboard sesuai peran agar fitur yang tampil relevan. | Must | Admin masuk ke dashboard admin; customer masuk ke dashboard customer. |
| US-AUTH-03 | Sebagai pengguna, saya ingin logout agar sesi berakhir dengan aman. | Must | Sesi dihapus dan layar login ditampilkan kembali. |
| US-AUTH-04 | Sebagai calon customer, saya ingin mendaftar akun baru agar dapat berbelanja. | Should | Username unik, password minimal 4 karakter, nomor lisensi tersimpan. |
| US-AUTH-05 | Sebagai sistem, saya ingin membatasi akses fitur berdasarkan peran agar customer tidak dapat membuka fitur admin. | Must | Aksi admin hanya tersedia untuk admin, baik di UI maupun controller. |

### 7.2 Epic CAT — Manajemen Katalog Admin

| ID | User Story | Prioritas | Kriteria Penerimaan Ringkas |
| --- | --- | --- | --- |
| US-CAT-01 | Sebagai admin, saya ingin melihat seluruh barang agar dapat memantau stok dan harga. | Must | Tabel menampilkan ID, nama, kategori, kaliber, harga, dan stok. |
| US-CAT-02 | Sebagai admin, saya ingin menambah barang baru agar katalog tetap lengkap. | Must | Barang baru muncul di tabel, tersimpan di memori dan `data/barang.txt`; ID duplikat ditolak. |
| US-CAT-03 | Sebagai admin, saya ingin mengedit barang agar harga/stok dapat diperbarui. | Must | Perubahan tersimpan dan langsung terlihat oleh customer. |
| US-CAT-04 | Sebagai admin, saya ingin menghapus barang agar katalog tidak berisi data usang. | Must | Dialog konfirmasi muncul; setelah dihapus, barang hilang dari tabel dan file. |
| US-CAT-05 | Sebagai admin, saya ingin validasi input agar data katalog tetap konsisten. | Must | Harga dan stok tidak boleh negatif; field wajib tidak boleh kosong. |

### 7.3 Epic TRX — Transaksi Admin

| ID | User Story | Prioritas | Kriteria Penerimaan Ringkas |
| --- | --- | --- | --- |
| US-TRX-01 | Sebagai admin, saya ingin melihat semua transaksi agar dapat memantau pesanan. | Must | Tabel menampilkan ID transaksi, tanggal, customer, metode, total, dan status. |
| US-TRX-02 | Sebagai admin, saya ingin menerima transaksi agar pesanan diproses. | Must | Status berubah menjadi diterima dan invoice diterbitkan. |
| US-TRX-03 | Sebagai admin, saya ingin sistem menolak penerimaan ganda agar invoice tidak dobel. | Must | Transaksi yang sudah diterima tidak dapat diterima lagi; pesan error jelas. |
| US-TRX-04 | Sebagai admin, saya ingin memfilter transaksi pending agar antrean mudah dilihat. | Should | Filter menampilkan hanya transaksi yang belum diterima. |

### 7.4 Epic SHOP — Belanja Customer

| ID | User Story | Prioritas | Kriteria Penerimaan Ringkas |
| --- | --- | --- | --- |
| US-SHOP-01 | Sebagai customer, saya ingin melihat katalog agar dapat memilih barang. | Must | Daftar barang tampil dengan harga dan stok terkini. |
| US-SHOP-02 | Sebagai customer, saya ingin mencari barang berdasarkan nama/kategori agar cepat menemukan produk. | Should | Hasil pencarian sesuai kata kunci; kosong jika tidak ada. |
| US-SHOP-03 | Sebagai customer, saya ingin menambahkan barang ke keranjang agar dapat membeli lebih dari satu item. | Must | Jumlah > 0 dan tidak melebihi stok; barang yang sama diakumulasi. |
| US-SHOP-04 | Sebagai customer, saya ingin melihat dan mengubah keranjang agar dapat mengatur belanja. | Must | Subtotal dan total dihitung ulang; item dapat diubah jumlahnya atau dihapus. |
| US-SHOP-05 | Sebagai customer, saya ingin checkout agar pesanan dikirim ke admin. | Must | Keranjang kosong ditolak; stok divalidasi; stok berkurang; keranjang dikosongkan; transaksi masuk antrean admin. |
| US-SHOP-06 | Sebagai customer, saya ingin memilih metode pembayaran agar sesuai preferensi. | Must | QRIS, Transfer Bank, dan COD tersedia; metode yang dipilih tercatat pada transaksi. |
| US-SHOP-07 | Sebagai customer, saya ingin melihat riwayat belanja agar dapat mengakses invoice. | Must | Invoice hanya muncul setelah admin menerima transaksi dan hanya milik customer yang login. |

### 7.5 Epic PAY — Pembayaran

| ID | User Story | Prioritas | Kriteria Penerimaan Ringkas |
| --- | --- | --- | --- |
| US-PAY-01 | Sebagai sistem, saya ingin setiap metode pembayaran menjadi subclass `Pembayaran` agar polymorphism benar-benar diterapkan. | Must | `QRIS`, `Bank`, dan `COD` meng-extend `Pembayaran` dan mengimplementasikan `getNamaMetode()` serta `prosesPembayaran()`. |
| US-PAY-02 | Sebagai customer, saya ingin melihat ringkasan total dan metode sebelum konfirmasi agar tidak salah bayar. | Must | Dialog checkout menampilkan item, total, dan metode yang dipilih. |
| US-PAY-03 | Sebagai sistem, saya ingin menangani kegagalan pembayaran tanpa mengubah stok/keranjang. | Must | Jika pembayaran gagal, checkout dibatalkan dan state tidak berubah. |
| US-PAY-04 | Sebagai sistem, saya ingin ID pembayaran unik agar transaksi dapat dilacak. | Should | Setiap transaksi memiliki ID pembayaran yang berbeda. |

### 7.6 Epic INV — Invoice & Riwayat

| ID | User Story | Prioritas | Kriteria Penerimaan Ringkas |
| --- | --- | --- | --- |
| US-INV-01 | Sebagai admin, saya ingin invoice tercetak saat transaksi diterima agar customer mendapat bukti. | Must | Invoice memuat ID invoice, ID transaksi, tanggal, customer, metode, rincian item, dan total. |
| US-INV-02 | Sebagai customer, saya ingin invoice masuk ke riwayat belanja agar dapat dilihat kembali. | Must | Invoice muncul di halaman riwayat customer terkait. |
| US-INV-03 | Sebagai customer, saya ingin melihat detail invoice agar dapat memeriksa pembelian. | Must | Dialog/detail invoice dapat dibuka dari riwayat. |

### 7.7 Epic UI — Antarmuka JavaFX

| ID | User Story | Prioritas | Kriteria Penerimaan Ringkas |
| --- | --- | --- | --- |
| US-UI-01 | Sebagai pengguna, saya ingin antarmuka grafis yang modern agar aplikasi mudah digunakan. | Must | Seluruh layar utama menggunakan JavaFX; tidak ada jendela Swing. |
| US-UI-02 | Sebagai pengguna, saya ingin navigasi yang jelas agar tidak tersesat. | Must | Sidebar/menu, header pengguna, tombol logout, dan judul halaman konsisten. |
| US-UI-03 | Sebagai pengguna, saya ingin umpan balik atas setiap aksi agar tahu hasilnya. | Must | Alert sukses/error dan dialog konfirmasi untuk aksi destruktif. |
| US-UI-04 | Sebagai pengguna, saya ingin tampilan yang rapi dan responsif agar nyaman di layar laboratorium. | Should | Layout dapat di-resize minimal 1280×720; CSS konsisten. |

---

## 8. Kebutuhan Non-Fungsional Ringkas

Rincian dan ID ada di SRS bagian 5.

| Kategori | Kebutuhan | Target |
| --- | --- | --- |
| Kinerja | Waktu mulai aplikasi dan respons aksi lokal | Startup ≤ 5 detik; aksi ≤ 1 detik untuk katalog ≤ 1.000 barang |
| Usability | Bahasa dan format | Seluruh teks UI dalam Bahasa Indonesia; harga format Rupiah |
| Reliability | Ketahanan terhadap input/file tidak valid | Aplikasi tidak crash; error ditampilkan sebagai alert |
| Konsistensi data | Checkout dan penerimaan transaksi | Tidak ada stok/keranjang/status yang berubah setengah jalan |
| Portabilitas | Sistem operasi dan runtime | Windows/Linux/macOS dengan JDK 17+ dan JavaFX 21 |
| Maintainability | Struktur kode | Package jelas, Javadoc publik, tidak ada duplikasi logika bisnis |
| Security | Kontrol akses dan kredensial | Pengecekan peran di controller; password tidak ditampilkan/di-log |
| Dokumentasi | Kelengkapan | README, PRD, SRS, Javadoc HTML |
| Kepatuhan OOP | Kriteria penilaian source code | Abstraction, interface, inheritance, polymorphism, encapsulation, collection, exception |
| Aksesibilitas | Kontras dan navigasi | Kontras teks memadai; fokus keyboard terlihat |

---

## 9. Pengalaman Pengguna & Desain GUI

### 9.1 Peta Layar

```mermaid
flowchart LR
    Login[Login / Registrasi] --> AdminDash[Dashboard Admin]
    Login --> CustDash[Dashboard Customer]
    AdminDash --> CatalogAdmin[Kelola Katalog]
    AdminDash --> TrxAdmin[Kelola Transaksi]
    TrxAdmin --> InvoiceDlg[Dialog Invoice]
    CustDash --> CatalogCust[Katalog Barang]
    CustDash --> Cart[Keranjang]
    Cart --> Checkout[Checkout]
    Checkout --> PayDlg[Pilih Pembayaran]
    CustDash --> History[Riwayat Belanja]
    History --> InvoiceDlg
```

### 9.2 Prinsip Desain

1. **Konsisten.** Sidebar, header, tombol, dan tabel memiliki gaya yang sama di seluruh layar.
2. **Hierarki visual jelas.** Aksi utama (Checkout, Terima Transaksi, Simpan) menonjol; aksi destruktif (Hapus) diberi warna bahaya.
3. **Umpan balik langsung.** Setiap aksi memberi alert sukses/error; aksi destruktif meminta konfirmasi.
4. **Minimal klik.** Admin dapat menerima transaksi dari tabel tanpa berpindah halaman; customer dapat checkout dari keranjang.
5. **Bahasa Indonesia.** Label, pesan error, dan konfirmasi menggunakan istilah yang dipahami pengguna.
6. **Format Rupiah.** Harga dan total ditampilkan dengan pemisah ribuan, misalnya `Rp 8.500.000`.
7. **Aman dari kesalahan.** Tombol aksi dinonaktifkan saat tidak relevan (misalnya checkout saat keranjang kosong).

### 9.3 Tema Visual

- **Gaya:** dark tactical, bersih, kontras tinggi.
- **Palet:**
  - Latar utama: `#0D1117`
  - Permukaan/card: `#151B24`
  - Garis/border: `#2A3547`
  - Aksen: `#D9A441` (amber)
  - Teks utama: `#E6EDF3`
  - Teks sekunder: `#8B98A9`
  - Bahaya: `#F85149`
  - Sukses: `#3FB950`
- **Tipografi:** font sistem 12–14 px untuk isi, 20–24 px untuk judul halaman, dan 34 px untuk brand login.
- **Komponen JavaFX:** `BorderPane` untuk layout utama, `TableView` untuk katalog/transaksi, `Dialog`/`Alert` untuk konfirmasi dan error, `ComboBox` untuk metode pembayaran, `Spinner` untuk jumlah barang.
- **CSS:** satu file `src/gui/style.css` yang dimuat oleh `Scene` dan dialog agar gaya konsisten.

### 9.4 Peran JavaFX dalam Arsitektur

- `gui.ArmoryApp` extends `javafx.application.Application` sebagai entry point GUI.
- `Main` tetap menjadi pemegang state aplikasi (`AuthService`, `ListBarang`, `List<Transaksi>`, sesi `Akun`, `Driver`).
- Layar GUI memanggil method domain pada `Main`, `AdminDriver`, dan `CustomerDriver`; tidak menaruh logika bisnis di view JavaFX.
- Setelah login, GUI melakukan routing berdasarkan tipe `Driver` yang dikembalikan (`AdminDriver` atau `CustomerDriver`).
- CLI lama dipertahankan sebagai mode demo/pengujian melalui `--cli`, tetapi bukan antarmuka utama.

---

## 10. Rencana Rilis & Milestone

Tenggat pengumpulan: **Kamis, 10 Desember 2026, pukul 11.00** (sebelum masuk lab). Rencana ini agresif; fitur **Should** hanya dikerjakan jika milestone **Must** sudah aman.

| Tanggal | Fokus | Output | Gate / Kriteria Lulus |
| --- | --- | --- | --- |
| **6 Des 2026** | Finalisasi PRD/SRS, perbaikan hierarki `Pembayaran`, setup Maven + JavaFX, kerangka layar login | Dokumen disetujui; `mvn javafx:run` menampilkan layar login | Proyek JavaFX berjalan; `QRIS`/`Bank`/`COD` meng-extend `Pembayaran` |
| **7 Des 2026** | Login/registrasi, dashboard admin, CRUD katalog admin | Admin dapat menambah/edit/hapus barang dari GUI | AT-01..08 lulus |
| **8 Des 2026** | Katalog customer, keranjang, checkout, pemilihan pembayaran, daftar transaksi admin | Alur customer → admin berjalan end-to-end | AT-09..17 lulus |
| **9 Des 2026** | Invoice, riwayat, styling CSS, validasi, Javadoc, pengujian penerimaan, README | Release candidate | Semua AT lulus; Javadoc terbangun |
| **10 Des 2026** | Freeze fitur, paket zip, verifikasi di lingkungan bersih, submit | Zip + link GitHub dikumpulkan | Submit sebelum 11.00 |

### 10.1 Aturan Freeze

- **9 Desember 2026, 20.00:** tidak ada lagi fitur baru; hanya perbaikan bug dan dokumentasi.
- **10 Desember 2026, 08.00:** build final dibekukan; tidak ada perubahan source code.
- Perubahan setelah freeze hanya boleh berupa perbaikan kritis yang disetujui seluruh anggota.

---

## 11. Risiko & Mitigasi

| Risiko | Dampak | Probabilitas | Mitigasi |
| --- | --- | --- | --- |
| Setup JavaFX gagal di komputer lab | Tinggi | Sedang | Gunakan Maven + `javafx-maven-plugin`; uji di lingkungan menyerupai lab pada 6–7 Des; siapkan screenshot/video demo sebagai cadangan |
| Kelas `QRIS`/`Bank`/`COD` tidak kompatibel dengan `Pembayaran` | Tinggi | Tinggi (sudah terjadi) | Perbaiki di hari pertama; jadikan gate sebelum GUI checkout |
| Waktu 4 hari tidak cukup | Tinggi | Tinggi | Kunci scope Must; fitur Should ditunda; freeze 9 Des |
| Merge conflict antaranggota | Sedang | Sedang | Branch per fitur, commit kecil, PR sebelum merge, bagi file per layar |
| Data akun/transaksi hilang setelah restart | Sedang | Tinggi | Demo dalam satu sesi; dokumentasikan batasan; persistensi file sebagai Should |
| File `barang.txt` korup saat penyimpanan | Sedang | Rendah | Validasi sebelum simpan; buat backup otomatis; tangani `IOException` |
| Presentasi kacau atau melebihi waktu | Tinggi | Sedang | Gladi bersih dengan timer; pembagian speaker; siapkan backup screenshot |
| Anggota tidak berkontribusi | Sedang | Sedang | Pembagian tugas jelas; commit GitHub sebagai bukti; evaluasi internal |
| Perbedaan persepsi dengan class diagram soal | Tinggi | Rendah | Cocokkan kelas dengan diagram pada lampiran soal sebelum freeze |

---

## 12. Status Implementasi Saat Ini

Legenda: ✅ selesai, 🟡 sebagian, 🔴 belum/rusak.

| Area | Status | Bukti | Gap / Tindakan |
| --- | --- | --- | --- |
| Model domain | ✅ | `src/model/*` | Pastikan sesuai class diagram soal |
| Autentikasi & akun | ✅ | `src/service/AuthService.java` | In-memory; layar login dan registrasi JavaFX tersedia |
| Logika admin | ✅ | `src/driver/AdminDriver.java` | Panel admin JavaFX tersedia |
| Logika customer | ✅ | `src/driver/CustomerDriver.java` | Panel customer JavaFX tersedia |
| Katalog file | ✅ | `src/model/ListBarang.java`, `data/barang.txt` | Penulisan atomik dan validasi baris sudah ditambahkan; backup otomatis belum |
| CLI | ✅ | `src/app/Main.java` | GUI menjadi default; CLI tersedia via `./run.sh --cli` |
| GUI JavaFX | ✅ | `src/gui/*` | Login, registrasi, panel admin, panel customer, dialog pembayaran, dan invoice |
| Kelas pembayaran konkret | ✅ | `QRIS.java`, `Bank.java`, `COD.java`, `PembayaranFactory.java` | Hierarki sudah benar dan dipakai GUI |
| Build tool | ✅ | `pom.xml`, `run.sh` | Maven opsional; script memakai OpenJFX sistem |
| Pengujian | 🟡 | Uji manual alur end-to-end | Unit test otomatis belum ada |
| Javadoc | ✅ | Seluruh kelas publik dan GUI | Generate HTML sebelum submit |
| Dokumentasi | ✅ | `README.md`, `docs/PRD.md`, `docs/SRS.md` | Sinkron dengan implementasi |

### 12.1 Temuan Teknis Penting

1. **Hierarki pembayaran.** `Pembayaran` adalah abstract class dengan `getNamaMetode()` dan `prosesPembayaran(double): boolean`, sedangkan `QRIS`, `Bank`, dan `COD` dahulu memakai `implements Pembayaran` serta signature yang berbeda. **Sudah diperbaiki:** ketiganya kini `extends Pembayaran` dan dapat dirujuk secara polimorfik.
2. **Factory sementara.** `Main.buatPembayaranSementara()` dahulu membuat anonymous class `Pembayaran`. **Sudah diperbaiki:** `PembayaranFactory` membuat `QRIS`, `Bank`, atau `COD` secara konkret.
3. **Kuantitas keranjang.** `Keranjang` menyimpan salinan `Barang` dan memakai atribut `stok` sebagai jumlah item. **Sudah diperbaiki:** GUI memberi label "Jumlah" dan `CustomerDriver` memvalidasi akumulasi terhadap stok katalog.
4. **Persistensi terbatas.** Hanya katalog yang tersimpan ke file. Akun, transaksi, dan invoice hilang saat aplikasi ditutup. Untuk demo UAS, alur dalam satu sesi masih dapat diterima; persistensi tambahan berstatus Should.
5. **ID counter.** `TRX-####` dan `INV-####` menggunakan static counter yang reset setiap JVM. Untuk demo satu sesi aman, tetapi dapat menghasilkan ID duplikat setelah restart. Solusi: scan data yang ada atau gunakan timestamp/UUID sebagai fallback.
6. **Kontrol akses.** `AuthService.memilikiAkses()` kini dipakai oleh panel admin/customer sebelum operasi CRUD, checkout, dan penerimaan transaksi.
7. **Default package.** `Main` sudah dipindahkan ke package `app` (`src/app/Main.java`) sehingga dapat diimpor oleh `gui.ArmoryApp`.

---

## 13. Definisi Selesai & Checklist Pengumpulan

### 13.1 Definition of Done (DoD)

Rilis UAS dinyatakan selesai jika:

- [ ] Seluruh kebutuhan fungsional **Must** terimplementasi dan dapat didemonstrasikan.
- [ ] Aplikasi berjalan melalui `mvn javafx:run` (atau perintah setara yang terdokumentasi).
- [ ] Tidak ada error kompilasi; tidak ada stack trace yang muncul ke pengguna.
- [ ] Seluruh skenario penerimaan **AT-01..AT-24** pada SRS lulus.
- [ ] Alur end-to-end pada bagian 6 berjalan tanpa intervensi manual di luar UI.
- [ ] Perubahan katalog tersimpan di `data/barang.txt` dan terbaca setelah restart.
- [ ] `mvn javadoc:javadoc` berhasil tanpa error.
- [ ] README memuat cara menjalankan, akun default, dan tautan dokumentasi.
- [ ] PRD dan SRS sudah direview dan di-commit.
- [ ] Demo presentasi sudah dilatih minimal satu kali.
- [ ] Zip dan link GitHub sudah diunggah ke Classroom sebelum tenggat.

### 13.2 Checklist Paket Pengumpulan

Isi zip yang dikumpulkan:

```text
ProjekPrakOOPKel1/
├── src/                  # seluruh source code Java + resource JavaFX
├── data/
│   └── barang.txt        # file katalog yang terkoneksi dengan aplikasi
├── docs/
│   ├── PRD.md
│   └── SRS.md
├── pom.xml               # jika menggunakan Maven
├── README.md             # cara build/run, akun default, link GitHub
└── (opsional) javadoc/   # HTML Javadoc
```

Aturan paket:

- Jangan sertakan `.class`, `out/`, `target/`, `.idea/`, atau file IDE lain.
- Pastikan `data/barang.txt` ada dan dapat ditulis.
- Cantumkan link GitHub pada README dan/atau kolom pengumpulan Classroom.
- Beri nama zip dengan format `ProjekPrakOOPKel1.zip`.
- Unggah sebelum **10 Desember 2026, 11.00**.

### 13.3 Kolaborasi GitHub

- Setiap anggota bekerja pada branch fitur, misalnya `feat/gui-login`, `feat/gui-admin-katalog`, `feat/gui-checkout`.
- Commit message menggunakan Bahasa Indonesia yang jelas, misalnya `feat(gui): tambah layar login JavaFX`.
- Ajukan pull request sebelum merge ke `main`; minimal satu anggota lain melakukan review.
- Setiap anggota wajib memiliki commit yang terlihat sebagai bukti kontribusi.
- Jangan force-push ke `main` setelah fitur di-merge.

---

## 14. Skenario Demo Presentasi

Target durasi: **7–8 menit** (dari total penilaian presentasi 50 poin). Urutan ini mengikuti alur soal agar evaluator mudah menilai.

| Waktu | Adegan | Yang Ditunjukkan |
| --- | --- | --- |
| 0:00–0:45 | Pembukaan | Nama aplikasi, peran admin/customer, tujuan demo |
| 0:45–1:30 | Login admin | Validasi login, routing peran |
| 1:30–2:45 | CRUD katalog | Tambah barang, edit harga/stok, hapus dengan konfirmasi, file `barang.txt` berubah |
| 2:45–3:15 | Logout & login customer | Perpindahan sesi yang aman |
| 3:15–4:30 | Belanja | Lihat katalog, cari barang, tambah ke keranjang, ubah jumlah, hapus item |
| 4:30–5:30 | Checkout | Ringkasan keranjang, pilih QRIS/Bank/COD, konfirmasi, transaksi pending |
| 5:30–6:30 | Admin menerima | Lihat transaksi, terima, invoice muncul |
| 6:30–7:15 | Riwayat customer | Invoice ada di riwayat, detail invoice |
| 7:15–8:00 | Penutup | Sorot konsep OOP: abstract class, interface, inheritance, polymorphism, collection, exception, Javadoc |

**Cadangan:** simpan screenshot setiap layar dan video demo singkat. Jika JavaFX gagal berjalan di komputer presentasi, tunjukkan video lalu jelaskan kode.

---

## 15. Lampiran

### 15.1 Akun Default

| Role | Username | Password | Catatan |
| --- | --- | --- | --- |
| Admin | `admin` | `admin123` | Dapat mengelola katalog dan menerima transaksi |
| Customer | `customer` | `cust123` | Dapat berbelanja dan melihat riwayat |

### 15.2 Format `data/barang.txt`

```text
# ID|Nama|Kategori|Kaliber|Harga|Stok
WPN-001|Glock 19 Gen5|Pistol|9x19mm|8500000|12
WPN-002|SIG Sauer P320|Pistol|9x19mm|9750000|8
```

- Pemisah: tanda pipa (`|`).
- Baris kosong dan baris berawalan `#` diabaikan.
- Harga berupa angka tanpa pemisah ribuan.
- Stok berupa bilangan bulat non-negatif.

### 15.3 Glosarium

| Istilah | Arti |
| --- | --- |
| **Barang** | Produk yang dijual di marketplace |
| **Keranjang** | Kumpulan barang pilihan customer sebelum checkout |
| **Transaksi** | Pesanan hasil checkout yang menunggu persetujuan admin |
| **Invoice** | Bukti pembelian yang diterbitkan setelah transaksi diterima |
| **Pembayaran** | Metode pembayaran abstrak; implementasinya QRIS, Bank, COD |
| **Driver** | Kelas penggerak logika per peran (AdminDriver/CustomerDriver) |
| **MVP** | Minimum Viable Product; fitur wajib untuk demo UAS |
| **DoD** | Definition of Done; kriteria rilis dianggap selesai |

### 15.4 Keputusan yang Masih Terbuka

| No | Pertanyaan | Rekomendasi | Pemilik | Batas Waktu |
| --- | --- | --- | --- | --- |
| 1 | Build tool: Maven, Gradle, atau JavaFX SDK manual? | **Maven** dengan `sourceDirectory` di `src` agar struktur lama tidak berubah | Tim | 6 Des |
| 2 | Layout GUI: FXML atau programmatic JavaFX? | **Programmatic + CSS** untuk kecepatan; FXML opsional jika tim nyaman | Tim GUI | 6 Des |
| 3 | Registrasi customer masuk GUI? | Kerjakan setelah alur login/admin/customer stabil | Tim GUI | 8 Des |
| 4 | Persistensi akun/transaksi? | Tunda; demo satu sesi; dokumentasikan batasan | Tim domain | 9 Des |
| 5 | Paket distribusi: `mvn javafx:run` atau `jpackage`? | `mvn javafx:run` untuk demo; `jpackage` hanya jika waktu tersisa | Tim | 9 Des |

---

**Dokumen ini adalah acuan produk. Jika ada konflik dengan soal UAS atau class diagram pada lampiran soal, soal UAS dan class diagram menjadi acuan utama.**

