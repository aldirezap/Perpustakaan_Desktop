package app.ui;

import app.core.Session;
import app.ui.kit.Anim;
import app.ui.kit.Icons;
import app.ui.kit.Theme;
import app.ui.kit.Ui;
import com.formdev.flatlaf.util.UIScale;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Jendela utama: sidebar menu (bisa diciutkan) + header + area halaman dengan transisi. */
public class MainFrame extends JFrame {
    private static final int LEBAR = 232, CIUT = 72;

    private static final class Nav {
        final String key, label; final Icons.Name icon; final Supplier<Page> make;
        Nav(String key, String label, Icons.Name icon, Supplier<Page> make) {
            this.key = key; this.label = label; this.icon = icon; this.make = make;
        }
    }

    private final List<Nav> navs = new ArrayList<>();
    private final Map<String, Page> pages = new HashMap<>();
    private final Map<String, NavItem> items = new HashMap<>();
    private final CardLayout cards = new CardLayout();
    private final Anim.FadePanel content = new Anim.FadePanel(cards);
    private final JPanel sidebar = new JPanel(new BorderLayout());
    private final JLabel judul = Ui.title("", 20f);
    private final JLabel brandText = new JLabel("<html><b>Perpustakaan</b><br><span style='font-size:9px'>SMAN 1 Cimaragas</span></html>");
    private final JButton tema = Ui.ghost(null, null);
    private boolean collapsed, userToggled, otoSempit;
    private Timer clock;
    private Timer sidebarAnim;

    public MainFrame() {
        super("Perpustakaan SMAN 1 Cimaragas");
        setIconImage(LoginFrame.LOGO);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(UIScale.scale(new Dimension(900, 600)));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);

