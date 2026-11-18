package bitbyte;

import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.JTextField;
import operacoes.AnalogCalculator.Transducer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Calculator window, same form rule as the Web app (tests/calculadora_v2.mjs, section 3): one edit recalculates
 * the rest, the edited field is never rewritten, an error rewrites nothing.
 */
public class AnalogCalculatorPanelTest {

    private static String point(AnalogCalculatorPanel panel) {
        return String.join(" ", panel.measured.getText(), panel.current.getText(), panel.rawInt.getText(),
            panel.rawHex.getText());
    }

    private static String config(AnalogCalculatorPanel panel) {
        return String.join(" ", String.valueOf(panel.transducer.getSelectedItem()), String.valueOf(panel.span.getSelectedItem()),
            panel.limInf.getText(), panel.limSup.getText(), panel.rangeInf.getText(), panel.rangeSup.getText(),
            panel.bias.getText(), panel.scale.getText());
    }

    private static String row(AnalogCalculatorPanel panel, int row) {
        StringBuilder text = new StringBuilder();
        for (int column = 0; column < panel.tableModel.getColumnCount(); column++) {
            text.append(column == 0 ? "" : " ").append(panel.tableModel.getValueAt(row, column));
        }
        return text.toString();
    }

    private static JTextField[] fields(AnalogCalculatorPanel p) {
        return new JTextField[] {p.limInf, p.limSup, p.rangeInf, p.rangeSup, p.bias, p.scale, p.measured, p.current,
            p.rawInt, p.rawHex};
    }

    private static String all(AnalogCalculatorPanel panel) {
        return config(panel) + " | " + point(panel);
    }

