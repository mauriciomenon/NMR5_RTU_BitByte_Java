package bitbyte;

import operacoes.AnalogCalculator.Transducer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Transducer choice (replaces the 0-20 / 4-20 mA preset buttons): fills the current limits, keeps the range. */
public class AnalogPresetTest {

    private static String limitsAndBiasScale(AnalogCalculatorPanel panel) {
        return String.join(" ", panel.limInf.getText(), panel.limSup.getText(), panel.rangeInf.getText(),
            panel.rangeSup.getText(), panel.bias.getText(), panel.scale.getText());
    }

    @Test
    void transducerChoiceFillsTheLimitsAndKeepsTheRange() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        assertEquals("[Unipolar, Bipolar]", "[" + panel.span.getItemAt(0) + ", " + panel.span.getItemAt(1) + "]");
        panel.rangeSup.setText("80");

        panel.transducer.setSelectedItem(Transducer.MA_0_20);
        assertEquals("0 20 0 80 0 80", limitsAndBiasScale(panel));
        assertEquals("5 1.25 2047 0x07ff", String.join(" ", panel.measured.getText(), panel.current.getText(),
            panel.rawInt.getText(), panel.rawHex.getText()));

        panel.transducer.setSelectedItem(Transducer.MA_4_20);
        assertEquals("4 20 0 80 -20 80", limitsAndBiasScale(panel));
        assertEquals("5 5 8191", String.join(" ", panel.measured.getText(), panel.current.getText(), panel.rawInt.getText()));

        // "outro" keeps the typed limits.
        panel.transducer.setSelectedItem(Transducer.OTHER);
        assertEquals("4 20 0 80 -20 80", limitsAndBiasScale(panel));
    }

    @Test
    void setValuesLikeTheTestFlag() {
        AnalogCalculatorPanel panel = new AnalogCalculatorPanel();
        panel.setValues(Transducer.MA_4_20, AnalogCalculatorPanel.UNIPOLAR, "0", "100", "50");
        assertEquals("4 20 0 100 -25 100", limitsAndBiasScale(panel));
        assertEquals("50 12 19660 0x4ccc", String.join(" ", panel.measured.getText(), panel.current.getText(),
            panel.rawInt.getText(), panel.rawHex.getText()));
        assertEquals("12 mA | 50.0% range | 60.0% raw", panel.status.getText());

        panel.setValues(Transducer.MA_4_20, AnalogCalculatorPanel.BIPOLAR, "-100", "100", "-50");
        assertEquals("0-20 mA", String.valueOf(panel.transducer.getSelectedItem()));
        assertEquals("-20 20 -100 100 0 100", limitsAndBiasScale(panel));
        assertEquals("-16384", panel.rawInt.getText());
    }
}
