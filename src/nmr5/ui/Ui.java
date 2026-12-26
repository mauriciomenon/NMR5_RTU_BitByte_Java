package nmr5.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.Scrollable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.JTextComponent;
import nmr5.App;
import nmr5.Data;
import nmr5.Theme;

/**
 * Screen helpers of the Rust main.rs (section, note line, legend, button, link, ENG hover text) and its layout
 * constants. Colors come from Theme.palette() when a component paints (Rust p()), never stored in a component.
 */
final class Ui {

    /** Font of every window and the text size the layout is measured in. */
    static final String FONT = "Segoe UI";
    static final int FONT_PX = 14;
    /** Owner 20/11: text under a table, legends, notes and status messages; the Pontos Digitais table one size below 14. */
    static final int NOTE_PX = 12;
    /** Space between the left and the right text of a note line. */
    static final int NOTE_GAP = 16;
    static final int RANGES_PX = 13;
    /** GPUI lines are 1.618 x the font size: 23 px for 14 px text, 19 for 12, 21 for 13. */
    static final int LINE_14 = 23;
    static final int LINE_12 = 19;
    static final int LINE_13 = 21;
    /** Buttons and fields: 4 px above and below a text line and a 1 px border. */
    static final int CONTROL_H = 33;
    /** Widest content of a tab; the Pontos Digitais tab also stops growing at MAX_TAB_H. */
    static final int MAX_W = 1240;
    static final int MAX_TAB_H = 680;
    /** Padding around the content and space between the tab strip and the first content of a tab. */
    static final int MARGIN = 16;
    static final int TAB_GAP = 24;
    /** One tab of a legend line. */
    static final int TAB_W = 32;
    /** Width of a calculator field; height of the small chart beside the Escala and Valor fields. */
    static final int FIELD_W = 140;
    static final int SMALL_CHART_H = 210;
    /** Converter line: width of its label and of each of its two fields. */
    static final int LABEL_W = 150;
    static final int RESULT_W = 170;
    /** Side of the color square of the cable table. */
    static final int SWATCH = 10;
    /** Hover text of every "ENG" (engineering units) label. */
    static final String ENG_TIP = "Unidades de Engenharia";

    private Ui() {
    }

    static Color color(int rgb) {
        return new Color(rgb);
    }

    static Color role(ToIntFunction<Theme.Palette> role) {
        return color(role.applyAsInt(Theme.palette()));
    }

    static Font font(int px, int style) {
        return new Font(FONT, style, px);
    }

    /** The semibold face of the app font (Rust FontWeight::SEMIBOLD). */
    static Font semibold(int px) {
        return new Font(FONT + " Semibold", Font.PLAIN, px);
    }

