package app.dao;

import app.core.Passwords;
import app.core.Session;
import java.util.List;

public final class AuthDao {
    private AuthDao() {}

    /** Login kepala (tabel admin) atau petugas. Password lama polos otomatis di-hash saat berhasil. */
    public static boolean login(String role, String user, String pass) {
        boolean kepala = "kepala".equals(role);
        String sql = kepala
                ? "SELECT username, password, username FROM admin WHERE username=?"
                : "SELECT id_petugas, password, nama FROM petugas WHERE id_petugas=?";
        List<Object[]> r = Db.query(sql, user);
        if (r.isEmpty() || !Passwords.verify(pass, (String) r.get(0)[1])) return false;
        String id = (String) r.get(0)[0];
        if (!Passwords.isHashed((String) r.get(0)[1])) {
            Db.update(kepala ? "UPDATE admin SET password=? WHERE username=?"
                             : "UPDATE petugas SET password=? WHERE id_petugas=?", Passwords.hash(pass), id);
        }
        Session.role = kepala ? "kepala" : "petugas";
        Session.userId = id;
        Session.nama = (String) r.get(0)[2];
        return true;
    }

    /** Lebarkan kolom password agar muat hash (sekali saja; aman dipanggil berulang). */
    public static void migrate() {
        for (String t : new String[]{"admin", "petugas"}) {
            Object len = Db.scalar("SELECT CHARACTER_MAXIMUM_LENGTH FROM information_schema.COLUMNS"
                    + " WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=? AND COLUMN_NAME='password'", t);
            if (len != null && ((Number) len).intValue() < 255) {
                Db.update("ALTER TABLE " + t + " MODIFY password VARCHAR(255) NOT NULL");
            }
        }
    }
}
