package nmr5.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.LayoutManager;
import java.util.OptionalLong;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import nmr5.Bitbyte;
import nmr5.Theme;

/**
 * Pontos Digitais (Rust render_bitbyte): the two converter lines, the ranges table (13 px) with its legend halfway
 * down, the reference at the bottom; the tab stops growing at MAX_TAB_H.
 */
final class DigitalTab extends JPanel {

    /** One direction of the converter: typed number, read-only result and the message of the last conversion. */
    private final JTextField[] inputs = new JTextField[2];
    private final JTextField[] outputs = new JTextField[2];
    private final JTextArea[] messages = new JTextArea[2];
    final DataTable table;

    DigitalTab(Main main) {
        setOpaque(false);
        setBorder(Ui.pad(Ui.TAB_GAP, 0, 0, 0));
        JPanel column = Ui.box(BoxLayout.Y_AXIS);
        column.add(Ui.section(Bitbyte.TITLE));
        for (int i = 0; i < 2; i++) {
            column.add(Ui.gap(8, BoxLayout.Y_AXIS));
            column.add(converterLine(i));
        }
        // Owner 19/11: the ranges sit halfway between the converter and the reference, which is at the bottom.
        column.add(new Spring());
        column.add(Ui.section(Bitbyte.RANGE_TITLE));
        column.add(Ui.gap(8, BoxLayout.Y_AXIS));
        table = new DataTable(main, Main.Tab.BITBYTE, false);
        column.add(table);
        column.add(Ui.gap(8, BoxLayout.Y_AXIS));
        // Owner 20/11: legend in the note size, about 5 tabs between its two parts.
        column.add(Ui.legend(MathText.line(Bitbyte.RANGE_NOTE.get(0), Ui.NOTE_PX), 5, Bitbyte.RANGE_NOTE.get(1)));
        column.add(new Spring());
        column.add(Ui.section(Bitbyte.REFERENCE_TITLE));
        column.add(Ui.gap(8, BoxLayout.Y_AXIS));
        column.add(Ui.noteLine(Bitbyte.SCOPE_LINE, Bitbyte.EXCEPTIONS, null));
        setLayout(new MaxHeight(Ui.MAX_TAB_H + Ui.TAB_GAP));
        add(column);
    }

    /** Space between blocks that takes an equal part of the height left (Rust flex_1 with gap_2 on both sides). */
    private static final class Spring extends JComponent {
        Spring() {
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMinimumSize(new Dimension(0, 16));
            setPreferredSize(new Dimension(0, 16));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        }
    }

    /** The only child fills the width and at most `max` px of the height. */
    private record MaxHeight(int max) implements LayoutManager {
        @Override
        public void layoutContainer(Container parent) {
            java.awt.Insets in = parent.getInsets();
            parent.getComponent(0).setBounds(in.left, in.top, parent.getWidth() - in.left - in.right,
                Math.min(parent.getHeight(), max) - in.top - in.bottom);
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            java.awt.Insets in = parent.getInsets();
            return new Dimension(0, parent.getComponent(0).getPreferredSize().height + in.top + in.bottom);
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return new Dimension(0, 0);
        }

        @Override
        public void addLayoutComponent(String name, Component comp) {
        }

        @Override
        public void removeLayoutComponent(Component comp) {
        }
    }

    private JComponent converterLine(int i) {
        Bitbyte.Direction direction = Bitbyte.DIRECTIONS.get(i);
        JLabel label = new JLabel(direction.label());
        label.setFont(Ui.semibold(Ui.FONT_PX));
        Ui.fixSize(label, Ui.LABEL_W, Ui.LINE_14);
        inputs[i] = Ui.fixSize(Ui.field(false), Ui.RESULT_W, Ui.CONTROL_H);
        // Enter in the field converts, as the button.
        inputs[i].addActionListener(e -> convert(i));
        JButton convert = Ui.button(Bitbyte.CONVERT, true);
        convert.addActionListener(e -> convert(i));
        outputs[i] = Ui.fixSize(Ui.field(true), Ui.RESULT_W, Ui.CONTROL_H);
        outputs[i].setEditable(false);
        outputs[i].setFont(Ui.font(Ui.FONT_PX, Font.BOLD));
        // Owner 20/11: the message sits right of the result, after a comfortable gap, in a box of fixed height (two
        // lines of note text), so a message coming or going never moves the rest of the tab.
        JTextArea message = new JTextArea() {
            @Override
            public java.awt.Color getForeground() {
                return Ui.role(Theme.Palette::error);
            }
        };
        message.setFont(Ui.font(Ui.NOTE_PX, Font.PLAIN));
        message.setEditable(false);
        message.setFocusable(false);
        message.setOpaque(false);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setBorder(Ui.pad((30 - 15) / 2, 0, 0, 0));
        message.setMinimumSize(new Dimension(120, 30));
        message.setPreferredSize(new Dimension(120, 30));
        message.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        messages[i] = message;
        JPanel line = Ui.box(BoxLayout.X_AXIS, label, Ui.gap(12, BoxLayout.X_AXIS), inputs[i],
            Ui.gap(12, BoxLayout.X_AXIS), convert, Ui.gap(12, BoxLayout.X_AXIS), outputs[i],
            Ui.gap(24, BoxLayout.X_AXIS), message);
        // The message takes what the fields leave of the line (wrapping inside it, never widening the tab).
        message.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return Ui.fixHeight(line, Ui.CONTROL_H);
    }

    /** Converter button of direction `i` (Bitbyte.DIRECTIONS); Enter in its field does the same. */
    void convert(int i) {
        OptionalLong value = Bitbyte.DIRECTIONS.get(i).convert().apply(inputs[i].getText());
        outputs[i].setText(value.isPresent() ? Long.toString(value.getAsLong()) : Bitbyte.NO_VALUE);
        messages[i].setText(value.isPresent() ? "" : Bitbyte.INVALID_INPUT);
    }

    /** "--bitbyt N" / "--pntno N": fill the field of direction `i` and convert. */
    void convertText(int i, String text) {
        inputs[i].setText(text);
        convert(i);
    }

    void clear() {
        for (int i = 0; i < 2; i++) {
            inputs[i].setText("");
            outputs[i].setText("");
            messages[i].setText("");
        }
    }

    void refresh() {
        table.refresh();
    }
}
