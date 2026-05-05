
package rtu_location;       /* alterado de  http://docs.oracle.com/javase/tutorial/uiswing/components/table.html  */

import javax.swing.JPanel; 
import java.awt.Dimension;
import java.awt.GridLayout;
 
public class TableCableColor extends JPanel {

    public TableCableColor() {
        super(new GridLayout(1,0));
 
        add(TablePanelSupport.createScrollPane(
            new StaticTableModel(TableData.CABLE_COLOR_COLUMN_NAMES, TableData.CABLE_COLOR_DATA),
            new Dimension(550, 700)));
    }
}
