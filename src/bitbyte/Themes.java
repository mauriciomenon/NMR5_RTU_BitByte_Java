package bitbyte;

import java.awt.Color;
import java.awt.Window;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.prefs.Preferences;
import javax.swing.JComponent;
import javax.swing.Painter;
import javax.swing.SwingUtilities;
import javax.swing.UIDefaults;
import javax.swing.plaf.ColorUIResource;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

/**
 * Colour themes (Configuracoes > Tema) on top of Nimbus. Same names in the three NMR5 apps; the colours are the
 * palettes of the C++ app (qml/Theme.qml). The chosen theme is saved in the Java Preferences of the user.
 */
public final class Themes {

    public static final String DEFAULT = "Gruvbox";
    public static final List<String> NAMES = List.of("Gruvbox", "Escuro", "Claro", "Cinza", "Azul", "Dracula");
    private static final String KEY = "tema";

    /** Theme.qml keys: window, text, mutedText, warning, inputBg, sectionBg, rowOdd, buttonBg, scrollbar, accent,
     *  activeBg, activeText. */
    record Palette(Color window, Color text, Color muted, Color warning, Color input, Color section, Color rowOdd,
                   Color button, Color scrollbar, Color accent, Color selection, Color selectedText) {

        static Palette of(String... hex) {
            Color[] c = new Color[hex.length];
            for (int i = 0; i < hex.length; i++) {
                c[i] = Color.decode(hex[i]);
            }
            return new Palette(c[0], c[1], c[2], c[3], c[4], c[5], c[6], c[7], c[8], c[9], c[10], c[11]);
        }
    }

    private static final Map<String, Palette> PALETTES = Map.of(
        "Gruvbox", Palette.of("#282828", "#fbf1c7", "#a89984", "#fabd2f", "#1d2021", "#32302f", "#282828",
            "#3c3836", "#928374", "#fe8019", "#3c3836", "#fabd2f"),
        "Escuro", Palette.of("#202224", "#f1f3f5", "#9aa3ab", "#ffb454", "#151719", "#2b2e31", "#1b1e20",
            "#2f3438", "#6f7a84", "#7aa2f7", "#28435f", "#d7eaff"),
        "Claro", Palette.of("#f3f5f7", "#1f2933", "#5b6673", "#b45309", "#ffffff", "#e4e8ed", "#f0f4f8",
            "#dce3ea", "#697586", "#2563eb", "#dbeafe", "#1d4ed8"),
        "Cinza", Palette.of("#d8dde2", "#20252b", "#59636e", "#9a4f00", "#f1f3f5", "#cbd2d9", "#e6ebf0",
            "#c2cad3", "#6f7b86", "#4b6f8f", "#cbd5df", "#26445f"),
        "Azul", Palette.of("#dcecff", "#102033", "#526b85", "#a65300", "#f7fbff", "#c8def5", "#eaf4ff",
            "#b9d5f0", "#5f82a6", "#1d64b7", "#b9d5f0", "#0f3f73"),
        "Dracula", Palette.of("#282a36", "#f8f8f2", "#bfbfbf", "#ffb86c", "#191a21", "#343746", "#21222c",
            "#343746", "#6272a4", "#bd93f9", "#44475a", "#f1fa8c"));

    private static String current = DEFAULT;

    private Themes() {
    }

    public static String current() {
        return current;
    }

    static Palette palette() {
        return PALETTES.get(current);
    }

    /** Background of the framed sections of the main window. */
    public static Color section() {
        return palette().section();
    }

    /** Text colour of warnings (out of scale, invalid input). */
    public static Color warning() {
        return palette().warning();
    }

    /** Applies the theme (unknown name: Gruvbox) to the look and feel and to every open window. */
    public static void apply(String name) {
        current = PALETTES.containsKey(name) ? name : DEFAULT;
        Palette p = palette();
        // Nimbus derives the colours of every component from these keys.
        UIManager.put("control", new ColorUIResource(p.window()));
        UIManager.put("text", new ColorUIResource(p.text()));
        UIManager.put("nimbusLightBackground", new ColorUIResource(p.input()));
        UIManager.put("info", new ColorUIResource(p.section()));
        // Nimbus brightens nimbusBase for the default button (OK): a dark theme needs a dark base, or its light
        // text sits on a light button.
        UIManager.put("nimbusBase", new ColorUIResource(dark(p) ? p.selection() : p.scrollbar()));
        UIManager.put("nimbusBlueGrey", new ColorUIResource(p.button()));
        UIManager.put("nimbusFocus", new ColorUIResource(p.accent()));
        UIManager.put("nimbusSelectionBackground", new ColorUIResource(p.selection()));
        UIManager.put("nimbusSelectedText", new ColorUIResource(p.selectedText()));
        UIManager.put("nimbusDisabledText", new ColorUIResource(p.muted()));
        UIManager.put("Table.alternateRowColor", new ColorUIResource(p.rowOdd()));
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (UnsupportedLookAndFeelException ex) {
            Logger.getLogger(Themes.class.getName()).log(Level.SEVERE, null, ex);
        }
        // Nimbus paints popup menus in a fixed light shade: a solid section colour keeps the menu text readable.
        // Set in the look and feel table (UI resources), so the next theme replaces them on every component.
        UIDefaults nimbus = UIManager.getLookAndFeelDefaults();
        nimbus.put("PopupMenu[Enabled].backgroundPainter", (Painter<JComponent>) (g, c, w, h) -> {
            g.setColor(p.section());
            g.fillRect(0, 0, w, h);
            g.setColor(p.muted());
            g.drawRect(0, 0, w - 1, h - 1);
        });
        for (String item : new String[] {"MenuItem", "RadioButtonMenuItem", "CheckBoxMenuItem", "Menu", "MenuBar:Menu"}) {
            nimbus.put(item + "[Enabled].textForeground", new ColorUIResource(p.text()));
        }
        nimbus.put("MenuItem:MenuItemAccelerator[Enabled].textForeground", new ColorUIResource(p.muted()));
        // Nimbus writes selected table and list rows in nimbusLightBackground (the input colour here), which is
        // dark on the dark selection or light on the light one: the palette's selected text keeps them readable.
        for (String item : new String[] {"Table[Enabled+Selected]", "List[Selected]", "List:\"List.cellRenderer\"[Selected]"}) {
            nimbus.put(item + ".textForeground", new ColorUIResource(p.selectedText()));
        }
        for (Window window : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(window);
        }
    }

    private static boolean dark(Palette p) {
        Color c = p.window();
        return c.getRed() * 299 + c.getGreen() * 587 + c.getBlue() * 114 < 128_000;
    }

    /** Applies the theme and saves it for the next run. */
    public static void choose(String name) {
        apply(name);
        Preferences.userRoot().node(AppInfo.SLUG).put(KEY, current);
    }

    /** Theme saved by the last run, or Gruvbox. */
    public static String saved() {
        return Preferences.userRoot().node(AppInfo.SLUG).get(KEY, DEFAULT);
    }
}
