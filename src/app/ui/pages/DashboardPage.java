package app.ui.pages;

import app.core.Session;
import app.dao.StatsDao;
import app.ui.MainFrame;
import app.ui.Page;
import app.ui.kit.Icons;
import app.ui.kit.StatCard;
import app.ui.kit.Theme;
import app.ui.kit.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalTime;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

public class DashboardPage implements Page {
    private final JPanel view = Ui.clear(new BorderLayout(0, 18));
    private final JLabel sapa = Ui.title("", 22f);
    private final StatCard buku = new StatCard("Eksemplar buku tersedia", Icons.Name.BOOK, Theme.INFO);
    private final StatCard anggota = new StatCard("Anggota terdaftar", Icons.Name.USERS, Theme.ACCENT);
    private final StatCard dipinjam = new StatCard("Sedang dipinjam", Icons.Name.PINJAM, Theme.WARNING);
    private final StatCard telat = new StatCard("Terlambat dikembalikan", Icons.Name.ALERT, Theme.DANGER);
    private final JTable jatuhTempo = Ui.table(StatsDao.KOLOM_JATUH_TEMPO);
    private final JComponent scroll;

    public DashboardPage(MainFrame main) {
        JPanel head = Ui.clear(new BorderLayout());
        head.add(sapa, BorderLayout.NORTH);
        head.add(Ui.muted("Berikut ringkasan perpustakaan hari ini."), BorderLayout.SOUTH);

        GridLayout grid = new GridLayout(1, 4, 16, 16);
        JPanel stats = Ui.clear(grid);
        for (StatCard c : new StatCard[]{buku, anggota, dipinjam, telat}) stats.add(c);

        // tabel jatuh tempo
        jatuhTempo.putClientProperty("emptyText", "Tidak ada buku yang jatuh tempo hari ini");
        Ui.Card tabel = new Ui.Card(new BorderLayout(0, 12));
        JPanel th = Ui.clear(new BorderLayout());
        th.add(Ui.title("Jatuh tempo hari ini", 16f), BorderLayout.NORTH);
        th.add(Ui.muted("Ingatkan peminjam agar mengembalikan buku tepat waktu."), BorderLayout.SOUTH);
        tabel.add(th, BorderLayout.NORTH);
        tabel.add(Ui.scroll(jatuhTempo), BorderLayout.CENTER);

        // aksi cepat
        Ui.Card aksi = new Ui.Card(new BorderLayout(0, 12));
        aksi.add(Ui.title("Aksi cepat", 16f), BorderLayout.NORTH);
        GridLayout tombolGrid = new GridLayout(0, 1, 8, 8);
        JPanel tombol = Ui.clear(tombolGrid);
        tombol.add(quick(Ui.primary("Pinjam buku", Icons.of(Icons.Name.PINJAM, 16, Color.WHITE)), () -> main.open("pinjam")));
        tombol.add(quick(Ui.secondary("Pengembalian", Icons.of(Icons.Name.KEMBALI, 16)), () -> main.open("kembali")));
        tombol.add(quick(Ui.secondary("Tambah anggota", Icons.of(Icons.Name.USERS, 16)), () -> main.open("anggota")));
        tombol.add(quick(Ui.secondary("Lihat riwayat", Icons.of(Icons.Name.HISTORY, 16)), () -> main.open("riwayat")));
        JPanel tombolWrap = Ui.clear(new BorderLayout());
        tombolWrap.add(tombol, BorderLayout.NORTH);
        aksi.add(tombolWrap, BorderLayout.CENTER);
        aksi.setPreferredSize(new Dimension(250, 0));

        JPanel bawah = Ui.clear(new BorderLayout(16, 16));
        bawah.add(tabel, BorderLayout.CENTER);
        bawah.add(aksi, BorderLayout.EAST);

        JPanel top = Ui.clear(new BorderLayout(0, 18));
        top.add(head, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);
        view.add(top, BorderLayout.NORTH);
        view.add(bawah, BorderLayout.CENTER);

        scroll = Ui.scrollPage(view, 560);
        // responsif: kartu 2x2, aksi cepat jadi satu baris di atas tabel bila sempit
        scroll.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                boolean sempit = scroll.getWidth() < 860;
                int rows = sempit ? 2 : 1;
                if (grid.getRows() != rows) {
                    grid.setRows(rows);
                    grid.setColumns(sempit ? 2 : 4);
                    bawah.remove(aksi);
                    tombolGrid.setRows(sempit ? 1 : 0);
                    tombolGrid.setColumns(sempit ? 4 : 1);
                    aksi.setPreferredSize(sempit ? null : new Dimension(250, 0));
                    bawah.add(aksi, sempit ? BorderLayout.NORTH : BorderLayout.EAST);
                    view.revalidate();
                }
            }
        });
    }

    private static JComponent quick(JButton b, Runnable r) {
        b.setHorizontalAlignment(JButton.LEFT);
        b.addActionListener(e -> r.run());
        return b;
    }

    @Override public String title() { return "Dashboard"; }
    @Override public JComponent view() { return scroll; }

    @Override
    public void refresh() {
        int jam = LocalTime.now().getHour();
        String waktu = jam < 11 ? "pagi" : jam < 15 ? "siang" : jam < 18 ? "sore" : "malam";
        sapa.setText("Selamat " + waktu + ", " + Session.nama);
        Ui.async(view, () -> new Object[]{StatsDao.ringkasan(), StatsDao.jatuhTempoHariIni()}, r -> {
            int[] s = (int[]) r[0];
            buku.setValue(s[0]);
            anggota.setValue(s[1]);
            dipinjam.setValue(s[2]);
            telat.setValue(s[3]);
            @SuppressWarnings("unchecked") List<Object[]> rows = (List<Object[]>) r[1];
            Ui.fill(jatuhTempo, rows);
        });
    }
}
