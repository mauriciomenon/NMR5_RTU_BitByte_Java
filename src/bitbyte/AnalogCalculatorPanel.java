package bitbyte;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import operacoes.AnalogCalculator;
import operacoes.AnalogCalculator.Mode;
import operacoes.AnalogCalculator.Result;
import operacoes.AnalogCalculator.Transducer;

/**
 * Analog calculator window (Ferramentas > Calculadora analogica), laid out like the original spreadsheet:
 * transducer, range type, engineering range <-> BIAS/SCALE, one point (Medido, mA, INT16, HEX16) and the 5-point
 * table. Editing any field recalculates the others and never clears what was typed.
 */
public class AnalogCalculatorPanel extends JPanel {

    public static final String TITLE = "Calculadora analogica";
    static final String UNIPOLAR = "Unipolar";
    static final String BIPOLAR = "Bipolar";
    static final String[] TABLE_COLUMNS = {"Eng (UTR)", "mA", "INT16", "HEX16", "Eng (SCADA)"};

    final JComboBox<Transducer> transducer = new JComboBox<>(Transducer.values());
    final JComboBox<String> span = new JComboBox<>(new String[] {UNIPOLAR, BIPOLAR});
    final JTextField rangeInf = new JTextField(10);
    final JTextField rangeSup = new JTextField(10);
    final JTextField bias = new JTextField(10);
    final JTextField scale = new JTextField(10);
    final JTextField measured = new JTextField(10);
    final JTextField current = new JTextField(10);
    final JTextField rawInt = new JTextField(10);
    final JTextField rawHex = new JTextField(10);
    final DefaultTableModel tableModel = new DefaultTableModel(TABLE_COLUMNS, 5) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    final JTable table = new JTable(tableModel);
    final JButton chart = new JButton("Grafico");
    final JLabel status = new JLabel(" ");
    final AnalogChartPanel chartPanel = new AnalogChartPanel();
    private JFrame chartFrame;
    private boolean warning;
    // Set while the code writes the fields, so only the user's typing counts as an edit.
    private boolean updating;
    // The range comes from BIAS/SCALE (inverse path) when they were edited last.
    private boolean fromBiasScale;
    private Mode pointSource = Mode.MEASURED;

