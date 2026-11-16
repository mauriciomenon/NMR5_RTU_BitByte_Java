package bitbyte;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.List;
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

    private static int luma(Color c) {
        return (c.getRed() * 299 + c.getGreen() * 587 + c.getBlue() * 114) / 1000;
    }
}
