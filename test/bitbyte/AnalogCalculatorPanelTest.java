package bitbyte;

import java.awt.image.BufferedImage;
import operacoes.AnalogCalculator.Transducer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Calculator window: every field recalculates the others and nothing typed is cleared. */
public class AnalogCalculatorPanelTest {

    private static String point(AnalogCalculatorPanel panel) {
        return String.join(" ", panel.measured.getText(), panel.current.getText(), panel.rawInt.getText(),
            panel.rawHex.getText());
    }

    private static String config(AnalogCalculatorPanel panel) {
        return String.join(" ", String.valueOf(panel.transducer.getSelectedItem()), String.valueOf(panel.span.getSelectedItem()),
            panel.rangeInf.getText(), panel.rangeSup.getText(), panel.bias.getText(), panel.scale.getText());
    }

    private static String row(AnalogCalculatorPanel panel, int row) {
        StringBuilder text = new StringBuilder();
        for (int column = 0; column < panel.tableModel.getColumnCount(); column++) {
            text.append(column == 0 ? "" : " ").append(panel.tableModel.getValueAt(row, column));
        }
        return text.toString();
    }

    @Test
    void opensWithTheDefaultExampleCalculated() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();

        assertEquals("4-20 mA Unipolar 0 10 -2.5 10", config(panel));
        assertEquals("5 12 19660 0x4ccc", point(panel));
        assertEquals("12 mA | 50.0% range | 60.0% raw", panel.status.getText());
        assertEquals("[Eng (UTR), mA, INT16, HEX16, Eng (SCADA)]", java.util.Arrays.toString(AnalogCalculatorPanel.TABLE_COLUMNS));
        assertEquals("0 4 6553 0x1999 -0.000152593", row(panel, 0));
        assertEquals("5 12 19660 0x4ccc 4.99992", row(panel, 2));
        assertEquals("10 20 32767 0x7fff 10", row(panel, 4));
    }

    @Test
    void anyPointFieldRecalculatesTheOthersAndKeepsWhatWasTyped() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.rawInt.setText("32767");
        assertEquals("10 20 32767 0x7fff", point(panel));

        panel.rawHex.setText(" 0xE667 ");
        assertEquals("-6553", panel.rawInt.getText());
        assertEquals(" 0xE667 ", panel.rawHex.getText());
        assertEquals("-3.99976", panel.current.getText());
        assertEquals("FORA ESCALA | -4 mA | -50.0% range | -20.0% raw", panel.status.getText());

        panel.current.setText("16");
        assertEquals("7.5 16 26213 0x6665", point(panel));

        panel.measured.setText("11");
        assertEquals("11 21.6 -- --", point(panel));
    }

    @Test
    void invalidInputOnlyShowsTheMessageAndClearsNothing() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.measured.setText("abc");
        assertEquals("Medido: valor numerico invalido.", panel.status.getText());
        assertEquals("abc 12 19660 0x4ccc", point(panel));
        assertEquals("4-20 mA Unipolar 0 10 -2.5 10", config(panel));

        panel.measured.setText("5");
        panel.rangeSup.setText("0");
        assertEquals("Range superior deve ser diferente do inferior", panel.status.getText());
        assertEquals("0", panel.rangeSup.getText());
        assertEquals("5 12 19660 0x4ccc", point(panel));

        panel.rangeSup.setText("10");
        panel.rawInt.setText("32768");
        assertEquals("INT16 deve ser um inteiro entre -32768 e 32767.", panel.status.getText());
        assertEquals("5 12 32768 0x4ccc", point(panel));

        // Fixing the field recalculates again.
        panel.rawInt.setText("32767");
        assertEquals("10 20 32767 0x7fff", point(panel));
        assertEquals("20 mA | 100.0% range | 100.0% raw", panel.status.getText());
    }

    @Test
    void rangeGivesBiasScaleAndKeepsThePointTyped() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.rangeSup.setText("100");
        assertEquals("4-20 mA Unipolar 0 100 -25 100", config(panel));
        assertEquals("5 4.8 7864 0x1eb8", point(panel));

        panel.rawInt.setText("19660");
        panel.rangeSup.setText("80");
        // The INT16 typed last stays the source; the engineering value follows the new range.
        assertEquals("19660", panel.rawInt.getText());
        assertEquals("39.9994", panel.measured.getText());
    }

    @Test
    void biasScaleGiveTheRangeOfTheChosenTransducer() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.bias.setText("-25");
        panel.scale.setText("100");
        assertEquals("4-20 mA Unipolar 0 100 -25 100", config(panel));

        panel.transducer.setSelectedItem(Transducer.MA_0_20);
        assertEquals("0-20 mA Unipolar -25 100 -25 100", config(panel));

        panel.scale.setText("-25");
        assertEquals("SCALE deve ser diferente do BIAS", panel.status.getText());
        assertEquals("0-20 mA Unipolar -25 100 -25 -25", config(panel));

        // Editing the range again makes the range the source.
        panel.rangeInf.setText("0");
        assertEquals("0-20 mA Unipolar 0 100 0 100", config(panel));
    }

    @Test
    void bipolarIsZeroToTwentyBothSigns() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.span.setSelectedItem(AnalogCalculatorPanel.BIPOLAR);
        assertEquals(Transducer.MA_0_20, panel.transducer.getSelectedItem());

        panel.rangeInf.setText("-100");
        panel.rangeSup.setText("100");
        assertEquals("0-20 mA Bipolar -100 100 0 100", config(panel));
        assertEquals("-100 -20 -32768 0x8000 -100.003", row(panel, 0));
        assertEquals("-50 -10 -16384 0xc000 -50.0015", row(panel, 1));
        assertEquals("0 0 0 0x0000 0", row(panel, 2));
        assertEquals("50 10 16383 0x3fff 49.9985", row(panel, 3));
        assertEquals("100 20 32767 0x7fff 100", row(panel, 4));

        panel.rawInt.setText("-16384");
        assertEquals("-50.0015 -10 -16384 0xc000", point(panel));
        assertFalse(panel.status.getText().startsWith("FORA ESCALA"));

        panel.span.setSelectedItem(AnalogCalculatorPanel.UNIPOLAR);
        assertEquals(Transducer.MA_0_20, panel.transducer.getSelectedItem());
        assertTrue(panel.status.getText().startsWith("FORA ESCALA"), "negative INT16 is out of a unipolar range");
    }

    @Test
    void resetGoesBackToTheDefaults() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.span.setSelectedItem(AnalogCalculatorPanel.BIPOLAR);
        panel.bias.setText("3");
        panel.rawHex.setText("7fff");
        panel.reset();
        assertEquals("4-20 mA Unipolar 0 10 -2.5 10", config(panel));
        assertEquals("5 12 19660 0x4ccc", point(panel));
        panel.span.setSelectedItem(AnalogCalculatorPanel.BIPOLAR);
        // Bipolar exists only for 0-20 mA: choosing 4-20 mA goes back to Unipolar.
        panel.transducer.setSelectedItem(Transducer.MA_4_20);
        assertEquals(AnalogCalculatorPanel.UNIPOLAR, panel.span.getSelectedItem());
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
