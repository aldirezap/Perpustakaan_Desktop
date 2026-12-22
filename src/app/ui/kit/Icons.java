package app.ui.kit;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;
import javax.swing.UIManager;

/** Ikon garis vektor (grid 24x24, gaya Lucide). Warna null = ikut warna teks tema. */
public final class Icons implements Icon {
    public enum Name { HOME, BOOK, USERS, PINJAM, KEMBALI, HISTORY, PETUGAS, LAPORAN, SEARCH, PLUS, EDIT, TRASH,
        SUN, MOON, LOGOUT, MENU, ALERT, CHECK, CLOCK, EYE, LOST, REFRESH, PRINT }

    private final Name name;
    private final int size;
    private final Color color;

    private Icons(Name name, int size, Color color) { this.name = name; this.size = size; this.color = color; }

    public static Icons of(Name n) { return new Icons(n, 18, null); }
    public static Icons of(Name n, int size) { return new Icons(n, size, null); }
    public static Icons of(Name n, int size, Color c) { return new Icons(n, size, c); }

    @Override public int getIconWidth() { return size; }
    @Override public int getIconHeight() { return size; }

    @Override
    public void paintIcon(Component c, Graphics g0, int x, int y) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        Color col = color != null ? color : (c != null && c.getForeground() != null ? c.getForeground() : UIManager.getColor("Label.foreground"));
        if (c != null && !c.isEnabled()) col = UIManager.getColor("Label.disabledForeground");
        g.setColor(col);
        g.translate(x, y);
        double s = size / 24.0;
        g.scale(s, s);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        draw(g);
        g.dispose();
    }

    private void draw(Graphics2D g) {
        switch (name) {
            case HOME: g.draw(path(3, 10, 12, 3, 21, 10, 21, 21, 3, 21, 3, 10)); g.draw(path(9, 21, 9, 14, 15, 14, 15, 21)); break;
            case BOOK:
                g.draw(new RoundRectangle2D.Double(4, 3, 16, 18, 3, 3));
                g.draw(new Line2D.Double(8, 3, 8, 21)); g.draw(new Line2D.Double(11, 8, 16, 8)); break;
            case USERS:
                g.draw(new Ellipse2D.Double(5, 4, 8, 8)); g.draw(new Arc2D.Double(2, 14, 14, 12, 0, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(14, 4, 7, 8, -90, 180, Arc2D.OPEN)); g.draw(new Arc2D.Double(15, 14, 7, 12, 0, 90, Arc2D.OPEN)); break;
            case PINJAM:
                g.draw(new RoundRectangle2D.Double(3, 3, 18, 18, 5, 5));
                g.draw(new Line2D.Double(9, 15, 15, 9)); g.draw(path(10, 9, 15, 9, 15, 14)); break;
            case KEMBALI:
                g.draw(new RoundRectangle2D.Double(3, 3, 18, 18, 5, 5));
                g.draw(new Line2D.Double(15, 9, 9, 15)); g.draw(path(9, 10, 9, 15, 14, 15)); break;
            case HISTORY:
                g.draw(new Arc2D.Double(3, 3, 18, 18, 150, -300, Arc2D.OPEN)); g.draw(path(3, 5, 4.2, 7.5, 7, 7));
                g.draw(path(12, 7, 12, 12, 15, 14)); break;
            case CLOCK: g.draw(new Ellipse2D.Double(3, 3, 18, 18)); g.draw(path(12, 7, 12, 12, 15, 14)); break;
            case PETUGAS:
                g.draw(new Ellipse2D.Double(8, 3, 8, 8)); g.draw(new Arc2D.Double(4, 14, 16, 14, 0, 180, Arc2D.OPEN));
                g.draw(path(12, 14, 12, 18)); break;
            case LAPORAN:
                g.draw(path(14, 3, 6, 3, 6, 21, 18, 21, 18, 7, 14, 3, 14, 7, 18, 7));
                g.draw(new Line2D.Double(9, 12, 15, 12)); g.draw(new Line2D.Double(9, 16, 15, 16)); break;
            case PRINT:
                g.draw(path(6, 9, 6, 3, 18, 3, 18, 9)); g.draw(new RoundRectangle2D.Double(3, 9, 18, 8, 3, 3));
                g.draw(new Line2D.Double(7, 14, 17, 14)); g.draw(path(7, 17, 7, 21, 17, 21, 17, 17)); break;
            case SEARCH: g.draw(new Ellipse2D.Double(4, 4, 13, 13)); g.draw(new Line2D.Double(15, 15, 20, 20)); break;
            case PLUS: g.draw(new Line2D.Double(12, 5, 12, 19)); g.draw(new Line2D.Double(5, 12, 19, 12)); break;
            case EDIT: g.draw(path(4, 20, 4, 16, 15, 5, 19, 9, 8, 20, 4, 20)); g.draw(new Line2D.Double(13, 7, 17, 11)); break;
            case TRASH:
                g.draw(new Line2D.Double(4, 6, 20, 6)); g.draw(path(9, 6, 9, 3, 15, 3, 15, 6));
                g.draw(path(6, 6, 7, 21, 17, 21, 18, 6)); break;
            case SUN:
                g.draw(new Ellipse2D.Double(8, 8, 8, 8));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g.draw(new Line2D.Double(12 + Math.cos(a) * 7, 12 + Math.sin(a) * 7, 12 + Math.cos(a) * 9.5, 12 + Math.sin(a) * 9.5));
                }
                break;
            case MOON: g.draw(new Arc2D.Double(3, 3, 18, 18, 60, 270, Arc2D.OPEN)); g.draw(new Arc2D.Double(9, 2, 13, 13, 150, 120, Arc2D.OPEN)); break;
            case LOGOUT:
                g.draw(path(10, 3, 5, 3, 5, 21, 10, 21)); g.draw(new Line2D.Double(10, 12, 20, 12)); g.draw(path(16, 8, 20, 12, 16, 16)); break;
            case MENU: for (int yy = 6; yy <= 18; yy += 6) g.draw(new Line2D.Double(4, yy, 20, yy)); break;
            case ALERT:
                g.draw(path(12, 3, 22, 20, 2, 20, 12, 3)); g.draw(new Line2D.Double(12, 9, 12, 13)); g.fill(new Ellipse2D.Double(11, 16, 2, 2)); break;
            case CHECK: g.draw(new Ellipse2D.Double(3, 3, 18, 18)); g.draw(path(8, 12, 11, 15, 16, 9)); break;
            case EYE: g.draw(path(2, 12, 7, 6, 12, 5, 17, 6, 22, 12, 17, 18, 12, 19, 7, 18, 2, 12)); g.draw(new Ellipse2D.Double(9, 9, 6, 6)); break;
            case LOST: g.draw(new RoundRectangle2D.Double(4, 3, 16, 18, 3, 3)); g.draw(new Line2D.Double(9, 9, 15, 15)); g.draw(new Line2D.Double(15, 9, 9, 15)); break;
            case REFRESH: g.draw(new Arc2D.Double(4, 4, 16, 16, 90, 270, Arc2D.OPEN)); g.draw(path(12, 1, 12, 4, 15, 4)); break;
        }
    }

    private static Path2D path(double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) p.lineTo(xy[i], xy[i + 1]);
        return p;
    }
}
