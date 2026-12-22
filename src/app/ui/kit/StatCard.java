package app.ui.kit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Kartu statistik: ikon dalam lingkaran berwarna, angka besar (beranimasi), judul. */
public class StatCard extends Ui.Card {
    private final JLabel value = new JLabel("0");

    public StatCard(String judul, Icons.Name icon, Color warna) {
        super(new BorderLayout(14, 0));
        JComponent badge = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 36));
                g2.fillOval(0, 0, 48, 48);
                Icons.of(icon, 24, warna).paintIcon(this, g2, 12, 12);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(48, 48));
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(badge, BorderLayout.NORTH);

        value.setFont(value.getFont().deriveFont(Font.BOLD, 28f));
        JLabel title = Ui.muted(judul);
        JPanel text = new JPanel(new BorderLayout());
        text.setOpaque(false);
        text.add(value, BorderLayout.CENTER);
        text.add(title, BorderLayout.SOUTH);
        add(left, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
    }

    public void setValue(int v) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        Anim.run(700, t -> value.setText(f.format(Math.round(v * t))), null);
    }
}
