package bitbyte;

import operacoes.AnalogCalculator.Mode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Preset buttons: same labels and values as the Python and C++ apps. */
public class AnalogPresetTest {

    private static String fields(AnalogCalculatorPanel panel) {
        return String.join(" ", panel.limInf.getText(), panel.limSup.getText(), panel.rangeInf.getText(),
            panel.rangeSup.getText(), String.valueOf(panel.mode.getSelectedItem()), panel.value.getText());
    }

    @Test
    void preset0to20FillsTheFieldsAndCalculates() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        assertEquals("0-20 mA", panel.preset020.getText());
        panel.mode.setSelectedItem(Mode.RAW_HEX16);
        panel.value.setText("zz");
        panel.preset020.doClick();

        assertEquals("0 20 0 20 Medido 10", fields(panel));
        assertEquals("10", panel.current.getText());
        assertEquals("0", panel.bias.getText());
        assertEquals("20", panel.scale.getText());
        assertEquals("16383", panel.rawInt.getText());
        assertEquals("0x3fff", panel.rawHex.getText());
        assertEquals("10 mA | 50.0% range | 50.0% raw", panel.status.getText());
    }

    @Test
    void preset4to20RestoresTheDefaultExample() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        assertEquals("4-20 mA", panel.preset420.getText());
        panel.preset020.doClick();
        panel.preset420.doClick();

        assertEquals("4 20 0 10 Medido 5", fields(panel));
        assertEquals("0x4ccc", panel.rawHex.getText());
        assertEquals("12 mA | 50.0% range | 60.0% raw", panel.status.getText());
    }
}
