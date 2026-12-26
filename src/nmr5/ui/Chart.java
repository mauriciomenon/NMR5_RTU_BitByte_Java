package nmr5.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import nmr5.Analog;
import nmr5.Analog.Calc;
import nmr5.Analog.Field;
import nmr5.Analog.Scaling;
import nmr5.Analog.TableRow;
import nmr5.App;
import nmr5.Layout;
import nmr5.Theme;

/**
 * Scale chart (Rust chart.rs), like "Grafico 1" of the spreadsheet: SCADA engineering value against INT16 (and mA),
 * with the 5 table points and the current value. Small beside the calculator fields and large in its own window,
 * where the red point can be dragged along the line. Both read the calculator when they paint.
 */
final class Chart {

    /** Name of the window and of its Exibir entry. */
    static final String NAME = "Gr\u00e1fico da escala";
    static final String TITLE = "Pontos Anal\u00f3gicos: BIAS, SCALE e Valores de Engenharia";
    /** Plot size in the chart window. */
    static final int W = 760;
    static final int H = 400;
    private static final int LEFT = 90;
    private static final int RIGHT = 30;
    private static final int TOP = 34;
    private static final int BOTTOM = 60;
    /** Least distance between two axis labels (14 px text): closer ones are left out, the ends always stay. */
    private static final double Y_LABEL_GAP = 16;
    private static final double X_LABEL_GAP = 48;
    /** The red point is caught by a press within this many pixels of it. */
    private static final int GRAB = 14;
    /** Space between the groups of a line under the large chart, one tab. */
    private static final int GROUP_GAP = 32;

    private Chart() {
    }

    private record Plot(double w, double h, double xmin, double xmax, double ymin, double ymax) {
        double x(double raw) {
            return LEFT + (raw - xmin) / (xmax - xmin) * (w - LEFT - RIGHT);
        }

        double y(double eng) {
            return TOP + (ymax - eng) / (ymax - ymin) * (h - TOP - BOTTOM);
        }

        /** INT16 under the horizontal position `x` of the plot. */
        double raw(double x) {
            return xmin + (x - LEFT) / (w - LEFT - RIGHT) * (xmax - xmin);
        }
    }

    /** What a chart of the calculator draws, computed once per drawing; null when the scale is invalid. */
    private record Geometry(Plot plot, Scaling scaling, double bias, double scale, List<TableRow> rows, double[] range,
                            double[][] line, List<double[]> points, double[] current) {
    }

    private static Geometry geometry(Calc calc, double w, double h) {
        Scaling scaling = calc.scaling;
        if (scaling == null) {
            return null;
        }
        Analog.BiasScale bs = scaling.biasScale();
        double bias = bs.bias();
        double scale = bs.scale();
        List<TableRow> rows = Analog.table(calc.transducer, calc.polarity, scaling.min(), scaling.max());
        double[] range = {scaling.rawLow(), Analog.RAW_MAX};
        OptionalLong raw = calc.int16();
        double[] current = raw.isPresent()
            ? new double[] {raw.getAsLong(), Analog.engFromInt16(bias, scale, raw.getAsLong())} : null;
        // A negative INT16 while unipolar (out of scale) widens the axis, so the point stays inside the plot.
        double xmin = current == null ? range[0] : Math.min(current[0], range[0]);
        double xmax = range[1];
        double[][] line = {{xmin, Analog.engFromInt16(bias, scale, (long) xmin)},
            {xmax, Analog.engFromInt16(bias, scale, (long) xmax)}};
        List<double[]> points = new ArrayList<>();
        for (TableRow r : rows) {
            if (r.int16() != null && r.scadaEng() != null) {
                points.add(new double[] {r.int16(), r.scadaEng(), r.ma()});
            }
        }
        double lo = Math.min(line[0][1], line[1][1]);
        double hi = Math.max(line[0][1], line[1][1]);
        for (double[] p : points) {
            lo = Math.min(lo, p[1]);
            hi = Math.max(hi, p[1]);
        }
        if (current != null) {
            lo = Math.min(lo, current[1]);
            hi = Math.max(hi, current[1]);
        }
        double pad = Math.max(Math.abs(hi - lo), 1e-9) * 0.06;
        Plot plot = new Plot(w, h, xmin, xmax, lo - pad, hi + pad);
        return new Geometry(plot, scaling, bias, scale, rows, range, line, points, current);
    }

