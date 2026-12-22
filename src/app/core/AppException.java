package app.core;

/** Kesalahan yang pesannya aman dan layak ditampilkan ke pengguna. */
public class AppException extends RuntimeException {
    public AppException(String message) { super(message); }
    public AppException(String message, Throwable cause) { super(message, cause); }
}
