package rtu_location;

import org.junit.jupiter.api.Test;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class TableSortingTest {

    private static List<Object> sorted(Object... values) {
        List<Object> list = new ArrayList<>(Arrays.asList(values));
        list.sort(TablePanelSupport.NUMERIC_AWARE);
        return list;
    }

    private static JTable table(String[] columns, Object[][] data) {
        JScrollPane pane = TablePanelSupport.createScrollPane(
                new StaticTableModel(columns, data), new Dimension(200, 200));
        return (JTable) pane.getViewport().getView();
    }

    private static List<Object> viewColumn(JTable table, int column) {
        List<Object> values = new ArrayList<>();
        for (int row = 0; row < table.getRowCount(); row++) {
            values.add(table.getValueAt(row, column));
        }
        return values;
    }

    @Test
    void comparator_sortsNumbersNumerically() {
        assertEquals(Arrays.asList("1", "2", "10", "11"), sorted("10", "1", "11", "2"));
    }

    @Test
    void comparator_putsTextAfterNumbersIgnoringCase() {
        assertEquals(Arrays.asList("9", "10", "-", "17-20", "b", "C"), sorted("C", "17-20", "10", "b", "-", "9"));
    }

    @Test
    void comparator_ignoresPaddingAndAcceptsDecimalComma() {
        assertEquals(Arrays.asList(" 98", " 108 ", " 124", " 127,6", " 131", " 214"),
                sorted(" 214", " 127,6", " 108 ", " 98", " 131", " 124"));
        assertEquals(0, TablePanelSupport.NUMERIC_AWARE.compare(" 108 ", "108"));
    }

    @Test
    void rtuTable_sortsLogicLinkAndCotaNumerically() {
        JTable table = table(TableData.RTU_COLUMN_NAMES, TableData.RTU_DATA);

        table.getRowSorter().toggleSortOrder(2);
        assertEquals(Arrays.asList("1", "2", "3"), viewColumn(table, 2).subList(0, 3));
        assertEquals("105", table.getValueAt(table.getRowCount() - 1, 2));

        table.getRowSorter().toggleSortOrder(3);
        assertEquals(Arrays.asList("1", "1", "2", "3"), viewColumn(table, 3).subList(0, 4));
        assertEquals("72", table.getValueAt(table.getRowCount() - 1, 3));

        table.getRowSorter().toggleSortOrder(6);
        assertEquals(" 98", table.getValueAt(0, 6));
        // SEMD1 and SEMD3 have no Cota ("-"): text sorts after the numbers.
        assertEquals(" 214", table.getValueAt(table.getRowCount() - 3, 6));
        assertEquals("-", table.getValueAt(table.getRowCount() - 1, 6));
        assertTrue(viewColumn(table, 6).contains(" 108 "), "displayed Cota text must stay untouched");
    }

    @Test
    void cableTable_sortsParNumericallyWithTextLast() {
        JTable table = table(TableData.CABLE_COLOR_COLUMN_NAMES, TableData.CABLE_COLOR_DATA);

        table.getRowSorter().toggleSortOrder(2);
        List<Object> par = viewColumn(table, 2);
        assertEquals(Arrays.asList("1", "1", "2", "2"), par.subList(0, 4));
        assertEquals("16", par.get(31));
        assertEquals("-", par.get(32));
        assertEquals("37-40", par.get(par.size() - 1));
    }

    @Test
    void tableData_everyRowMatchesColumnCount() {
        for (Object[] row : TableData.RTU_DATA) {
            assertEquals(TableData.RTU_COLUMN_NAMES.length, row.length, Arrays.toString(row));
        }
        for (Object[] row : TableData.CABLE_COLOR_DATA) {
            assertEquals(TableData.CABLE_COLOR_COLUMN_NAMES.length, row.length, Arrays.toString(row));
        }
    }

    @Test
    void tableData_utrNamesAreUnique() {
        Set<Object> names = new HashSet<>();
        for (Object[] row : TableData.RTU_DATA) {
            assertTrue(names.add(row[0]), "duplicate UTR name: " + row[0]);
        }
    }
}
