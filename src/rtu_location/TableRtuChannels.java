package rtu_location;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;

/** Channel and protocol of each UTR. Opened only from the menu (Tabelas > Canais e protocolos). */
public class TableRtuChannels extends JPanel {

    public static final String TITLE = "Canais e protocolos das UTRs";

    public TableRtuChannels() {
        super(new BorderLayout());

        JScrollPane pane = TablePanelSupport.createScrollPane(
            new StaticTableModel(TableData.RTU_CHANNEL_COLUMN_NAMES, TableData.RTU_CHANNEL_DATA),
            new Dimension(900, 700));
        add(TablePanelSupport.createSearchBar(pane), BorderLayout.NORTH);
        add(pane, BorderLayout.CENTER);
        // html wraps the note to the panel width.
        JLabel note = new JLabel("<html>" + TableData.RTU_CHANNEL_NOTE + "</html>");
        note.setName("rtuChannelNote");
        note.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(note, BorderLayout.SOUTH);
    }
}
