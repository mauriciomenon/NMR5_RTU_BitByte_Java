package operacoes;

import operacoes.AnalogCalculator.Mode;
import operacoes.AnalogCalculator.Result;
import operacoes.AnalogCalculator.Transducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Same cases and expected values as tests/test_analog_logic.py (Python app) and calculator_tests.cpp (C++ app). */
public class AnalogCalculatorTest {

    private static final String[] FIELD_NAMES = {"Limite inferior", "Limite superior", "Range inf", "Range sup", "Valor"};
    private static final String INT16_MESSAGE = "INT16 deve ser um inteiro entre -32768 e 32767.";
    private static final String HEX16_MESSAGE = "HEX16 deve estar entre 0x0000 e 0xffff.";

    private static Result measured(double limInf, double limSup, double rangeInf, double rangeSup, double value) {
        return AnalogCalculator.calculate(limInf, limSup, rangeInf, rangeSup, value, Mode.MEASURED);
    }

    private static Result text(String value, Mode mode) {
        return AnalogCalculator.calculate("4", "20", "0", "10", value, mode);
    }

    private static String error(Executable call) {
        return assertThrows(IllegalArgumentException.class, call).getMessage();
    }

    private static String repeat(char c, int count) {
        return new String(new char[count]).replace('\0', c);
    }

    @Test
    void defaultsMatchRawCountsV12() {
        Result result = measured(4, 20, 0, 10, 5);

        assertEquals(12.0, result.currentMa);
        assertEquals(5.0, result.measured);
        assertEquals(-2.5, result.bias);
        assertEquals(10.0, result.scale);
        assertEquals(19660, result.rawInt16);
        assertEquals("0x4ccc", result.rawHex16);
        assertEquals(50.0, result.rangePercent);
        assertEquals(60.0, result.rawPercent, 0.01);
        assertFalse(result.outOfScale);
    }

    @Test
    void scaledRangeKeepsV12Formula() {
        Result result = measured(4, 20, 0, 100, 50);

        assertEquals(12.0, result.currentMa);
        assertEquals(50.0, result.measured);
        assertEquals(-25.0, result.bias);
        assertEquals(100.0, result.scale);
        assertEquals(19660, result.rawInt16);
        assertEquals("0x4ccc", result.rawHex16);
        assertEquals(50.0, result.rangePercent);
        assertEquals(60.0, result.rawPercent, 0.01);
    }

    // Round 3 vector of the five NMR5 apps: SCALE is Range sup itself, not BIAS + slope (that sum lost 0.1 to
    // rounding against 1e16 and gave SCALE 0 in the Web app). Bipolar too.
    @Test
    void scaleIsRangeSupEvenWithAnExtremeRange() {
        assertEquals(0.1, measured(4, 20, -10000000000000000.0, 0.1, 0.1).scale);
        assertEquals(0.1, AnalogCalculator.calculate(-20, 20, -10000000000000000.0, 0.1, 0.1, Mode.MEASURED, true).scale);
        assertEquals(0.1, AnalogCalculator.calculate("4", "20", "-10000000000000000", "0.1", "0.1", Mode.MEASURED).scale);
    }

    // External audit 2026-11-17, item 17: an extreme value (4-20 mA, 0..10, measured 1e8) saturated the raw count at
    // Integer.MAX_VALUE and gave a wrong % raw; like Python, the truncated count keeps its real size.
    @Test
    void extremeInputDoesNotSaturateTheRawPercent() {
        Result result = measured(4, 20, 0, 10, 1e8);
        double raw = Math.floor((1e8 * 16 / 10 + 4) / 20 * 32767);
        assertEquals(raw / 32767 * 100, result.rawPercent, 1e-6 * raw);
        assertEquals("--", result.rawHex16);
        assertTrue(result.outOfScale);
        assertEquals(1e8, result.scadaEng, 1e-6 * 1e8, "SCADA value of the real count, not of 2^31 - 1");
        // A small negative raw (current just below 0 mA) truncates to 0, not -0.
        assertEquals(0.0, measured(4, 20, 0, 10, -2.5 - 1e-9).rawPercent);
    }

