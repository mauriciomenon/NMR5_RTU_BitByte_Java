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
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public final class TablePanelSupport {

    private static final Pattern NUMBER = Pattern.compile("-?\\d+([.,]\\d+)?");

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
        };
        table.setPreferredScrollableViewportSize(viewportSize);
        table.setFillsViewportHeight(true);
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(model);
        for (int column = 0; column < model.getColumnCount(); column++) {
            if (hasNumber(model, column)) {
                sorter.setComparator(column, NUMERIC_AWARE);
            }
        }
        table.setRowSorter(sorter);
        ColumnAutoSizer.sizeColumnsToFit(table);
        installCopy(table);
        return new JScrollPane(table);
    }

    /** Search field for the table inside the scroll pane; filters the rows as the user types. */
    static JPanel createSearchBar(JScrollPane pane) {
        JTable table = (JTable) pane.getViewport().getView();
        JTextField field = new JTextField();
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
                for (int column = 0; column < model.getColumnCount(); column++) {
                    if (fold(text(model.getValueAt(entry.getIdentifier(), column))).contains(needle)) {
                        return true;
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
        return row < 0 ? "" : clean(table.getValueAt(row, leadColumn(table)));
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
                line.add(clean(table.getValueAt(row, column)));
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
        JMenuItem value = copyItem("Copiar valor", () -> valueText(table));
        // Shown as a hint only; the key itself is the table's "copy" action below.
        value.setAccelerator(KeyStroke.getKeyStroke("control C"));
        menu.add(value);
        menu.add(copyItem("Copiar linha", () -> rowsText(table, false)));
        menu.add(copyItem("Copiar linha com cabecalho", () -> rowsText(table, true)));
        table.setComponentPopupMenu(menu);
        // Replaces the default Ctrl+C: one row selected copies the cell, several rows copy the rows.
        table.getActionMap().put("copy", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                copy(table.getSelectedRowCount() > 1 ? rowsText(table, false) : valueText(table));
            }
        });
    }

    private static JMenuItem copyItem(String label, Supplier<String> text) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(event -> copy(text.get()));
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
