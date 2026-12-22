package app.core;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Hash password PBKDF2. Format: pbkdf2$iterasi$saltB64$hashB64. Password lama (teks polos) tetap diterima. */
public final class Passwords {
    private static final String PREFIX = "pbkdf2$";
    private static final int ITERASI = 65536;
    private static final SecureRandom RNG = new SecureRandom();

    private Passwords() {}

    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX);
    }

    public static String hash(String plain) {
        byte[] salt = new byte[16];
        RNG.nextBytes(salt);
        Base64.Encoder b64 = Base64.getEncoder();
        return PREFIX + ITERASI + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(derive(plain, salt, ITERASI));
    }

    public static boolean verify(String plain, String stored) {
        if (plain == null || stored == null) return false;
        if (!isHashed(stored)) {
            return MessageDigest.isEqual(plain.getBytes(), stored.getBytes());
        }
        String[] p = stored.split("\\$");
        if (p.length != 4) return false;
        try {
            Base64.Decoder d = Base64.getDecoder();
            byte[] expected = d.decode(p[3]);
            return MessageDigest.isEqual(expected, derive(plain, d.decode(p[2]), Integer.parseInt(p[1])));
        } catch (IllegalArgumentException rusak) { // termasuk NumberFormatException
            return false;
        }
    }

    private static byte[] derive(String plain, byte[] salt, int iterasi) {
        try {
            PBEKeySpec spec = new PBEKeySpec(plain.toCharArray(), salt, iterasi, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("PBKDF2 tidak tersedia", e);
        }
    }
}
