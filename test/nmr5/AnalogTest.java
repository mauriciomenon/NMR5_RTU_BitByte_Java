package nmr5;

import nmr5.Analog.Field;
import static nmr5.Analog.Polarity.BIPOLAR;
import static nmr5.Analog.Polarity.UNIPOLAR;
import static nmr5.Analog.Transducer.MA_0_20;
import static nmr5.Analog.Transducer.MA_4_20;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import nmr5.Analog.Calc;
import nmr5.Analog.Polarity;
import nmr5.Analog.Scaling;
import nmr5.Analog.Status;
import nmr5.Analog.TableRow;
import nmr5.Analog.Transducer;
import org.junit.jupiter.api.Test;

/** Vectors of the Rust analog.rs tests: the spreadsheet, the SCADA database and the Web tests/calculadora_v2.mjs. */
class AnalogTest {

    private static Calc calc(Transducer t, Polarity p, String min, String max) {
        Calc c = new Calc();
        c.setPolarity(p);
        if (p == UNIPOLAR) {
            c.setTransducer(t);
        }
        c.edit(Field.MIN, min);
        c.edit(Field.MAX, max);
        return c;
    }

    private static double[] biasScale(Transducer t, Polarity p, double min, double max) {
        Analog.BiasScale bs = Scaling.of(t, p, min, max).biasScale();
        return new double[] {bs.bias(), bs.scale()};
    }

    /** (eng, mA, INT16, HEX16) of the 5 table points. */
    private static List<String> rows(Transducer t, Polarity p, double min, double max) {
        return Analog.table(t, p, min, max).stream()
            .map(r -> r.eng() + " " + r.ma() + " " + r.int16() + " " + Analog.hex16(r.int16())).toList();
    }

    private static String[] texts(Calc c, Field... fields) {
        return Arrays.stream(fields).map(c::text).toArray(String[]::new);
    }

    @Test
    void fmt4KeepsAtMostFourDecimals() {
        double[] x = {-0.0015259255, 24.996948, -2760.0842, 100.0, -0.00001, -0.00004, 0.123456, -0.000049};
        String[] want = {"-0.0015", "24.9969", "-2760.08", "100", "-1e-05", "-4e-05", "0.1235", "-4.9e-05"};
        for (int i = 0; i < x.length; i++) {
            assertEquals(want[i], Analog.fmt4(x[i]), Double.toString(x[i]));
        }
    }

    @Test
    void numberTextIsPythonG6() {
        assertEquals("-25", Analog.fmtNum(-25.0));
        assertEquals("37.5", Analog.fmtNum(37.5));
        assertEquals("3.99976", Analog.fmtNum(3.999755851924192));
        assertEquals("11.9999", Analog.fmtNum(11.99987792596851));
        assertEquals("-0.0001526", Analog.fmtNum(-0.0001526));
        assertEquals("1.23457e+06", Analog.fmtNum(1234567.0));
        assertEquals("1e-05", Analog.fmtNum(0.00001));
        assertEquals("10", Analog.fmtNum(9.9999995));
        assertEquals("0", Analog.fmtNum(-0.0));
        assertEquals("-36", Analog.fmtG(-36.0, 10));
        // Python ties: the exact binary value decides (0.125 is a tie, 2.675 is below it), never half up.
        assertEquals("0.12", Analog.fmtG(0.125, 2));
        assertEquals("2.67", Analog.fmtG(2.675, 3));
        assertEquals("1e+16", Analog.fmtNum(1e16));
    }

    @Test
    void spreadsheetTable420Unipolar080() {
        assertEquals(List.of("0.0 4.0 6553 0x1999", "20.0 8.0 13106 0x3332", "40.0 12.0 19660 0x4ccc",
            "60.0 16.0 26213 0x6665", "80.0 20.0 32767 0x7fff"), rows(MA_4_20, UNIPOLAR, 0, 80));
        assertArrayEquals(new double[] {-20, 80}, biasScale(MA_4_20, UNIPOLAR, 0, 80));
        for (TableRow r : Analog.table(MA_4_20, UNIPOLAR, 0, 80)) {
            double scada = r.scadaEng();
            assertTrue(Math.abs(scada - r.eng()) <= 80.0 / 32767 + 1e-12 && scada <= r.eng() + 1e-12, "" + scada);
        }
    }

