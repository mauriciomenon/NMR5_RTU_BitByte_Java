package nmr5;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * UTR, channel/protocol and cable tables (Rust data.rs): the same data/*.csv files the Rust and Python apps ship,
 * as resources of the jar.
 */
public final class Data {

    public static final List<String> RTU_HEADERS = List.of(
        "UTR", "SOM", "Logic", "Link", "Localiza\u00e7\u00e3o", "Unidade", "Cota [m]", "Eixo");
    public static final List<String> CHANNEL_HEADERS = List.of("UTR", "Logic", "Canal", "Canal alternativo",
        "Endere\u00e7o no canal", "Protocolo", "Tipo do canal", "Baud", "IP", "Porta");
    /** Lines under the channel table (owner 20/11: the IEC 104 note moved here from the UTR tab; its UTRs get a "*"). */
    public static final List<String> CHANNEL_NOTES = List.of(
        "Fonte: database SCADA NMR5 (RANGER_SORTU + RANGER_SOPCP).",
        "Obs. UTR-506 e UTR-506-1 utilizam o protocolo IEC 60870-5-104 atualmente.");

    public static final List<String> CABLE_HEADERS = List.of("Cor", "P&B", "Par", "Fio", "Anilha", "Cor Anilha");
    public static final String CABLE_TITLE = "C\u00f3digo e Cores dos Cabos de UTRs (6006-DC-7199-E R1)";
    /** Columns of the cable table read by the group rules (Par, Fio, Anilha, Cor Anilha). */
    public static final int CABLE_PAIR = 2;
    public static final int CABLE_WIRE = 3;
    public static final int CABLE_RING = 4;
    public static final int CABLE_RING_COLOR = 5;
    /** Columns of the cable table that hold a color name (Cor, P&B, Cor Anilha): a small square of the color comes first. */
    public static final List<Integer> CABLE_COLOR_COLUMNS = List.of(0, 1, CABLE_RING_COLOR);

    /** Sober tone of a cable color name, for the square beside it (owner 19/11: few, serious colors). */
    private static final Map<String, Integer> SWATCHES = Map.ofEntries(
        Map.entry("Azul", 0x3d5a80), Map.entry("Vermelho", 0x9b3b3b), Map.entry("Cinza", 0x8a9099),
        Map.entry("Amarelo", 0xc9a43a), Map.entry("Verde", 0x4f7f5a), Map.entry("Marrom", 0x6e4f3a),
        Map.entry("Preto", 0x2b2b2b), Map.entry("Branco", 0xffffff), Map.entry("Ciano", 0x4f97a3),
        Map.entry("Rosa", 0xc48b9f), Map.entry("Laranja", 0xc27a3a), Map.entry("Violeta", 0x6d5c94));

    /** 0xRRGGBB of a cable color name, or null for a cell that is not one. */
    public static Integer colorSwatch(String name) {
        return SWATCHES.get(name);
    }

    /** Ring colors whose rows stand for a group of 9 conductors (4 pairs + Ciano). */
    public static final List<String> CABLE_GROUP_RINGS = List.of("Laranja", "Violeta");
    /** Marks of a cable group row, closed and open, before its Par value: on screen only, never copied. */
    public static final String CABLE_GROUP_CLOSED = "\u25b8";
    public static final String CABLE_GROUP_OPEN = "\u25be";
    /** Hover text of a group row, closed and open; a click, Enter or Espaco toggles it. */
    public static final List<String> CABLE_GROUP_TIPS = List.of("Abrir os 9 condutores do grupo", "Fechar o grupo");

    /** Channel columns on screen: IP and Porta leave the table and become the hover text of their rows. */
    public static final int CHANNEL_SHOWN = 8;
    /** After a value that a note under the table explains (the IEC 104 UTRs): on screen only, never copied. */
    public static final String NOTE_MARK = "*";

    /** Entries of the copy menus (right click, Editar), the same in the five apps. */
    public static final String COPY = "Copiar";
    public static final String COPY_VALUE = "Copiar valor";
    public static final String COPY_ROW = "Copiar linha";
    public static final String COPY_TABLE = "Copiar tabela";
    public static final String COPY_HEADER = "Copiar cabe\u00e7alho";
    public static final String COPY_ADDRESS = "Copiar IP e porta";

    /** Line end of copied text: the system's, the one its spreadsheets and editors expect. */
    public static final String LINE_END = System.lineSeparator();

    private Data() {
    }

