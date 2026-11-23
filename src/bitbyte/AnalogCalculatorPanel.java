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
import operacoes.NumberInput;

/**
 * Analog calculator window (Ferramentas > Calculadora analogica), laid out like the original spreadsheet:
 * transducer, range type, current limits, engineering range, BIAS/SCALE, one point (Medido, mA, INT16, HEX16) and
 * the 5-point table. One edit recalculates the other fields; the edited field and the group the user typed
 * (limits, range or BIAS/SCALE) are never rewritten, and an error rewrites nothing. Same form rule as the Web app
 * (logic.js updateAnalogForm).
 */
public class AnalogCalculatorPanel extends JPanel {

    public static final String TITLE = "Calculadora analogica";
    static final String UNIPOLAR = "Unipolar";
    static final String BIPOLAR = "Bipolar";
    static final String[] TABLE_COLUMNS = {"ENG", "mA", "INT16", "HEX16", "SCADA"};
    static final String ENG_TIP = "Unidades de Engenharia";

    final JComboBox<Transducer> transducer = new JComboBox<>(Transducer.values());
    final JComboBox<String> span = new JComboBox<>(new String[] {UNIPOLAR, BIPOLAR});
    final JTextField limInf = new JTextField(10);
    final JTextField limSup = new JTextField(10);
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
    final JTable table = new JTable(tableModel) {
        // The ENG column header explains the abbreviation.
        @Override
        protected javax.swing.table.JTableHeader createDefaultTableHeader() {
            javax.swing.table.JTableHeader header = new javax.swing.table.JTableHeader(columnModel) {
                @Override
                public String getToolTipText(java.awt.event.MouseEvent event) {
                    return columnAtPoint(event.getPoint()) == 0 ? ENG_TIP : null;
                }
            };
            javax.swing.ToolTipManager.sharedInstance().registerComponent(header);
            return header;
        }
    };
    final JButton chart = new JButton("Grafico");
    final JLabel status = new JLabel(" ");
    final AnalogChartPanel chartPanel = new AnalogChartPanel();
    private JFrame chartFrame;
    private boolean warning;
    // Set while the code writes fields or combos, so only the user's edits trigger a recalculation.
    private boolean updating;
    // The value field that drives the result: the one edited last.
    private Mode pointSource = Mode.MEASURED;