    @Test
    void usesConfiguredCurrentLimits() {
        Result result = measured(0, 10, 0, 100, 5);

        assertEquals(0.5, result.currentMa);
        assertEquals(5.0, result.measured);
        assertEquals(0.0, result.bias);
        assertEquals(100.0, result.scale);
        assertEquals(1638, result.rawInt16);
        assertEquals("0x0666", result.rawHex16);
        assertEquals(5.0, result.rangePercent);
        assertEquals(5.0, result.rawPercent, 0.01);
    }

    @Test
    void negativeRawIsFormattedAsHex16() {
        Result result = measured(4, 20, 0, 10, -5);

        assertEquals(-6553, result.rawInt16);
        assertEquals("0xe667", result.rawHex16);
        assertTrue(result.outOfScale);
    }

    @Test
    void fromCurrentMa() {
        Result result = text("12", Mode.CURRENT_MA);

        assertEquals(5.0, result.measured);
        assertEquals(12.0, result.currentMa);
        assertEquals(19660, result.rawInt16);
        assertEquals("0x4ccc", result.rawHex16);
    }

    @Test
    void fromRawInt16AndHex16() {
        for (Result result : new Result[] {text("19660", Mode.RAW_INT16), text("0x4ccc", Mode.RAW_HEX16)}) {
            assertEquals(4.999, result.measured, 0.01);
            assertEquals(12.0, result.currentMa, 0.01);
            assertEquals(19660, result.rawInt16);
            assertEquals("0x4ccc", result.rawHex16);
        }
        Result half = text("16383", Mode.RAW_INT16);
        assertEquals(9.9998, half.currentMa, 0.001);
        assertEquals(3.7499, half.measured, 0.001);
        assertEquals(16383, half.rawInt16);
    }

    @Test
    void negativeRawInput() {
        for (Result result : new Result[] {text("0xe667", Mode.RAW_HEX16), text("-6553", Mode.RAW_INT16)}) {
            assertEquals(-6553, result.rawInt16);
            assertEquals("0xe667", result.rawHex16);
            assertTrue(result.outOfScale);
        }
    }

    @Test
    void rawBoundaries() {
        Result low = text("0", Mode.RAW_INT16);
        assertEquals(0.0, low.currentMa, 0.0001);
        assertEquals(-2.5, low.measured, 0.0001);
        assertEquals(0, low.rawInt16);
        assertEquals(0.0, low.rawPercent, 0.0001);
        assertTrue(low.outOfScale);

        Result high = text("32767", Mode.RAW_INT16);
        assertEquals(10.0, high.measured, 0.0001);
        assertEquals(20.0, high.currentMa, 0.0001);
        assertEquals(32767, high.rawInt16);
        assertEquals(100.0, high.rawPercent, 0.0001);
        assertFalse(high.outOfScale);

        assertTrue(measured(4, 20, 0, 10, 20).outOfScale);
    }

    @Test
    void dotAndCommaDecimalInput() {
        assertEquals("0x51ea", AnalogCalculator.calculate("4.0", "20.0", "0.0", "10.0", "5.5", Mode.MEASURED).rawHex16);
        assertEquals("0x51ea", AnalogCalculator.calculate("4,0", "20,0", "0,0", "10,0", "5,5", Mode.MEASURED).rawHex16);

        Result result = AnalogCalculator.calculate(" 4,0 ", "20", "0", "10,0", " 4,5\t", Mode.MEASURED);
        Result expected = measured(4, 20, 0, 10, 4.5);
        assertEquals(expected.currentMa, result.currentMa);
        assertEquals(expected.rawInt16, result.rawInt16);
        assertEquals("Valor: valor numerico invalido.", error(() -> text("1.234,5", Mode.MEASURED)));
    }

    @Test
    void rejectsZeroSpans() {
        assertEquals("Range superior deve ser diferente do inferior", error(() -> measured(4, 20, 10, 10, 5)));
        assertEquals("Limites de corrente invalidos", error(() -> measured(4, 4, 0, 10, 5)));
        assertEquals("Limite superior deve ser diferente de zero", error(() -> measured(4, 0, 0, 10, 5)));
        assertEquals("Limite superior deve ser diferente de zero", error(() -> measured(-20, 0, 0, 10, 5)));
        // lim_sup == 0 wins over the zero span check.
        assertEquals("Limite superior deve ser diferente de zero", error(() -> measured(0, 0, 0, 10, 5)));
    }

