package app.dao;

import java.util.List;

/** Baris anggota: {id, nama, nis, jk, telp, alamat, status}. */
public final class AnggotaDao {
    public static final String[] KOLOM = {"ID", "Nama", "NIS", "Jenis Kelamin", "Telepon", "Alamat", "Status"};
    private static final String COLS = "id_anggota, nama_anggota, nis, jk_anggota, telp_anggota, alamat, status";

    private AnggotaDao() {}

    public static List<Object[]> cari(String q) {
        return Db.query("SELECT " + COLS + " FROM anggota WHERE id_anggota LIKE ? OR nama_anggota LIKE ? OR nis LIKE ?"
                + " OR jk_anggota LIKE ? OR telp_anggota LIKE ? OR alamat LIKE ? OR status LIKE ? ORDER BY id_anggota DESC",
                Db.rep(Db.like(q), 7));
    }

    public static void simpan(Object[] r, boolean baru) {
        if (baru) {
            Db.update("INSERT INTO anggota (" + COLS + ") VALUES (?,?,?,?,?,?,'Tidak pinjam')",
                    r[0], r[1], r[2], r[3], r[4], r[5]);
        } else {
            Db.update("UPDATE anggota SET nama_anggota=?, nis=?, jk_anggota=?, telp_anggota=?, alamat=? WHERE id_anggota=?",
                    r[1], r[2], r[3], r[4], r[5], r[0]);
        }
    }

    public static void hapus(String id) {
        Db.update("DELETE FROM anggota WHERE id_anggota=?", id);
    }

    public static String kodeBaru() {
        return Kode.berikut("anggota", "id_anggota", "AGT", 3);
    }
}
