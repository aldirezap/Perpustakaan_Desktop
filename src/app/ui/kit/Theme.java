package app.ui.kit;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;
import java.awt.Color;
import java.awt.Font;
import java.util.prefs.Preferences;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;

/** Tema aplikasi (FlatLaf) + warna merek. Pilihan terang/gelap disimpan di Preferences. */
public final class Theme {
    /** Hijau merek; versi gelap (#0E8A68) dipakai di tombol agar teks putih kontras 4.5:1. */
    public static final Color ACCENT = new Color(0x1AB188);
    public static final Color SIDEBAR = new Color(0x1F4670);
    public static final Color DANGER = new Color(0xE5484D);
    public static final Color WARNING = new Color(0xF5A524);
    public static final Color INFO = new Color(0x3B82F6);
    public static final Color PURPLE = new Color(0x8B5CF6);

    private static final Preferences PREFS = Preferences.userNodeForPackage(Theme.class);
    private static boolean dark;

    private Theme() {}

    public static void init() {
        dark = PREFS.getBoolean("dark", false);
        apply(dark);
    }

    public static boolean isDark() { return dark; }

    public static void apply(boolean useDark) {
        dark = useDark;
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.accentColor", ACCENT);
        UIManager.put("Component.focusColor", ACCENT);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.rowHeight", 34);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 1));
        UIManager.put("TitlePane.unifiedBackground", true);
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Table.background", new ColorUIResource(card()));
        UIManager.put("Table.alternateRowColor", new ColorUIResource(useDark ? new Color(0x303237) : new Color(0xF8FAFC)));
        UIManager.put("TableHeader.background", new ColorUIResource(useDark ? new Color(0x313338) : new Color(0xF1F5F9)));
        UIManager.put("Table.selectionBackground", new ColorUIResource(useDark ? new Color(0x1F5C4C) : new Color(0xCDEFE4)));
        UIManager.put("Table.selectionForeground", new ColorUIResource(useDark ? Color.WHITE : new Color(0x0F172A)));
        if (useDark) FlatDarkLaf.setup(); else FlatLightLaf.setup();
    }

    /** Ganti terang/gelap dengan animasi crossfade. */
    public static void toggle() {
        FlatAnimatedLafChange.showSnapshot();
        apply(!dark);
        PREFS.putBoolean("dark", dark);
        FlatLaf.updateUI();
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
    }

    /** Warna latar "kartu" sedikit beda dari latar panel. */
    public static Color card() {
        return dark ? new Color(0x2B2D31) : Color.WHITE;
    }

    public static Color page() {
        return dark ? new Color(0x1E1F22) : new Color(0xF4F6FA);
    }
}
