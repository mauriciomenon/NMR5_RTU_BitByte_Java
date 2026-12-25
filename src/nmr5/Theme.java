package nmr5;

import java.util.List;
import java.util.prefs.Preferences;

/**
 * Themes of Configuracoes > Tema (Rust theme.rs): the same 7 themes, keys, names and colors as the Rust and Python
 * apps. The chosen theme is kept between runs in the Java Preferences of the user (node of the slug, key "tema"),
 * with the Rust key as value.
 */
public final class Theme {

    /** Colors of one theme (0xRRGGBB), the roles of the Rust Palette. */
    public record Palette(
        /* Window background and text. */
        int bg, int text,
        /* Secondary text (field labels, notes, shortcuts in the menus). */
        int muted,
        /* Table borders, row lines and section lines. */
        int line,
        /* Text fields: background, read-only background, border, border with the focus. */
        int field, int fieldRo, int fieldBorder, int focus,
        /* Buttons that are not chosen, and the hover of buttons and menu entries. */
        int button, int buttonBorder, int hover,
        /* Tables: rows, every other row, header, selected cell. */
        int table, int tableAlt, int header, int headerText, int selected, int selectedText,
        /* Text of the cells "Ir" found, with no background (owner 23/11: a colored column was too much). */
        int found,
        /* Menu bar, open menus and hover texts; the Sobre and Grafico windows. */
        int menu, int dialog,
        /* Chosen option, Converter, chosen tab, scale line of the charts. */
        int primary, int onPrimary,
        /* Inside / outside the scale, error messages, the 5 points of the charts. */
        int ok, int bad, int error, int point,
        /* Grid lines of the charts. */
        int grid,
        /* Theme square and links, and the square under the mouse. */
        int accent, int accentHover) {

        /** A theme on a dark window draws with the dark base of the look and feel. */
        public boolean dark() {
            return luminance(bg) < 0.5;
        }
    }

    /** One entry of Configuracoes > Tema: key kept in the settings, name in the menu, colors. */
    public record Entry(String key, String name, Palette palette) {
    }