    // Same limit as qFuzzyIsNull in the C++ app: |span| <= 1e-12 is zero.
    @Test
    void rejectsNearZeroSpans() {
        assertEquals("Range superior deve ser diferente do inferior", error(() -> measured(4, 20, 0, 1e-12, 0)));
        assertEquals("Range superior deve ser diferente do inferior", error(() -> measured(4, 20, 0, -1e-13, 0)));
        assertEquals("Range superior deve ser diferente do inferior", error(() -> measured(4, 20, 0, 1e-300, 0)));
        assertEquals("Limite superior deve ser diferente de zero", error(() -> measured(-4, 1e-12, 0, 10, 5)));
        assertEquals("Limite superior deve ser diferente de zero", error(() -> measured(-4, -1e-13, 0, 10, 5)));
        assertEquals("Limites de corrente invalidos", error(() -> measured(4, 4.0000000000001, 0, 10, 5)));
        assertEquals("Range superior deve ser diferente do inferior",
            error(() -> AnalogCalculator.calculate("4", "20", "0", "0,000000000001", "0", Mode.MEASURED)));

        // Just above the limit still calculates.
        assertEquals(50.0, measured(4, 20, 0, 1e-11, 5e-12).rangePercent, 1e-9);
        assertEquals(5.0, measured(0, 1e-11, 0, 10, 5).measured);
    }

    @Test
    void rejectsNonFiniteAndInvalidFields() {
        for (String bad : new String[] {"inf", "-inf", "nan", "1e999", repeat('9', 400), "abc", ""}) {
            for (int position = 0; position < FIELD_NAMES.length; position++) {
                String[] args = {"4", "20", "0", "10", "5"};
                args[position] = bad;
                String message = error(() ->
                    AnalogCalculator.calculate(args[0], args[1], args[2], args[3], args[4], Mode.MEASURED));
                assertTrue(message.startsWith(FIELD_NAMES[position] + ": "), bad + " -> " + message);
            }
        }
        assertEquals("Valor: valor numerico invalido.", error(() -> text("nan", Mode.CURRENT_MA)));
        assertEquals("Valor: valor deve ser um numero finito.", error(() -> text(repeat('9', 400), Mode.MEASURED)));
    }

    @Test
    void rejectsNonFiniteResults() {
        assertEquals("Corrente (mA): resultado fora da faixa numerica.", error(() -> measured(-1e308, 1e308, 0, 1, 1e308)));
        assertEquals("INT16: resultado fora da faixa numerica.",
            error(() -> AnalogCalculator.calculate(0, 1e-6, 0, 10, 1e300, Mode.CURRENT_MA)));
        // A range that overflows double is an error, not inf in the result.
        assertEquals("Corrente (mA): resultado fora da faixa numerica.",
            error(() -> AnalogCalculator.calculate("4", "20", "-" + repeat('9', 308), repeat('9', 308), "5", Mode.MEASURED)));
    }

    @Test
    void rawInputRoundTripsOverFullInt16Range() {
        double[][] limits = {{4, 20}, {4, 10}, {4, 0.3}, {4, 7.77}, {1, 5}, {0, 7.3}};
        for (double[] limit : limits) {
            for (int raw = -32768; raw <= 32767; raw++) {
                String hex = String.format("0x%04x", raw & 0xFFFF);
                Result result = AnalogCalculator.calculate(limit[0], limit[1], 0, 10, raw, Mode.RAW_INT16);
                assertEquals(raw, result.rawInt16);
                assertEquals(hex, result.rawHex16);
                // The other outputs keep the original formulas.
                assertEquals((raw * limit[1]) / 32767, result.currentMa);
                assertEquals(((double) raw / 32767) * 100.0, result.rawPercent);
            }
        }
        for (int raw = -32768; raw <= 32767; raw++) {
            String hex = String.format("%04x", raw & 0xFFFF);
            assertEquals(raw, text(hex, Mode.RAW_HEX16).rawInt16);
        }
    }

