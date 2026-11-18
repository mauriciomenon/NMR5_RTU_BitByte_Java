package bitbyte;

import java.awt.Component;
import java.awt.Container;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Converter of the main window: the texts of the Web app 0.3.0 (TEXTOS_sostat), each button once, no old names. */
public class ConverterPanelTest {

    private static final String ARROW = "\u2192";

    private static List<Component> all(Container root) {
        List<Component> found = new ArrayList<>();
        for (Component child : root.getComponents()) {
            found.add(child);
            if (child instanceof Container container) {
                found.addAll(all(container));
            }
        }
        return found;
    }

    /** Every text a person can see: labels, buttons, tooltips, accessible names, table headers and cells. */
    private static List<String> visibleTexts(ConverterPanel panel) {
        List<String> texts = new ArrayList<>();
        for (Component c : all(panel)) {
            if (c instanceof JLabel label) {
                texts.add(label.getText());
            }
            if (c instanceof AbstractButton button) {
                texts.add(button.getText());
            }
            if (c instanceof javax.swing.text.JTextComponent field) {
                texts.add(field.getText());
            }
            if (c instanceof JComponent component) {
                texts.add(component.getToolTipText());
                texts.add(component.getAccessibleContext().getAccessibleName());
            }
            if (c instanceof JTable table) {
                for (int col = 0; col < table.getColumnCount(); col++) {
                    texts.add(table.getColumnName(col));
                    for (int row = 0; row < table.getRowCount(); row++) {
                        texts.add(String.valueOf(table.getValueAt(row, col)));
                    }
                }
            }
        }
        texts.removeIf(text -> text == null || text.isBlank());
        return texts;
    }

    @Test
    void textsAreTheSharedOnes() {
        ConverterPanel panel = new ConverterPanel();
        List<String> texts = visibleTexts(panel);
        for (String expected : new String[] {"Conversao de Pontos SCADA",
                "Regra do SDRM Secao 21. Para um ponto especifico, o banco e a referencia.", "Excecoes",
                "BITBYT (endereco IEC) ou PNTNO (ponto NM)", "BITBYT " + ARROW + " PNTNO", "PNTNO " + ARROW + " BITBYT",
                "Numero digitado = BITBYT (endereco IEC). Atalho: Enter", "Numero digitado = PNTNO (ponto NM)",
                "Limpar", "Resultado", "--", "Faixas aceitas pelo conversor"}) {
            assertTrue(texts.contains(expected), expected + " in " + texts);
        }
        // Base font everywhere (nothing smaller than the app's label font).
        int base = new JLabel().getFont().getSize();
        for (Component c : all(panel)) {
            assertTrue(c.getFont() == null || c.getFont().getSize() >= base, c + " font " + c.getFont());
        }
        assertEquals("<html><div style='width:360px'>Excecoes: SEMD1, SEMD3, SEMD4, CAG60, UTRCLP, UTRs pseudo e 4WAY de"
            + " CD01, ECCANDE e 765kV. Ha pontos divergentes tambem em UTRs padrao (ex.: UTR670-1).</div></html>",
            panel.hint.getToolTipText());
        assertEquals("", panel.input.getText(), "no placeholder");

        JTable table = panel.ranges;
        String[][] expected = {
            {"Tipo", "BITBYT (endereco IEC)", "PNTNO (ponto NM)", "Regra"},
            {"Analogico", "0-2047", "0-2047", "PNTNO = BITBYT (so BITBYT " + ARROW + " PNTNO)"},
            {"2WAY sem timestamp", "10000-11023", "0-2046", "PNTNO = (BITBYT - 10000) x 2"},
            {"2WAY com timestamp", "15000-16023", "2048-4094", "PNTNO = (BITBYT - 15000) x 2 + 2048"},
            {"4WAY sem timestamp", "20000-20255", "4096-4599", "d = BITBYT - 20000; PNTNO = int(d/8) x 16 + d mod 8 + 4096"},
            {"4WAY com timestamp", "25000-25255", "4608-5111", "d = BITBYT - 25000; PNTNO = int(d/8) x 16 + d mod 8 + 4608"},
            {"LACH sem timestamp", "33000-33255", "5120-5623", "d = BITBYT - 33000; PNTNO = int(d/8) x 16 + d mod 8 + 5120"},
            {"LACH com timestamp", "36000-36255", "5632-6135", "d = BITBYT - 36000; PNTNO = int(d/8) x 16 + d mod 8 + 5632"},
            {"Pseudo ponto", "-", "7000-8192", "PNTNO " + ARROW + " BITBYT da 0"}};
        assertEquals(expected.length - 1, table.getRowCount());
        rtu_location.TableAlignmentTest.assertAligned(table, javax.swing.SwingConstants.LEFT,
            javax.swing.SwingConstants.CENTER, javax.swing.SwingConstants.CENTER, javax.swing.SwingConstants.LEFT);
        for (int col = 0; col < 4; col++) {
            assertEquals(expected[0][col], table.getColumnName(col));
            for (int row = 1; row < expected.length; row++) {
                assertEquals(expected[row][col], table.getValueAt(row - 1, col));
                assertFalse(table.isCellEditable(row - 1, col));
            }
        }
    }