    // Spreadsheet example: 4-20 mA, Unipolar, 0..80, Medido 40.
    private static AnalogCalculatorPanel start() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.setValues(Transducer.MA_4_20, AnalogCalculatorPanel.UNIPOLAR, "0", "80", "40");
        return panel;
    }

    @Test
    void opensWithTheDefaultExampleCalculated() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        assertEquals("4-20 mA Unipolar 4 20 0 10 -2.5 10", config(panel));
        assertEquals("5 12 19660 0x4ccc", point(panel));
        assertEquals("12 mA | 50.0% range | 60.0% raw", panel.status.getText());
        assertEquals("[ENG, mA, INT16, HEX16, SCADA]", java.util.Arrays.toString(AnalogCalculatorPanel.TABLE_COLUMNS));
        assertEquals("0 4 6553 0x1999 -0.000152593", row(panel, 0));
        assertEquals("5 12 19660 0x4ccc 4.99992", row(panel, 2));
        assertEquals("10 20 32767 0x7fff 10", row(panel, 4));
    }

    @Test
    void valueFieldsRecalculateTheOthersAndKeepWhatWasTyped() {
        AnalogCalculatorPanel panel = start();
        assertEquals("4-20 mA Unipolar 4 20 0 80 -20 80", config(panel));
        assertEquals("40 12 19660 0x4ccc", point(panel));
        assertEquals("0 4 6553 0x1999 -0.00122074", row(panel, 0));

        panel.rawInt.setText("6553");
        assertEquals("-0.00122074 3.99976 6553 0x1999", point(panel));
        panel.rangeSup.setText("100");
        // The INT16 typed last stays the source; Medido and BIAS/SCALE follow the new range.
        assertEquals("4-20 mA Unipolar 4 20 0 100 -25 100", config(panel));
        assertEquals("6553", panel.rawInt.getText());

        AnalogCalculatorPanel hex = start();
        hex.rawHex.setText("7fff");
        assertEquals("80 20 32767 7fff", point(hex));

        hex.measured.setText("90");
        assertEquals("90 22 -- --", point(hex));
        assertTrue(hex.status.getText().startsWith("FORA ESCALA"));
    }

    @Test
    void biasScaleGiveTheRangeOnlyForAChosenTransducer() {
        AnalogCalculatorPanel panel = start();
        panel.bias.setText("-25");
        panel.scale.setText("100");
        assertEquals("4-20 mA Unipolar 4 20 0 100 -25 100", config(panel));

        AnalogCalculatorPanel zero = start();
        zero.transducer.setSelectedItem(Transducer.MA_0_20);
        assertEquals("0-20 mA Unipolar 0 20 0 80 0 80", config(zero));
        zero.bias.setText("-36");
        assertEquals("0-20 mA Unipolar 0 20 -36 80 -36 80", config(zero));

        // Typed limits: the same BIAS/SCALE fit any current range, so there is no inverse.
        AnalogCalculatorPanel custom = start();
        custom.limInf.setText("2");
        assertEquals("outro Unipolar 2 20 0 80 -8.88889 80", config(custom));
        String before = all(custom);
        custom.bias.setText("-5");
        assertEquals("BIAS/SCALE \u2192 Range so com transdutor 4-20 ou 0-20 mA escolhido.", custom.status.getText());
        assertEquals(before.replace(" -8.88889 ", " -5 "), all(custom));

        custom.limInf.setText("4");
        assertEquals(Transducer.MA_4_20, custom.transducer.getSelectedItem());
    }

    @Test
    void bipolarIsZeroToTwentyBothSigns() {
        AnalogCalculatorPanel panel = start();
        panel.rangeInf.setText("-80");
        panel.span.setSelectedItem(AnalogCalculatorPanel.BIPOLAR);
        assertEquals("0-20 mA Bipolar -20 20 -80 80 0 80", config(panel));
        assertEquals("-80 -20 -32768 0x8000 -80.0024", row(panel, 0));
        assertEquals("-40 -10 -16384 0xc000 -40.0012", row(panel, 1));
        assertEquals("0 0 0 0x0000 0", row(panel, 2));
        assertEquals("40 10 16383 0x3fff 39.9988", row(panel, 3));
        assertEquals("80 20 32767 0x7fff 80", row(panel, 4));

        panel.rawInt.setText("-16384");
        assertEquals("-40 -10 -16384 0xc000", point(panel));
        assertFalse(panel.status.getText().startsWith("FORA ESCALA"));

        // BIAS/SCALE -> Range in bipolar: inf = 2 x BIAS - SCALE.
        panel.bias.setText("10");
        assertEquals("0-20 mA Bipolar -20 20 -60 80 10 80", config(panel));

        // 4-20 mA has no bipolar: choosing it goes back to Unipolar.
        panel.transducer.setSelectedItem(Transducer.MA_4_20);
        assertEquals("4-20 mA Unipolar 4 20 -60 80", config(panel).substring(0, "4-20 mA Unipolar 4 20 -60 80".length()));
    }

    @Test
    void errorsRewriteNothing() {
        String[][] edits = {{"measured", "-"}, {"measured", ""}, {"rawInt", "40000"}, {"rawHex", "g"},
            {"rangeSup", "0"}, {"limSup", "abc"}, {"bias", ","}};
        for (String[] edit : edits) {
            AnalogCalculatorPanel panel = start();
            String before = all(panel);
            JTextField field = field(panel, edit[0]);
            String typedBefore = field.getText();
            field.setText(edit[1]);
            String expected = before.replaceFirst("(^| )" + java.util.regex.Pattern.quote(typedBefore) + "( |$)",
                "$1" + java.util.regex.Matcher.quoteReplacement(edit[1]) + "$2");
            assertNotEquals("", panel.status.getText());
            assertTrue(panel.status.getForeground().equals(Themes.warning()), edit[0]);
            // Only the edited field changed (limSup "abc" also turns the transducer into "outro").
            assertEquals(expected.replace("4-20 mA", panel.transducer.getSelectedItem().toString()), all(panel),
                edit[0] + "=" + edit[1]);
        }
    }

    private static JTextField field(AnalogCalculatorPanel p, String name) {
        try {
            return (JTextField) AnalogCalculatorPanel.class.getDeclaredField(name).get(p);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    // Random edit sequences: the edited field keeps exactly what was typed and no field is ever emptied.
    @Test
    void randomEditsNeverRewriteTheEditedFieldNorEmptyAnother() {
        AnalogCalculatorPanel panel = start();
        Random random = new Random(7);
        JTextField[] fields = fields(panel);
        for (int i = 0; i < 3000; i++) {
            int pick = random.nextInt(fields.length + 2);
            if (pick == fields.length) {
                panel.transducer.setSelectedIndex(random.nextInt(3));
                continue;
            }
            if (pick == fields.length + 1) {
                panel.span.setSelectedIndex(random.nextInt(2));
                continue;
            }
            JTextField field = fields[pick];
            String text = field == panel.rawHex ? Integer.toHexString(random.nextInt(0x10000))
                : field == panel.rawInt ? String.valueOf(random.nextInt(65536) - 32768)
                : String.valueOf(Math.round((random.nextDouble() - 0.3) * 2000) / 10.0);
            field.setText(text);
            assertEquals(text, field.getText(), "edit " + i);
            for (JTextField other : fields) {
                assertFalse(other.getText().isEmpty(), "edit " + i + " emptied a field");
            }
        }
    }

    @Test
    void resetGoesBackToTheDefaults() {
        AnalogCalculatorPanel panel = start();
        panel.span.setSelectedItem(AnalogCalculatorPanel.BIPOLAR);
        panel.bias.setText("3");
        panel.rawHex.setText("7fff");
        panel.reset();
        assertEquals("4-20 mA Unipolar 4 20 0 10 -2.5 10", config(panel));
        assertEquals("5 12 19660 0x4ccc", point(panel));
    }

    // Nothing cut: every column of the 5-point table asks for the width of its longest value (4-20 mA, 0..100 gives
    // SCADA -0.00152593 on the first row).
    @Test
    void tableColumnsFitTheirValues() {
        Themes.apply("Gruvbox");
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.setValues(Transducer.MA_4_20, AnalogCalculatorPanel.UNIPOLAR, "0", "100", "50");
        javax.swing.JTable table = panel.table;
        int right = javax.swing.SwingConstants.RIGHT;
        rtu_location.TableAlignmentTest.assertAligned(table, right, right, right, javax.swing.SwingConstants.CENTER, right);
        for (int column = 0; column < table.getColumnCount(); column++) {
            for (int row = 0; row < table.getRowCount(); row++) {
                int needed = table.prepareRenderer(table.getCellRenderer(row, column), row, column)
                    .getPreferredSize().width;
                assertTrue(needed + table.getIntercellSpacing().width
                        <= table.getColumnModel().getColumn(column).getPreferredWidth(),
                    table.getValueAt(row, column) + " in column " + column);
            }
        }
    }

    @Test
    void chartPaintsTheTableAndThePoint() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        AnalogChartPanel chart = panel.chartPanel;
        chart.setSize(chart.getPreferredSize());
        BufferedImage image = new BufferedImage(chart.getWidth(), chart.getHeight(), BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = image.createGraphics();
        chart.paint(g);
        g.dispose();
        // Something besides the background was drawn (line, points, labels).
        int background = image.getRGB(1, 1);
        int drawn = 0;
        for (int x = 0; x < image.getWidth(); x += 3) {
            for (int y = 0; y < image.getHeight(); y += 3) {
                drawn += image.getRGB(x, y) != background ? 1 : 0;
            }
        }
        assertTrue(drawn > 500, "pixels drawn: " + drawn);
    }

    @Test
    void significantDigitsLikePythonG() {
        assertEquals("0", AnalogCalculatorPanel.significant(0, 6));
        assertEquals("4.99985", AnalogCalculatorPanel.significant(4.999847407452621, 6));
        assertEquals("-2.5", AnalogCalculatorPanel.significant(-2.5, 6));
        assertEquals("1250", AnalogCalculatorPanel.significant(1250, 6));
        assertEquals("0.000123457", AnalogCalculatorPanel.significant(0.000123456789, 6));
    }
}
