package app.ui.pages;

import app.core.Denda;
import app.dao.AnggotaDao;
import app.dao.BukuDao;
import app.dao.TransaksiDao;
import app.ui.Page;
import app.ui.kit.Icons;
import app.ui.kit.Theme;
import app.ui.kit.Toast;
import app.ui.kit.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Pilih anggota + buku, lalu pinjam. Anggota yang masih meminjam dan buku stok habis tidak bisa dipilih. */
public class PeminjamanPage implements Page {
    private final JPanel view = Ui.clear(new BorderLayout(0, 16));
    private final JTable anggota = Ui.table(AnggotaDao.KOLOM);
    private final JTable buku = Ui.table(BukuDao.KOLOM);
    private final JTextField cariAnggota = Ui.searchField("Cari nama, NIS, atau ID anggota...", q -> muatAnggota());
    private final JTextField cariBuku = Ui.searchField("Cari judul, penulis, atau kode buku...", q -> muatBuku());
    private final JLabel pilihAnggota = new JLabel();
    private final JLabel pilihBuku = new JLabel();
    private final JLabel tanggal = Ui.muted("");
    private final JButton pinjam = Ui.primary("Pinjam sekarang", Icons.of(Icons.Name.PINJAM, 16, Color.WHITE));
    private String idAnggota, namaAnggota, kodeBuku, judulBuku;

    public PeminjamanPage() {
        Ui.badge(anggota, 6, v -> "Pinjam".equals(v) ? Theme.WARNING : Theme.ACCENT);
        Ui.badge(buku, 7, v -> v instanceof Number && ((Number) v).intValue() == 0 ? Theme.DANGER : null);
        sembunyikan(anggota, 3, 4, 5);
        sembunyikan(buku, 2, 3, 5, 6);
        anggota.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) pilihAnggota(); });
        buku.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) pilihBuku(); });

        GridLayout grid = new GridLayout(1, 2, 16, 16);
        JPanel atas = Ui.clear(grid);
        atas.add(panel("1. Pilih anggota", cariAnggota, anggota));
        atas.add(panel("2. Pilih buku", cariBuku, buku));

        Ui.Card ringkas = new Ui.Card(new BorderLayout(16, 0));
        JPanel info = Ui.clear(new GridLayout(0, 1, 0, 4));
        info.add(Ui.title("3. Konfirmasi peminjaman", 15f));
        info.add(pilihAnggota);
        info.add(pilihBuku);
        info.add(tanggal);
        JPanel tombol = Ui.clear(new BorderLayout());
        tombol.add(pinjam, BorderLayout.SOUTH);
        ringkas.add(info, BorderLayout.CENTER);
        ringkas.add(tombol, BorderLayout.EAST);
        pinjam.addActionListener(e -> pinjam());

        view.add(atas, BorderLayout.CENTER);
        view.add(ringkas, BorderLayout.SOUTH);
        view.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                boolean sempit = view.getWidth() < 700;
                if (grid.getRows() != (sempit ? 2 : 1)) {
                    grid.setRows(sempit ? 2 : 1);
                    grid.setColumns(sempit ? 1 : 2);
                    view.revalidate();
                }
            }
        });
        perbaruiRingkasan();
    }

    private static JComponent panel(String judul, JTextField cari, JTable t) {
        Ui.Card c = new Ui.Card(new BorderLayout(0, 10));
        JPanel head = Ui.clear(new BorderLayout(0, 8));
        head.add(Ui.title(judul, 15f), BorderLayout.NORTH);
        head.add(cari, BorderLayout.CENTER);
        c.add(head, BorderLayout.NORTH);
        c.add(Ui.scroll(t), BorderLayout.CENTER);
        return c;
    }

    /** Sembunyikan kolom yang tidak perlu untuk memilih (data tetap ada di model). */
    private static void sembunyikan(JTable t, int... kolom) {
        for (int i = kolom.length - 1; i >= 0; i--) t.removeColumn(t.getColumnModel().getColumn(kolom[i]));
    }

    private Object nilai(JTable t, int kolomModel) {
        int r = t.getSelectedRow();
        return r < 0 ? null : t.getModel().getValueAt(t.convertRowIndexToModel(r), kolomModel);
    }

    private void pilihAnggota() {
        if (anggota.getSelectedRow() < 0) { idAnggota = null; perbaruiRingkasan(); return; }
        if ("Pinjam".equals(nilai(anggota, 6))) {
            Toast.info(view, nilai(anggota, 1) + " masih meminjam buku. Kembalikan dulu sebelum meminjam lagi.");
            anggota.clearSelection();
            return;
        }
        idAnggota = (String) nilai(anggota, 0);
        namaAnggota = (String) nilai(anggota, 1);
        perbaruiRingkasan();
    }

    private void pilihBuku() {
        if (buku.getSelectedRow() < 0) { kodeBuku = null; perbaruiRingkasan(); return; }
        Object stok = nilai(buku, 7);
        if (stok instanceof Number && ((Number) stok).intValue() <= 0) {
            Toast.info(view, "Stok buku \"" + nilai(buku, 1) + "\" sedang habis.");
            buku.clearSelection();
            return;
        }
        kodeBuku = (String) nilai(buku, 0);
        judulBuku = (String) nilai(buku, 1);
        perbaruiRingkasan();
    }

    private void perbaruiRingkasan() {
        pilihAnggota.setText(idAnggota == null ? "Anggota: belum dipilih" : "<html>Anggota: <b>" + CrudPage.esc(namaAnggota) + "</b> (" + idAnggota + ")</html>");
        pilihBuku.setText(kodeBuku == null ? "Buku: belum dipilih" : "<html>Buku: <b>" + CrudPage.esc(judulBuku) + "</b> (" + kodeBuku + ")</html>");
        LocalDate now = LocalDate.now();
        tanggal.setText("Tanggal pinjam " + Ui.tanggal(now) + "  •  Harus kembali " + Ui.tanggal(now.plusDays(Denda.HARI_PINJAM))
                + "  •  Denda telat " + Ui.rupiah(Denda.PER_HARI) + "/hari");
        pinjam.setEnabled(idAnggota != null && kodeBuku != null);
    }

    private void pinjam() {
        String a = idAnggota, b = kodeBuku, nama = namaAnggota;
        pinjam.setEnabled(false);
        pinjam.setText("Memproses...");
        Ui.async(view, () -> TransaksiDao.pinjam(a, b), Ui.then(kode -> {
            pinjam.setText("Pinjam sekarang");
            Toast.success(view, "Berhasil! " + nama + " meminjam buku. Kode pinjam " + kode + ".");
            refresh();
        }, err -> { pinjam.setText("Pinjam sekarang"); perbaruiRingkasan(); }));
    }

    private void muatAnggota() {
        String q = cariAnggota.getText();
        Ui.asyncTerbaru(anggota, view, () -> AnggotaDao.cari(q), rows -> Ui.fill(anggota, rows));
    }

    private void muatBuku() {
        String q = cariBuku.getText();
        Ui.asyncTerbaru(buku, view, () -> BukuDao.cari(q), rows -> Ui.fill(buku, rows));
    }

    @Override public String title() { return "Peminjaman Buku"; }
    private JComponent scroll;
    @Override public JComponent view() { if (scroll == null) scroll = Ui.scrollPage(view, 540); return scroll; }

    @Override public void refresh() {
        idAnggota = kodeBuku = null;
        perbaruiRingkasan();
        muatAnggota();
        muatBuku();
    }
}