    // Owner: the help icon in proportion to its text line.
    @Test
    void helpButtonIsASquareAsTallAsTheScopeLine() {
        ConverterPanel panel = new ConverterPanel();
        JLabel scope = null;
        for (Component c : all(panel)) {
            if ("converterScopeNote".equals(c.getName())) {
                scope = (JLabel) c;
            }
        }
        java.awt.Dimension size = panel.hint.getPreferredSize();
        assertEquals(scope.getPreferredSize().height + 2, size.height);
        assertEquals(size.height, size.width);
        assertEquals(scope.getFont().getSize(), panel.hint.getFont().getSize());
    }

    @Test
    void eachButtonOnce() {
        List<String> buttons = new ArrayList<>();
        for (Component c : all(new ConverterPanel())) {
            if (c instanceof AbstractButton button) {
                buttons.add(button.getText());
            }
        }
        assertEquals(List.of("?", "BITBYT " + ARROW + " PNTNO", "PNTNO " + ARROW + " BITBYT", "Limpar"), buttons);
    }

    // The main window adds the converter once and no menu repeats its buttons.
    @Test
    void mainWindowHasOneConverterAndNoOldNames() throws Exception {
        String frame = new String(Files.readAllBytes(Paths.get("src/bitbyte/MyJFrame.java")), StandardCharsets.UTF_8);
        assertEquals(1, frame.split("new ConverterPanel\\(\\)", -1).length - 1);
        assertFalse(frame.contains("\\u2192") || frame.contains("BITBYT \\u2192") || frame.contains("\"Limpar\""));
        // String literals of the main window: only the app name may say BitByte; nothing says PTNO.
        Matcher literal = Pattern.compile("\"([^\"\\\\]|\\\\.)*\"").matcher(frame);
        while (literal.find()) {
            String text = literal.group().replace("NMR5 RTU BitByte", "");
            assertFalse(text.contains("PTNO") || text.contains("BitByte"), literal.group());
        }
        for (String text : visibleTexts(new ConverterPanel())) {
            assertFalse(text.contains("PTNO") || text.contains("BitByte"), text);
        }
        // The app name, also in the repository links (NMR5_RTU_BitByte_Java).
        assertFalse(AppInfo.aboutText().replace("NMR5 RTU BitByte", "").replace("NMR5_RTU_BitByte", "")
            .contains("BitByte"));
        assertFalse(AppInfo.aboutText().contains("PTNO"));
    }

