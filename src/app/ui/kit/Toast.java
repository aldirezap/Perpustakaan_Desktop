package app.ui.kit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Notifikasi kecil di pojok kanan bawah jendela; muncul halus lalu hilang sendiri. */
public final class Toast {
    private static JWindow current;

    private Toast() {}

    public static void success(Component parent, String msg) { show(parent, msg, Theme.ACCENT, Icons.Name.CHECK, 2500); }
    public static void error(Component parent, String msg) { show(parent, msg, Theme.DANGER, Icons.Name.ALERT, 4000); }
    public static void info(Component parent, String msg) { show(parent, msg, Theme.INFO, Icons.Name.CLOCK, 2500); }

    private static void show(Component parent, String msg, Color color, Icons.Name icon, int lamaMs) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> show(parent, msg, color, icon, lamaMs));
            return;
        }
        Window owner = parent == null ? null : (parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent));
        if (current != null) current.dispose();

        JWindow w = new JWindow(owner);
        current = w;
        JPanel p = new JPanel(new BorderLayout(10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.isDark() ? new Color(0x2B2D31) : new Color(0x1F2937));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(color);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 18));
        JLabel ic = new JLabel(Icons.of(icon, 20, color));
        JLabel tx = new JLabel("<html><div style='width:260px'>" + escape(msg) + "</div></html>");
        tx.setForeground(Color.WHITE);
        tx.setFont(tx.getFont().deriveFont(Font.PLAIN, 13f));
        p.add(ic, BorderLayout.WEST);
        p.add(tx, BorderLayout.CENTER);
        w.setContentPane(p);
        w.setBackground(new Color(0, 0, 0, 0));
        w.pack();
        w.setFocusableWindowState(false);

        Point base;
        if (owner != null && owner.isShowing()) {
            Point o = owner.getLocationOnScreen();
            base = new Point(o.x + owner.getWidth() - w.getWidth() - 24, o.y + owner.getHeight() - w.getHeight() - 24);
        } else {
            java.awt.Rectangle b = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            base = new Point(b.x + b.width - w.getWidth() - 24, b.y + b.height - w.getHeight() - 24);
        }
        boolean translucent = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.TRANSLUCENT);
        w.setLocation(base.x, base.y + 12);
        if (translucent) w.setOpacity(0f);
        w.setVisible(true);
        Anim.run(220, t -> {
            if (translucent) w.setOpacity((float) t);
            w.setLocation(base.x, base.y + (int) Math.round(12 * (1 - t)));
        }, null);

        Timer close = new Timer(lamaMs, e -> Anim.run(180, t -> {
            if (translucent) w.setOpacity((float) (1 - t));
        }, () -> { w.dispose(); if (current == w) current = null; }));
        close.setRepeats(false);
        close.start();
        p.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { w.dispose(); }
        });
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
