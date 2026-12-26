package nmr5;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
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
    /**
     * Largest range end, engineering value or current (either sign): far above any point of the database (100000), low
     * enough for every result to be a finite number that the fields write in full.
     */
    public static final long MAX_VALUE = 1_000_000_000;
    private static final double NEAR_ZERO = 1e-12;
    /** A count this close to a whole one is that one: float noise, far below one digit of any field. */
    private static final double COUNT_NOISE = 1e-8;
    /** Significant digits of a field, and of a table value too small for 4 decimals (below SMALL). */
    private static final int FIELD_DIGITS = 10;
    private static final int SMALL_DIGITS = 6;
    private static final double SMALL = 0.0001;
    private static final double WHOLE_AXIS = 100_000;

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

        /** Each form directly: max minus the slope left a residue where BIAS is min or 0. SCALE is max itself. */
        public BiasScale biasScale() {
            return new BiasScale(bipolar ? add(min, max) / 2 : lo > 0 ? add(5 * min, -max) / 4 : min, max);
        }

        /** The fraction of the range first: exactly 1 at max (x * 20 / x is not always 20, and lost one count). */
        public double maFromEng(double eng) {
            return add((eng - min) / (max - min) * (hi - lo), lo);
        }

        public double engFromMa(double ma) {
            return add((ma - lo) / (hi - lo) * (max - min), min);
        }

        /**
         * Spreadsheet: mA > 0 -> INT(mA/20*32767); bipolar mA < 0 -> ROUNDDOWN(mA/20*32768). Unipolar keeps one factor
         * (32767) on both sides. Not limited to 16 bits (see fits16); empty past a long (a cast would saturate and show a
         * wrong count).
         */
        public OptionalLong int16FromMa(double ma) {
            double count = ma / hi * factor(ma < 0.0);
            double nearest = Math.rint(count);
            double x = Math.abs(count - nearest) <= COUNT_NOISE ? nearest : trunc(count);
            // Half open, as the Rust i64::MIN..i64::MAX in f64: 2^63 is out; NaN fails both.
            return x >= -0x1p63 && x < 0x1p63 ? OptionalLong.of((long) x) : OptionalLong.empty();
        }

        public double maFromInt16(long raw) {
            return raw * hi / factor(raw < 0);
        }

        private double factor(boolean negative) {
            return bipolar && negative ? 32768.0 : RAW_MAX;
        }

        /** Outside the transducer current range (float rounding can push a full-scale input just past the limit). */
        public boolean maOutOfScale(double ma) {
            double tol = (hi - lo) * 1e-9;
            return ma < lo - tol || ma > hi + tol;
        }

        /**
         * Outside the counts the RTU sends: from the count of the low current, cut to a whole one (6553 at 4 mA, which
         * goes back to 3.99976 mA), to RAW_MAX.
         */
        public boolean countOutOfScale(long raw) {
            return raw < int16FromMa(lo).getAsLong() || raw > RAW_MAX;
        }

        /** Lowest INT16 the RTU sends for this transducer: -32768 bipolar, 0 unipolar. */
        public long rawLow() {
            return bipolar ? RAW_MIN : 0;
        }
    }

    private static double trunc(double x) {
        return x < 0 ? Math.ceil(x) : Math.floor(x);
    }

    /**
     * a + b, and 0 for the float residue of a sum that should cancel (-1.4e-17 for -0.2 + 0.2). Against `a`, never
     * against the range: a small end of a large range (0.0001 to 1000000000) is a real value.
     */
    private static double add(double a, double b) {
        double total = a + b;
        // "<", not "<=": an infinite sum (a BIAS of 309 digits) goes on to the limit message.
        return Math.abs(total) < NEAR_ZERO * Math.abs(a) ? 0.0 : total;
    }

    /** (min, max) from BIAS and SCALE read from the database; unique only with the transducer chosen. */
    public static double[] rangeFromBiasScale(Transducer t, Polarity p, double bias, double scale) {
        if (p == Polarity.BIPOLAR) {
            return new double[] {add(2.0 * bias, -scale), scale};
        }
        return t == Transducer.MA_4_20 ? new double[] {add(4.0 * bias, scale) / 5.0, scale} : new double[] {bias, scale};
    }

    /** What the SCADA shows for a raw count (spreadsheet column I). */
    public static double engFromInt16(double bias, double scale, long raw) {
        return add((scale - bias) * raw / RAW_MAX, bias);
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
            double eng = k == 4 ? max : add((max - min) * k / 4.0, min);
            double ma = s.maFromEng(eng);
            OptionalLong raw = s.int16FromMa(ma);
            Long int16 = raw.isPresent() && fits16(raw.getAsLong()) ? raw.getAsLong() : null;
            rows.add(new TableRow(eng, ma, int16, int16 == null ? null : engFromInt16(bs.bias(), bs.scale(), int16)));
        }
        return rows;
    }

    /**
     * `x` with `digits` significant digits (exact decimal value, ties to even, as Python), never with an exponent (a
     * field does not read one back) nor as "-0".
     */
    public static String fmtNum(double x, int digits) {
        return plain(new BigDecimal(x).round(new MathContext(digits, RoundingMode.HALF_EVEN)));
    }

    /** Field text. */
    public static String fmtNum(double x) {
        return fmtNum(x, FIELD_DIGITS);
    }

    /**
     * Table and chart text of the Pontos Analogicos tab (owner 20/11): fmtNum with at most 4 decimal places; a value
     * they would hide keeps SMALL_DIGITS.
     */
    public static String fmt4(double x) {
        if (Math.abs(x) < SMALL) {
            return fmtNum(x, SMALL_DIGITS);
        }
        String s = fmtNum(x);
        int dot = s.indexOf('.');
        return dot < 0 || s.length() - dot - 1 <= 4 ? s
            : plain(new BigDecimal(x).setScale(4, RoundingMode.HALF_EVEN));
    }

    /**
     * Chart axis text, short enough for the room left of the plot: a whole number from WHOLE_AXIS up, else at most
     * SMALL_DIGITS digits and 4 decimal places.
     */
    public static String fmtAxis(double x) {
        return Math.abs(x) >= WHOLE_AXIS ? plain(new BigDecimal(x).setScale(0, RoundingMode.HALF_EVEN))
            : fmt4(Double.parseDouble(fmtNum(x, SMALL_DIGITS)));
    }

    /** `x` in full, without the trailing zeros of its decimal places. */
    private static String plain(BigDecimal x) {
        return x.stripTrailingZeros().toPlainString();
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
        if (digits == 0 || dots > 1 || digits + dots != body.length()) {
            throw new Failure(Status.invalid(field));
        }
        double n = Double.parseDouble(t);
        if (!Double.isFinite(n)) {
            throw new Failure(Status.pastLimit(field));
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
     * lecturing); text() is what the screen shows. OUT_OF_SCALE carries the range form, INVALID and PAST_LIMIT the field.
     */
    public record Status(Kind kind, Transducer transducer, Polarity polarity, Field field) {

        public enum Kind { IN_SCALE, OUT_OF_SCALE, INVALID, PAST_LIMIT, INT16_RANGE, HEX16_RANGE, SAME_RANGE,
            SAME_BIAS_SCALE, OUT_OF_NUMBERS, INVALID_SCALE }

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

        /** A number past MAX_VALUE in field `f`. */
        public static Status pastLimit(Field f) {
            return new Status(Kind.PAST_LIMIT, null, null, f);
        }

        public String text() {
            return switch (kind) {
                case IN_SCALE -> "Dentro da escala";
                case OUT_OF_SCALE -> "Fora da escala (" + transducer.label() + " " + polarity.label() + ")";
                // "Corrente (mA)" is feminine.
                case INVALID -> field.label() + (field == Field.MA ? " inv\u00e1lida." : " inv\u00e1lido.");
                case PAST_LIMIT -> field.label() + " fora de -" + MAX_VALUE + " a " + MAX_VALUE + ".";
                case INT16_RANGE -> "INT16 fora de " + RAW_MIN + " a " + RAW_MAX + ".";
                case HEX16_RANGE -> "HEX16 fora de 0x0000 a 0xffff.";
                case SAME_RANGE -> "M\u00ednimo igual ao m\u00e1ximo.";
                case SAME_BIAS_SCALE -> "BIAS igual a SCALE.";
                case OUT_OF_NUMBERS -> "Resultado fora da faixa num\u00e9rica.";
                case INVALID_SCALE -> "Escala inv\u00e1lida.";
            };
        }
    }

    /** The value of the calculator: ENG, mA and count. */
    public record Point(double eng, double ma, long raw) {
    }

    /**
     * `text` holds what each field shows, `exact` the number behind a text the app wrote, so the app never reads its
     * own rounded text.
     */
    public static final class Calc {
        public Transducer transducer = Transducer.MA_4_20;
        public Polarity polarity = Polarity.UNIPOLAR;
        private final String[] text = new String[Field.values().length];
        private final Map<Field, Double> exact = new EnumMap<>(Field.class);
        /** The value field (eng, mA, INT16 or HEX16) the others are computed from. */
        public Field source = Field.ENG;
        /** The range in use, or null with its message in rangeError. */
        public Scaling scaling;
        private Status rangeError;
        /** null while the value or the range is invalid. */
        public Point point;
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
            readRange(false);
            recomputeValues();
        }

        /** "4-20 mA Unipolar": the range form on screen. */
        public String faixa() {
            return transducer.label() + " " + polarity.label();
        }

        /** INT16 of the calculator value, or empty without a value or past 16 bits. */
        public OptionalLong int16() {
            return point != null && fits16(point.raw()) ? OptionalLong.of(point.raw()) : OptionalLong.empty();
        }

        /** Value of a number field, or the status of its error. */
        private double number(Field f) throws Failure {
            Double written = exact.get(f);
            if (written != null) {
                return written;
            }
            double n = parseFiniteFloat(text(f), f);
            // BIAS and SCALE are checked by the range they give: BIAS alone goes past the limit in 4-20 mA.
            return f == Field.BIAS || f == Field.SCALE ? n : limited(n, f);
        }

        private static double limited(double n, Field f) throws Failure {
            if (Math.abs(n) > MAX_VALUE) {
                throw new Failure(Status.pastLimit(f));
            }
            return n;
        }

        /** The user typed `typed` in `field`: keep it and recompute what depends on it. */
        public void edit(Field field, String typed) {
            put(field, typed);
            exact.remove(field);
            switch (field) {
                case MIN, MAX -> readRange(false);
                case BIAS, SCALE -> readRange(true);
                default -> source = field;
            }
            recomputeValues();
        }

        /**
         * The range from BIAS and SCALE or from its ends, and the other two fields written from it. An error stays in
         * rangeError until a range field is valid again: no value is computed with a range the screen does not show.
         */
        private void readRange(boolean fromBias) {
            scaling = null;
            try {
                double min;
                double max;
                if (fromBias) {
                    double bias = number(Field.BIAS);
                    double scale = number(Field.SCALE);
                    if (Math.abs(scale - bias) <= NEAR_ZERO) {
                        throw new Failure(Status.SAME_BIAS_SCALE);
                    }
                    double[] range = rangeFromBiasScale(transducer, polarity, bias, scale);
                    max = limited(range[1], Field.MAX);
                    min = limited(range[0], Field.MIN);
                } else {
                    min = number(Field.MIN);
                    max = number(Field.MAX);
                }
                if (Math.abs(max - min) <= NEAR_ZERO) {
                    throw new Failure(Status.SAME_RANGE);
                }
                scaling = Scaling.of(transducer, polarity, min, max);
            } catch (Failure e) {
                rangeError = e.status;
                return;
            }
            if (fromBias) {
                writeRange(Field.MIN, scaling.min());
                writeRange(Field.MAX, scaling.max());
            } else {
                BiasScale bs = scaling.biasScale();
                writeRange(Field.BIAS, bs.bias());
                writeRange(Field.SCALE, bs.scale());
            }
        }

        /** A field that already has this value keeps its text: editing BIAS does not rewrite the max typed. */
        private void writeRange(Field f, double value) {
            try {
                if (number(f) == value) {
                    return;
                }
            } catch (Failure notANumber) {
                // Written below.
            }
            write(f, value);
        }

        private void write(Field f, double value) {
            put(f, fmtNum(value));
            exact.put(f, value);
        }

        private void recomputeValues() {
            point = null;
            if (scaling == null) {
                status = rangeError;
                return;
            }
            try {
                double eng;
                double ma;
                long raw;
                boolean outside;
                if (source == Field.ENG || source == Field.MA) {
                    double value = number(source);
                    eng = source == Field.ENG ? value : scaling.engFromMa(value);
                    ma = source == Field.ENG ? scaling.maFromEng(value) : value;
                    raw = scaling.int16FromMa(ma).orElseThrow(() -> new Failure(Status.OUT_OF_NUMBERS));
                    outside = scaling.maOutOfScale(ma);
                } else {
                    // The typed count is the result; the float round trip can truncate to raw-1.
                    raw = source == Field.INT16 ? parseInt16(text(source)) : parseHex16(text(source));
                    ma = scaling.maFromInt16(raw);
                    eng = scaling.engFromMa(ma);
                    outside = scaling.countOutOfScale(raw);
                }
                point = new Point(eng, ma, raw);
                status = outside ? Status.outOfScale(transducer, polarity) : Status.IN_SCALE;
            } catch (Failure e) {
                status = e.status;
                return;
            }
            if (source != Field.ENG) {
                write(Field.ENG, point.eng());
            }
            if (source != Field.MA) {
                write(Field.MA, point.ma());
            }
            if (source != Field.INT16) {
                put(Field.INT16, Long.toString(point.raw()));
            }
            if (source != Field.HEX16) {
                put(Field.HEX16, hex16(point.raw()));
            }
        }

        /** The 5 points of the range, or empty while the range is invalid. */
        public Optional<List<TableRow>> table() {
            return scaling == null ? Optional.empty()
                : Optional.of(Analog.table(transducer, polarity, scaling.min(), scaling.max()));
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
        if (c.status.equals(Status.IN_SCALE)) {
            long raw = c.point.raw();
            int on = counts.indexOf(raw);
            if (on >= 0) {
                rows.get(on).set(0, CURRENT_ROW + " (" + rows.get(on).get(0) + ")");
            } else {
                int at = 0;
                while (at < counts.size() && counts.get(at) != null && counts.get(at) < raw) {
                    at++;
                }
                BiasScale bs = c.scaling.biasScale();
                rows.add(at, List.of(
                    CURRENT_ROW,
                    // The typed or computed value, cut to 4 decimals like the rest of the table.
                    fmt4(c.point.eng()),
                    fmt4(c.point.ma()),
                    // From the count, not the typed text ("1999", "0XFFFF", "+100").
                    Long.toString(raw),
                    hex16(raw),
                    fmt4(engFromInt16(bs.bias(), bs.scale(), raw))));
            }
        }
        return rows.stream().map(List::copyOf).toList();
    }

    /**
     * Line under the small chart: "BIAS: b   SCALE: s   (INT16, Valor de ENG)" of the calculator, three spaces apart:
     * BIAS and SCALE in the number format of the fields, the value in the one of the table; without the point while the
     * value is invalid. Empty when the scale is invalid (the chart says so).
     */
    public static Optional<String> caption(Calc c) {
        if (c.scaling == null) {
            return Optional.empty();
        }
        BiasScale bs = c.scaling.biasScale();
        String text = "BIAS: " + fmtNum(bs.bias()) + "   SCALE: " + fmtNum(bs.scale());
        // The pair is the calculator's own INT16 and Valor de ENG (owner 20/11: 0, not the SCADA -0.00152593).
        return Optional.of(c.int16().isEmpty() ? text
            : text + "   (" + c.point.raw() + ", " + fmt4(c.point.eng()) + ")");
    }
}