    /** `fg` over `bg` with `alpha` of 255 (the Python charts draw the grid in the text color with alpha 40). */
    static int mix(int fg, int bg, int alpha) {
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            out |= ((((fg >> shift) & 0xff) * alpha + ((bg >> shift) & 0xff) * (255 - alpha)) / 255) << shift;
        }
        return out;
    }

    /**
     * The dark base of the Python app (style.qss) with a theme's own colors on top. button = (button, border, hover),
     * table = (rows, every other row), header = (background, text), selected = (background, text, found), colors =
     * (primary, on primary, line, muted, ok, bad, error, point), accent = (accent, accent under the mouse).
     */
    private static Palette darkFamily(int bg, int text, int field, int fieldBorder, int[] button, int[] table,
                                      int[] header, int[] selected, int[] colors, int[] accent) {
        return new Palette(bg, text, colors[3], colors[2], field, field, fieldBorder, 0x6a737b, button[0], button[1],
            button[2], table[0], table[1], header[0], header[1], selected[0], selected[1], selected[2], bg, bg,
            colors[0], colors[1], colors[4], colors[5], colors[6], colors[7], mix(text, bg, 40), accent[0], accent[1]);
    }

    private static int[] c(int... values) {
        return values;
    }

    /** In the order of the menu. */
    public static final List<Entry> THEMES = List.of(
        new Entry("gruvbox", "Gruvbox", darkFamily(0x282828, 0xfbf1c7, 0x1d2021, 0x928374,
            c(0x3c3836, 0x665c54, 0x504945), c(0x1d2021, 0x282828), c(0x3c3836, 0xfbf1c7), c(0x504945, 0xfabd2f, 0xfabd2f),
            c(0x458588, 0xfbf1c7, 0x665c54, 0xbdae93, 0xb8bb26, 0xfb5a45, 0xfb5a45, 0x83a598), c(0xfe8019, 0xfabd2f))),
        new Entry("dark", "Escuro", darkFamily(0x202224, 0xf1f3f5, 0x16181a, 0x4b5158,
            c(0x4d5358, 0x626970, 0x5c646b), c(0x151719, 0x1b1e20), c(0x2f3438, 0xf1f3f5), c(0x005f88, 0xffffff, 0x9cc1ff),
            c(0x3d6fd1, 0xffffff, 0x4c535a, 0xb8c0c7, 0x8fcf9f, 0xf08a8a, 0xf08a8a, 0x9cc1ff), c(0x7aa2f7, 0x9cc1ff))),
        new Entry("light", "Claro", darkFamily(0xf2f3f7, 0x1f2a32, 0xffffff, 0x9ca6b2,
            c(0xedf2f7, 0x9ca6b2, 0xe3e9f0), c(0xf7f8fa, 0xeceff4), c(0xe5eaf2, 0x1f2a32), c(0xa0b7d6, 0x1f2a32, 0x2563eb),
            c(0x2563eb, 0xffffff, 0xa9b2bd, 0x5b6773, 0x2e6b3f, 0x8f2d2d, 0xb91c1c, 0x1e3a8a), c(0x2563eb, 0x3b82f6))),
        new Entry("gray", "Cinza", darkFamily(0xd8dce0, 0x242c33, 0xffffff, 0x8f969f,
            c(0xf0f2f5, 0x8f969f, 0xdfe3e8), c(0xf5f6f8, 0xedf0f3), c(0xd2d8de, 0x20252b), c(0x8d99aa, 0x20252b, 0x2563eb),
            c(0x4b6f8f, 0xffffff, 0x8f969f, 0x4a535c, 0x2e6b3f, 0x8f2d2d, 0xb91c1c, 0x2d4a63), c(0x2d4a63, 0x4b6f8f))),
        new Entry("blue", "Azul", darkFamily(0x12324f, 0xecf4ff, 0x163f5f, 0x86aeca,
            c(0x2f6891, 0x4e7ca4, 0x3e84ad), c(0x163f5f, 0x194b75), c(0x275f87, 0xecf4ff), c(0x2f6891, 0xecf4ff, 0xfabd2f),
            c(0x3e84ad, 0xffffff, 0x4d7190, 0xc3d7ea, 0x9fdcae, 0xffb0a8, 0xffb0a8, 0xcfe6ff), c(0x5fa8ff, 0x8fc2ff))),
        new Entry("dracula", "Dracula", darkFamily(0x282a36, 0xf8f8f2, 0x191a21, 0x6272a4,
            c(0x44475a, 0x6272a4, 0x6272a4), c(0x191a21, 0x21222c), c(0x343746, 0xf8f8f2), c(0x44475a, 0xf1fa8c, 0xf1fa8c),
            c(0x6272a4, 0xf8f8f2, 0x6272a4, 0xc0c4d6, 0x50fa7b, 0xff5555, 0xff5555, 0x8be9fd), c(0xbd93f9, 0xff79c6))),
        // The look of the Rust app 1.0.0: white menu bar, fields, buttons, tables and windows on a light gray window.
        new Entry("rust", "Rust", new Palette(0xf2f3f7, 0x1f2a32, 0x5b6773, 0xa9b2bd, 0xffffff, 0xf6f7f9, 0xb8c0cc,
            0x2563eb, 0xffffff, 0xa9b2bd, 0xe8edf3, 0xffffff, 0xffffff, 0xe8edf3, 0x1f2a32, 0xdbe4f0, 0x1f2a32, 0x2563eb,
            0xffffff, 0xffffff, 0x2563eb, 0xffffff, 0x2e6b3f, 0x8f2d2d, 0xb91c1c, 0x1e3a8a, 0xe3e8ef, 0x2563eb,
            0x3b82f6)));

    /** Theme of a first run (or of an unknown saved value): the app's own look. */
    public static final int DEFAULT = 6;
    /** Key of the saved theme in the Preferences node of the app. */
    static final String KEY = "tema";

    private static volatile int current = DEFAULT;

    private Theme() {
    }

    /** Index in THEMES of the theme on screen. */
    public static int current() {
        return current;
    }

    public static Palette palette() {
        return THEMES.get(current).palette();
    }

    /** Show theme `index` (out of range: the default one). */
    public static void set(int index) {
        current = index >= 0 && index < THEMES.size() ? index : DEFAULT;
    }

    /** Index of a theme key, or -1. */
    public static int indexOf(String key) {
        for (int i = 0; i < THEMES.size(); i++) {
            if (THEMES.get(i).key().equals(key)) {
                return i;
            }
        }
        return -1;
    }

    /** Theme of a saved value: the default one for none or an unknown one (the 7.x names, "Gruvbox"...). */
    public static int fromSaved(String key) {
        int index = indexOf(key);
        return index < 0 ? DEFAULT : index;
    }

    public static Preferences settings() {
        return Preferences.userRoot().node(App.SLUG);
    }

    /** Saved theme, or the default one (none, unreadable or unknown value). */
    public static int load() {
        try {
            return fromSaved(settings().get(KEY, null));
        } catch (RuntimeException unreadable) {
            App.log("---- tema: " + unreadable);
            return DEFAULT;
        }
    }

    /** Keep theme `index` for the next run. Settings that cannot be written only lose the choice (logged). */
    public static void save(int index) {
        // Capture scripts (-Dnmr5.capture=true) switch themes without touching the user's settings.
        if (Boolean.getBoolean("nmr5.capture")) {
            return;
        }
        try {
            Preferences node = settings();
            node.put(KEY, THEMES.get(index).key());
            node.flush();
        } catch (java.util.prefs.BackingStoreException | RuntimeException e) {
            App.log("---- tema: " + e);
        }
    }

    /** WCAG relative luminance of a color. */
    public static double luminance(int c) {
        double sum = 0;
        double[] weight = {0.2126, 0.7152, 0.0722};
        for (int i = 0; i < 3; i++) {
            double v = ((c >> (16 - 8 * i)) & 0xff) / 255.0;
            sum += weight[i] * (v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4));
        }
        return sum;
    }
}