    private static void stroke(Graphics2D g, float width, float[] dash, double x0, double y0, double x1, double y1,
                               int color) {
        g.setStroke(dash == null ? new BasicStroke(width) : new BasicStroke(width, BasicStroke.CAP_BUTT,
            BasicStroke.JOIN_MITER, 10f, dash, 0f));
        g.setColor(Ui.color(color));
        g.draw(new Line2D.Double(x0, y0, x1, y1));
    }

    private static void square(Graphics2D g, double x, double y, double half, int color) {
        g.setColor(Ui.color(color));
        g.fill(new Rectangle2D.Double(x - half, y - half, 2 * half, 2 * half));
    }

    /** Text in a box at (x, y) `w` wide and one line of `px` text high: centered, or right aligned. */
    private static void label(Graphics2D g, double x, double y, double w, String text, int px, int style, int color,
                              boolean right) {
        label(g, x, y, w, text, Ui.font(px, style), color, right ? 1 : 0);
    }

    /** `align`: -1 left, 0 centered, 1 right in the box. */
    private static void label(Graphics2D g, double x, double y, double w, String text, Font font, int color, int align) {
        int px = font.getSize();
        g.setFont(font);
        g.setColor(Ui.color(color));
        FontMetrics m = g.getFontMetrics();
        double line = Math.round(px * 1.618);
        int tw = m.stringWidth(text);
        // A number wider than its room takes the gap on the right: its first characters are never cut.
        double tx = align > 0 ? x + Math.max(w - tw, 0) : align == 0 ? x + (w - tw) / 2 : x;
        double base = y + (line - m.getAscent() - m.getDescent()) / 2 + m.getAscent();
        g.drawString(text, (float) tx, (float) base);
    }

