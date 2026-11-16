package operacoes;

import java.util.function.IntUnaryOperator;

public class Calculos {

    private static final int INVALID_RESULT = -1;
    private static final int SOSTAT_RANGE_START = 0;
    private static final int SOSTAT_RANGE_END = 2047;

    private static final int PTNO_2W_NO_TS_START = 10000;
    private static final int PTNO_2W_NO_TS_END = 11023;
    private static final int PTNO_2W_NO_TS_OFFSET = 10000;

    private static final int PTNO_2W_TS_START = 15000;
    private static final int PTNO_2W_TS_END = 16023;
    private static final int PTNO_2W_TS_OFFSET = 15000;
    private static final int PTNO_2W_TS_RESULT_OFFSET = 2048;

    private static final int PTNO_4W_TS_START = 25000;
    private static final int PTNO_4W_TS_END = 25063;
    private static final int PTNO_4W_TS_OFFSET = 25000;
    private static final int PTNO_4W_TS_RESULT_OFFSET = 4608;

    private static final int PTNO_LATCH_TS_START = 36000;
    private static final int PTNO_LATCH_TS_END = 36063;
    private static final int PTNO_LATCH_TS_OFFSET = 36000;
    private static final int PTNO_LATCH_TS_RESULT_OFFSET = 5632;

    private static final int PTNO_LATCH_TS_PARTIAL_START = 36088;
    private static final int PTNO_LATCH_TS_PARTIAL_END = 36095;
    private static final int PTNO_LATCH_TS_PARTIAL_OFFSET = 36064;
    private static final int PTNO_LATCH_TS_PARTIAL_RESULT_OFFSET = 5760;

    private static final int DIVISOR_8 = 8;
    private static final int MULTIPLIER_16 = 16;
    private static final int MULTIPLIER_2 = 2;

    private static final int BITBYTE_2W_NO_TS_START = 0;
    private static final int BITBYTE_2W_NO_TS_END = 2047;
    private static final int BITBYTE_2W_NO_TS_OFFSET = 10000;

    private static final int BITBYTE_2W_TS_START = 2048;
    private static final int BITBYTE_2W_TS_END = 4095;
    private static final int BITBYTE_2W_TS_OFFSET = 27952;

    private static final int BITBYTE_4W_TS_START = 4608;
    private static final int BITBYTE_4W_TS_END = 4727;
    private static final int BITBYTE_4W_TS_OFFSET = 20392;

    private static final int BITBYTE_LATCH_TS_START = 5632;
    private static final int BITBYTE_LATCH_TS_END = 5751;
    private static final int BITBYTE_LATCH_TS_OFFSET = 30368;

    private static final int BITBYTE_LATCH_TS_PARTIAL_START = 5808;
    private static final int BITBYTE_LATCH_TS_PARTIAL_END = 5815;
    private static final int BITBYTE_LATCH_TS_PARTIAL_OFFSET = 36088;

    private static final int PSEUDO_RANGE_START = 7000;
    private static final int PSEUDO_RANGE_END = 8192;

    private static final ConversionRange[] PTNO_TO_BITBYTE_RANGES = {
        new ConversionRange(SOSTAT_RANGE_START, SOSTAT_RANGE_END, value -> value),
        new ConversionRange(PTNO_2W_NO_TS_START, PTNO_2W_NO_TS_END,
            value -> (value - PTNO_2W_NO_TS_OFFSET) * MULTIPLIER_2),
        new ConversionRange(PTNO_2W_TS_START, PTNO_2W_TS_END,
            value -> ((value - PTNO_2W_TS_OFFSET) * MULTIPLIER_2) + PTNO_2W_TS_RESULT_OFFSET),
        new ConversionRange(PTNO_4W_TS_START, PTNO_4W_TS_END,
            value -> calculatePtnoBlock(value, PTNO_4W_TS_OFFSET, PTNO_4W_TS_RESULT_OFFSET)),
        new ConversionRange(PTNO_LATCH_TS_START, PTNO_LATCH_TS_END,
            value -> calculatePtnoBlock(value, PTNO_LATCH_TS_OFFSET, PTNO_LATCH_TS_RESULT_OFFSET)),
        new ConversionRange(PTNO_LATCH_TS_PARTIAL_START, PTNO_LATCH_TS_PARTIAL_END,
            value -> calculatePtnoBlock(
                value,
                PTNO_LATCH_TS_PARTIAL_OFFSET,
                PTNO_LATCH_TS_PARTIAL_RESULT_OFFSET))
    };

