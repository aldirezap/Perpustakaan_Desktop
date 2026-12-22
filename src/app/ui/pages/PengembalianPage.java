package app.ui.pages;

import app.core.Denda;
import app.dao.TransaksiDao;
import app.ui.Page;
import app.ui.kit.Icons;
import app.ui.kit.Theme;
import app.ui.kit.Toast;
import app.ui.kit.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Daftar buku yang belum kembali; pilih satu untuk dikembalikan, diperpanjang, atau dilaporkan hilang. */
public class PengembalianPage implements Page {
    private final JPanel view = Ui.clear(new BorderLayout(16, 16));
    private final JTable table = Ui.table(TransaksiDao.KOLOM_PINJAM);
    private final JTextField cari = Ui.searchField("Cari kode pinjam, nama, atau judul...", q -> refresh());
    private final JLabel jumlah = Ui.muted("");
    private final JLabel detail = new JLabel();
    private final JLabel denda = Ui.title("-", 26f);
    private final JLabel dendaKet = Ui.muted("Pilih peminjaman di tabel");
    private final JButton kembali = Ui.primary("Kembalikan", Icons.of(Icons.Name.KEMBALI, 16, Color.WHITE));
    private final JButton perpanjang = Ui.secondary("Perpanjang 7 hari", Icons.of(Icons.Name.CLOCK, 16));
    private final JButton hilang = Ui.danger("Buku hilang", Icons.of(Icons.Name.LOST, 16, Color.WHITE));
    private Object[] dipilih;

