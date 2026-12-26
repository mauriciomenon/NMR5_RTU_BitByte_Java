package nmr5.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import nmr5.Analog;
import nmr5.Bitbyte;
import nmr5.Data;
import nmr5.Layout;
import nmr5.Theme;

/**
 * The table of a tab (Rust table_view): rows built from Main.table() at every change, column widths of
 * Layout.fitWidths, alignment by the kind of the cells, screen marks (group arrow, "*") only in the drawing, found
 * text, swatches, S_F and italic d, right-click copy menus. Selection is Main's (one cell or the whole table).
 */
final class DataTable extends JScrollPane {

    private final Main main;
    final Main.Tab tab;
    private final JTable table;
    private Main.Shown shown = Main.Shown.of(List.of(), List.of());
    /** Cells as drawn: with the open/close mark of a cable group and the "*" of an IEC 104 channel. */
    private List<List<String>> drawn = List.of();
    private List<Layout.Col> cols = List.of();
    /** Width of the left side of the widest equation (Pontos Digitais), so every "=" is at one place. */
    private int equationLeft;
    private final int px;
    private final int rowHeight;

    DataTable(Main main, Main.Tab tab, boolean scroll) {
        this.main = main;
        this.tab = tab;
        px = tab == Main.Tab.BITBYTE ? Ui.RANGES_PX : Ui.FONT_PX;
        // A text line plus 4 px above and below, and the line between rows (Rust 32 px rows, 30 px at 13 px).
        rowHeight = (px == Ui.RANGES_PX ? Ui.LINE_13 : Ui.LINE_14) + 9;
        table = new JTable(new Model()) {
            @Override
            public void doLayout() {
                fitColumns();
                super.doLayout();
            }

            @Override
            public String getToolTipText(MouseEvent e) {
                return rowTip(rowAtPoint(e.getPoint()));
            }

            @Override
            public boolean getScrollableTracksViewportWidth() {
                return true;
            }

            @Override
            public void updateUI() {
                super.updateUI();
                // No table keys of Swing (copy, select all, Enter, arrows), also after a theme change: Editar and its
                // keys copy as the Rust app.
                for (int when : new int[] {JComponent.WHEN_FOCUSED, JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT}) {
                    getInputMap(when).setParent(null);
                }
            }
        };
        // Tab leaves the table, as any component: JTable keeps it for its cells, whose keys are out (above).
        table.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        table.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(rowHeight);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setRowSelectionAllowed(false);
        table.setDefaultRenderer(Object.class, new Cell(false));
        table.getTableHeader().setDefaultRenderer(new Cell(true));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(false);
        if (tab == Main.Tab.CABLES) {
            // Enter and Espaco open or close the group of the row last clicked.
            for (int key : new int[] {KeyEvent.VK_ENTER, KeyEvent.VK_SPACE}) {
                table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key, 0), "group");
            }
            table.getActionMap().put("group", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Integer row = main.currentCable;
                    if (row != null && row < shown.groups().size() && shown.groups().get(row) != null) {
                        main.toggleGroup(shown.groups().get(row));
                    }
                }
            });
        }
        MouseAdapter cells = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0 || col < 0) {
                    return;
                }
                main.selectCell(tab, row, col, table);
                if (e.isPopupTrigger() || javax.swing.SwingUtilities.isRightMouseButton(e)) {
                    cellMenu(row, col).show(table, e.getX(), e.getY());
                } else if (e.getClickCount() >= 2) {
                    // A double click copies the cell.
                    Main.copy(main.cellText(tab, row, col));
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                // A double click (it also copies the cell) toggles once, not open and closed again.
                if (e.getClickCount() == 1 && javax.swing.SwingUtilities.isLeftMouseButton(e) && row >= 0
                        && row < shown.groups().size() && shown.groups().get(row) != null) {
                    main.toggleGroup(shown.groups().get(row));
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                boolean group = row >= 0 && row < shown.groups().size() && shown.groups().get(row) != null;
                table.setCursor(Cursor.getPredefinedCursor(group ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        };
        table.addMouseListener(cells);
        table.addMouseMotionListener(cells);
        JTableHeader header = table.getTableHeader();
        header.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (javax.swing.SwingUtilities.isRightMouseButton(e)) {
                    JPopupMenu menu = new JPopupMenu();
                    menu.add(Ui.copyItem(Data.COPY_HEADER, Data.tsv(List.of(shown.headers()))));
                    menu.add(Ui.copyItem(Data.COPY_TABLE, shown.tsv()));
                    menu.show(header, e.getX(), e.getY());
                } else {
                    int col = header.columnAtPoint(e.getPoint());
                    if (col >= 0) {
                        main.sortBy(tab, col);
                    }
                }
            }
        });
        setViewportView(table);
        setBorder(new Outline());
        setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        // No visible scroll bar (owner 23/11); the wheel and the keys still scroll (a 0 px bar keeps them working).
        getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        getVerticalScrollBar().setUnitIncrement(rowHeight);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        if (!scroll) {
            setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
            setWheelScrollingEnabled(false);
        }
    }

    /** A table that does not scroll gives the wheel to the page it is in (JScrollPane would swallow it). */
    @Override
    protected void processMouseWheelEvent(MouseWheelEvent e) {
        if (isWheelScrollingEnabled()) {
            super.processMouseWheelEvent(e);
        } else {
            Component page = SwingUtilities.getAncestorOfClass(JScrollPane.class, this);
            page.dispatchEvent(SwingUtilities.convertMouseEvent(this, e, page));
        }
    }

    /** The 1 px table border in the line color of the theme on screen. */
    static final class Outline implements Border {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            g.setColor(Ui.role(Theme.Palette::line));
            g.drawRect(x, y, w - 1, h - 1);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }

        @Override
        public boolean isBorderOpaque() {
            return true;
        }
    }

    private final class Model extends AbstractTableModel {
        @Override
        public int getRowCount() {
            return drawn.size();
        }

        @Override
        public int getColumnCount() {
            return shown.headers().size();
        }

        @Override
        public String getColumnName(int col) {
            return shown.headers().get(col);
        }

        @Override
        public Object getValueAt(int row, int col) {
            return drawn.get(row).get(col);
        }
    }

    /** Reads the table again from Main (rows, marks, widths) and repaints it. */
    void refresh() {
        Main.Shown next = main.table(tab);
        boolean sameShape = next.headers().equals(shown.headers());
        main.selection = Main.kept(main.selection, tab, shown, next);
        shown = next;
        List<List<String>> rows = new ArrayList<>();
        for (int n = 0; n < shown.rows().size(); n++) {
            List<String> row = new ArrayList<>(shown.rows().get(n));
            Integer group = shown.groups().get(n);
            if (group != null) {
                // Open/close mark on the pair number of a Laranja/Violeta group.
                String mark = main.openGroups.contains(group) ? Data.CABLE_GROUP_OPEN : Data.CABLE_GROUP_CLOSED;
                row.set(Data.CABLE_PAIR, mark + " " + row.get(Data.CABLE_PAIR));
            }
            if (shown.addresses().get(n) != null) {
                // "*" on the IEC 104 UTRs, explained by the note under the table (screen only, not copied).
                row.set(0, row.get(0) + Data.NOTE_MARK);
            }
            rows.add(row);
        }
        drawn = rows;
        List<Layout.Col> widths = new ArrayList<>(Layout.columnWidths(shown.headers(), drawn));
        // The calculator table follows the ranges table (label left, values centered); the UTR, channel and cable
        // tables are centered throughout.
        for (int c = 0; c < widths.size(); c++) {
            boolean center = switch (tab) {
                case ANALOG -> c > 0;
                case RTU, CHANNELS, CABLES -> true;
                case BITBYTE -> widths.get(c).align() == Data.Align.CENTER;
            };
            widths.set(c, new Layout.Col(widths.get(c).width(), center ? Data.Align.CENTER : Data.Align.LEFT));
        }
        cols = widths;
        equationLeft = 0;
        if (tab == Main.Tab.BITBYTE) {
            for (List<String> r : drawn) {
                String rule = r.get(Bitbyte.EQUATION);
                int at = rule.indexOf(" = ");
                if (at >= 0) {
                    equationLeft = Math.max(equationLeft, Ui.textWidth(this, rule.substring(0, at), px, Font.PLAIN));
                }
            }
        }
        if (sameShape) {
            ((AbstractTableModel) table.getModel()).fireTableDataChanged();
        } else {
            ((AbstractTableModel) table.getModel()).fireTableStructureChanged();
        }
        table.getTableHeader().setPreferredSize(new Dimension(0, rowHeight));
        // The lines between rows and the room under the last row, in the theme on screen.
        table.setGridColor(Ui.role(Theme.Palette::line));
        table.setBackground(Ui.role(Theme.Palette::table));
        getViewport().setBackground(Ui.role(Theme.Palette::table));
        if (getVerticalScrollBarPolicy() == ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER) {
            Ui.fixHeight(this, rowHeight * (drawn.size() + 1) + 2);
        }
        revalidate();
        repaint();
    }

    /** Column widths of fitWidths in the width inside the border, rounded so they add up exactly. */
    private void fitColumns() {
        int total = getViewport().getWidth();
        if (total <= 0 || cols.size() != table.getColumnCount()) {
            return;
        }
        double[] fit = Layout.fitWidths(cols.stream().mapToDouble(Layout.Col::width).toArray(), total);
        double edge = 0;
        int used = 0;
        for (int c = 0; c < fit.length; c++) {
            edge += fit[c];
            int w = (int) Math.round(edge) - used;
            used += w;
            TableColumn column = table.getColumnModel().getColumn(c);
            column.setMinWidth(0);
            column.setMaxWidth(Integer.MAX_VALUE);
            column.setPreferredWidth(w);
            column.setWidth(w);
        }
    }

    private String rowTip(int row) {
        if (row < 0 || row >= drawn.size()) {
            return null;
        }
        Integer group = shown.groups().get(row);
        if (group != null) {
            return Data.CABLE_GROUP_TIPS.get(main.openGroups.contains(group) ? 1 : 0);
        }
        Data.Address address = shown.addresses().get(row);
        return address == null ? null : Data.channelTip(address);
    }

    /** Right click on a cell: the menu copies the cell, its row or the table (and the IP and port of an IEC 104 row). */
    private JPopupMenu cellMenu(int row, int col) {
        List<String> cells = shown.rows().get(row);
        JPopupMenu menu = new JPopupMenu();
        menu.add(Ui.copyItem(Data.COPY_VALUE, col < cells.size() ? cells.get(col) : ""));
        menu.add(Ui.copyItem(Data.COPY_ROW, Data.tsv(List.of(cells))));
        menu.add(Ui.copyItem(Data.COPY_TABLE, shown.tsv()));
        Data.Address address = shown.addresses().get(row);
        if (address != null) {
            // Owner 26/11: a separator before Copiar IP e porta, as the Python 2.0.0 menu.
            menu.addSeparator();
            menu.add(Ui.copyItem(Data.COPY_ADDRESS, address.ip() + ":" + address.port()));
        }
        return menu;
    }

    /** Width of a color block of column `col` of the cable table: square, gap and the longest color name. */
    private int colorBlock(int col) {
        int widest = 0;
        for (List<String> r : drawn) {
            if (Data.colorSwatch(r.get(col)) != null) {
                widest = Math.max(widest, Ui.textWidth(this, r.get(col), px, Font.PLAIN));
            }
        }
        return Ui.SWATCH + 8 + widest;
    }

    /** Draws one cell or header: background, text by its kind (plain, math, equation, color), all from the palette. */
    private final class Cell extends JComponent implements TableCellRenderer {
        private final boolean header;
        private String text = "";
        private int row;
        private int col;

        Cell(boolean header) {
            this.header = header;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row,
                                                       int col) {
            this.text = String.valueOf(value);
            this.row = row;
            this.col = col;
            if (header) {
                Data.Sort sort = main.sorts.get(tab);
                if (sort != null && sort.col() == col) {
                    // The sorted column shows its direction beside the title (the width comes from the title alone).
                    this.text += sort.descending() ? " \u25be" : " \u25b4";
                }
                setToolTipText(shown.headers().get(col).contains("ENG") ? Ui.ENG_TIP : null);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Ui.textGraphics(g0);
            Theme.Palette p = Theme.palette();
            Main.Selection s = main.selection;
            boolean all = s != null && s.tab() == tab && s.row() < 0;
            boolean picked = !header && s != null && s.tab() == tab && s.row() == row && s.col() == col;
            boolean found = !header && tab == Main.Tab.RTU && main.found.contains(new Data.Cell(row, col));
            int bg = header ? p.header() : (all && !header) || picked ? p.selected()
                : row % 2 == 1 ? p.tableAlt() : p.table();
            int fg = header ? p.headerText() : (all || picked) ? p.selectedText() : found ? p.found() : p.text();
            g.setColor(Ui.color(bg));
            g.fillRect(0, 0, getWidth(), getHeight());
            if (header) {
                g.setColor(Ui.color(p.line()));
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
            boolean bold = header || tab == Main.Tab.ANALOG && drawn.get(row).get(0).startsWith(Analog.CURRENT_ROW);
            Font font = Ui.font(px, bold ? Font.BOLD : Font.PLAIN);
            g.setFont(font);
            g.setColor(Ui.color(fg));
            FontMetrics m = g.getFontMetrics();
            int h = header ? getHeight() - 1 : getHeight();
            int base = (h - m.getAscent() - m.getDescent()) / 2 + m.getAscent();
            boolean center = col < cols.size() && cols.get(col).align() == Data.Align.CENTER;
            int inner = getWidth() - 24;
            Integer swatch = !header && tab == Main.Tab.CABLES && Data.CABLE_COLOR_COLUMNS.contains(col)
                ? Data.colorSwatch(text) : null;
            if (!header && tab == Main.Tab.BITBYTE && col == Bitbyte.EQUATION && text.contains(" = ")) {
                // Every "=" in the column at one place: the left side right aligned in the width of the widest.
                int at = text.indexOf(" = ");
                String left = text.substring(0, at);
                int x = 12 + equationLeft - m.stringWidth(left);
                g.drawString(left, x, base);
                x = 12 + equationLeft + 4;
                g.drawString("=", x, base);
                MathText.draw(g, text.substring(at + 3), x + m.stringWidth("=") + 4, base, px, true);
            } else if (swatch != null) {
                // Square and name form one block as wide as the longest name of the column, centered in the cell.
                int block = colorBlock(col);
                int x = (getWidth() - block) / 2;
                int top = (h - Ui.SWATCH) / 2;
                Graphics2D sq = (Graphics2D) g.create();
                sq.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                sq.setColor(Ui.color(swatch));
                sq.fillRoundRect(x, top, Ui.SWATCH, Ui.SWATCH, 4, 4);
                sq.setColor(Ui.color(p.line()));
                sq.drawRoundRect(x, top, Ui.SWATCH - 1, Ui.SWATCH - 1, 4, 4);
                sq.dispose();
                g.drawString(text, x + Ui.SWATCH + 8, base);
            } else if (text.contains("S_F")) {
                // S_F is only in the Pontos Digitais table.
                int w = MathText.draw(g, text, 0, base, px, false);
                MathText.draw(g, text, center ? 12 + (inner - w) / 2 : 12, base, px, true);
            } else {
                int w = m.stringWidth(text);
                g.drawString(text, center ? 12 + (inner - w) / 2 : 12, base);
            }
            g.dispose();
        }
    }

    JTable table() {
        return table;
    }
}
