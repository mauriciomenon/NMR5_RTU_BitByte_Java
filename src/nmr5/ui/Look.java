package nmr5.ui;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicBorders;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.metal.MetalLookAndFeel;
import nmr5.App;
import nmr5.Theme;

/**
 * The look of the Rust app with what Swing brings (no dependency, the package stays GPL v2): Metal without its
 * gradients, bold fonts and 3D borders, the palette roles in its keys, and the buttons, tabs and field borders drawn
 * here (flat, 1 px line, 2 px radius). Colors are read from Theme.palette() when a component paints.
 */
final class Look {

    /** Client properties: a button filled with the primary color; a result field with a 2 px border; a button in the
     *  colors of the default (light) theme, as the guide page. */
    static final String PRIMARY = "nmr5.primary";
    static final String STRONG = "nmr5.strong";
    static final String LIGHT = "nmr5.light";

    private Look() {
    }

    private static ColorUIResource c(int rgb) {
        return new ColorUIResource(rgb);
    }

    private static void put(int rgb, String... keys) {
        for (String key : keys) {
            UIManager.put(key, c(rgb));
        }
    }

    /** Shows Theme.palette() in every window. */
    static void apply() {
        if (!(UIManager.getLookAndFeel() instanceof MetalLookAndFeel)) {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            try {
                UIManager.setLookAndFeel(new MetalLookAndFeel());
            } catch (UnsupportedLookAndFeelException e) {
                App.log("---- visual: " + e);
            }
        }
        // The app font, 14 px, in every component (Metal names some keys "...Font", others "...font").
        FontUIResource font = new FontUIResource(Ui.FONT, Font.PLAIN, Ui.FONT_PX);
        for (Object key : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (key instanceof String k && k.toLowerCase(Locale.ROOT).endsWith("font")) {
                UIManager.put(k, font);
            }
        }
        Theme.Palette p = Theme.palette();
        put(p.bg(), "Panel.background", "TabbedPane.background", "ScrollPane.background", "Viewport.background",
            "OptionPane.background");
        put(p.text(), "Label.foreground", "Button.foreground", "ToggleButton.foreground", "TextField.foreground",
            "TextField.caretForeground", "TextField.inactiveForeground", "TextField.selectionForeground",
            "TextArea.foreground", "TabbedPane.foreground", "Table.foreground", "TableHeader.foreground",
            "MenuBar.foreground", "Menu.foreground", "MenuItem.foreground", "RadioButtonMenuItem.foreground",
            "Menu.selectionForeground", "MenuItem.selectionForeground", "RadioButtonMenuItem.selectionForeground",
            "ToolTip.foreground", "OptionPane.messageForeground");
        put(p.menu(), "MenuBar.background", "Menu.background", "MenuItem.background", "RadioButtonMenuItem.background",
            "PopupMenu.background", "Separator.background", "ToolTip.background");
        put(p.hover(), "MenuItem.selectionBackground", "RadioButtonMenuItem.selectionBackground");
        put(p.selected(), "Menu.selectionBackground", "TextField.selectionBackground", "TextArea.selectionBackground");
        put(p.muted(), "MenuItem.acceleratorForeground", "MenuItem.acceleratorSelectionForeground",
            "RadioButtonMenuItem.acceleratorForeground", "RadioButtonMenuItem.acceleratorSelectionForeground",
            "MenuItem.disabledForeground");
        put(p.line(), "Separator.foreground", "Table.gridColor");
        put(p.field(), "TextField.background");
        put(p.fieldRo(), "TextField.inactiveBackground");
        put(p.table(), "Table.background");
        put(p.header(), "TableHeader.background");
        // Menu bar: 28 px titles 12 px around their names, the first 8 px from the edge, a 1 px line under them.
        UIManager.put("MenuBar.border", new BorderUIResource(new Line(0, 8, 1, 0)));
        // Menu entries flat (no Metal 3D box): the margin is the whole border. Swing puts 4 px before every name, so
        // 8 + 4 = the Rust 12 px; titles of the bar 28 px high, rows of an open menu 31 px (measured on screen).
        for (String key : new String[] {"Menu", "MenuItem", "RadioButtonMenuItem"}) {
            UIManager.put(key + ".border", new BorderUIResource(new BasicBorders.MarginBorder()));
            UIManager.put(key + ".margin", key.equals("Menu") ? new InsetsUIResource(4, 8, 4, 12)
                : new InsetsUIResource(5, 8, 5, 12));
        }
        // The Basic menu bar: Metal's paints a gradient whenever its color comes from the look and feel.
        UIManager.put("MenuBarUI", "javax.swing.plaf.basic.BasicMenuBarUI");
        UIManager.put("MenuItemUI", Item.class.getName());
        UIManager.put(Item.class.getName(), Item.class);
        UIManager.put("PopupMenuUI", Popup.class.getName());
        UIManager.put(Popup.class.getName(), Popup.class);
        UIManager.put("MenuItem.checkIcon", null);
        UIManager.put("Menu.checkIcon", null);
        UIManager.put("RadioButtonMenuItem.checkIcon", new Check());
        UIManager.put("MenuItem.acceleratorDelimiter", "+");
        // An open menu starts under the line of the bar; a submenu beside its menu, level with its top.
        UIManager.put("Menu.menuPopupOffsetX", 0);
        UIManager.put("Menu.menuPopupOffsetY", 1);
        UIManager.put("Menu.submenuPopupOffsetX", -1);
        UIManager.put("Menu.submenuPopupOffsetY", -5);
        UIManager.put("PopupMenu.border", new BorderUIResource(BorderFactory.createCompoundBorder(
            new Line(1, 1, 1, 1), BorderFactory.createEmptyBorder(4, 0, 4, 0))));
        UIManager.put("ToolTip.border", new BorderUIResource(BorderFactory.createCompoundBorder(
            new Line(1, 1, 1, 1), BorderFactory.createEmptyBorder(3, 7, 3, 7))));
        // Buttons: the 1 px line, then 4 px above and below the text and 12 px on the sides (Rust px_3 py_1); a
        // margin of a button changes that.
        for (String b : new String[] {"Button", "ToggleButton"}) {
            UIManager.put(b + ".border", new BorderUIResource(new BasicBorders.MarginBorder()));
            UIManager.put(b + ".margin", new InsetsUIResource(5, 13, 5, 13));
            UIManager.put(b + "UI", Button.class.getName());
            UIManager.put(Button.class.getName(), Button.class);
        }
        UIManager.put("TextField.border", new BorderUIResource(new FieldBorder()));
        UIManager.put("TabbedPaneUI", Tabs.class.getName());
        UIManager.put(Tabs.class.getName(), Tabs.class);
        for (Window w : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(w);
        }
    }

