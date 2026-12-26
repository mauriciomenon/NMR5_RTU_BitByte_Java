package nmr5.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.util.Arrays;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import nmr5.Analog;
import nmr5.Analog.Field;
import nmr5.Analog.Polarity;
import nmr5.Analog.Transducer;
import nmr5.Theme;

/** Pontos Analogicos (Rust render_analog): options, Escala and Valor fields, status, small chart, table and legend. */
final class AnalogTab extends JPanel {

    /** Legend under the calculator table, two entries two tabs apart. */
    static final List<String> ANALOG_NOTE = List.of("Legenda: Valor de ENG \u2192 Valor de Engenharia",
        "SCADA: SCADA (INT16 \u2192 ENG)");

    /** Height of a field label. */
    private static final int LABEL_H = 22;
    /** The 8 fields equally wide: Ui.FIELD_W, or the longest label where the system font is wider (Linux). */
    private final int fieldW;
    private final Main main;
    Analog.Calc calc = new Analog.Calc();
    /** One per field, in Field order (field.ordinal()). */
    private final JTextField[] fields = new JTextField[Field.values().length];
    private final JToggleButton[] transducers = new JToggleButton[Transducer.values().length];
    private final JToggleButton[] polarities = new JToggleButton[Polarity.values().length];
    private final JLabel status;
    private final Chart.Small chart;
    final DataTable table;
    /** True while the fields show computed texts (their listeners then do not edit the calculator). */
    private boolean syncing;

    AnalogTab(Main main) {
        this.main = main;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(Ui.pad(Ui.TAB_GAP, 0, 0, 0));
        fieldW = Arrays.stream(Field.values()).mapToInt(f -> Ui.textWidth(this, f.label(), Ui.FONT_PX, Font.PLAIN))
            .reduce(Ui.FIELD_W, Math::max);
        // Options row, the Grafico button at its right edge (aligned with the table below).
        for (Transducer t : Transducer.values()) {
            transducers[t.ordinal()] = option(t.label(), () -> calc.setTransducer(t));
        }
        for (Polarity p : Polarity.values()) {
            polarities[p.ordinal()] = option(p.label(), () -> calc.setPolarity(p));
        }
        JButton chartButton = Ui.button("Gr\u00e1fico", false);
        chartButton.addActionListener(e -> main.openChart());
        JPanel options = Ui.box(BoxLayout.X_AXIS, Ui.text("Transdutor", Ui.FONT_PX, Font.PLAIN, null),
            Ui.gap(8, BoxLayout.X_AXIS), transducers[Transducer.MA_0_20.ordinal()], Ui.gap(8, BoxLayout.X_AXIS),
            transducers[Transducer.MA_4_20.ordinal()], Ui.gap(24, BoxLayout.X_AXIS),
            Ui.text("Faixa", Ui.FONT_PX, Font.PLAIN, null), Ui.gap(8, BoxLayout.X_AXIS),
            polarities[Polarity.UNIPOLAR.ordinal()], Ui.gap(8, BoxLayout.X_AXIS), polarities[Polarity.BIPOLAR.ordinal()],
            Box.createHorizontalGlue(), chartButton);
        Ui.fixHeight(options, Ui.CONTROL_H);
        add(options);
        add(Ui.gap(24, BoxLayout.Y_AXIS));
        // Escala and Valor closer to each other (16 px) than to the blocks around them (24 px).
        status = Ui.text(" ", Ui.FONT_PX, Font.PLAIN,
            p -> calc.status.equals(Analog.Status.IN_SCALE) ? p.ok() : p.bad());
        JPanel left = Ui.box(BoxLayout.Y_AXIS,
            Ui.section("Escala (UTR \u2192 SCADA)"), Ui.gap(8, BoxLayout.Y_AXIS),
            fieldRow(Field.MIN, Field.MAX, Field.BIAS, Field.SCALE), Ui.gap(16, BoxLayout.Y_AXIS),
            Ui.section("Valor"), Ui.gap(8, BoxLayout.Y_AXIS),
            fieldRow(Field.ENG, Field.MA, Field.INT16, Field.HEX16), Ui.gap(8, BoxLayout.Y_AXIS), status);
        int leftW = 4 * fieldW + 3 * 12;
        Ui.fixSize(left, leftW, left.getPreferredSize().height);
        // Owner 19/11: a small chart beside the fields that follows the calculation, at the right edge.
        chart = new Chart.Small(main, leftW + 24);
        JPanel calcRow = new JPanel(new BorderLayout());
        calcRow.setOpaque(false);
        calcRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        calcRow.add(left, BorderLayout.WEST);
        calcRow.add(chart, BorderLayout.EAST);
        Ui.fixHeight(calcRow, left.getPreferredSize().height);
        add(calcRow);
        add(Ui.gap(24, BoxLayout.Y_AXIS));
        table = new DataTable(main, Main.Tab.ANALOG, false);
        add(Ui.section("Tabela"));
        add(Ui.gap(8, BoxLayout.Y_AXIS));
        add(table);
        add(Ui.gap(8, BoxLayout.Y_AXIS));
        add(Ui.legend(Ui.text(ANALOG_NOTE.get(0), Ui.NOTE_PX, Font.PLAIN, null), 2, ANALOG_NOTE.get(1)));
        add(Box.createVerticalGlue());
    }

