package bitbyte;

import java.awt.Color;
import java.awt.Frame;
import java.awt.Rectangle;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;

/**
 * Ajuda > Guia NMR5: the shared guide (resources/guia, generated outside this repo, not edited here) in its own
 * window. Not modal, can be minimized; one window only, a second open brings it to the front.
 */
final class GuideWindow {

    static final String TITLE = "Guia NMR5";
    static final String PAGE = "/guia/guia.html";
    private static JFrame window;

    private GuideWindow() {
    }

    /** The guide page, read-only, on its own white paper (also in the dark themes), internal links working. */
    static JEditorPane pane() {
        JEditorPane pane = new JEditorPane();
        pane.setEditable(false);
        // pt sizes at screen resolution (without it Swing draws 10pt as 10 px).
        pane.putClientProperty(JEditorPane.W3C_LENGTH_UNITS, Boolean.TRUE);
        pane.setBackground(Color.WHITE);
        pane.setEditorKit(new HTMLEditorKit());
        URL page = GuideWindow.class.getResource(PAGE);
        try (InputStream in = page.openStream()) {
            // The base resolves img/... inside the jar (or the classes folder).
            ((HTMLDocument) pane.getDocument()).setBase(page);
            pane.setText(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException | NullPointerException missing) {
            pane.setText("Guia NMR5 nao encontrado.");
        }
        pane.setCaretPosition(0);
        pane.addHyperlinkListener(event -> {
            String target = event.getDescription();
            if (event.getEventType() == HyperlinkEvent.EventType.ACTIVATED && target != null
                    && target.startsWith("#")) {
                pane.scrollToReference(target.substring(1));
            }
        });
        return pane;
    }

    /** Opens the guide next to the main window, or brings the open one back (restored from minimized). */
    static void show(JFrame owner) {
        if (window == null) {
            window = new JFrame(TITLE);
            window.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
            window.setIconImages(owner.getIconImages());
            JScrollPane scroll = new JScrollPane(pane());
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            window.setContentPane(scroll);
            // The figures are 720 px wide: room for them and the margins; never taller than the usable screen.
            Rectangle usable = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            window.setSize(Math.min(860, usable.width), Math.min(usable.height * 9 / 10, 900));
            // Beside the main window (its converter stays in sight), inside the usable screen.
            int x = Math.min(owner.getX() + owner.getWidth() / 2, usable.x + usable.width - window.getWidth());
            int y = Math.min(owner.getY() + 30, usable.y + usable.height - window.getHeight());
            window.setLocation(Math.max(usable.x, x), Math.max(usable.y, y));
        }
        window.setVisible(true);
        window.setExtendedState(window.getExtendedState() & ~Frame.ICONIFIED);
        window.toFront();
    }
}
