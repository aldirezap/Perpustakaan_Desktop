package app.dao;

import app.core.AppException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.ArrayList;
import java.util.List;

/**
 * Satu koneksi bersama + helper query aman (selalu PreparedStatement).
 * Thread: semua akses (con, query, update, tx) dikunci pada Db.class, jadi pekerjaan latar belakang
 * berjalan satu per satu dan query thread lain tidak pernah ikut masuk ke transaksi yang sedang berjalan.
 */
public final class Db {
    public static final String PESAN_PUTUS = "Tidak bisa terhubung ke database. Pastikan MySQL sudah berjalan.";
    private static final Properties CFG = config();

    private static Connection con;

    private Db() {}

    public interface TxWork { void run() throws Exception; }

    /** Pengaturan koneksi dari db.properties di folder aplikasi (password tidak disimpan di kode). */
    private static Properties config() {
        Properties p = new Properties();
        p.setProperty("url", "jdbc:mysql://127.0.0.1:3306/perpus_smansagas"
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&connectTimeout=5000");
        p.setProperty("user", "root");
        p.setProperty("password", "");
        try (InputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException tidakAda) {
            // pakai bawaan di atas
        }
        return p;
    }

    public static synchronized Connection con() {
        try {
            if (con == null || !con.isValid(2)) {
                con = DriverManager.getConnection(CFG.getProperty("url"), CFG.getProperty("user"), CFG.getProperty("password"));
            }
            return con;
        } catch (SQLException e) {
            con = null;
            throw new AppException(PESAN_PUTUS, e);
        }
    }

    public static synchronized List<Object[]> query(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params); ResultSet rs = ps.executeQuery()) {
            int n = rs.getMetaData().getColumnCount();
            List<Object[]> rows = new ArrayList<>();
            while (rs.next()) {
                Object[] row = new Object[n];
                for (int i = 0; i < n; i++) row[i] = rs.getObject(i + 1);
                rows.add(row);
            }
            return rows;
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** Nilai kolom pertama baris pertama, atau null. */
    public static Object scalar(String sql, Object... params) {
        List<Object[]> r = query(sql, params);
        return r.isEmpty() ? null : r.get(0)[0];
    }

    public static synchronized int update(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** Jalankan semua perubahan sebagai satu kesatuan: berhasil semua atau batal semua. */
    public static synchronized void tx(TxWork work) {
        Connection c = con();
        Savepoint sp = null;
        boolean outer;
        try {
            outer = c.getAutoCommit();
            if (outer) c.setAutoCommit(false); else sp = c.setSavepoint();
        } catch (SQLException e) {
            throw translate(e);
        }
        try {
            work.run();
            if (outer) c.commit();
        } catch (Exception e) {
            try { if (outer) c.rollback(); else c.rollback(sp); } catch (SQLException ignored) { }
            if (e instanceof AppException) throw (AppException) e;
            if (e instanceof SQLException) throw translate((SQLException) e);
            throw new AppException("Terjadi kesalahan: " + e.getMessage(), e);
        } finally {
            try { if (outer) c.setAutoCommit(true); } catch (SQLException ignored) { }
        }
    }

    private static PreparedStatement prepare(String sql, Object... params) throws SQLException {
        PreparedStatement ps = con().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
        return ps;
    }

    static AppException translate(SQLException e) {
        switch (e.getErrorCode()) {
            case 1451: return new AppException("Data tidak bisa dihapus karena masih punya riwayat transaksi.", e);
            case 1062: return new AppException("Data dengan kode tersebut sudah ada.", e);
            case 1406: return new AppException("Isian terlalu panjang.", e);
            default:
                e.printStackTrace();
                return new AppException("Kesalahan database: " + e.getMessage(), e);
        }
    }

    /** Pola LIKE untuk pencarian: %q%, dengan \ % _ dari pengguna dicari apa adanya. */
    static String like(String q) {
        String s = q == null ? "" : q.trim();
        return "%" + s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }

    /** Ulangi satu nilai n kali (untuk OR LIKE di banyak kolom). */
    static Object[] rep(Object v, int n) {
        Object[] a = new Object[n];
        java.util.Arrays.fill(a, v);
        return a;
    }
}
