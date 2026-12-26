package nmr5.ui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Image;
import java.awt.KeyboardFocusManager;
import java.awt.Taskbar;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.MenuElement;
import javax.swing.MenuSelectionManager;
import javax.swing.WindowConstants;
import javax.swing.text.JTextComponent;
import nmr5.Analog;
import nmr5.App;
import nmr5.Bitbyte;
import nmr5.Data;
import nmr5.Display;
import nmr5.Search;
import nmr5.Theme;

/**
 * Main window (Rust main.rs MainView): native menu bar with one table of keys, the five tabs, the theme square, the
 * table state (sort, search marks, open cable groups, selected cell), copy, the error log hook and the capture flags.
 */
public final class Main {

    /** A tab of the window; each has one table, so the tab also names its table (selection, menus, copy). */
    enum Tab {
        ANALOG("Pontos Anal\u00f3gicos"),
        BITBYTE(Bitbyte.TAB),
        RTU("Localiza\u00e7\u00e3o das UTRs"),
        CHANNELS("Canais e Protocolos"),
        CABLES("Cabos");

        final String label;

        Tab(String label) {
            this.label = label;
        }

        /** Tables a click on a header sorts. */
        boolean sortable() {
            return this == RTU || this == CHANNELS || this == CABLES;
        }
    }

    /** A command of a menu entry or of its key. */
    enum Command { CLEAR, QUIT, COPY, COPY_TABLE, SELECT_ALL, TAB_0, TAB_1, TAB_2, TAB_3, TAB_4, CHART, GUIDE,
        GUIDE_BROWSER, ABOUT }

