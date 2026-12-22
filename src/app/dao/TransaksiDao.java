package app.dao;

import app.core.AppException;
import app.core.Denda;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public final class TransaksiDao {
    public static final String[] KOLOM_PINJAM = {"Kode Pinjam", "ID Anggota", "Nama", "Kode Buku", "Judul", "Tgl Pinjam", "Jatuh Tempo"};
    public static final String[] KOLOM_RIWAYAT = {"Kode Pinjam", "ID", "Nama", "NIS", "Judul", "Tgl Pinjam",
            "Jatuh Tempo", "Tgl Kembali", "Keterangan", "Denda", "Status"};
    public static final String[] FILTER = {"semua", "hari_ini", "minggu_ini", "bulan_ini", "belum_kembali", "telat", "tidak_telat", "hilang"};

    private TransaksiDao() {}

    /** Pinjam 1 buku. Status anggota & stok dicek ulang dengan kunci baris agar klik ganda tidak dobel. */
    public static String pinjam(String idAnggota, String kodeBuku) {
        String[] kode = new String[1];
        Db.tx(() -> {
            List<Object[]> a = Db.query("SELECT nama_anggota, nis, status FROM anggota WHERE id_anggota=? FOR UPDATE", idAnggota);
            if (a.isEmpty()) throw new AppException("Anggota tidak ditemukan.");
            if ("Pinjam".equals(a.get(0)[2])) throw new AppException("Anggota ini masih meminjam buku.");
            List<Object[]> b = Db.query("SELECT judul, jumlah FROM buku WHERE kode_buku=? FOR UPDATE", kodeBuku);
            if (b.isEmpty()) throw new AppException("Buku tidak ditemukan.");
            if (((Number) b.get(0)[1]).intValue() <= 0) throw new AppException("Stok buku habis.");
            String judul = (String) b.get(0)[0];
            if (judul.length() > 50) judul = judul.substring(0, 50); // kolom peminjaman.judul hanya 50
            LocalDate now = LocalDate.now();
            kode[0] = Kode.acak("peminjaman", "kode_pinjam");
            Db.update("INSERT INTO peminjaman (kode_pinjam, id_anggota, nama_anggota, nis, kode_buku, judul, tgl_pinjam,"
                    + " tgl_hrskembali, jumlah, keterangan_pinjam) VALUES (?,?,?,?,?,?,?,?,1,'Belum kembali')",
                    kode[0], idAnggota, a.get(0)[0], a.get(0)[1], kodeBuku, judul,
                    Date.valueOf(now), Date.valueOf(now.plusDays(Denda.HARI_PINJAM)));
            Db.update("UPDATE anggota SET status='Pinjam' WHERE id_anggota=?", idAnggota);
            // stok buku dikurangi oleh trigger DB peminjaman_buku
        });
        return kode[0];
    }

    public static List<Object[]> belumKembali(String q) {
        return Db.query("SELECT kode_pinjam, id_anggota, nama_anggota, kode_buku, judul, tgl_pinjam, tgl_hrskembali"
                + " FROM peminjaman WHERE keterangan_pinjam='Belum kembali' AND (kode_pinjam LIKE ? OR id_anggota LIKE ?"
                + " OR nama_anggota LIKE ? OR kode_buku LIKE ? OR judul LIKE ?) ORDER BY tgl_pinjam", Db.rep(Db.like(q), 5));
    }

    /** Kembalikan (atau laporkan hilang). Mengembalikan besar denda. */
    public static int kembalikan(String kodePinjam, boolean hilang) {
        int[] denda = new int[1];
        Db.tx(() -> {
            Object[] p = pinjamanAktif(kodePinjam);
            LocalDate today = LocalDate.now(), tglPinjam = ((Date) p[2]).toLocalDate();
            denda[0] = hilang ? Denda.HILANG : Denda.hitung(tglPinjam, today);
            String ket = hilang ? "Hilang" : Denda.keterangan(tglPinjam, today);
            Db.update("INSERT INTO pengembalian (kode_kembali, kode_pinjam, id_anggota, kode_buku, tgl_kembali, denda,"
                    + " keterangan, jumlah) VALUES (?,?,?,?,?,?,?,?)", Kode.acak("pengembalian", "kode_kembali"),
                    kodePinjam, p[0], p[1], Date.valueOf(today), denda[0], ket, hilang ? 0 : 1);
            Db.update("UPDATE peminjaman SET keterangan_pinjam='Sudah kembali' WHERE kode_pinjam=?", kodePinjam);
            // data lama bisa punya >1 pinjaman terbuka per anggota
            Db.update("UPDATE anggota SET status=IF(EXISTS(SELECT 1 FROM peminjaman WHERE id_anggota=?"
                    + " AND keterangan_pinjam='Belum kembali'),'Pinjam','Tidak pinjam') WHERE id_anggota=?", p[0], p[0]);
            // stok dikembalikan oleh trigger DB pengembalian_buku (+jumlah; hilang = 0)
        });
        return denda[0];
    }

    /** Perpanjang 7 hari dari hari ini. Mengembalikan denda telat saat ini (dibayar di tempat). */
    public static int perpanjang(String kodePinjam) {
        int[] denda = new int[1];
        Db.tx(() -> {
            Object[] p = pinjamanAktif(kodePinjam);
            LocalDate today = LocalDate.now();
            denda[0] = Denda.hitung(((Date) p[2]).toLocalDate(), today);
            Db.update("UPDATE peminjaman SET tgl_pinjam=?, tgl_hrskembali=? WHERE kode_pinjam=?",
                    Date.valueOf(today), Date.valueOf(today.plusDays(Denda.HARI_PINJAM)), kodePinjam);
        });
        return denda[0];
    }

    /** {id_anggota, kode_buku, tgl_pinjam} dari peminjaman yang belum kembali (baris dikunci). */
    private static Object[] pinjamanAktif(String kodePinjam) {
        List<Object[]> r = Db.query("SELECT id_anggota, kode_buku, tgl_pinjam, keterangan_pinjam FROM peminjaman"
                + " WHERE kode_pinjam=? FOR UPDATE", kodePinjam);
        if (r.isEmpty()) throw new AppException("Data peminjaman tidak ditemukan.");
        if (!"Belum kembali".equals(r.get(0)[3])) throw new AppException("Buku ini sudah dikembalikan.");
        return r.get(0);
    }

    public static List<Object[]> riwayat(String filter, String q) {
        String where;
        switch (filter == null ? "semua" : filter) {
            case "hari_ini": where = "(DATE(tgl_pinjam)=CURDATE() OR DATE(tgl_kembali)=CURDATE())"; break;
            case "minggu_ini": where = "(YEARWEEK(tgl_pinjam,1)=YEARWEEK(CURDATE(),1) OR YEARWEEK(tgl_kembali,1)=YEARWEEK(CURDATE(),1))"; break;
            case "bulan_ini": where = "(DATE_FORMAT(tgl_pinjam,'%Y%m')=DATE_FORMAT(CURDATE(),'%Y%m') OR DATE_FORMAT(tgl_kembali,'%Y%m')=DATE_FORMAT(CURDATE(),'%Y%m'))"; break;
            case "belum_kembali": where = "keterangan_pinjam='Belum kembali'"; break;
            case "telat": where = "keterangan='Telat'"; break;
            case "tidak_telat": where = "keterangan='Tidak telat'"; break;
            case "hilang": where = "keterangan='Hilang'"; break;
            default: where = "1=1";
        }
        return Db.query("SELECT kode_pinjam, id_anggota, nama_anggota, nis, judul, tgl_pinjam, tgl_hrskembali, tgl_kembali,"
                + " keterangan, denda, keterangan_pinjam FROM lihat_transaksi WHERE " + where
                + " AND (kode_pinjam LIKE ? OR id_anggota LIKE ? OR nama_anggota LIKE ? OR nis LIKE ? OR judul LIKE ?)"
                + " ORDER BY tgl_pinjam DESC", Db.rep(Db.like(q), 5));
    }
}
