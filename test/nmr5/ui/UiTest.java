package nmr5.ui;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.DefaultKeyboardFocusManager;
import java.awt.Dimension;
import java.awt.KeyboardFocusManager;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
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
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;
import nmr5.Analog;
import nmr5.Bitbyte;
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

    // Editar > Copiar with the mouse: the open menu has the focus for a moment, the field keeps the permanent one.
    @Test
    void menuActsOnTheFocusedField() {
        JTextField field = new JTextField("36086");
        KeyboardFocusManager before = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        KeyboardFocusManager.setCurrentKeyboardFocusManager(new DefaultKeyboardFocusManager() {
            @Override
            public Component getFocusOwner() {
                return new JRootPane();
            }

            @Override
            public Component getPermanentFocusOwner() {
                return field;
            }
        });
        try {
            assertSame(field, Main.focusedField());
        } finally {
            KeyboardFocusManager.setCurrentKeyboardFocusManager(before);
        }
    }

    // Ctrl+C on an empty field or cell keeps what was copied before.
    @Test
    void copyingNothingKeepsTheClipboard() throws Exception {
        Clipboard clipboard = new Clipboard("test");
        for (String[] step : new String[][] {{"36086", "36086"}, {"", "36086"}, {"5798", "5798"}}) {
            Main.copy(step[0], clipboard);
            assertEquals(step[1], clipboard.getData(DataFlavor.stringFlavor));
        }
    }

    // A selected cell never passes to another point when "Atual" comes, moves or goes.
    @Test
    void selectionEndsWhenThePointsMove() {
        Analog.Calc calc = new Analog.Calc();
        Main.Selection cell = new Main.Selection(Main.Tab.ANALOG, 2, 1);
        Main.Selection all = new Main.Selection(Main.Tab.ANALOG, -1, 0);
        Main.Selection other = new Main.Selection(Main.Tab.RTU, 2, 1);
        Main.Shown before = analogTable(calc);
        calc.edit(Analog.Field.ENG, "30");
        Main.Shown now = analogTable(calc);
        assertEquals("Atual", now.rows().get(2).get(0));
        assertNull(Main.kept(cell, Main.Tab.ANALOG, before, now));
        assertSame(all, Main.kept(all, Main.Tab.ANALOG, before, now));
        assertSame(other, Main.kept(other, Main.Tab.ANALOG, before, now));
        calc.edit(Analog.Field.ENG, "31");
        assertSame(cell, Main.kept(cell, Main.Tab.ANALOG, now, analogTable(calc)));
    }

    private static Main.Shown analogTable(Analog.Calc calc) {
        return Main.Shown.of(Analog.ANALOG_HEADERS, Analog.analogRows(calc));
    }

    // The wheel over a table that does not scroll moves the page (small screens).
    @Test
    void wheelOverAFixedTableScrollsThePage() {
        JPanel content = new JPanel(new BorderLayout());
        DataTable table = new DataTable(null, Main.Tab.ANALOG, false);
        content.add(table);
        content.setPreferredSize(new Dimension(100, 1000));
        JScrollPane page = Ui.scrolled(content);
        page.setSize(100, 200);
        page.doLayout();
        page.getViewport().doLayout();
        table.dispatchEvent(new MouseWheelEvent(table, MouseEvent.MOUSE_WHEEL, 0, 0, 5, 5, 0, false,
            MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, 1));
        assertTrue(page.getViewport().getViewPosition().y > 0);
        // High enough: the content fills the page and nothing scrolls.
        page.setSize(100, 1200);
        page.doLayout();
        page.getViewport().doLayout();
        assertEquals(1200, page.getViewport().getView().getHeight());
    }

    @Test
    void tabLeavesATable() {
        JTable table = new DataTable(null, Main.Tab.RTU, true).table();
        assertTrue(table.getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS)
            .contains(KeyStroke.getKeyStroke("TAB")));
        assertTrue(table.getFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS)
            .contains(KeyStroke.getKeyStroke("shift TAB")));
    }

    // The UTRs the calculation does not hold for are never cut (owner 20/11): the note breaks into more lines.
    @Test
    void noteBreaksInANarrowWindow() {
        JComponent note = Ui.noteLine(Bitbyte.SCOPE_LINE, Bitbyte.EXCEPTIONS, null);
        note.setBounds(0, 0, 2000, Ui.LINE_12);
        assertEquals(Ui.LINE_12, note.getPreferredSize().height);
        note.setBounds(0, 0, 900, Ui.LINE_12);
        assertTrue(note.getPreferredSize().height >= 2 * Ui.LINE_12);
        note.setBounds(0, 0, 2000, 2 * Ui.LINE_12);
        assertEquals(Ui.LINE_12, note.getPreferredSize().height);
        assertEquals(List.of("aa bb", "cc", "dddddd"), Ui.wrap("aa bb cc dddddd", 5, String::length));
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