    private static final ConversionRange[] BITBYTE_TO_PTNO_RANGES = {
        new ConversionRange(BITBYTE_2W_NO_TS_START, BITBYTE_2W_NO_TS_END,
            value -> calculateEvenOnly(value, BITBYTE_2W_NO_TS_OFFSET)),
        new ConversionRange(BITBYTE_2W_TS_START, BITBYTE_2W_TS_END,
            value -> calculateEvenOnly(value + BITBYTE_2W_TS_OFFSET, 0)),
        new ConversionRange(BITBYTE_4W_TS_START, BITBYTE_4W_TS_END,
            value -> calculateBitByteBlock(value, BITBYTE_4W_TS_START, BITBYTE_4W_TS_OFFSET)),
        new ConversionRange(BITBYTE_LATCH_TS_START, BITBYTE_LATCH_TS_END,
            value -> calculateBitByteBlock(value, BITBYTE_LATCH_TS_START, BITBYTE_LATCH_TS_OFFSET)),
        new ConversionRange(BITBYTE_LATCH_TS_PARTIAL_START, BITBYTE_LATCH_TS_PARTIAL_END,
            value -> BITBYTE_LATCH_TS_PARTIAL_OFFSET + (value - BITBYTE_LATCH_TS_PARTIAL_START)),
        new ConversionRange(PSEUDO_RANGE_START, PSEUDO_RANGE_END, value -> 0)
    };

    public static int calcula_1(String t1) {
        int n1 = parseInput(t1);
        return convertFromRanges(n1, PTNO_TO_BITBYTE_RANGES);
    }

    public static int calcula_2(String t2) {
        int n2 = parseInput(t2);
        return convertFromRanges(n2, BITBYTE_TO_PTNO_RANGES);
    }

    private static int convertFromRanges(int value, ConversionRange[] ranges) {
        if (value < 0) {
            return INVALID_RESULT;
        }

        for (ConversionRange range : ranges) {
            if (range.contains(value)) {
                return range.convert(value);
            }
        }

        return INVALID_RESULT;
    }

    private static int calculateEvenOnly(int value, int resultOffset) {
        if (value % MULTIPLIER_2 != 0) {
            return INVALID_RESULT;
        }

        return (value / MULTIPLIER_2) + resultOffset;
    }

    private static int calculatePtnoBlock(int value, int rangeOffset, int resultOffset) {
        int normalized = value - rangeOffset;

        return ((normalized / DIVISOR_8) * MULTIPLIER_16)
            + ((normalized % DIVISOR_8) + resultOffset);
    }

    private static int calculateBitByteBlock(int value, int rangeStart, int resultOffset) {
        if (((value - rangeStart) % 16) > 7) {
            return INVALID_RESULT;
        }

        int block = (value - rangeStart) / 16;
        int offset = 8 * block;

        return (value + resultOffset) - offset;
    }

    /** Note shown next to a valid PTNO -> BitByte result (same text as the C++ app), or "". */
    public static String ptnoNote(int ptno) {
        return ptno >= SOSTAT_RANGE_START && ptno <= SOSTAT_RANGE_END ? "SOSTAT" : "";
    }

    /** Note shown next to a valid BitByte -> PTNO result (same text as the C++ app), or "". */
    public static String bitByteNote(int bitByte) {
        if (bitByte >= BITBYTE_2W_NO_TS_START && bitByte <= BITBYTE_2W_NO_TS_END) {
            return "2WAY sem timestamp";
        }
        return bitByte >= PSEUDO_RANGE_START && bitByte <= PSEUDO_RANGE_END ? "PseudoPoint retorna PTNO 0" : "";
    }

    public static int calcula_raw(String tvmin) {
        return parseInput(tvmin);
    }

    private static int parseInput(String value) {
        Integer parsed = NumberInput.parseInteger(value);
        return parsed == null ? INVALID_RESULT : parsed;
    }

    private static final class ConversionRange {
        private final int start;
        private final int end;
        private final IntUnaryOperator converter;

        private ConversionRange(int start, int end, IntUnaryOperator converter) {
            this.start = start;
            this.end = end;
            this.converter = converter;
        }

        private boolean contains(int value) {
            return value >= start && value <= end;
        }

        private int convert(int value) {
            return converter.applyAsInt(value);
        }
    }
}