    public AnalogCalculatorPanel() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel config = grid();
        addRow(config, "Transdutor", transducer);
        addRow(config, "Faixa", span);
        addRow(config, "Range inf (eng)", rangeInf);
        addRow(config, "Range sup (eng)", rangeSup);
        addRow(config, "BIAS", bias);
        addRow(config, "SCALE", scale);
        JPanel point = grid();
        addRow(point, "Medido (eng)", measured);
        addRow(point, "mA", current);
        addRow(point, "INT16", rawInt);
        addRow(point, "HEX16", rawHex);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 4));
        table.setName("analogTable");
        tablePanel.add(table.getTableHeader(), BorderLayout.NORTH);
        tablePanel.add(table, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(chart);
        tablePanel.add(buttons, BorderLayout.SOUTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(titled("Transdutor e faixa", config));
        body.add(Box.createVerticalStrut(10));
        body.add(titled("Ponto", point));
        body.add(Box.createVerticalStrut(10));
        body.add(titled("Tabela de 5 pontos (como a planilha)", tablePanel));
        add(body, BorderLayout.CENTER);
        JLabel hint = new JLabel("Qualquer campo recalcula os outros; BIAS/SCALE -> faixa usa o transdutor escolhido.");
        hint.setFont(hint.getFont().deriveFont(hint.getFont().getSize2D() - 1));
        status.setName("analogStatus");
        JPanel bottom = new JPanel(new GridLayout(0, 1));
        bottom.add(hint);
        bottom.add(status);
        add(bottom, BorderLayout.SOUTH);

        watch(rangeInf, () -> fromBiasScale = false);
        watch(rangeSup, () -> fromBiasScale = false);
        watch(bias, () -> fromBiasScale = true);
        watch(scale, () -> fromBiasScale = true);
        watch(measured, () -> pointSource = Mode.MEASURED);
        watch(current, () -> pointSource = Mode.CURRENT_MA);
        watch(rawInt, () -> pointSource = Mode.RAW_INT16);
        watch(rawHex, () -> pointSource = Mode.RAW_HEX16);
        // Bipolar (-20..+20 mA) exists only for 0-20 mA: choosing one side adjusts the other (a disabled combo
        // would be unreadable in the dark themes).
        transducer.addActionListener(evt -> {
            if (bipolar() && transducer.getSelectedItem() != Transducer.MA_0_20) {
                span.setSelectedItem(UNIPOLAR);
            } else {
                recalculate();
            }
        });
        span.addActionListener(evt -> {
            if (bipolar() && transducer.getSelectedItem() != Transducer.MA_0_20) {
                transducer.setSelectedItem(Transducer.MA_0_20);
            } else {
                recalculate();
            }
        });
        chart.addActionListener(evt -> showChart());
        reset();
    }

    private static JPanel grid() {
        return new JPanel(new GridLayout(0, 2, 8, 4));
    }

    // A bold label, not a TitledBorder: creating a TitledBorder freezes Nimbus defaults, and the next theme
    // switch would leave selected table rows unreadable (ThemesTest).
    private static JPanel titled(String title, JPanel content) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(java.awt.Font.BOLD));
        box.add(label, BorderLayout.NORTH);
        box.add(content, BorderLayout.CENTER);
        return box;
    }

    private static void addRow(JPanel grid, String text, java.awt.Component field) {
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        grid.add(label);
        grid.add(field);
    }

    private void watch(JTextField field, Runnable markSource) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                edited();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                edited();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                edited();
            }

            private void edited() {
                if (!updating) {
                    markSource.run();
                    recalculate();
                }
            }
        });
    }

    private JTextField pointField(Mode mode) {
        return switch (mode) {
            case MEASURED -> measured;
            case CURRENT_MA -> current;
            case RAW_INT16 -> rawInt;
            case RAW_HEX16 -> rawHex;
        };
    }

    boolean bipolar() {
        return BIPOLAR.equals(span.getSelectedItem());
    }

    /** Fills the fields the way a user would (transducer, range type, range, measured value) and calculates. */
    void setValues(Transducer type, String rangeType, String low, String high, String measuredValue) {
        updating = true;
        try {
            span.setSelectedItem(rangeType);
            transducer.setSelectedItem(type);
            rangeInf.setText(low);
            rangeSup.setText(high);
            measured.setText(measuredValue);
        } finally {
            updating = false;
        }
        fromBiasScale = false;
        pointSource = Mode.MEASURED;
        recalculate();
    }

    /** Recalculates every field but the ones the result comes from; on invalid input only the status changes. */
    void recalculate() {
        if (updating) {
            return;
        }
        Transducer type = (Transducer) transducer.getSelectedItem();
        boolean bipolar = bipolar();
        Result result;
        Result[] points;
        double[] range;
        try {
            range = fromBiasScale
                ? AnalogCalculator.rangeFromBiasScale(type, bipolar, bias.getText(), scale.getText())
                : new double[] {AnalogCalculator.parseField(rangeInf.getText(), "Range inf"),
                    AnalogCalculator.parseField(rangeSup.getText(), "Range sup")};
            result = AnalogCalculator.calculate(type, bipolar, range[0], range[1], pointField(pointSource).getText(),
                pointSource);
            points = AnalogCalculator.points(type, bipolar, range[0], range[1]);
        } catch (IllegalArgumentException invalid) {
            setStatus(invalid.getMessage(), true);
            return;
        }

        updating = true;
        try {
            if (fromBiasScale) {
                rangeInf.setText(significant(range[0], 6));
                rangeSup.setText(significant(range[1], 6));
            } else {
                bias.setText(significant(result.bias, 6));
                scale.setText(significant(result.scale, 6));
            }
            for (Mode mode : Mode.values()) {
                if (mode != pointSource) {
                    pointField(mode).setText(text(result, mode));
                }
            }
        } finally {
            updating = false;
        }
        for (int row = 0; row < points.length; row++) {
            Result p = points[row];
            Object[] cells = {significant(p.measured, 6), significant(p.currentMa, 6), String.valueOf(p.rawInt16),
                p.rawHex16, significant(p.scadaEng, 6)};
            for (int column = 0; column < cells.length; column++) {
                tableModel.setValueAt(cells[column], row, column);
            }
        }
        chartPanel.setData(points, result, type + " " + (bipolar ? BIPOLAR : UNIPOLAR));
        String text = String.format(Locale.ROOT, "%s mA | %.1f%% range | %.1f%% raw",
            significant(result.currentMa, 4), result.rangePercent, result.rawPercent);
        setStatus(result.outOfScale ? "FORA ESCALA | " + text : text, result.outOfScale);
    }

    private static String text(Result result, Mode mode) {
        // Outside int16 there is no valid raw count to show.
        boolean noRaw = "--".equals(result.rawHex16);
        return switch (mode) {
            case MEASURED -> significant(result.measured, 6);
            case CURRENT_MA -> significant(result.currentMa, 6);
            case RAW_INT16 -> noRaw ? "--" : String.valueOf(result.rawInt16);
            case RAW_HEX16 -> result.rawHex16;
        };
    }

    private void showChart() {
        if (chartFrame == null || !chartFrame.isDisplayable()) {
            chartFrame = new JFrame("Grafico - " + TITLE);
            chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            chartFrame.setContentPane(chartPanel);
            chartFrame.pack();
            chartFrame.setLocationRelativeTo(this);
        }
        chartFrame.setVisible(true);
        chartFrame.toFront();
    }

    /** Limpar filtros/calculos: back to the values the window opens with. */
    void reset() {
        setValues(Transducer.MA_4_20, UNIPOLAR, "0", "10", "5");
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
