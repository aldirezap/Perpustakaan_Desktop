package app.ui;

import app.dao.AuthDao;
import app.dao.Db;
import app.ui.kit.Anim;
import app.ui.kit.FormField;
import app.ui.kit.Icons;
import app.ui.kit.Theme;
import app.ui.kit.Toast;
import app.ui.kit.Ui;
import com.formdev.flatlaf.util.UIScale;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame {
    static final Image LOGO = new ImageIcon(LoginFrame.class.getResource("/image/logo.png")).getImage();

    private final JToggleButton kepala = new JToggleButton("Kepala Perpustakaan");
    private final JToggleButton petugas = new JToggleButton("Petugas");
    private final FormField user = new FormField("Username", new JTextField());
    private final FormField pass = new FormField("Password", new JPasswordField());
    private final JButton masuk = Ui.primary("Masuk", null);
    private final JPanel banner = new JPanel(new BorderLayout(10, 0));
    private final JPanel brand;
    private final Ui.Card card = new Ui.Card(new BorderLayout());

    public LoginFrame() {
        super("Masuk — Perpustakaan SMAN 1 Cimaragas");
        setIconImage(LOGO);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(UIScale.scale(new Dimension(520, 560)));
        setSize(UIScale.scale(new Dimension(960, 620)));
        setLocationRelativeTo(null);

        brand = brandPanel();
        Ui.Bg right = new Ui.Bg(new GridBagLayout());
        right.add(formCard(), new GridBagConstraints());

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(brand);
        root.add(right);
        setContentPane(root);

        // responsif: panel merek disembunyikan bila jendela sempit
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                boolean wide = getWidth() >= UIScale.scale(820);
                if (brand.isVisible() != wide) {
                    brand.setVisible(wide);
                    root.setLayout(wide ? new GridLayout(1, 2) : new GridLayout(1, 1));
                    root.revalidate();
                }
            }
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent e) { user.input.requestFocusInWindow(); }
        });
        cekDatabase();
    }

    private JPanel brandPanel() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x173A5E), getWidth(), getHeight(), new Color(0x0E8A68)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(-120, getHeight() - 260, 380, 380);
                g2.fillOval(getWidth() - 180, -120, 300, 300);
                g2.dispose();
            }
        };
        JPanel col = Ui.clear(null);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel(new ImageIcon(LOGO.getScaledInstance(96, 94, Image.SCALE_SMOOTH)));
        JLabel t1 = new JLabel("PERPUSTAKAAN");
        t1.setFont(t1.getFont().deriveFont(Font.BOLD, 30f));
        JLabel t2 = new JLabel("SMA Negeri 1 Cimaragas");
        t2.setFont(t2.getFont().deriveFont(16f));
        JLabel t3 = new JLabel("<html><div style='text-align:center;width:260px'>Kelola buku, anggota, dan peminjaman dalam satu tempat.</div></html>");
        t3.setFont(t3.getFont().deriveFont(13f));
        for (JLabel l : new JLabel[]{logo, t1, t2, t3}) {
            l.setForeground(Color.WHITE);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
            l.setHorizontalAlignment(SwingConstants.CENTER);
        }
        t3.setForeground(new Color(255, 255, 255, 200));
        col.add(logo);
        col.add(Box.createVerticalStrut(18));
        col.add(t1);
        col.add(Box.createVerticalStrut(4));
        col.add(t2);
        col.add(Box.createVerticalStrut(22));
        col.add(t3);
        p.add(col);
        return p;
    }

    private JComponent formCard() {
        JPanel col = Ui.clear(null);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        JLabel h = Ui.title("Selamat datang", 24f);
        JLabel sub = Ui.muted("Masuk untuk mengelola perpustakaan");

        // banner kesalahan koneksi database
        banner.setOpaque(true);
        banner.setBackground(new Color(0xFDECEC));
        banner.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel bt = new JLabel("<html><b>Database tidak terhubung.</b><br>Pastikan MySQL sudah berjalan.</html>",
                Icons.of(Icons.Name.ALERT, 18, Theme.DANGER), SwingConstants.LEFT);
        bt.setForeground(new Color(0x9B1C1C));
        JButton retry = Ui.secondary("Coba lagi", Icons.of(Icons.Name.REFRESH, 14));
        retry.addActionListener(e -> cekDatabase());
        banner.add(bt, BorderLayout.CENTER);
        banner.add(retry, BorderLayout.EAST);
        banner.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        banner.setVisible(false);

        // pilihan peran (segmented)
        JPanel seg = new JPanel(new GridLayout(1, 2, 4, 0));
        seg.setOpaque(false);
        ButtonGroup g = new ButtonGroup();
        for (JToggleButton b : new JToggleButton[]{kepala, petugas}) {
            b.putClientProperty(FlatClientProperties.STYLE,
                    "selectedBackground:#0E8A68; selectedForeground:#FFFFFF; font:bold; arc:10; margin:8,10,8,10");
            b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            g.add(b);
            seg.add(b);
            b.addActionListener(e -> gantiPeran());
        }
        kepala.setSelected(true);

        ((JTextField) user.input).putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan username");
                JPasswordField pf = (JPasswordField) pass.input;
        pf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan password");
        pf.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true; margin: 8,10,8,10");

        masuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        masuk.addActionListener(e -> login());
        ((JTextField) user.input).addActionListener(e -> pf.requestFocusInWindow());
        pf.addActionListener(e -> login());
        getRootPane().setDefaultButton(masuk);

        for (JComponent c : new JComponent[]{h, sub, banner, seg, user, pass, masuk}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(h);
        col.add(Box.createVerticalStrut(4));
        col.add(sub);
        col.add(Box.createVerticalStrut(18));
        col.add(banner);
        col.add(Box.createVerticalStrut(10));
        col.add(seg);
        col.add(Box.createVerticalStrut(18));
        col.add(user);
        col.add(Box.createVerticalStrut(6));
        col.add(pass);
        col.add(Box.createVerticalStrut(14));
        col.add(masuk);

        card.setBorder(BorderFactory.createEmptyBorder(30, 32, 30, 32));
        card.add(col);
        java.awt.Component strut = Box.createHorizontalStrut(316); // lebar kartu minimum
        ((JComponent) strut).setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(strut);
        JPanel wrap = Ui.clear(new BorderLayout());
        wrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        wrap.add(card);
        return wrap;
    }

    private void gantiPeran() {
        boolean k = kepala.isSelected();
        ((JLabel) user.getComponent(0)).setText(k ? "Username" : "ID Petugas");
        ((JTextField) user.input).putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, k ? "Masukkan username" : "Contoh: PTGS01");
        user.setError(null);
        pass.setError(null);
        user.input.requestFocusInWindow();
    }

    private void cekDatabase() {
        Ui.async(this, () -> { Db.con(); AuthDao.migrate(); return true; },
                Ui.then(ok -> banner.setVisible(false), err -> { banner.setVisible(true); revalidate(); }));
    }

    private void login() {
        String u = user.getText(), p = new String(((JPasswordField) pass.input).getPassword());
        user.setError(u.isEmpty() ? (kepala.isSelected() ? "Username wajib diisi" : "ID petugas wajib diisi") : null);
        pass.setError(p.isEmpty() ? "Password wajib diisi" : null);
        if (u.isEmpty() || p.isEmpty()) { shake(); return; }

        masuk.setEnabled(false);
        masuk.setText("Memproses...");
        String role = kepala.isSelected() ? "kepala" : "petugas";
        Ui.async(this, () -> AuthDao.login(role, u, p), Ui.then(ok -> {
            masuk.setEnabled(true);
            masuk.setText("Masuk");
            banner.setVisible(false);
            if (ok) {
                MainFrame m = new MainFrame();
                m.setVisible(true);
                dispose();
                Toast.success(m, "Selamat datang, " + app.core.Session.nama + "!");
            } else {
                pass.setError("Username atau password salah");
                ((JPasswordField) pass.input).selectAll();
                pass.input.requestFocusInWindow();
                shake();
            }
        }, err -> {
            masuk.setEnabled(true);
            masuk.setText("Masuk");
            // kesalahan lain sudah tampil sebagai toast; banner hanya untuk database putus
            banner.setVisible(Db.PESAN_PUTUS.equals(err.getMessage()));
            revalidate();
        }));
    }

    /** Getar kecil saat gagal login. */
    private void shake() {
        Insets base = new Insets(0, 0, 0, 0);
        JComponent wrap = (JComponent) card.getParent();
        Anim.run(360, t -> {
            int dx = (int) Math.round(Math.sin(t * Math.PI * 6) * 8 * (1 - t));
            wrap.setBorder(BorderFactory.createEmptyBorder(base.top, base.left + Math.max(0, dx), base.bottom, base.right + Math.max(0, -dx)));
            wrap.revalidate();
        }, () -> { wrap.setBorder(BorderFactory.createEmptyBorder()); wrap.revalidate(); });
    }
}
