package nmr5;

import java.text.Normalizer;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Search of the Localizacao das UTRs table (Rust search.rs): the typed text in any column, ignoring case and accents
 * ("forca" finds "Casa de Forca" with its cedilla, and the other way round).
 */
public final class Search {

    private Search() {
    }

    /** Search form of a text: lower case, no accents (canonical decomposition without its combining marks). */
    public static String fold(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /** Indexes of the rows with the (trimmed) text in any cell; every row for an empty text. */
    public static List<Integer> matchingRows(List<List<String>> rows, String text) {
        String needle = fold(Analog.trimPy(text));
        return IntStream.range(0, rows.size())
            .filter(i -> needle.isEmpty() || rows.get(i).stream().anyMatch(cell -> fold(cell).contains(needle)))
            .boxed().toList();
    }

    /** "Ir": the cells (row, column) holding the (trimmed) text; none for an empty text. */
    public static Set<Data.Cell> matchingCells(List<List<String>> rows, String text) {
        String needle = fold(Analog.trimPy(text));
        Set<Data.Cell> cells = new HashSet<>();
        for (int r = 0; !needle.isEmpty() && r < rows.size(); r++) {
            for (int c = 0; c < rows.get(r).size(); c++) {
                if (fold(rows.get(r).get(c)).contains(needle)) {
                    cells.add(new Data.Cell(r, c));
                }
            }
        }
        return cells;
    }
}