    @Test
    void databaseBiasScale() {
        assertArrayEquals(new double[] {-25, 100}, biasScale(MA_4_20, UNIPOLAR, 0, 100));
        assertArrayEquals(new double[] {-15, 10}, biasScale(MA_4_20, UNIPOLAR, -10, 10));
        assertArrayEquals(new double[] {-36, 36}, biasScale(MA_0_20, UNIPOLAR, -36, 36));
        assertEquals(100.0, Analog.engFromInt16(-25, 100, 32767));
    }

    @Test
    void extremeRangeScaleIsRangeSupExactly() {
        assertEquals(0.1, biasScale(MA_4_20, UNIPOLAR, -1e16, 0.1)[1]);
        assertEquals(0.1, biasScale(MA_0_20, BIPOLAR, -1e16, 0.1)[1]);
        assertEquals("0.1", calc(MA_4_20, UNIPOLAR, "-10000000000000000", "0.1").text(Field.SCALE));
        assertEquals("0.1", calc(MA_0_20, BIPOLAR, "-10000000000000000", "0.1").text(Field.SCALE));
    }

    @Test
    void bipolarTableMinus8080() {
        assertEquals(List.of("-80.0 -20.0 -32768 0x8000", "-40.0 -10.0 -16384 0xc000", "0.0 0.0 0 0x0000",
            "40.0 10.0 16383 0x3fff", "80.0 20.0 32767 0x7fff"), rows(MA_0_20, BIPOLAR, -80, 80));
        // BIAS is the value at 0 mA (the center), SCALE the value at 20 mA.
        assertArrayEquals(new double[] {0, 80}, biasScale(MA_0_20, BIPOLAR, -80, 80));
        assertEquals(80.0 / 32767 * -32768, Analog.table(MA_0_20, BIPOLAR, -80, 80).get(0).scadaEng(), 1e-9);
        Scaling s = Scaling.of(MA_0_20, BIPOLAR, -80, 80);
        assertTrue(Analog.table(MA_0_20, BIPOLAR, -80, 80).stream().noneMatch(r -> s.outOfScale(r.ma(), r.int16())));
    }

    @Test
    void bipolarInt16FollowsTheSpreadsheetFormula() {
        Scaling s = Scaling.of(MA_0_20, BIPOLAR, -80, 80);
        for (int tenths = -200; tenths <= 200; tenths++) {
            double ma = tenths / 10.0;
            long expected = (long) (ma > 0 ? Math.floor(ma / 20 * 32767) : ma / 20 * 32768);
            assertEquals(OptionalLong.of(expected), s.int16FromMa(ma), ma + " mA");
        }
        for (String[] typed : new String[][] {{"INT16", "-32768"}, {"HEX16", "8000"}}) {
            Calc c = calc(MA_0_20, BIPOLAR, "-80", "80");
            c.edit(Field.valueOf(typed[0]), typed[1]);
            assertArrayEquals(new String[] {"-20", "-80"}, texts(c, Field.MA, Field.ENG), typed[1]);
            assertNotEquals(Status.Kind.OUT_OF_SCALE, c.status.kind());
        }
    }

    @Test
    void unipolarNegativeCurrentUses32767AndIsOutOfScale() {
        Calc c = calc(MA_0_20, UNIPOLAR, "0", "100");
        c.edit(Field.MA, "-10");
        assertEquals("-16383", c.text(Field.INT16));
        assertEquals(Status.Kind.OUT_OF_SCALE, c.status.kind());
    }

    @Test
    void inversePathAndRoundTrip() {
        Object[][] cases = {{MA_4_20, UNIPOLAR, -25.0, 100.0, 0.0, 100.0}, {MA_4_20, UNIPOLAR, -20.0, 80.0, 0.0, 80.0},
            {MA_4_20, UNIPOLAR, -15.0, 10.0, -10.0, 10.0}, {MA_0_20, UNIPOLAR, -36.0, 36.0, -36.0, 36.0},
            {MA_0_20, UNIPOLAR, 0.0, 100.0, 0.0, 100.0}, {MA_0_20, BIPOLAR, 0.0, 100.0, -100.0, 100.0}};
        for (Object[] k : cases) {
            Transducer t = (Transducer) k[0];
            Polarity p = (Polarity) k[1];
            double[] got = Analog.rangeFromBiasScale(t, p, (double) k[2], (double) k[3]);
            assertArrayEquals(new double[] {(double) k[4], (double) k[5]}, got, t + " " + p);
            assertArrayEquals(new double[] {(double) k[2], (double) k[3]}, biasScale(t, p, got[0], got[1]), "round trip");
        }
    }