    @Test
    void rawInt16InputRejectsOutOfRange() {
        for (String value : new String[] {
                "-32769", "32768", "65535", "-3000000000", repeat('9', 400), "1.5", "abc", "", "inf"}) {
            assertEquals(INT16_MESSAGE, error(() -> text(value, Mode.RAW_INT16)), value);
        }
        // The calculator itself must not cast an out-of-range or fractional raw.
        assertEquals(INT16_MESSAGE, error(() -> AnalogCalculator.calculate(4, 20, 0, 10, 32768, Mode.RAW_INT16)));
        assertEquals(INT16_MESSAGE, error(() -> AnalogCalculator.calculate(4, 20, 0, 10, 1.5, Mode.RAW_HEX16)));
        assertEquals(INT16_MESSAGE, error(() -> AnalogCalculator.calculate(4, 20, 0, 10, Double.NaN, Mode.RAW_INT16)));
    }

    @Test
    void rawHex16InputRejectsOutOfRange() {
        for (String value : new String[] {
                "-ffffff", "-1", "0x10000", "10000", "zz", "", repeat('f', 400), "-0x1", "0x-1", "-ffffffff", "-8000",
                "0x0x10", "0x+ff"}) {
            assertEquals(HEX16_MESSAGE, error(() -> text(value, Mode.RAW_HEX16)), value);
        }
    }

    @Test
    void rawInputAcceptsLimitsAndWhitespace() {
        assertEquals("0x8000", text(" -32768 ", Mode.RAW_INT16).rawHex16);
        assertEquals("0x7fff", text("32767", Mode.RAW_INT16).rawHex16);
        assertFalse(text("32767", Mode.RAW_INT16).outOfScale);
        assertEquals(-1, text(" 0XFFFF ", Mode.RAW_HEX16).rawInt16);
        assertEquals("0xffff", text(" 0XFFFF ", Mode.RAW_HEX16).rawHex16);
        assertEquals(0, text("0000", Mode.RAW_HEX16).rawInt16);
        assertEquals(0, text("0x0000", Mode.RAW_HEX16).rawInt16);
        assertEquals(-32768, text("8000", Mode.RAW_HEX16).rawInt16);
        assertEquals(255, text("+0xff", Mode.RAW_HEX16).rawInt16);
        assertEquals(0.5, text(".5", Mode.MEASURED).measured);
        assertEquals(5.0, text("5.", Mode.MEASURED).measured);
        for (String exponent : new String[] {"1e3", "inf", "nan"}) {
            assertEquals("Valor: valor numerico invalido.", error(() -> text(exponent, Mode.MEASURED)), exponent);
        }
    }

    @Test
    void valueOutsideInt16HasNoMaskedHex() {
        Result[] results = {
            measured(4, 20, 0, 10, 100), measured(4, 20, 0, 10, -100), text("40.001", Mode.CURRENT_MA),
            text("-20.01", Mode.CURRENT_MA), text("11", Mode.MEASURED)};
        for (Result result : results) {
            assertTrue(result.rawInt16 < -32768 || result.rawInt16 > 32767);
            assertEquals("--", result.rawHex16);
            assertTrue(result.outOfScale);
        }
        assertEquals(35388, text("11", Mode.MEASURED).rawInt16);
    }

