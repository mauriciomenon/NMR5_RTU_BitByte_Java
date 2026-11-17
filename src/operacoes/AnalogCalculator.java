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

        private Result(double measured, double currentMa, double bias, double scale, int rawInt16, String rawHex16,
                double rangePercent, double rawPercent, boolean outOfScale) {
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
        return calculate(limInfValue, limSupValue, rangeInfValue, rangeSupValue, input, mode);
    }

    public static Result calculate(double limInf, double limSup, double rangeInf, double rangeSup, double input,
            Mode mode) {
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

        boolean rawInput = mode == Mode.RAW_INT16 || mode == Mode.RAW_HEX16;
        // Negated form also rejects NaN before the cast to int below.
        if (rawInput && !(input >= RAW_MIN && input <= RAW_MAX && Math.rint(input) == input)) {
            throw new IllegalArgumentException(INT16_MESSAGE);
        }

        double currentMa;
        double measured;
        if (mode == Mode.MEASURED) {
            measured = input;
            currentMa = ((measured - rangeInf) * currentSpan / rangeSpan) + limInf;
        } else {
            currentMa = rawInput ? (input * limSup) / RAW_MAX : input;
            measured = ((currentMa - limInf) * rangeSpan / currentSpan) + rangeInf;
        }

        // NMR5 SCADA: eng = BIAS + (SCALE - BIAS) * INT16 / 32767. SCALE is the value at INT16 32767
        // (BIAS + slope, exactly Range sup since 32767 is Limite superior), not the slope.
        double slope = limSup * rangeSpan / currentSpan;
        double bias = rangeSup - slope;
        double scale = rangeSup;
        double rawFloat = (currentMa / limSup) * RAW_MAX;
        requireFinite("Corrente (mA)", currentMa);
        requireFinite("Medido", measured);
        requireFinite("SCALE", scale);
        requireFinite("BIAS", bias);
        requireFinite("INT16", rawFloat);

        // The typed raw is the result; the float round trip can truncate to raw-1.
        int rawInt16 = rawInput ? (int) input : (int) rawFloat;
        // Outside int16 a masked hex would look like a valid reading.
        String rawHex16 = rawInt16 >= RAW_MIN && rawInt16 <= RAW_MAX
            ? String.format("0x%04x", rawInt16 & 0xFFFF)
            : "--";
        // Float rounding can push an exact full-scale input just past the limit.
        double tolerance = Math.abs(currentSpan) * 1e-9;
        boolean outOfSensorRange = currentMa < Math.min(limInf, limSup) - tolerance
            || currentMa > Math.max(limInf, limSup) + tolerance;

        return new Result(measured, currentMa, bias, scale, rawInt16, rawHex16,
            ((measured - rangeInf) / rangeSpan) * 100, ((double) rawInt16 / RAW_MAX) * 100,
            outOfSensorRange || rawInt16 < 0 || rawInt16 > RAW_MAX);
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
