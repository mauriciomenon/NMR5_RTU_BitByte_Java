package rtu_location;

import java.awt.Dimension;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.regex.Pattern;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

final class TablePanelSupport {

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
        JTable table = new JTable(model);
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
        return new JScrollPane(table);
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
