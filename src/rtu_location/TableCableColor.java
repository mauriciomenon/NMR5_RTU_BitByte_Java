
package rtu_location;       /* alterado de  http://docs.oracle.com/javase/tutorial/uiswing/components/table.html  */

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TableCableColor extends JPanel {

    public static final String TITLE = "Cores de Fios (6006-DC-7199-E R1)";
    static final String GROUP_TOOLTIP = "Clique (ou Enter/Espaco) para abrir ou fechar os 9 condutores do grupo";

    public TableCableColor() {
        super(new BorderLayout());

        CableTableModel model = new CableTableModel(TableData.CABLE_COLOR_COLUMN_NAMES, TableData.cableRows());
        JScrollPane pane = TablePanelSupport.createScrollPane(model, new Dimension(550, 700));
        JTable table = (JTable) pane.getViewport().getView();
        table.setRowSorter(model.createSorter());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                // The right click opens the copy menu and the double click copies: neither toggles the group.
                if (!SwingUtilities.isRightMouseButton(event) && event.getClickCount() == 1) {
                    toggle(table, model, table.rowAtPoint(event.getPoint()));
                }
            }
        });
        table.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                boolean group = row >= 0 && model.isGroup(table.convertRowIndexToModel(row));
                table.setCursor(Cursor.getPredefinedCursor(group ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                table.setToolTipText(group ? GROUP_TOOLTIP : null);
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
        add(TablePanelSupport.createSearchBar(pane), BorderLayout.NORTH);
        add(pane, BorderLayout.CENTER);
        JLabel hint = new JLabel("Grupos Laranja e Violeta: clique na linha (ou Enter/Espaco) abre e fecha os 9 condutores."
            + " Duplo clique copia o valor.");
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
        if (row < 0) {
            return;
        }
        table.setRowSelectionInterval(row, row);
    }
}
