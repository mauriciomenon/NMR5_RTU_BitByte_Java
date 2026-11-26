package nmr5.ui;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.Dimension;
import javax.swing.JComponent;

/**
 * Text with the math of the ranges table (Rust math/italic_d): S_F (TeX notation) written S with a subscript F, and
 * the variable d (a d that touches no letter or digit, not the d of "mod") in italics.
 */
final class MathText {

    private MathText() {
    }

    /** Draws `text` at (x, base) in `px` text (only measures when !paint); returns its width. */
    static int draw(Graphics2D g, String text, int x, int base, int px, boolean paint) {
        Font plain = Ui.font(px, g.getFont().getStyle() & Font.BOLD);
        int start = x;
        String[] parts = text.split("S_F", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                x += run(g, "S", plain, x, base, paint);
                // shortcut: subscript as a smaller F 0.25 em lower, fine for one letter; a typesetter would place it.
                x += run(g, "F", plain.deriveFont(px * 0.72f), x, base + Math.round(px * 0.25f), paint);
            }
            x += italicD(g, parts[i], plain, x, base, paint);
        }
        g.setFont(plain);
        return x - start;
    }

    private static int italicD(Graphics2D g, String text, Font plain, int x, int base, boolean paint) {
        int start = x;
        int from = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == 'd' && !letter(text, i - 1) && !letter(text, i + 1)) {
                x += run(g, text.substring(from, i), plain, x, base, paint);
                x += run(g, "d", plain.deriveFont(plain.getStyle() | Font.ITALIC), x, base, paint);
                from = i + 1;
            }
        }
        x += run(g, text.substring(from), plain, x, base, paint);
        return x - start;
    }

    private static boolean letter(String text, int i) {
        return i >= 0 && i < text.length() && Character.isLetterOrDigit(text.charAt(i));
    }

    private static int run(Graphics2D g, String text, Font font, int x, int base, boolean paint) {
        g.setFont(font);
        if (paint && !text.isEmpty()) {
            g.drawString(text, x, base);
        }
        return g.getFontMetrics().stringWidth(text);
    }

    /** A line of math text in the note size (the legend of the ranges table). */
    static JComponent line(String text, int px) {
        return new JComponent() {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = Ui.textGraphics(g0);
                g.setFont(Ui.font(px, Font.PLAIN));
                g.setColor(getForeground());
                java.awt.FontMetrics m = g.getFontMetrics();
                draw(g, text, 0, (getHeight() - m.getAscent() - m.getDescent()) / 2 + m.getAscent(), px, true);
                g.dispose();
            }

            @Override
            public java.awt.Color getForeground() {
                return Ui.role(nmr5.Theme.Palette::text);
            }

            @Override
            public Dimension getPreferredSize() {
                // Measured with the hints it is painted with (antialiased glyphs have other advances).
                java.awt.image.BufferedImage scratch = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_RGB);
                Graphics2D g = Ui.textGraphics(scratch.createGraphics());
                g.setFont(Ui.font(px, Font.PLAIN));
                int w = draw(g, text, 0, 0, px, false);
                g.dispose();
                return new Dimension(w, Ui.LINE_12);
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
    }
}