        daftarMenu();
        JPanel main = new Ui.Bg(new BorderLayout());
        main.add(header(), BorderLayout.NORTH);
        content.setBorder(BorderFactory.createEmptyBorder(4, 24, 24, 24));
        main.add(content, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                boolean sempit = getWidth() < UIScale.scale(1100);
                // pilihan manual berlaku sampai jendela melewati batas lebar; setelah itu kembali otomatis
                if (sempit != otoSempit) { otoSempit = sempit; userToggled = false; }
                if (!userToggled) setCollapsed(sempit, true);
            }
        });
        shortcuts();
        open(navs.get(0).key);
    }

    private void daftarMenu() {
        add("dashboard", "Dashboard", Icons.Name.HOME, () -> new app.ui.pages.DashboardPage(this), false);
        add("buku", "Buku", Icons.Name.BOOK, app.ui.pages.BukuPage::new, false);
        add("anggota", "Anggota", Icons.Name.USERS, app.ui.pages.AnggotaPage::new, false);
        add("pinjam", "Peminjaman", Icons.Name.PINJAM, app.ui.pages.PeminjamanPage::new, false);
        add("kembali", "Pengembalian", Icons.Name.KEMBALI, app.ui.pages.PengembalianPage::new, false);
        add("riwayat", "Riwayat", Icons.Name.HISTORY, app.ui.pages.RiwayatPage::new, false);
        add("petugas", "Petugas", Icons.Name.PETUGAS, app.ui.pages.PetugasPage::new, true);
        add("laporan", "Laporan", Icons.Name.LAPORAN, app.ui.pages.LaporanPage::new, true);
    }

    private void add(String key, String label, Icons.Name icon, Supplier<Page> make, boolean kepalaSaja) {
        if (!kepalaSaja || Session.isKepala()) navs.add(new Nav(key, label, icon, make));
    }

    /** Buka halaman berdasarkan kunci menu (dipakai juga oleh tombol cepat di Dashboard). */
    public void open(String key) {
        Nav nav = navs.stream().filter(n -> n.key.equals(key)).findFirst().orElse(null);
        if (nav == null) return;
        Page p = pages.get(key);
        if (p == null) {
            p = nav.make.get();
            pages.put(key, p);
            content.add(p.view(), key);
        }
        items.values().forEach(i -> i.setActive(false));
        items.get(key).setActive(true);
        judul.setText(p.title());
        p.refresh();
        cards.show(content, key);
        content.fadeIn(240);
        JComponent v = p.view();
        SwingUtilities.invokeLater(() -> {
            javax.swing.JTextField cari = firstTextField(v);
            if (cari != null) cari.requestFocusInWindow();
        });
    }

    private static javax.swing.JTextField firstTextField(java.awt.Container c) {
        for (java.awt.Component k : c.getComponents()) {
            if (k instanceof javax.swing.JTextField && k.isShowing() && ((javax.swing.JTextField) k).isEditable()) return (javax.swing.JTextField) k;
            if (k instanceof java.awt.Container) {
                javax.swing.JTextField r = firstTextField((java.awt.Container) k);
                if (r != null) return r;
            }
        }
        return null;
    }

    // ---------- sidebar ----------

    private JComponent buildSidebar() {
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(UIScale.scale(LEBAR), 0));

        JPanel top = Ui.clear(new BorderLayout(10, 0));
        top.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 12));
        JLabel logo = new JLabel(new ImageIcon(LoginFrame.LOGO.getScaledInstance(36, 35, Image.SCALE_SMOOTH)));
        brandText.setForeground(Color.WHITE);
        top.add(logo, BorderLayout.WEST);
        top.add(brandText, BorderLayout.CENTER);

        JPanel menu = Ui.clear(null);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        int i = 1;
        for (Nav n : navs) {
            NavItem it = new NavItem(n.label, n.icon, "Ctrl+" + i++);
            it.addActionListener(() -> open(n.key));
            items.put(n.key, it);
            menu.add(it);
            menu.add(Box.createVerticalStrut(4));
        }

        NavItem toggle = new NavItem("Ciutkan menu", Icons.Name.MENU, null);
        toggle.addActionListener(() -> { userToggled = true; setCollapsed(!collapsed, true); });
        JPanel bottom = Ui.clear(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(6, 12, 16, 12));
        bottom.add(toggle);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private void setCollapsed(boolean c, boolean animate) {
        if (c == collapsed) return;
        collapsed = c;
        brandText.setVisible(!c);
        items.values().forEach(it -> it.setCollapsed(c));
        for (java.awt.Component comp : ((JPanel) sidebar.getComponent(2)).getComponents())
            if (comp instanceof NavItem) ((NavItem) comp).setCollapsed(c);
        int from = sidebar.getPreferredSize().width, to = UIScale.scale(c ? CIUT : LEBAR);
        if (sidebarAnim != null) sidebarAnim.stop();
        if (!animate) { sidebar.setPreferredSize(new Dimension(to, 0)); sidebar.revalidate(); return; }
        sidebarAnim = Anim.run(220, t -> {
            sidebar.setPreferredSize(new Dimension((int) Math.round(from + (to - from) * t), 0));
            sidebar.revalidate();
        }, null);
    }

    // ---------- header ----------

    private JComponent header() {
        JPanel h = Ui.clear(new BorderLayout(12, 0));
        h.setBorder(BorderFactory.createEmptyBorder(18, 24, 14, 24));

        JLabel tanggal = Ui.muted("");
        JPanel left = Ui.clear(new BorderLayout());
        left.add(judul, BorderLayout.CENTER);
        left.add(tanggal, BorderLayout.SOUTH);
        SimpleDateFormat fmt = new SimpleDateFormat("EEEE, dd MMMM yyyy  •  HH:mm", new Locale("id", "ID"));
        clock = new Timer(1000, e -> tanggal.setText(fmt.format(new Date())));
        clock.setInitialDelay(0);
        clock.start();

        tema.setIcon(Icons.of(Theme.isDark() ? Icons.Name.SUN : Icons.Name.MOON, 18));
        tema.setToolTipText("Ganti tema terang/gelap (Ctrl+T)");
        tema.getAccessibleContext().setAccessibleName("Ganti tema");
        tema.addActionListener(e -> gantiTema());

        JLabel user = new JLabel("<html><div style='text-align:right'><b>" + esc(Session.nama) + "</b><br>"
                + (Session.isKepala() ? "Kepala Perpustakaan" : "Petugas") + "</div></html>");
        user.setIcon(Icons.of(Icons.Name.PETUGAS, 22));
        user.setIconTextGap(10);
        user.setHorizontalTextPosition(JLabel.LEFT);

        JButton keluar = Ui.secondary("Keluar", Icons.of(Icons.Name.LOGOUT, 16));
        keluar.addActionListener(e -> logout());

        JPanel right = Ui.clear(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        right.add(tema);
        right.add(user);
        right.add(keluar);
        h.add(left, BorderLayout.CENTER);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private void gantiTema() {
        Theme.toggle();
        tema.setIcon(Icons.of(Theme.isDark() ? Icons.Name.SUN : Icons.Name.MOON, 18));
        sidebar.setBackground(Theme.SIDEBAR);
        repaint();
    }

    private void logout() {
        if (!Ui.confirm(this, "Keluar", "Yakin ingin keluar dari aplikasi?")) return;
        Session.clear();
        clock.stop();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void shortcuts() {
        JComponent r = getRootPane();
        for (int i = 0; i < navs.size(); i++) {
            String key = navs.get(i).key;
            r.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, KeyEvent.CTRL_DOWN_MASK), "nav" + i);
            r.getActionMap().put("nav" + i, new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) { open(key); }
            });
        }
        r.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_T, KeyEvent.CTRL_DOWN_MASK), "tema");
        r.getActionMap().put("tema", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                gantiTema();
            }
        });
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;");
    }

    // ---------- item menu ----------

    /** Item sidebar: ikon + teks, sorotan aktif, hover halus, bisa difokus keyboard (Enter/Spasi). */
    static final class NavItem extends JComponent {
        private final String label;
        private final Icons.Name icon;
        private Runnable action;
        private boolean active, collapsed;
        private float hover;
        private Timer hoverAnim;

        NavItem(String label, Icons.Name icon, String shortcut) {
            this.label = label;
            this.icon = icon;
            setToolTipText(shortcut == null ? label : label + "  (" + shortcut + ")");
            setFocusable(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(javax.swing.UIManager.getFont("Label.font").deriveFont(Font.PLAIN, 14f));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(200, 44));
            setAlignmentX(LEFT_ALIGNMENT);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { animHover(1); }
                @Override public void mouseExited(MouseEvent e) { animHover(0); }
                @Override public void mouseClicked(MouseEvent e) { if (action != null) action.run(); }
            });
            addKeyListener(new java.awt.event.KeyAdapter() {
                @Override public void keyPressed(java.awt.event.KeyEvent e) {
                    if ((e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) && action != null) action.run();
                }
            });
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
                @Override public void focusLost(java.awt.event.FocusEvent e) { repaint(); }
            });
        }

        void addActionListener(Runnable r) { action = r; }
        void setActive(boolean a) { active = a; setFont(getFont().deriveFont(a ? Font.BOLD : Font.PLAIN)); repaint(); }
        void setCollapsed(boolean c) { collapsed = c; repaint(); }

        private void animHover(float to) {
            if (hoverAnim != null) hoverAnim.stop();
            float from = hover;
            hoverAnim = Anim.run(150, t -> { hover = (float) (from + (to - from) * t); repaint(); }, null);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (active) {
                g2.setColor(new Color(0x0E8A68));
                g2.fillRoundRect(0, 0, w, h, 12, 12);
            } else if (hover > 0) {
                g2.setColor(new Color(255, 255, 255, (int) (28 * hover)));
                g2.fillRoundRect(0, 0, w, h, 12, 12);
            }
            if (isFocusOwner() && !active) {
                g2.setColor(new Color(255, 255, 255, 160));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 12, 12);
            }
            Color fg = active ? Color.WHITE : new Color(255, 255, 255, 210);
            int ix = collapsed ? (w - 20) / 2 : 14;
            Icons.of(icon, 20, fg).paintIcon(this, g2, ix, (h - 20) / 2);
            if (!collapsed) {
                g2.setColor(fg);
                g2.setFont(getFont());
                g2.drawString(label, 46, (h + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
            }
            g2.dispose();
        }
    }
}
