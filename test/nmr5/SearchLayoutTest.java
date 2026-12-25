package nmr5;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Vectors of the Rust search.rs and layout.rs tests. */
class SearchLayoutTest {

    private static List<String> row(String... cells) {
        return List.of(cells);
    }

    @Test
    void searchIgnoresCaseAndAccentsBothWays() {
        assertEquals("forca acao", Search.fold("For\u00e7a A\u00e7\u00e3o"));
        List<List<String>> rows = List.of(row("UTR501", "Casa de For\u00e7a"), row("UTR520", "GIS"), row("SEMD1", "-"));
        assertEquals(List.of(0), Search.matchingRows(rows, "forca"));
        assertEquals(List.of(0), Search.matchingRows(rows, " FOR\u00c7A "));
        assertEquals(List.of(0, 1), Search.matchingRows(rows, "utr5"));
        assertEquals(List.of(0, 1, 2), Search.matchingRows(rows, ""));
        assertTrue(Search.matchingRows(rows, "forte").isEmpty());
        assertTrue(Search.matchingCells(rows, " ").isEmpty());
    }

    // The real UTR table: "Ir" marks only the cells that hold the text, and the copy of the marks keeps the rows.
    @Test
    void marksAndTheirCopyOnTheUtrTable() {
        List<List<String>> rtu = Data.rtuRows();
        int location = Data.RTU_HEADERS.indexOf("Localiza\u00e7\u00e3o");
        Set<Data.Cell> marks = Search.matchingCells(rtu, "forca");
        assertTrue(!marks.isEmpty() && marks.stream().allMatch(c -> c.col() == location), marks.toString());
        // Two marks in one row are one line, tab-separated.
        List<List<String>> rows = List.of(row("UTR501", "a", "x", "b"), row("UTR502", "a", "y", "z"));
        assertEquals(2, Search.matchingCells(rows, "a").size());
        Set<Data.Cell> both = Set.of(new Data.Cell(0, 1), new Data.Cell(0, 3), new Data.Cell(1, 1));
        assertEquals("a\tb" + Data.LINE_END + "a", Data.cellsTsv(rows, both));
    }

    // The rule the ports copy (PORTE_POC: "caracteres x 8 + 28, cabecalho x 1,1 + 1"), with the widths of the Rust
    // channel table on screen: a cell of UTR is 100 px wide and one of Canal alternativo 180 px.
    @Test
    void columnWidthRuleOfEveryPort() {
        assertEquals(List.of(new Layout.Col(100, Data.Align.LEFT), new Layout.Col(180, Data.Align.CENTER)),
            Layout.columnWidths(List.of("UTR", "Canal alternativo"), List.of(row("UTR506-1*", "201"))));
        assertArrayEquals(new double[] {100, 90, 90, 180, 180, 148, 148, 90},
            Layout.fitWidths(new double[] {100, 76, 76, 180, 180, 148, 148, 68}, 1026));
    }

    @Test
    void columnsAreEqualUnlessATextNeedsMore() {
        assertArrayEquals(new double[] {200, 200, 200}, Layout.fitWidths(new double[] {50, 80, 60}, 600));
        // The 356 px equation keeps its width; the others share the rest equally.
        assertArrayEquals(new double[] {161, 161, 161, 161, 356}, Layout.fitWidths(new double[] {150, 60, 110, 90, 356}, 1000));
        // 170 > 161: a second pass fixes it too.
        assertArrayEquals(new double[] {170, 158, 158, 158, 356}, Layout.fitWidths(new double[] {170, 60, 110, 90, 356}, 1000));
        // Two columns wider than the first share (250): the rest split what they leave.
        assertArrayEquals(new double[] {300, 400, 150, 150}, Layout.fitWidths(new double[] {300, 400, 50, 50}, 1000));
        // Too narrow for every text: in proportion.
        assertArrayEquals(new double[] {50, 150}, Layout.fitWidths(new double[] {100, 300}, 200));
    }

    @Test
    void axisLabelsNeverOverlapAndKeepTheEnds() {
        assertArrayEquals(new boolean[] {true, false, true, true}, Layout.spaced(new double[] {0, 10, 30, 100}, 16));
        // Unsorted input, last two too close: the intermediate one goes, the end stays.
        assertArrayEquals(new boolean[] {true, true, false, true}, Layout.spaced(new double[] {100, 0, 90, 50}, 16));
        assertArrayEquals(new boolean[] {true}, Layout.spaced(new double[] {5}, 16));
        assertEquals(0, Layout.spaced(new double[0], 16).length);
    }
}
