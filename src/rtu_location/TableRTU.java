package rtu_location;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.GridLayout;

public class TableRTU extends JPanel {

    public TableRTU() {
        super(new GridLayout(1, 0));

        add(TablePanelSupport.createScrollPane(
            new StaticTableModel(TableData.RTU_COLUMN_NAMES, TableData.RTU_DATA),
            new Dimension(650, 1050)));
    }

}
