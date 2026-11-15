package bitbyte;

import operacoes.AnalogCalculator.Mode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AnalogCalculatorPanelTest {

    @Test
    void opensWithTheDefaultExampleCalculated() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();

        assertEquals("5", panel.measured.getText());
        assertEquals("12", panel.current.getText());
        assertEquals("-2.5", panel.bias.getText());
        assertEquals("12.5", panel.scale.getText());
        assertEquals("19660", panel.rawInt.getText());
        assertEquals("0x4ccc", panel.rawHex.getText());
        assertEquals("12 mA | 50.0% range | 60.0% raw", panel.status.getText());
    }

    @Test
    void hexInputAndOutOfScaleStatus() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.mode.setSelectedItem(Mode.RAW_HEX16);
        panel.value.setText(" 0xE667 ");
        panel.calculate.doClick();

        assertEquals("-6553", panel.rawInt.getText());
        assertEquals("0xe667", panel.rawHex.getText());
        assertEquals("-3.99976", panel.current.getText());
        assertEquals("FORA ESCALA | -4 mA | -50.0% range | -20.0% raw", panel.status.getText());
    }

    @Test
    void valueOutsideInt16ShowsNoRawCount() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.value.setText("11");
        panel.calculate();

        assertEquals("--", panel.rawInt.getText());
        assertEquals("--", panel.rawHex.getText());
        assertEquals("21.6", panel.current.getText());
    }

    @Test
    void invalidInputClearsResultsAndShowsTheMessage() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.rangeSup.setText("0");
        panel.calculate();
        assertEquals("Range superior deve ser diferente do inferior", panel.status.getText());
        assertEquals("--", panel.rawHex.getText());
        assertEquals("--", panel.measured.getText());

        panel.rangeSup.setText("10");
        panel.value.setText("1 2");
        panel.calculate();
        assertEquals("Valor: valor numerico invalido.", panel.status.getText());

        panel.mode.setSelectedItem(Mode.RAW_INT16);
        panel.value.setText("32768");
        panel.calculate();
        assertEquals("INT16 deve ser um inteiro entre -32768 e 32767.", panel.status.getText());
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
