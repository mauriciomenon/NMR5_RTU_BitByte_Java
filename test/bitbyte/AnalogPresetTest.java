package bitbyte;

import operacoes.AnalogCalculator.Transducer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Transducer choice (replaces the 0-20 / 4-20 preset buttons): same labels as the spreadsheet and the other apps. */
public class AnalogPresetTest {

    @Test
    void transducerChoiceKeepsTheTypedRangeAndRecalculates() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        assertEquals("[0-20 mA, 4-20 mA]", java.util.Arrays.toString(Transducer.values()));
        assertEquals("[Unipolar, Bipolar]", "[" + panel.span.getItemAt(0) + ", " + panel.span.getItemAt(1) + "]");

        panel.rangeSup.setText("80");
        panel.transducer.setSelectedItem(Transducer.MA_0_20);
        assertEquals("0 80", panel.rangeInf.getText() + " " + panel.rangeSup.getText());
        assertEquals("0 80", panel.bias.getText() + " " + panel.scale.getText());
        assertEquals("5 1.25 2047 0x07ff", String.join(" ", panel.measured.getText(), panel.current.getText(),
            panel.rawInt.getText(), panel.rawHex.getText()));

        panel.transducer.setSelectedItem(Transducer.MA_4_20);
        assertEquals("-20 80", panel.bias.getText() + " " + panel.scale.getText());
        assertEquals("5 5 8191", String.join(" ", panel.measured.getText(), panel.current.getText(), panel.rawInt.getText()));
    }

    @Test
    void setValuesLikeTheTestFlag() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.setValues(Transducer.MA_4_20, AnalogCalculatorPanel.UNIPOLAR, "0", "100", "50");
        assertEquals("-25 100", panel.bias.getText() + " " + panel.scale.getText());
        assertEquals("50 12 19660 0x4ccc", String.join(" ", panel.measured.getText(), panel.current.getText(),
            panel.rawInt.getText(), panel.rawHex.getText()));
        assertEquals("12 mA | 50.0% range | 60.0% raw", panel.status.getText());
    }
}