    @Test
    void exactFullScaleIsNotOutOfScaleByRounding() {
        // 0.1 + (100.1 - 0.1) * (0.3 - 0.1) / 100.0 == 0.30000000000000004
        Result top = measured(0.1, 0.3, 0.1, 100.1, 100.1);
        assertTrue(top.currentMa > 0.3);
        assertFalse(top.outOfScale);

        // (3.3 - -0.3) * 20 / 3.6 evaluates to 20.000000000000004 in doubles.
        Result rounded = measured(0, 20, -0.3, 3.3, 3.3);
        assertEquals(32767, rounded.rawInt16);
        assertFalse(rounded.outOfScale);

        for (double limInf : new double[] {0, 1, 4}) {
            for (double limSup : new double[] {5, 10, 20}) {
                for (double rangeInf : new double[] {0, 0.1, -0.3, 1.1, -50}) {
                    for (double rangeSup : new double[] {0.3, 0.7, 1.3, 3.3, 10.1, 99.9, 150}) {
                        for (double value : new double[] {rangeInf, rangeSup}) {
                            assertFalse(measured(limInf, limSup, rangeInf, rangeSup, value).outOfScale,
                                limInf + ".." + limSup + " range " + rangeInf + ".." + rangeSup + " measured " + value);
                        }
                    }
                }
                for (double current : new double[] {limInf, limSup}) {
                    assertFalse(AnalogCalculator.calculate(limInf, limSup, 0, 10, current, Mode.CURRENT_MA).outOfScale);
                }
            }
        }

        // The tolerance must not hide real excursions.
        assertTrue(measured(4, 20, 0, 10, 10.001).outOfScale);
        assertTrue(measured(4, 20, 0, 10, -0.001).outOfScale);
        assertTrue(text("20.001", Mode.CURRENT_MA).outOfScale);
        assertTrue(text("3.999", Mode.CURRENT_MA).outOfScale);
    }

    // NMR5 SCADA (Excel calculator, DB4 RANGER_SOANLG): eng = BIAS + (SCALE - BIAS) * INT16 / 32767,
    // so SCALE is the engineering value at INT16 32767. {limInf, limSup, rangeInf, rangeSup, BIAS, SCALE}.
    private static final double[][] SCADA_VECTORS = {
        {4, 20, 0, 100, -25, 100},
        {4, 20, 0, 80, -20, 80},
        {4, 20, -10, 10, -15, 10},
        {0, 20, -36, 36, -36, 36},
        {0, 20, 0, 100, 0, 100},
        {-20, 20, -100, 100, 0, 100},
    };

    private static double scadaEng(Result result, int raw) {
        return result.bias + (result.scale - result.bias) * raw / 32767;
    }

    private static String name(double[] v) {
        return v[0] + ".." + v[1] + " mA, " + v[2] + ".." + v[3];
    }

    @Test
    void biasAndScaleMatchTheScada() {
        for (double[] v : SCADA_VECTORS) {
            Result result = measured(v[0], v[1], v[2], v[3], v[2]);
            assertEquals(v[4], result.bias, 1e-9, "BIAS " + name(v));
            assertEquals(v[5], result.scale, 1e-9, "SCALE " + name(v));
        }
    }

    @Test
    void spreadsheetTable4to20Range0to80() {
        double[] eng = {0, 20, 40, 60, 80};
        double[] ma = {4, 8, 12, 16, 20};
        int[] raw = {6553, 13106, 19660, 26213, 32767};
        for (int i = 0; i < eng.length; i++) {
            Result result = measured(4, 20, 0, 80, eng[i]);
            assertEquals(ma[i], result.currentMa, 1e-9, "mA at " + eng[i]);
            assertEquals(raw[i], result.rawInt16, "INT16 at " + eng[i]);
            assertEquals(-20.0, result.bias, 1e-9);
            assertEquals(80.0, result.scale, 1e-9);
        }
    }

    @Test
    void scadaFormulaRoundTripsAtTheEnds() {
        for (double[] v : SCADA_VECTORS) {
            // Unipolar: INT16 of the range start and 32767; bipolar: -32767 and 32767.
            int low = v[0] < 0 ? -32767 : measured(v[0], v[1], v[2], v[3], v[2]).rawInt16;
            for (int raw : new int[] {low, 32767}) {
                Result result = AnalogCalculator.calculate(v[0], v[1], v[2], v[3], raw, Mode.RAW_INT16);
                assertEquals(result.measured, scadaEng(result, raw), 1e-9, name(v) + " INT16 " + raw);
            }
            Result top = AnalogCalculator.calculate(v[0], v[1], v[2], v[3], 32767, Mode.RAW_INT16);
            assertEquals(v[3], scadaEng(top, 32767), 1e-9, name(v) + " full scale");
            Result bottom = AnalogCalculator.calculate(v[0], v[1], v[2], v[3], low, Mode.RAW_INT16);
            // Truncated INT16: the range start is within one count of the SCADA value.
            assertEquals(v[2], scadaEng(bottom, low), (v[3] - v[2]) / 32767.0 * 1.0001, name(v) + " range start");
        }
    }

