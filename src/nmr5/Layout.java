package nmr5;

import java.util.ArrayList;
import java.util.List;

/** Layout rules the NMR5 apps share (Rust layout.rs): table column widths and the spacing of chart axis labels. */
public final class Layout {

    private Layout() {
    }

    /** Width and alignment of a table column. */
    public record Col(double width, Data.Align align) {
    }

    /** Characters a bold text of `n` characters takes in regular ones: about 10% more (headers of the tables). */
    public static int boldChars(int n) {
        return n * 11 / 10 + 1;
    }

    /**
     * Column widths that fit the longest text (no cut field, e.g. IP), and the alignment of each column's cells:
     * 8 px per character of 14 px text plus 28 px of padding; a bold header counts as boldChars.
     */
    public static List<Col> columnWidths(List<String> headers, List<List<String>> rows) {
        int[] chars = headers.stream().mapToInt(h -> boldChars(h.codePointCount(0, h.length()))).toArray();
        Data.CellKind[] kinds = new Data.CellKind[headers.size()];
        java.util.Arrays.fill(kinds, Data.CellKind.EMPTY);
        for (List<String> row : rows) {
            for (int c = 0; c < Math.min(chars.length, row.size()); c++) {
                String cell = row.get(c);
                chars[c] = Math.max(chars[c], cell.codePointCount(0, cell.length()));
                kinds[c] = kinds[c].max(Data.cellKind(cell));
            }
        }
        List<Col> cols = new ArrayList<>();
        for (int c = 0; c < chars.length; c++) {
            cols.add(new Col(chars[c] * 8.0 + 28.0, kinds[c].align()));
        }
        return cols;
    }

    /**
     * Widths of the columns of a table `total` px wide. Owner 19/11: columns are spaced by their centers, so they are
     * equal; a column whose text needs more than its share keeps what it needs and the others split the rest equally.
     * In a window too narrow for every text, each column gives back in proportion.
     */
    public static double[] fitWidths(double[] need, double total) {
        double sum = java.util.Arrays.stream(need).sum();
        double[] out = new double[need.length];
        if (sum >= total) {
            for (int i = 0; i < need.length; i++) {
                out[i] = need[i] * total / sum;
            }
            return out;
        }
        double share = total / need.length;
        // Each pass fixes the columns wider than the share; n passes reach the end.
        for (int pass = 0; pass < need.length; pass++) {
            double wide = 0;
            int rest = 0;
            for (double n : need) {
                if (n > share) {
                    wide += n;
                } else {
                    rest++;
                }
            }
            share = (total - wide) / rest;
        }
        for (int i = 0; i < need.length; i++) {
            out[i] = Math.max(need[i], share);
        }
        return out;
    }

    /**
     * Which labels at positions `pos` (pixels along one axis) stay: none closer than `gap` to another. The last one
     * always stays, the first too unless it is the only one near the last; intermediate ones go first.
     */
    public static boolean[] spaced(double[] pos, double gap) {
        Integer[] order = new Integer[pos.length];
        for (int i = 0; i < pos.length; i++) {
            order[i] = i;
        }
        java.util.Arrays.sort(order, (a, b) -> Double.compare(pos[a], pos[b]));
        boolean[] keep = new boolean[pos.length];
        if (pos.length == 0) {
            return keep;
        }
        int last = order[order.length - 1];
        Double prev = null;
        for (int i : order) {
            boolean clear = (prev == null || pos[i] - prev >= gap) && (i == last || pos[last] - pos[i] >= gap);
            if (clear || i == last) {
                keep[i] = true;
                prev = pos[i];
            }
        }
        return keep;
    }
}
