package bitbyte;

import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.MenuElement;
import javax.swing.MenuSelectionManager;
import rtu_location.TableCableColor;
import rtu_location.TablePanelSupport;
import rtu_location.TableRTU;
import rtu_location.TableRtuChannels;

/**
 * @author menon
 */
public class MyJFrame extends javax.swing.JFrame {

    final ConverterPanel converter = new ConverterPanel();

    /** App icon (resources/icon) for every window: the system picks the size for title bar, taskbar and Alt+Tab. */
    static final java.util.List<java.awt.Image> ICONS = icons();

    private static java.util.List<java.awt.Image> icons() {
        java.util.List<java.awt.Image> icons = new java.util.ArrayList<>();
        for (int size : new int[] {16, 20, 24, 32, 40, 48, 64, 96, 128, 256}) {
            try {
                icons.add(javax.imageio.ImageIO.read(MyJFrame.class.getResource("/icon/nmr5_" + size + ".png")));
            } catch (java.io.IOException | IllegalArgumentException missing) {
                // A missing size only costs that size (Java's default icon if all are missing), never the app.
                java.util.logging.Logger.getLogger(MyJFrame.class.getName()).warning("icon " + size + ": " + missing);
            }
        }
        return java.util.List.copyOf(icons);
    }

    public MyJFrame() {
        initComponents();
        setIconImages(ICONS);
        // Built in code, not in the NetBeans form (as the menu): jPanel1 is the frame of the converter.
        converter.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 12, 10));
        jPanel1.add(converter, java.awt.BorderLayout.CENTER);
        setTitle(AppInfo.windowTitle());
        // Menu added here, not in the NetBeans form: the generated layout stays untouched.
        JMenu tools = new JMenu("Ferramentas");
        tools.add(item(AnalogCalculatorPanel.TITLE, () -> showTable(AnalogCalculatorPanel.TITLE, new AnalogCalculatorPanel())));
        tools.addSeparator();
        tools.add(item("Limpar filtros/calculos", this::clearEverything));
        JMenu tables = new JMenu("Tabelas");
        tables.add(item("Canais e protocolos", () -> showTable(TableRtuChannels.TITLE, new TableRtuChannels())));
        // One action each for the menu item and the button of the main window (same name, same command).
        tables.add(new JMenuItem(utrTableAction));
        tables.add(new JMenuItem(cableTableAction));
        ShowUTR1.setAction(utrTableAction);
        jButton_show_CColor.setAction(cableTableAction);
        menuBar.add(tools);
        menuBar.add(tables);
        menuBar.add(settings);
        menuBar.add(help);
        ButtonGroup group = new ButtonGroup();
        for (String name : Themes.NAMES) {
            JRadioButtonMenuItem choice = new JRadioButtonMenuItem(name, name.equals(Themes.current()));
            choice.addActionListener(evt -> applyTheme(name, true));
            group.add(choice);
            theme.add(choice);
        }
        settings.add(theme);
        help.add(item(GuideWindow.TITLE, () -> GuideWindow.show(this)));
        help.add(item("Sobre", this::showAbout));
        setJMenuBar(menuBar);
        themeSections();
        pack();
    }

    private final JMenuBar menuBar = new JMenuBar();
    private final JMenu settings = new JMenu("Configuracoes");
    private final JMenu help = new JMenu("Ajuda");
    private final JMenu theme = new JMenu("Tema");

    final javax.swing.Action utrTableAction = action("Localizacao das UTRs", () -> showTable(TableRTU.TITLE, new TableRTU()));
    final javax.swing.Action cableTableAction = action("Cores dos cabos",
        () -> showTable(TableCableColor.TITLE, new TableCableColor()));

    private static javax.swing.Action action(String name, Runnable command) {
        return new javax.swing.AbstractAction(name) {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                command.run();
            }
        };
    }

    private static JMenuItem item(String text, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(evt -> action.run());
        return item;
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this, aboutPane(), "Sobre " + AppInfo.DISPLAY_NAME, JOptionPane.PLAIN_MESSAGE);
    }

    /** About text with clickable repository links, in the colours of the theme. */
    static javax.swing.JEditorPane aboutPane() {
        javax.swing.JEditorPane pane = new javax.swing.JEditorPane();
        javax.swing.text.html.HTMLEditorKit kit = new javax.swing.text.html.HTMLEditorKit();
        java.awt.Color link = Themes.palette().accent();
        kit.getStyleSheet().addRule(String.format("a { color: #%06x; }", link.getRGB() & 0xFFFFFF));
        pane.setEditorKit(kit);
        pane.setText(AppInfo.aboutHtml());
        pane.setEditable(false);
        pane.setOpaque(false);
        pane.setBackground(new java.awt.Color(0, 0, 0, 0));
        javax.swing.JLabel label = new javax.swing.JLabel();
        pane.putClientProperty(javax.swing.JEditorPane.HONOR_DISPLAY_PROPERTIES, true);
        pane.setFont(label.getFont());
        pane.setForeground(label.getForeground());
        pane.addHyperlinkListener(event -> {
            if (event.getEventType() == javax.swing.event.HyperlinkEvent.EventType.ACTIVATED
                    && java.awt.Desktop.isDesktopSupported()
                    && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                try {
                    java.awt.Desktop.getDesktop().browse(event.getURL().toURI());
                } catch (Exception cannotOpen) {
                    // The link stays on screen as text to copy.
                    java.util.logging.Logger.getLogger(MyJFrame.class.getName()).warning(cannotOpen.toString());
                }
            }
        });
        return pane;
    }

    // The NetBeans form paints its two sections light gray; with a theme they take the theme's section colour.
    private void themeSections() {
        jPanel1.setBackground(Themes.section());
        jPanel2.setBackground(Themes.section());
    }

    /** Applies a theme (saved for the next run only when chosen in the menu) and marks it in Configuracoes > Tema. */
    private void applyTheme(String name, boolean save) {
        if (save) {
            Themes.choose(name);
        } else {
            Themes.apply(name);
        }
        for (java.awt.Component choice : theme.getMenuComponents()) {
            ((JRadioButtonMenuItem) choice).setSelected(((JRadioButtonMenuItem) choice).getText().equals(Themes.current()));
        }
        themeSections();
    }

    /** Limpar filtros/calculos: converter fields, and the search and calculator of every open window. */
    private void clearEverything() {
        clearAllFields();
        for (java.awt.Window window : java.awt.Window.getWindows()) {
            if (window.isDisplayable() && window instanceof JFrame frame && frame != this) {
                if (frame.getContentPane() instanceof AnalogCalculatorPanel calculator) {
                    calculator.reset();
                } else {
                    TablePanelSupport.clearSearch(frame.getContentPane());
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jDesktopPane1 = new javax.swing.JDesktopPane();
        jLabel7 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        ShowUTR1 = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        jButton_show_CColor = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel7.setText("Conversor BITBYT/PNTNO");

        jPanel1.setBackground(new java.awt.Color(204, 204, 204));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel5.setText("Localizacao Fisica, Logica e Codigo SOM");

        ShowUTR1.setText("Localizacao das UTRs");

        jLabel9.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel9.setText("Codigo de cores dos fios das UTRs (Preto e Branco, Coloridos, 8 ou 9 fios)");

        jButton_show_CColor.setText("Cores dos cabos");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jButton_show_CColor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(31, 31, 31))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(ShowUTR1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(30, 30, 30))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(ShowUTR1)
                .addGap(18, 18, 18)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton_show_CColor)
                .addContainerGap(13, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, 1150)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, 1150)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(jLabel7)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel7)
                .addGap(8, 8, 8)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void clearAllFields() {
        converter.reset();
    }

    private void showTable(String title, JPanel contentPane) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setIconImages(ICONS);
        contentPane.setOpaque(true);
        frame.setContentPane(contentPane);
        JMenu edit = TablePanelSupport.editMenu(contentPane);
        if (edit != null) {
            JMenuBar bar = new JMenuBar();
            bar.add(edit);
            frame.setJMenuBar(bar);
        }
        frame.pack();
        // The UTR table asks for ~1200 px: on a 1080p screen its bottom (note, last rows) would sit under the taskbar.
        java.awt.Rectangle usable = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setBounds(usable.x, usable.y, Math.min(frame.getWidth(), usable.width), Math.min(frame.getHeight(), usable.height));
        frame.setVisible(true);
    }

    public static void main(String args[]) {
        // Linux without a working X11: a short message instead of a Java stack trace.
        String noDisplay = LinuxDisplay.check();
        if (noDisplay != null) {
            System.err.println(noDisplay);
            System.exit(LinuxDisplay.EXIT_CODE);
        }
        java.awt.EventQueue.invokeLater(() -> {
            // Nimbus with the theme of the last run (Gruvbox the first time).
            Themes.apply(Themes.saved());
            // macOS dock; Windows and Linux have no ICON_IMAGE and show the window icons instead.
            if (!ICONS.isEmpty() && java.awt.Taskbar.isTaskbarSupported()
                    && java.awt.Taskbar.getTaskbar().isSupported(java.awt.Taskbar.Feature.ICON_IMAGE)) {
                java.awt.Taskbar.getTaskbar().setIconImage(ICONS.get(ICONS.size() - 1));
            }
            MyJFrame frame = new MyJFrame();
            frame.setVisible(true);
            frame.applyTestFlags(java.util.Arrays.asList(args));
        });
    }

    private static void later(int millis, Runnable action) {
        javax.swing.Timer timer = new javax.swing.Timer(millis, evt -> action.run());
        timer.setRepeats(false);
        timer.start();
    }

    private static String flag(java.util.List<String> args, String name) {
        int at = args.indexOf(name) + 1;
        return at == 0 || at == args.size() ? null : args.get(at);
    }

    // Test only, not a user feature: lets the release build be captured without mouse or keyboard.
    // --theme <Nome> (not saved) | --menu configuracoes | --about | --table utr|cabos|canais [--search <text>]
    // [--show-copy-menu] | --calc "<0-20|4-20>;<Unipolar|Bipolar>;<range inf>;<range sup>;<medido>" [--chart]
    // | --bitbyt <n> or --pntno <n> (types n in the converter and presses BITBYT -> PNTNO or PNTNO -> BITBYT)
    // | --scope-tip (shows the tooltip of the "?" of the converter) | --guide (opens Ajuda > Guia NMR5)
    private void applyTestFlags(java.util.List<String> args) {
        if (flag(args, "--theme") != null) {
            applyTheme(flag(args, "--theme"), false);
        }
        for (String direction : new String[] {"--bitbyt", "--pntno"}) {
            if (flag(args, direction) != null) {
                converter.input.setText(flag(args, direction));
                (direction.equals("--bitbyt") ? converter.toPntno : converter.toBitbyt).doClick();
            }
        }
        if (args.contains("--scope-tip")) {
            // The tooltip component of the "?" in a popup of its own, below the "?": the tooltip manager follows the
            // real pointer, which would hide it during the capture.
            later(1500, () -> {
                javax.swing.JToolTip tip = converter.hint.createToolTip();
                tip.setTipText(converter.hint.getToolTipText());
                java.awt.Point at = converter.hint.getLocationOnScreen();
                javax.swing.PopupFactory.getSharedInstance()
                    .getPopup(converter.hint, tip, at.x, at.y + converter.hint.getHeight() + 4).show();
            });
        }
        String[] calc = String.valueOf(flag(args, "--calc")).split(";");
        if (calc.length == 5) {
            AnalogCalculatorPanel calculator = new AnalogCalculatorPanel();
            calculator.setValues(calc[0].startsWith("0") ? operacoes.AnalogCalculator.Transducer.MA_0_20
                : operacoes.AnalogCalculator.Transducer.MA_4_20, calc[1], calc[2], calc[3], calc[4]);
            showTable(AnalogCalculatorPanel.TITLE, calculator);
            if (args.contains("--chart")) {
                calculator.chart.doClick();
            }
        }
        if ("configuracoes".equals(flag(args, "--menu"))) {
            MenuSelectionManager.defaultManager().setSelectedPath(new MenuElement[] {
                menuBar, settings, settings.getPopupMenu(), theme, theme.getPopupMenu()});
        }
        if (args.contains("--guide")) {
            // Opened 5 s later, so the main window can be captured first (a covered Swing window is not painted).
            later(5000, () -> GuideWindow.show(this));
        }
        if (args.contains("--about")) {
            java.awt.EventQueue.invokeLater(this::showAbout);
        }
        int table = args.indexOf("--table") + 1;
        if (table == 0 || table == args.size()) {
            return;
        }
        JPanel panel;
        switch (args.get(table)) {
            case "utr" -> showTable(TableRTU.TITLE, panel = new TableRTU());
            case "cabos" -> showTable(TableCableColor.TITLE, panel = new TableCableColor());
            case "canais" -> showTable(TableRtuChannels.TITLE, panel = new TableRtuChannels());
            default -> {
                return;
            }
        }
        int search = args.indexOf("--search") + 1;
        TablePanelSupport.applyTestFlags(panel, search == 0 || search == args.size() ? "" : args.get(search),
                args.contains("--show-copy-menu"));
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton ShowUTR1;
    private javax.swing.JButton jButton_show_CColor;
    private javax.swing.JDesktopPane jDesktopPane1;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    // End of variables declaration//GEN-END:variables
}