    /**
     * Data rows of a table CSV (header line dropped). Quoted fields may hold commas ("127,6"); fields are trimmed
     * and blank lines skipped, like the Python reader.
     */
    public static List<List<String>> parseCsv(String text) {
        List<List<String>> rows = new ArrayList<>();
        String body = text.startsWith("\ufeff") ? text.substring(1) : text;
        for (String line : body.lines().skip(1).toList()) {
            List<StringBuilder> fields = new ArrayList<>(List.of(new StringBuilder()));
            boolean quoted = false;
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (c == '"' && quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    fields.getLast().append('"');
                    i++;
                } else if (c == '"') {
                    quoted = !quoted;
                } else if (c == ',' && !quoted) {
                    fields.add(new StringBuilder());
                } else {
                    fields.getLast().append(c);
                }
            }
            List<String> row = fields.stream().map(f -> f.toString().strip()).toList();
            if (row.stream().anyMatch(f -> !f.isEmpty())) {
                rows.add(row);
            }
        }
        return List.copyOf(rows);
    }

    static String resource(String name) {
        try (InputStream in = Data.class.getResourceAsStream("/data/" + name)) {
            if (in == null) {
                throw new IllegalStateException("recurso ausente no pacote: data/" + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static List<List<String>> rtuRows() {
        return parseCsv(resource("rtu_rows.csv"));
    }

    public static List<List<String>> channelRows() {
        return parseCsv(resource("rtu_channel_rows.csv"));
    }

    public static List<List<String>> cableRows() {
        return parseCsv(resource("cable_rows.csv"));
    }

    /** IP and port of a channel row with an IEC 104 address. */
    public record Address(String ip, String port) {
    }

    /** IP and port of a channel row with an IEC 104 address (UTR506, UTR506-1), null for serial rows. */
    public static Address channelAddress(List<String> row) {
        if (row.size() <= CHANNEL_SHOWN + 1 || row.get(CHANNEL_SHOWN).isEmpty()) {
            return null;
        }
        return new Address(row.get(CHANNEL_SHOWN), row.get(CHANNEL_SHOWN + 1));
    }

    /** Hover text of a channel row with an IEC 104 address. */
    public static String channelTip(Address a) {
        return "IEC 104 (TCP): IP " + a.ip() + ", porta " + a.port();
    }

    /** Tab-separated lines (Excel pastes them as cells). Tabs and line breaks inside a cell become spaces. */
    public static String tsv(Collection<? extends List<String>> rows) {
        return String.join(LINE_END, rows.stream()
            .map(row -> String.join("\t", row.stream().map(c -> c.replaceAll("[\t\r\n]", " ")).toList()))
            .toList());
    }

    /** A cell of a table: shown row and column. */
    public record Cell(int row, int col) {
    }

    /** The cells of `rows` laid out by row, as "Ir" marked them: one line per row, its cells tab-separated, in table order. */
    public static String cellsTsv(List<List<String>> rows, Set<Cell> cells) {
        List<Cell> marks = cells.stream()
            .sorted(Comparator.comparingInt(Cell::row).thenComparingInt(Cell::col)).toList();
        List<List<String>> lines = new ArrayList<>();
        int last = -1;
        for (Cell c : marks) {
            if (c.row() != last) {
                lines.add(new ArrayList<>());
                last = c.row();
            }
            lines.getLast().add(rows.get(c.row()).get(c.col()));
        }
        return tsv(lines);
    }

    public static boolean isCableGroup(List<String> row) {
        return CABLE_GROUP_RINGS.contains(row.get(CABLE_RING_COLOR));
    }

    /**
     * The 9 conductor rows of a Laranja/Violeta group, as in document 6006-DC-7199-E: colors repeat the first 9 (Rosa)
     * rows; pairs and wires count from the first of the group ranges ("17-20", "51-59").
     */
    public static List<List<String>> cableGroupRows(List<List<String>> cables, List<String> group) {
        int firstPair = first(group.get(CABLE_PAIR));
        int firstWire = first(group.get(CABLE_WIRE));
        List<List<String>> rows = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            List<String> row = cables.get(i);
            List<String> conductor = new ArrayList<>(List.of(
                row.get(0), row.get(1), i == 8 ? "-" : Integer.toString(firstPair + i / 2),
                String.format("%02d", firstWire + i)));
            conductor.addAll(group.subList(CABLE_RING, group.size()));
            rows.add(List.copyOf(conductor));
        }
        return rows;
    }

    private static int first(String range) {
        try {
            return Integer.parseInt(range.split("-")[0]);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            return 0;
        }
    }

    /** A row as shown in the cable table: the index in the data of the group it opens (null for any other row). */
    public record CableRow(Integer group, List<String> cells) {
    }

    /**
     * Cable rows as shown, in the order of `sort`: group rows (with their index in `cables`) and, under an open group,
     * its 9 conductors in their own order. A group sorts by its own values and its conductors follow it both ways.
     */
    public static List<CableRow> cableShown(List<List<String>> cables, Sort sort, Set<Integer> open) {
        List<CableRow> shown = new ArrayList<>();
        for (int i : sorted(cables, sort)) {
            List<String> row = cables.get(i);
            shown.add(new CableRow(isCableGroup(row) ? i : null, row));
            if (open.contains(i)) {
                cableGroupRows(cables, row).forEach(r -> shown.add(new CableRow(null, r)));
            }
        }
        return shown;
    }

    /** A table sorted by a click on a header: the column and its direction. */
    public record Sort(int col, boolean descending) {
    }

    /** Value of a number cell: ASCII digits, sign, point and exponent only (parseDouble alone also takes "NaN"). */
    private static Double number(String cell) {
        if (cell.isEmpty() || !cell.chars().allMatch(c -> c >= '0' && c <= '9' || "+-.e".indexOf(c) >= 0)) {
            return null;
        }
        try {
            return Double.parseDouble(cell);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Order of two cells: numbers (decimal comma or point, "127,6") first, by value; then text, ignoring case. */
    public static int compareCells(String a, String b) {
        Double x = number(a.strip().replace(',', '.'));
        Double y = number(b.strip().replace(',', '.'));
        if (x != null && y != null) {
            return Double.compare(x, y);
        }
        if (x != null || y != null) {
            return x != null ? -1 : 1;
        }
        return a.strip().toLowerCase(Locale.ROOT).compareTo(b.strip().toLowerCase(Locale.ROOT));
    }

    /** Indexes of `rows` in the order of `sort` (the data order without one). Stable both ways. */
    public static List<Integer> sorted(List<List<String>> rows, Sort sort) {
        List<Integer> order = new ArrayList<>(IntStream.range(0, rows.size()).boxed().toList());
        if (sort != null) {
            Comparator<Integer> by = (a, b) -> compareCells(rows.get(a).get(sort.col()), rows.get(b).get(sort.col()));
            // A stable sort with the order flipped keeps equal cells in data order, as Rust's o.reverse().
            order.sort(sort.descending() ? (a, b) -> by.compare(b, a) : by);
        }
        return order;
    }

    public enum Align { LEFT, CENTER }

    /** What a table cell holds; a column takes the highest kind of its cells (one text cell makes it a text column). */
    public enum CellKind {
        /** "", "-" or "--" (no value): does not decide the column. */
        EMPTY,
        NUMBER,
        /** Range (0-2047), hex (0x4ccc) or IP address. */
        CODE,
        TEXT;

        /** Owner 19/11 (REGRA_VISUAL.md): numbers, ranges and short codes centered, text left. */
        public Align align() {
            return this == NUMBER || this == CODE ? Align.CENTER : Align.LEFT;
        }

        public CellKind max(CellKind other) {
            return compareTo(other) >= 0 ? this : other;
        }
    }

    public static CellKind cellKind(String cell) {
        if (cell.equals("") || cell.equals("-") || cell.equals("--")) {
            return CellKind.EMPTY;
        }
        int dash = cell.indexOf('-');
        // A range may group thousands with a dot (10.000-11.023).
        boolean range = dash >= 0 && Analog.asciiDigits(cell.substring(0, dash).replace(".", ""))
            && Analog.asciiDigits(cell.substring(dash + 1).replace(".", ""));
        boolean hex = cell.startsWith("0x") && cell.length() > 2
            && cell.substring(2).chars().allMatch(c -> c < 128 && Character.digit(c, 16) >= 0);
        String[] parts = cell.split("\\.", -1);
        boolean ip = parts.length == 4 && java.util.Arrays.stream(parts).allMatch(Analog::asciiDigits);
        if (range || hex || ip) {
            return CellKind.CODE;
        }
        // A decimal comma ("127,6") is text here; sorting reads it as a number.
        return number(cell) != null ? CellKind.NUMBER : CellKind.TEXT;
    }
}
