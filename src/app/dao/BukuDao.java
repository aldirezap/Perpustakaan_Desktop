package app.dao;

import java.util.List;

/** Baris buku: {kode, judul, penerbit, tahun, penulis, kategori, isbn, stok}. */
public final class BukuDao {
    public static final String[] KOLOM = {"Kode", "Judul", "Penerbit", "Tahun", "Penulis", "Kategori", "ISBN", "Stok"};
    private static final String COLS = "kode_buku, judul, penerbit, tahun_terbit, penulis, kategori, isbn, jumlah";

    private BukuDao() {}

    public static List<Object[]> cari(String q) {
        return Db.query("SELECT " + COLS + " FROM buku WHERE kode_buku LIKE ? OR judul LIKE ? OR penerbit LIKE ?"
                + " OR tahun_terbit LIKE ? OR penulis LIKE ? OR kategori LIKE ? OR isbn LIKE ? ORDER BY kode_buku DESC",
                Db.rep(Db.like(q), 7));
    }

    public static void simpan(Object[] r, boolean baru) {
        if (baru) {
            Db.update("INSERT INTO buku (" + COLS + ") VALUES (?,?,?,?,?,?,?,?)", r);
        } else {
            Db.update("UPDATE buku SET judul=?, penerbit=?, tahun_terbit=?, penulis=?, kategori=?, isbn=?, jumlah=?"
                    + " WHERE kode_buku=?", r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[0]);
        }
    }

    public static void hapus(String kode) {
        Db.update("DELETE FROM buku WHERE kode_buku=?", kode);
    }

    public static String kodeBaru() {
        return Kode.berikut("buku", "kode_buku", "BK", 3);
    }
}
