package app.dao;

import java.util.List;

public final class StatsDao {
    public static final String[] KOLOM_JATUH_TEMPO = {"Kode Pinjam", "Nama", "Judul", "Tgl Pinjam", "Jatuh Tempo"};

    private StatsDao() {}

    /** {total eksemplar buku tersedia, total anggota, sedang dipinjam, terlambat}. */
    public static int[] ringkasan() {
        Object[] r = Db.query("SELECT (SELECT COALESCE(SUM(jumlah),0) FROM buku), (SELECT COUNT(*) FROM anggota),"
                + " (SELECT COUNT(*) FROM peminjaman WHERE keterangan_pinjam='Belum kembali'),"
                + " (SELECT COUNT(*) FROM peminjaman WHERE keterangan_pinjam='Belum kembali' AND tgl_hrskembali<CURDATE())").get(0);
        int[] out = new int[4];
        for (int i = 0; i < 4; i++) out[i] = ((Number) r[i]).intValue();
        return out;
    }

    public static List<Object[]> jatuhTempoHariIni() {
        return Db.query("SELECT kode_pinjam, nama_anggota, judul, tgl_pinjam, tgl_hrskembali FROM peminjaman"
                + " WHERE keterangan_pinjam='Belum kembali' AND tgl_hrskembali=CURDATE() ORDER BY nama_anggota");
    }
}
