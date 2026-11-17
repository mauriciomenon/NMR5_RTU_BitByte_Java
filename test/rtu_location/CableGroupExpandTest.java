package rtu_location;

import org.junit.jupiter.api.Test;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Laranja and Violeta group rows open into their 9 conductors, as printed in doc 6006-DC-7199-E R1. */
public class CableGroupExpandTest {

    private static final int ROWS = TableData.CABLE_COLOR_DATA.length;

    private static CableTableModel model() {
        return new CableTableModel(TableData.CABLE_COLOR_COLUMN_NAMES, TableData.CABLE_COLOR_DATA);
    }

    private static String line(CableTableModel model, int row) {
        List<String> cells = new ArrayList<>();
        for (int column = 0; column < model.getColumnCount(); column++) {
            cells.add(String.valueOf(model.getValueAt(row, column)).trim());
        }
        return String.join("|", cells);
    }

    private static int groupRow(CableTableModel model, String wires) {
        for (int row = 0; row < model.getRowCount(); row++) {
            if (wires.equals(model.getValueAt(row, 3))) {
                return row;
            }
        }
        throw new AssertionError(wires);
    }

    @Test
    void closedTableIsTheTableOfToday() {
        CableTableModel model = model();
        assertEquals(42, ROWS);
        assertEquals(ROWS, model.getRowCount());
        int groups = 0;
        for (int row = 0; row < ROWS; row++) {
            groups += model.isGroup(row) ? 1 : 0;
            for (int column = 1; column < model.getColumnCount(); column++) {
                // One arrow, on the number: the Par cell of a group row.
                String mark = model.isGroup(row) && column == 2 ? CableTableModel.CLOSED_MARK + " " : "";
                assertEquals(mark + TableData.CABLE_COLOR_DATA[row][column], model.getValueAt(row, column));
            }
            assertEquals(model.isGroup(row) ? "9 condutores" : TableData.CABLE_COLOR_DATA[row][0],
                model.getValueAt(row, 0));
        }
        assertEquals(6, groups);
        assertFalse(model.isGroup(0));
        assertFalse(model.isGroup(8), "Ciano row (pair '-') is not a group");
    }

    @Test
    void everyGroupOpensInto9ConductorsOfTheDocument() {
        String[] colors = {"Azul|Preto", "Vermelho|Branco", "Cinza|Preto", "Amarelo|Branco", "Verde|Preto",
            "Marrom|Branco", "Preto|Preto", "Branco|Branco", "Ciano|-"};
        // first pair, first wire, group, ring color
        Object[][] groups = {{17, 51, "I", "Laranja"}, {21, 61, "II", "Laranja"}, {25, 71, "III", "Laranja"},
            {29, 81, "IV", "Laranja"}, {33, 91, "I", "Violeta"}, {37, 1, "II", "Violeta"}};
        CableTableModel model = model();
        int opened = 0;
        // Bottom-up, so the rows of the groups still to open keep their index.
        for (int index = groups.length - 1; index >= 0; index--) {
            int row = ROWS - groups.length + index;
            assertTrue(model.isGroup(row));
            model.toggle(row);
            opened++;
            assertEquals(ROWS + opened * 9, model.getRowCount());
            int firstPair = (Integer) groups[index][0];
            assertEquals("9 condutores", model.getValueAt(row, 0));
            assertEquals(CableTableModel.OPEN_MARK + " " + firstPair + "-" + (firstPair + 3), model.getValueAt(row, 2));
            for (int i = 0; i < 9; i++) {
                String pair = i < 8 ? String.valueOf(firstPair + i / 2) : "-";
                String wire = String.format("%02d", (Integer) groups[index][1] + i);
                assertEquals(colors[i] + "|" + pair + "|" + wire + "|" + groups[index][2] + "|" + groups[index][3],
                    line(model, row + 1 + i));
            }
        }
        assertEquals(ROWS + 54, model.getRowCount());
    }

    @Test
    void examplesFromTheDocument() {
        CableTableModel model = model();
        int violet = groupRow(model, "91-99");
        model.toggle(violet);
        assertEquals("Verde|Preto|35|95|I|Violeta", line(model, violet + 5));
        int last = groupRow(model, "01-09");
        assertEquals("\u25B8 37-40", model.getValueAt(last, 2));
        model.toggle(last);
        assertEquals("\u25BE 37-40", model.getValueAt(last, 2));
        assertEquals("Azul|Preto|37|01|II|Violeta", line(model, last + 1));
        assertEquals("Ciano|-|-|09|II|Violeta", line(model, last + 9));
    }

