package bitbyte;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ToolTipManager;
import javax.swing.table.DefaultTableModel;
import rtu_location.ColumnAutoSizer;
import utils.MeuListener;

/**
 * Digital converter of the main window: one field, BITBYT -> PNTNO (Enter) and PNTNO -> BITBYT, the result, the
 * message, the scope note with its "?" and the table of accepted ranges. Texts as in the Web app 0.3.0.
 */
public class ConverterPanel extends JPanel {

    static final String TAB = "Conversor BITBYT/PNTNO";
    static final String TITLE = "Conversao de Pontos SCADA";
    static final String SCOPE_NOTE = "Regra do SDRM Secao 21, valida para as UTRs padrao.";
    static final String SCOPE_TIP = "Nao vale para SEMD1, SEMD3, SEMD4, CAG60, UTRCLP e UTRs pseudo (CCR*, UTRRTC*,"
        + " UTRDTS*, UTRCMD, UTRDUP, UTRIDB, UTRIBCAL, AGC*, STAUTR). CD01, ECCANDE, 765kV-P e 765kV-A: 4WAY com"
        + " PNTNO = 4096 + 2 x (BITBYT - 25000).";
    static final String FIELD = "BITBYT (endereco IEC) ou PNTNO (ponto NM)";
    static final String TO_PNTNO = "BITBYT \u2192 PNTNO";
    static final String TO_PNTNO_TIP = "Numero digitado = BITBYT (endereco IEC). Atalho: Enter";
    static final String TO_BITBYT = "PNTNO \u2192 BITBYT";
    static final String TO_BITBYT_TIP = "Numero digitado = PNTNO (ponto NM)";
    static final String RANGES_TITLE = "Faixas aceitas pelo conversor";
    static final String[] RANGE_COLUMNS = {"Tipo", "BITBYT (endereco IEC)", "PNTNO (ponto NM)", "Regra"};
    static final String[][] POINT_RANGES = {
        {"Analogico", "0-2047", "0-2047", "PNTNO = BITBYT (so BITBYT \u2192 PNTNO)"},
        {"2WAY sem timestamp", "10000-11023", "0-2046", "PNTNO = (BITBYT - 10000) x 2"},
        {"2WAY com timestamp", "15000-16023", "2048-4094", "PNTNO = (BITBYT - 15000) x 2 + 2048"},
        {"4WAY sem timestamp", "20000-20255", "4096-4599", "d = BITBYT - 20000; PNTNO = int(d/8) x 16 + d mod 8 + 4096"},
        {"4WAY com timestamp", "25000-25255", "4608-5111", "d = BITBYT - 25000; PNTNO = int(d/8) x 16 + d mod 8 + 4608"},
        {"LACH sem timestamp", "33000-33255", "5120-5623", "d = BITBYT - 33000; PNTNO = int(d/8) x 16 + d mod 8 + 5120"},
        {"LACH com timestamp", "36000-36255", "5632-6135", "d = BITBYT - 36000; PNTNO = int(d/8) x 16 + d mod 8 + 5632"},
        {"Pseudo ponto", "-", "7000-8192", "PNTNO \u2192 BITBYT da 0"}};
    static final String RANGES_NOTE = "Com/sem timestamp: nome do bloco no SDRM (o SOETYP do ponto esta no banco).";
    // Same font as the section headings of the main window (NetBeans form).
    private static final Font HEADING = new Font("Tahoma", Font.BOLD, 12);

