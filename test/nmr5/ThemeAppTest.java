package nmr5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Rust theme.rs and lib.rs tests: the 7 themes and their contrast, names and title, the error log. */
class ThemeAppTest {

    @Test
    void theSevenThemesOfTheRustAppInItsOrder() {
        assertEquals(List.of("Gruvbox", "Escuro", "Claro", "Cinza", "Azul", "Dracula", "Rust"),
            Theme.THEMES.stream().map(Theme.Entry::name).toList());
        assertEquals(List.of("gruvbox", "dark", "light", "gray", "blue", "dracula", "rust"),
            Theme.THEMES.stream().map(Theme.Entry::key).toList());
        // The Rust theme (the look of the Rust app 1.0.0) is the default, also for the 7.x saved names.
        assertEquals("rust", Theme.THEMES.get(Theme.DEFAULT).key());
        assertEquals(Theme.DEFAULT, Theme.fromSaved(null));
        assertEquals(Theme.DEFAULT, Theme.fromSaved("Gruvbox"));
        assertEquals(5, Theme.fromSaved("dracula"));
        assertEquals(0xffffff, Theme.mix(0xffffff, 0x000000, 255));
        assertEquals(0x000000, Theme.mix(0xffffff, 0x000000, 0));
        Theme.set(99);
        assertEquals(Theme.DEFAULT, Theme.current());
        Theme.set(2);
        assertEquals(0xf7f8fa, Theme.palette().table());
        Theme.set(Theme.DEFAULT);
    }

    private static double contrast(int a, int b) {
        double x = Theme.luminance(a);
        double y = Theme.luminance(b);
        return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05);
    }

    // WCAG contrast of the texts that carry information, as the Rust and Python tests of the themes.
    @Test
    void readableTextsInEveryTheme() {
        for (Theme.Entry e : Theme.THEMES) {
            Theme.Palette p = e.palette();
            for (int color : new int[] {p.text(), p.ok(), p.bad(), p.error(), p.muted()}) {
                assertTrue(contrast(color, p.bg()) >= 4.5, e.key() + " " + Integer.toHexString(color));
            }
            assertTrue(contrast(p.onPrimary(), p.primary()) >= 3, e.key());
            // Links (Sobre) are text in the accent color on the window.
            assertTrue(contrast(p.accent(), p.dialog()) >= 4.5, e.key() + " links");
            assertTrue(contrast(p.selectedText(), p.selected()) >= 4.5, e.key() + " selected");
            assertTrue(contrast(p.text(), p.selected()) >= 4.5, e.key() + " field selection");
            // A found cell is told apart from the others by its text alone, on both row colors.
            assertNotEquals(p.found(), p.text(), e.key());
            for (int row : new int[] {p.table(), p.tableAlt()}) {
                assertTrue(contrast(p.found(), row) >= 3, e.key() + " found on " + Integer.toHexString(row));
            }
        }
        assertEquals(List.of("gruvbox", "dark", "blue", "dracula"),
            Theme.THEMES.stream().filter(e -> e.palette().dark()).map(Theme.Entry::key).toList());
    }

    @Test
    void namesTitleAndPinnedLookAndFeel() throws IOException {
        assertEquals("NMR5 RTU BitByte (Java)", App.DISPLAY_NAME);
        assertEquals("NMR5 RTU BitByte " + App.version() + " - Java", App.windowTitle());
        assertEquals("Sobre - NMR5 RTU BitByte", App.subWindowTitle("Sobre"));
        // Tests run from classes, not the jar.
        assertEquals("dev", App.buildLabel());
        String hash = "0123456789abcdef0123456789abcdef01234567";
        assertEquals("commit " + hash + " - 2026-11-26", App.buildLabel(hash, "2026-11-26"));
        assertEquals("dev", App.buildLabel(null, "2026-11-26"));
        assertEquals("Licen\u00e7a: GPL v2 ou posterior", App.LICENSE_LINE);
        assertEquals("Convers\u00e3o BITBYTE/PNTNO, calculadora anal\u00f3gica, UTRs e cabos do SCADA NMR5.", App.APP_FUNCTION);
        // Owner 26/11: the package stays GPL v2 only, so the app takes no runtime library (Swing alone).
        String gradle = Files.readString(Path.of("build.gradle"), StandardCharsets.UTF_8);
        assertTrue(!gradle.contains("implementation ") && !gradle.contains("runtimeOnly "), "runtime dependency");
        assertTrue(App.runtimeLine().startsWith("Java ") && App.runtimeLine().endsWith(", Swing"));
    }

    @Test
    void errorLogCreatesTheFolderAndAppends() throws IOException {
        // Under build/ (git-ignored); the nested folder proves the folder is created.
        Path dir = Path.of("build/log-test/a/b");
        Path root = Path.of("build/log-test");
        if (Files.exists(root)) {
            try (var walk = Files.walk(root)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
        App.appendLog(dir, "primeiro");
        App.appendLog(dir, "segundo");
        assertEquals(List.of("primeiro", "segundo"), Files.readAllLines(dir.resolve(App.LOG_FILE), StandardCharsets.UTF_8));
        // A folder that cannot be created (a file is in the way) only goes to stderr, no exception.
        App.appendLog(dir.resolve(App.LOG_FILE).resolve("x"), "nada");
        assertEquals("nmr5-rtu-bitbyte-java-erro.log", App.LOG_FILE);
    }
}
