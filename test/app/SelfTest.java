package app;

import app.core.Denda;
import app.core.Passwords;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.LocalDate;

/** Runner sederhana: setiap metode static test*() dijalankan; exit 1 jika ada yang gagal. */
public class SelfTest {

    static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
    }

    static void eq(Object expected, Object actual, String msg) {
        check(expected == null ? actual == null : expected.equals(actual),
                msg + " (harap " + expected + ", dapat " + actual + ")");
    }

    // ---------- Task 1: Denda & Passwords ----------

    static void testDendaTepatWaktu() {
        LocalDate p = LocalDate.of(2026, 1, 1), k = LocalDate.of(2026, 1, 8);
        eq(0, Denda.hitung(p, k), "denda tepat waktu");
        eq("Tidak telat", Denda.keterangan(p, k), "keterangan tepat waktu");
    }

    static void testDendaTelat() {
        LocalDate p = LocalDate.of(2026, 1, 1), k = LocalDate.of(2026, 1, 11);
        eq(3L, Denda.hariTelat(p, k), "hari telat");
        eq(1500, Denda.hitung(p, k), "denda telat");
        eq("Telat", Denda.keterangan(p, k), "keterangan telat");
    }

    static void testHashVerify() {
        String h = Passwords.hash("rahasia");
        check(Passwords.isHashed(h), "hasil hash harus berformat pbkdf2");
        check(Passwords.verify("rahasia", h), "password benar harus cocok");
        check(!Passwords.verify("salah", h), "password salah tidak boleh cocok");
        check(!h.equals(Passwords.hash("rahasia")), "salt harus membuat hash berbeda");
    }

    static void testPasswordLama() {
        check(Passwords.verify("12345", "12345"), "password lama (polos) tetap bisa login");
        check(!Passwords.verify("1234", "12345"), "password lama salah ditolak");
        check(!Passwords.isHashed("12345"), "password polos bukan hash");
    }

    // ---------- Task 2: DAO (semua dijalankan dalam transaksi yang di-rollback) ----------

    interface Body { void run() throws Exception; }

    static void dalamRollback(Body b) throws Exception {
        java.sql.Connection c = app.dao.Db.con();
        c.setAutoCommit(false);
        try {
            b.run();
        } finally {
            c.rollback();
            c.setAutoCommit(true);
        }
    }

    static String anggotaBaru(String nama) throws Exception {
        String id = app.dao.AnggotaDao.kodeBaru();
        app.dao.AnggotaDao.simpan(new Object[]{id, nama, "123", "Perempuan", "0812", "Ciamis", null}, true);
        return id;
    }

    static String bukuBaru(int stok) throws Exception {
        String kode = app.dao.BukuDao.kodeBaru();
        app.dao.BukuDao.simpan(new Object[]{kode, "Buku Uji", "Penerbit", 2024, "Penulis", "Umum", "", stok}, true);
        return kode;
    }

    static Object stokBuku(String kode) throws Exception {
        return app.dao.Db.query("SELECT jumlah FROM buku WHERE kode_buku=?", kode).get(0)[0];
    }

    static Object statusAnggota(String id) throws Exception {
        return app.dao.Db.query("SELECT status FROM anggota WHERE id_anggota=?", id).get(0)[0];
    }

    static void testApostrof() throws Exception {
        dalamRollback(() -> {
            String id = anggotaBaru("Zq Nur'aini");
            java.util.List<Object[]> r = app.dao.AnggotaDao.cari("Zq Nur'");
            eq(1, r.size(), "cari nama berapostrof");
            eq(id, r.get(0)[0], "id hasil cari");
            eq("Tidak pinjam", statusAnggota(id), "status awal anggota baru");
        });
    }

    static void testPinjamKembali() throws Exception {
        dalamRollback(() -> {
            String id = anggotaBaru("Uji Pinjam");
            String kode = bukuBaru(1);
            String kp = app.dao.TransaksiDao.pinjam(id, kode);
            eq(6, kp.length(), "kode pinjam 6 digit");
            eq(0, ((Number) stokBuku(kode)).intValue(), "stok berkurang");
            eq("Pinjam", statusAnggota(id), "status jadi Pinjam");
            boolean ditolak = false;
            try { app.dao.TransaksiDao.pinjam(id, kode); } catch (app.core.AppException e) { ditolak = true; }
            check(ditolak, "pinjam kedua harus ditolak");
            eq(0, app.dao.TransaksiDao.kembalikan(kp, false), "denda tepat waktu");
            eq(1, ((Number) stokBuku(kode)).intValue(), "stok kembali");
            eq("Tidak pinjam", statusAnggota(id), "status kembali");
        });
    }

    static void testKembalikanSatuDariDuaTetapPinjam() throws Exception {
        dalamRollback(() -> {
            String id = anggotaBaru("Uji Dua Buku");
            String kp1 = app.dao.TransaksiDao.pinjam(id, bukuBaru(1));
            // data lama: anggota bisa punya >1 pinjaman terbuka
            app.dao.Db.update("UPDATE anggota SET status='Tidak pinjam' WHERE id_anggota=?", id);
            String kp2 = app.dao.TransaksiDao.pinjam(id, bukuBaru(1));
            app.dao.TransaksiDao.kembalikan(kp1, false);
            eq("Pinjam", statusAnggota(id), "masih ada buku dipinjam");
            app.dao.TransaksiDao.kembalikan(kp2, false);
            eq("Tidak pinjam", statusAnggota(id), "semua buku sudah kembali");
        });
    }

    static void testVerifyHashRusak() {
        check(!Passwords.verify("x", "pbkdf2$abc$!!$!!"), "hash rusak = gagal login, bukan error");
    }

    static void testCariWildcardLiteral() throws Exception {
        dalamRollback(() -> {
            anggotaBaru("Zq_Uji");
            anggotaBaru("ZqXUji");
            eq(1, app.dao.AnggotaDao.cari("Zq_Uji").size(), "_ dicari apa adanya");
            eq(0, app.dao.AnggotaDao.cari("Zq%Uji").size(), "% dicari apa adanya");
        });
    }

    static void testPetugasSimpanPassword() throws Exception {
        dalamRollback(() -> {
            String id = app.dao.PetugasDao.kodeBaru();
            app.dao.PetugasDao.simpan(new Object[]{id, "Uji", "Laki-laki", "08", "Ciamis"}, "rahasia1", true);
            check(app.dao.AuthDao.login("petugas", id, "rahasia1"), "login petugas baru");
            app.dao.PetugasDao.simpan(new Object[]{id, "Uji Baru", "Laki-laki", "08", "Ciamis"}, "", false);
            check(app.dao.AuthDao.login("petugas", id, "rahasia1"), "password kosong saat edit = tidak berubah");
            eq("Uji Baru", app.core.Session.nama, "nama diperbarui");
            app.dao.PetugasDao.simpan(new Object[]{id, "Uji Baru", "Laki-laki", "08", "Ciamis"}, "rahasia2", false);
            check(app.dao.AuthDao.login("petugas", id, "rahasia2"), "password baru berlaku");
        });
    }

    static void testKodeBerikutBerurutan() throws Exception {
        dalamRollback(() -> {
            String a = bukuBaru(1), b = app.dao.BukuDao.kodeBaru();
            eq(Integer.parseInt(a.substring(2)) + 1, Integer.parseInt(b.substring(2)), "kode buku berikutnya +1");
            check(b.matches("BK\\d{3,}"), "format kode buku " + b);
        });
    }

    static void testPerpanjang() throws Exception {
        dalamRollback(() -> {
            String kp = app.dao.TransaksiDao.pinjam(anggotaBaru("Uji Panjang"), bukuBaru(1));
            app.dao.Db.update("UPDATE peminjaman SET tgl_pinjam=DATE_SUB(CURDATE(), INTERVAL 10 DAY) WHERE kode_pinjam=?", kp);
            eq(1500, app.dao.TransaksiDao.perpanjang(kp), "denda telat 3 hari dibayar saat perpanjang");
            Object[] r = app.dao.Db.query("SELECT tgl_pinjam, tgl_hrskembali FROM peminjaman WHERE kode_pinjam=?", kp).get(0);
            eq(LocalDate.now(), ((java.sql.Date) r[0]).toLocalDate(), "tgl pinjam jadi hari ini");
            eq(LocalDate.now().plusDays(7), ((java.sql.Date) r[1]).toLocalDate(), "jatuh tempo +7 hari");
        });
    }

    static void testRiwayatFilter() throws Exception {
        dalamRollback(() -> {
            String kp = app.dao.TransaksiDao.pinjam(anggotaBaru("Uji Riwayat"), bukuBaru(1));
            check(ada(app.dao.TransaksiDao.riwayat("hari_ini", kp), kp), "muncul di hari ini");
            check(ada(app.dao.TransaksiDao.riwayat("belum_kembali", kp), kp), "muncul di belum kembali");
            check(!ada(app.dao.TransaksiDao.riwayat("hilang", kp), kp), "belum di hilang");
            app.dao.TransaksiDao.kembalikan(kp, true);
            check(ada(app.dao.TransaksiDao.riwayat("hilang", kp), kp), "muncul di hilang");
            check(!ada(app.dao.TransaksiDao.riwayat("belum_kembali", kp), kp), "keluar dari belum kembali");
        });
    }

    static boolean ada(java.util.List<Object[]> rows, String kp) {
        for (Object[] r : rows) if (kp.equals(String.valueOf(r[0]))) return true;
        return false;
    }

    static void testStokHabisDitolak() throws Exception {
        dalamRollback(() -> {
            String id = anggotaBaru("Uji Stok");
            String kode = bukuBaru(0);
            boolean ditolak = false;
            try { app.dao.TransaksiDao.pinjam(id, kode); } catch (app.core.AppException e) { ditolak = true; }
            check(ditolak, "buku stok 0 harus ditolak");
        });
    }

    static void testHilang() throws Exception {
        dalamRollback(() -> {
            String id = anggotaBaru("Uji Hilang");
            String kode = bukuBaru(1);
            String kp = app.dao.TransaksiDao.pinjam(id, kode);
            eq(200000, app.dao.TransaksiDao.kembalikan(kp, true), "denda hilang");
            eq(0, ((Number) stokBuku(kode)).intValue(), "stok tidak bertambah saat hilang");
            eq("Tidak pinjam", statusAnggota(id), "status setelah hilang");
        });
    }

    static void testHapusPunyaRiwayat() throws Exception {
        dalamRollback(() -> {
            String id = anggotaBaru("Uji Hapus");
            String kode = bukuBaru(1);
            app.dao.TransaksiDao.pinjam(id, kode);
            boolean ditolak = false;
            try { app.dao.AnggotaDao.hapus(id); } catch (app.core.AppException e) {
                ditolak = e.getMessage().contains("riwayat");
            }
            check(ditolak, "hapus anggota dengan riwayat harus ditolak dengan pesan 'riwayat'");
        });
    }

    static void testLoginInjection() throws Exception {
        app.dao.AuthDao.migrate();
        dalamRollback(() -> {
            check(!app.dao.AuthDao.login("kepala", "admin", "' OR '1'='1"), "injection tidak boleh lolos");
            check(!app.dao.AuthDao.login("petugas", "' OR '1'='1", "x"), "injection di username");
        });
    }

    static void testLoginMeng_hashPasswordLama() throws Exception {
        app.dao.AuthDao.migrate();
        dalamRollback(() -> {
            app.dao.Db.update("UPDATE petugas SET password=? WHERE id_petugas='PTGS01'", "rahasia1");
            check(app.dao.AuthDao.login("petugas", "PTGS01", "rahasia1"), "login password lama");
            Object stored = app.dao.Db.query("SELECT password FROM petugas WHERE id_petugas='PTGS01'").get(0)[0];
            check(Passwords.isHashed((String) stored), "password di-hash setelah login");
            check(app.dao.AuthDao.login("petugas", "PTGS01", "rahasia1"), "login lagi dengan hash");
            eq("petugas", app.core.Session.role, "session role");
        });
    }

    // ---------- Task 8: laporan ----------

    static void testLaporanBisaDiisi() throws Exception {
        for (String n : new String[]{"laporan_buku", "laporan_anggota", "laporan_petugas"}) {
            net.sf.jasperreports.engine.JasperPrint p = net.sf.jasperreports.engine.JasperFillManager.fillReport(
                    app.ui.pages.LaporanPage.muat(n), new java.util.HashMap<>(), app.dao.Db.con());
            check(!p.getPages().isEmpty(), n + " harus punya halaman");
        }
        java.util.Map<String, Object> prm = new java.util.HashMap<>();
        // bulan dari pengembalian yang ada, agar tes tidak terikat pada isi database tertentu
        Object[] bt = app.dao.Db.query("SELECT MONTH(tgl_kembali), YEAR(tgl_kembali) FROM pengembalian LIMIT 1").get(0);
        prm.put("pbulan", String.valueOf(bt[0]));
        prm.put("ptahun", String.valueOf(bt[1]));
        net.sf.jasperreports.engine.JasperPrint p = net.sf.jasperreports.engine.JasperFillManager.fillReport(
                app.ui.pages.LaporanPage.muat("laporan_transaksi_perbulan"), prm, app.dao.Db.con());
        check(!p.getPages().isEmpty(), "transaksi bulan " + bt[0] + "/" + bt[1] + " harus ada");
    }

    public static void main(String[] args) throws Exception {
        int pass = 0, fail = 0;
        for (Method m : SelfTest.class.getDeclaredMethods()) {
            if (!m.getName().startsWith("test") || !Modifier.isStatic(m.getModifiers())) continue;
            if (args.length > 0 && !m.getName().contains(args[0])) continue;
            m.setAccessible(true);
            try {
                m.invoke(null);
                System.out.println("PASS " + m.getName());
                pass++;
            } catch (InvocationTargetException e) {
                System.out.println("FAIL " + m.getName() + ": " + e.getCause());
                fail++;
            }
        }
        System.out.println(pass + " passed, " + fail + " failed");
        System.exit(fail == 0 ? 0 : 1);
    }
}
