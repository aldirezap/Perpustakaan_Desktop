package app.core;

/** Pengguna yang sedang login. role: "kepala" atau "petugas". */
public final class Session {
    public static String role;
    public static String userId;
    public static String nama;

    private Session() {}

    public static boolean isKepala() { return "kepala".equals(role); }

    public static void clear() { role = userId = nama = null; }
}
