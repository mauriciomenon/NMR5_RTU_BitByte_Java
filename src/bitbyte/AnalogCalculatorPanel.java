package bitbyte;

import java.awt.BorderLayout;

import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import operacoes.AnalogCalculator;
import operacoes.AnalogCalculator.Mode;
import operacoes.AnalogCalculator.Result;

/** Analog calculator window (Ferramentas > Calculadora analogica): raw count <-> engineering value. */
public class AnalogCalculatorPanel extends JPanel {

    public static final String TITLE = "Calculadora analogica";
    private static final String EMPTY = "--";

    final JTextField limInf = new JTextField("4", 10);
    final JTextField limSup = new JTextField("20", 10);
    final JTextField rangeInf = new JTextField("0", 10);
    final JTextField rangeSup = new JTextField("10", 10);
    final JComboBox<Mode> mode = new JComboBox<>(Mode.values());
    final JTextField value = new JTextField("5", 10);
    final JButton calculate = new JButton("Calcular");
    final JButton preset020 = new JButton("0-20 mA");
    final JButton preset420 = new JButton("4-20 mA");
    // Read-only fields and not labels: the results can be selected and copied.
    final JTextField measured = output();
    final JTextField current = output();
    final JTextField bias = output();
    final JTextField scale = output();
    final JTextField rawInt = output();
    final JTextField rawHex = output();
    final JLabel status = new JLabel(EMPTY);
    private boolean warning;

    public AnalogCalculatorPanel() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 4));
        addRow(grid, "Limite inferior (mA)", limInf);
        addRow(grid, "Limite superior (mA)", limSup);
        JPanel presets = new JPanel(new GridLayout(1, 2, 4, 0));
        presets.add(preset020);
        presets.add(preset420);
        addRow(grid, "Valores tipicos:", presets);
        preset020.addActionListener(evt -> applyPreset("0", "20", "0", "20", "10"));
        preset420.addActionListener(evt -> applyPreset("4", "20", "0", "10", "5"));
        addRow(grid, "Range inf", rangeInf);
        addRow(grid, "Range sup", rangeSup);
        addRow(grid, "Entrada", mode);
        addRow(grid, "Valor", value);
        grid.add(new JLabel());
        grid.add(calculate);
        addRow(grid, "Medido", measured);
        addRow(grid, "mA", current);
        addRow(grid, "BIAS", bias);
        addRow(grid, "SCALE", scale);
        addRow(grid, "INT16", rawInt);
        addRow(grid, "HEX16", rawHex);
        add(grid, BorderLayout.CENTER);
        status.setName("analogStatus");
        add(status, BorderLayout.SOUTH);

        calculate.addActionListener(evt -> calculate());
        // Enter in the value field calculates.
        value.addActionListener(evt -> calculate());
        calculate();
    }

    private static JTextField output() {
        JTextField field = new JTextField(EMPTY, 10);
        field.setEditable(false);
        return field;
    }

    private static void addRow(JPanel grid, String text, java.awt.Component field) {
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        grid.add(label);
        grid.add(field);
    }

    // Same values as the preset buttons of the Python and C++ apps.
    private void applyPreset(String low, String high, String rangeLow, String rangeHigh, String measuredValue) {
        limInf.setText(low);
        limSup.setText(high);
        rangeInf.setText(rangeLow);
        rangeSup.setText(rangeHigh);
        mode.setSelectedItem(Mode.MEASURED);
        value.setText(measuredValue);
        calculate();
    }

    void calculate() {
        Result result;
        try {
            result = AnalogCalculator.calculate(limInf.getText(), limSup.getText(), rangeInf.getText(),
                rangeSup.getText(), value.getText(), (Mode) mode.getSelectedItem());
        } catch (IllegalArgumentException invalid) {
            for (JTextField field : new JTextField[] {measured, current, bias, scale, rawInt, rawHex}) {
                field.setText(EMPTY);
            }
            setStatus(invalid.getMessage(), true);
            return;
        }

        measured.setText(significant(result.measured, 6));
        current.setText(significant(result.currentMa, 6));
        bias.setText(significant(result.bias, 6));
        scale.setText(significant(result.scale, 6));
        // Outside int16 there is no valid raw count to show.
        rawInt.setText(EMPTY.equals(result.rawHex16) ? EMPTY : String.valueOf(result.rawInt16));
        rawHex.setText(result.rawHex16);
        String text = String.format(Locale.ROOT, "%s mA | %.1f%% range | %.1f%% raw",
            significant(result.currentMa, 4), result.rangePercent, result.rawPercent);
        setStatus(result.outOfScale ? "FORA ESCALA | " + text : text, result.outOfScale);
    }

    /** Limpar filtros/calculos: back to the values the window opens with. */
    void reset() {
        mode.setSelectedIndex(0);
        applyPreset("4", "20", "0", "10", "5");
    }

    private void setStatus(String text, boolean warning) {
        this.warning = warning;
        status.setText(text);
        status.setForeground(warning ? Themes.warning() : new JLabel().getForeground());
    }

    // A theme change keeps a shown warning in the warning colour of the new theme.
    @Override
    public void updateUI() {
        super.updateUI();
        if (status != null) {
            setStatus(status.getText(), warning);
        }
    }

    // Like "%.6g" in the Python app, without the trailing zeros Java's %g keeps ("12.0000").
    static String significant(double number, int digits) {
        if (number == 0) {
            return "0";
        }
        BigDecimal rounded = new BigDecimal(number).round(new MathContext(digits)).stripTrailingZeros();
        double size = Math.abs(number);
        return size >= 1e-4 && size < 1e15 ? rounded.toPlainString() : rounded.toString();
    }
}
