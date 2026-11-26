package nmr5.ui;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JEditorPane;
import javax.swing.KeyStroke;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;
import org.junit.jupiter.api.Test;

/** Screen tables that need no window (headless): menus and keys, tab names, icons, the guide and its web copy. */
class UiTest {

    // Nothing duplicated (REGRA_VISUAL): each command in one menu entry, each key once; the names are the Rust ones.
    @Test
    void menusAndKeysAsTheRustApp() {
        List<String> titles = Main.MENUS.stream().map(Map.Entry::getKey).toList();
        assertEquals(List.of("Arquivo", "Editar", "Exibir", "Configura\u00e7\u00f5es", "Ajuda"), titles);
        List<String> labels = new ArrayList<>();
        Set<Main.Command> commands = new HashSet<>();
        for (Map.Entry<String, List<Main.Item>> menu : Main.MENUS) {
            for (Main.Item item : menu.getValue()) {
                labels.add(item.label() == null ? "-" : item.label());
                assertTrue(item.command() == null || commands.add(item.command()), "twice: " + item);
            }
        }
        assertEquals(List.of("Limpar filtros/c\u00e1lculos", "Sair", "Copiar", "Copiar tabela", "Selecionar tudo",
            "Pontos Anal\u00f3gicos", "Pontos Digitais", "Localiza\u00e7\u00e3o das UTRs",
            "Canais e Protocolos", "Cabos", "-", "Gr\u00e1fico da escala", "Tema", "Guia NMR5", "Guia no navegador",
            "Sobre"), labels);
        assertEquals(Set.of(Main.Command.values()), commands);
        Set<KeyStroke> keys = new HashSet<>(Main.KEYS.values());
        assertEquals(Main.KEYS.size(), keys.size());
        assertEquals("shift ctrl pressed C", Main.KEYS.get(Main.Command.COPY_TABLE).toString());
        assertEquals("pressed F1", Main.KEYS.get(Main.Command.GUIDE).toString());
        assertEquals(11, Main.KEYS.size());
    }

    // An error in an event goes to the log and the app goes on; only a critical one closes it.
    @Test
    void onlyCriticalErrorsCloseTheApp() {
        assertTrue(!Main.critical(new IllegalStateException("x"), true));
        assertTrue(Main.critical(new OutOfMemoryError(), true));
        assertTrue(Main.critical(new AssertionError(), true));
        assertTrue(Main.critical(new IllegalStateException("before the window"), false));
    }

    @Test
    void everyIconSizeLoads() throws IOException {
        assertEquals(List.of(16, 20, 24, 32, 40, 48, 64, 96, 128, 256),
            Main.ICONS.stream().map(icon -> icon.getWidth(null)).toList());
        // exe/installer/.deb/.app icon (process-icon1.*) and window icon are the same 256 px image.
        assertArrayEquals(Files.readAllBytes(Path.of("process-icon1.png")),
            Files.readAllBytes(Path.of("resources/icon/nmr5_256.png")));
    }

    @Test
    @SuppressWarnings("deprecation")
    void guidePageLoadsWithEveryFigure() throws Exception {
        JEditorPane pane = GuideWindow.pane();
        HTMLDocument doc = (HTMLDocument) pane.getDocument();
        assertTrue(doc.getText(0, doc.getLength()).strip().startsWith("Guia NMR5"));
        int images = 0;
        for (HTMLDocument.Iterator it = doc.getIterator(HTML.Tag.IMG); it.isValid(); it.next()) {
            String src = String.valueOf(it.getAttributes().getAttribute(HTML.Attribute.SRC));
            // Same resolution as the HTML view (also inside a jar).
            try (java.io.InputStream in = new URL(doc.getBase(), src).openStream()) {
                assertTrue(in.readAllBytes().length > 1000, src);
            }
            images++;
        }
        assertEquals(11, images);
        String html = new String(GuideWindow.class.getResourceAsStream(GuideWindow.PAGE).readAllBytes(),
            StandardCharsets.UTF_8);
        assertTrue(!html.contains("DB4") && !html.contains("2026-07-14"), "no database copy name nor date");
    }

    // Ajuda > Guia no navegador writes the page and every figure it uses next to it.
    @Test
    void webGuideIsWrittenWithItsFigures() throws IOException {
        Path dir = Path.of("build/guia-test");
        Path page = GuideWindow.writeWeb(dir);
        String html = Files.readString(page, StandardCharsets.UTF_8);
        List<String> used = new ArrayList<>();
        String[] parts = html.split("src=\"img/");
        for (int i = 1; i < parts.length; i++) {
            used.add(parts[i].substring(0, parts[i].indexOf('"')));
        }
        assertEquals(11, used.size());
        for (String name : used) {
            assertTrue(Files.size(dir.resolve("img").resolve(name)) > 1000, name);
        }
        assertTrue(html.contains("Guia NMR5"));
    }
}
