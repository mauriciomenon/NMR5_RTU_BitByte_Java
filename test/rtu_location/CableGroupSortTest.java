package rtu_location;

import org.junit.jupiter.api.Test;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SortOrder;
import java.awt.Component;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Sorting any column, in both orders, keeps the 9 conductor rows right below their group row. */
public class CableGroupSortTest {

    private static JTable table() {
        for (Component component : new TableCableColor().getComponents()) {
            if (component instanceof JScrollPane) {
                return (JTable) ((JScrollPane) component).getViewport().getView();
            }
        }
        throw new AssertionError("table not found");
    }

    private static int viewRow(JTable table, String wires) {
        for (int row = 0; row < table.getRowCount(); row++) {
            if (wires.equals(table.getValueAt(row, 3))) {
                return row;
            }
        }
        throw new AssertionError(wires);
    }

    private static void toggle(JTable table, String wires) {
        CableTableModel model = (CableTableModel) table.getModel();
        model.toggle(table.convertRowIndexToModel(viewRow(table, wires)));
    }

    private static void assertConductorsBelow(JTable table, String wires, int firstWire, String message) {
        int group = viewRow(table, wires);
        for (int i = 0; i < 9; i++) {
            assertEquals(String.format("%02d", firstWire + i), table.getValueAt(group + 1 + i, 3),
                message + ": row " + (i + 1) + " below group " + wires);
        }
    }

    @Test
    void conductorsStayBelowTheirGroupInBothSortOrders() {
        JTable table = table();
        toggle(table, "51-59");
        toggle(table, "91-99");
        assertEquals(42 + 18, table.getRowCount());

        for (int column = 0; column < table.getColumnCount(); column++) {
            for (SortOrder order : new SortOrder[] {SortOrder.ASCENDING, SortOrder.DESCENDING}) {
                // First toggle on a column sorts ascending, the second one descending.
                table.getRowSorter().toggleSortOrder(column);
                assertEquals(order, table.getRowSorter().getSortKeys().get(0).getSortOrder());
                String message = "column " + column + " " + order;
                assertConductorsBelow(table, "51-59", 51, message);
                assertConductorsBelow(table, "91-99", 91, message);
            }
        }
    }

    @Test
    void sortStillOrdersTheOtherRows() {
        JTable table = table();
        toggle(table, "51-59");
        table.getRowSorter().toggleSortOrder(3);
        // Wires of the Rosa groups first, in numeric order; the group rows (text) after them.
        assertEquals("11", table.getValueAt(0, 3));
        assertEquals("12", table.getValueAt(1, 3));
        assertEquals("49", table.getValueAt(35, 3));
        table.getRowSorter().toggleSortOrder(3);
        assertEquals("11", table.getValueAt(table.getRowCount() - 1, 3));
    }

    @Test
    void groupOpenedWhileSortedDescendingOpensBelowIt() {
        JTable table = table();
        table.getRowSorter().toggleSortOrder(5);
        table.getRowSorter().toggleSortOrder(5);
        toggle(table, "01-09");
        assertEquals(51, table.getRowCount());
        assertConductorsBelow(table, "01-09", 1, "opened while sorted");
        toggle(table, "01-09");
        assertEquals(42, table.getRowCount());
    }
}
