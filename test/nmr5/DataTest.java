package nmr5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/**
 * Tables of the Rust data.rs tests, against outside references: document 6006-DC-7199-E R1 (cable groups) and the
 * SCADA database extract (channel rows; tools/gen_rtu_channel_table.py writes the CSV from it).
 */
class DataTest {

    private static List<String> row(String... cells) {
        return List.of(cells);
    }

    @Test
    void tsvPastesAsCells() {
        assertEquals("UTR501\t1" + Data.LINE_END + "a b\tc d", Data.tsv(List.of(row("UTR501", "1"), row("a\tb", "c\nd"))));
    }

    @Test
    void onlyTheIec104RowsGetAnAddressTip() {
        List<String> tips = Data.channelRows().stream().map(Data::channelAddress).filter(a -> a != null)
            .map(Data::channelTip).toList();
        assertEquals(List.of("IEC 104 (TCP): IP 172.31.93.14, porta 2404", "IEC 104 (TCP): IP 172.31.93.56, porta 2404"),
            tips);
        assertEquals(List.of("IP", "Porta"), Data.CHANNEL_HEADERS.subList(Data.CHANNEL_SHOWN, Data.CHANNEL_HEADERS.size()));
        // The "*" of the table marks exactly the rows the note is about.
        List<String> marked = Data.channelRows().stream().filter(r -> Data.channelAddress(r) != null)
            .map(r -> r.get(0)).toList();
        assertEquals(List.of("UTR506", "UTR506-1"), marked);
    }

    @Test
    void cellKindsGiveTheColumnAlignment() {
        Object[][] kinds = {{"6553", Data.CellKind.NUMBER}, {"-0.00152593", Data.CellKind.NUMBER},
            {"1.23457e+06", Data.CellKind.NUMBER}, {"0x4ccc", Data.CellKind.CODE}, {"0-2047", Data.CellKind.CODE},
            {"10000-11023", Data.CellKind.CODE}, {"10.0.0.1", Data.CellKind.CODE}, {"--", Data.CellKind.EMPTY},
            {"", Data.CellKind.EMPTY}, {"UTR501", Data.CellKind.TEXT}, {"C-D", Data.CellKind.TEXT},
            {"inf", Data.CellKind.TEXT}, {"NaN", Data.CellKind.TEXT}, {"PNTNO = BITBYT", Data.CellKind.TEXT},
            {"127,6", Data.CellKind.TEXT}, {"10.000-11.023", Data.CellKind.CODE}};
        for (Object[] k : kinds) {
            assertEquals(k[1], Data.cellKind((String) k[0]), (String) k[0]);
        }
        assertEquals(Data.Align.CENTER, Data.CellKind.NUMBER.align());
        assertEquals(Data.Align.CENTER, Data.CellKind.CODE.align());
        assertEquals(Data.Align.LEFT, Data.CellKind.TEXT.align());
        // A column of ranges with one "-" (pseudo point) stays a centered code column.
        assertEquals(Data.CellKind.CODE, Data.cellKind("-").max(Data.cellKind("0-2047")));
    }

    @Test
    void csvHeadersAreThePythonAndRustOnes() throws IOException {
        assertEquals("utr,som,logic,link,localizacao,unidade,cota,eixo", Data.resource("rtu_rows.csv").lines().findFirst().orElseThrow());
        assertEquals("cor,pb,par,fio,anilha,corAnilha", Data.resource("cable_rows.csv").lines().findFirst().orElseThrow());
        assertEquals("utr,logic,canal,canal_alternativo,endereco,protocolo,tipo_canal,baud,ip,porta",
            Data.resource("rtu_channel_rows.csv").lines().findFirst().orElseThrow());
    }

    @Test
    void rtuTableHas66RowsEndingWithSemd() {
        List<List<String>> rtu = Data.rtuRows();
        assertEquals(66, rtu.size());
        assertTrue(rtu.stream().allMatch(r -> r.size() == 8));
        assertEquals(row("SEMD1", "-", "102", "68", "-", "-", "-", "-"), rtu.get(64));
        assertEquals(row("SEMD3", "-", "105", "72", "-", "-", "-", "-"), rtu.get(65));
        assertEquals(66, rtu.stream().map(r -> r.get(0)).distinct().count());
        // Quoted decimal comma stays one field; accents of the shared CSV read as UTF-8.
        assertEquals("127,6", rtu.stream().filter(r -> r.get(0).equals("UTR532")).findFirst().orElseThrow().get(6));
        assertEquals("Casa de For\u00e7a", rtu.get(0).get(4));
        assertEquals("A001R001", rtu.get(0).get(1));
    }

