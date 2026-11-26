package nmr5.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import nmr5.App;
import nmr5.Theme;

/**
 * Ajuda > Guia NMR5 (Rust guide_window.rs): own window, not modal, reused, with the shared guide (resources/guia,
 * generated in NMR5_RTU_BitByte_Web tools/guia) in the native HTML view and "Abrir no navegador" at the top right.
 * The guide is a light page in every theme (the colors of the default theme).
 */
final class GuideWindow extends JFrame {

    /** Name of the window and of its Ajuda entry. */
    static final String NAME = "Guia NMR5";
    static final String PAGE = "/guia/guia.html";
    /** The web copy (selectable text, SVG figures) and its figures, as the Rust guide.rs FIGURES. */
    static final String WEB = "/guia/web/";
    static final List<String> WEB_FIGURES = List.of("fig01_fluxo", "fig02_reta_4a20", "fig03_reta_bipolar",
        "fig04_erro_scale", "fig05_bias_scale", "fig06_grupo16", "fig07_mapa_blocos", "fig08_ex1", "fig09_ex2",
        "fig10_ex3", "fig11_ex4");

    private GuideWindow() {
        super(App.subWindowTitle(NAME));
        setIconImages(Main.ICONS);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        Theme.Palette light = Theme.THEMES.get(Theme.DEFAULT).palette();
        JButton browser = Ui.button("Abrir no navegador", false);
        // The guide is a light page in every theme: its button too.
        browser.putClientProperty("FlatLaf.style", "background: #" + String.format("%06x", light.button())
            + "; foreground: #" + String.format("%06x", light.text()) + "; borderColor: #"
            + String.format("%06x", light.buttonBorder()) + "; hoverBackground: #" + String.format("%06x", light.hover()));
        browser.addActionListener(e -> openInBrowser());
        JPanel bar = Ui.box(BoxLayout.X_AXIS, javax.swing.Box.createHorizontalGlue(), browser);
        bar.setOpaque(true);
        bar.setBackground(Color.WHITE);
        bar.setBorder(Ui.pad(16, 24, 0, 24));
        JScrollPane scroll = new JScrollPane(pane());
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.add(bar, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setPreferredSize(new Dimension(840, 760));
        pack();
    }

    /** The guide page, read-only, on its own white paper, internal links working. */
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
            App.log("---- guia: " + missing);
        }
        pane.setCaretPosition(0);
        pane.addHyperlinkListener(event -> {
            String target = event.getDescription();
            if (event.getEventType() == HyperlinkEvent.EventType.ACTIVATED && target != null) {
                if (target.startsWith("#")) {
                    pane.scrollToReference(target.substring(1));
                } else if (event.getURL() != null) {
                    Ui.browse(java.net.URI.create(event.getURL().toString()));
                }
            }
        });
        return pane;
    }

    /** Opens the guide, or brings the open one back (restored from minimized). */
    static GuideWindow open(GuideWindow existing, JFrame owner) {
        if (existing != null && existing.isDisplayable()) {
            existing.setExtendedState(existing.getExtendedState() & ~Frame.ICONIFIED);
            existing.toFront();
            return existing;
        }
        GuideWindow guide = new GuideWindow();
        guide.setLocationRelativeTo(owner);
        Ui.show(guide);
        return guide;
    }

    /**
     * Ajuda > Guia no navegador: the web copy of the guide written to the user's own app folder (rewritten every time,
     * so a newer app version replaces it), the temp folder only without one, then opened in the browser.
     */
    static void openInBrowser() {
        Path log = App.logDir();
        Path dir = log != null ? log.resolve("guia") : Path.of(System.getProperty("java.io.tmpdir"), "nmr5-rtu-bitbyte-guia");
        try {
            Ui.browse(writeWeb(dir).toUri());
        } catch (IOException | RuntimeException e) {
            // Rare (folder not writable): the native guide still works, so only the log records it.
            App.log("---- guia no navegador: " + dir + ": " + e);
        }
    }

    /** Writes guia_web.html and img/*.svg into `dir` and returns the page. */
    static Path writeWeb(Path dir) throws IOException {
        Files.createDirectories(dir.resolve("img"));
        for (String name : WEB_FIGURES) {
            copy(WEB + "img/" + name + ".svg", dir.resolve("img").resolve(name + ".svg"));
        }
        Path page = dir.resolve("guia_web.html");
        copy(WEB + "guia_web.html", page);
        return page;
    }

    private static void copy(String resource, Path to) throws IOException {
        try (InputStream in = GuideWindow.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("recurso ausente no pacote: " + resource);
            }
            Files.write(to, in.readAllBytes());
        }
    }
}