    // ---- Calculator v2: same vectors as the Web app (tests/calculadora_v2.mjs), the parity reference ----

    private static void assertTable(Result[] points, double[][] rows, String[] hex) {
        for (int i = 0; i < points.length; i++) {
            assertEquals(rows[i][0], points[i].measured, 1e-9, "eng " + i);
            assertEquals(rows[i][1], points[i].currentMa, 1e-9, "mA " + i);
            assertEquals((int) rows[i][2], points[i].rawInt16, "INT16 " + i);
            assertEquals(hex[i], points[i].rawHex16, "HEX16 " + i);
            assertFalse(points[i].outOfScale, "point " + i);
        }
    }

    @Test
    void spreadsheetTableUnipolar() {
        Result[] points = AnalogCalculator.points(4, 20, 0, 80, false);
        assertTable(points, new double[][] {{0, 4, 6553}, {20, 8, 13106}, {40, 12, 19660}, {60, 16, 26213}, {80, 20, 32767}},
            new String[] {"0x1999", "0x3332", "0x4ccc", "0x6665", "0x7fff"});
        for (Result r : points) {
            assertEquals(-20.0, r.bias);
            assertEquals(80.0, r.scale);
            // The SCADA reads the truncated INT16 back at most one count below.
            assertTrue(r.scadaEng <= r.measured + 1e-12 && r.measured - r.scadaEng <= 80.0 / 32767 + 1e-12, "" + r.scadaEng);
        }
    }

    // 0-20 bipolar, max 80 in the spreadsheet = Range -80..80 here (Range inf is the value at -20 mA).
    @Test
    void spreadsheetTableBipolar() {
        Result[] points = AnalogCalculator.points(-20, 20, -80, 80, true);
        assertTable(points, new double[][] {{-80, -20, -32768}, {-40, -10, -16384}, {0, 0, 0}, {40, 10, 16383}, {80, 20, 32767}},
            new String[] {"0x8000", "0xc000", "0x0000", "0x3fff", "0x7fff"});
        for (Result r : points) {
            assertEquals(0.0, r.bias, "BIAS is the value at 0 mA");
            assertEquals(80.0, r.scale);
        }
        assertEquals(80.0 / 32767 * -32768, points[0].scadaEng, 1e-9, "spreadsheet column I");
    }

    @Test
    void bipolarInt16IsTheSpreadsheetFormula() {
        for (int tenths = -200; tenths <= 200; tenths++) {
            double ma = tenths / 10.0;
            int expected = ma > 0 ? (int) Math.floor(ma / 20 * 32767) : (int) (ma / 20 * 32768);
            assertEquals(expected, AnalogCalculator.calculate("-20", "20", "-80", "80", String.valueOf(ma),
                Mode.CURRENT_MA, true).rawInt16, ma + " mA");
        }
        for (Result r : new Result[] {
                AnalogCalculator.calculate("-20", "20", "-80", "80", "-32768", Mode.RAW_INT16, true),
                AnalogCalculator.calculate("-20", "20", "-80", "80", "8000", Mode.RAW_HEX16, true)}) {
            assertEquals(-20.0, r.currentMa);
            assertEquals(-80.0, r.measured);
            assertEquals(-100.0, r.rawPercent);
            assertFalse(r.outOfScale);
        }
        assertEquals("Faixa bipolar: limites de corrente devem ser simetricos (ex.: -20 e 20 mA).",
            error(() -> AnalogCalculator.calculate("4", "20", "0", "80", "1", Mode.MEASURED, true)));
        // Unipolar keeps the desktop rule: 32767 on both sides, a negative raw is out of scale.
        Result plain = AnalogCalculator.calculate("0", "20", "0", "100", "-10", Mode.CURRENT_MA);
        assertEquals(-16383, plain.rawInt16);
        assertTrue(plain.outOfScale);
    }

