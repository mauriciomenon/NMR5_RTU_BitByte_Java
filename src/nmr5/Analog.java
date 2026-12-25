package nmr5;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * NMR5 analog calculator (Rust analog.rs, line by line). SCADA NMR5 rule (spreadsheet "Escala de conversao entre a
 * UTR e o SCADA", Plan1): eng = BIAS + (SCALE - BIAS) * INT16 / 32767, SCALE = engineering value at INT16 32767.
 * 4-20 mA: BIAS = (5*min - max) / 4, SCALE = max. 0-20 mA: BIAS = min, SCALE = max. Bipolar (always 0-20 type,
 * -20..+20 mA): min = value at -20 mA, BIAS = value at 0 mA, SCALE = max. Same formulas, term by term, as the Web
 * version (logic.js), so the 5 apps give the same numbers.
 */
public final class Analog {

    public static final long RAW_MIN = -32768;
    public static final long RAW_MAX = 32767;

    private Analog() {
    }

    public enum Transducer {
        MA_0_20("0-20 mA"),
        MA_4_20("4-20 mA");

        private final String label;

        Transducer(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public enum Polarity {
        UNIPOLAR("Unipolar"),
        BIPOLAR("Bipolar");

        private final String label;

        Polarity(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    /** (BIAS, SCALE): BIAS is the value at INT16 0 (0 mA), SCALE the value at INT16 32767 (20 mA). */
    public record BiasScale(double bias, double scale) {
    }

    /** Engineering range [min, max] over the transducer current range [lo, hi] mA. */
    public record Scaling(double lo, double hi, double min, double max, boolean bipolar) {

        /** Bipolar is always -20..+20 mA (the 4-20 choice is not used with it). */
        public static Scaling of(Transducer t, Polarity p, double min, double max) {
            double lo = p == Polarity.BIPOLAR ? -20.0 : t == Transducer.MA_4_20 ? 4.0 : 0.0;
            return new Scaling(lo, 20.0, min, max, p == Polarity.BIPOLAR);
        }

        /** SCALE is Range sup itself (as the Java app): BIAS + slope lost it on extreme ranges (-1e16..0.1 gave 0). */
        public BiasScale biasScale() {
            double slope = hi * (max - min) / (hi - lo);
            return new BiasScale(max - slope, max);
        }

        public double maFromEng(double eng) {
            return (eng - min) * (hi - lo) / (max - min) + lo;
        }

        public double engFromMa(double ma) {
            return (ma - lo) * (max - min) / (hi - lo) + min;
        }

        /**
         * Spreadsheet: mA > 0 -> INT(mA/20*32767); bipolar mA < 0 -> ROUNDDOWN(mA/20*32768). Unipolar keeps one factor
         * (32767) on both sides. Not limited to 16 bits (see fits16); empty past a long (a cast would saturate and show a
         * wrong count).
         */
        public OptionalLong int16FromMa(double ma) {
            double x = trunc(ma / hi * factor(ma < 0.0));
            // Half open, as the Rust i64::MIN..i64::MAX in f64: 2^63 is out; NaN fails both.
            return x >= -0x1p63 && x < 0x1p63 ? OptionalLong.of((long) x) : OptionalLong.empty();
        }

        public double maFromInt16(long raw) {
            return raw * hi / factor(raw < 0);
        }

        private double factor(boolean negative) {
            return bipolar && negative ? 32768.0 : RAW_MAX;
        }

        /** Outside the transducer current range or outside the INT16 the RTU sends. */
        public boolean outOfScale(double ma, long raw) {
            double tol = Math.abs(hi - lo) * 1e-9;
            return ma < lo - tol || ma > hi + tol || raw < rawLow() || raw > RAW_MAX;
        }

        /** Lowest INT16 the RTU sends for this transducer: -32768 bipolar, 0 unipolar. */
        public long rawLow() {
            return bipolar ? RAW_MIN : 0;
        }
    }

    private static double trunc(double x) {
        return x < 0 ? Math.ceil(x) : Math.floor(x);
    }

    /** (min, max) from BIAS and SCALE read from the database; unique only with the transducer chosen. */
    public static double[] rangeFromBiasScale(Transducer t, Polarity p, double bias, double scale) {
        if (p == Polarity.BIPOLAR) {
            return new double[] {2.0 * bias - scale, scale};
        }
        return t == Transducer.MA_4_20 ? new double[] {(4.0 * bias + scale) / 5.0, scale} : new double[] {bias, scale};
    }

    /** What the SCADA shows for a raw count (spreadsheet column I). */
    public static double engFromInt16(double bias, double scale, long raw) {
        return bias + (scale - bias) * raw / RAW_MAX;
    }

    public static boolean fits16(long raw) {
        return raw >= RAW_MIN && raw <= RAW_MAX;
    }

    /** "0x%04x" of a 16-bit count; NO_VALUE outside 16 bits (a masked hex would look like a valid reading). */
    public static String hex16(long raw) {
        return fits16(raw) ? String.format("0x%04x", raw & 0xFFFF) : Bitbyte.NO_VALUE;
    }

    /** One row of the 5-point table: UTR side (eng, mA, INT16, HEX16) and the SCADA engineering value (null out of 16 bits). */
    public record TableRow(double eng, double ma, Long int16, Double scadaEng) {
    }

    /** The 5 points of Plan1 rows 12-16: min, 25%, 50%, 75%, max. Symmetric bipolar: -max, -50%, BIAS, +50%, max. */
    public static List<TableRow> table(Transducer t, Polarity p, double min, double max) {
        Scaling s = Scaling.of(t, p, min, max);
        BiasScale bs = s.biasScale();
        List<TableRow> rows = new ArrayList<>();
        for (int k = 0; k < 5; k++) {
            double eng = k == 4 ? max : min + (max - min) * k / 4.0;
            double ma = s.maFromEng(eng);
            OptionalLong raw = s.int16FromMa(ma);
            Long int16 = raw.isPresent() && fits16(raw.getAsLong()) ? raw.getAsLong() : null;
            rows.add(new TableRow(eng, ma, int16, int16 == null ? null : engFromInt16(bs.bias(), bs.scale(), int16)));
        }
        return rows;
    }

    /** Python "%.{precision}g" (the other versions show numbers this way): exact decimal value, ties to even. */
    public static String fmtG(double x, int precision) {
        if (x == 0.0) {
            return "0";
        }
        // A result past the double range (a range field of 300 digits) has no number to show.
        if (!Double.isFinite(x)) {
            return Bitbyte.NO_VALUE;
        }
        BigDecimal exact = new BigDecimal(x);
        BigDecimal rounded = exact.round(new MathContext(precision, RoundingMode.HALF_EVEN));
        int exp = rounded.precision() - rounded.scale() - 1;
        if (exp < -4 || exp >= precision) {
            String digits = rounded.unscaledValue().abs().toString().replaceAll("0+$", "");
            String mantissa = digits.length() == 1 ? digits : digits.charAt(0) + "." + digits.substring(1);
            return (x < 0 ? "-" : "") + mantissa + "e" + (exp < 0 ? '-' : '+') + String.format("%02d", Math.abs(exp));
        }
        return trimFixed(exact.setScale(Math.max(precision - 1 - exp, 0), RoundingMode.HALF_EVEN).toPlainString());
    }

    /** A fixed-point text without its trailing zeros (nor the point they leave), "-0" written "0". */
    private static String trimFixed(String fixed) {
        String t = fixed.contains(".") ? fixed.replaceAll("0+$", "").replaceAll("\\.$", "") : fixed;
        return t.equals("-0") ? "0" : t;
    }

    /** Field and table text: Python "%.6g", as the Python and Web versions. */
    public static String fmtNum(double x) {
        return fmtG(x, 6);
    }

    /**
     * Table and chart text of the Pontos Analogicos tab (owner 20/11): fmtNum with at most 4 decimal places. Scientific
     * notation (very large or very small values) stays as fmtNum writes it.
     */
    public static String fmt4(double x) {
        String s = fmtNum(x);
        int dot = s.indexOf('.');
        if (dot >= 0 && s.length() - dot - 1 > 4 && !s.contains("e")) {
            return trimFixed(new BigDecimal(x).setScale(4, RoundingMode.HALF_EVEN).toPlainString());
        }
        return s;
    }

    // ---- input grammar (same table as the Rust, Python and C++ versions) ----

    /** Python str.strip(): Unicode whitespace (Rust char::is_whitespace) plus the ASCII separators 0x1C-0x1F. */
    public static String trimPy(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && isSpace(s.charAt(start))) {
            start++;
        }
        while (end > start && isSpace(s.charAt(end - 1))) {
            end--;
        }
        return s.substring(start, end);
    }

    private static boolean isSpace(char c) {
        // isWhitespace leaves out the no-break spaces (U+00A0, U+2007, U+202F), isSpaceChar tab and newline; neither
        // has U+0085 (NEL), which Rust and Python strip.
        return Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '\u0085';
    }

    static boolean asciiDigits(String s) {
        return !s.isEmpty() && s.chars().allMatch(c -> c >= '0' && c <= '9');
    }

    /** The text after an optional leading + or -. */
    static String unsigned(String s) {
        return s.startsWith("+") || s.startsWith("-") ? s.substring(1) : s;
    }

    /** A value field's error: the status the screen shows instead of the number. */
    public static final class Failure extends Exception {
        public final Status status;

        Failure(Status status) {
            super(status.text(), null, false, false);
            this.status = status;
        }
    }

    /** Decimal number typed in `field`; the comma is a decimal point (operators type PT-BR numbers). */
    public static double parseFiniteFloat(String text, Field field) throws Failure {
        String t = trimPy(text).replace(',', '.');
        String body = unsigned(t);
        long digits = body.chars().filter(c -> c >= '0' && c <= '9').count();
        long dots = body.chars().filter(c -> c == '.').count();
        // The grammar leaves Double.parseDouble only digits, one point and a sign: it cannot fail; a number past
        // the double range comes back infinite.
        double n = digits == 0 || dots > 1 || digits + dots != body.length() ? Double.NaN : Double.parseDouble(t);
        if (!Double.isFinite(n)) {
            throw new Failure(Status.invalid(field));
        }
        return n;
    }

    public static long parseInt16(String text) throws Failure {
        String t = trimPy(text);
        try {
            long n = asciiDigits(unsigned(t)) ? Long.parseLong(t) : Long.MAX_VALUE;
            if (n >= RAW_MIN && n <= RAW_MAX) {
                return n;
            }
        } catch (NumberFormatException pastLong) {
            // Falls to the range message, as a number past a long in Rust.
        }
        throw new Failure(Status.INT16_RANGE);
    }

    /** 0x0000..0xffff, read as two's complement 16 bits. */
    public static long parseHex16(String text) throws Failure {
        String t = trimPy(text);
        boolean negative = t.startsWith("-");
        String body = unsigned(t);
        String digits = body.startsWith("0x") || body.startsWith("0X") ? body.substring(2) : body;
        try {
            if (!digits.isEmpty() && digits.chars().allMatch(c -> c < 128 && Character.digit(c, 16) >= 0)) {
                long n = Long.parseLong(digits, 16) * (negative ? -1 : 1);
                if (n >= 0 && n <= 0xFFFF) {
                    return n > 0x7FFF ? n - 0x10000 : n;
                }
            }
        } catch (NumberFormatException pastLong) {
            // Falls to the range message, as a number past a long in Rust.
        }
        throw new Failure(Status.HEX16_RANGE);
    }

    // ---- calculator state: any field recalculates the others, nothing typed is erased ----

    public enum Field {
        MIN("Valor de ENG m\u00ednimo"),
        MAX("Valor de ENG m\u00e1ximo"),
        BIAS("BIAS"),
        SCALE("SCALE"),
        ENG("Valor de ENG"),
        MA("Corrente (mA)"),
        INT16("INT16"),
        HEX16("HEX16");

        private final String label;

        Field(String label) {
            this.label = label;
        }

        /** What the screen calls the field, also in its error messages (one place). */
        public String label() {
            return label;
        }
    }

    /**
     * Every message of the calculator's status line and of the chart, defined once (owner 20/11: short, no
     * lecturing); text() is what the screen shows. OUT_OF_SCALE carries the range form, INVALID the field.
     */
    public record Status(Kind kind, Transducer transducer, Polarity polarity, Field field) {

        public enum Kind { IN_SCALE, OUT_OF_SCALE, INVALID, INT16_RANGE, HEX16_RANGE, SAME_RANGE, SAME_BIAS_SCALE,
            OUT_OF_NUMBERS, INVALID_SCALE }

        public static final Status IN_SCALE = of(Kind.IN_SCALE);
        public static final Status INT16_RANGE = of(Kind.INT16_RANGE);
        public static final Status HEX16_RANGE = of(Kind.HEX16_RANGE);
        public static final Status SAME_RANGE = of(Kind.SAME_RANGE);
        public static final Status SAME_BIAS_SCALE = of(Kind.SAME_BIAS_SCALE);
        public static final Status OUT_OF_NUMBERS = of(Kind.OUT_OF_NUMBERS);
        /** In place of the chart while the range is invalid. */
        public static final Status INVALID_SCALE = of(Kind.INVALID_SCALE);

        private static Status of(Kind kind) {
            return new Status(kind, null, null, null);
        }

        public static Status outOfScale(Transducer t, Polarity p) {
            return new Status(Kind.OUT_OF_SCALE, t, p, null);
        }

        public static Status invalid(Field f) {
            return new Status(Kind.INVALID, null, null, f);
        }

        public String text() {
            return switch (kind) {
                case IN_SCALE -> "Dentro da escala";
                case OUT_OF_SCALE -> "Fora da escala (" + transducer.label() + " " + polarity.label() + ")";
                // "Corrente (mA)" is feminine.
                case INVALID -> field.label() + (field == Field.MA ? " inv\u00e1lida." : " inv\u00e1lido.");
                case INT16_RANGE -> "INT16 fora de " + RAW_MIN + " a " + RAW_MAX + ".";
                case HEX16_RANGE -> "HEX16 fora de 0x0000 a 0xffff.";
                case SAME_RANGE -> "M\u00ednimo igual ao m\u00e1ximo.";
                case SAME_BIAS_SCALE -> "BIAS igual a SCALE.";
                case OUT_OF_NUMBERS -> "Resultado fora da faixa num\u00e9rica.";
                case INVALID_SCALE -> "Escala inv\u00e1lida.";
            };
        }
    }

    /** (min, max, BIAS, SCALE) of the range fields. */
    public record Range(double min, double max, double bias, double scale) {
    }

    public static final class Calc {
        public Transducer transducer = Transducer.MA_4_20;
        public Polarity polarity = Polarity.UNIPOLAR;
        private final String[] text = new String[Field.values().length];
        /** The value field (eng, mA, INT16 or HEX16) the others are computed from. */
        public Field source = Field.ENG;
        public Status status = Status.IN_SCALE;

        public Calc() {
            java.util.Arrays.fill(text, "");
            put(Field.MIN, "0");
            put(Field.MAX, "100");
            put(Field.ENG, "0");
            edit(Field.MIN, "0");
        }

        public String text(Field f) {
            return text[f.ordinal()];
        }

        private void put(Field f, String s) {
            text[f.ordinal()] = s;
        }

        /** 4-20 mA has no bipolar form: choosing it while Bipolar switches to Unipolar. */
        public void setTransducer(Transducer t) {
            choose(t, t == Transducer.MA_4_20 ? Polarity.UNIPOLAR : polarity);
        }

        /** Bipolar is -20..+20 mA: choosing it forces the 0-20 mA transducer. */
        public void setPolarity(Polarity p) {
            choose(p == Polarity.BIPOLAR ? Transducer.MA_0_20 : transducer, p);
        }

        /** Transducer and range form, then everything recomputed from the range fields. */
        private void choose(Transducer t, Polarity p) {
            transducer = t;
            polarity = p;
            edit(Field.MIN, text(Field.MIN));
        }

        /** "4-20 mA Unipolar": the range form on screen. */
        public String faixa() {
            return transducer.label() + " " + polarity.label();
        }

        /** INT16 of the calculator, or empty while its field is invalid. */
        public OptionalLong int16() {
            try {
                return OptionalLong.of(parseInt16(text(Field.INT16)));
            } catch (Failure e) {
                return OptionalLong.empty();
            }
        }

        /** Value typed in a number field, or the status of its error. */
        public double number(Field f) throws Failure {
            return parseFiniteFloat(text(f), f);
        }

        /** The user typed `typed` in `field`: keep it and recompute what depends on it. */
        public void edit(Field field, String typed) {
            put(field, typed);
            try {
                switch (field) {
                    case MIN, MAX -> rangeChanged();
                    case BIAS, SCALE -> biasScaleChanged();
                    default -> source = field;
                }
                recomputeValues();
            } catch (Failure e) {
                status = e.status;
            }
        }

        public Scaling scaling() throws Failure {
            double min = number(Field.MIN);
            double max = number(Field.MAX);
            if (Math.abs(max - min) <= 1e-12) {
                throw new Failure(Status.SAME_RANGE);
            }
            Scaling s = Scaling.of(transducer, polarity, min, max);
            // A range near Double.MAX_VALUE gives an infinite BIAS: the message of the value fields, no table nor chart.
            BiasScale bs = s.biasScale();
            if (!Double.isFinite(bs.bias()) || !Double.isFinite(bs.scale())) {
                throw new Failure(Status.OUT_OF_NUMBERS);
            }
            return s;
        }

        public Range range() throws Failure {
            Scaling s = scaling();
            BiasScale bs = s.biasScale();
            return new Range(s.min(), s.max(), bs.bias(), bs.scale());
        }

        private void rangeChanged() throws Failure {
            Range r = range();
            put(Field.BIAS, fmtNum(r.bias()));
            put(Field.SCALE, fmtNum(r.scale()));
        }

        private void biasScaleChanged() throws Failure {
            double bias = number(Field.BIAS);
            double scale = number(Field.SCALE);
            if (Math.abs(scale - bias) <= 1e-12) {
                throw new Failure(Status.SAME_BIAS_SCALE);
            }
            double[] range = rangeFromBiasScale(transducer, polarity, bias, scale);
            if (!Double.isFinite(range[0]) || !Double.isFinite(range[1])) {
                throw new Failure(Status.OUT_OF_NUMBERS);
            }
            put(Field.MIN, fmtG(range[0], 10));
            put(Field.MAX, fmtG(range[1], 10));
        }

        private void recomputeValues() throws Failure {
            Scaling s = scaling();
            double eng;
            double ma;
            long raw;
            switch (source) {
                case ENG -> {
                    eng = number(Field.ENG);
                    ma = s.maFromEng(eng);
                    raw = s.int16FromMa(ma).orElseThrow(() -> new Failure(Status.OUT_OF_NUMBERS));
                }
                case MA -> {
                    ma = number(Field.MA);
                    eng = s.engFromMa(ma);
                    raw = s.int16FromMa(ma).orElseThrow(() -> new Failure(Status.OUT_OF_NUMBERS));
                }
                default -> {
                    raw = source == Field.INT16 ? parseInt16(text(source)) : parseHex16(text(source));
                    ma = s.maFromInt16(raw);
                    eng = s.engFromMa(ma);
                }
            }
            if (!Double.isFinite(eng) || !Double.isFinite(ma)) {
                throw new Failure(Status.OUT_OF_NUMBERS);
            }
            Field[] fields = {Field.ENG, Field.MA, Field.INT16, Field.HEX16};
            String[] values = {fmtNum(eng), fmtNum(ma), Long.toString(raw), hex16(raw)};
            for (int i = 0; i < fields.length; i++) {
                if (fields[i] != source) {
                    put(fields[i], values[i]);
                }
            }
            status = s.outOfScale(ma, raw) ? Status.outOfScale(transducer, polarity) : Status.IN_SCALE;
        }

        /** The 5 points of the range, or empty while the range is invalid. */
        public Optional<List<TableRow>> table() {
            try {
                Range r = range();
                return Optional.of(Analog.table(transducer, polarity, r.min(), r.max()));
            } catch (Failure e) {
                return Optional.empty();
            }
        }
    }

    /** Columns of the calculator table: the value fields between the point and what the SCADA shows. */
    public static final List<String> ANALOG_HEADERS = List.of(
        "Ponto", Field.ENG.label(), Field.MA.label(), Field.INT16.label(), Field.HEX16.label(), "SCADA");
    /** Label of the calculator's own row in its table. */
    public static final String CURRENT_ROW = "Atual";

    /**
     * The 5 points (0% to 100% of the range) and the value of the calculator (CURRENT_ROW), in INT16 order. A current
     * value on one of the points marks that row instead of repeating it.
     */
    public static List<List<String>> analogRows(Calc c) {
        List<TableRow> points = c.table().orElse(List.of());
        List<Long> counts = new ArrayList<>();
        List<List<String>> rows = new ArrayList<>();
        for (int k = 0; k < points.size(); k++) {
            TableRow r = points.get(k);
            counts.add(r.int16());
            rows.add(new ArrayList<>(List.of(
                k * 25 + "%",
                fmt4(r.eng()),
                fmt4(r.ma()),
                r.int16() == null ? Bitbyte.NO_VALUE : r.int16().toString(),
                r.int16() == null ? Bitbyte.NO_VALUE : hex16(r.int16()),
                r.scadaEng() == null ? Bitbyte.NO_VALUE : fmt4(r.scadaEng()))));
        }
        OptionalLong current = c.status.equals(Status.IN_SCALE) ? c.int16() : OptionalLong.empty();
        Range range;
        try {
            range = c.range();
        } catch (Failure e) {
            range = null;
        }
        if (current.isPresent() && range != null) {
            long raw = current.getAsLong();
            int on = counts.indexOf(raw);
            if (on >= 0) {
                rows.get(on).set(0, CURRENT_ROW + " (" + rows.get(on).get(0) + ")");
            } else {
                int at = 0;
                while (at < counts.size() && counts.get(at) != null && counts.get(at) < raw) {
                    at++;
                }
                rows.add(at, List.of(
                    CURRENT_ROW,
                    // The typed or computed value, cut to 4 decimals like the rest of the table.
                    typedValue(c, Field.ENG),
                    typedValue(c, Field.MA),
                    // From the count, not the typed text ("1999", "0XFFFF", "+100").
                    Long.toString(raw),
                    hex16(raw),
                    fmt4(engFromInt16(range.bias(), range.scale(), raw))));
            }
        }
        return rows.stream().map(List::copyOf).toList();
    }

    private static String typedValue(Calc c, Field f) {
        try {
            return fmt4(c.number(f));
        } catch (Failure e) {
            return c.text(f);
        }
    }

    /**
     * Line under the small chart: "BIAS: b   SCALE: s   (INT16, Valor de ENG)" of the calculator, three spaces apart, in
     * the number format of the calculator fields; without the point when its INT16 is invalid. Empty when the scale is
     * invalid (the chart says so).
     */
    public static Optional<String> caption(Calc c) {
        Range r;
        try {
            r = c.range();
        } catch (Failure e) {
            return Optional.empty();
        }
        String text = "BIAS: " + fmtNum(r.bias()) + "   SCALE: " + fmtNum(r.scale());
        // The pair is the calculator's own INT16 and Valor de ENG (owner 20/11: 0, not the SCADA -0.00152593).
        OptionalLong raw = c.int16();
        try {
            double eng = c.number(Field.ENG);
            if (raw.isPresent()) {
                text += "   (" + raw.getAsLong() + ", " + fmtNum(eng) + ")";
            }
        } catch (Failure e) {
            // Without a valid Valor de ENG the line has no point.
        }
        return Optional.of(text);
    }
}
