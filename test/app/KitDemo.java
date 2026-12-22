package app;

import app.ui.kit.FormField;
import app.ui.kit.Icons;
import app.ui.kit.StatCard;
import app.ui.kit.Theme;
import app.ui.kit.Toast;
import app.ui.kit.Ui;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Etalase komponen UI kit (bukan bagian aplikasi). Argumen "dark" = mulai mode gelap. */
public class KitDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.apply(args.length > 0 && args[0].equals("dark"));
            JFrame f = new JFrame("Kit Demo");
            JPanel root = new JPanel(new BorderLayout(16, 16));
            root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            root.setBackground(Theme.page());

            JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
            stats.setOpaque(false);
            StatCard[] cards = {new StatCard("Total Buku", Icons.Name.BOOK, Theme.INFO),
                    new StatCard("Anggota", Icons.Name.USERS, Theme.ACCENT),
                    new StatCard("Dipinjam", Icons.Name.PINJAM, Theme.WARNING),
                    new StatCard("Terlambat", Icons.Name.ALERT, Theme.DANGER)};
            for (StatCard c : cards) stats.add(c);

            JTable t = Ui.table(new String[]{"Kode", "Nama", "Status", "Denda", "Tanggal"});
            Ui.badge(t, 2, v -> "Telat".equals(v) ? Theme.DANGER : Theme.ACCENT);
            Ui.money(t, 3);
            Ui.fill(t, Arrays.asList(new Object[]{"BK001", "Nur'aini", "Telat", 1500, java.sql.Date.valueOf("2026-01-05")},
                    new Object[]{"BK002", "Yasir", "Tidak telat", 0, java.sql.Date.valueOf("2026-02-11")},
                    new Object[]{"BK003", "Aldi", "Telat", 4000, java.sql.Date.valueOf("2026-03-01")}));
            Ui.Card tableCard = new Ui.Card(new BorderLayout(0, 12));
            JTextField cari = Ui.searchField("Cari...", q -> Toast.info(f, "Cari: " + q));
            tableCard.add(cari, BorderLayout.NORTH);
            tableCard.add(Ui.scroll(t), BorderLayout.CENTER);

            FormField nama = new FormField("Nama", new JTextField());
            nama.setError("Nama wajib diisi");
            Ui.Card form = new Ui.Card(new BorderLayout(0, 12));
            form.add(nama, BorderLayout.NORTH);
            JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            btns.setOpaque(false);
            btns.add(Ui.primary("Simpan", Icons.of(Icons.Name.CHECK, 16, java.awt.Color.WHITE)));
            btns.add(Ui.secondary("Batal", null));
            btns.add(Ui.danger("Hapus", Icons.of(Icons.Name.TRASH, 16, java.awt.Color.WHITE)));
            javax.swing.JButton ok = Ui.ghost("Toast sukses", Icons.of(Icons.Name.CHECK));
            ok.addActionListener(e -> Toast.success(f, "Data berhasil disimpan"));
            javax.swing.JButton err = Ui.ghost("Toast error", Icons.of(Icons.Name.ALERT));
            err.addActionListener(e -> Toast.error(f, "Data tidak bisa dihapus karena masih punya riwayat transaksi."));
            javax.swing.JButton theme = Ui.ghost("Tema", Icons.of(Icons.Name.MOON));
            theme.addActionListener(e -> { Theme.toggle(); root.setBackground(Theme.page()); });
            btns.add(ok); btns.add(err); btns.add(theme);
            form.add(btns, BorderLayout.CENTER);

            JPanel icons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
            icons.setOpaque(false);
            for (Icons.Name n : Icons.Name.values()) icons.add(new javax.swing.JLabel(Icons.of(n, 24)));
            form.add(icons, BorderLayout.SOUTH);

            root.add(stats, BorderLayout.NORTH);
            root.add(tableCard, BorderLayout.CENTER);
            root.add(form, BorderLayout.SOUTH);
            f.setContentPane(root);
            f.setSize(1100, 720);
            f.setLocationRelativeTo(null);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setVisible(true);
            for (int i = 0; i < 4; i++) cards[i].setValue(new int[]{315, 32, 7, 2}[i]);
            Toast.success(f, "Data berhasil disimpan");
        });
    }
}
