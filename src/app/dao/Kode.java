package app.dao;

import java.security.SecureRandom;

/** Pembuat kode: berurutan (BK001, AGT012, PTGS03) atau acak 6 digit untuk transaksi. */
final class Kode {
    private static final SecureRandom RNG = new SecureRandom();

    private Kode() {}

    static String berikut(String tabel, String kolom, String prefix, int digit) {
        Object max = Db.scalar("SELECT MAX(CAST(SUBSTRING(" + kolom + ", ?) AS UNSIGNED)) FROM " + tabel
                + " WHERE " + kolom + " LIKE ?", prefix.length() + 1, prefix + "%");
        long n = max == null ? 1 : ((Number) max).longValue() + 1;
        return prefix + String.format("%0" + digit + "d", n);
    }

    /** Angka acak 6 digit yang belum dipakai di tabel.kolom. */
    static String acak(String tabel, String kolom) {
        while (true) {
            String k = String.valueOf(100000 + RNG.nextInt(900000));
            if (Db.scalar("SELECT 1 FROM " + tabel + " WHERE " + kolom + "=?", k) == null) return k;
        }
    }
}