    @Test
    void secondToggleClosesAndOtherRowsDoNothing() {
        CableTableModel model = model();
        int group = groupRow(model, "51-59");
        assertEquals("9 condutores", model.getValueAt(group, 0));
        assertEquals(CableTableModel.CLOSED_MARK + " 17-20", model.getValueAt(group, 2));
        model.toggle(group);
        assertEquals(CableTableModel.OPEN_MARK + " 17-20", model.getValueAt(group, 2));
        model.toggle(group + 1);
        model.toggle(0);
        assertEquals(51, model.getRowCount());
        assertEquals("   Azul", model.getValueAt(group + 1, 0), "conductor rows are indented under the group");
        assertEquals("Preto", model.getValueAt(group + 1, 1));
        model.toggle(group);
        assertEquals(42, ROWS);
        assertEquals(ROWS, model.getRowCount());
        assertEquals(CableTableModel.CLOSED_MARK + " 17-20", model.getValueAt(group, 2));
        assertEquals("9 condutores|-|" + CableTableModel.CLOSED_MARK + " 21-24|61-69|II|Laranja", line(model, group + 1));
        // The shared data is not changed by opening and closing.
        assertEquals("", TableData.CABLE_COLOR_DATA[group][0]);
    }

    // External audit 2026-11-17, item 15: searching "55" shows the closed group 51-59; opening it must keep the group
    // row (and its close control) on screen, with the matching conductor below it.
    @Test
    void openingAFilteredGroupKeepsTheGroupRow() {
        TableCableColor panel = new TableCableColor();
        TablePanelSupport.applyTestFlags(panel, "55", false);
        JTable table = null;
        for (Component component : panel.getComponents()) {
            if (component instanceof JScrollPane) {
                table = (JTable) ((JScrollPane) component).getViewport().getView();
            }
        }
        CableTableModel model = (CableTableModel) table.getModel();
        assertEquals(1, table.getRowCount(), "only the closed group 51-59 matches 55");
        int group = table.convertRowIndexToModel(0);
        assertEquals(CableTableModel.CLOSED_MARK + " 17-20", model.getValueAt(group, 2));
        model.toggle(group);
        assertEquals(0, table.convertRowIndexToView(group), "group row still shown, first");
        assertEquals(CableTableModel.OPEN_MARK + " 17-20", table.getValueAt(0, 2));
        assertEquals(2, table.getRowCount());
        assertEquals("55", table.getValueAt(1, 3));
        model.toggle(group);
        assertEquals(1, table.getRowCount(), "closed again");
    }

    @Test
    void panelTogglesWithEnterAndSpaceOnTheSelectedRow() {
        JTable table = null;
        for (Component component : new TableCableColor().getComponents()) {
            if (component instanceof JScrollPane) {
                table = (JTable) ((JScrollPane) component).getViewport().getView();
            }
        }
        int group = ROWS - 6;
        table.setRowSelectionInterval(group, group);
        for (String key : Arrays.asList("ENTER", "SPACE")) {
            Object action = table.getInputMap().get(javax.swing.KeyStroke.getKeyStroke(key));
            table.getActionMap().get(action).actionPerformed(new ActionEvent(table, ActionEvent.ACTION_PERFORMED, key));
            assertEquals("ENTER".equals(key) ? ROWS + 9 : ROWS, table.getRowCount(), key);
            assertEquals(group, table.getSelectedRow(), "selection stays on the group row");
        }
        // A click on the row does the same.
        java.awt.Rectangle cell = table.getCellRect(group, 2, true);
        java.awt.event.MouseEvent click = new java.awt.event.MouseEvent(table, java.awt.event.MouseEvent.MOUSE_CLICKED,
            0, 0, cell.x + 2, cell.y + 2, 1, false);
        for (java.awt.event.MouseListener listener : table.getMouseListeners()) {
            listener.mouseClicked(click);
        }
        assertEquals(ROWS + 9, table.getRowCount());
        assertEquals("55", table.getValueAt(group + 5, 3));
        // Hand cursor and tooltip only over a group row.
        for (int row : new int[] {group, 0}) {
            java.awt.Rectangle at = table.getCellRect(row, 1, true);
            java.awt.event.MouseEvent move = new java.awt.event.MouseEvent(table, java.awt.event.MouseEvent.MOUSE_MOVED,
                0, 0, at.x + 2, at.y + 2, 0, false);
            for (java.awt.event.MouseMotionListener listener : table.getMouseMotionListeners()) {
                listener.mouseMoved(move);
            }
            assertEquals(row == group ? java.awt.Cursor.HAND_CURSOR : java.awt.Cursor.DEFAULT_CURSOR,
                table.getCursor().getType());
            assertEquals(row == group ? TableCableColor.GROUP_TOOLTIP : null, table.getToolTipText());
        }
    }
}