    /**
     * Paints a plot of w x h pixels (axis numbers of `axisPx`) and returns its geometry (null: the scale is invalid,
     * the text says so). Nothing is drawn outside the plot area.
     */
    private static Geometry draw(Graphics2D g, Calc calc, int w, int h, int axisPx) {
        Theme.Palette c = Theme.palette();
        Geometry geo = geometry(calc, w, h);
        if (geo == null) {
            label(g, 0, 0, w, Analog.Status.INVALID_SCALE.text(), Ui.FONT_PX, Font.PLAIN, c.text(), false);
            return null;
        }
        Plot plot = geo.plot();
        g.clipRect(0, 0, w, h);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        double x0 = LEFT;
        double x1 = plot.w() - RIGHT;
        double y0 = TOP;
        double y1 = plot.h() - BOTTOM;
        // Three line patterns (owner 19/11): solid and light for the frame and the table points, dashed for zero,
        // fine red dots for the current value.
        for (double[] p : geo.points()) {
            stroke(g, 1, null, plot.x(p[0]), y0, plot.x(p[0]), y1, c.grid());
            stroke(g, 1, null, x0, plot.y(p[1]), x1, plot.y(p[1]), c.grid());
        }
        stroke(g, 1, null, x0, y0, x1, y0, c.line());
        stroke(g, 1, null, x1, y0, x1, y1, c.line());
        if (plot.ymin() < 0 && plot.ymax() > 0) {
            stroke(g, 1, new float[] {4, 3}, x0, plot.y(0), x1, plot.y(0), c.muted());
        }
        if (plot.xmin() < 0) {
            stroke(g, 1, new float[] {4, 3}, plot.x(0), y0, plot.x(0), y1, c.muted());
        }
        double[] cur = geo.current();
        if (cur != null) {
            // From each axis to the current value, so both readings show.
            stroke(g, 1, new float[] {1.5f, 2.5f}, plot.x(cur[0]), y1, plot.x(cur[0]), plot.y(cur[1]), c.error());
            stroke(g, 1, new float[] {1.5f, 2.5f}, x0, plot.y(cur[1]), plot.x(cur[0]), plot.y(cur[1]), c.error());
        }
        stroke(g, 1.5f, null, x0, y1, x1, y1, c.text());
        stroke(g, 1.5f, null, x0, y0, x0, y1, c.text());
        double[][] line = geo.line();
        stroke(g, 2.5f, null, plot.x(line[0][0]), plot.y(line[0][1]), plot.x(line[1][0]), plot.y(line[1][1]), c.primary());
        for (double[] p : geo.points()) {
            square(g, plot.x(p[0]), plot.y(p[1]), 4.5, c.point());
        }
        // Last, so on a table point the current value covers it (larger, in front).
        if (cur != null) {
            square(g, plot.x(cur[0]), plot.y(cur[1]), 6, c.error());
        }
        // Labels: start of the line (INT16 0 = BIAS when unipolar) and the 5 points with their table eng values;
        // labels too close to another are left out (owner 20/11: no overlapping numbers on the axes).
        double xmin = plot.xmin();
        List<double[]> labeled = new ArrayList<>();
        boolean startIsPoint = geo.rows().stream().anyMatch(r -> r.int16() != null && r.int16() == (long) xmin);
        if (!startIsPoint) {
            labeled.add(new double[] {xmin, line[0][1], geo.scaling().maFromInt16((long) xmin), line[0][1]});
        }
        for (TableRow r : geo.rows()) {
            if (r.int16() != null && r.scadaEng() != null) {
                labeled.add(new double[] {r.int16(), r.scadaEng(), r.ma(), r.eng()});
            }
        }
        int rowGap = axisPx + 4;
        boolean[] keepX = Layout.spaced(labeled.stream().mapToDouble(l -> plot.x(l[0])).toArray(),
            X_LABEL_GAP * axisPx / 14);
        boolean[] keepY = Layout.spaced(labeled.stream().mapToDouble(l -> plot.y(l[1])).toArray(),
            Y_LABEL_GAP * axisPx / 14);
        // "INT16" and "mA" end just left of the first tick label (half its width and a 12 px gap).
        g.setFont(Ui.font(axisPx, Font.PLAIN));
        FontMetrics m = g.getFontMetrics();
        double firstW = labeled.isEmpty() ? 0 : Math.max(m.stringWidth(Long.toString((long) labeled.get(0)[0])),
            m.stringWidth(Analog.fmtAxis(labeled.get(0)[2])));
        double namesRight = Math.max(LEFT - firstW / 2 - 12, 0);
        // Vertical axis title (owner 20/11: "Valor no SCADA").
        label(g, LEFT, 6, w, "Valor no SCADA", Ui.semibold(Ui.FONT_PX), c.text(), -1);
        label(g, 0, h - BOTTOM + 6, namesRight, "INT16", axisPx, Font.PLAIN, c.text(), true);
        label(g, 0, h - BOTTOM + 6 + rowGap, namesRight, "mA", axisPx, Font.PLAIN, c.muted(), true);
        for (int i = 0; i < labeled.size(); i++) {
            double[] l = labeled.get(i);
            if (keepX[i]) {
                label(g, plot.x(l[0]) - 50, h - BOTTOM + 6, 100, Long.toString((long) l[0]), axisPx, Font.PLAIN,
                    c.text(), false);
                label(g, plot.x(l[0]) - 50, h - BOTTOM + 6 + rowGap, 100, Analog.fmtAxis(l[2]), axisPx, Font.PLAIN,
                    c.muted(), false);
            }
            if (keepY[i]) {
                label(g, 0, plot.y(l[1]) - axisPx * 0.65, LEFT - 8, Analog.fmtAxis(l[3]), axisPx, Font.PLAIN, c.text(),
                    true);
            }
        }
        return geo;
    }

    /** The chart beside the calculator fields: as wide as the tab leaves (up to W), none under 240 px; caption below. */
    static final class Small extends JComponent {
        private final Main main;
        private final int reserved;
        private String caption;

        Small(Main main, int reserved) {
            this.main = main;
            this.reserved = reserved;
        }

        void sync() {
            caption = Analog.caption(main.analog.calc).orElse(null);
            repaint();
        }