    @Test
    void engToInt16ReadsBackAtMostOneCountBelow() {
        Scaling s = Scaling.of(MA_4_20, UNIPOLAR, -10, 70);
        Analog.BiasScale bs = s.biasScale();
        double count = (bs.scale() - bs.bias()) / 32767;
        for (int i = 0; i <= 4000; i++) {
            double eng = -10 + 80.0 * i / 4000;
            double back = Analog.engFromInt16(bs.bias(), bs.scale(), s.int16FromMa(s.maFromEng(eng)).getAsLong());
            assertTrue(back <= eng + 1e-9 && eng - back <= count + 1e-9, eng + " -> " + back);
        }
    }

    @Test
    void formLikeTheWebVersion() {
        Calc c = calc(MA_4_20, UNIPOLAR, "0", "80");
        c.edit(Field.ENG, "40");
        assertArrayEquals(new String[] {"12", "19660", "0x4ccc"}, texts(c, Field.MA, Field.INT16, Field.HEX16));
        assertArrayEquals(new String[] {"-20", "80"}, texts(c, Field.BIAS, Field.SCALE));
        c.edit(Field.INT16, "6553");
        assertArrayEquals(new String[] {"3.99976", "0x1999", "6553"}, texts(c, Field.MA, Field.HEX16, Field.INT16));
        c.edit(Field.MAX, "100");
        assertArrayEquals(new String[] {"6553", "-25", "100"}, texts(c, Field.INT16, Field.BIAS, Field.SCALE));
        assertEquals(Field.INT16, c.source);

        c = calc(MA_4_20, UNIPOLAR, "0", "80");
        c.edit(Field.HEX16, "7fff");
        assertArrayEquals(new String[] {"20", "32767", "80", "7fff"}, texts(c, Field.MA, Field.INT16, Field.ENG, Field.HEX16));

        c = calc(MA_4_20, UNIPOLAR, "0", "80");
        c.edit(Field.BIAS, "-25");
        c.edit(Field.SCALE, "100");
        assertArrayEquals(new String[] {"0", "100", "-25", "100"}, texts(c, Field.MIN, Field.MAX, Field.BIAS, Field.SCALE));

        c = calc(MA_0_20, UNIPOLAR, "0", "80");
        c.edit(Field.BIAS, "-36");
        assertArrayEquals(new String[] {"-36", "80"}, texts(c, Field.MIN, Field.MAX));

        c = calc(MA_4_20, UNIPOLAR, "0", "80");
        c.setTransducer(MA_0_20);
        assertArrayEquals(new String[] {"0", "80", "0", "80"}, texts(c, Field.MIN, Field.MAX, Field.BIAS, Field.SCALE));
        c.edit(Field.MIN, "-80");
        c.setTransducer(MA_4_20);
        c.setPolarity(BIPOLAR);
        assertEquals(MA_0_20, c.transducer);
        assertArrayEquals(new String[] {"0", "80"}, texts(c, Field.BIAS, Field.SCALE));
        c.setTransducer(MA_4_20);
        assertEquals(UNIPOLAR, c.polarity);
    }

    @Test
    void errorsNeverEraseOtherFields() {
        String[][] edits = {{"ENG", "-"}, {"ENG", ""}, {"INT16", "40000"}, {"HEX16", "g"}, {"MAX", "0"}, {"BIAS", ","}};
        for (String[] e : edits) {
            Field field = Field.valueOf(e[0]);
            Calc c = calc(MA_4_20, UNIPOLAR, "0", "80");
            c.edit(Field.ENG, "40");
            String[] before = texts(c, Field.values());
            c.edit(field, e[1]);
            assertNotEquals(Status.IN_SCALE, c.status, field + "=" + e[1] + " must report an error");
            for (Field f : Field.values()) {
                assertEquals(f == field ? e[1] : before[f.ordinal()], c.text(f), field + "=" + e[1] + " changed " + f);
            }
        }
    }

