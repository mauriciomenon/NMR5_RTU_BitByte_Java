package rtu_location;

import java.awt.Dimension;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Owner rule 2026-11-18: numbers to the right (header too), ranges and short codes centered, text to the left. */
public class TableAlignmentTest {

    private static final int L = SwingConstants.LEFT;
    private static final int C = SwingConstants.CENTER;
    private static final int R = SwingConstants.RIGHT;

    private static int cell(JTable table, int column) {
        return ((JLabel) table.prepareRenderer(table.getCellRenderer(0, column), 0, column)).getHorizontalAlignment();
    }

    private static int header(JTable table, int column) {
        return ((JLabel) table.getColumnModel().getColumn(column).getHeaderRenderer()
            .getTableCellRendererComponent(table, table.getColumnName(column), false, false, -1, column))
            .getHorizontalAlignment();
    }

    public static void assertAligned(JTable table, int... expected) {
        for (int column = 0; column < expected.length; column++) {
            assertEquals(expected[column], cell(table, column), "cell of " + table.getColumnName(column));
            assertEquals(expected[column], header(table, column), "header of " + table.getColumnName(column));
        }
    }

    private static JTable table(String[] columns, Object[][] rows) {
        return (JTable) TablePanelSupport.createScrollPane(new StaticTableModel(columns, rows), new Dimension(300, 200))
            .getViewport().getView();
    }

    @Test
    void columnsAlignByTheirValues() {
        // UTRs: Nome, Codigo SOM, Logic, Link, Local, Unidade, Cota ("127,6" too), Eixo.
        assertAligned(table(TableData.RTU_COLUMN_NAMES, TableData.rtuRows()), L, L, R, R, L, L, R, L);
        // Channels: Baud, IP and Porta are blank on some rows; the IP is text.
        assertAligned(table(TableData.RTU_CHANNEL_COLUMN_NAMES, TableData.RTU_CHANNEL_DATA), L, R, R, R, R, L, L, R, L, R);
        assertAligned(table(new String[] {"Faixa", "Hex", "Vazia"},
            new Object[][] {{"0-2047", "0x4ccc", ""}, {"-", "--", null}}), C, C, L);
        // Cota: "-" where the UTR has none.
        assertAligned(table(new String[] {"Cota"}, new Object[][] {{" 98"}, {"-"}}), R);
    }

    @Test
    void rightAlignedValuesLoseThePaddingSpaces() {
        JTable table = table(new String[] {"  Cota    "}, new Object[][] {{" 108 "}});
        assertEquals("108", ((JLabel) table.prepareRenderer(table.getCellRenderer(0, 0), 0, 0)).getText());
        assertEquals(" 108 ", table.getValueAt(0, 0), "the data keeps its text");
    }
}
