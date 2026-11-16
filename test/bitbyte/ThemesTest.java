package bitbyte;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.List;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.UIManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Configuracoes > Tema: same six names as the Python and C++ apps, colours of the C++ qml/Theme.qml. */
public class ThemesTest {

    @Test
    void sixThemesWithTheSharedNames_gruvboxFirst() {
        assertEquals(List.of("Gruvbox", "Escuro", "Claro", "Cinza", "Azul", "Dracula"), Themes.NAMES);
        assertEquals("Gruvbox", Themes.DEFAULT);
    }

    @Test
    void applySetsTheNimbusColoursOfThePalette() {
        Themes.apply("Claro");
        assertEquals("Claro", Themes.current());
        assertEquals("Nimbus", UIManager.getLookAndFeel().getName());
        assertEquals(Color.decode("#f3f5f7"), UIManager.getColor("control"), "Theme.qml light.window");
        assertEquals(Color.decode("#1f2933"), UIManager.getColor("text"));
        assertEquals(Color.decode("#e4e8ed"), Themes.section());

        Themes.apply("Dracula");
        assertEquals(Color.decode("#282a36"), UIManager.getColor("control"));
        assertEquals(Color.decode("#ffb86c"), Themes.warning());
    }

    @Test
    void everyThemeAppliesAndAnUnknownNameFallsBackToGruvbox() {
        for (String name : Themes.NAMES) {
            Themes.apply(name);
            assertEquals(name, Themes.current());
            // Dark themes: light text on a dark window; light themes the reverse.
            Color window = UIManager.getColor("control");
            Color text = UIManager.getColor("text");
            assertTrue(Math.abs(luma(window) - luma(text)) > 120, name + " text contrast");
        }
        Themes.apply("Inexistente");
        assertEquals("Gruvbox", Themes.current());
        assertEquals(Color.decode("#282828"), UIManager.getColor("control"));
    }

    // A selected row (copy needs one) must stay readable: WCAG AA contrast (4.5:1) in every theme.
    @Test
    void selectedTableAndListRowsAreReadableInEveryTheme() {
        for (String name : Themes.NAMES) {
            Themes.apply(name);
            JTable table = new JTable(1, 1);
            JList<String> list = new JList<>(new String[] {"UTR501"});
            assertTrue(contrast(table.getSelectionForeground(), table.getSelectionBackground()) >= 4.5,
                name + " selected table row");
            assertTrue(contrast(list.getSelectionForeground(), list.getSelectionBackground()) >= 4.5,
                name + " selected list row");
        }
    }

    private static double contrast(Color a, Color b) {
        double x = luminance(a);
        double y = luminance(b);
        return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05);
    }

    private static double luminance(Color c) {
        double sum = 0;
        double[] weights = {0.2126, 0.7152, 0.0722};
        int[] channels = {c.getRed(), c.getGreen(), c.getBlue()};
        for (int i = 0; i < 3; i++) {
            double v = channels[i] / 255.0;
            sum += weights[i] * (v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4));
        }
        return sum;
    }

    private static int luma(Color c) {
        return (c.getRed() * 299 + c.getGreen() * 587 + c.getBlue() * 114) / 1000;
    }
}
