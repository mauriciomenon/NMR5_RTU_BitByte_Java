package operacoes;

/**
 * Analog point calculator (Raw Counts BIAS/SCALE): raw count <-> engineering value. Port of analog_logic.py
 * (Python app) and AnalogCalculator (C++ app); the three must give the same results and messages.
 * Invalid input throws IllegalArgumentException with the message to show.
 */
public final class AnalogCalculator {

    public static final int RAW_MIN = -32768;
    public static final int RAW_MAX = 32767;
    // A span this small is treated as zero: same limit as qFuzzyIsNull in the C++ app.
    private static final double NEAR_ZERO = 1e-12;
    private static final String INT16_MESSAGE = "INT16 deve ser um inteiro entre " + RAW_MIN + " e " + RAW_MAX + ".";
    private static final String HEX16_MESSAGE = "HEX16 deve estar entre 0x0000 e 0xffff.";

    public enum Mode {
        MEASURED("Medido"), CURRENT_MA("mA"), RAW_INT16("INT16"), RAW_HEX16("HEX16");

        private final String label;

        Mode(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /**
     * Transducer type of the spreadsheet (Transdutor), or OTHER for typed current limits. Bipolar is always
     * -20..+20 mA on a 0-20 mA transducer. Same rule in the five apps (Web logic.js is the reference).
     */
    public enum Transducer {
        MA_0_20("0-20 mA", "0"), MA_4_20("4-20 mA", "4"), OTHER("outro", null);

        private final String label;
        private final String low;

        Transducer(String label, String low) {
            this.label = label;
            this.low = low;
        }

        /** {Limite inferior, Limite superior} as field text, or null for OTHER (the typed limits stay). */
        public String[] limits(boolean bipolar) {
            if (this == OTHER) {
                return null;
            }
            return bipolar ? new String[] {"-20", "20"} : new String[] {low, "20"};
        }

        /** The transducer the typed limits mean: 4 and 20 is 4-20 mA, 0 and 20 (or -20 and 20 bipolar) 0-20 mA. */
        public static Transducer of(String limInf, String limSup, boolean bipolar) {
            Double low = NumberInput.parseDecimal(limInf);
            Double high = NumberInput.parseDecimal(limSup);
            if (low == null || high == null || high != 20) {
                return OTHER;
            }
            if (bipolar) {
                return low == -20 ? MA_0_20 : OTHER;
            }
            return low == 4 ? MA_4_20 : low == 0 ? MA_0_20 : OTHER;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static final class Result {
        public final double measured;
        public final double currentMa;
        public final double bias;
        public final double scale;
        public final int rawInt16;
        /** "0x" + 4 hex digits, or "--" when rawInt16 does not fit 16 bits. */
        public final String rawHex16;
        public final double rangePercent;
        public final double rawPercent;
        public final boolean outOfScale;
        /** What the SCADA shows for rawInt16: BIAS + (SCALE - BIAS) * INT16 / 32767 (spreadsheet column I). */
        public final double scadaEng;

        private Result(double measured, double currentMa, double bias, double scale, int rawInt16, String rawHex16,
                double rangePercent, double rawPercent, boolean outOfScale, double scadaEng) {
            this.scadaEng = scadaEng;
            this.measured = measured;
            this.currentMa = currentMa;
            this.bias = bias;
            this.scale = scale;
            this.rawInt16 = rawInt16;
            this.rawHex16 = rawHex16;
            this.rangePercent = rangePercent;
            this.rawPercent = rawPercent;
            this.outOfScale = outOfScale;
        }
    }

    private AnalogCalculator() {
    }

    /** Calculates from the text of the fields. */
    public static Result calculate(String limInf, String limSup, String rangeInf, String rangeSup, String value,
            Mode mode) {
        return calculate(limInf, limSup, rangeInf, rangeSup, value, mode, false);
    }

    public static Result calculate(double limInf, double limSup, double rangeInf, double rangeSup, double input,
            Mode mode) {
        return calculate(limInf, limSup, rangeInf, rangeSup, input, mode, false);
    }

    /** Calculates from the text of the fields, unipolar or bipolar. */
    public static Result calculate(String limInf, String limSup, String rangeInf, String rangeSup, String value,
            Mode mode, boolean bipolar) {
        double limInfValue = parseField(limInf, "Limite inferior");
        double limSupValue = parseField(limSup, "Limite superior");
        double rangeInfValue = parseField(rangeInf, "Range inf");
        double rangeSupValue = parseField(rangeSup, "Range sup");
        double input;
        if (mode == Mode.RAW_HEX16) {
            input = parseHex16(value);
        } else if (mode == Mode.RAW_INT16) {
            input = parseInt16(value);
        } else {
            input = parseField(value, "Valor");
        }
        return calculate(limInfValue, limSupValue, rangeInfValue, rangeSupValue, input, mode, bipolar);
    }

    /**
     * Inverse path, only where it is unique and exact: BIAS and SCALE (as stored in the SCADA database) give
     * {Range inf, Range sup} for the chosen transducer. Bipolar 2 x BIAS - SCALE (BIAS is the value at 0 mA),
     * 4-20 mA (4 x BIAS + SCALE) / 5, 0-20 mA BIAS; Range sup = SCALE. Typed limits (OTHER): no single answer.
     */
    public static double[] rangeFromBiasScale(Transducer transducer, boolean bipolar, String bias, String scale) {
        double b = parseField(bias, "BIAS");
        double s = parseField(scale, "SCALE");
        double low;
        if (bipolar) {
            low = 2 * b - s;
        } else if (transducer == Transducer.MA_4_20) {
            low = (4 * b + s) / 5;
        } else if (transducer == Transducer.MA_0_20) {
            low = b;
        } else {
            throw new IllegalArgumentException("BIAS/SCALE \u2192 Range so com transdutor 4-20 ou 0-20 mA escolhido.");
        }
        requireFinite("Range inf", low);
        return new double[] {low, s};
    }

    /**
     * The five points of the spreadsheet table (Range inf, 25, 50, 75%, Range sup). Bipolar with a symmetric range
     * gives -max, -50%, BIAS, +50%, max as in the spreadsheet.
     */
    public static Result[] points(double limInf, double limSup, double rangeInf, double rangeSup, boolean bipolar) {
        Result[] points = new Result[5];
        for (int i = 0; i < points.length; i++) {
            double measured = i == 4 ? rangeSup : rangeInf + (rangeSup - rangeInf) * i / 4;
            points[i] = calculate(limInf, limSup, rangeInf, rangeSup, measured, Mode.MEASURED, bipolar);
        }
        return points;
    }

    /**
     * Bipolar (spreadsheet "Faixa Bipolar", -20..+20 mA): INT16 -32768..32767, a negative current counts on
     * 32768 (ROUNDDOWN(mA / 20 x 32768)), a positive one on 32767 (INT(mA / 20 x 32767)).
     */
    public static Result calculate(double limInf, double limSup, double rangeInf, double rangeSup, double input,
            Mode mode, boolean bipolar) {
        double rangeSpan = rangeSup - rangeInf;
        double currentSpan = limSup - limInf;
        if (Math.abs(rangeSpan) <= NEAR_ZERO) {
            throw new IllegalArgumentException("Range superior deve ser diferente do inferior");
        }
        if (Math.abs(limSup) <= NEAR_ZERO) {
            throw new IllegalArgumentException("Limite superior deve ser diferente de zero");
        }
        if (Math.abs(currentSpan) <= NEAR_ZERO) {
            throw new IllegalArgumentException("Limites de corrente invalidos");
        }
        if (bipolar && !(limSup > 0 && Math.abs(limInf + limSup) <= NEAR_ZERO)) {
            throw new IllegalArgumentException("Faixa bipolar: limites de corrente devem ser simetricos (ex.: -20 e 20 mA).");
        }

        boolean rawInput = mode == Mode.RAW_INT16 || mode == Mode.RAW_HEX16;
        // Negated form also rejects NaN before the cast to int below.
        if (rawInput && !(input >= RAW_MIN && input <= RAW_MAX && Math.rint(input) == input)) {
            throw new IllegalArgumentException(INT16_MESSAGE);
        }

        // NMR5 SCADA: eng = BIAS + (SCALE - BIAS) * INT16 / 32767. SCALE is the value at INT16 32767
        // (BIAS + slope, exactly Range sup since 32767 is Limite superior), not the slope.
        double slope = limSup * rangeSpan / currentSpan;
        double bias = rangeSup - slope;
        double scale = rangeSup;

        double currentMa;
        double measured;
        if (mode == Mode.MEASURED) {
            measured = input;
            currentMa = ((measured - rangeInf) * currentSpan / rangeSpan) + limInf;
        } else if (rawInput) {
            // Bipolar negative INT16 back as x 20 / 32768. Unipolar this equals the SCADA formula (scadaEng);
            // eng -> INT16 truncates, so a typed eng read back differs by up to one count.
            currentMa = input * limSup / counts(input, bipolar);
            measured = ((currentMa - limInf) * rangeSpan / currentSpan) + rangeInf;
        } else {
            currentMa = input;
            measured = ((currentMa - limInf) * rangeSpan / currentSpan) + rangeInf;
        }

        double rawFloat = (currentMa / limSup) * counts(currentMa, bipolar);
        requireFinite("Corrente (mA)", currentMa);
        requireFinite("Medido", measured);
        requireFinite("SCALE", scale);
        requireFinite("BIAS", bias);
        requireFinite("INT16", rawFloat);

        // The typed raw is the result; the float round trip can truncate to raw-1. The cast truncates toward
        // zero: INT() of the spreadsheet for a positive current, ROUNDDOWN() for a negative one.
        // Kept as a double so an extreme input does not saturate at Integer.MAX_VALUE (% raw, SCADA value), like
        // Python's int(); "+ 0.0" turns a truncated -0.0 into 0.0.
        double raw = (rawInput ? input : rawFloat < 0 ? Math.ceil(rawFloat) : Math.floor(rawFloat)) + 0.0;
        int rawInt16 = (int) raw;
        // Outside int16 a masked hex would look like a valid reading.
        String rawHex16 = rawInt16 >= RAW_MIN && rawInt16 <= RAW_MAX
            ? String.format("0x%04x", rawInt16 & 0xFFFF)
            : "--";
        // Float rounding can push an exact full-scale input just past the limit.
        double tolerance = Math.abs(currentSpan) * 1e-9;
        boolean outOfSensorRange = currentMa < Math.min(limInf, limSup) - tolerance
            || currentMa > Math.max(limInf, limSup) + tolerance;

        int rawLow = bipolar ? RAW_MIN : 0;
        return new Result(measured, currentMa, bias, scale, rawInt16, rawHex16,
            ((measured - rangeInf) / rangeSpan) * 100, (raw / counts(raw, bipolar)) * 100,
            outOfSensorRange || raw < rawLow || raw > RAW_MAX, bias + (scale - bias) * raw / RAW_MAX);
    }

    // Full-scale count: 32768 for the negative half of a bipolar range, 32767 otherwise.
    private static double counts(double sign, boolean bipolar) {
        return bipolar && sign < 0 ? -(double) RAW_MIN : RAW_MAX;
    }

    private static void requireFinite(String name, double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(name + ": resultado fora da faixa numerica.");
        }
    }

    private static double parseField(String text, String field) {
        Double value = NumberInput.parseDecimal(text);
        if (value == null) {
            throw new IllegalArgumentException(field + ": valor numerico invalido.");
        }
        if (value.isInfinite()) {
            throw new IllegalArgumentException(field + ": valor deve ser um numero finito.");
        }
        return value;
    }

    private static int parseInt16(String text) {
        Integer value = NumberInput.parseInteger(text);
        if (value == null || value < RAW_MIN || value > RAW_MAX) {
            throw new IllegalArgumentException(INT16_MESSAGE);
        }
        return value;
    }

    private static int parseHex16(String text) {
        Integer value = NumberInput.parseHex(text);
        if (value == null || value < 0 || value > 0xFFFF) {
            throw new IllegalArgumentException(HEX16_MESSAGE);
        }
        return value > RAW_MAX ? value - 0x10000 : value;
    }
}
