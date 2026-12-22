package app.ui;

import javax.swing.JComponent;

/** Satu halaman di area konten MainFrame. refresh() dipanggil setiap kali halaman dibuka. */
public interface Page {
    String title();
    JComponent view();
    void refresh();
}