    /** The key of each menu command, in one place; the menus show it ("Ctrl+Shift+C"). */
    static final Map<Command, KeyStroke> KEYS = new EnumMap<>(Map.ofEntries(
        Map.entry(Command.QUIT, KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK)),
        Map.entry(Command.COPY, KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK)),
        Map.entry(Command.COPY_TABLE,
            KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK)),
        Map.entry(Command.SELECT_ALL, KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK)),
        Map.entry(Command.TAB_0, KeyStroke.getKeyStroke(KeyEvent.VK_1, InputEvent.CTRL_DOWN_MASK)),
        Map.entry(Command.TAB_1, KeyStroke.getKeyStroke(KeyEvent.VK_2, InputEvent.CTRL_DOWN_MASK)),
        Map.entry(Command.TAB_2, KeyStroke.getKeyStroke(KeyEvent.VK_3, InputEvent.CTRL_DOWN_MASK)),
        Map.entry(Command.TAB_3, KeyStroke.getKeyStroke(KeyEvent.VK_4, InputEvent.CTRL_DOWN_MASK)),
        Map.entry(Command.TAB_4, KeyStroke.getKeyStroke(KeyEvent.VK_5, InputEvent.CTRL_DOWN_MASK)),
        Map.entry(Command.CHART, KeyStroke.getKeyStroke(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK)),
        Map.entry(Command.GUIDE, KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0))));

    /** (label, command) of a menu entry; null: a separator. Exibir's tab entries take their labels from Tab. */
    record Item(String label, Command command) {
    }

    static final String THEME_MENU = "Tema";
    /** The menus of the bar, as the Rust MENUS; Configuracoes holds only Tema (the themes). */
    static final List<Map.Entry<String, List<Item>>> MENUS = List.of(
        Map.entry("Arquivo", List.of(new Item("Limpar filtros/c\u00e1lculos", Command.CLEAR), new Item("Sair", Command.QUIT))),
        Map.entry("Editar", List.of(new Item(Data.COPY, Command.COPY), new Item(Data.COPY_TABLE, Command.COPY_TABLE),
            new Item("Selecionar tudo", Command.SELECT_ALL))),
        // Owner 26/11: a separator before Grafico da escala, as the Python 2.0.0 menus.
        Map.entry("Exibir", List.of(new Item(Tab.ANALOG.label, Command.TAB_0), new Item(Tab.BITBYTE.label, Command.TAB_1),
            new Item(Tab.RTU.label, Command.TAB_2), new Item(Tab.CHANNELS.label, Command.TAB_3),
            new Item(Tab.CABLES.label, Command.TAB_4), new Item(null, null), new Item(Chart.NAME, Command.CHART))),
        Map.entry("Configura\u00e7\u00f5es", List.of(new Item(THEME_MENU, null))),
        Map.entry("Ajuda", List.of(new Item(GuideWindow.NAME, Command.GUIDE),
            new Item("Guia no navegador", Command.GUIDE_BROWSER), new Item(About.NAME, Command.ABOUT))));

    /** A selected cell (row -1: the whole table, after Selecionar tudo). */
    record Selection(Tab tab, int row, int col) {
    }

    /** A table as on screen and as copied, built in one place (table()) so its rows, cable groups and addresses line up. */
    record Shown(List<String> headers, List<List<String>> rows, List<Integer> groups, List<Data.Address> addresses) {
        static Shown of(List<String> headers, List<List<String>> rows) {
            List<Integer> none = new ArrayList<>();
            List<Data.Address> noAddress = new ArrayList<>();
            rows.forEach(r -> {
                none.add(null);
                noAddress.add(null);
            });
            return new Shown(headers, rows, none, noAddress);
        }

        String tsv() {
            List<List<String>> all = new ArrayList<>();
            all.add(headers);
            all.addAll(rows);
            return Data.tsv(all);
        }
    }

    final JFrame frame = new JFrame(App.windowTitle());
    final JTabbedPane tabs = new JTabbedPane();
    final AnalogTab analog;
    final DigitalTab digital;
    final TableTab rtuTab;
    final TableTab channelTab;
    final TableTab cableTab;
    final List<List<String>> rtu = Data.rtuRows();
    final List<List<String>> channels = Data.channelRows();
    final List<List<String>> cables = Data.cableRows();
    /** Indexes of the Laranja/Violeta cable rows shown open (9 conductors). */
    final Set<Integer> openGroups = new HashSet<>();
    /** Column and direction of each sortable table whose header was clicked (data order until then). */
    final Map<Tab, Data.Sort> sorts = new EnumMap<>(Tab.class);
    Selection selection;
    /** Cells "Ir" (or Enter in the search field) marked in the UTR table: (shown row, column). */
    Set<Data.Cell> found = new HashSet<>();
    /** Row of the cable table last clicked: Enter and Space open or close its group. */
    Integer currentCable;
    /** Theme of this run only (capture flag --theme): not saved. */
    private final List<JRadioButtonMenuItem> themeItems = new ArrayList<>();
    private final JMenuBar menuBar = new JMenuBar();
    Chart.Window chartWindow;
    About about;
    GuideWindow guide;

    private Main() {
        analog = new AnalogTab(this);
        digital = new DigitalTab(this);
        rtuTab = new TableTab(this, Tab.RTU, null, List.of());
        channelTab = new TableTab(this, Tab.CHANNELS, null, Data.CHANNEL_NOTES);
        cableTab = new TableTab(this, Tab.CABLES, Data.CABLE_TITLE, List.of());
        for (Tab tab : Tab.values()) {
            JComponent page = switch (tab) {
                case ANALOG -> Ui.scrolled(analog);
                case BITBYTE -> Ui.scrolled(digital);
                case RTU -> rtuTab;
                case CHANNELS -> channelTab;
                case CABLES -> cableTab;
            };
            tabs.addTab(tab.label, page);
            tabs.setTabComponentAt(tab.ordinal(), new TabLabel(tabs, tab.ordinal(), tab.label));
        }
        // A field of the old tab may hold the focus; once it is off screen, keys would reach nothing.
        tabs.addChangeListener(e -> {
            tabs.revalidate();
            tabs.requestFocusInWindow();
        });
        tabs.setFocusable(true);
        JPanel content = new JPanel(new Ui.Centered(Ui.MAX_W, Ui.MARGIN));
        // The theme square at the right end of the tabs (added first: painted over the tab strip); a click shows the
        // next theme.
        content.add(new ThemeSquare(this));
        content.add(tabs);
        frame.setContentPane(content);
        buildMenus();
        frame.setJMenuBar(menuBar);
        frame.setIconImages(ICONS);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        Ui.pack(frame, 1060, 760);
        frame.setLocationRelativeTo(null);
    }

    /** App icon (resources/icon) for every window: the system picks the size for title bar, taskbar and Alt+Tab. */
    static final List<Image> ICONS = icons();

    private static List<Image> icons() {
        List<Image> icons = new ArrayList<>();
        for (int size : new int[] {16, 20, 24, 32, 40, 48, 64, 96, 128, 256}) {
            try {
                icons.add(ImageIO.read(Main.class.getResource("/icon/nmr5_" + size + ".png")));
            } catch (java.io.IOException | IllegalArgumentException missing) {
                // A missing size only costs that size, never the app.
                App.log("---- icone " + size + ": " + missing);
            }
        }
        return List.copyOf(icons);
    }

    private void buildMenus() {
        for (Map.Entry<String, List<Item>> menu : MENUS) {
            JMenu m = new JMenu(menu.getKey());
            for (Item item : menu.getValue()) {
                if (item.label() == null) {
                    m.addSeparator();
                } else if (item.command() == null) {
                    // Configuracoes > Tema: the 7 themes, the one on screen checked.
                    JMenu themes = new JMenu(THEME_MENU);
                    // A row of the open menu (30 px), not a title of the bar.
                    themes.setMargin(new java.awt.Insets(5, 8, 5, 12));
                    ButtonGroup group = new ButtonGroup();
                    for (int i = 0; i < Theme.THEMES.size(); i++) {
                        int index = i;
                        JRadioButtonMenuItem t = new JRadioButtonMenuItem(Theme.THEMES.get(i).name());
                        t.addActionListener(e -> setTheme(index, true));
                        group.add(t);
                        themes.add(t);
                        themeItems.add(t);
                    }
                    m.add(themes);
                } else {
                    JMenuItem entry = new JMenuItem(item.label());
                    entry.setAccelerator(KEYS.get(item.command()));
                    entry.addActionListener(e -> run(item.command()));
                    m.add(entry);
                }
            }
            menuBar.add(m);
            // Each title 80 px wide, or what a longer name needs, and 28 px high (Rust menu bar).
            Dimension size = m.getPreferredSize();
            m.setPreferredSize(new Dimension(Math.max(80, size.width), 28));
        }
        checkTheme();
    }

    private void checkTheme() {
        themeItems.get(Theme.current()).setSelected(true);
    }

    void run(Command command) {
        switch (command) {
            case CLEAR -> clear();
            // Ends the app, also with the chart, Sobre or the guide open.
            case QUIT -> System.exit(0);
            case COPY -> copySelection();
            case COPY_TABLE -> copy(table(currentTab()).tsv());
            case SELECT_ALL -> selectAll();
            case TAB_0, TAB_1, TAB_2, TAB_3, TAB_4 -> tabs.setSelectedIndex(command.ordinal() - Command.TAB_0.ordinal());
            case CHART -> openChart();
            case GUIDE -> guide = GuideWindow.open(guide, frame);
            case GUIDE_BROWSER -> GuideWindow.openInBrowser();
            case ABOUT -> about = About.open(about, frame);
        }
    }

    Tab currentTab() {
        return Tab.values()[tabs.getSelectedIndex()];
    }

    void openChart() {
        chartWindow = Chart.Window.open(chartWindow, this);
    }

    /** Configuracoes > Tema (and the theme square): show theme `index` in every window, kept for the next run. */
    void setTheme(int index, boolean save) {
        Theme.set(index);
        if (save) {
            Theme.save(index);
        }
        Look.apply();
        checkTheme();
        changed();
    }

    /** Rows of a table in the order on screen (the data order until a header is clicked). */
    private List<List<String>> sorted(Tab tab, List<List<String>> rows) {
        return Data.sorted(rows, sorts.get(tab)).stream().map(rows::get).toList();
    }

    /**
     * The table of a tab as on screen: in the order of the header clicked, the UTRs with the text of the search
     * field, the open cable groups with their conductors.
     */
    Shown table(Tab tab) {
        return switch (tab) {
            case ANALOG -> Shown.of(Analog.ANALOG_HEADERS, Analog.analogRows(analog.calc));
            case BITBYTE -> Shown.of(Bitbyte.RANGE_HEADERS, Bitbyte.RANGES);
            case RTU -> {
                List<List<String>> rows = sorted(tab, rtu);
                yield Shown.of(Data.RTU_HEADERS, Search.matchingRows(rows, rtuTab.searchText()).stream()
                    .map(rows::get).toList());
            }
            case CHANNELS -> {
                List<List<String>> rows = sorted(tab, channels);
                Shown shown = Shown.of(Data.CHANNEL_HEADERS.subList(0, Data.CHANNEL_SHOWN),
                    rows.stream().map(r -> r.subList(0, Data.CHANNEL_SHOWN)).toList());
                yield new Shown(shown.headers(), shown.rows(), shown.groups(),
                    rows.stream().map(Data::channelAddress).toList());
            }
            case CABLES -> {
                List<Data.CableRow> shown = Data.cableShown(cables, sorts.get(tab), openGroups);
                Shown plain = Shown.of(Data.CABLE_HEADERS, shown.stream().map(Data.CableRow::cells).toList());
                yield new Shown(plain.headers(), plain.rows(), shown.stream().map(Data.CableRow::group).toList(),
                    plain.addresses());
            }
        };
    }

    /** Something the tables, fields or charts show changed: every view reads the state again. */
    void changed() {
        analog.sync();
        digital.refresh();
        rtuTab.refresh();
        channelTab.refresh();
        cableTab.refresh();
        frame.repaint();
        if (chartWindow != null && chartWindow.isDisplayable()) {
            chartWindow.sync();
        }
    }

    /** A click on header `col` of a sortable table: ascending, the same header again flips the direction. */
    void sortBy(Tab tab, int col) {
        if (!tab.sortable()) {
            return;
        }
        Data.Sort old = sorts.get(tab);
        sorts.put(tab, new Data.Sort(col, old != null && old.col() == col && !old.descending()));
        // Rows move: a selected row index would point elsewhere; the "Ir" marks are found again on the new order.
        selection = null;
        currentCable = null;
        if (tab == Tab.RTU && !found.isEmpty()) {
            find();
        }
        changed();
    }

    /** "Ir" (or Enter in the search field): every cell of the rows on screen that holds the text gets the found color. */
    void find() {
        selection = null;
        // shortcut: no scroll to the first mark; the filter already puts the matching rows at the top.
        found = Search.matchingCells(table(Tab.RTU).rows(), rtuTab.searchText());
        changed();
    }

    /** Typing in the search field filters the rows and drops the marks and the selection. */
    void searchEdited() {
        found = new HashSet<>();
        selection = null;
        changed();
    }

    /** Arquivo > Limpar filtros/calculos: converter, calculator, search and selections back to the start. */
    void clear() {
        digital.clear();
        analog.clear();
        rtuTab.clearSearch();
        found = new HashSet<>();
        selection = null;
        tabs.requestFocusInWindow();
        changed();
    }

    void selectCell(Tab tab, int row, int col, Component table) {
        found = new HashSet<>();
        selection = new Selection(tab, row, col);
        if (tab == Tab.CABLES) {
            currentCable = row;
        }
        // Out of any text field, so Ctrl+C copies the cell.
        table.requestFocusInWindow();
        changed();
    }

    /**
     * The selection after table `tab` went from `before` to `now`: none when a point of the calculator came, went or
     * moved ("Atual"), since the index of the selected row would point to another one.
     */
    static Selection kept(Selection s, Tab tab, Shown before, Shown now) {
        boolean cell = s != null && s.tab() == tab && s.row() >= 0;
        return cell && !points(before).equals(points(now)) ? null : s;
    }

    private static List<String> points(Shown table) {
        return table.rows().stream().map(List::getFirst).toList();
    }

    /** Opens or closes cable group `group`: the rows below it move, so the selected cell would point elsewhere. */
    void toggleGroup(int group) {
        if (!openGroups.remove(group)) {
            openGroups.add(group);
        }
        selection = null;
        changed();
    }

    /** Text of cell (row, col) of a table as copied, empty outside it. */
    String cellText(Tab tab, int row, int col) {
        List<List<String>> rows = table(tab).rows();
        return row >= 0 && row < rows.size() && col >= 0 && col < rows.get(row).size() ? rows.get(row).get(col) : "";
    }

    /** The text field with the focus, also while a menu is open: the menu holds the focus only for a moment. */
    static JTextComponent focusedField() {
        Component owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getPermanentFocusOwner();
        return owner instanceof JTextComponent field ? field : null;
    }

    /**
     * Editar > Copiar: the focused field's selection (or its whole text), else the selected cell, else the selected
     * table, else the cells "Ir" marked (laid out by row).
     */
    void copySelection() {
        JTextComponent field = focusedField();
        Tab tab = currentTab();
        String text = null;
        if (field != null) {
            String selected = field.getSelectedText();
            text = selected == null || selected.isEmpty() ? field.getText() : selected;
        } else if (selection != null && selection.tab() == tab) {
            // Only the tab on screen: a selection left on another tab is not shown, so it is not copied.
            text = selection.row() < 0 ? table(tab).tsv() : cellText(tab, selection.row(), selection.col());
        } else if (tab == Tab.RTU && !found.isEmpty()) {
            text = Data.cellsTsv(table(Tab.RTU).rows(), found);
        }
        if (text != null) {
            copy(text);
        }
    }

    /** Editar > Selecionar tudo: the focused field's text, else the table of the tab. */
    void selectAll() {
        JTextComponent field = focusedField();
        if (field != null) {
            field.selectAll();
            return;
        }
        // The whole table replaces the "Ir" marks, as a click on a cell does.
        found = new HashSet<>();
        selection = new Selection(currentTab(), -1, 0);
        changed();
    }

    static void copy(String text) {
        copy(text, Toolkit.getDefaultToolkit().getSystemClipboard());
    }

    /** Nothing to copy (an empty field or cell) keeps what the clipboard holds. */
    static void copy(String text, Clipboard clipboard) {
        if (text.isEmpty()) {
            return;
        }
        try {
            clipboard.setContents(new StringSelection(text), null);
        } catch (IllegalStateException busy) {
            // Another program holds the clipboard: the copy is lost, the app goes on.
            App.log("---- copiar: " + busy);
            Ui.warn("Nada copiado: \u00e1rea de transfer\u00eancia ocupada por outro programa.");
        }
    }

    // ---- errors: the log of the Rust panic hook; the app closes only on a critical event ----

    private static volatile boolean shown;

    /** Writes an uncaught error to the log (time, version, thread, trace); closes on a critical one. */
    static void uncaught(Thread thread, Throwable error) {
        StringWriter trace = new StringWriter();
        error.printStackTrace(new PrintWriter(trace));
        App.log("---- " + LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS) + ", versao " + App.version() + ", thread "
            + thread.getName() + System.lineSeparator() + trace.toString().strip());
        System.err.println(trace);
        if (critical(error, shown)) {
            System.exit(1);
        }
    }

    /**
     * Decision 23-24/11: an error in an event goes to the log and the app goes on; out of memory, a broken invariant
     * or a failure before the main window is shown closes it.
     */
    static boolean critical(Throwable error, boolean windowShown) {
        return error instanceof OutOfMemoryError || error instanceof AssertionError || !windowShown;
    }

    /** Warnings of Swing and AWT (java.util.logging) also go to the log: the exe has no console. */
    private static void logWarnings() {
        Handler handler = new Handler() {
            @Override
            public void publish(LogRecord r) {
                if (r.getLevel().intValue() >= Level.WARNING.intValue()) {
                    String cause = r.getThrown() == null ? "" : " " + r.getThrown();
                    App.log("---- aviso " + r.getLoggerName() + ": " + r.getMessage() + cause);
                }
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        handler.setLevel(Level.WARNING);
        Logger.getLogger("").addHandler(handler);
    }

    // ---- capture flags: show a state without clicking (capture scripts) ----

    private static String arg(List<String> args, String name) {
        int at = args.indexOf(name) + 1;
        return at == 0 || at == args.size() ? null : args.get(at);
    }

    private void applyFlags(List<String> args) {
        // "--tab N" opens tab N (0-4).
        String tab = arg(args, "--tab");
        if (tab != null && tab.matches("[0-4]")) {
            tabs.setSelectedIndex(Integer.parseInt(tab));
        }
        // "--bitbyt N" / "--pntno N" fill BITBYTE -> PNTNO / PNTNO -> BITBYTE and convert.
        for (int i = 0; i < 2; i++) {
            String text = arg(args, i == 0 ? "--bitbyt" : "--pntno");
            if (text != null) {
                digital.convertText(i, text);
            }
        }
        // "--eng X" types X in Valor de ENG.
        String eng = arg(args, "--eng");
        if (eng != null) {
            analog.type(Analog.Field.ENG, eng);
        }
        // "--search TEXT" types TEXT in the search of Localizacao das UTRs and presses Ir.
        String search = arg(args, "--search");
        if (search != null) {
            rtuTab.typeSearch(search);
            find();
        }
        // "--sort 6" / "--sort 6,6": header 6 of the tab's table clicked once / twice.
        String sort = arg(args, "--sort");
        if (sort != null) {
            Tab t = currentTab();
            int count = table(t).headers().size();
            for (String col : sort.split(",")) {
                if (col.matches("\\d+") && Integer.parseInt(col) < count) {
                    sortBy(t, Integer.parseInt(col));
                }
            }
        }
        if (args.contains("--chart")) {
            openChart();
        }
        if (args.contains("--guide")) {
            run(Command.GUIDE);
        }
        if (args.contains("--about")) {
            run(Command.ABOUT);
        }
        // "--menu N" opens menu N (0-4) of the bar; "--menu 3 --themes": Configuracoes with Tema open.
        String menu = arg(args, "--menu");
        if (menu != null && menu.matches("[0-4]")) {
            EventQueue.invokeLater(() -> openMenu(Integer.parseInt(menu), args.contains("--themes")));
        }
    }

    private void openMenu(int index, boolean themes) {
        JMenu m = menuBar.getMenu(index);
        List<MenuElement> path = new ArrayList<>(List.of(menuBar, m, m.getPopupMenu()));
        if (themes) {
            JMenu tema = (JMenu) m.getMenuComponent(0);
            path.add(tema);
            path.add(tema.getPopupMenu());
        }
        MenuSelectionManager.defaultManager().setSelectedPath(path.toArray(MenuElement[]::new));
    }

    /** Name of a tab, bold while its tab is the one shown (Rust: bold active tab). */
    static final class TabLabel extends javax.swing.JLabel {
        private final JTabbedPane tabs;
        private final int index;

        TabLabel(JTabbedPane tabs, int index, String text) {
            super(text);
            this.tabs = tabs;
            this.index = index;
        }

        @Override
        public java.awt.Font getFont() {
            java.awt.Font font = super.getFont();
            return font == null || tabs == null ? font
                : font.deriveFont(tabs.getSelectedIndex() == index ? java.awt.Font.BOLD : java.awt.Font.PLAIN);
        }
    }

    /** The 14 px theme square at the right end of the tabs, 6 px above their line: a click shows the next theme. */
    static final class ThemeSquare extends JComponent {
        private boolean hover;

        ThemeSquare(Main main) {
            setToolTipText("tema");
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    main.setTheme((Theme.current() + 1) % Theme.THEMES.size(), true);
                }

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(14 + 4, 33);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Ui.role(hover ? Theme.Palette::accentHover : Theme.Palette::accent));
            g2.fillRoundRect(0, getHeight() - 6 - 14, 14, 14, 4, 4);
            g2.dispose();
        }
    }

    public static void main(String[] argv) {
        Thread.setDefaultUncaughtExceptionHandler(Main::uncaught);
        logWarnings();
        // Linux or FreeBSD without a working X11: a short message instead of a Java stack trace.
        String noDisplay = Display.check();
        if (noDisplay != null) {
            System.err.println(noDisplay);
            App.log("---- aviso" + System.lineSeparator() + noDisplay);
            System.exit(Display.EXIT_CODE);
        }
        List<String> args = List.of(argv);
        // The theme of the last run; "--theme KEY" (capture scripts) shows another one for this run only.
        Theme.set(Theme.load());
        int flagTheme = Theme.indexOf(String.valueOf(arg(args, "--theme")));
        if (flagTheme >= 0) {
            Theme.set(flagTheme);
        }
        EventQueue.invokeLater(() -> {
            Look.apply();
            if (!ICONS.isEmpty() && Taskbar.isTaskbarSupported()
                    && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
                Taskbar.getTaskbar().setIconImage(ICONS.get(ICONS.size() - 1));
            }
            Main main = new Main();
            main.changed();
            Ui.show(main.frame);
            shown = true;
            main.applyFlags(args);
        });
    }
}
