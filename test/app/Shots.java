package app;

import app.dao.AuthDao;
import app.ui.LoginFrame;
import app.ui.MainFrame;
import app.ui.kit.Theme;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;

/**
 * Screenshot aplikasi tanpa input OS: login lewat DAO, buka halaman, lukis jendela ke PNG.
 * Argumen: role user pass WxH folderOutput spesifikasi1,spesifikasi2,... [dark]
 * Spesifikasi: "halaman" atau "halaman:aksi|aksi..."; aksi diawali "dialog>" dijalankan pada dialog yang terbuka.
 * Contoh: "buku:klik=Tambah buku|dialog>klik=Simpan". Halaman "login" = layar login.
 */
public class Shots {
    public static void main(String[] a) throws Exception {
        String role = a[0], user = a[1], pass = a[2];
        String[] wh = a[3].split("x");
        int w = Integer.parseInt(wh[0]), h = Integer.parseInt(wh[1]);
        File out = new File(a[4]);
        out.mkdirs();
        boolean dark = a.length > 6 && a[6].equals("dark");
        SwingUtilities.invokeAndWait(() -> Theme.apply(dark));

        for (String spec : a[5].split(",")) {
            String key = spec.split(":")[0];
            JFrame[] f = new JFrame[1];
            SwingUtilities.invokeAndWait(() -> {
                if (key.equals("login")) {
                    f[0] = new LoginFrame();
                } else {
                    if (!AuthDao.login(role, user, pass)) throw new IllegalStateException("login gagal");
                    MainFrame m = new MainFrame();
                    m.setExtendedState(JFrame.NORMAL);
                    m.open(key);
                    f[0] = m;
                }
                f[0].setSize(w, h);
                f[0].setLocation(30, 30);
                f[0].setVisible(true);
            });
            Thread.sleep(2500); // tunggu data async & animasi selesai
            if (spec.contains(":")) {
                for (String aksi : spec.substring(spec.indexOf(':') + 1).split("\\|")) {
                    boolean keDialog = aksi.startsWith("dialog>");
                    String a2 = keDialog ? aksi.substring(7) : aksi;
                    SwingUtilities.invokeLater(() -> Probe.run(keDialog ? dialog() : f[0], a2));
                    Thread.sleep(1500);
                }
            }
            String name = spec.replaceAll("[^A-Za-z0-9_-]+", "_") + (dark ? "_dark" : "");
            save(f[0], new File(out, name + ".png"));
            JDialog d = dialog();
            if (d != null) save(d, new File(out, name + "_dialog.png"));
            SwingUtilities.invokeAndWait(() -> { for (Window win : Window.getWindows()) win.dispose(); });
        }
        System.exit(0);
    }

    static JDialog dialog() {
        for (Window win : Window.getWindows()) if (win instanceof JDialog && win.isShowing()) return (JDialog) win;
        return null;
    }

    static void save(Window win, File file) throws Exception {
        BufferedImage[] img = new BufferedImage[1];
        SwingUtilities.invokeAndWait(() -> {
            img[0] = new BufferedImage(win.getWidth(), win.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img[0].createGraphics();
            ((RootPaneContainer) win).getRootPane().paint(g);
            g.dispose();
        });
        ImageIO.write(img[0], "png", file);
        System.out.println("saved " + file.getName());
    }
}
