package app.ui.pages;

import app.core.AppException;
import app.dao.Db;
import app.ui.Page;
import app.ui.kit.Icons;
import app.ui.kit.Theme;
import app.ui.kit.Toast;
import app.ui.kit.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.InputStream;
import java.text.DateFormatSymbols;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

/** Cetak laporan JasperReports yang sudah ada (dimuat dari classpath, bukan path folder src). */
public class LaporanPage implements Page {
    private final JPanel view = Ui.clear(new BorderLayout());

    public LaporanPage() {
        GridLayout grid = new GridLayout(2, 2, 16, 16);
        JPanel cards = Ui.clear(grid);
        cards.add(kartu("Laporan Buku", "Daftar seluruh koleksi buku beserta stoknya.", Icons.Name.BOOK, Theme.INFO,
                "laporan_buku", null));
        cards.add(kartu("Laporan Anggota", "Daftar anggota perpustakaan dan status peminjamannya.", Icons.Name.USERS,
                Theme.ACCENT, "laporan_anggota", null));
        cards.add(kartu("Laporan Petugas", "Daftar petugas perpustakaan.", Icons.Name.PETUGAS, Theme.WARNING,
                "laporan_petugas", null));

        String[] bulan = Arrays.copyOf(new DateFormatSymbols(new Locale("id", "ID")).getMonths(), 12);
        JComboBox<String> pilihBulan = new JComboBox<>(bulan);
        pilihBulan.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        JSpinner tahun = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1));
        tahun.setEditor(new JSpinner.NumberEditor(tahun, "#"));
        JPanel periode = Ui.clear(new FlowLayout(FlowLayout.LEFT, 6, 0));
        periode.add(pilihBulan);
        periode.add(tahun);
        cards.add(kartu("Transaksi per Bulan", "Pengembalian dan denda pada bulan yang dipilih.", Icons.Name.HISTORY,
                Theme.PURPLE, "laporan_transaksi_perbulan", periode, () -> {
                    Map<String, Object> p = new HashMap<>();
                    p.put("pbulan", String.valueOf(pilihBulan.getSelectedIndex() + 1));
                    p.put("ptahun", String.valueOf(tahun.getValue()));
                    return p;
                }));

        view.add(cards, BorderLayout.NORTH);
        view.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                boolean sempit = view.getWidth() < 760;
                if (grid.getColumns() != (sempit ? 1 : 2)) {
                    grid.setColumns(sempit ? 1 : 2);
                    grid.setRows(sempit ? 4 : 2);
                    view.revalidate();
                }
            }
        });
    }

    private interface Params { Map<String, Object> get(); }

    private JComponent kartu(String judul, String ket, Icons.Name icon, Color warna, String file, JComponent extra) {
        return kartu(judul, ket, icon, warna, file, extra, HashMap::new);
    }

    private JComponent kartu(String judul, String ket, Icons.Name icon, Color warna, String file, JComponent extra, Params params) {
        Ui.Card c = new Ui.Card(new BorderLayout(14, 10));
        JLabel ic = new JLabel(Icons.of(icon, 28, warna));
        JPanel teks = Ui.clear(new BorderLayout(0, 4));
        teks.add(Ui.title(judul, 16f), BorderLayout.NORTH);
        teks.add(Ui.muted(ket), BorderLayout.CENTER);
        JButton cetak = Ui.primary("Tampilkan", Icons.of(Icons.Name.PRINT, 16, Color.WHITE));
        cetak.addActionListener(e -> tampilkan(judul, file, params.get(), cetak));
        JPanel bawah = Ui.clear(new BorderLayout(10, 0));
        if (extra != null) bawah.add(extra, BorderLayout.CENTER);
        bawah.add(cetak, BorderLayout.EAST);
        c.add(ic, BorderLayout.WEST);
        c.add(teks, BorderLayout.CENTER);
        c.add(bawah, BorderLayout.SOUTH);
        return c;
    }

    private void tampilkan(String judul, String file, Map<String, Object> params, JButton tombol) {
        tombol.setEnabled(false);
        tombol.setText("Menyiapkan...");
        Ui.async(view, () -> JasperFillManager.fillReport(muat(file), params, Db.con()), Ui.then((JasperPrint print) -> {
            tombol.setEnabled(true);
            tombol.setText("Tampilkan");
            if (print.getPages().isEmpty()) {
                Toast.info(view, judul + ": tidak ada data untuk ditampilkan.");
                return;
            }
            JasperViewer v = new JasperViewer(print, false);
            v.setTitle(judul);
            v.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            v.setVisible(true);
        }, err -> { tombol.setEnabled(true); tombol.setText("Tampilkan"); }));
    }

    private static final Map<String, JasperReport> CACHE = new HashMap<>();

    /** Compile .jrxml dari classpath (sekali, lalu disimpan). .jasper lama tidak dipakai karena berisi path absolut. */
    public static synchronized JasperReport muat(String nama) throws Exception {
        JasperReport r = CACHE.get(nama);
        if (r != null) return r;
        try (InputStream src = LaporanPage.class.getResourceAsStream("/Laporan/" + nama + ".jrxml")) {
            if (src == null) throw new AppException("File laporan " + nama + " tidak ditemukan.");
            r = JasperCompileManager.compileReport(src);
        }
        CACHE.put(nama, r);
        return r;
    }

    @Override public String title() { return "Laporan"; }
    @Override public JComponent view() { return view; }
    @Override public void refresh() { }
}
