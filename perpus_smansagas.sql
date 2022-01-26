/*
  Database contoh untuk aplikasi Perpustakaan SMAN 1 Cimaragas.
  Semua nama, NIS, nomor telepon, judul, dan penulis di sini FIKTIF (data demo).
  Tanggal transaksi dihitung dari tanggal impor (CURDATE), jadi dashboard selalu berisi
  pinjaman yang jatuh tempo hari ini, yang terlambat, dan riwayat tiga bulan terakhir.

  Akun demo:  Kepala Perpustakaan  admin  / admin
              Petugas              PTGS01 / 123456789
  (password polos ini otomatis di-hash PBKDF2 oleh aplikasi saat pertama kali login)
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `perpus_smansagas` DEFAULT CHARACTER SET utf8mb4;
USE `perpus_smansagas`;

DROP VIEW IF EXISTS `lihat_transaksi`;
DROP VIEW IF EXISTS `laporan_transaksi`;
DROP TABLE IF EXISTS `pengembalian`;
DROP TABLE IF EXISTS `peminjaman`;
DROP TABLE IF EXISTS `buku`;
DROP TABLE IF EXISTS `anggota`;
DROP TABLE IF EXISTS `petugas`;
DROP TABLE IF EXISTS `admin`;

CREATE TABLE `admin` (
  `username` varchar(20) NOT NULL,
  `password` varchar(255) NOT NULL,
  PRIMARY KEY (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `petugas` (
  `id_petugas` varchar(20) NOT NULL,
  `nama` varchar(25) NOT NULL,
  `password` varchar(255) NOT NULL,
  `jk_petugas` varchar(15) NOT NULL,
  `telp_petugas` varchar(25) NOT NULL,
  `alamat_petugas` varchar(50) NOT NULL,
  PRIMARY KEY (`id_petugas`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `anggota` (
  `id_anggota` varchar(20) NOT NULL,
  `nama_anggota` varchar(25) NOT NULL,
  `nis` varchar(25) NOT NULL,
  `jk_anggota` varchar(15) NOT NULL,
  `telp_anggota` varchar(20) NOT NULL,
  `alamat` varchar(50) NOT NULL,
  `status` enum('Pinjam','Tidak pinjam') NOT NULL,
  PRIMARY KEY (`id_anggota`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `buku` (
  `kode_buku` varchar(20) NOT NULL,
  `judul` varchar(100) NOT NULL,
  `penerbit` varchar(30) NOT NULL,
  `tahun_terbit` int(4) NOT NULL,
  `penulis` varchar(25) NOT NULL,
  `kategori` varchar(20) NOT NULL,
  `isbn` varchar(20) DEFAULT NULL,
  `jumlah` int(11) NOT NULL,
  PRIMARY KEY (`kode_buku`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `peminjaman` (
  `kode_pinjam` varchar(20) NOT NULL,
  `id_anggota` varchar(20) NOT NULL,
  `nama_anggota` varchar(25) NOT NULL,
  `nis` varchar(20) NOT NULL,
  `kode_buku` varchar(20) NOT NULL,
  `judul` varchar(50) NOT NULL,
  `tgl_pinjam` date NOT NULL,
  `tgl_hrskembali` date NOT NULL,
  `jumlah` int(1) NOT NULL,
  `keterangan_pinjam` enum('Sudah kembali','Belum kembali') NOT NULL,
  PRIMARY KEY (`kode_pinjam`),
  KEY `id_anggota` (`id_anggota`),
  KEY `kode_buku` (`kode_buku`),
  CONSTRAINT `peminjaman_ibfk_1` FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`),
  CONSTRAINT `peminjaman_ibfk_2` FOREIGN KEY (`kode_buku`) REFERENCES `buku` (`kode_buku`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `pengembalian` (
  `kode_kembali` varchar(20) NOT NULL,
  `kode_pinjam` varchar(20) NOT NULL,
  `id_anggota` varchar(20) NOT NULL,
  `kode_buku` varchar(20) NOT NULL,
  `tgl_kembali` date NOT NULL,
  `denda` int(11) NOT NULL,
  `keterangan` enum('Telat','Tidak telat','Hilang') NOT NULL,
  `jumlah` int(11) NOT NULL,
  PRIMARY KEY (`kode_kembali`),
  KEY `kode_buku` (`kode_buku`),
  KEY `kode_pinjam` (`kode_pinjam`),
  KEY `id_anggota` (`id_anggota`),
  CONSTRAINT `pengembalian_ibfk_1` FOREIGN KEY (`kode_buku`) REFERENCES `buku` (`kode_buku`),
  CONSTRAINT `pengembalian_ibfk_2` FOREIGN KEY (`kode_pinjam`) REFERENCES `peminjaman` (`kode_pinjam`),
  CONSTRAINT `pengembalian_ibfk_3` FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `admin` (`username`, `password`) VALUES
('admin', 'admin');

INSERT INTO `petugas` (`id_petugas`, `nama`, `password`, `jk_petugas`, `telp_petugas`, `alamat_petugas`) VALUES
('PTGS01', 'Rina Kartika', '123456789', 'Perempuan', '081270009001', 'Cimaragas'),
('PTGS02', 'Dedi Kurniawan', '123456789', 'Laki-laki', '081270009002', 'Ciamis');

INSERT INTO `anggota` (`id_anggota`, `nama_anggota`, `nis`, `jk_anggota`, `telp_anggota`, `alamat`, `status`) VALUES
('AGT001', 'Andi Pratama', '2425100001', 'Laki-laki', '081270001001', 'Cimaragas', 'Pinjam'),
('AGT002', 'Bunga Lestari', '2425100002', 'Perempuan', '081270001002', 'Ciamis', 'Tidak pinjam'),
('AGT003', 'Citra Maharani', '2425100003', 'Perempuan', '081270001003', 'Banjar', 'Tidak pinjam'),
('AGT004', 'Dimas Saputra', '2425100004', 'Laki-laki', '081270001004', 'Cijeungjing', 'Tidak pinjam'),
('AGT005', 'Eka Wulandari', '2425100005', 'Perempuan', '081270001005', 'Cidolog', 'Pinjam'),
('AGT006', 'Fajar Nugroho', '2425100006', 'Laki-laki', '081270001006', 'Cisaga', 'Tidak pinjam'),
('AGT007', 'Gita Permata', '2425100007', 'Perempuan', '081270001007', 'Cimaragas', 'Tidak pinjam'),
('AGT008', 'Hendra Wijaya', '2425100008', 'Laki-laki', '081270001008', 'Ciamis', 'Tidak pinjam'),
('AGT009', 'Intan Nur''aini', '2425100009', 'Perempuan', '081270001009', 'Banjar', 'Pinjam'),
('AGT010', 'Joko Susilo', '2425100010', 'Laki-laki', '081270001010', 'Cijeungjing', 'Tidak pinjam'),
('AGT011', 'Kirana Putri', '2425100011', 'Perempuan', '081270001011', 'Cidolog', 'Tidak pinjam'),
('AGT012', 'Lutfi Hakim', '2425100012', 'Laki-laki', '081270001012', 'Cisaga', 'Pinjam'),
('AGT013', 'Maya Anggraini', '2425100013', 'Perempuan', '081270001013', 'Cimaragas', 'Tidak pinjam'),
('AGT014', 'Naufal Rizki', '2425100014', 'Laki-laki', '081270001014', 'Ciamis', 'Tidak pinjam'),
('AGT015', 'Oktaviani Sari', '2425100015', 'Perempuan', '081270001015', 'Banjar', 'Tidak pinjam'),
('AGT016', 'Putra Ramadhan', '2425100016', 'Laki-laki', '081270001016', 'Cijeungjing', 'Pinjam'),
('AGT017', 'Qori Amalia', '2425100017', 'Perempuan', '081270001017', 'Cidolog', 'Tidak pinjam'),
('AGT018', 'Rizal Firmansyah', '2425100018', 'Laki-laki', '081270001018', 'Cisaga', 'Tidak pinjam'),
('AGT019', 'Salsabila Zahra', '2425100019', 'Perempuan', '081270001019', 'Cimaragas', 'Tidak pinjam'),
('AGT020', 'Taufik Hidayat', '2425100020', 'Laki-laki', '081270001020', 'Ciamis', 'Pinjam'),
('AGT021', 'Umi Kalsum', '2425100021', 'Perempuan', '081270001021', 'Banjar', 'Tidak pinjam'),
('AGT022', 'Vino Aditya', '2425100022', 'Laki-laki', '081270001022', 'Cijeungjing', 'Tidak pinjam'),
('AGT023', 'Wulan Septiani', '2425100023', 'Perempuan', '081270001023', 'Cidolog', 'Pinjam'),
('AGT024', 'Yoga Pamungkas', '2425100024', 'Laki-laki', '081270001024', 'Cisaga', 'Tidak pinjam'),
('AGT025', 'Zahra Aulia', '2425100025', 'Perempuan', '081270001025', 'Cimaragas', 'Tidak pinjam'),
('AGT026', 'Bayu Setiawan', '2425100026', 'Laki-laki', '081270001026', 'Ciamis', 'Tidak pinjam'),
('AGT027', 'Dewi Rahmawati', '2425100027', 'Perempuan', '081270001027', 'Banjar', 'Pinjam'),
('AGT028', 'Galih Prakoso', '2425100028', 'Laki-laki', '081270001028', 'Cijeungjing', 'Tidak pinjam'),
('AGT029', 'Laras Ayuningtyas', '2425100029', 'Perempuan', '081270001029', 'Cidolog', 'Tidak pinjam'),
('AGT030', 'Raka Mahendra', '2425100030', 'Laki-laki', '081270001030', 'Cisaga', 'Tidak pinjam');

INSERT INTO `buku` (`kode_buku`, `judul`, `penerbit`, `tahun_terbit`, `penulis`, `kategori`, `isbn`, `jumlah`) VALUES
('BK001', 'Matematika SMA Kelas X', 'Pustaka Ilmu', 2022, 'Sri Wahyuni', 'Pelajaran', '978-623-7001-01', 18),
('BK002', 'Fisika Dasar Kelas XI', 'Pustaka Ilmu', 2021, 'Bambang Suryadi', 'Pelajaran', '978-623-7002-02', 15),
('BK003', 'Biologi Sel dan Genetika', 'Cahaya Ilmu', 2020, 'Ratna Dewi', 'Pelajaran', '978-623-7003-03', 12),
('BK004', 'Kimia Itu Menyenangkan', 'Cahaya Ilmu', 2019, 'Agus Salim', 'Pelajaran', '978-623-7004-04', 10),
('BK005', 'Sejarah Indonesia Modern', 'Nusantara Press', 2021, 'Hadi Purnomo', 'Pelajaran', '978-623-7005-05', 14),
('BK006', 'Geografi Lingkungan', 'Nusantara Press', 2020, 'Wening Lestari', 'Pelajaran', '978-623-7006-06', 9),
('BK007', 'Bahasa Indonesia Kelas XII', 'Pustaka Ilmu', 2023, 'Tri Handayani', 'Pelajaran', '978-623-7007-07', 20),
('BK008', 'English Grammar in Practice', 'Lingua Media', 2022, 'Daniel Hartono', 'Bahasa', '978-623-7008-08', 11),
('BK009', 'Dasar Pemrograman Python', 'Teknika', 2023, 'Arif Rahman', 'Teknologi', '978-623-7009-09', 8),
('BK010', 'Desain Grafis untuk Pemula', 'Teknika', 2021, 'Nadia Paramitha', 'Teknologi', '978-623-7010-00', 6),
('BK011', 'Jaringan Komputer Dasar', 'Teknika', 2020, 'Yudi Prasetyo', 'Teknologi', '978-623-7011-01', 7),
('BK012', 'Ekonomi dan Kewirausahaan', 'Cahaya Ilmu', 2022, 'Rudi Hartanto', 'Pelajaran', '978-623-7012-02', 10),
('BK013', 'Akuntansi Dasar', 'Cahaya Ilmu', 2019, 'Siti Maryam', 'Pelajaran', '978-623-7013-03', 9),
('BK014', 'Pendidikan Pancasila', 'Nusantara Press', 2023, 'Ahmad Fauzi', 'Pelajaran', '978-623-7014-04', 25),
('BK015', 'Senja di Kaki Gunung', 'Pena Kata', 2018, 'Laila Kusuma', 'Novel', '978-623-7015-05', 5),
('BK016', 'Langkah Kecil Menuju Mimpi', 'Pena Kata', 2020, 'Reza Firdaus', 'Novel', '978-623-7016-06', 6),
('BK017', 'Rumah di Ujung Jalan', 'Pena Kata', 2019, 'Mira Santika', 'Novel', '978-623-7017-07', 4),
('BK018', 'Kisah Para Penjelajah', 'Jendela Dunia', 2017, 'Bima Arjuna', 'Biografi', '978-623-7018-08', 5),
('BK019', 'Ensiklopedia Tata Surya', 'Jendela Dunia', 2021, 'Tim Jendela Dunia', 'Ensiklopedia', '978-623-7019-09', 3),
('BK020', 'Atlas Indonesia dan Dunia', 'Jendela Dunia', 2022, 'Tim Jendela Dunia', 'Referensi', '978-623-7020-00', 6),
('BK021', 'Kamus Inggris-Indonesia', 'Lingua Media', 2020, 'Daniel Hartono', 'Referensi', '978-623-7021-01', 12),
('BK022', 'Seni Budaya Sunda', 'Nusantara Press', 2019, 'Dadang Sukmana', 'Budaya', '978-623-7022-02', 5),
('BK023', 'Belajar Menulis Kreatif', 'Pena Kata', 2022, 'Laila Kusuma', 'Motivasi', '978-623-7023-03', 7),
('BK024', 'Robotika Sederhana', 'Teknika', 2023, 'Arif Rahman', 'Teknologi', '978-623-7024-04', 0);

INSERT INTO `peminjaman` (`kode_pinjam`, `id_anggota`, `nama_anggota`, `nis`, `kode_buku`, `judul`, `tgl_pinjam`, `tgl_hrskembali`, `jumlah`, `keterangan_pinjam`) VALUES
('243936', 'AGT001', 'Andi Pratama', '2425100001', 'BK009', 'Dasar Pemrograman Python', CURDATE() - INTERVAL 7 DAY, CURDATE() - INTERVAL 0 DAY, 1, 'Belum kembali'),
('355100', 'AGT005', 'Eka Wulandari', '2425100005', 'BK015', 'Senja di Kaki Gunung', CURDATE() - INTERVAL 7 DAY, CURDATE() - INTERVAL 0 DAY, 1, 'Belum kembali'),
('925922', 'AGT009', 'Intan Nur''aini', '2425100009', 'BK003', 'Biologi Sel dan Genetika', CURDATE() - INTERVAL 2 DAY, CURDATE() - INTERVAL -5 DAY, 1, 'Belum kembali'),
('994184', 'AGT012', 'Lutfi Hakim', '2425100012', 'BK008', 'English Grammar in Practice', CURDATE() - INTERVAL 4 DAY, CURDATE() - INTERVAL -3 DAY, 1, 'Belum kembali'),
('924527', 'AGT016', 'Putra Ramadhan', '2425100016', 'BK010', 'Desain Grafis untuk Pemula', CURDATE() - INTERVAL 5 DAY, CURDATE() - INTERVAL -2 DAY, 1, 'Belum kembali'),
('168257', 'AGT020', 'Taufik Hidayat', '2425100020', 'BK006', 'Geografi Lingkungan', CURDATE() - INTERVAL 10 DAY, CURDATE() - INTERVAL 3 DAY, 1, 'Belum kembali'),
('702006', 'AGT023', 'Wulan Septiani', '2425100023', 'BK016', 'Langkah Kecil Menuju Mimpi', CURDATE() - INTERVAL 12 DAY, CURDATE() - INTERVAL 5 DAY, 1, 'Belum kembali'),
('869300', 'AGT027', 'Dewi Rahmawati', '2425100027', 'BK019', 'Ensiklopedia Tata Surya', CURDATE() - INTERVAL 20 DAY, CURDATE() - INTERVAL 13 DAY, 1, 'Belum kembali'),
('664826', 'AGT002', 'Bunga Lestari', '2425100002', 'BK001', 'Matematika SMA Kelas X', CURDATE() - INTERVAL 3 DAY, CURDATE() - INTERVAL -4 DAY, 1, 'Sudah kembali'),
('917160', 'AGT003', 'Citra Maharani', '2425100003', 'BK007', 'Bahasa Indonesia Kelas XII', CURDATE() - INTERVAL 6 DAY, CURDATE() - INTERVAL -1 DAY, 1, 'Sudah kembali'),
('467653', 'AGT004', 'Dimas Saputra', '2425100004', 'BK002', 'Fisika Dasar Kelas XI', CURDATE() - INTERVAL 9 DAY, CURDATE() - INTERVAL 2 DAY, 1, 'Sudah kembali'),
('212636', 'AGT006', 'Fajar Nugroho', '2425100006', 'BK011', 'Jaringan Komputer Dasar', CURDATE() - INTERVAL 8 DAY, CURDATE() - INTERVAL 1 DAY, 1, 'Sudah kembali'),
('558861', 'AGT007', 'Gita Permata', '2425100007', 'BK014', 'Pendidikan Pancasila', CURDATE() - INTERVAL 15 DAY, CURDATE() - INTERVAL 8 DAY, 1, 'Sudah kembali'),
('569605', 'AGT008', 'Hendra Wijaya', '2425100008', 'BK005', 'Sejarah Indonesia Modern', CURDATE() - INTERVAL 18 DAY, CURDATE() - INTERVAL 11 DAY, 1, 'Sudah kembali'),
('111356', 'AGT010', 'Joko Susilo', '2425100010', 'BK021', 'Kamus Inggris-Indonesia', CURDATE() - INTERVAL 22 DAY, CURDATE() - INTERVAL 15 DAY, 1, 'Sudah kembali'),
('456447', 'AGT011', 'Kirana Putri', '2425100011', 'BK017', 'Rumah di Ujung Jalan', CURDATE() - INTERVAL 25 DAY, CURDATE() - INTERVAL 18 DAY, 1, 'Sudah kembali'),
('333565', 'AGT013', 'Maya Anggraini', '2425100013', 'BK012', 'Ekonomi dan Kewirausahaan', CURDATE() - INTERVAL 30 DAY, CURDATE() - INTERVAL 23 DAY, 1, 'Sudah kembali'),
('836051', 'AGT014', 'Naufal Rizki', '2425100014', 'BK004', 'Kimia Itu Menyenangkan', CURDATE() - INTERVAL 33 DAY, CURDATE() - INTERVAL 26 DAY, 1, 'Sudah kembali'),
('238910', 'AGT015', 'Oktaviani Sari', '2425100015', 'BK018', 'Kisah Para Penjelajah', CURDATE() - INTERVAL 36 DAY, CURDATE() - INTERVAL 29 DAY, 1, 'Sudah kembali'),
('227106', 'AGT017', 'Qori Amalia', '2425100017', 'BK013', 'Akuntansi Dasar', CURDATE() - INTERVAL 40 DAY, CURDATE() - INTERVAL 33 DAY, 1, 'Sudah kembali'),
('100295', 'AGT018', 'Rizal Firmansyah', '2425100018', 'BK020', 'Atlas Indonesia dan Dunia', CURDATE() - INTERVAL 45 DAY, CURDATE() - INTERVAL 38 DAY, 1, 'Sudah kembali'),
('170729', 'AGT019', 'Salsabila Zahra', '2425100019', 'BK010', 'Desain Grafis untuk Pemula', CURDATE() - INTERVAL 50 DAY, CURDATE() - INTERVAL 43 DAY, 1, 'Sudah kembali'),
('339479', 'AGT021', 'Umi Kalsum', '2425100021', 'BK023', 'Belajar Menulis Kreatif', CURDATE() - INTERVAL 55 DAY, CURDATE() - INTERVAL 48 DAY, 1, 'Sudah kembali'),
('369558', 'AGT022', 'Vino Aditya', '2425100022', 'BK001', 'Matematika SMA Kelas X', CURDATE() - INTERVAL 60 DAY, CURDATE() - INTERVAL 53 DAY, 1, 'Sudah kembali'),
('871403', 'AGT024', 'Yoga Pamungkas', '2425100024', 'BK022', 'Seni Budaya Sunda', CURDATE() - INTERVAL 65 DAY, CURDATE() - INTERVAL 58 DAY, 1, 'Sudah kembali'),
('359352', 'AGT025', 'Zahra Aulia', '2425100025', 'BK007', 'Bahasa Indonesia Kelas XII', CURDATE() - INTERVAL 70 DAY, CURDATE() - INTERVAL 63 DAY, 1, 'Sudah kembali'),
('178469', 'AGT026', 'Bayu Setiawan', '2425100026', 'BK002', 'Fisika Dasar Kelas XI', CURDATE() - INTERVAL 75 DAY, CURDATE() - INTERVAL 68 DAY, 1, 'Sudah kembali'),
('663025', 'AGT028', 'Galih Prakoso', '2425100028', 'BK015', 'Senja di Kaki Gunung', CURDATE() - INTERVAL 80 DAY, CURDATE() - INTERVAL 73 DAY, 1, 'Sudah kembali'),
('166851', 'AGT029', 'Laras Ayuningtyas', '2425100029', 'BK024', 'Robotika Sederhana', CURDATE() - INTERVAL 85 DAY, CURDATE() - INTERVAL 78 DAY, 1, 'Sudah kembali'),
('810523', 'AGT030', 'Raka Mahendra', '2425100030', 'BK014', 'Pendidikan Pancasila', CURDATE() - INTERVAL 90 DAY, CURDATE() - INTERVAL 83 DAY, 1, 'Sudah kembali'),
('127524', 'AGT001', 'Andi Pratama', '2425100001', 'BK003', 'Biologi Sel dan Genetika', CURDATE() - INTERVAL 95 DAY, CURDATE() - INTERVAL 88 DAY, 1, 'Sudah kembali'),
('874189', 'AGT009', 'Intan Nur''aini', '2425100009', 'BK005', 'Sejarah Indonesia Modern', CURDATE() - INTERVAL 100 DAY, CURDATE() - INTERVAL 93 DAY, 1, 'Sudah kembali');

INSERT INTO `pengembalian` (`kode_kembali`, `kode_pinjam`, `id_anggota`, `kode_buku`, `tgl_kembali`, `denda`, `keterangan`, `jumlah`) VALUES
('427085', '664826', 'AGT002', 'BK001', CURDATE() - INTERVAL 1 DAY, 0, 'Tidak telat', 1),
('275302', '917160', 'AGT003', 'BK007', CURDATE() - INTERVAL 0 DAY, 0, 'Tidak telat', 1),
('556018', '467653', 'AGT004', 'BK002', CURDATE() - INTERVAL 0 DAY, 1000, 'Telat', 1),
('378732', '212636', 'AGT006', 'BK011', CURDATE() - INTERVAL 2 DAY, 0, 'Tidak telat', 1),
('202585', '558861', 'AGT007', 'BK014', CURDATE() - INTERVAL 10 DAY, 0, 'Tidak telat', 1),
('812515', '569605', 'AGT008', 'BK005', CURDATE() - INTERVAL 6 DAY, 2500, 'Telat', 1),
('910180', '111356', 'AGT010', 'BK021', CURDATE() - INTERVAL 16 DAY, 0, 'Tidak telat', 1),
('826639', '456447', 'AGT011', 'BK017', CURDATE() - INTERVAL 19 DAY, 0, 'Tidak telat', 1),
('653557', '333565', 'AGT013', 'BK012', CURDATE() - INTERVAL 21 DAY, 1000, 'Telat', 1),
('112011', '836051', 'AGT014', 'BK004', CURDATE() - INTERVAL 27 DAY, 0, 'Tidak telat', 1),
('765676', '238910', 'AGT015', 'BK018', CURDATE() - INTERVAL 30 DAY, 0, 'Tidak telat', 1),
('203993', '227106', 'AGT017', 'BK013', CURDATE() - INTERVAL 29 DAY, 2000, 'Telat', 1),
('803464', '100295', 'AGT018', 'BK020', CURDATE() - INTERVAL 40 DAY, 0, 'Tidak telat', 1),
('609206', '170729', 'AGT019', 'BK010', CURDATE() - INTERVAL 45 DAY, 200000, 'Hilang', 0),
('187848', '339479', 'AGT021', 'BK023', CURDATE() - INTERVAL 49 DAY, 0, 'Tidak telat', 1),
('393843', '369558', 'AGT022', 'BK001', CURDATE() - INTERVAL 50 DAY, 1500, 'Telat', 1),
('628360', '871403', 'AGT024', 'BK022', CURDATE() - INTERVAL 59 DAY, 0, 'Tidak telat', 1),
('589345', '359352', 'AGT025', 'BK007', CURDATE() - INTERVAL 64 DAY, 0, 'Tidak telat', 1),
('974148', '178469', 'AGT026', 'BK002', CURDATE() - INTERVAL 60 DAY, 4000, 'Telat', 1),
('276680', '663025', 'AGT028', 'BK015', CURDATE() - INTERVAL 74 DAY, 0, 'Tidak telat', 1),
('996814', '166851', 'AGT029', 'BK024', CURDATE() - INTERVAL 80 DAY, 200000, 'Hilang', 0),
('854062', '810523', 'AGT030', 'BK014', CURDATE() - INTERVAL 85 DAY, 0, 'Tidak telat', 1),
('314822', '127524', 'AGT001', 'BK003', CURDATE() - INTERVAL 90 DAY, 0, 'Tidak telat', 1),
('333755', '874189', 'AGT009', 'BK005', CURDATE() - INTERVAL 88 DAY, 2500, 'Telat', 1);

-- Stok buku diatur oleh trigger: berkurang saat dipinjam, bertambah saat dikembalikan (buku hilang: jumlah 0).
DELIMITER $$
CREATE TRIGGER `peminjaman_buku` AFTER INSERT ON `peminjaman` FOR EACH ROW BEGIN
  UPDATE buku SET jumlah = jumlah - NEW.jumlah WHERE kode_buku = NEW.kode_buku;
END$$
CREATE TRIGGER `pengembalian_buku` AFTER INSERT ON `pengembalian` FOR EACH ROW BEGIN
  UPDATE buku SET jumlah = jumlah + NEW.jumlah WHERE kode_buku = NEW.kode_buku;
END$$
DELIMITER ;

CREATE VIEW `lihat_transaksi` AS
SELECT p.id_anggota, p.nama_anggota, p.nis, p.kode_pinjam, p.judul, p.tgl_pinjam, p.tgl_hrskembali,
       k.kode_kembali, k.tgl_kembali, k.keterangan, k.denda, p.keterangan_pinjam
FROM peminjaman p LEFT JOIN pengembalian k ON p.kode_pinjam = k.kode_pinjam;

CREATE VIEW `laporan_transaksi` AS
SELECT p.nama_anggota, p.judul, p.tgl_pinjam, k.tgl_kembali, k.keterangan, k.denda
FROM peminjaman p JOIN pengembalian k ON p.kode_pinjam = k.kode_pinjam;

SET FOREIGN_KEY_CHECKS = 1;
