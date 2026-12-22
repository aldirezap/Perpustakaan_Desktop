package app.ui.kit;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;

/** FlowLayout yang melaporkan tinggi sebenarnya saat baris turun, agar isi tidak terpotong di jendela sempit. */
public class WrapLayout extends FlowLayout {
    public WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }

    private Dimension terakhir;

    @Override public Dimension preferredLayoutSize(Container target) { return ukuran(target, true); }

    /** Lebar baru bisa mengubah jumlah baris; minta tata letak ulang sekali bila tinggi berubah. */
    @Override public void layoutContainer(Container target) {
        super.layoutContainer(target);
        Dimension kini = ukuran(target, true);
        if (!kini.equals(terakhir)) {
            terakhir = kini;
            javax.swing.SwingUtilities.invokeLater(target::revalidate);
        }
    }

    @Override public Dimension minimumLayoutSize(Container target) {
        Dimension d = ukuran(target, false);
        d.width -= getHgap() + 1;
        return d;
    }

    private Dimension ukuran(Container target, boolean pref) {
        synchronized (target.getTreeLock()) {
            Container c = target;
            while (c.getSize().width == 0 && c.getParent() != null) c = c.getParent();
            int lebarTarget = c.getSize().width;
            if (lebarTarget == 0) lebarTarget = Integer.MAX_VALUE;

            Insets in = target.getInsets();
            int maks = lebarTarget - in.left - in.right - getHgap() * 2;
            Dimension total = new Dimension(0, 0);
            int lebarBaris = 0, tinggiBaris = 0;
            for (Component m : target.getComponents()) {
                if (!m.isVisible()) continue;
                Dimension d = pref ? m.getPreferredSize() : m.getMinimumSize();
                if (lebarBaris > 0 && lebarBaris + getHgap() + d.width > maks) {
                    tambahBaris(total, lebarBaris, tinggiBaris);
                    lebarBaris = 0;
                    tinggiBaris = 0;
                }
                if (lebarBaris > 0) lebarBaris += getHgap();
                lebarBaris += d.width;
                tinggiBaris = Math.max(tinggiBaris, d.height);
            }
            tambahBaris(total, lebarBaris, tinggiBaris);
            total.width += in.left + in.right + getHgap() * 2;
            total.height += in.top + in.bottom + getVgap() * 2;
            return total;
        }
    }

    private void tambahBaris(Dimension total, int w, int h) {
        total.width = Math.max(total.width, w);
        if (total.height > 0) total.height += getVgap();
        total.height += h;
    }
}