    @Test
    void channelTableRowsMatchTheDatabase() {
        List<List<String>> ch = Data.channelRows();
        assertEquals(66, ch.size());
        assertTrue(ch.stream().allMatch(r -> r.size() == Data.CHANNEL_HEADERS.size()));
        // Same UTRs and Logic, in the same order, as the UTR table.
        List<List<String>> rtu = Data.rtuRows();
        for (int i = 0; i < rtu.size(); i++) {
            assertEquals(List.of(rtu.get(i).get(0), rtu.get(i).get(2)), ch.get(i).subList(0, 2));
        }
        Map<String, List<String>> by = new HashMap<>();
        ch.forEach(r -> by.put(r.get(0), r));
        assertEquals(row("UTR501", "1", "1", "129", "1", "IEC 60870-5-101", "PCI", "19200", "", ""), by.get("UTR501"));
        assertEquals(row("UTR506", "6", "73", "201", "1", "IEC 60870-5-104", "TCP", "", "172.31.93.14", "2404"),
            by.get("UTR506"));
        assertEquals("172.31.93.56", by.get("UTR506-1").get(8));
        assertEquals(row("105", "71"), by.get("SEMD3").subList(1, 3));
    }

    // RANGER_SORTU + RANGER_SOPCP of the database extract give the same rows (the rule of tools/gen_rtu_channel_table.py).
    @Test
    void channelRowsEqualTheDatabaseExtract() throws IOException {
        Path db = Path.of("docs/banco_scada");
        Map<String, Map<String, String>> rtus = new HashMap<>();
        readExtract(db.resolve("RANGER_SORTU.csv")).forEach(r -> rtus.put(r.get("RTUNAM"), r));
        Map<String, Map<String, String>> channels = new HashMap<>();
        readExtract(db.resolve("RANGER_SOPCP.csv")).forEach(r -> channels.put(r.get("CHANUM"), r));
        for (List<String> shown : Data.channelRows()) {
            Map<String, String> rtu = rtus.get(shown.get(0));
            Map<String, String> channel = channels.getOrDefault(rtu.get("CHANUM"), Map.of());
            boolean tcp = "TCP".equals(channel.get("CHWTYP"));
            String protocol = Map.of("101", "IEC 60870-5-101", "104", "IEC 60870-5-104")
                .getOrDefault(rtu.get("SPROTO"), rtu.get("SPROTO"));
            assertEquals(row(shown.get(0), rtu.get("RTUNUM"), rtu.get("CHANUM"), channel.getOrDefault("ALTCHN", ""),
                rtu.get("PHYADD"), protocol, channel.getOrDefault("CHWTYP", ""),
                tcp ? "" : channel.getOrDefault("BAUD", ""), tcp ? channel.get("UDPIPA") : "",
                tcp ? channel.get("UDPRSK") : ""), shown, shown.get(0));
        }
    }

