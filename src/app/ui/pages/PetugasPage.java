package app.ui.pages;

import app.dao.PetugasDao;
import app.ui.kit.FormField;
import com.formdev.flatlaf.FlatClientProperties;
import java.util.List;
import javax.swing.JPasswordField;

public class PetugasPage extends CrudPage {
    @Override public String title() { return "Data Petugas"; }
    @Override protected String benda() { return "petugas"; }
    @Override protected String[] kolom() { return PetugasDao.KOLOM; }
    @Override protected List<Object[]> cari(String q) { return PetugasDao.cari(q); }
    @Override protected String kodeBaru() { return PetugasDao.kodeBaru(); }
    @Override protected void hapus(String id) { PetugasDao.hapus(id); }

    @Override protected FormField[] fields(boolean baru) {
        JPasswordField pw = new JPasswordField();
        pw.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true");
        pw.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, baru ? "Minimal 6 karakter" : "Kosongkan jika tidak diubah");
        return new FormField[]{teks("ID petugas"), teks("Nama lengkap"), pilihan("Jenis kelamin", "Laki-laki", "Perempuan"),
                teks("No. telepon"), teks("Alamat"), new FormField(baru ? "Password" : "Password baru", pw)};
    }

    @Override protected String validasi(int i, String v, boolean baru) {
        switch (i) {
            case 1: return wajib(v, 25);
            case 3: return angka(v, 25);
            case 4: return wajib(v, 50);
            case 5:
                if (v.isEmpty()) return baru ? "Wajib diisi" : null;
                return v.length() < 6 ? "Minimal 6 karakter" : null;
            default: return null;
        }
    }

    @Override protected void simpan(FormField[] f, boolean baru) {
        PetugasDao.simpan(new Object[]{f[0].getText(), f[1].getText(), f[2].getText(), f[3].getText(), f[4].getText()},
                f[5].getText(), baru);
    }
}
