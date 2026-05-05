package rtu_location;

import java.awt.Dimension;
import javax.swing.JScrollPane;
import javax.swing.JTable;

final class TablePanelSupport {

    static JScrollPane createScrollPane(StaticTableModel model, Dimension viewportSize) {
        JTable table = new JTable(model);
        table.setPreferredScrollableViewportSize(viewportSize);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        ColumnAutoSizer.sizeColumnsToFit(table);
        return new JScrollPane(table);
    }

    private TablePanelSupport() {
    }
}
