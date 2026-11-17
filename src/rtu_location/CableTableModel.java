package rtu_location;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

/**
 * Cable color table whose grouped rows (Laranja and Violeta, e.g. pairs 17-20, wires 51-59) open into their 9
 * conductor rows. Doc 6006-DC-7199-E R1: every group repeats the conductor colors of the first group.
 */
class CableTableModel extends StaticTableModel {

    static final int CONDUCTORS = 9;
    // Small right and down triangles (U+25B8, U+25BE); written as numbers to keep the source ASCII.
    static final char CLOSED_MARK = (char) 0x25B8;
    static final char OPEN_MARK = (char) 0x25BE;
    private static final int COLOR = 0;
    private static final int BW_COLOR = 1;
    private static final int PAIR = 2;
    private static final int WIRE = 3;

    private final List<Object[]> rows;
    // Group row -> open or not; identity because two group rows may hold equal text.
    private final Map<Object[], Boolean> open = new IdentityHashMap<>();
    // Conductor row -> its group row.
    private final Map<Object[], Object[]> groupOf = new IdentityHashMap<>();

    CableTableModel(String[] columnNames, Object[][] data) {
        super(columnNames, data);
        rows = new ArrayList<>(Arrays.asList(data));
    }

    @Override
    public int getRowCount() {
        // Null only while the super constructor runs.
        return rows == null ? 0 : rows.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Object[] row = rows.get(rowIndex);
        if (!isGroup(row)) {
            return row[columnIndex];
        }
        if (columnIndex == COLOR) {
            // The group has no color of its own.
            return "9 condutores";
        }
        if (columnIndex == PAIR) {
            // The expand mark is shown on the number ("> 37-40"); the sorter reads the raw rows, without it.
            return (open.containsKey(row) ? OPEN_MARK : CLOSED_MARK) + " " + row[PAIR];
        }
        return row[columnIndex];
    }

    // Copies the data, not the decoration: no "9 condutores", no expand mark, no indent (as in Python and C++).
    @Override
    Object copyValueAt(int rowIndex, int columnIndex) {
        Object value = rows.get(rowIndex)[columnIndex];
        return value == null ? "" : value.toString().strip();
    }

    // A group is found by the text of any of its conductors (e.g. "Ciano" or wire "55"), open or closed: an open
    // group keeps its row (and the close mark) above the conductors the search shows.
    @Override
    List<Object> hiddenSearchValues(int rowIndex) {
        Object[] row = rows.get(rowIndex);
        if (!isGroup(row)) {
            return List.of();
        }
        List<Object> values = new ArrayList<>();
        for (Object[] conductor : conductors(row, rows)) {
            values.addAll(Arrays.asList(conductor));
        }
        return values;
    }

    /**
     * Sorter that keeps the conductor rows right below their group row in both sort orders: they sort by the
     * group's values, and the sorter breaks ties by model order, where they follow the group.
     */
    TableRowSorter<TableModel> createSorter() {
        return new TableRowSorter<TableModel>(this) {
            {
                setModelWrapper(new ModelWrapper<TableModel, Integer>() {
                    @Override
                    public TableModel getModel() {
                        return CableTableModel.this;
                    }

                    @Override
                    public int getColumnCount() {
                        return CableTableModel.this.getColumnCount();
                    }

                    @Override
                    public int getRowCount() {
                        return CableTableModel.this.getRowCount();
                    }

                    @Override
                    public Object getValueAt(int row, int column) {
                        Object[] own = rows.get(row);
                        Object[] group = groupOf.get(own);
                        return (group == null ? own : group)[column];
                    }

                    @Override
                    public Integer getIdentifier(int row) {
                        return row;
                    }
                });
                for (int column = 0; column < CableTableModel.this.getColumnCount(); column++) {
                    setComparator(column, TablePanelSupport.NUMERIC_AWARE);
                }
            }
        };
    }

    boolean isGroup(int rowIndex) {
        return isGroup(rows.get(rowIndex));
    }

    private static boolean isGroup(Object[] row) {
        return String.valueOf(row[PAIR]).matches("\\d+-\\d+");
    }

    /** Opens or closes the group at this model row; other rows are left alone. */
    void toggle(int rowIndex) {
        Object[] group = rows.get(rowIndex);
        if (!isGroup(group)) {
            return;
        }
        if (open.remove(group) != null) {
            List<Object[]> closed = rows.subList(rowIndex + 1, rowIndex + 1 + CONDUCTORS);
            for (Object[] conductor : closed) {
                groupOf.remove(conductor);
            }
            closed.clear();
            fireTableRowsDeleted(rowIndex + 1, rowIndex + CONDUCTORS);
        } else {
            open.put(group, Boolean.TRUE);
            Object[][] conductors = conductors(group, rows);
            for (Object[] conductor : conductors) {
                groupOf.put(conductor, group);
            }
            rows.addAll(rowIndex + 1, Arrays.asList(conductors));
            fireTableRowsInserted(rowIndex + 1, rowIndex + CONDUCTORS);
        }
        fireTableCellUpdated(rowIndex, PAIR);
    }

    /**
     * Rows a cable file must have for the groups to open: the 9-row conductor pattern first (no group among them),
     * and every group spanning exactly 4 pairs and 9 wires (e.g. 17-20, 51-59), the rows it opens into.
     */
    static boolean validRows(Object[][] data) {
        if (data.length < CONDUCTORS) {
            return false;
        }
        for (int i = 0; i < data.length; i++) {
            if (!isGroup(data[i])) {
                continue;
            }
            String[] wires = String.valueOf(data[i][WIRE]).split("-");
            String[] pairs = String.valueOf(data[i][PAIR]).split("-");
            if (i < CONDUCTORS || wires.length != 2 || !wires[0].matches("\\d+") || !wires[1].matches("\\d+")
                    || Integer.parseInt(pairs[1]) - Integer.parseInt(pairs[0]) != CONDUCTORS / 2 - 1
                    || Integer.parseInt(wires[1]) - Integer.parseInt(wires[0]) != CONDUCTORS - 1) {
                return false;
            }
        }
        return true;
    }

    // The first 9 rows of the table are the conductor pattern (Azul/Preto ... Ciano/-).
    static Object[][] conductors(Object[] group, List<Object[]> pattern) {
        int firstPair = Integer.parseInt(String.valueOf(group[PAIR]).split("-")[0]);
        int firstWire = Integer.parseInt(String.valueOf(group[WIRE]).split("-")[0]);
        Object[][] result = new Object[CONDUCTORS][];
        for (int i = 0; i < CONDUCTORS; i++) {
            Object[] row = group.clone();
            // Indented under the group row.
            row[COLOR] = "   " + pattern.get(i)[COLOR];
            row[BW_COLOR] = pattern.get(i)[BW_COLOR];
            // The ninth conductor (Ciano) has no pair.
            row[PAIR] = i < CONDUCTORS - 1 ? String.valueOf(firstPair + i / 2) : "-";
            row[WIRE] = String.format("%02d", firstWire + i);
            result[i] = row;
        }
        return result;
    }
}
