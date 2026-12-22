package app.ui.pages;

import app.dao.BukuDao;
import app.ui.kit.FormField;
import app.ui.kit.Theme;
import app.ui.kit.Ui;
import java.time.Year;
import java.util.List;
import javax.swing.JTable;

public class BukuPage extends CrudPage {
    @Override public String title() { return "Data Buku"; }
    @Override protected String benda() { return "buku"; }
    @Override protected String[] kolom() { return BukuDao.KOLOM; }
    @Override protected List<Object[]> cari(String q) { return BukuDao.cari(q); }
    @Override protected String kodeBaru() { return BukuDao.kodeBaru(); }
    @Override protected void hapus(String id) { BukuDao.hapus(id); }

    @Override protected void aturTabel(JTable t) {
        Ui.badge(t, 7, v -> v instanceof Number && ((Number) v).intValue() == 0 ? Theme.DANGER : null);
        t.getColumnModel().getColumn(1).setPreferredWidth(260);
    }

    @Override protected FormField[] fields(boolean baru) {
        return new FormField[]{teks("Kode buku"), teks("Judul"), teks("Penerbit"), teks("Tahun terbit"),
                teks("Penulis"), teks("Kategori"), teks("ISBN (opsional)"), teks("Stok")};
    }

    @Override protected String validasi(int i, String v, boolean baru) {
        switch (i) {
            case 1: return wajib(v, 100);
            case 2: return wajib(v, 30);
            case 3: {
                String a = angka(v, 4);
                if (a != null) return a;
                int y = Integer.parseInt(v);
                return y < 1900 || y > Year.now().getValue() ? "Tahun 1900–" + Year.now().getValue() : null;
            }
            case 4: return wajib(v, 25);
            case 5: return wajib(v, 20);
            case 6: return v.length() > 20 ? "Maksimal 20 karakter" : v.matches("[0-9Xx-]*") ? null : "Hanya angka, X, dan tanda -";
            case 7: return angka(v, 5);
            default: return null;
        }
    }

    @Override protected void simpan(FormField[] f, boolean baru) {
        BukuDao.simpan(new Object[]{f[0].getText(), f[1].getText(), f[2].getText(), Integer.valueOf(f[3].getText()),
                f[4].getText(), f[5].getText(), f[6].getText(), Integer.valueOf(f[7].getText())}, baru);
    }
}
