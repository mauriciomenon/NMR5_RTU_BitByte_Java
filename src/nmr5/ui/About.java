package nmr5.ui;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import nmr5.App;
import nmr5.Theme;

/** Ajuda > Sobre (Rust about.rs): own window, not modal, reused, so the links can be clicked; OK, Enter or Esc closes. */
final class About extends JDialog {

    /** Name of the window and of its Ajuda entry. */
    static final String NAME = "Sobre";

    private About(JFrame owner) {
        super(owner, App.subWindowTitle(NAME), false);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);
        JPanel root = new JPanel() {
            @Override
            public java.awt.Color getBackground() {
                return Ui.role(Theme.Palette::dialog);
            }
        };
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(Ui.pad(20, 20, 20, 20));
        JLabel title = Ui.text(App.DISPLAY_NAME, 20, Font.BOLD, null);
        Ui.fixHeight(title, (int) Math.round(20 * 1.618));
        JLabel version = Ui.text("Vers\u00e3o " + App.version() + " - " + App.buildLabel(), Ui.FONT_PX, Font.PLAIN, null);
        version.setFont(Ui.semibold(Ui.FONT_PX));
        JLabel code = Ui.text("C\u00f3digo", Ui.FONT_PX, Font.PLAIN, null);
        code.setBorder(new Ui.Line(0, 0, 0, 0) {
            @Override
            public void paintBorder(java.awt.Component c, java.awt.Graphics g, int x, int y, int w, int h) {
                g.setColor(Ui.role(Theme.Palette::line));
                g.fillRect(x, y, w, 1);
            }

            @Override
            public java.awt.Insets getBorderInsets(java.awt.Component c) {
                return new java.awt.Insets(1 + 8, 0, 0, 0);
            }
        });
        Ui.fixHeight(code, 1 + 8 + Ui.LINE_14);
        JButton ok = Ui.button("OK", true);
        // 20 px on each side of OK (Rust px_5): the size is measured again with that margin.
        ok.setPreferredSize(null);
        ok.setMargin(new java.awt.Insets(4, 20, 4, 20));
        Ui.fixHeight(ok, Ui.CONTROL_H);
        ok.addActionListener(e -> dispose());
        JPanel okRow = Ui.box(BoxLayout.X_AXIS, Box.createHorizontalGlue(), ok);
        Ui.fixHeight(okRow, Ui.CONTROL_H);
        // 8 px between lines; 8 more before the versions and before Codigo, 12 more before OK (Rust mt_2, mt_3).
        Object[] lines = {title, 8, version, 8, Ui.text(App.APP_FUNCTION, Ui.FONT_PX, Font.PLAIN, Theme.Palette::muted),
            16, Ui.text(App.runtimeLine(), Ui.FONT_PX, Font.PLAIN, null), 8,
            Ui.text("Autor: " + App.APP_AUTHOR, Ui.FONT_PX, Font.PLAIN, null), 8,
            Ui.text(App.LICENSE_LINE, Ui.FONT_PX, Font.PLAIN, null), 16, code, 8, repository("GitHub", App.GITHUB_URL), 8,
            repository("GitLab", App.GITLAB_URL), 20, okRow};
        for (Object line : lines) {
            root.add(line instanceof Integer px ? Ui.gap(px, BoxLayout.Y_AXIS) : (JComponent) line);
        }
        root.add(Box.createVerticalGlue());
        setContentPane(root);
        // Enter and Esc work at once, as in a dialog.
        for (int key : new int[] {KeyEvent.VK_ENTER, KeyEvent.VK_ESCAPE}) {
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0), "close");
        }
        root.getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        // Not the root pane's default button: FlatLaf would paint it in its own default colors, not the primary ones.
        getRootPane().setPreferredSize(new Dimension(600, 412));
        pack();
        setLocationRelativeTo(owner);
    }

    /** "GitHub  <url>": the name in the muted color, the address a link. */
    private static JComponent repository(String name, String url) {
        JLabel label = Ui.text(name, Ui.FONT_PX, Font.PLAIN, Theme.Palette::muted);
        Ui.fixSize(label, 60, Ui.LINE_14);
        JLabel link = Ui.link(url, url);
        link.setFont(Ui.font(Ui.FONT_PX, Font.PLAIN));
        return Ui.fixHeight(Ui.box(BoxLayout.X_AXIS, label, Ui.gap(8, BoxLayout.X_AXIS), link, Box.createHorizontalGlue()),
            Ui.LINE_14);
    }

    /** Opens Sobre, or brings the open one to the front. */
    static About open(About existing, JFrame owner) {
        if (existing != null && existing.isDisplayable()) {
            existing.toFront();
            return existing;
        }
        About about = new About(owner);
        Ui.show(about);
        return about;
    }
}
