package bitbyte;

import javax.swing.JEditorPane;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ajuda > Sobre: both repository links are real links, in the accent colour of the theme. */
public class AboutTest {

    @Test
    void aboutHasClickableGitHubAndGitLabLinks() throws Exception {
        JEditorPane pane = MyJFrame.aboutPane();
        assertFalse(pane.isEditable());
        String html = pane.getText();
        assertTrue(html.contains(AppInfo.REPO_URL) && html.contains(AppInfo.GITLAB_URL), html);
        javax.swing.text.html.HTMLDocument doc = (javax.swing.text.html.HTMLDocument) pane.getDocument();
        java.util.List<String> links = new java.util.ArrayList<>();
        for (javax.swing.text.html.HTMLDocument.Iterator it = doc.getIterator(javax.swing.text.html.HTML.Tag.A);
                it.isValid(); it.next()) {
            links.add(String.valueOf(it.getAttributes().getAttribute(javax.swing.text.html.HTML.Attribute.HREF)));
        }
        assertEquals(java.util.List.of(AppInfo.REPO_URL, AppInfo.GITLAB_URL), links);
        assertEquals(1, pane.getHyperlinkListeners().length);
    }
}
