package app.ui.pages;

import app.dao.AnggotaDao;
import app.ui.kit.FormField;
import app.ui.kit.Theme;
import app.ui.kit.Ui;
import java.util.List;
import javax.swing.JTable;

public class AnggotaPage extends CrudPage {
    @Override public String title() { return "Data Anggota"; }
    @Override protected String benda() { return "anggota"; }
    @Override protected String[] kolom() { return AnggotaDao.KOLOM; }
    @Override protected List<Object[]> cari(String q) { return AnggotaDao.cari(q); }
    @Override protected String kodeBaru() { return AnggotaDao.kodeBaru(); }
    @Override protected void hapus(String id) { AnggotaDao.hapus(id); }

    @Override protected void aturTabel(JTable t) {
        Ui.badge(t, 6, v -> "Pinjam".equals(v) ? Theme.WARNING : Theme.ACCENT);
    }

    @Override protected FormField[] fields(boolean baru) {
        return new FormField[]{teks("ID anggota"), teks("Nama lengkap"), teks("NIS"),
                pilihan("Jenis kelamin", "Laki-laki", "Perempuan"), teks("No. telepon"), teks("Alamat")};
    }

    @Override protected String validasi(int i, String v, boolean baru) {
        switch (i) {
            case 1: return wajib(v, 25);
            case 2: return angka(v, 20); // peminjaman.nis hanya 20
            case 4: return angka(v, 20);
            case 5: return wajib(v, 50);
            default: return null;
        }
    }

    @Override protected void simpan(FormField[] f, boolean baru) {
        AnggotaDao.simpan(new Object[]{f[0].getText(), f[1].getText(), f[2].getText(), f[3].getText(),
                f[4].getText(), f[5].getText(), null}, baru);
    }
}
