package nmr5.ui;

import java.awt.Font;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import nmr5.Theme;

/**
 * A tab that is one table (Rust render_plain): optional title, the search row of Localizacao das UTRs, the table
 * filling the height left, the notes under it (one empty note line without notes, owner 20/11).
 */
final class TableTab extends JPanel {

    final DataTable table;
    private JTextField search;
    private JLabel active;

    TableTab(Main main, Main.Tab tab, String title, List<String> notes) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(Ui.pad(Ui.TAB_GAP, 0, 0, 0));
        if (title != null) {
            add(Ui.section(title));
            add(Ui.gap(8, BoxLayout.Y_AXIS));
        }
        if (tab == Main.Tab.RTU) {
            add(searchRow(main));
            add(Ui.gap(8, BoxLayout.Y_AXIS));
        }
        table = new DataTable(main, tab, true);
        add(table);
        add(Ui.gap(8, BoxLayout.Y_AXIS));
        String left = notes.isEmpty() ? "\u00a0" : notes.get(0);
        add(Ui.noteLine(left, notes.size() > 1 ? notes.get(1) : "", Theme.Palette::muted));
    }

    /**
     * Search of the Localizacao das UTRs tab: the field (with its clear button), "Filtro ativo" while it filters (its
     * room kept when hidden, so nothing moves) and "Ir", 8 px apart, above the table.
     */
    private JComponent searchRow(Main main) {
        search = Ui.field(new SearchField(), false);
        // Typing filters the rows; Enter marks the matching cells, as "Ir".
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                main.searchEdited();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                main.searchEdited();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
        search.addActionListener(e -> main.find());
        // Hidden in the window color while nothing filters, so its room stays and nothing moves.
        active = Ui.text("Filtro ativo", Ui.NOTE_PX, Font.PLAIN, p -> searchText().isBlank() ? p.bg() : p.text());
        JButton go = Ui.button("Ir", false);
        Ui.fixSize(go, 42, Ui.CONTROL_H);
        go.setMargin(new java.awt.Insets(5, 0, 5, 0));
        go.addActionListener(e -> main.find());
        JPanel row = Ui.box(BoxLayout.X_AXIS, search, Ui.gap(8, BoxLayout.X_AXIS), active, Ui.gap(8, BoxLayout.X_AXIS), go);
        // The field takes the width the others leave.
        search.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, Ui.CONTROL_H));
        return Ui.fixHeight(row, Ui.CONTROL_H);
    }

    /** "Buscar na tabela" while empty; with text, an "x" at the right end that empties it (Rust clearable input). */
    private static final class SearchField extends JTextField {
        private static final String PLACEHOLDER = "Buscar na tabela";
        private static final String CLEAR = "\u00d7";

        SearchField() {
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    if (!getText().isEmpty() && e.getX() >= getWidth() - getInsets().right) {
                        setText("");
                    }
                }
            });
        }

        @Override
        public java.awt.Insets getInsets() {
            // Room for the "x" (8 px before it, as the Rust pl_2).
            java.awt.Insets in = super.getInsets();
            return new java.awt.Insets(in.top, in.left, in.bottom, in.right + 16);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            java.awt.Graphics2D g2 = Ui.textGraphics(g);
            g2.setFont(getFont());
            g2.setColor(Ui.role(Theme.Palette::muted));
            java.awt.FontMetrics m = g2.getFontMetrics();
            int base = (getHeight() - m.getAscent() - m.getDescent()) / 2 + m.getAscent();
            if (getText().isEmpty()) {
                g2.drawString(PLACEHOLDER, getInsets().left, base);
            } else {
                g2.drawString(CLEAR, getWidth() - super.getInsets().right - m.stringWidth(CLEAR), base);
            }
            g2.dispose();
        }
    }

    String searchText() {
        return search == null ? "" : search.getText();
    }

    void typeSearch(String text) {
        search.setText(text);
    }

    void clearSearch() {
        if (search != null) {
            search.setText("");
        }
    }

    void refresh() {
        table.refresh();
    }
}
