package app.core;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Aturan denda perpustakaan: pinjam 7 hari, Rp500/hari setelahnya, buku hilang Rp200.000. */
public final class Denda {
    public static final int HARI_PINJAM = 7;
    public static final int PER_HARI = 500;
    public static final int HILANG = 200000;

    private Denda() {}

    public static long hariTelat(LocalDate tglPinjam, LocalDate tglKembali) {
        return Math.max(0, ChronoUnit.DAYS.between(tglPinjam, tglKembali) - HARI_PINJAM);
    }

    public static int hitung(LocalDate tglPinjam, LocalDate tglKembali) {
        return (int) hariTelat(tglPinjam, tglKembali) * PER_HARI;
    }

    public static String keterangan(LocalDate tglPinjam, LocalDate tglKembali) {
        return hariTelat(tglPinjam, tglKembali) > 0 ? "Telat" : "Tidak telat";
    }
}
