package bitbyte;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JEditorPane;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ajuda > Guia NMR5: one menu item, its own non-modal window, the whole page with every figure. */
public class GuideWindowTest {

    @Test
    @SuppressWarnings("deprecation")
    void pageLoadsWithAllImages() throws Exception {
        JEditorPane pane = GuideWindow.pane();
        assertFalse(pane.isEditable());
        assertEquals(Boolean.TRUE, pane.getClientProperty(JEditorPane.W3C_LENGTH_UNITS));
        HTMLDocument doc = (HTMLDocument) pane.getDocument();
        String text = doc.getText(0, doc.getLength());
        assertTrue(text.strip().startsWith("Guia NMR5"), text.substring(0, 40));
        List<String> images = new ArrayList<>();
        for (HTMLDocument.Iterator it = doc.getIterator(HTML.Tag.IMG); it.isValid(); it.next()) {
            String src = String.valueOf(it.getAttributes().getAttribute(HTML.Attribute.SRC));
            URL url = new URL(doc.getBase(), src); // same resolution as the HTML view (also inside a jar)
            try (java.io.InputStream in = url.openStream()) {
                assertTrue(in.readAllBytes().length > 1000, src);
            }
            images.add(src);
        }
        assertEquals(11, images.size(), images.toString());
        // Internal links of the index point at anchors of the page.
        for (String anchor : new String[] {"visao", "analogicos", "digitais", "exemplos", "glossario"}) {
            String html = new String(GuideWindow.class.getResourceAsStream(GuideWindow.PAGE).readAllBytes(),
                StandardCharsets.UTF_8);
            assertTrue(html.contains("href=\"#" + anchor + "\"") && html.contains("name=\"" + anchor + "\"")
                || html.contains("id=\"" + anchor + "\""), anchor);
        }
    }

    // Headless tests cannot open a JFrame: the source shows a JFrame (not a modal dialog) that hides on close and
    // is created once, and the Ajuda menu has the item once.
    @Test
    void ownNonModalSingleWindowFromTheMenu() throws Exception {
        String guide = new String(Files.readAllBytes(Paths.get("src/bitbyte/GuideWindow.java")), StandardCharsets.UTF_8);
        assertTrue(guide.contains("window = new JFrame(TITLE)") && guide.contains("if (window == null)"));
        assertTrue(guide.contains("JFrame.HIDE_ON_CLOSE") && guide.contains("window.toFront()"));
        assertFalse(guide.contains("JDialog") || guide.contains("setModal") || guide.contains("ModalityType"));
        String frame = new String(Files.readAllBytes(Paths.get("src/bitbyte/MyJFrame.java")), StandardCharsets.UTF_8);
        assertEquals(1, frame.split("item\\(GuideWindow.TITLE", -1).length - 1);
        assertTrue(frame.contains("help.add(item(GuideWindow.TITLE, () -> GuideWindow.show(this)));"));
        assertEquals("Guia NMR5", GuideWindow.TITLE);
        assertNotNull(GuideWindow.class.getResource(GuideWindow.PAGE));
    }
}
