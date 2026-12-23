package id.ac.umk.sibengkel.view;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.Map;
import javax.swing.UIManager;

/** Warna dan pengaturan tampilan yang mengikuti desain Figma (file "SIBengkel - Desain UI/UX"). */
public final class Tema {
    public static final Color NAVY = new Color(0x0F172A);
    public static final Color NAVY_TERANG = new Color(0x1E293B);
    public static final Color ORANYE = new Color(0xF97316);
    public static final Color ORANYE_MUDA = new Color(0xFFEDD5);
    public static final Color LATAR = new Color(0xF1F5F9);
    public static final Color PUTIH = Color.WHITE;
    public static final Color GARIS = new Color(0xE2E8F0);
    public static final Color GARIS_ISIAN = new Color(0xCBD5E1);
    public static final Color TEKS = new Color(0x0F172A);
    public static final Color REDUP = new Color(0x64748B);
    public static final Color SAMAR = new Color(0x94A3B8);
    public static final Color BIRU = new Color(0x2563EB);
    public static final Color BIRU_MUDA = new Color(0xDBEAFE);
    public static final Color HIJAU = new Color(0x16A34A);
    public static final Color HIJAU_MUDA = new Color(0xDCFCE7);
    public static final Color MERAH = new Color(0xDC2626);
    public static final Color MERAH_MUDA = new Color(0xFEE2E2);
    public static final Color UNGU = new Color(0x7C3AED);
    public static final Color UNGU_MUDA = new Color(0xEDE9FE);
    public static final Color KUNING = new Color(0xB45309);
    public static final Color KUNING_MUDA = new Color(0xFEF3C7);
    public static final Color ABU = new Color(0x475569);
    public static final Color KEPALA_TABEL = new Color(0xF8FAFC);
    public static final Color PILIHAN_TABEL = new Color(0xFFF7ED);

    public static final String FONT = "Segoe UI";

    private Tema() {
    }

    /** Dipanggil sekali di Main sebelum jendela pertama dibuat. */
    public static void pasang() {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#F97316"));
        UIManager.put("defaultFont", new Font(FONT, Font.PLAIN, 13));
        FlatLightLaf.setup();

        UIManager.put("Panel.background", PUTIH);
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.borderColor", GARIS_ISIAN);
        UIManager.put("Component.focusedBorderColor", ORANYE);
        UIManager.put("Button.margin", new Insets(8, 16, 8, 16));
        Insets isian = new Insets(7, 10, 7, 10);
        UIManager.put("TextField.margin", isian);
        UIManager.put("PasswordField.margin", isian);
        UIManager.put("FormattedTextField.margin", isian);
        UIManager.put("ComboBox.padding", new Insets(6, 10, 6, 10));
        UIManager.put("Spinner.padding", new Insets(6, 10, 6, 10));

        UIManager.put("Table.rowHeight", 40);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", GARIS);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("Table.cellMargins", new Insets(0, 12, 0, 12));
        UIManager.put("Table.background", PUTIH);
        UIManager.put("Table.selectionBackground", PILIHAN_TABEL);
        UIManager.put("Table.selectionForeground", TEKS);
        UIManager.put("Table.selectionInactiveBackground", PILIHAN_TABEL);
        UIManager.put("Table.selectionInactiveForeground", TEKS);
        UIManager.put("TableHeader.background", KEPALA_TABEL);
        UIManager.put("TableHeader.foreground", REDUP);
        UIManager.put("TableHeader.height", 40);
        UIManager.put("TableHeader.font", new Font(FONT, Font.BOLD, 12));
        UIManager.put("TableHeader.separatorColor", KEPALA_TABEL);
        UIManager.put("TableHeader.bottomSeparatorColor", GARIS);
        UIManager.put("TableHeader.cellMargins", new Insets(0, 12, 0, 12));

        UIManager.put("TabbedPane.underlineColor", ORANYE);
        UIManager.put("TabbedPane.selectedForeground", ORANYE);
        UIManager.put("TabbedPane.tabHeight", 40);
        UIManager.put("TabbedPane.hoverColor", GARIS);
        UIManager.put("TabbedPane.focusColor", LATAR);
        UIManager.put("TabbedPane.contentAreaColor", GARIS);
        UIManager.put("TabbedPane.showTabSeparators", false);

        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.track", PUTIH);
        UIManager.put("ScrollPane.background", PUTIH);
    }
}
