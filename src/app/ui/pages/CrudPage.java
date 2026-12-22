package app.ui.pages;

import app.ui.Page;
import app.ui.kit.FormField;
import app.ui.kit.Icons;
import app.ui.kit.Toast;
import app.ui.kit.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/** Halaman daftar + cari + tambah/ubah/hapus lewat dialog. Subkelas hanya mengisi detail data. */
public abstract class CrudPage implements Page {
    protected final JTable table;
    private final JPanel view = Ui.clear(new BorderLayout(0, 14));
    private final JLabel jumlah = Ui.muted("");
    private final JTextField cari;
    private final JButton ubah = Ui.secondary("Ubah", Icons.of(Icons.Name.EDIT, 16));
    private final JButton hapus = Ui.danger("Hapus", Icons.of(Icons.Name.TRASH, 16, Color.WHITE));

    protected CrudPage() {
        table = Ui.table(kolom());
        cari = Ui.searchField("Cari " + benda() + "...", q -> refresh());
        JButton tambah = Ui.primary("Tambah " + benda(), Icons.of(Icons.Name.PLUS, 16, Color.WHITE));
        tambah.addActionListener(e -> dialog(null));
        ubah.addActionListener(e -> { Object[] r = terpilih(); if (r != null) dialog(r); });
        hapus.addActionListener(e -> hapusTerpilih());
        ubah.setEnabled(false);
        hapus.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            boolean ada = table.getSelectedRow() >= 0;
            ubah.setEnabled(ada);
            hapus.setEnabled(ada);
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) dialog(terpilih());
            }
        });
        table.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapus");
        table.getActionMap().put("hapus", new javax.swing.AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { hapusTerpilih(); }
        });
        table.setToolTipText("Klik dua kali untuk mengubah, tombol Delete untuk menghapus");
        aturTabel(table);

        JPanel kiri = Ui.clear(new app.ui.kit.WrapLayout(FlowLayout.LEFT, 10, 4));
        kiri.add(cari);
        kiri.add(jumlah);
        JPanel kanan = Ui.clear(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        kanan.add(ubah);
        kanan.add(hapus);
        kanan.add(tambah);
        JPanel bar = Ui.clear(new BorderLayout());
        bar.add(kiri, BorderLayout.CENTER);
        bar.add(kanan, BorderLayout.EAST);

        Ui.Card card = new Ui.Card(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        card.add(Ui.scroll(table));
        view.add(bar, BorderLayout.NORTH);
        view.add(card, BorderLayout.CENTER);
    }

    // ---------- yang diisi subkelas ----------

    /** Nama benda dalam huruf kecil, mis. "buku". */
    protected abstract String benda();
    protected abstract String[] kolom();
    protected abstract List<Object[]> cari(String q);
    /** Field form baru; field pertama selalu ID (dibuat read-only). */
    protected abstract FormField[] fields(boolean baru);
    /** Pesan error untuk field ke-i, atau null bila valid. */
    protected abstract String validasi(int i, String nilai, boolean baru);
    protected abstract void simpan(FormField[] f, boolean baru);
    protected abstract void hapus(String id);
    protected abstract String kodeBaru();
    protected void aturTabel(JTable t) { }

    /** Isi form dari baris tabel (default: field ke-i = kolom ke-i). */
    protected void isi(FormField[] f, Object[] row) {
        for (int i = 0; i < Math.min(f.length, row.length); i++) f[i].setText(row[i]);
    }

    // ---------- helper validasi ----------

    protected static String wajib(String v, int maks) {
        if (v.isEmpty()) return "Wajib diisi";
        if (v.length() > maks) return "Maksimal " + maks + " karakter";
        return null;
    }

    protected static String angka(String v, int maks) {
        String w = wajib(v, maks);
        if (w != null) return w;
        return v.matches("\\d+") ? null : "Hanya boleh angka";
    }

    protected static FormField teks(String label) { return new FormField(label, new JTextField()); }

    protected static FormField pilihan(String label, String... opsi) { return new FormField(label, new JComboBox<>(opsi)); }

    // ---------- Page ----------

    private JComponent scroll;
    @Override public JComponent view() { if (scroll == null) scroll = Ui.scrollPage(view, 420); return scroll; }

    @Override
    public void refresh() {
        String q = cari.getText();
        Ui.asyncTerbaru(table, view, () -> cari(q), rows -> {
            Ui.fill(table, rows);
            jumlah.setText(rows.size() + " " + benda());
        });
    }

    private Object[] terpilih() {
        int r = table.getSelectedRow();
        if (r < 0) return null;
        int m = table.convertRowIndexToModel(r);
        Object[] row = new Object[table.getModel().getColumnCount()];
        for (int c = 0; c < row.length; c++) row[c] = table.getModel().getValueAt(m, c);
        return row;
    }

    private void hapusTerpilih() {
        Object[] r = terpilih();
        if (r == null) return;
        String id = String.valueOf(r[0]);
        if (!Ui.confirm(view, "Hapus " + benda(), "<html>Hapus " + benda() + " <b>" + esc(r[1]) + "</b> (" + esc(id) + ")?"
                + "<br>Tindakan ini tidak bisa dibatalkan.</html>")) return;
        Ui.async(view, () -> { hapus(id); return true; }, ok -> {
            Toast.success(view, capital(benda()) + " " + r[1] + " dihapus");
            refresh();
        });
    }

    private void dialog(Object[] row) {
        boolean baru = row == null;
        Window owner = SwingUtilities.getWindowAncestor(view);
        JDialog d = new JDialog(owner, (baru ? "Tambah " : "Ubah ") + benda(), java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        FormField[] f = fields(baru);
        f[0].input.setEnabled(false);
        if (baru) {
            Ui.async(view, this::kodeBaru, f[0]::setText);
        } else {
            isi(f, row);
        }

        JPanel grid = Ui.clear(new GridLayout(0, 2, 18, 6));
        for (FormField ff : f) grid.add(ff);

        JButton simpan = Ui.primary(baru ? "Simpan" : "Simpan perubahan", Icons.of(Icons.Name.CHECK, 16, Color.WHITE));
        JButton batal = Ui.secondary("Batal", null);
        batal.addActionListener(e -> d.dispose());
        simpan.addActionListener(e -> {
            if (f[0].getText().isEmpty()) { // kode otomatis belum termuat / gagal dimuat
                Toast.info(view, "Kode " + benda() + " belum siap, coba lagi sebentar.");
                if (baru) Ui.async(view, this::kodeBaru, f[0]::setText);
                return;
            }
            boolean valid = true;
            for (int i = 1; i < f.length; i++) {
                String err = validasi(i, f[i].getText(), baru);
                f[i].setError(err);
                if (err != null && valid) { f[i].input.requestFocusInWindow(); valid = false; }
            }
            if (!valid) return;
            simpan.setEnabled(false);
            simpan.setText("Menyimpan...");
            Ui.async(d, () -> { simpan(f, baru); return true; }, Ui.then(ok -> {
                d.dispose();
                Toast.success(view, capital(benda()) + (baru ? " berhasil ditambahkan" : " berhasil diperbarui"));
                refresh();
            }, err -> { simpan.setEnabled(true); simpan.setText(baru ? "Simpan" : "Simpan perubahan"); }));
        });

        JPanel tombol = Ui.clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.add(batal);
        tombol.add(simpan);
        JPanel head = Ui.clear(new BorderLayout());
        head.add(Ui.title((baru ? "Tambah " : "Ubah ") + benda(), 18f), BorderLayout.NORTH);
        head.add(Ui.muted(baru ? "Lengkapi data lalu tekan Simpan." : "Ubah data lalu tekan Simpan perubahan."), BorderLayout.SOUTH);

        JPanel root = new Ui.Bg(new BorderLayout(0, 16));
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 18, 24));
        root.add(head, BorderLayout.NORTH);
        root.add(grid, BorderLayout.CENTER);
        root.add(tombol, BorderLayout.SOUTH);
        d.setContentPane(root);
        d.getRootPane().setDefaultButton(simpan);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.pack();
        d.setSize(Math.max(620, d.getWidth()), d.getHeight());
        d.setLocationRelativeTo(owner);
        SwingUtilities.invokeLater(() -> f[1].input.requestFocusInWindow());
        d.setVisible(true);
    }

    static String esc(Object s) {
        return s == null ? "" : s.toString().replace("&", "&amp;").replace("<", "&lt;");
    }

    static String capital(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
