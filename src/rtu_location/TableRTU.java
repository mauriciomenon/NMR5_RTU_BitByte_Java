package rtu_location;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;

public class TableRTU extends JPanel {

    public TableRTU() {
        super(new BorderLayout());

        add(TablePanelSupport.createScrollPane(
            new StaticTableModel(TableData.RTU_COLUMN_NAMES, TableData.RTU_DATA),
            new Dimension(650, 1050)), BorderLayout.CENTER);
        // html wraps the note to the panel width.
        JLabel note = new JLabel("<html>" + TableData.RTU_TABLE_NOTE + "</html>");
        note.setName("rtuTableNote");
        note.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(note, BorderLayout.SOUTH);
    }

}
