package rtu_location;

import javax.swing.table.AbstractTableModel;

class StaticTableModel extends AbstractTableModel {

    private final String[] columnNames;
    private final Object[][] data;

    StaticTableModel(String[] columnNames, Object[][] data) {
        this.columnNames = columnNames;
        this.data = data;
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public int getRowCount() {
        return data.length;
    }

    @Override
    public String getColumnName(int columnIndex) {
        return columnNames[columnIndex];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return data[rowIndex][columnIndex];
    }

    /** Value the copy actions put on the clipboard; the shown value unless a model decorates it. */
    Object copyValueAt(int rowIndex, int columnIndex) {
        return getValueAt(rowIndex, columnIndex);
    }

    /** Extra texts the search also looks at for this row (e.g. the conductors of a closed cable group). */
    java.util.List<Object> hiddenSearchValues(int rowIndex) {
        return java.util.List.of();
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (getRowCount() == 0) {
            return Object.class;
        }

        Object value = getValueAt(0, columnIndex);
        if (value == null) {
            return Object.class;
        }
        return value.getClass();
    }
}
