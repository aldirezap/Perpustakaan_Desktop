package app.ui.kit;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.util.function.DoubleConsumer;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Animasi ringan berbasis javax.swing.Timer (~60 fps, ease-out). */
public final class Anim {
    private Anim() {}

    /** Panggil onFrame(t) dengan t 0..1 (sudah di-ease) selama ms milidetik. */
    public static Timer run(int ms, DoubleConsumer onFrame, Runnable done) {
        long start = System.currentTimeMillis();
        Timer t = new Timer(15, null);
        t.addActionListener(e -> {
            double p = Math.min(1, (System.currentTimeMillis() - start) / (double) ms);
            onFrame.accept(1 - Math.pow(1 - p, 3));
            if (p >= 1) {
                t.stop();
                if (done != null) done.run();
            }
        });
        t.start();
        return t;
    }

    /** Panel yang isinya bisa di-fade + geser naik sedikit (transisi halaman). */
    public static class FadePanel extends JPanel {
        private float alpha = 1f;
        private int dy = 0;
        private Timer timer;

        public FadePanel(LayoutManager lm) { super(lm); setOpaque(false); }

        public void fadeIn(int ms) {
            if (timer != null) timer.stop();
            alpha = 0f;
            dy = 10;
            timer = run(ms, t -> { alpha = (float) t; dy = (int) Math.round(10 * (1 - t)); repaint(); }, null);
        }

        @Override
        public void paint(Graphics g) {
            if (alpha >= 1f) { super.paint(g); return; }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, alpha)));
            g2.translate(0, dy);
            super.paint(g2);
            g2.dispose();
        }
    }
}