    /** Rows of a database extract as column -> value (plain CSV: the extracts quote no field with a comma). */
    private static List<Map<String, String>> readExtract(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        String[] head = lines.get(0).replace("\ufeff", "").split(",", -1);
        List<Map<String, String>> rows = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            String[] cells = line.split(",", -1);
            Map<String, String> r = new HashMap<>();
            for (int i = 0; i < head.length && i < cells.length; i++) {
                r.put(head[i], cells[i]);
            }
            rows.add(r);
        }
        return rows;
    }

    // Document 6006-DC-7199-E R1: pairs, conductors, group and ring color of the Laranja/Violeta rows.
    @Test
    void cableGroupsExpandToTheDocumentRows() {
        List<List<String>> cables = Data.cableRows();
        assertEquals(42, cables.size());
        List<List<String>> groups = cables.stream().filter(Data::isCableGroup).toList();
        assertEquals(List.of(row("17-20", "51-59", "I", "Laranja"), row("21-24", "61-69", "II", "Laranja"),
            row("25-28", "71-79", "III", "Laranja"), row("29-32", "81-89", "IV", "Laranja"),
            row("33-36", "91-99", "I", "Violeta"), row("37-40", "01-09", "II", "Violeta")),
            groups.stream().map(g -> g.subList(2, 6)).toList());
        List<Integer> rosa = cables.stream().filter(r -> r.get(5).equals("Rosa")).map(r -> Integer.parseInt(r.get(3)))
            .toList();
        assertEquals(IntStream.range(11, 50).filter(n -> n % 10 != 0).boxed().toList(), rosa);
        Map<String, List<String>> wires = new HashMap<>();
        for (List<String> g : groups) {
            List<List<String>> rows = Data.cableGroupRows(cables, g);
            assertEquals(9, rows.size());
            assertEquals(g.get(3), rows.get(0).get(3) + "-" + rows.get(8).get(3));
            rows.forEach(r -> wires.put(r.get(3), r));
        }
        assertEquals(54, wires.size());
        assertEquals(row("Verde", "Preto", "35", "95", "I", "Violeta"), wires.get("95"));
        assertEquals(row("Ciano", "-", "-", "09", "II", "Violeta"), wires.get("09"));
        assertEquals(row("Azul", "Preto", "17", "51", "I", "Laranja"), wires.get("51"));
        // Same rule gives the Rosa rows the document prints one by one.
        assertEquals(cables.subList(0, 9), Data.cableGroupRows(cables, row("-", "-", "1-4", "11-19", "I", "Rosa")));
    }

    @Test
    void sortPutsNumbersFirstByValueThenTextIgnoringCase() {
        List<List<String>> rows = List.of("b", "127,6", "-", "A", "124", "10.5", "utr5", "132").stream().map(c -> row(c))
            .toList();
        List<String> ascending = List.of("10.5", "124", "127,6", "132", "-", "A", "b", "utr5");
        assertEquals(ascending, Data.sorted(rows, new Data.Sort(0, false)).stream().map(i -> rows.get(i).get(0)).toList());
        assertEquals(ascending.reversed(),
            Data.sorted(rows, new Data.Sort(0, true)).stream().map(i -> rows.get(i).get(0)).toList());
        assertEquals(IntStream.range(0, rows.size()).boxed().toList(), Data.sorted(rows, null));
        // Stable both ways: "1,0" = "1" and "x" = "X" keep their data order.
        List<List<String>> ties = List.of(row("x"), row("1,0"), row("X"), row("1"));
        assertEquals(List.of(1, 3, 0, 2), Data.sorted(ties, new Data.Sort(0, false)));
        assertEquals(List.of(0, 2, 1, 3), Data.sorted(ties, new Data.Sort(0, true)));
        // Cota [m] of the UTR table: by value (127,6 between 124 and 132), then "-".
        List<List<String>> rtu = Data.rtuRows();
        List<String> cotas = Data.sorted(rtu, new Data.Sort(6, false)).stream().map(i -> rtu.get(i).get(6)).toList();
        int numbers = (int) cotas.stream().filter(c -> !c.equals("-")).count();
        List<Double> values = cotas.subList(0, numbers).stream().map(c -> Double.parseDouble(c.replace(',', '.'))).toList();
        assertEquals(values.stream().sorted().toList(), values);
        assertTrue(values.contains(127.6) && cotas.subList(numbers, cotas.size()).stream().allMatch("-"::equals), cotas.toString());
    }

    @Test
    void openCableGroupsStayTogetherWhenSorted() {
        List<List<String>> cables = Data.cableRows();
        Map<String, Integer> groups = Map.of("51-59", 51, "91-99", 91, "01-09", 1);
        Set<Integer> open = new HashSet<>();
        IntStream.range(0, cables.size()).filter(i -> groups.containsKey(cables.get(i).get(3))).forEach(open::add);
        for (int col : new int[] {0, 2, 3, 5}) {
            for (boolean descending : new boolean[] {false, true}) {
                List<Data.CableRow> shown = Data.cableShown(cables, new Data.Sort(col, descending), open);
                assertEquals(42 + 27, shown.size());
                List<String> wires = shown.stream().map(r -> r.cells().get(3)).toList();
                groups.forEach((group, first) -> {
                    int start = wires.indexOf(group);
                    List<String> conductors = IntStream.range(first, first + 9).mapToObj(n -> String.format("%02d", n))
                        .toList();
                    assertEquals(conductors, wires.subList(start + 1, start + 10), "col " + col + " " + descending);
                });
                // Group rows sort by their own values among the other rows (conductors aside).
                List<String> tops = shown.stream().filter(r -> r.group() != null || !Data.isCableGroup(r.cells()))
                    .filter(r -> r.group() != null || cables.contains(r.cells()))
                    .map(r -> r.cells().get(col)).toList();
                for (int i = 1; i < tops.size(); i++) {
                    int o = Data.compareCells(tops.get(i - 1), tops.get(i));
                    assertTrue(descending ? o >= 0 : o <= 0, tops.toString());
                }
            }
        }
    }

    @Test
    void csvParserHandlesBomQuotesSpacesAndBlankLines() {
        String text = "\ufeffa,b,c\nUTR9, X1 ,\"127,6\"\n\n\"say \"\"hi\"\"\",2,3\n";
        assertEquals(List.of(row("UTR9", "X1", "127,6"), row("say \"hi\"", "2", "3")), Data.parseCsv(text));
    }
}