    // The status texts the owner approved (20/11), exactly as the Rust app writes them.
    @Test
    void statusTextsAndClearing() {
        Calc c = new Calc();
        c.edit(Field.ENG, "150");
        assertEquals("Fora da escala (4-20 mA Unipolar)", c.status.text());
        c.edit(Field.MAX, "0");
        assertEquals("M\u00ednimo igual ao m\u00e1ximo.", c.status.text());
        c.edit(Field.MAX, "100");
        c.edit(Field.BIAS, "100");
        assertEquals("BIAS igual a SCALE.", c.status.text());
        // 50 of 0..100 is 12 mA: INT(12 / 20 * 32767) = INT(19660.2).
        c.edit(Field.ENG, "50");
        assertEquals(Status.IN_SCALE, c.status);
        assertEquals("19660", c.text(Field.INT16));
        c.setPolarity(BIPOLAR);
        c.edit(Field.ENG, "150");
        assertEquals("Fora da escala (0-20 mA Bipolar)", c.status.text());
        assertEquals("Dentro da escala", Status.IN_SCALE.text());
        assertEquals("Escala inv\u00e1lida.", Status.INVALID_SCALE.text());
        assertEquals("INT16 inv\u00e1lido.", Status.invalid(Field.INT16).text());
    }

    // Range min and max are 4/0 mA and 20 mA exactly; 0.001 beyond either end is out of scale.
    @Test
    void unipolarOutOfScaleEdges() {
        for (Transducer t : Transducer.values()) {
            for (String[] e : new String[][] {{"-10", "false"}, {"70", "false"}, {"-10.001", "true"}, {"70.001", "true"}}) {
                Calc c = calc(t, UNIPOLAR, "-10", "70");
                c.edit(Field.ENG, e[0]);
                assertEquals(Boolean.parseBoolean(e[1]), c.status.kind() == Status.Kind.OUT_OF_SCALE, t + " " + e[0]);
            }
        }
    }

    @Test
    void hex16Edges() {
        long[] raw = {0, -1, Analog.RAW_MAX, Analog.RAW_MIN, Analog.RAW_MAX + 1, Analog.RAW_MIN - 1, 0xFFFF, 0x10000};
        String[] want = {"0x0000", "0xffff", "0x7fff", "0x8000", "--", "--", "--", "--"};
        for (int i = 0; i < raw.length; i++) {
            assertEquals(want[i], Analog.hex16(raw[i]), Long.toString(raw[i]));
        }
        // ENG 100 of 0..10 is 164 mA, INT16 268689: no masked hex in the field.
        Calc c = calc(MA_4_20, UNIPOLAR, "0", "10");
        c.edit(Field.ENG, "100");
        assertArrayEquals(new String[] {"268689", "--"}, texts(c, Field.INT16, Field.HEX16));
    }