    public PengembalianPage() {
        LocalDate today = LocalDate.now();
        Ui.rowTint(table, r -> {
            Object jt = table.getModel().getValueAt(r, 6);
            boolean telat = jt instanceof java.sql.Date && ((java.sql.Date) jt).toLocalDate().isBefore(LocalDate.now());
            return telat ? (Theme.isDark() ? new Color(0x4A2326) : new Color(0xFDECEC)) : null;
        });
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) pilih(); });
        int[] lebar = {80, 80, 130, 80, 240, 105, 105};
        for (int i = 0; i < lebar.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        // ID anggota & kode buku tetap di model (dipakai detail), disembunyikan agar tanggal muat
        table.removeColumn(table.getColumnModel().getColumn(3));
        table.removeColumn(table.getColumnModel().getColumn(1));

        Ui.Card daftar = new Ui.Card(new BorderLayout(0, 10));
        JPanel head = Ui.clear(new BorderLayout(10, 0));
        head.add(cari, BorderLayout.CENTER);
        head.add(jumlah, BorderLayout.EAST);
        JLabel legenda = Ui.muted("Baris merah = sudah lewat jatuh tempo (" + Ui.tanggal(today) + ")");
        JPanel atas = Ui.clear(new BorderLayout(0, 6));
        atas.add(head, BorderLayout.NORTH);
        atas.add(legenda, BorderLayout.SOUTH);
        daftar.add(atas, BorderLayout.NORTH);
        daftar.add(Ui.scroll(table), BorderLayout.CENTER);

        Ui.Card panel = new Ui.Card(new BorderLayout(0, 14));
        JPanel info = Ui.clear(new BorderLayout(0, 10));
        info.add(Ui.title("Detail pengembalian", 15f), BorderLayout.NORTH);
        info.add(detail, BorderLayout.CENTER);
        JPanel dendaBox = Ui.clear(new BorderLayout());
        dendaBox.add(Ui.muted("Denda"), BorderLayout.NORTH);
        dendaBox.add(denda, BorderLayout.CENTER);
        dendaBox.add(dendaKet, BorderLayout.SOUTH);
        info.add(dendaBox, BorderLayout.SOUTH);
        JPanel tombol = Ui.clear(new GridLayout(0, 1, 0, 8));
        tombol.add(kembali);
        tombol.add(perpanjang);
        tombol.add(hilang);
        panel.add(info, BorderLayout.NORTH);
        panel.add(tombol, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(320, 0));

        kembali.addActionListener(e -> proses("kembali"));
        perpanjang.addActionListener(e -> proses("perpanjang"));
        hilang.addActionListener(e -> proses("hilang"));

        view.add(daftar, BorderLayout.CENTER);
        view.add(panel, BorderLayout.EAST);
        view.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                boolean sempit = view.getWidth() < 700;
                Object pos = ((BorderLayout) view.getLayout()).getConstraints(panel);
                if (sempit != BorderLayout.SOUTH.equals(pos)) {
                    view.remove(panel);
                    panel.setPreferredSize(sempit ? null : new Dimension(320, 0));
                    tombol.setLayout(new GridLayout(sempit ? 1 : 0, sempit ? 3 : 1, 8, 8));
                    view.add(panel, sempit ? BorderLayout.SOUTH : BorderLayout.EAST);
                    view.revalidate();
                }
            }
        });
        tampil();
    }

    private void pilih() {
        int r = table.getSelectedRow();
        if (r < 0) { dipilih = null; tampil(); return; }
        int m = table.convertRowIndexToModel(r);
        dipilih = new Object[table.getModel().getColumnCount()];
        for (int c = 0; c < dipilih.length; c++) dipilih[c] = table.getModel().getValueAt(m, c);
        tampil();
    }

    private void tampil() {
        boolean ada = dipilih != null;
        kembali.setEnabled(ada);
        perpanjang.setEnabled(ada);
        hilang.setEnabled(ada);
        if (!ada) {
            detail.setText("<html>Belum ada yang dipilih.</html>");
            denda.setText("-");
            denda.setForeground(javax.swing.UIManager.getColor("Label.foreground"));
            dendaKet.setText("Pilih peminjaman di tabel");
            return;
        }
        LocalDate tglPinjam = ((java.sql.Date) dipilih[5]).toLocalDate();
        long telat = Denda.hariTelat(tglPinjam, LocalDate.now());
        int d = Denda.hitung(tglPinjam, LocalDate.now());
        detail.setText("<html><table cellpadding=2>"
                + "<tr><td>Kode pinjam</td><td><b>" + dipilih[0] + "</b></td></tr>"
                + "<tr><td>Anggota</td><td><b>" + CrudPage.esc(dipilih[2]) + "</b></td></tr>"
                + "<tr><td>Buku</td><td><b>" + CrudPage.esc(dipilih[4]) + "</b></td></tr>"
                + "<tr><td>Tgl pinjam</td><td>" + Ui.tanggal(dipilih[5]) + "</td></tr>"
                + "<tr><td>Jatuh tempo</td><td>" + Ui.tanggal(dipilih[6]) + "</td></tr></table></html>");
        denda.setText(Ui.rupiah(d));
        denda.setForeground(d > 0 ? Theme.DANGER : Theme.ACCENT);
        dendaKet.setText(telat > 0 ? "Terlambat " + telat + " hari × " + Ui.rupiah(Denda.PER_HARI) : "Tepat waktu, tanpa denda");
    }

    private void proses(String aksi) {
        if (dipilih == null) return;
        String kode = (String) dipilih[0], judul = (String) dipilih[4];
        int d = Denda.hitung(((java.sql.Date) dipilih[5]).toLocalDate(), LocalDate.now());
        String pesan;
        switch (aksi) {
            case "hilang":
                pesan = "<html>Laporkan buku <b>" + CrudPage.esc(judul) + "</b> hilang?<br>Peminjam dikenakan denda <b>"
                        + Ui.rupiah(Denda.HILANG) + "</b>.</html>";
                break;
            case "perpanjang":
                pesan = "<html>Perpanjang peminjaman <b>" + CrudPage.esc(judul) + "</b> 7 hari dari hari ini?"
                        + (d > 0 ? "<br>Denda keterlambatan saat ini <b>" + Ui.rupiah(d) + "</b> dibayar sekarang." : "") + "</html>";
                break;
            default:
                pesan = d > 0 ? "<html>Buku terlambat. Peminjam membayar denda <b>" + Ui.rupiah(d) + "</b>.<br>Lanjutkan pengembalian?</html>" : null;
        }
        if (pesan != null && !Ui.confirm(view, "Konfirmasi", pesan)) return;
        for (JButton b : new JButton[]{kembali, perpanjang, hilang}) b.setEnabled(false);
        Ui.async(view, () -> aksi.equals("perpanjang") ? TransaksiDao.perpanjang(kode)
                : TransaksiDao.kembalikan(kode, aksi.equals("hilang")), Ui.then(denda -> {
            String teks = aksi.equals("perpanjang") ? "Peminjaman diperpanjang 7 hari" : aksi.equals("hilang") ? "Buku dicatat hilang" : "Buku berhasil dikembalikan";
            Toast.success(view, teks + (denda > 0 ? ". Denda " + Ui.rupiah(denda) + "." : "."));
            refresh();
        }, err -> tampil()));
    }

    @Override public String title() { return "Pengembalian Buku"; }
    private JComponent scroll;
    @Override public JComponent view() { if (scroll == null) scroll = Ui.scrollPage(view, 540); return scroll; }

    @Override public void refresh() {
        String q = cari.getText();
        dipilih = null;
        tampil();
        Ui.asyncTerbaru(this, view, () -> TransaksiDao.belumKembali(q), (List<Object[]> rows) -> {
            Ui.fill(table, rows);
            jumlah.setText(rows.size() + " belum kembali");
        });
    }
}
