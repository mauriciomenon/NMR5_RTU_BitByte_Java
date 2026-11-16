package rtu_location;

/*http://bosmeeuw.wordpress.com/2011/08/07/java-swing-automatically-resize-table-columns-to-their-contents/*/

import java.awt.Component;
import java.awt.FontMetrics;
import javax.swing.Icon;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

public class ColumnAutoSizer {
    public static void sizeColumnsToFit(JTable table) {
        sizeColumnsToFit(table, 5);
    }
 
    public static void sizeColumnsToFit(JTable table, int columnMargin) {
        JTableHeader tableHeader = table.getTableHeader();
 
        if(tableHeader == null) {
            // can't auto size a table without a header
            return;
        }
 
        int[] minWidths = new int[table.getColumnCount()];
        int[] maxWidths = new int[table.getColumnCount()];

        for(int columnIndex = 0; columnIndex < table.getColumnCount(); columnIndex++) {
            int headerWidth = headerWidth(table, columnIndex);

            minWidths[columnIndex] = headerWidth + columnMargin;
 
            int maxWidth = getMaximalRequiredColumnWidth(table, columnIndex, headerWidth);
 
            maxWidths[columnIndex] = Math.max(maxWidth, minWidths[columnIndex]) + columnMargin;
        }
 
        adjustMaximumWidths(table.getWidth(), minWidths, maxWidths);
 
        for(int i = 0; i < minWidths.length; i++) {
            if(minWidths[i] > 0) {
                table.getColumnModel().getColumn(i).setMinWidth(minWidths[i]);
            }
 
            if(maxWidths[i] > 0) {
                // The last column takes the free width of a wide window (no empty strip at the right).
                table.getColumnModel().getColumn(i).setMaxWidth(i == minWidths.length - 1 ? Integer.MAX_VALUE : maxWidths[i]);
                // Preferred width = content width: the table asks for room for every column (no cut).
                table.getColumnModel().getColumn(i).setPreferredWidth(maxWidths[i]);
                table.getColumnModel().getColumn(i).setWidth(maxWidths[i]);
            }
        }
    }

    /** Header as drawn (renderer insets included) plus room for the sort arrow shown after a click. */
    static int headerWidth(JTable table, int columnIndex) {
        TableColumn column = table.getColumnModel().getColumn(columnIndex);
        TableCellRenderer renderer = column.getHeaderRenderer() != null
            ? column.getHeaderRenderer() : table.getTableHeader().getDefaultRenderer();
        Component header = renderer.getTableCellRendererComponent(table, column.getHeaderValue(), false, false, -1,
            columnIndex);
        Icon arrow = UIManager.getIcon("Table.ascendingSortIcon");
        int arrowWidth = arrow == null ? 0 : arrow.getIconWidth() + 4;
        FontMetrics metrics = table.getTableHeader().getFontMetrics(table.getTableHeader().getFont());
        return Math.max(header.getPreferredSize().width, metrics.stringWidth(table.getColumnName(columnIndex)))
            + arrowWidth;
    }
 
    static void adjustMaximumWidths(int tableWidth, int[] minWidths, int[] maxWidths) {
        if(tableWidth <= 0) {
            return;
        }

        int totalWidth = sum(maxWidths);

        while(totalWidth > tableWidth) {
            int highestWidthIndex = findLargestReducibleIndex(minWidths, maxWidths);

            if(highestWidthIndex < 0) {
                return;
            }

            int reduction = Math.min(
                maxWidths[highestWidthIndex] - minWidths[highestWidthIndex],
                totalWidth - tableWidth);
            maxWidths[highestWidthIndex] -= reduction;
            totalWidth -= reduction;
        }
    }
 
    private static int getMaximalRequiredColumnWidth(JTable table, int columnIndex, int headerWidth) {
        int maxWidth = headerWidth;
 
        TableColumn column = table.getColumnModel().getColumn(columnIndex);
 
        TableCellRenderer cellRenderer = column.getCellRenderer();
 
        if(cellRenderer == null) {
            // The look and feel's renderer for the column class: same insets as the cells on screen.
            cellRenderer = table.getDefaultRenderer(table.getColumnClass(columnIndex));
        }
        if(cellRenderer == null) {
            cellRenderer = new DefaultTableCellRenderer();
        }
 
        for(int row = 0; row < table.getModel().getRowCount(); row++) {
            Component rendererComponent = cellRenderer.getTableCellRendererComponent(table,
                table.getModel().getValueAt(row, columnIndex),
                false,
                false,
                row,
                columnIndex);
 
            double valueWidth = rendererComponent.getPreferredSize().getWidth();
 
            maxWidth = (int) Math.max(maxWidth, valueWidth);
        }
 
        return maxWidth;
    }
 
    private static int findLargestReducibleIndex(int[] minWidths, int[] maxWidths) {
        int largestIndex = -1;
        int largestValue = 0;
 
        for(int i = 0; i < maxWidths.length; i++) {
            if(maxWidths[i] > minWidths[i] && maxWidths[i] > largestValue) {
                largestIndex = i;
                largestValue = maxWidths[i];
            }
        }
 
        return largestIndex;
    }
 
    private static int sum(int[] widths) {
        int sum = 0;
 
        for(int width : widths) {
            sum += width;
        }
 
        return sum;
    }
 
}