    /** The mark of the theme on screen in Configuracoes > Tema: a 10 x 11 px check (the app font has no check sign)
     *  in a 17 px column, so the names start 34 px into the menu as in the Rust one. */
    static final class Check implements javax.swing.Icon, UIResource {
        @Override
        public void paintIcon(Component comp, Graphics g, int x, int y) {
            if (comp instanceof AbstractButton b && b.isSelected()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Ui.role(Theme.Palette::text));
                g2.setStroke(new java.awt.BasicStroke(1.3f));
                java.awt.geom.Path2D.Float mark = new java.awt.geom.Path2D.Float();
                mark.moveTo(x + 1f, y + 8f);
                mark.lineTo(x + 4f, y + 12.5f);
                mark.lineTo(x + 9.5f, y + 3.5f);
                g2.draw(mark);
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return 17;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    }

    /** A line in the theme's line color on the given sides (1 px each), read when painted. */
    static final class Line extends AbstractBorder implements UIResource {
        private final Insets sides;

        Line(int top, int left, int bottom, int right) {
            sides = new Insets(top, left, bottom, right);
        }

        @Override
        public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            g.setColor(Ui.role(Theme.Palette::line));
            if (sides.top > 0) {
                g.fillRect(x, y, w, 1);
            }
            if (sides.bottom > 0) {
                g.fillRect(x, y + h - 1, w, 1);
            }
            // A left inset wider than 1 px is room (the menu bar's 8 px), not a line.
            if (sides.left == 1) {
                g.fillRect(x, y, 1, h);
            }
            if (sides.right == 1) {
                g.fillRect(x + w - 1, y, 1, h);
            }
        }