    @Test
    void numericOverflowAndZeroSpan() {
        String outOfNumbers = "Resultado fora da faixa num\u00e9rica.";
        Calc c = calc(MA_4_20, UNIPOLAR, "0", "0.00000000001");
        c.edit(Field.ENG, "1" + "0".repeat(308)); // 1e308 * 16 / 1e-11 overflows
        assertEquals(outOfNumbers, c.status.text());
        // ENG 1e17 of 0..100 is 2.6e19 counts, past a long: no saturated 9223372036854775807 in the INT16 field.
        c = calc(MA_4_20, UNIPOLAR, "0", "100");
        c.edit(Field.ENG, "100000000000000000");
        assertEquals(outOfNumbers, c.status.text());
        assertEquals("6553", c.text(Field.INT16));
        // A range or a BIAS near Double.MAX_VALUE gives an infinite result: the same message.
        c = calc(MA_4_20, UNIPOLAR, "0", "100");
        c.edit(Field.MAX, "1" + "0".repeat(308));
        assertEquals(outOfNumbers, c.status.text());
        // The BIAS field keeps its value; a value typed next draws no table nor chart with an infinite BIAS.
        assertEquals("-25", c.text(Field.BIAS));
        c.edit(Field.ENG, "5");
        assertEquals(outOfNumbers, c.status.text());
        assertEquals(Optional.empty(), c.table());
        c = calc(MA_4_20, UNIPOLAR, "0", "100");
        c.edit(Field.BIAS, "-1" + "0".repeat(308));
        assertEquals(outOfNumbers, c.status.text());
        // Finite BIAS and SCALE, but the SCADA value of a row overflows: threw in fmtG.
        List<String> row = Analog.analogRows(calc(MA_4_20, UNIPOLAR, "0", "9".repeat(305))).get(2);
        assertEquals(List.of("19660", "--"), List.of(row.get(3), row.get(5)));
        for (String max : new String[] {"0.000000000001", "-0.000000000001", "0.0000000000001", "0"}) {
            assertEquals("M\u00ednimo igual ao m\u00e1ximo.", calc(MA_4_20, UNIPOLAR, "0", max).status.text(), max);
        }
        assertEquals(Status.IN_SCALE, calc(MA_4_20, UNIPOLAR, "0", "0.000000000002").status);
    }

    // The spreadsheet assumes min 0; the apps add min.
    @Test
    void unipolarTableStartsAtMin() {
        assertEquals(List.of("50.0 4.0 6553 0x1999", "75.0 8.0 13106 0x3332", "100.0 12.0 19660 0x4ccc",
            "125.0 16.0 26213 0x6665", "150.0 20.0 32767 0x7fff"), rows(MA_4_20, UNIPOLAR, 50, 150));
    }

    @Test
    void analogRowsCurrentValue() {
        // 4-20 mA 0..80: INT16 10000 is 20 * 10000 / 32767 = 6.1037 mA, SCADA -20 + 100 * 10000 / 32767 = 10.5185.
        List<String> want = List.of("Atual", "10.5185", "6.1037", "10000", "0x2710", "10.5185");
        for (String[] typed : new String[][] {{"INT16", "+10000"}, {"HEX16", "2710"}}) {
            Calc c = calc(MA_4_20, UNIPOLAR, "0", "80");
            c.edit(Field.valueOf(typed[0]), typed[1]);
            List<List<String>> rows = Analog.analogRows(c);
            assertEquals(6, rows.size());
            assertEquals(want, rows.get(1), typed[1]);
        }
        // A value on a point marks that row instead of adding one.
        Calc c = calc(MA_4_20, UNIPOLAR, "0", "80");
        c.edit(Field.INT16, "19660");
        List<List<String>> rows = Analog.analogRows(c);
        assertEquals(5, rows.size());
        assertEquals("Atual (50%)", rows.get(2).get(0));
        assertEquals(List.of("Ponto", "Valor de ENG", "Corrente (mA)", "INT16", "HEX16", "SCADA"), Analog.ANALOG_HEADERS);
    }

    @Test
    void captionOfTheSmallChart() {
        // Default calculator: 4-20 mA, 0..100, ENG 0 (INT16 6553).
        Calc c = new Calc();
        assertEquals(Optional.of("BIAS: -25   SCALE: 100   (6553, 0)"), Analog.caption(c));
        c.edit(Field.INT16, "abc");
        assertEquals(Optional.of("BIAS: -25   SCALE: 100"), Analog.caption(c));
    }