    public AnalogCalculatorPanel() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel config = grid();
        addRow(config, "Transdutor", transducer);
        addRow(config, "Faixa", span);
        addRow(config, "Limite inferior (mA)", limInf);
        addRow(config, "Limite superior (mA)", limSup);
        addRow(config, "Range inf (ENG)", rangeInf);
        addRow(config, "Range sup (ENG)", rangeSup);
        addRow(config, "BIAS", bias);
        addRow(config, "SCALE", scale);
        JPanel point = grid();
        addRow(point, "Medido (ENG)", measured);
        addRow(point, "mA", current);
        addRow(point, "INT16", rawInt);
        addRow(point, "HEX16", rawHex);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 4));
        table.setName("analogTable");
        // Numbers to the right, HEX16 centered (owner rule 2026-11-18).
        rtu_location.TablePanelSupport.align(table, javax.swing.SwingConstants.RIGHT, javax.swing.SwingConstants.RIGHT,
            javax.swing.SwingConstants.RIGHT, javax.swing.SwingConstants.CENTER, javax.swing.SwingConstants.RIGHT);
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
        status.setName("analogStatus");
        add(status, BorderLayout.SOUTH);

        for (JTextField field : new JTextField[] {limInf, limSup, rangeInf, rangeSup, bias, scale, measured, current,
                rawInt, rawHex}) {
            watch(field);
        }
        transducer.addActionListener(evt -> edited(transducer));
        span.addActionListener(evt -> edited(span));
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
        if (text.contains("ENG")) {
            label.setToolTipText(ENG_TIP);
        }
        grid.add(label);
        grid.add(field);
    }

    private void watch(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                edited(field);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                edited(field);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                edited(field);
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

    private void edited(Object source) {
        if (updating) {
            return;
        }
        updating = true;
        try {
            recalculate(source);
        } finally {
            updating = false;
        }
    }

    // Writes a field unless it is the one the user is editing (its text stays as typed).
    private static void put(JTextField field, Object source, String text) {
        if (field != source && !field.getText().equals(text)) {
            field.setText(text);
        }
    }

    /** One edit (source: a field, a combo, or null for "recalculate all") recalculates the other fields. */
    private void recalculate(Object source) {
        if (source == transducer && bipolar() && transducer.getSelectedItem() == Transducer.MA_4_20) {
            span.setSelectedItem(UNIPOLAR);
        }
        if (source == span && bipolar()) {
            transducer.setSelectedItem(Transducer.MA_0_20);
        }
        boolean bipolar = bipolar();
        if (source == transducer || source == span) {
            String[] limits = ((Transducer) transducer.getSelectedItem()).limits(bipolar);
            if (limits != null) {
                put(limInf, source, limits[0]);
                put(limSup, source, limits[1]);
            }
        }
        if (source == limInf || source == limSup) {
            transducer.setSelectedItem(Transducer.of(limInf.getText(), limSup.getText(), bipolar));
        }
        for (Mode mode : Mode.values()) {
            if (pointField(mode) == source) {
                pointSource = mode;
            }
        }
        boolean fromBiasScale = source == bias || source == scale;
        Result result;
        Result[] points;
        try {
            if (fromBiasScale) {
                double[] range = AnalogCalculator.rangeFromBiasScale((Transducer) transducer.getSelectedItem(), bipolar,
                    bias.getText(), scale.getText());
                put(rangeInf, source, significant(range[0], 10));
                put(rangeSup, source, significant(range[1], 10));
            }
            result = AnalogCalculator.calculate(limInf.getText(), limSup.getText(), rangeInf.getText(),
                rangeSup.getText(), pointField(pointSource).getText(), pointSource, bipolar);
            // The fields parsed above, so they are valid numbers here.
            points = AnalogCalculator.points(NumberInput.parseDecimal(limInf.getText()),
                NumberInput.parseDecimal(limSup.getText()), NumberInput.parseDecimal(rangeInf.getText()),
                NumberInput.parseDecimal(rangeSup.getText()), bipolar);
        } catch (IllegalArgumentException invalid) {
            setStatus(invalid.getMessage(), true);
            return;
        }

        if (!fromBiasScale) {
            put(bias, source, significant(result.bias, 6));
            put(scale, source, significant(result.scale, 6));
        }
        for (Mode mode : Mode.values()) {
            if (mode != pointSource) {
                put(pointField(mode), source, text(result, mode));
            }
        }
        for (int row = 0; row < points.length; row++) {
            Result p = points[row];
            Object[] cells = {significant(p.measured, 6), significant(p.currentMa, 6), String.valueOf(p.rawInt16),
                p.rawHex16, significant(p.scadaEng, 6)};
            for (int column = 0; column < cells.length; column++) {
                tableModel.setValueAt(cells[column], row, column);
            }
        }
        // Columns as wide as their values (a SCADA value like -0.00152593 was cut with "...").
        rtu_location.ColumnAutoSizer.sizeColumnsToFit(table);
        chartPanel.setData(points, result, transducer.getSelectedItem() + " " + (bipolar ? BIPOLAR : UNIPOLAR));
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

    /** Fills the fields the way a user would (transducer, range type, range, measured value) and calculates. */
    void setValues(Transducer type, String rangeType, String low, String high, String measuredValue) {
        updating = true;
        try {
            span.setSelectedItem(rangeType);
            transducer.setSelectedItem(bipolar() ? Transducer.MA_0_20 : type);
            String[] limits = ((Transducer) transducer.getSelectedItem()).limits(bipolar());
            if (limits != null) {
                limInf.setText(limits[0]);
                limSup.setText(limits[1]);
            }
            rangeInf.setText(low);
            rangeSup.setText(high);
            measured.setText(measuredValue);
            pointSource = Mode.MEASURED;
            recalculate(null);
        } finally {
            updating = false;
        }
    }

    private void showChart() {
        if (chartFrame == null || !chartFrame.isDisplayable()) {
            chartFrame = new JFrame("Grafico - " + TITLE);
            chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            chartFrame.setIconImages(MyJFrame.ICONS);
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