    /** An option button of the calculator, filled while chosen; a click applies `set` and shows the result. */
    private JToggleButton option(String label, Runnable set) {
        JToggleButton b = Ui.segment(label);
        b.addActionListener(e -> {
            set.run();
            main.changed();
        });
        return b;
    }

    private JPanel fieldRow(Field... list) {
        JPanel row = Ui.box(BoxLayout.X_AXIS);
        for (int i = 0; i < list.length; i++) {
            if (i > 0) {
                row.add(Ui.gap(12, BoxLayout.X_AXIS));
            }
            row.add(labeled(list[i]));
        }
        return row;
    }

    /** Label over the field (muted; "Unidades de Engenharia" over the ENG ones); BIAS and SCALE are result boxes. */
    private JComponent labeled(Field f) {
        JLabel label = Ui.engTip(Ui.text(f.label(), Ui.FONT_PX, Font.PLAIN, Theme.Palette::muted), f.label());
        // 22 px: with the 23 px sections the column keeps the Rust heights (GPUI lines are 22.65 px) within 1 px.
        Ui.fixHeight(label, LABEL_H);
        JTextField field = Ui.field(f == Field.BIAS || f == Field.SCALE);
        field.setText(calc.text(f));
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
            }

            private void edited() {
                if (!syncing) {
                    calc.edit(f, field.getText());
                    main.changed();
                }
            }
        });
        fields[f.ordinal()] = field;
        JPanel box = Ui.box(BoxLayout.Y_AXIS, label, Ui.gap(4, BoxLayout.Y_AXIS), field);
        return Ui.fixSize(box, fieldW, LABEL_H + 4 + Ui.CONTROL_H);
    }

    /** Show the computed texts (the field being typed already holds its own), the options and the status. */
    void sync() {
        syncing = true;
        try {
            for (Field f : Field.values()) {
                JTextField field = fields[f.ordinal()];
                if (!field.getText().equals(calc.text(f))) {
                    field.setText(calc.text(f));
                    field.setCaretPosition(0);
                }
            }
        } finally {
            syncing = false;
        }
        for (Transducer t : Transducer.values()) {
            transducers[t.ordinal()].setSelected(calc.transducer == t);
        }
        for (Polarity p : Polarity.values()) {
            polarities[p.ordinal()].setSelected(calc.polarity == p);
        }
        status.setText(calc.status.text());
        chart.sync();
        table.refresh();
    }

    /** Arquivo > Limpar: the calculator back to its start. */
    void clear() {
        calc = new Analog.Calc();
    }

    /** `text` in field `f`, as if typed ("--eng X", the drag of the chart): fields, table and charts follow. */
    void type(Field f, String text) {
        calc.edit(f, text);
        main.changed();
    }
}