        private int plotWidth() {
            Component parent = getParent();
            int w = parent == null ? 0 : Math.min(parent.getWidth() - reserved, W);
            return w >= 240 ? w : 0;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(plotWidth(), Ui.SMALL_CHART_H);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            int w = plotWidth();
            if (w == 0) {
                return;
            }
            Graphics2D g = Ui.textGraphics(g0);
            // Owner 20/11: smaller axis numbers in the small chart.
            draw(g, main.analog.calc, w, Ui.SMALL_CHART_H, 11);
            g.dispose();
            if (caption != null) {
                // Owner 20/11: "BIAS: b   SCALE: s   (x, y)" right under the chart, bold, centered on the plot.
                Graphics2D t = Ui.textGraphics(g0);
                // A long one takes the whole width of the chart, cut with "..." only past it.
                FontMetrics m = t.getFontMetrics(Ui.font(Ui.NOTE_PX, Font.BOLD));
                int plot = w - LEFT - RIGHT;
                Rectangle room = m.stringWidth(caption) <= plot ? new Rectangle(LEFT, 0, plot, Ui.LINE_12)
                    : new Rectangle(0, 0, w, Ui.LINE_12);
                String shown = SwingUtilities.layoutCompoundLabel(m, caption, null, SwingConstants.CENTER,
                    SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER, room, new Rectangle(),
                    new Rectangle(), 0);
                label(t, room.x, Ui.SMALL_CHART_H - 18, room.width, shown, Ui.NOTE_PX, Font.BOLD,
                    Theme.palette().text(), false);
                t.dispose();
            }
        }
    }

    /** The plot of the chart window, where the red point can be dragged (left button only), count by count. */
    private static final class Large extends JComponent {
        private final Main main;
        private boolean dragging;

