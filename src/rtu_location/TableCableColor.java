
package rtu_location;       /* alterado de  http://docs.oracle.com/javase/tutorial/uiswing/components/table.html  */

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TableCableColor extends JPanel {

    public TableCableColor() {
        super(new BorderLayout());

        CableTableModel model = new CableTableModel(TableData.CABLE_COLOR_COLUMN_NAMES, TableData.CABLE_COLOR_DATA);
        JScrollPane pane = TablePanelSupport.createScrollPane(model, new Dimension(550, 700));
        JTable table = (JTable) pane.getViewport().getView();
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                toggle(table, model, table.rowAtPoint(event.getPoint()));
            }
        });
        // WHEN_FOCUSED wins over the table's own Enter binding (next row).
        table.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "toggleGroup");
        table.getInputMap().put(KeyStroke.getKeyStroke("SPACE"), "toggleGroup");
        table.getActionMap().put("toggleGroup", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                toggle(table, model, table.getSelectedRow());
            }
        });
        add(pane, BorderLayout.CENTER);
        JLabel hint = new JLabel("Linhas [+] (grupos Laranja e Violeta): clique, Enter ou Espaco abre os 9 fios.");
        hint.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(hint, BorderLayout.SOUTH);
    }

    private static void toggle(JTable table, CableTableModel model, int viewRow) {
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (!model.isGroup(modelRow)) {
            return;
        }
        model.toggle(modelRow);
        // Inserting rows clears the selection; keep it on the group so Enter/Space can close it again.
        int row = table.convertRowIndexToView(modelRow);
        table.setRowSelectionInterval(row, row);
    }
}
