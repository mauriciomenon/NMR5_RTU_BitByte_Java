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
import utils.MeuListener;

/**
 * @author menon
 */
public class MyJFrame extends javax.swing.JFrame {

    public MyJFrame() {
        initComponents();
        btPTNO.addActionListener(MeuListener.bitByteToPtno(bitByteInput, ptnoOutput, errorLabel));
        btBitByte.addActionListener(MeuListener.ptnoToBitByte(ptnoInput, bitByteOutput, errorLabel));
        btLimparTudo.addActionListener(evt -> clearAllFields());
        setTitle(AppInfo.windowTitle());
        // Menu added here, not in the NetBeans form: the generated layout stays untouched.
        JMenu tools = new JMenu("Ferramentas");
        tools.add(item(AnalogCalculatorPanel.TITLE, () -> showTable(AnalogCalculatorPanel.TITLE, new AnalogCalculatorPanel())));
        tools.addSeparator();
        tools.add(item("Limpar filtros/calculos", this::clearEverything));
        JMenu tables = new JMenu("Tabelas");
        tables.add(item("Canais e protocolos", () -> showTable(TableRtuChannels.TITLE, new TableRtuChannels())));
        tables.add(item("Localizacao das UTRs", () -> showTable(TableRTU.TITLE, new TableRTU())));
        tables.add(item("Cores dos cabos", () -> showTable(TableCableColor.TITLE, new TableCableColor())));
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
        help.add(item("Sobre", this::showAbout));
        setJMenuBar(menuBar);
        themeSections();
        pack();
    }

    private final JMenuBar menuBar = new JMenuBar();
    private final JMenu settings = new JMenu("Configuracoes");
    private final JMenu help = new JMenu("Ajuda");
    private final JMenu theme = new JMenu("Tema");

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
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        bitByteInput = new javax.swing.JTextField();
        btPTNO = new javax.swing.JButton();
        ptnoOutput = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        ptnoInput = new javax.swing.JTextField();
        btBitByte = new javax.swing.JButton();
        bitByteOutput = new javax.swing.JTextField();
        btLimparTudo = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        ShowUTR1 = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        jButton_show_CColor = new javax.swing.JButton();
        errorLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 10)); // NOI18N
        jLabel4.setText("Sugestoes/erros: Menon");

        // A single space reserves the error line at pack(); an empty label has zero height and
        // the first error message would push jLabel4 out of the packed window.
        errorLabel.setText(" ");

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel7.setText("Conversao de Pontos Digitais SCADA ");

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel8.setText("IEC-870-5 SDRM");

        jPanel1.setBackground(new java.awt.Color(204, 204, 204));

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel1.setText("Conversor BitByte --> PTNO ");

        jLabel2.setText("BitByte");

        btPTNO.setText("Calcular PTNO");

        ptnoOutput.setEditable(false);

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel6.setText("Conversor PTNO --> BitByte ");

        jLabel3.setText("PTNO");

        btBitByte.setText("Calcular BitByte");

        bitByteOutput.setEditable(false);

        btLimparTudo.setText("Limpar");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addGap(18, 18, 18)
                                .addComponent(bitByteInput, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btPTNO))
                            .addComponent(jLabel1))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(ptnoOutput, javax.swing.GroupLayout.DEFAULT_SIZE, 125, Short.MAX_VALUE)
                            .addComponent(bitByteOutput))
                        .addGap(57, 57, 57))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(23, 23, 23)
                                .addComponent(ptnoInput, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btBitByte)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(25, 25, 25)
                                .addComponent(btLimparTudo)))
                        .addGap(200, 200, 200))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(bitByteInput, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btPTNO)
                    .addComponent(ptnoOutput, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(btLimparTudo))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(ptnoInput, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btBitByte)
                        .addComponent(bitByteOutput, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel5.setText("Localizacao Fisica, Logica e Codigo SOM");

        ShowUTR1.setText("Localizacao das UTRs");
        ShowUTR1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ShowUTR1ActionPerformed(evt);
            }
        });

        jLabel9.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel9.setText("Codigo de cores dos fios das UTRs (Preto e Branco, Coloridos, 8 ou 9 fios)");

        jButton_show_CColor.setText("Codigo e Cores dos Cabos de UTRs");
        jButton_show_CColor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton_show_CColorActionPerformed(evt);
            }
        });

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
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel4)
                    .addComponent(errorLabel)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addComponent(jLabel7)
                            .addGap(240, 240, 240)
                            .addComponent(jLabel8)
                            .addGap(25, 25, 25))))
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8))
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(errorLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void ShowUTR1ActionPerformed(java.awt.event.ActionEvent evt) {
        showTable(TableRTU.TITLE, new TableRTU());
    }

    private void jButton_show_CColorActionPerformed(java.awt.event.ActionEvent evt) {
        showTable(TableCableColor.TITLE, new TableCableColor());
    }

    private void clearAllFields() {
        bitByteInput.setText("");
        ptnoOutput.setText("");
        ptnoInput.setText("");
        bitByteOutput.setText("");
        errorLabel.setText("");
    }

    private void showTable(String title, JPanel contentPane) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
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

    public javax.swing.JLabel getErrorLabel() {
        return errorLabel;
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            // Nimbus with the theme of the last run (Gruvbox the first time).
            Themes.apply(Themes.saved());
            MyJFrame frame = new MyJFrame();
            frame.setVisible(true);
            frame.applyTestFlags(java.util.Arrays.asList(args));
        });
    }

    private static String flag(java.util.List<String> args, String name) {
        int at = args.indexOf(name) + 1;
        return at == 0 || at == args.size() ? null : args.get(at);
    }

    // Test only, not a user feature: lets the release build be captured without mouse or keyboard.
    // --theme <Nome> (not saved) | --menu configuracoes | --about | --table utr|cabos|canais [--search <text>]
    // [--show-copy-menu] | --calc "<0-20|4-20>;<Unipolar|Bipolar>;<range inf>;<range sup>;<medido>" [--chart]
    private void applyTestFlags(java.util.List<String> args) {
        if (flag(args, "--theme") != null) {
            applyTheme(flag(args, "--theme"), false);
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
    private javax.swing.JTextField bitByteInput;
    private javax.swing.JTextField bitByteOutput;
    private javax.swing.JButton btBitByte;
    private javax.swing.JButton btLimparTudo;
    private javax.swing.JButton btPTNO;
    private javax.swing.JLabel errorLabel;
    private javax.swing.JButton jButton_show_CColor;
    private javax.swing.JDesktopPane jDesktopPane1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JTextField ptnoInput;
    private javax.swing.JTextField ptnoOutput;
    // End of variables declaration//GEN-END:variables
}