        Large(Main main) {
            this.main = main;
            MouseAdapter drag = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    Geometry g = geometry(main.analog.calc, W, H);
                    dragging = false;
                    if (g != null && g.current() != null && SwingUtilities.isLeftMouseButton(e)) {
                        double dx = e.getX() - g.plot().x(g.current()[0]);
                        double dy = e.getY() - g.plot().y(g.current()[1]);
                        dragging = Math.abs(dx) <= GRAB && Math.abs(dy) <= GRAB;
                    }
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    Geometry g = geometry(main.analog.calc, W, H);
                    if (!dragging || !SwingUtilities.isLeftMouseButton(e) || g == null) {
                        return;
                    }
                    // The INT16 under the mouse (inside the transducer range) goes to the calculator, as if typed.
                    long raw = (long) Math.max(g.range()[0], Math.min(g.range()[1], Math.round(g.plot().raw(e.getX()))));
                    if (g.current() == null || (long) g.current()[0] != raw) {
                        main.analog.type(Field.INT16, Long.toString(raw));
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    dragging = false;
                }
            };
            addMouseListener(drag);
            addMouseMotionListener(drag);
            Ui.fixSize(this, W, H);
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Ui.textGraphics(g0);
            draw(g, main.analog.calc, W, H, Ui.FONT_PX);
            g.dispose();
        }
    }

    /** "label value": label in bold; a calculated value in the error color of the theme and bold. */
    private static JComponent pair(String label, String value, boolean calculated) {
        JLabel l = Ui.text(label, Ui.FONT_PX, Font.BOLD, null);
        JLabel v = Ui.text(value, Ui.FONT_PX, calculated ? Font.BOLD : Font.PLAIN,
            calculated ? Theme.Palette::error : null);
        return Ui.box(BoxLayout.X_AXIS, l, Ui.gap(4, BoxLayout.X_AXIS), v);
    }

    /** One centered line of groups, one tab apart; the items of a group 12 px apart. */
    private static JComponent groups(List<List<JComponent>> list) {
        JPanel line = Ui.box(BoxLayout.X_AXIS, Box.createHorizontalGlue());
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                line.add(Ui.gap(GROUP_GAP, BoxLayout.X_AXIS));
            }
            for (int j = 0; j < list.get(i).size(); j++) {
                if (j > 0) {
                    line.add(Ui.gap(12, BoxLayout.X_AXIS));
                }
                line.add(list.get(i).get(j));
            }
        }
        line.add(Box.createHorizontalGlue());
        return Ui.fixHeight(line, Ui.LINE_14);
    }

    /** The chart window: reused, not modal; it follows the calculator of the main window. */
    static final class Window extends JFrame {
        private final Main main;
        private final JPanel lines = Ui.box(BoxLayout.Y_AXIS);

        private Window(Main main) {
            super(App.subWindowTitle(NAME));
            this.main = main;
            setIconImages(Main.ICONS);
            setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            JPanel root = Ui.box(BoxLayout.Y_AXIS);
            root.setOpaque(true);
            root.setBorder(Ui.pad(20, 20, 20, 20));
            JLabel title = Ui.text(TITLE, 17, Font.BOLD, null);
            title.setHorizontalAlignment(JLabel.CENTER);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            Ui.fixHeight(title, (int) Math.round(17 * 1.618));
            root.add(title);
            root.add(Ui.gap(16, BoxLayout.Y_AXIS));
            // A maximized window keeps the plot in the middle, under the centered title.
            root.add(new Large(main));
            root.add(Ui.gap(8, BoxLayout.Y_AXIS));
            lines.setBorder(new Ui.Line(0, 0, 0, 0) {
                @Override
                public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                    g.setColor(Ui.role(Theme.Palette::line));
                    g.fillRect(x, y, w, 1);
                }

                @Override
                public java.awt.Insets getBorderInsets(Component c) {
                    return new java.awt.Insets(1 + 8, 0, 0, 0);
                }
            });
            lines.setAlignmentX(Component.CENTER_ALIGNMENT);
            root.add(lines);
            root.add(Box.createVerticalGlue());
            setContentPane(root);
            root.setBackground(Ui.role(Theme.Palette::dialog));
            getRootPane().setPreferredSize(new Dimension(W + 40, H + 190));
            pack();
            setLocationRelativeTo(main.frame);
        }

        /** Opens the chart window, or brings the open one to the front. */
        static Window open(Window existing, Main main) {
            if (existing != null && existing.isDisplayable()) {
                existing.setExtendedState(existing.getExtendedState() & ~Frame.ICONIFIED);
                existing.toFront();
                return existing;
            }
            Window window = new Window(main);
            window.sync();
            Ui.show(window);
            return window;
        }

        /** The range and calculated value lines read the calculator again. */
        void sync() {
            Calc calc = main.analog.calc;
            Geometry g = geometry(calc, W, H);
            lines.removeAll();
            getContentPane().setBackground(Ui.role(Theme.Palette::dialog));
            if (g != null) {
                // Owner 20/11: three groups (range, min/max, BIAS/SCALE), one tab apart; the same for the value.
                lines.add(groups(List.of(List.of(pair("Faixa:", calc.faixa(), false)),
                    List.of(pair("m\u00edn:", Analog.fmt4(g.scaling().min()), false),
                        pair("m\u00e1x:", Analog.fmt4(g.scaling().max()), false)),
                    List.of(pair("BIAS:", Analog.fmt4(g.bias()), false), pair("SCALE:", Analog.fmt4(g.scale()), false)))));
                lines.add(Ui.gap(8, BoxLayout.Y_AXIS));
                double[] cur = g.current();
                if (cur != null) {
                    lines.add(groups(List.of(
                        List.of(Ui.rigid(Ui.text("Valor Calculado:", Ui.FONT_PX, Font.BOLD, null)),
                            pair("INT16:", Long.toString((long) cur[0]), true)),
                        List.of(pair("HEX16:", Analog.hex16((long) cur[0]), true)),
                        List.of(pair("SCADA:", Analog.fmt4(cur[1]), true)))));
                } else {
                    JLabel invalid = Ui.text(calc.status.text(), Ui.FONT_PX, Font.PLAIN, null);
                    invalid.setHorizontalAlignment(JLabel.CENTER);
                    invalid.setAlignmentX(Component.CENTER_ALIGNMENT);
                    lines.add(invalid);
                }
            }
            lines.revalidate();
            repaint();
        }
    }

}
