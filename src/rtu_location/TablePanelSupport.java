package rtu_location;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultRowSorter;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public final class TablePanelSupport {

    private static final Pattern NUMBER = Pattern.compile("-?\\d+([.,]\\d+)?");
    private static final String SEARCH_FIELD = "tableSearch";

    // Numbers first in numeric order; any other text after them, case-insensitive.
    // Compares trimmed text only; the displayed values are not changed.
    static final Comparator<Object> NUMERIC_AWARE = (left, right) -> {
        String a = text(left);
        String b = text(right);
        BigDecimal x = number(a);
        BigDecimal y = number(b);
        if (x != null && y != null) {
            return x.compareTo(y);
        }
        if (x != null) {
            return -1;
        }
        if (y != null) {
            return 1;
        }
        return a.compareToIgnoreCase(b);
    };

    static JScrollPane createScrollPane(StaticTableModel model, Dimension viewportSize) {
        JTable table = new JTable(model) {
            // Right click acts on the cell under the mouse; the keyboard menu key opens below the selected cell.
            @Override
            public Point getPopupLocation(MouseEvent event) {
                if (event != null) {
                    selectCell(this, rowAtPoint(event.getPoint()), columnAtPoint(event.getPoint()));
                    return null;
                }
                Rectangle cell = getCellRect(Math.max(leadRow(this), 0), leadColumn(this), true);
                return new Point(cell.x, cell.y + cell.height);
            }

            // Columns keep their content width: a narrow window scrolls sideways instead of cutting a column.
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getParent() == null || getPreferredSize().width <= getParent().getWidth();
            }
        };
        table.setFillsViewportHeight(true);
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(model);
        for (int column = 0; column < model.getColumnCount(); column++) {
            if (hasNumber(model, column)) {
                sorter.setComparator(column, NUMERIC_AWARE);
            }
        }
        table.setRowSorter(sorter);
        alignByContent(table);
        ColumnAutoSizer.sizeColumnsToFit(table);
        // The window opens wide enough for every column.
        table.setPreferredScrollableViewportSize(new Dimension(
            Math.max(viewportSize.width, table.getPreferredSize().width), viewportSize.height));
        installCopy(table);
        return new JScrollPane(table);
    }

    /** Search field for the table inside the scroll pane; filters the rows as the user types. */
    static JPanel createSearchBar(JScrollPane pane) {
        JTable table = (JTable) pane.getViewport().getView();
        JTextField field = new JTextField();
        field.setName(SEARCH_FIELD);
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                search(table, field.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                search(table, field.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                search(table, field.getText());
            }
        });
        JLabel label = new JLabel("Pesquisar:");
        label.setLabelFor(field);
        JPanel bar = new JPanel(new BorderLayout(4, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        bar.add(label, BorderLayout.WEST);
        bar.add(field, BorderLayout.CENTER);
        return bar;
    }

    // Reads the sorter at search time: the cable table replaces it after createScrollPane.
    @SuppressWarnings("unchecked")
    static void search(JTable table, String text) {
        ((DefaultRowSorter<TableModel, Integer>) table.getRowSorter()).setRowFilter(text.isBlank() ? null : filter(text));
    }

    /** Keeps the rows that contain the text in any column, ignoring case and accents. */
    static RowFilter<TableModel, Integer> filter(String text) {
        String needle = fold(text.trim());
        return new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends TableModel, ? extends Integer> entry) {
                // Reads the model, not the entry: the cable sorter feeds conductor rows with their group's values.
                TableModel model = entry.getModel();
                int row = entry.getIdentifier();
                for (int column = 0; column < model.getColumnCount(); column++) {
                    if (fold(text(model.getValueAt(row, column))).contains(needle)) {
                        return true;
                    }
                }
                if (model instanceof StaticTableModel own) {
                    for (Object value : own.hiddenSearchValues(row)) {
                        if (fold(text(value)).contains(needle)) {
                            return true;
                        }
                    }
                }
                return false;
            }
        };
    }

    static String fold(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /** Value of the selected cell as shown, or "" with no selection. */
    static String valueText(JTable table) {
        int row = leadRow(table);
        return row < 0 ? "" : clean(copyValue(table, row, leadColumn(table)));
    }

    // The model's copy value of a view cell (the cable model drops its expand mark and indent).
    private static Object copyValue(JTable table, int viewRow, int viewColumn) {
        int row = table.convertRowIndexToModel(viewRow);
        int column = table.convertColumnIndexToModel(viewColumn);
        return table.getModel() instanceof StaticTableModel model
            ? model.copyValueAt(row, column) : table.getModel().getValueAt(row, column);
    }

    /** Selected rows as shown (view order, all columns), TAB between values, one line per row. */
    static String rowsText(JTable table, boolean header) {
        int[] rows = table.getSelectedRows();
        if (rows.length == 0) {
            return "";
        }
        StringJoiner lines = new StringJoiner("\n");
        if (header) {
            StringJoiner line = new StringJoiner("\t");
            for (int column = 0; column < table.getColumnCount(); column++) {
                line.add(clean(table.getColumnName(column)));
            }
            lines.add(line.toString());
        }
        for (int row : rows) {
            StringJoiner line = new StringJoiner("\t");
            for (int column = 0; column < table.getColumnCount(); column++) {
                line.add(clean(copyValue(table, row, column)));
            }
            lines.add(line.toString());
        }
        return lines.toString();
    }

    // TAB and line breaks would split the value into more cells when pasted in a spreadsheet.
    static String clean(Object value) {
        return value == null ? "" : value.toString().replaceAll("\r\n|[\t\r\n]", " ");
    }

    static void selectCell(JTable table, int row, int column) {
        if (row < 0 || column < 0) {
            return;
        }
        if (table.isRowSelected(row)) {
            // Keeps a multi-row selection and moves the lead to the clicked row.
            table.getSelectionModel().addSelectionInterval(row, row);
        } else {
            table.setRowSelectionInterval(row, row);
        }
        table.getColumnModel().getSelectionModel().setSelectionInterval(column, column);
    }

    private static int leadRow(JTable table) {
        int row = table.getSelectionModel().getLeadSelectionIndex();
        return row >= 0 && row < table.getRowCount() && table.isRowSelected(row) ? row : table.getSelectedRow();
    }

    private static int leadColumn(JTable table) {
        int column = table.getColumnModel().getSelectionModel().getLeadSelectionIndex();
        return column >= 0 && column < table.getColumnCount() ? column : 0;
    }

    private static void installCopy(JTable table) {
        JPopupMenu menu = new JPopupMenu();
        addEditItems(menu, table);
        table.setComponentPopupMenu(menu);
        // Replaces the default Ctrl+C: one row selected copies the cell, several rows copy the rows.
        table.getActionMap().put("copy", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                copy(table.getSelectedRowCount() > 1 ? rowsText(table, false) : valueText(table));
            }
        });
        table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("control shift C"), "copyRows");
        table.getActionMap().put("copyRows", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                copy(rowsText(table, false));
            }
        });
        // Double click copies the value under the mouse (the cable table opens groups on the single click).
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(event)) {
                    selectCell(table, table.rowAtPoint(event.getPoint()), table.columnAtPoint(event.getPoint()));
                    copy(valueText(table));
                }
            }
        });
    }

    // Same four actions in the right-click menu and in the Editar menu of the window. The menu bar keys work in
    // the whole window, but a focused search field keeps its own Ctrl+C/Ctrl+A (Swing asks it first).
    private static void addEditItems(JComponent menu, JTable table) {
        menu.add(copyItem("Copiar valor", "control C", () -> valueText(table)));
        menu.add(copyItem("Copiar linha", "control shift C", () -> rowsText(table, false)));
        menu.add(copyItem("Copiar linha com cabecalho", null, () -> rowsText(table, true)));
        menu.add(new JSeparator());
        JMenuItem all = new JMenuItem("Selecionar tudo");
        all.setAccelerator(KeyStroke.getKeyStroke("control A"));
        all.addActionListener(event -> {
            table.selectAll();
            table.requestFocusInWindow();
        });
        menu.add(all);
    }

    /** Editar menu for the window of a table panel (null when the panel has no table). */
    public static JMenu editMenu(Container panel) {
        JTable table = find(panel, JTable.class);
        if (table == null) {
            return null;
        }
        JMenu menu = new JMenu("Editar");
        addEditItems(menu.getPopupMenu(), table);
        return menu;
    }

    /** Limpar filtros/calculos: empties the search field and the selection of a table panel. */
    public static void clearSearch(Container panel) {
        JTable table = find(panel, JTable.class);
        if (table == null) {
            return;
        }
        JTextField field = find(panel, JTextField.class);
        if (field != null && SEARCH_FIELD.equals(field.getName())) {
            field.setText("");
        }
        table.clearSelection();
    }

    private static JMenuItem copyItem(String label, String key, Supplier<String> text) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(event -> copy(text.get()));
        if (key != null) {
            item.setAccelerator(KeyStroke.getKeyStroke(key));
        }
        return item;
    }

    private static void copy(String text) {
        if (!text.isEmpty()) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        }
    }

    /**
     * Test only (screenshots without mouse or keyboard; see MyJFrame.main): types the text in the panel's search
     * field and, if asked, opens the copy menu on the first row.
     */
    public static void applyTestFlags(Container panel, String search, boolean showCopyMenu) {
        find(panel, JTextField.class).setText(search);
        if (showCopyMenu) {
            JTable table = find(panel, JTable.class);
            if (table.getRowCount() > 0) {
                selectCell(table, 0, 0);
                Point at = table.getPopupLocation(null);
                table.getComponentPopupMenu().show(table, at.x, at.y);
            }
        }
    }

    private static <T> T find(Container parent, Class<T> type) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            if (child instanceof Container container) {
                T found = find(container, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // Ranges and short codes are centered: 0-2047, 37-40, 0x4ccc.
    private static final Pattern RANGE_OR_CODE = Pattern.compile("\\d+-\\d+|0x[0-9a-fA-F]+");

    /**
     * Owner rule 2026-11-18: numeric columns to the right (header too), ranges and short codes centered, text to the
     * left; chosen from the values of each column (blank cells and "-" or "--", no value, do not count).
     */
    public static void alignByContent(JTable table) {
        TableModel model = table.getModel();
        int[] alignments = new int[model.getColumnCount()];
        for (int column = 0; column < alignments.length; column++) {
            boolean numeric = true;
            boolean code = true;
            boolean any = false;
            for (int row = 0; row < model.getRowCount(); row++) {
                String value = text(model.getValueAt(row, column));
                if (!value.isEmpty() && !value.equals("-") && !value.equals("--")) {
                    any = true;
                    boolean isNumber = number(value) != null;
                    numeric &= isNumber;
                    code &= isNumber || RANGE_OR_CODE.matcher(value).matches();
                }
            }
            alignments[column] = !any ? javax.swing.SwingConstants.LEFT : numeric ? javax.swing.SwingConstants.RIGHT
                : code ? javax.swing.SwingConstants.CENTER : javax.swing.SwingConstants.LEFT;
        }
        align(table, alignments);
    }

    /**
     * Each column (cells and header) with its alignment (SwingConstants LEFT, CENTER or RIGHT). Wraps the renderers
     * of the current look and feel, read at paint time, so a theme switch keeps both; right and centered values are
     * shown without the padding spaces of the data.
     */
    public static void align(JTable table, int... alignments) {
        for (int column = 0; column < alignments.length; column++) {
            int alignment = alignments[column];
            boolean trim = alignment != javax.swing.SwingConstants.LEFT;
            table.getColumnModel().getColumn(column).setCellRenderer((t, value, selected, focus, row, col) -> aligned(
                t.getDefaultRenderer(Object.class).getTableCellRendererComponent(t, shown(value, trim), selected, focus,
                    row, col), alignment));
            table.getColumnModel().getColumn(column).setHeaderRenderer((t, value, selected, focus, row, col) -> aligned(
                t.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(t, shown(value, trim), selected,
                    focus, row, col), alignment));
        }
    }

    private static Object shown(Object value, boolean trim) {
        return trim && value instanceof String text ? text.strip() : value;
    }

    private static java.awt.Component aligned(java.awt.Component component, int alignment) {
        if (component instanceof javax.swing.JLabel label) {
            label.setHorizontalAlignment(alignment);
        }
        return component;
    }

    private static boolean hasNumber(TableModel model, int column) {
        for (int row = 0; row < model.getRowCount(); row++) {
            if (number(text(model.getValueAt(row, column))) != null) {
                return true;
            }
        }
        return false;
    }

    private static String text(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    // Cota uses a decimal comma ("127,6"), so it is accepted next to plain integers.
    private static BigDecimal number(String text) {
        return NUMBER.matcher(text).matches() ? new BigDecimal(text.replace(',', '.')) : null;
    }

    private TablePanelSupport() {
    }
}
