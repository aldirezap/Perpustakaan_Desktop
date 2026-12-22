package app.ui.kit;

import app.core.AppException;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Komponen & helper UI bersama. */
public final class Ui {
    private static final Locale ID = new Locale("id", "ID");

    private Ui() {}

    // ---------- teks ----------

    public static JLabel title(String text, float size) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD, size));
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");
        return l;
    }

    public static String rupiah(Number n) {
        NumberFormat f = NumberFormat.getNumberInstance(ID);
        return "Rp" + f.format(n == null ? 0 : n);
    }

    public static String tanggal(Object d) {
        if (d == null) return "-";
        if (d instanceof java.util.Date) return new SimpleDateFormat("dd MMM yyyy", ID).format((java.util.Date) d);
        if (d instanceof java.time.LocalDate) return tanggal(java.sql.Date.valueOf((java.time.LocalDate) d));
        return d.toString();
    }

    // ---------- tombol ----------

    public static JButton primary(String text, Icon icon) {
        return button(text, icon, "background:#0E8A68; foreground:#FFFFFF; hoverBackground:#0B7A5C; pressedBackground:#096A50;"
                + " borderWidth:0; focusWidth:1; font:bold");
    }

    public static JButton danger(String text, Icon icon) {
        return button(text, icon, "background:#D93036; foreground:#FFFFFF; hoverBackground:#C0282E; pressedBackground:#A82328;"
                + " borderWidth:0; focusWidth:1; font:bold");
    }

    public static JButton secondary(String text, Icon icon) {
        return button(text, icon, "");
    }

    public static JButton ghost(String text, Icon icon) {
        JButton b = button(text, icon, "");
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        return b;
    }

    private static JButton button(String text, Icon icon, String style) {
        JButton b = new JButton(text, icon);
        if (!style.isEmpty()) b.putClientProperty(FlatClientProperties.STYLE, style);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setIconTextGap(8);
        b.setMargin(new java.awt.Insets(8, 14, 8, 14));
        b.setFocusPainted(true);
        return b;
    }

    // ---------- kartu ----------

    /** Panel kartu sudut membulat; warnanya mengikuti tema saat dilukis. */
    public static class Card extends JPanel {
        public Card(LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.card());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(Theme.isDark() ? new Color(255, 255, 255, 18) : new Color(0, 0, 0, 22));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
        }
    }

    /** Panel berlatar warna halaman (ikut tema saat dilukis). */
    public static class Bg extends JPanel {
        public Bg(LayoutManager lm) { super(lm); }
        @Override protected void paintComponent(Graphics g) {
            g.setColor(Theme.page());
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    /**
     * Bungkus halaman agar mengisi penuh saat jendela cukup tinggi, dan bisa di-scroll
     * saat tinggi jendela di bawah minTinggi.
     */
    public static JScrollPane scrollPage(JComponent isi, int minTinggi) {
        class P extends JPanel implements javax.swing.Scrollable {
            P() { super(new java.awt.BorderLayout()); setOpaque(false); add(isi); }
            @Override public java.awt.Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
            @Override public java.awt.Dimension getPreferredSize() {
                java.awt.Dimension d = super.getPreferredSize();
                return new java.awt.Dimension(d.width, Math.max(minTinggi, Math.min(d.height, minTinggi)));
            }
            @Override public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) { return 24; }
            @Override public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) { return r.height; }
            @Override public boolean getScrollableTracksViewportWidth() { return true; }
            @Override public boolean getScrollableTracksViewportHeight() {
                return getParent() != null && getParent().getHeight() >= minTinggi;
            }
        }
        JScrollPane sp = scroll(new P());
        sp.getVerticalScrollBar().setUnitIncrement(24);
        return sp;
    }

    /** Panel transparan (untuk menyusun tata letak). */
    public static JPanel clear(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    // ---------- tabel ----------

    /** Tabel read-only: zebra, hover baris, sortir klik header, pesan saat kosong. */
    public static JTable table(String[] kolom) {
        DefaultTableModel m = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                for (int r = 0; r < getRowCount(); r++) {
                    Object v = getValueAt(r, c);
                    if (v != null) return v.getClass();
                }
                return Object.class;
            }
        };
        JTable t = new JTable(m) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(UIManager.getColor("Label.disabledForeground"));
                    Object custom = getClientProperty("emptyText");
                    String s = custom != null ? custom.toString() : "Tidak ada data";
                    int w = g2.getFontMetrics().stringWidth(s);
                    g2.drawString(s, (getParent().getWidth() - w) / 2, 40);
                    g2.dispose();
                }
            }
        };
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font:bold; height:36");
        t.setDefaultRenderer(Object.class, new Cell());
        t.setDefaultRenderer(Number.class, new Cell());
        t.setDefaultRenderer(Integer.class, new Cell());
        t.setDefaultRenderer(Long.class, new Cell());
        t.setDefaultRenderer(java.util.Date.class, new Cell());
        t.setDefaultRenderer(java.sql.Date.class, new Cell());
        t.putClientProperty("hoverRow", -1);
        MouseAdapter hover = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int r = t.rowAtPoint(e.getPoint());
                if (!Integer.valueOf(r).equals(t.getClientProperty("hoverRow"))) { t.putClientProperty("hoverRow", r); t.repaint(); }
            }
            @Override public void mouseExited(MouseEvent e) { t.putClientProperty("hoverRow", -1); t.repaint(); }
        };
        t.addMouseMotionListener(hover);
        t.addMouseListener(hover);
        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return t;
    }

    /** Warnai kolom sebagai "badge": fungsi memberi warna untuk nilai (null = teks biasa). */
    @SuppressWarnings("unchecked")
    public static void badge(JTable t, int col, Function<Object, Color> warna) {
        Map<Integer, Function<Object, Color>> m = (Map<Integer, Function<Object, Color>>) t.getClientProperty("badges");
        if (m == null) { m = new HashMap<>(); t.putClientProperty("badges", m); }
        m.put(col, warna);
    }

    /** Warna latar seluruh baris (mis. baris telat merah muda). fungsi menerima nomor baris model. */
    public static void rowTint(JTable t, Function<Integer, Color> warna) {
        t.putClientProperty("rowTint", warna);
    }

    /** Kolom yang berisi uang (ditampilkan sebagai Rp). */
    public static void money(JTable t, int col) {
        t.putClientProperty("money" + col, Boolean.TRUE);
    }

    public static void fill(JTable t, List<Object[]> rows) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        for (Object[] r : rows) m.addRow(r);
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        return sp;
    }

    private static final class Cell extends DefaultTableCellRenderer {
        private Color badgeColor;

        @Override
        @SuppressWarnings("unchecked")
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            int mc = t.convertColumnIndexToModel(col);
            int mr = t.convertRowIndexToModel(row);
            Object shown = v;
            if (v instanceof java.util.Date) shown = tanggal(v);
            else if (Boolean.TRUE.equals(t.getClientProperty("money" + mc)) && v instanceof Number) shown = rupiah((Number) v);
            super.getTableCellRendererComponent(t, shown, sel, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setToolTipText(shown == null || shown.toString().length() < 12 ? null : shown.toString());
            setHorizontalAlignment(v instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);

            Map<Integer, Function<Object, Color>> badges = (Map<Integer, Function<Object, Color>>) t.getClientProperty("badges");
            badgeColor = badges != null && badges.containsKey(mc) ? badges.get(mc).apply(v) : null;
            if (badgeColor != null) setFont(getFont().deriveFont(Font.BOLD));

            if (!sel) {
                Color bg = (row % 2 == 0) ? t.getBackground() : UIManager.getColor("Table.alternateRowColor");
                if (bg == null) bg = t.getBackground();
                Function<Integer, Color> tint = (Function<Integer, Color>) t.getClientProperty("rowTint");
                Color tc = tint == null ? null : tint.apply(mr);
                if (tc != null) bg = tc;
                if (Integer.valueOf(row).equals(t.getClientProperty("hoverRow"))) bg = blend(bg, Theme.ACCENT, 0.12f);
                setBackground(bg);
                setForeground(badgeColor != null ? badgeColor : t.getForeground());
            } else if (badgeColor != null) {
                setForeground(t.getSelectionForeground());
            }
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            if (badgeColor != null && getText() != null && !getText().isEmpty()) {
                // latar "pil" lembut di belakang teks badge
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = g2.getFontMetrics(getFont()).stringWidth(getText()) + 16, h = 22;
                int x = getHorizontalAlignment() == SwingConstants.RIGHT ? getWidth() - w - 6 : 6;
                g2.setColor(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 38));
                g2.fillRoundRect(x, (getHeight() - h) / 2, w, h, h, h);
                g2.dispose();
                setOpaque(false);
                super.paintComponent(g);
                setOpaque(true);
                return;
            }
            super.paintComponent(g);
        }
    }

    public static Color blend(Color a, Color b, float t) {
        return new Color(Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    // ---------- input ----------

    /** Kolom cari: ikon kaca pembesar, tombol hapus, memanggil onChange 250 ms setelah berhenti mengetik. */
    public static JTextField searchField(String placeholder, Consumer<String> onChange) {
        JTextField f = new JTextField(22);
        f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        f.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of(Icons.Name.SEARCH, 16));
        f.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        f.putClientProperty(FlatClientProperties.STYLE, "margin: 6,8,6,8");
        Timer debounce = new Timer(250, e -> onChange.accept(f.getText()));
        debounce.setRepeats(false);
        f.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { debounce.restart(); }
            @Override public void removeUpdate(DocumentEvent e) { debounce.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { debounce.restart(); }
        });
        return f;
    }

    // ---------- dialog & proses latar ----------

    public static boolean confirm(Component parent, String judul, String pesan) {
        Object[] opsi = {"Ya, lanjutkan", "Batal"};
        return JOptionPane.showOptionDialog(parent, pesan, judul, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                null, opsi, opsi[1]) == 0;
    }

    public interface Work<T> { T call() throws Exception; }

    /** Jalankan pekerjaan DB di latar belakang; hasil ke ok() di thread UI, kesalahan jadi toast merah. */
    public static <T> void async(Component parent, Work<T> work, Consumer<T> ok) {
        Window w = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (w != null) w.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return work.call(); }
            @Override protected void done() {
                if (w != null) w.setCursor(Cursor.getDefaultCursor());
                T r;
                try {
                    r = get();
                } catch (Exception e) {
                    Throwable c = e.getCause() != null ? e.getCause() : e;
                    if (c instanceof AppException) Toast.error(parent, c.getMessage());
                    else { c.printStackTrace(); Toast.error(parent, "Terjadi kesalahan: " + c.getMessage()); }
                    if (ok instanceof Failable) ((Failable<T>) ok).failed(c);
                    return;
                }
                if (ok != null) ok.accept(r); // kesalahan di sini adalah bug UI, biarkan terlihat di konsol
            }
        }.execute();
    }

    private static final java.util.Map<Object, Integer> TERAKHIR = new java.util.WeakHashMap<>();

    /** Seperti async, tapi hanya hasil permintaan terakhir per kunci yang dipakai (hasil lama yang telat dibuang). Panggil dari thread UI. */
    public static <T> void asyncTerbaru(Object kunci, Component parent, Work<T> work, Consumer<T> ok) {
        int n = TERAKHIR.merge(kunci, 1, Integer::sum);
        async(parent, work, r -> { if (TERAKHIR.get(kunci) == n) ok.accept(r); });
    }

    /** Consumer yang juga diberi tahu saat gagal (mis. untuk mengaktifkan kembali tombol). */
    public interface Failable<T> extends Consumer<T> { void failed(Throwable t); }

    public static <T> Failable<T> then(Consumer<T> ok, Consumer<Throwable> fail) {
        return new Failable<T>() {
            @Override public void accept(T t) { ok.accept(t); }
            @Override public void failed(Throwable t) { fail.accept(t); }
        };
    }
}