    final JTextField input = new JTextField(12);
    final JButton toPntno = new JButton(TO_PNTNO);
    final JButton toBitbyt = new JButton(TO_BITBYT);
    final JButton clear = new JButton("Limpar");
    final JButton hint = new JButton("?");
    final JLabel caption = new JLabel();
    final JTextField result = new JTextField(8);
    final JLabel message = new JLabel();
    final JTable ranges = new JTable(new DefaultTableModel(POINT_RANGES, RANGE_COLUMNS) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    });

    public ConverterPanel() {
        super(new GridBagLayout());
        setOpaque(false);
        JLabel title = heading(TITLE);
        JLabel scope = new JLabel(SCOPE_NOTE);
        scope.setName("converterScopeNote");
        note(scope);
        hint.setName("converterScopeHint");
        hint.getAccessibleContext().setAccessibleName("Excecoes");
        // Nimbus takes the button padding from its own key, not from setMargin: a narrow "?".
        javax.swing.UIDefaults narrow = new javax.swing.UIDefaults();
        narrow.put("Button.contentMargins", new Insets(2, 7, 2, 7));
        hint.putClientProperty("Nimbus.Overrides", narrow);
        // html wraps the long tooltip; the text itself is the shared one.
        hint.setToolTipText("<html><div style='width:360px'>" + SCOPE_TIP + "</div></html>");
        hint.addActionListener(evt -> showScopeTip());
        JLabel field = new JLabel(FIELD);
        field.setLabelFor(input);
        input.setName("converterInput");
        toPntno.setToolTipText(TO_PNTNO_TIP);
        toBitbyt.setToolTipText(TO_BITBYT_TIP);
        result.setName("converterResult");
        result.setEditable(false);
        result.setFont(result.getFont().deriveFont(Font.BOLD));
        caption.setName("converterCaption");
        message.setName("converterMessage");
        message.addPropertyChangeListener("text", evt -> colourMessage());

        toPntno.addActionListener(MeuListener.ptnoToBitByte(input, result, message, caption));
        toBitbyt.addActionListener(MeuListener.bitByteToPtno(input, result, message, caption));
        clear.addActionListener(MeuListener.clear(input, result, message, caption));
        input.addActionListener(evt -> toPntno.doClick());

        ranges.setName("converterRanges");
        ranges.setFocusable(false);
        ranges.setRowSelectionAllowed(false);
        ranges.getTableHeader().setReorderingAllowed(false);
        JPanel table = new JPanel(new BorderLayout());
        table.setOpaque(false);
        table.add(ranges.getTableHeader(), BorderLayout.NORTH);
        table.add(ranges, BorderLayout.CENTER);
        JLabel rangesNote = new JLabel(RANGES_NOTE);
        note(rangesNote);

        add(title, 0, 0);
        add(row(scope, hint), 1, 2);
        add(field, 2, 8);
        add(row(input, toPntno, toBitbyt, clear), 3, 2);
        add(caption, 4, 10);
        add(result, 5, 2);
        add(message, 6, 6);
        add(heading(RANGES_TITLE), 7, 16);
        GridBagConstraints wide = constraints(8, 4);
        wide.fill = GridBagConstraints.HORIZONTAL;
        add(table, wide);
        add(rangesNote, 9, 4);
        clear.doClick();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        // The table follows the font of the new look and feel; columns keep fitting their text.
        if (ranges != null) {
            java.awt.EventQueue.invokeLater(() -> ColumnAutoSizer.sizeColumnsToFit(ranges));
            colourMessage();
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        ColumnAutoSizer.sizeColumnsToFit(ranges);
    }

    /** Back to the start: empty field, "Resultado", "--", no message (Limpar). */
    public void reset() {
        clear.doClick();
    }

    /** Shows the exceptions tooltip of the "?" (click, or the test flag of the release captures). */
    void showScopeTip() {
        // Swing shows a tooltip only for the mouse: tell the manager the pointer entered the "?" and moved on it
        // (the move carries the event the tooltip text is read from), with no delay.
        ToolTipManager tips = ToolTipManager.sharedInstance();
        int delay = tips.getInitialDelay();
        tips.setInitialDelay(0);
        tips.mouseEntered(pointer(MouseEvent.MOUSE_ENTERED));
        tips.mouseMoved(pointer(MouseEvent.MOUSE_MOVED));
        java.awt.EventQueue.invokeLater(() -> tips.setInitialDelay(delay));
    }

    private MouseEvent pointer(int id) {
        return new MouseEvent(hint, id, System.currentTimeMillis(), 0, hint.getWidth() / 2, hint.getHeight() / 2, 0,
            false);
    }

    // Erro and Aviso in the warning colour of the theme.
    private void colourMessage() {
        String text = message.getText();
        boolean warn = text != null && (text.startsWith("Erro") || text.startsWith("Aviso"));
        message.setForeground(warn ? Themes.warning() : new JLabel().getForeground());
    }

    private static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING);
        return label;
    }

    // Same note style as the calculator hint: the label font one point smaller.
    private static void note(JLabel label) {
        label.setFont(label.getFont().deriveFont(label.getFont().getSize2D() - 1));
    }

    private static JPanel row(JComponent... items) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        for (JComponent item : items) {
            if (row.getComponentCount() > 0) {
                row.add(javax.swing.Box.createHorizontalStrut(6));
            }
            row.add(item);
        }
        return row;
    }

    private static GridBagConstraints constraints(int row, int top) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(top, 0, 0, 0);
        c.weightx = 1;
        return c;
    }

    private void add(JComponent component, int row, int top) {
        add(component, constraints(row, top));
    }
}