        @Override
        public Insets getBorderInsets(Component comp, Insets insets) {
            insets.set(sides.top, sides.left, sides.bottom, sides.right);
            return insets;
        }
    }

    /** Border of the text fields: 1 px (2 px for a result field), the focus color while focused, 2 px radius. */
    static final class FieldBorder extends AbstractBorder implements UIResource {
        private static boolean strong(Component comp) {
            return comp instanceof JComponent j && Boolean.TRUE.equals(j.getClientProperty(STRONG));
        }

        @Override
        public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Theme.Palette p = Theme.palette();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Ui.color(comp.hasFocus() ? p.focus() : p.fieldBorder()));
            float t = strong(comp) ? 2f : 1f;
            g2.setStroke(new java.awt.BasicStroke(t));
            g2.draw(new RoundRectangle2D.Float(x + t / 2, y + t / 2, w - t, h - t, 4, 4));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component comp, Insets insets) {
            // The line, then 8 px on the sides (Rust px_2); the height is fixed at 33 px, the text centered in it.
            int side = strong(comp) ? 10 : 9;
            insets.set(5, side, 5, side);
            return insets;
        }
    }

    /** Flat buttons: background, 1 px line and 2 px radius in the palette; the hover color under the mouse; filled with
     *  the primary color when PRIMARY or a chosen option (selected toggle). */
    public static final class Button extends BasicButtonUI {
        private static final Button UI = new Button();

        public static ComponentUI createUI(JComponent c) {
            return UI;
        }

        @Override
        protected void installDefaults(AbstractButton b) {
            super.installDefaults(b);
            b.setOpaque(false);
            b.setRolloverEnabled(true);
        }

        private static Theme.Palette palette(AbstractButton b) {
            return Boolean.TRUE.equals(b.getClientProperty(LIGHT)) ? Theme.THEMES.get(Theme.DEFAULT).palette()
                : Theme.palette();
        }

        private static boolean filled(AbstractButton b) {
            return Boolean.TRUE.equals(b.getClientProperty(PRIMARY)) || b instanceof JToggleButton && b.isSelected();
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Theme.Palette p = palette(b);
            boolean filled = filled(b);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Ui.color(filled ? p.primary() : b.getModel().isRollover() ? p.hover() : p.button()));
            g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth(), c.getHeight(), 4, 4));
            g2.setColor(Ui.color(filled ? p.primary() : p.buttonBorder()));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, c.getWidth() - 1, c.getHeight() - 1, 4, 4));
            g2.dispose();
            super.paint(g, c);
        }

        @Override
        protected void paintText(Graphics g, AbstractButton b, Rectangle r, String text) {
            Theme.Palette p = palette(b);
            g.setColor(Ui.color(filled(b) ? p.onPrimary() : p.text()));
            FontMetrics m = g.getFontMetrics(b.getFont());
            BasicGraphicsUtils.drawStringUnderlineCharAt(b, (Graphics2D) g, text, -1, r.x, r.y + m.getAscent());
        }

        @Override
        protected void paintButtonPressed(Graphics g, AbstractButton b) {
        }

        @Override
        protected void paintFocus(Graphics g, AbstractButton b, Rectangle viewRect, Rectangle textRect, Rectangle iconRect) {
        }
    }

    /** Menu entries with the shortcut against the right end in the muted color, as the Rust menus (Swing would
     *  put the shortcuts in a column after the longest name). */
    public static final class Item extends javax.swing.plaf.basic.BasicMenuItemUI {
        public static ComponentUI createUI(JComponent c) {
            return new Item();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            // Swing still lays its shortcut out (the width of the menu); it paints it in no color, this class paints it.
            acceleratorForeground = new java.awt.Color(0, true);
            acceleratorSelectionForeground = acceleratorForeground;
        }

        @Override
        protected void paintMenuItem(Graphics g, JComponent c, javax.swing.Icon check, javax.swing.Icon arrow,
                                     java.awt.Color background, java.awt.Color foreground, int gap) {
            super.paintMenuItem(g, c, check, arrow, background, foreground, gap);
            javax.swing.KeyStroke key = menuItem.getAccelerator();
            if (key != null) {
                int mods = key.getModifiers();
                String text = (mods != 0 ? java.awt.event.InputEvent.getModifiersExText(mods) + "+" : "")
                    + java.awt.event.KeyEvent.getKeyText(key.getKeyCode());
                Graphics2D g2 = Ui.textGraphics(g);
                g2.setFont(c.getFont());
                g2.setColor(Ui.role(Theme.Palette::muted));
                FontMetrics m = g2.getFontMetrics();
                g2.drawString(text, c.getWidth() - c.getInsets().right - m.stringWidth(text),
                    (c.getHeight() - m.getHeight()) / 2 + m.getAscent());
                g2.dispose();
            }
        }
    }

    /** Open menus at least as wide as the Rust ones: 288 px under the bar, 160 px a submenu, 200 px a context menu. */
    public static final class Popup extends javax.swing.plaf.basic.BasicPopupMenuUI {
        public static ComponentUI createUI(JComponent c) {
            return new Popup();
        }

        @Override
        public java.awt.Dimension getPreferredSize(JComponent c) {
            java.awt.Dimension size = c.getLayout().preferredLayoutSize(c);
            Component invoker = ((javax.swing.JPopupMenu) c).getInvoker();
            size.width = Math.max(size.width, invoker instanceof javax.swing.JMenu menu
                ? (menu.isTopLevelMenu() ? 288 : 160) : 200);
            return size;
        }
    }

    /** Tabs as the Rust app: no tab box, 12 px around each name and 4 px between tabs, a 2 px primary line under the
     *  chosen one, one line under the whole strip; 33 px tabs. */
    public static final class Tabs extends BasicTabbedPaneUI {
        public static ComponentUI createUI(JComponent c) {
            return new Tabs();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(4, 12, 4, 16);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(0, 0, 0, 0);
            contentBorderInsets = new Insets(1, 0, 0, 0);
        }

        @Override
        protected int calculateTabHeight(int placement, int index, int fontHeight) {
            return Ui.CONTROL_H;
        }

        @Override
        protected int calculateTabWidth(int placement, int index, FontMetrics metrics) {
            // Basic adds 3 px to every tab; the Rust tabs are the name and their padding only.
            return super.calculateTabWidth(placement, index, metrics) - 3;
        }

        @Override
        protected void paintTabBackground(Graphics g, int placement, int index, int x, int y, int w, int h, boolean on) {
        }

        @Override
        protected void paintTabBorder(Graphics g, int placement, int index, int x, int y, int w, int h, boolean on) {
            if (on) {
                g.setColor(Ui.role(Theme.Palette::primary));
                g.fillRect(x, y + h - 2, w - 4, 2);
            }
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int placement, Rectangle[] rects, int index, Rectangle icon,
                                           Rectangle text, boolean selected) {
        }

        @Override
        protected void paintContentBorder(Graphics g, int placement, int selected) {
            g.setColor(Ui.role(Theme.Palette::line));
            g.fillRect(0, Ui.CONTROL_H, tabPane.getWidth(), 1);
        }

        @Override
        protected int getTabLabelShiftX(int placement, int index, boolean selected) {
            return 0;
        }

        @Override
        protected int getTabLabelShiftY(int placement, int index, boolean selected) {
            return 0;
        }
    }
}
