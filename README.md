<div align="center">

<img src="src/image/logo.png" width="96" alt="Logo SMAN 1 Cimaragas">

# Sistem Informasi Perpustakaan — SMAN 1 Cimaragas

Aplikasi desktop untuk mengelola buku, anggota, peminjaman, pengembalian, denda, dan laporan perpustakaan sekolah.

![Java](https://img.shields.io/badge/Java-8-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Swing%20%2B%20FlatLaf-1AB188)
![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white)
![JasperReports](https://img.shields.io/badge/Laporan-JasperReports-C61C1C)
![Platform](https://img.shields.io/badge/Platform-Windows-0078D6?logo=windows&logoColor=white)

<img src="docs/screenshots/02-dashboard.png" alt="Dashboard aplikasi perpustakaan" width="90%">

</div>

---

## ✨ Sorotan

- **Tampilan modern.** Antarmuka gaya *flat* dengan FlatLaf, ikon garis vektor, kartu statistik beranimasi, notifikasi *toast*, dan transisi halus antarhalaman.
- **Mode terang & gelap.** Ganti tema kapan saja (Ctrl+T); pilihan tersimpan otomatis.
- **Responsif.** Menu samping menciut sendiri di jendela sempit, deretan tombol turun ke baris berikutnya, dan halaman bisa di-scroll hingga ukuran 900×600.
- **Ramah pengguna.** Validasi langsung di bawah kolom yang salah, konfirmasi sebelum menghapus, pencarian instan saat mengetik, dan pintasan keyboard (Ctrl+1…8, Enter, Esc, Delete).
- **Aman & konsisten.** Semua query memakai *PreparedStatement* (bebas SQL injection), password di-hash PBKDF2, dan pinjam/kembali berjalan dalam satu transaksi dengan penguncian baris.
- **Dua peran.** *Kepala Perpustakaan* mengelola semuanya termasuk petugas & laporan; *Petugas* menangani layanan harian.

## 📸 Tangkapan Layar

| Login | Dashboard (gelap) |
|:---:|:---:|
| <img src="docs/screenshots/01-login.png" alt="Layar login"> | <img src="docs/screenshots/03-dashboard-gelap.png" alt="Dashboard mode gelap"> |
| **Data Buku** | **Form Tambah Buku** |
| <img src="docs/screenshots/04-data-buku.png" alt="Data buku"> | <img src="docs/screenshots/05-form-tambah-buku.png" alt="Form tambah buku"> |
| **Peminjaman** | **Pengembalian & Denda** |
| <img src="docs/screenshots/06-peminjaman.png" alt="Peminjaman buku"> | <img src="docs/screenshots/07-pengembalian.png" alt="Pengembalian buku"> |
| **Riwayat Transaksi** | **Riwayat (gelap)** |
| <img src="docs/screenshots/08-riwayat.png" alt="Riwayat transaksi"> | <img src="docs/screenshots/09-riwayat-gelap.png" alt="Riwayat mode gelap"> |
| **Laporan** | |
| <img src="docs/screenshots/10-laporan.png" alt="Laporan"> | |

## 🧩 Fitur

| Modul | Yang bisa dilakukan |
|---|---|
| **Dashboard** | Ringkasan stok, jumlah anggota, buku sedang dipinjam, keterlambatan, daftar jatuh tempo hari ini, dan aksi cepat |
| **Buku / Anggota / Petugas** | Tambah, ubah, hapus, cari. Kode dibuat otomatis (BK…, AGT…, PTGS…). Data yang punya riwayat transaksi tidak bisa dihapus |
| **Peminjaman** | Pilih anggota dan buku. Sistem menolak anggota yang masih meminjam dan buku yang stoknya habis |
| **Pengembalian** | Hitung denda otomatis, perpanjang 7 hari, catat buku hilang. Baris yang lewat jatuh tempo ditandai merah |
| **Riwayat** | Filter cepat: hari ini, minggu ini, bulan ini, belum kembali, telat, tidak telat, hilang. Total denda ditampilkan |
| **Laporan** | Laporan buku, anggota, petugas, dan transaksi per bulan (JasperReports), siap cetak |

**Aturan peminjaman:** lama pinjam 7 hari · denda keterlambatan Rp500/hari · buku hilang Rp200.000 · satu anggota satu pinjaman aktif.

## 🛠️ Teknologi

- **Java 8 + Swing** dengan **FlatLaf 3.5** (tema, animasi tema)
- **MySQL 8.4** via **Connector/J 9.7**; stok dijaga oleh *trigger* database
- **JasperReports 5** untuk laporan (dikompilasi dari `.jrxml` saat dijalankan)
- Tanpa IDE: cukup `build.bat` / `run.bat` (proyek NetBeans tetap bisa dibuka)

```
src/app/
├── core/       aturan bisnis: denda, hash password, sesi login
├── dao/        akses database: koneksi, transaksi, query aman per tabel
└── ui/
    ├── kit/    komponen UI bersama: tema, ikon, animasi, toast, tabel, form
    ├── pages/  halaman: dashboard, buku, anggota, pinjam, kembali, riwayat, laporan
    ├── LoginFrame.java
    └── MainFrame.java
test/app/       self-test otomatis (berjalan di transaksi yang dibatalkan)
```

## 🚀 Cara Menjalankan

**Kebutuhan:** Windows, JDK 8 atau lebih baru, MySQL 8.

1. **Siapkan database.** Impor file SQL; database `perpus_smansagas` dibuat otomatis:
   ```bash
   mysql -u root -p < perpus_smansagas.sql
   ```
   Semua isinya **data contoh fiktif**: 30 anggota, 24 buku, dan 32 transaksi. Tanggal transaksi dihitung dari hari impor, jadi dashboard langsung menampilkan buku yang jatuh tempo hari ini, pinjaman terlambat, dan riwayat tiga bulan.
2. **Atur koneksi.** Salin `db.properties.example` menjadi `db.properties`, lalu isi password MySQL Anda.
3. **Jalankan.** Klik dua kali `run.bat`. Skrip ini mengompilasi lalu membuka aplikasi. JDK diambil dari `JAVA_HOME` bila tersedia.

**Akun contoh**

| Peran | Username / ID | Password |
|---|---|---|
| Kepala Perpustakaan | `admin` | `admin` |
| Petugas | `PTGS01` | `123456789` |

> Password lama otomatis di-hash saat pertama kali berhasil login.

## ✅ Pengujian

```bash
test.bat
```

Ada 19 tes otomatis: denda, hash password, apostrof pada nama/judul, pinjam–kembali, stok habis, buku hilang, perpanjangan, filter riwayat, upaya SQL injection, hapus data berriwayat, dan pengisian laporan. Setiap perubahan data dibatalkan (*rollback*) setelah tes selesai.

---

<div align="center">

Dibuat oleh **[aldirezap](https://github.com/aldirezap)**

</div>
