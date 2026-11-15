package rtu_location;

import org.junit.jupiter.api.Test;

import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Copied text (value, row, row with header) and the search filter of every table. */
public class TableCopySearchTest {

    private static final String[] COLUMNS = {"UTR", "Local", "Cota"};
    private static final Object[][] DATA = {
        {"UTR01", "Casa de Forca", " 108 "},
        {"UTR02", "Subesta\u00e7\u00e3o\tSul\r\nBloco B", "98"},
        {"utr10", null, "127,6"},
    };

    private static JTable table(StaticTableModel model) {
        return (JTable) TablePanelSupport.createScrollPane(model, new Dimension(200, 200)).getViewport().getView();
    }

    private static JTable sample() {
        return table(new StaticTableModel(COLUMNS, DATA));
    }

    private static List<Object> viewColumn(JTable table, int column) {
        List<Object> values = new ArrayList<>();
        for (int row = 0; row < table.getRowCount(); row++) {
            values.add(table.getValueAt(row, column));
        }
        return values;
    }

    @Test
    void clean_replacesTabAndLineBreaksWithOneSpace() {
        assertEquals("a b c d e", TablePanelSupport.clean("a\tb\r\nc\nd\re"));
        assertEquals("", TablePanelSupport.clean(null));
        assertEquals(" 108 ", TablePanelSupport.clean(" 108 "), "the value is copied as shown");
    }

    @Test
    void valueText_isTheSelectedCell() {
        JTable table = sample();
        assertEquals("", TablePanelSupport.valueText(table), "nothing selected");
        TablePanelSupport.selectCell(table, 0, 2);
        assertEquals(" 108 ", TablePanelSupport.valueText(table));
        TablePanelSupport.selectCell(table, 1, 1);
        assertEquals("Subesta\u00e7\u00e3o Sul Bloco B", TablePanelSupport.valueText(table));
        JTable fresh = sample();
        fresh.setRowSelectionInterval(2, 2);
        assertEquals("utr10", TablePanelSupport.valueText(fresh), "no column chosen: first column");
    }

    @Test
    void rowsText_joinsValuesWithTabAndRowsWithLineBreak() {
        JTable table = sample();
        assertEquals("", TablePanelSupport.rowsText(table, true), "nothing selected");
        table.setRowSelectionInterval(0, 0);
        assertEquals("UTR01\tCasa de Forca\t 108 ", TablePanelSupport.rowsText(table, false));
        assertEquals("UTR\tLocal\tCota\nUTR01\tCasa de Forca\t 108 ", TablePanelSupport.rowsText(table, true));
        table.setRowSelectionInterval(1, 2);
        assertEquals("UTR02\tSubesta\u00e7\u00e3o Sul Bloco B\t98\nutr10\t\t127,6", TablePanelSupport.rowsText(table, false));
    }

    @Test
    void rowsText_followsTheSortedView() {
        JTable table = sample();
        table.getRowSorter().toggleSortOrder(2);
        table.setRowSelectionInterval(0, 1);
        assertEquals("UTR02\tSubesta\u00e7\u00e3o Sul Bloco B\t98\nUTR01\tCasa de Forca\t 108 ",
                TablePanelSupport.rowsText(table, false));
    }

    @Test
    void selectCell_onASelectedRowKeepsTheOtherRows() {
        JTable table = sample();
        table.setRowSelectionInterval(0, 2);
        TablePanelSupport.selectCell(table, 1, 0);
        assertEquals(3, table.getSelectedRowCount());
        assertEquals("UTR02", TablePanelSupport.valueText(table));
        TablePanelSupport.selectCell(table, 0, 0);
        table.setRowSelectionInterval(0, 0);
        TablePanelSupport.selectCell(table, 2, 2);
        assertEquals(1, table.getSelectedRowCount());
        assertEquals("127,6", TablePanelSupport.valueText(table));
        // The right click goes through getPopupLocation before the menu opens.
        java.awt.Rectangle cell = table.getCellRect(0, 1, true);
        table.getPopupLocation(new java.awt.event.MouseEvent(table, java.awt.event.MouseEvent.MOUSE_RELEASED, 0, 0,
                cell.x + 2, cell.y + 2, 1, true, java.awt.event.MouseEvent.BUTTON3));
        assertEquals("Casa de Forca", TablePanelSupport.valueText(table));
    }

    @Test
    void copyMenu_hasTheThreeItemsAndCtrlCIsReplaced() {
        JTable table = sample();
        List<String> labels = new ArrayList<>();
        for (Component item : table.getComponentPopupMenu().getComponents()) {
            labels.add(((JMenuItem) item).getText());
        }
        assertEquals(Arrays.asList("Copiar valor", "Copiar linha", "Copiar linha com cabecalho"), labels);
        assertTrue(table.getActionMap().get("copy").getClass().getName().startsWith("rtu_location."));
    }

