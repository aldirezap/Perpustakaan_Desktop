package app;

import java.awt.Component;
import java.awt.Container;
import javax.swing.AbstractButton;
import javax.swing.JTable;
import javax.swing.text.JTextComponent;

/** Aksi uji di dalam proses (tanpa input OS). Format aksi: "klik=Teks Tombol", "ketik=nilai", "baris=0". */
final class Probe {
    private Probe() {}

    static void run(java.awt.Window f, String aksi) {
        for (String step : aksi.split(";")) {
            String[] kv = step.split("=", 2);
            switch (kv[0]) {
                case "klik": find(((javax.swing.RootPaneContainer) f).getContentPane(), AbstractButton.class, b -> b.getText() != null && b.getText().startsWith(kv[1])).doClick(); break;
                case "ketik": { String[] p = kv[1].split("@", 2); // "nilai" atau "nilai@urutanField"
                    int idx = p.length > 1 ? Integer.parseInt(p[1]) : 0; int[] n = {0};
                    find(((javax.swing.RootPaneContainer) f).getContentPane(), JTextComponent.class, t -> t.isShowing() && t.isEditable() && t.isEnabled() && n[0]++ == idx).setText(p[0]); break; }
                case "baris": {
                    String[] p = kv[1].split("@", 2); // "baris" atau "baris@urutanTabel"
                    int idx = p.length > 1 ? Integer.parseInt(p[1]) : 0; int[] n = {0};
                    JTable t = find(((javax.swing.RootPaneContainer) f).getContentPane(), JTable.class, x -> x.isShowing() && x.getRowCount() > 0 && n[0]++ == idx);
                    int r = Integer.parseInt(p[0]);
                    t.setRowSelectionInterval(r, r);
                    break;
                }
                default: throw new IllegalArgumentException(step);
            }
        }
    }

    @SuppressWarnings("unchecked")
    static <T> T find(Container c, Class<T> type, java.util.function.Predicate<T> ok) {
        for (Component k : c.getComponents()) {
            if (type.isInstance(k) && ok.test((T) k)) return (T) k;
            if (k instanceof Container) {
                T r = find((Container) k, type, ok);
                if (r != null) return r;
            }
        }
        return null;
    }
}