    // The two buttons of the main window repeat two Tabelas items: each pair is ONE Action (one name, one command);
    // the content grows with the window up to 1150 px and stays centered.
    @Test
    void tableButtonsShareTheMenuActionsAndTheLayoutScales() throws Exception {
        String frame = new String(Files.readAllBytes(Paths.get("src/bitbyte/MyJFrame.java")), StandardCharsets.UTF_8);
        for (String[] pair : new String[][] {{"utrTableAction", "ShowUTR1"}, {"cableTableAction", "jButton_show_CColor"}}) {
            assertEquals(1, frame.split("javax.swing.Action " + pair[0] + " = action\\(", -1).length - 1, pair[0]);
            assertEquals(1, frame.split("tables.add\\(new JMenuItem\\(" + pair[0] + "\\)\\)", -1).length - 1);
            assertEquals(1, frame.split(pair[1] + ".setAction\\(" + pair[0] + "\\)", -1).length - 1);
            assertFalse(frame.contains(pair[1] + ".addActionListener"), pair[1] + " has its own listener");
        }
        assertEquals(1, frame.split("new TableRTU\\(\\)\\)\\)", -1).length - 1, "one command opens the UTR table");
        assertFalse(frame.contains("item(\"Localizacao das UTRs\"") || frame.contains("item(\"Cores dos cabos\""));
        String generated = frame.substring(frame.indexOf("GEN-BEGIN:initComponents"), frame.indexOf("GEN-END:initComponents"));
        assertEquals(2, generated.split("javax.swing.GroupLayout.DEFAULT_SIZE, 1150\\)", -1).length - 1);
        String form = new String(Files.readAllBytes(Paths.get("src/bitbyte/MyJFrame.form")), StandardCharsets.UTF_8);
        assertFalse(form.contains("size=\"10\"") || form.contains("<Events>"));
        // 7.7.0: no footer and no person's name on the main window (code and form).
        for (String source : new String[] {frame, form}) {
            assertFalse(source.contains("jLabel4") || source.contains("Sugest") || source.contains("Menon"));
        }
        assertEquals(2, form.split("max=\"1150\"", -1).length - 1);
    }

    // Owner 2026-11-17: no instructive hints on screen (they go to the README) and no copyright line anywhere.
    @Test
    void noLecturingHintsNorCopyright() throws Exception {
        List<String> banned = List.of("Com/sem timestamp", "Qualquer campo recalcula", "clique na linha",
            "Baud so em canal", "verifique", "lembre-se", "Copyright");
        try (java.util.stream.Stream<java.nio.file.Path> files = Files.walk(Paths.get("src"))) {
            for (java.nio.file.Path file : (Iterable<java.nio.file.Path>) files.filter(Files::isRegularFile)::iterator) {
                String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                for (String phrase : banned) {
                    assertFalse(text.toLowerCase().contains(phrase.toLowerCase()), file + ": " + phrase);
                }
            }
        }
        for (String doc : new String[] {"README.md", "scripts/package-debian-dist.sh", "scripts/package-win-dist.ps1",
                "tools/nsis/installer.nsi"}) {
            String text = new String(Files.readAllBytes(Paths.get(doc)), StandardCharsets.UTF_8);
            assertFalse(text.contains("Copyright (C)") || text.contains("Copyright: 2026"), doc);
        }
    }

    @Test
    void convertsBothWaysAndClears() {
        ConverterPanel panel = new ConverterPanel();
        panel.input.setText("36086");
        panel.input.postActionEvent();  // Enter = BITBYT -> PNTNO
        assertEquals("5798", panel.result.getText());
        assertEquals("PNTNO do BITBYT 36086", panel.caption.getText());
        assertEquals("", panel.message.getText().trim());
        panel.input.setText(" 5798 ");
        panel.toBitbyt.doClick();
        assertEquals("36086", panel.result.getText());
        assertEquals("BITBYT do PNTNO 5798", panel.caption.getText());
        panel.input.setText("2");
        panel.toBitbyt.doClick();
        assertEquals("10001", panel.result.getText());
        assertEquals("Resultado: Bloco 2WAY sem timestamp (Secao 21). Se for analogico (SOANLG): BITBYT = PNTNO.",
            panel.message.getText());
        panel.input.setText("7000");
        panel.toBitbyt.doClick();
        assertEquals("0", panel.result.getText());
        assertEquals("Aviso: Faixa de pseudo ponto: BITBYT 0 nas UTRs padrao. SEMD1, SEMD3 e SEMD4 tem pontos reais"
            + " aqui.", panel.message.getText());
        assertEquals(Themes.warning(), panel.message.getForeground());
        panel.input.setText("36256");
        panel.toPntno.doClick();
        assertEquals("--", panel.result.getText());
        assertEquals("Resultado", panel.caption.getText());
        assertEquals("Erro: Entrada invalida ou fora das faixas do SDRM.", panel.message.getText());
        panel.input.setText("100");
        panel.toPntno.doClick();
        assertEquals("Resultado: Faixa 0-2047: mesmo numero (analogico, SOANLG).", panel.message.getText());
        assertFalse(Themes.warning().equals(panel.message.getForeground()), "a plain result is not a warning");
        panel.reset();
        assertEquals("", panel.input.getText());
        assertEquals("--", panel.result.getText());
        assertEquals("Resultado", panel.caption.getText());
        assertEquals("", panel.message.getText().trim());
    }
}