    @Test
    void randomEditsNeverRewriteTheTypedFieldNorBlankAnother() {
        long[] seed = {7};
        java.util.function.DoubleSupplier random = () -> {
            seed[0] = (seed[0] * 1103515245L + 12345) % 2147483648L;
            return seed[0] / 2147483648.0;
        };
        Field[] keys = {Field.ENG, Field.MA, Field.INT16, Field.HEX16, Field.MIN, Field.MAX, Field.BIAS, Field.SCALE};
        Calc c = calc(MA_4_20, UNIPOLAR, "0", "80");
        for (int n = 0; n < 5000; n++) {
            int pick = (int) (random.getAsDouble() * 10);
            if (pick >= 8) {
                // Transducer or range switch, like the Web "transducer"/"faixa" keys.
                if (random.getAsDouble() < 0.5) {
                    c.setTransducer(random.getAsDouble() < 0.5 ? MA_4_20 : MA_0_20);
                } else {
                    c.setPolarity(random.getAsDouble() < 0.5 ? UNIPOLAR : BIPOLAR);
                }
                assertFalse(c.polarity == BIPOLAR && c.transducer == MA_4_20);
                continue;
            }
            Field key = keys[pick];
            String text = switch (key) {
                case HEX16 -> Long.toHexString((long) (random.getAsDouble() * 65536));
                case INT16 -> Long.toString((long) (random.getAsDouble() * 65536) - 32768);
                default -> Analog.fmtNum(Math.round((random.getAsDouble() - 0.3) * 2000) / 10.0);
            };
            String[] before = texts(c, Field.values());
            c.edit(key, text);
            assertEquals(text, c.text(key));
            for (Field f : Field.values()) {
                assertTrue(c.text(f).equals(before[f.ordinal()]) || f == key || !c.text(f).isEmpty(), f + " blanked");
            }
        }
    }

    @Test
    void numberGrammar() throws Analog.Failure {
        String[][] good = {{" 7 ", "7"}, {"\t+5\u00a0", "5"}, {"-0", "0"}, {"\u3000 9 \u3000", "9"}, {"\u20078\u202f", "8"}};
        for (String[] g : good) {
            long v = Long.parseLong(g[1]);
            assertEquals(v, Analog.parseInt16(g[0]));
            assertEquals(v, Analog.parseHex16(g[0]));
            // == as the Rust test: "-0" reads -0.0, equal to 0.
            assertTrue(v == Analog.parseFiniteFloat(g[0], Field.ENG), g[0]);
        }
        for (String t : new String[] {"\uff11\uff12", "\u0663", "\u0969", "1 2", "1_0", "++1", "+-1", "--1", "1z", "", " ",
                "+", "\u200b7"}) {
            assertEquals("INT16 fora de -32768 a 32767.", assertThrows(Analog.Failure.class, () -> Analog.parseInt16(t)).status.text(), t);
            assertEquals("HEX16 fora de 0x0000 a 0xffff.", assertThrows(Analog.Failure.class, () -> Analog.parseHex16(t)).status.text(), t);
            assertEquals("Valor de ENG inv\u00e1lido.",
                assertThrows(Analog.Failure.class, () -> Analog.parseFiniteFloat(t, Field.ENG)).status.text(), t);
            assertEquals("Corrente (mA) inv\u00e1lida.",
                assertThrows(Analog.Failure.class, () -> Analog.parseFiniteFloat(t, Field.MA)).status.text(), t);
        }
        String[][] decimals = {{"1,5", "1.5"}, {"-1.5", "-1.5"}, {" +,5 ", "0.5"}, {"5.", "5"}};
        for (String[] d : decimals) {
            assertEquals(Double.parseDouble(d[1]), Analog.parseFiniteFloat(d[0], Field.ENG), d[0]);
        }
        for (String t : new String[] {"1e3", "inf", "nan", "NaN", "Infinity", "0x10", "1.2.3", "1,2,3", ".", "\uff11,5",
                "1.\u0665", "1d", "1f"}) {
            assertThrows(Analog.Failure.class, () -> Analog.parseFiniteFloat(t, Field.ENG), t);
        }
        String[][] hex = {{"0xFF", "255"}, {"ff", "255"}, {" 0X7fff ", "32767"}, {"+8000", "-32768"}};
        for (String[] h : hex) {
            assertEquals(Long.parseLong(h[1]), Analog.parseHex16(h[0]), h[0]);
        }
        for (String t : new String[] {"0x", "0x0x10", "0x+ff", "f f", "\uff46\uff46", "0x\u0661", "fg", "1_0", "0x1_0",
                "-1", "10000"}) {
            assertThrows(Analog.Failure.class, () -> Analog.parseHex16(t), t);
        }
        assertThrows(Analog.Failure.class, () -> Analog.parseInt16("32768"));
        assertThrows(Analog.Failure.class, () -> Analog.parseInt16("-32769"));
        assertThrows(Analog.Failure.class, () -> Analog.parseInt16("99999999999999999999999"));
    }
}