    /** A label whose text color is a role of the palette, read when it paints (null: the window text). */
    static JLabel label(String text, ToIntFunction<Theme.Palette> role) {
        JLabel label = new JLabel(text) {
            @Override
            public Color getForeground() {
                return role == null ? super.getForeground() : role(role);
            }
        };
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /** A text of `px` size in a GPUI line (1.618 x px high). */
    static JLabel text(String text, int px, int style, ToIntFunction<Theme.Palette> role) {
        JLabel label = label(text, role);
        label.setFont(font(px, style));
        fixHeight(label, px == NOTE_PX ? LINE_12 : px == RANGES_PX ? LINE_13 : LINE_14);
        return label;
    }

    static <T extends JComponent> T fixHeight(T c, int h) {
        Dimension pref = c.getPreferredSize();
        c.setPreferredSize(new Dimension(pref.width, h));
        c.setMinimumSize(new Dimension(0, h));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        return c;
    }

    static <T extends JComponent> T fixSize(T c, int w, int h) {
        Dimension size = new Dimension(w, h);
        c.setPreferredSize(size);
        c.setMinimumSize(size);
        c.setMaximumSize(size);
        return c;
    }

    /** Title of a block: bold, a line under it, 4 px above (Rust section). */
    static JComponent section(String title) {
        JLabel label = text(title, FONT_PX, Font.BOLD, null);
        label.setBorder(new Line(4, 0, 1, 0));
        fixHeight(label, 4 + LINE_14 + 1);
        return label;
    }

    /** A border of `top`, `left` px of space and a `bottom` px line in the palette's line color, read when painted. */
    static class Line implements Border {
        private final int top;
        private final int left;
        private final int bottom;
        private final int right;

        Line(int top, int left, int bottom, int right) {
            this.top = top;
            this.left = left;
            this.bottom = bottom;
            this.right = right;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            g.setColor(role(Theme.Palette::line));
            if (bottom > 0) {
                g.fillRect(x, y + h - bottom, w, bottom);
            }
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(top, left, bottom, right);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    /**
     * A box of components laid out along one axis, transparent, left aligned in its parent. Along a row the children
     * keep their width (glue takes the room left); a child that should grow is given its maximum width after.
     */
    static JPanel box(int axis, Component... children) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, axis));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component c : children) {
            if (axis == BoxLayout.X_AXIS && c instanceof JComponent j && !(c instanceof Box.Filler)) {
                rigid(j);
            }
            panel.add(c);
        }
        return panel;
    }

    /** The component keeps its preferred width in a row. */
    static <T extends JComponent> T rigid(T c) {
        c.setMaximumSize(new Dimension(c.getPreferredSize().width, c.getMaximumSize().height));
        return c;
    }

    static Component gap(int px, int axis) {
        return axis == BoxLayout.X_AXIS ? Box.createHorizontalStrut(px) : Box.createVerticalStrut(px);
    }

    /**
     * One note line under a block (owner 20/11): `left` at the left edge, `right` on the same line ending at the right
     * edge, in the note size and the `role` color. `right` breaks into more lines, still at the right, when it does not
     * fit.
     */
    static JComponent noteLine(String left, String right, ToIntFunction<Theme.Palette> role) {
        JLabel l = text(left, NOTE_PX, Font.PLAIN, role);
        JLabel r = text(right, NOTE_PX, Font.PLAIN, role);
        r.setHorizontalAlignment(JLabel.RIGHT);
        JPanel line = new JPanel(new BorderLayout(NOTE_GAP, 0)) {
            @Override
            public void setBounds(int x, int y, int width, int height) {
                super.setBounds(x, y, width, height);
                List<String> lines = wrap(right, width - l.getPreferredSize().width - NOTE_GAP,
                    s -> textWidth(r, s, NOTE_PX, Font.PLAIN));
                String shown = lines.size() < 2 ? right
                    : "<html><div align='right'>" + String.join("<br>", lines) + "</div></html>";
                if (width > 0 && !shown.equals(r.getText())) {
                    r.setText(shown);
                    fixHeight(this, lines.size() * LINE_12);
                    revalidate();
                }
            }
        };
        line.setOpaque(false);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        line.add(l, BorderLayout.WEST);
        line.add(r, BorderLayout.CENTER);
        return fixHeight(line, LINE_12);
    }

    /** `text` broken at spaces into lines of at most `room` px; a word wider than that has its own line. */
    static List<String> wrap(String text, int room, ToIntFunction<String> width) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : text.split(" ")) {
            String longer = line.isEmpty() ? word : line + " " + word;
            if (line.isEmpty() || width.applyAsInt(longer) <= room) {
                line = longer;
            } else {
                lines.add(line);
                line = word;
            }
        }
        lines.add(line);
        return lines;
    }

    /** One legend line under a table, in the note size: `left`, `tabs` tabs of space, `right`. */
    static JComponent legend(JComponent left, double tabs, String right) {
        JPanel line = box(BoxLayout.X_AXIS, left, gap((int) Math.round(tabs * TAB_W), BoxLayout.X_AXIS),
            text(right, NOTE_PX, Font.PLAIN, null), Box.createHorizontalGlue());
        return fixHeight(line, LINE_12);
    }

    /** A button 33 px high; `primary`: filled with the primary color (Converter, OK). */
    static JButton button(String label, boolean primary) {
        JButton button = new JButton(label);
        button.putClientProperty(Look.PRIMARY, primary);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return fixHeight(button, CONTROL_H);
    }

    /** An option of the calculator, filled while chosen (Look.Button fills a selected toggle). */
    static JToggleButton segment(String label) {
        JToggleButton button = new JToggleButton(label);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return fixHeight(button, CONTROL_H);
    }

    /** `text` in the link color of the theme, opening `url` in the browser. */
    static JLabel link(String text, String url) {
        JLabel link = new JLabel(text) {
            @Override
            public Color getForeground() {
                return role(Theme.Palette::accent);
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                FontMetrics m = g.getFontMetrics();
                int base = (getHeight() + m.getAscent() - m.getDescent()) / 2 + 1;
                g.drawLine(0, base, m.stringWidth(getText()), base);
            }
        };
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                browse(URI.create(url));
            }
        });
        return link;
    }

    /** Opens an address in the default browser; a failure shows it, to be opened by hand. */
    static void browse(URI uri) {
        try {
            Desktop.getDesktop().browse(uri);
        } catch (Exception e) {
            App.log("---- navegador: " + uri + ": " + e);
            warn("N\u00e3o foi poss\u00edvel abrir o navegador:\n" + uri);
        }
    }

    /** A short message with OK over the window in use: something the user asked for was not done. */
    static void warn(String message) {
        JOptionPane.showMessageDialog(KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow(), message,
            App.APP_SHORT_NAME, JOptionPane.PLAIN_MESSAGE);
    }

    /** "Unidades de Engenharia" over every label or header holding "ENG". */
    static <T extends JComponent> T engTip(T c, String text) {
        if (text.contains("ENG")) {
            c.setToolTipText(ENG_TIP);
        }
        return c;
    }

    /** A text field 33 px high; `strong`: result box, border twice as thick. */
    static JTextField field(boolean strong) {
        return field(new JTextField(), strong);
    }

    static <T extends JTextField> T field(T field, boolean strong) {
        field.putClientProperty(Look.STRONG, strong);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                // A field reached by Tab shows its text selected, as in Qt and the Rust app: typing replaces it.
                if (e.getCause() == java.awt.event.FocusEvent.Cause.TRAVERSAL_FORWARD
                        || e.getCause() == java.awt.event.FocusEvent.Cause.TRAVERSAL_BACKWARD) {
                    field.selectAll();
                }
                field.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                // The border takes the focus color only while focused.
                field.repaint();
            }
        });
        // Ctrl+C goes to Editar > Copiar, which copies the selection or, without one, the whole text.
        field.getInputMap().put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_C,
            java.awt.event.InputEvent.CTRL_DOWN_MASK), "none");
        copyMenu(field);
        return fixHeight(field, CONTROL_H);
    }

    /** Right click on a text field: only "Copiar valor" (the selection, or the whole text). */
    static void copyMenu(JTextComponent field) {
        field.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                show(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                show(e);
            }

            private void show(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    String selected = field.getSelectedText();
                    String text = selected == null || selected.isEmpty() ? field.getText() : selected;
                    JPopupMenu menu = new JPopupMenu();
                    menu.add(copyItem(Data.COPY_VALUE, text));
                    menu.show(field, e.getX(), e.getY());
                }
            }
        });
    }

    /** A menu entry that puts `text` on the clipboard. */
    static JMenuItem copyItem(String label, String text) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(e -> Main.copy(text));
        return item;
    }

    /** Sizes `frame` for a content of w x h px, no larger than the screen without its taskbar. */
    static void pack(JFrame frame, int w, int h) {
        frame.getRootPane().setPreferredSize(new Dimension(w, h));
        frame.pack();
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setSize(Math.min(frame.getWidth(), area.width), Math.min(frame.getHeight(), area.height));
    }

    /**
     * `page` as high as its room; it scrolls only where that is lower than its content (small screens), with the wheel
     * and the keys, without a visible bar (as the tables, owner 23/11).
     */
    static JScrollPane scrolled(JComponent page) {
        JScrollPane scroll = new JScrollPane(new Page(page));
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        scroll.setBorder(pad(0, 0, 0, 0));
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    private static final class Page extends JPanel implements Scrollable {
        Page(JComponent page) {
            super(new BorderLayout());
            setOpaque(false);
            add(page);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return CONTROL_H;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return visible.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent().getHeight() >= getPreferredSize().height;
        }
    }

    /**
     * Shows a window. Capture scripts run with -Dnmr5.capture=true: the windows then open without taking the focus
     * from whoever is using the machine.
     */
    static void show(java.awt.Window window) {
        window.setAutoRequestFocus(!Boolean.getBoolean("nmr5.capture"));
        window.setVisible(true);
    }

    /** A copy of `g` that draws text as Swing does (the desktop antialiasing of the system). */
    static java.awt.Graphics2D textGraphics(Graphics g) {
        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
        Object hints = java.awt.Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
        if (hints instanceof Map<?, ?> map) {
            g2.addRenderingHints(map);
        } else {
            g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
        return g2;
    }

    /** Width of `text` in the app font at `px`, measured as Swing draws it. */
    static int textWidth(Component c, String text, int px, int style) {
        return c.getFontMetrics(font(px, style)).stringWidth(text);
    }

    /**
     * Lays out the content centered, at most `max` px wide, with `pad` px around it (Rust max_w + p_4): the last child
     * fills that area; an earlier one (painted over it, the theme square) sits at its top right at its own size.
     */
    static final class Centered implements LayoutManager {
        private final int max;
        private final int pad;

        Centered(int max, int pad) {
            this.max = max;
            this.pad = pad;
        }

        @Override
        public void layoutContainer(Container parent) {
            int n = parent.getComponentCount();
            if (n == 0) {
                return;
            }
            int w = Math.min(parent.getWidth(), max) - 2 * pad;
            int x = (parent.getWidth() - w) / 2;
            parent.getComponent(n - 1).setBounds(x, pad, w, parent.getHeight() - 2 * pad);
            for (int i = 0; i < n - 1; i++) {
                Dimension size = parent.getComponent(i).getPreferredSize();
                parent.getComponent(i).setBounds(x + w - size.width, pad, size.width, size.height);
            }
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            return new Dimension(max, 0);
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return new Dimension(0, 0);
        }

        @Override
        public void addLayoutComponent(String name, Component comp) {
        }

        @Override
        public void removeLayoutComponent(Component comp) {
        }
    }

    static EmptyBorder pad(int top, int left, int bottom, int right) {
        return new EmptyBorder(top, left, bottom, right);
    }
}
