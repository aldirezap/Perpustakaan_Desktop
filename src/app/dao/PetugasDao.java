package app.dao;

import app.core.Passwords;
import java.util.List;

/** Baris petugas: {id, nama, jk, telp, alamat}. Password tidak pernah dibaca ke UI. */
public final class PetugasDao {
    public static final String[] KOLOM = {"ID", "Nama", "Jenis Kelamin", "Telepon", "Alamat"};
    private static final String COLS = "id_petugas, nama, jk_petugas, telp_petugas, alamat_petugas";

    private PetugasDao() {}

    public static List<Object[]> cari(String q) {
        return Db.query("SELECT " + COLS + " FROM petugas WHERE id_petugas LIKE ? OR nama LIKE ? OR jk_petugas LIKE ?"
                + " OR telp_petugas LIKE ? OR alamat_petugas LIKE ? ORDER BY id_petugas", Db.rep(Db.like(q), 5));
    }

    /** passwordBaru null/kosong saat edit = password tidak diubah. */
    public static void simpan(Object[] r, String passwordBaru, boolean baru) {
        boolean gantiPw = passwordBaru != null && !passwordBaru.isEmpty();
        if (baru) {
            Db.update("INSERT INTO petugas (id_petugas, nama, password, jk_petugas, telp_petugas, alamat_petugas)"
                    + " VALUES (?,?,?,?,?,?)", r[0], r[1], Passwords.hash(passwordBaru), r[2], r[3], r[4]);
        } else {
            Db.tx(() -> {
                Db.update("UPDATE petugas SET nama=?, jk_petugas=?, telp_petugas=?, alamat_petugas=? WHERE id_petugas=?",
                        r[1], r[2], r[3], r[4], r[0]);
                if (gantiPw) Db.update("UPDATE petugas SET password=? WHERE id_petugas=?", Passwords.hash(passwordBaru), r[0]);
            });
        }
    }

    public static void hapus(String id) {
        Db.update("DELETE FROM petugas WHERE id_petugas=?", id);
    }

    public static String kodeBaru() {
        return Kode.berikut("petugas", "id_petugas", "PTGS", 2);
    }
}
