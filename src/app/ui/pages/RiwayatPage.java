package app.ui.pages;

import app.dao.TransaksiDao;
import app.ui.Page;
import app.ui.kit.Theme;
import app.ui.kit.Ui;
import app.ui.kit.WrapLayout;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

/** Riwayat semua transaksi dengan filter cepat (chip) + pencarian. */
public class RiwayatPage implements Page {
    private static final String[] LABEL = {"Semua", "Hari ini", "Minggu ini", "Bulan ini", "Belum kembali", "Telat", "Tidak telat", "Hilang"};

    private final JPanel view = Ui.clear(new BorderLayout(0, 14));
    private final JTable table = Ui.table(TransaksiDao.KOLOM_RIWAYAT);
    private final JTextField cari = Ui.searchField("Cari nama, NIS, kode pinjam, atau judul...", q -> refresh());
    private final JLabel ringkas = Ui.muted("");
    private String filter = "semua";

    public RiwayatPage() {
        Ui.badge(table, 8, v -> "Telat".equals(v) ? Theme.DANGER : "Hilang".equals(v) ? Theme.PURPLE
                : "Tidak telat".equals(v) ? Theme.ACCENT : null);
        Ui.badge(table, 10, v -> "Belum kembali".equals(v) ? Theme.WARNING : null);
        Ui.money(table, 9);
        int[] lebar = {80, 70, 130, 120, 220, 100, 100, 100, 100, 90, 110};
        for (int i = 0; i < lebar.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        table.removeColumn(table.getColumnModel().getColumn(3)); // NIS
        table.removeColumn(table.getColumnModel().getColumn(1)); // ID anggota

        JPanel chips = Ui.clear(new WrapLayout(FlowLayout.LEFT, 6, 6));
        ButtonGroup g = new ButtonGroup();
        for (int i = 0; i < LABEL.length; i++) {
            String key = TransaksiDao.FILTER[i];
            JToggleButton b = new JToggleButton(LABEL[i], i == 0);
            b.putClientProperty(FlatClientProperties.STYLE, "arc:999; margin:5,14,5,14; selectedBackground:#0E8A68;"
                    + " selectedForeground:#FFFFFF; borderWidth:1");
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> { filter = key; refresh(); });
            g.add(b);
            chips.add(b);
        }

        JPanel bar = Ui.clear(new BorderLayout(0, 10));
        bar.add(chips, BorderLayout.CENTER);
        JPanel cariWrap = Ui.clear(new BorderLayout());
        cariWrap.add(cari, BorderLayout.WEST);
        bar.add(cariWrap, BorderLayout.NORTH);

        Ui.Card card = new Ui.Card(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(8, 8, 10, 12));
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        card.add(ringkas, BorderLayout.SOUTH);
        view.add(bar, BorderLayout.NORTH);
        view.add(card, BorderLayout.CENTER);
    }

    @Override public String title() { return "Riwayat Transaksi"; }
    private JComponent scroll;
    @Override public JComponent view() { if (scroll == null) scroll = Ui.scrollPage(view, 420); return scroll; }

    @Override public void refresh() {
        String f = filter, q = cari.getText();
        Ui.asyncTerbaru(this, view, () -> TransaksiDao.riwayat(f, q), (List<Object[]> rows) -> {
            Ui.fill(table, rows);
            long total = 0;
            for (Object[] r : rows) if (r[9] instanceof Number) total += ((Number) r[9]).longValue();
            ringkas.setText(rows.size() + " transaksi  •  Total denda " + Ui.rupiah(total));
        });
    }
}
