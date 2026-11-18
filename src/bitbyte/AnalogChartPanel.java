package bitbyte;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import javax.swing.JPanel;
import operacoes.AnalogCalculator;
import operacoes.AnalogCalculator.Result;

/**
 * Chart of the analog calculator, like the chart of the original spreadsheet: engineering value (Y) against INT16
 * (X, with the current in mA under each point), the 5 table points and the current point. Theme colours.
 */
public class AnalogChartPanel extends JPanel {

    private static final int LEFT = 78;
    private static final int RIGHT = 28;
    private static final int TOP = 52;
    private static final int BOTTOM = 70;
    private Result[] points;
    private Result current;
    private String subtitle = "";

    public AnalogChartPanel() {
        setPreferredSize(new Dimension(640, 420));
    }

    void setData(Result[] points, Result current, String subtitle) {
        this.points = points;
        this.current = current;
        this.subtitle = subtitle;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Themes.Palette p = Themes.palette();
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(p.input());
        g.fillRect(0, 0, getWidth(), getHeight());
        if (points == null) {
            g.dispose();
            return;
        }
        Font base = getFont();
        g.setFont(base.deriveFont(Font.BOLD, base.getSize2D() + 2));
        g.setColor(p.text());
        g.drawString("ENG x INT16 (" + subtitle + ")", LEFT, 22);
        g.setFont(base);
        g.setColor(p.muted());
        g.drawString("BIAS " + AnalogCalculatorPanel.significant(points[0].bias, 6) + "   SCALE "
            + AnalogCalculatorPanel.significant(points[0].scale, 6)
            + "   SCADA: ENG = BIAS + (SCALE - BIAS) x INT16 / 32767", LEFT, 40);

        double xMin = Math.min(points[0].rawInt16, 0);
        double xMax = AnalogCalculator.RAW_MAX;
        // The SCADA line over the whole INT16 axis: BIAS at INT16 0, SCALE at 32767.
        double lineStart = scada(points[0], xMin);
        double lineEnd = scada(points[0], xMax);
        double yMin = Math.min(Math.min(lineStart, lineEnd), Math.min(points[0].measured, points[4].measured));
        double yMax = Math.max(Math.max(lineStart, lineEnd), Math.max(points[0].measured, points[4].measured));
        double pad = (yMax - yMin) * 0.08;
        yMin -= pad;
        yMax += pad;
        int w = getWidth() - LEFT - RIGHT;
        int h = getHeight() - TOP - BOTTOM;
        FontMetrics fm = g.getFontMetrics();

        // Grid and axis labels at the 5 points of the table.
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[] {3f, 4f}, 0f));
        for (Result point : points) {
            int x = x(point.rawInt16, xMin, xMax, w);
            int y = y(point.measured, yMin, yMax, h);
            g.setColor(p.scrollbar());
            g.drawLine(x, TOP, x, TOP + h);
            g.drawLine(LEFT, y, LEFT + w, y);
            g.setColor(p.text());
            String raw = String.valueOf(point.rawInt16);
            g.drawString(raw, x - fm.stringWidth(raw) / 2, TOP + h + 18);
            g.setColor(p.muted());
            String ma = AnalogCalculatorPanel.significant(point.currentMa, 4) + " mA";
            g.drawString(ma, x - fm.stringWidth(ma) / 2, TOP + h + 34);
            g.setColor(p.text());
            String eng = AnalogCalculatorPanel.significant(point.measured, 6);
            g.drawString(eng, LEFT - 8 - fm.stringWidth(eng), y + fm.getAscent() / 2 - 1);
        }
        if (points[0].rawInt16 > xMin) {
            // Unipolar: the line starts at INT16 0 on BIAS, as the SCADA formula says.
            int y0 = y(lineStart, yMin, yMax, h);
            g.setColor(p.muted());
            g.drawString("0", LEFT - fm.stringWidth("0") / 2, TOP + h + 18);
            String biasText = "BIAS " + AnalogCalculatorPanel.significant(lineStart, 6);
            g.drawString(biasText, LEFT + 6, y0 + fm.getAscent() + 4);
        }
        g.setStroke(new BasicStroke(1f));
        g.setColor(p.muted());
        g.drawRect(LEFT, TOP, w, h);
        g.drawString("INT16 (mA)", LEFT + w / 2 - fm.stringWidth("INT16 (mA)") / 2, TOP + h + 54);
        // Y axis name above its labels.
        g.drawString("ENG", LEFT - 8 - fm.stringWidth("ENG"), TOP - 6);

        // The line the SCADA uses and the table points.
        Path2D line = new Path2D.Double();
        line.moveTo(xd(xMin, xMin, xMax, w), yd(lineStart, yMin, yMax, h));
        line.lineTo(xd(xMax, xMin, xMax, w), yd(lineEnd, yMin, yMax, h));
        g.setColor(p.accent());
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(line);
        for (Result point : points) {
            dot(g, xd(point.rawInt16, xMin, xMax, w), yd(point.measured, yMin, yMax, h), 5, p.accent(), p.input());
        }
        // The point of the calculator, when it is inside the chart.
        if (current != null && !"--".equals(current.rawHex16)
                && current.rawInt16 >= xMin && current.measured >= yMin && current.measured <= yMax) {
            double cx = xd(current.rawInt16, xMin, xMax, w);
            double cy = yd(current.measured, yMin, yMax, h);
            dot(g, cx, cy, 6, p.warning(), p.input());
            g.setColor(p.warning());
            String label = AnalogCalculatorPanel.significant(current.measured, 6) + " | "
                + AnalogCalculatorPanel.significant(current.currentMa, 4) + " mA | " + current.rawInt16;
            int lx = (int) Math.min(cx + 10, LEFT + w - fm.stringWidth(label) - 4);
            g.drawString(label, Math.max(lx, LEFT + 4), (int) cy - 10);
        }
        g.dispose();
    }

    private static double scada(Result r, double raw) {
        return r.bias + (r.scale - r.bias) * raw / AnalogCalculator.RAW_MAX;
    }

    private static void dot(Graphics2D g, double x, double y, double r, Color fill, Color ring) {
        Ellipse2D circle = new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r);
        g.setColor(fill);
        g.fill(circle);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(ring);
        g.draw(circle);
    }

    private static double xd(double raw, double min, double max, int w) {
        return LEFT + (raw - min) / (max - min) * w;
    }

    private static double yd(double eng, double min, double max, int h) {
        return TOP + h - (eng - min) / (max - min) * h;
    }

    private static int x(double raw, double min, double max, int w) {
        return (int) Math.round(xd(raw, min, max, w));
    }

    private static int y(double eng, double min, double max, int h) {
        return (int) Math.round(yd(eng, min, max, h));
    }
}