    @Test
    void inversePathOnlyWhereUniqueAndExact() {
        Object[][] cases = {
            {Transducer.MA_4_20, false, "-25", "100", 0.0, 100.0}, // DB4 GENERADOR DEVANADO ESTATOR TEMP
            {Transducer.MA_4_20, false, "-20", "80", 0.0, 80.0}, // spreadsheet
            {Transducer.MA_4_20, false, "-15", "10", -10.0, 10.0},
            {Transducer.MA_0_20, false, "-36", "36", -36.0, 36.0},
            {Transducer.MA_0_20, false, "0", "100", 0.0, 100.0},
            {Transducer.MA_0_20, true, "0", "100", -100.0, 100.0}};
        for (Object[] c : cases) {
            Transducer type = (Transducer) c[0];
            boolean bipolar = (Boolean) c[1];
            double[] range = AnalogCalculator.rangeFromBiasScale(type, bipolar, (String) c[2], (String) c[3]);
            assertEquals((Double) c[4], range[0], java.util.Arrays.toString(c));
            assertEquals((Double) c[5], range[1], java.util.Arrays.toString(c));
            // And back: the range gives the same BIAS/SCALE.
            String[] limits = type.limits(bipolar);
            Result r = AnalogCalculator.calculate(limits[0], limits[1], String.valueOf(range[0]),
                String.valueOf(range[1]), "0", Mode.MEASURED, bipolar);
            assertEquals(Double.parseDouble((String) c[2]), r.bias, 1e-12);
            assertEquals(Double.parseDouble((String) c[3]), r.scale, 1e-12);
        }
        assertEquals("BIAS/SCALE \u2192 Range so com transdutor 4-20 ou 0-20 mA escolhido.",
            error(() -> AnalogCalculator.rangeFromBiasScale(Transducer.OTHER, false, "-25", "100")));
        assertEquals("BIAS: valor numerico invalido.",
            error(() -> AnalogCalculator.rangeFromBiasScale(Transducer.MA_4_20, false, "x", "100")));
    }

    // INT16 -> eng is unique (the SCADA formula); eng -> INT16 truncates, so the SCADA reads back up to one count below.
    @Test
    void rawToEngIsTheScadaValueAndEngToRawWithinOneCount() {
        for (String[] limits : new String[][] {{"4", "20"}, {"0", "20"}}) {
            for (int raw = 0; raw <= 32767; raw++) {
                Result r = AnalogCalculator.calculate(limits[0], limits[1], "-10", "70", String.valueOf(raw), Mode.RAW_INT16);
                assertEquals(r.scadaEng, r.measured, 1e-9, limits[0] + " mA raw " + raw);
            }
        }
        for (int i = 0; i <= 4000; i++) {
            double eng = -10 + 80.0 * i / 4000;
            Result r = AnalogCalculator.calculate(4, 20, -10, 70, eng, Mode.MEASURED);
            double count = (r.scale - r.bias) / 32767;
            assertTrue(r.scadaEng <= eng + 1e-9 && eng - r.scadaEng <= count + 1e-9, eng + " -> " + r.rawInt16);
        }
    }

    @Test
    void transducerFromLimitsAndBack() {
        assertEquals("[0-20 mA, 4-20 mA, outro]", java.util.Arrays.toString(Transducer.values()));
        assertEquals(Transducer.MA_4_20, Transducer.of("4", "20", false));
        assertEquals(Transducer.MA_0_20, Transducer.of("0,0", "20", false));
        assertEquals(Transducer.MA_0_20, Transducer.of("-20", "20", true));
        assertEquals(Transducer.OTHER, Transducer.of("4", "20", true));
        assertEquals(Transducer.OTHER, Transducer.of("2", "20", false));
        assertEquals(Transducer.OTHER, Transducer.of("abc", "20", false));
        assertEquals("[4, 20]", java.util.Arrays.toString(Transducer.MA_4_20.limits(false)));
        assertEquals("[0, 20]", java.util.Arrays.toString(Transducer.MA_0_20.limits(false)));
        assertEquals("[-20, 20]", java.util.Arrays.toString(Transducer.MA_0_20.limits(true)));
        assertEquals(null, Transducer.OTHER.limits(false));
    }

    @Test
    void modeLabelsAreTheOnesShownInTheOtherApps() {
        assertEquals("[Medido, mA, INT16, HEX16]", java.util.Arrays.toString(Mode.values()));
    }
}