    @Test
    void search_matchesAnyColumnIgnoringCaseAndAccents() {
        JTable table = sample();
        TablePanelSupport.search(table, "utr1");
        assertEquals(Arrays.asList("utr10"), viewColumn(table, 0));
        TablePanelSupport.search(table, "  SUBESTACAO ");
        assertEquals(Arrays.asList("UTR02"), viewColumn(table, 0));
        TablePanelSupport.search(table, "for\u00e7a");
        assertEquals(Arrays.asList("UTR01"), viewColumn(table, 0));
        TablePanelSupport.search(table, "127,6");
        assertEquals(Arrays.asList("utr10"), viewColumn(table, 0));
        TablePanelSupport.search(table, "nada disso");
        assertEquals(0, table.getRowCount());
        TablePanelSupport.search(table, " ");
        assertEquals(3, table.getRowCount());
    }

    @Test
    void searchBar_filtersWhileTyping_andCopyUsesTheFilteredRows() {
        JScrollPane pane = TablePanelSupport.createScrollPane(new StaticTableModel(COLUMNS, DATA), new Dimension(200, 200));
        JTable table = (JTable) pane.getViewport().getView();
        JPanel bar = TablePanelSupport.createSearchBar(pane);
        JTextField field = (JTextField) bar.getComponent(1);
        field.setText("utr0");
        assertEquals(2, table.getRowCount());
        table.selectAll();
        assertEquals(2, TablePanelSupport.rowsText(table, false).split("\n").length);
        field.setText("");
        assertEquals(3, table.getRowCount());
    }

    @Test
    void realTables_searchAndCopy() {
        JTable rtu = table(new StaticTableModel(TableData.RTU_COLUMN_NAMES, TableData.RTU_DATA));
        TablePanelSupport.search(rtu, "semd");
        assertEquals(Arrays.asList("SEMD1", "SEMD3"), viewColumn(rtu, 0));
        rtu.setRowSelectionInterval(0, 0);
        String[] lines = TablePanelSupport.rowsText(rtu, true).split("\n");
        assertEquals(String.join("\t", TableData.RTU_COLUMN_NAMES), lines[0]);
        assertEquals(TableData.RTU_COLUMN_NAMES.length, lines[1].split("\t", -1).length);
        assertTrue(lines[1].startsWith("SEMD1\t"));

        JTable channels = table(new StaticTableModel(TableData.RTU_CHANNEL_COLUMN_NAMES, TableData.RTU_CHANNEL_DATA));
        TablePanelSupport.search(channels, "zzz-nao-existe");
        assertEquals(0, channels.getRowCount());
        TablePanelSupport.search(channels, "");
        assertEquals(TableData.RTU_CHANNEL_DATA.length, channels.getRowCount());
    }

    // Cable table: a group row and a conductor row copy and match what the row shows.
    @Test
    void cableTable_groupAndConductorRowsUseTheVisibleValues() {
        CableTableModel model = new CableTableModel(TableData.CABLE_COLOR_COLUMN_NAMES, TableData.CABLE_COLOR_DATA);
        JTable table = table(model);
        table.setRowSorter(model.createSorter());
        int group = viewColumn(table, 2).indexOf(CableTableModel.CLOSED_MARK + " 17-20");
        assertTrue(group > 0);

        Object[] raw = TableData.CABLE_COLOR_DATA[group];
        table.setRowSelectionInterval(group, group);
        assertEquals("9 condutores\t-\t" + CableTableModel.CLOSED_MARK + " 17-20\t51-59\t" + raw[4] + "\t" + raw[5],
                TablePanelSupport.rowsText(table, false));

        model.toggle(group);
        table.setRowSelectionInterval(group, group + 1);
        String[] lines = TablePanelSupport.rowsText(table, false).split("\n");
        assertEquals("9 condutores\t-\t" + CableTableModel.OPEN_MARK + " 17-20\t51-59\t" + raw[4] + "\t" + raw[5], lines[0]);
        Object[] first = TableData.CABLE_COLOR_DATA[0];
        assertEquals("   " + first[0] + "\t" + first[1] + "\t17\t51\t" + raw[4] + "\t" + raw[5], lines[1]);
        TablePanelSupport.selectCell(table, group + 1, 3);
        assertEquals("51", TablePanelSupport.valueText(table));

        // A conductor matches by its own values, not by the values of its group.
        TablePanelSupport.search(table, "17-20");
        assertEquals(1, table.getRowCount());
        TablePanelSupport.search(table, "55");
        assertEquals(Arrays.asList("55"), viewColumn(table, 3));
        TablePanelSupport.search(table, "9 CONDUTORES");
        assertEquals(6, table.getRowCount());
        TablePanelSupport.search(table, "");
        assertEquals(TableData.CABLE_COLOR_DATA.length + CableTableModel.CONDUCTORS, table.getRowCount());
    }
}
