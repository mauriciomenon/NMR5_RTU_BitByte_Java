package operacoes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Input grammar table shared by the Java, Python and C++ apps: Unicode whitespace around the number is dropped,
 * then optional sign and ASCII digits only. Escapes keep this file ASCII: FF11 FF12 fullwidth "12", 0663
 * Arabic-Indic 3, 0969 Devanagari 3, 00A0/2007/202F no-break spaces, 3000 ideographic space.
 */
public class NumberInputTest {

    private static final String[][] ACCEPTED = {
        {" 7 ", "7"},
        {"\t+5\u00a0", "5"},
        {"-0", "0"},
        {"\u3000 9 \u3000", "9"},
        {"\u20079\u202f", "9"},
        {"0012", "12"},
    };

    @Test
    void acceptedTable() {
        for (String[] row : ACCEPTED) {
            Integer expected = Integer.valueOf(row[1]);
            assertEquals(expected, NumberInput.parseInteger(row[0]), "integer '" + row[0] + "'");
            assertEquals(expected.doubleValue(), NumberInput.parseDecimal(row[0]), 0.0, "decimal '" + row[0] + "'");
            assertEquals(Integer.valueOf(row[1], 16), NumberInput.parseHex(row[0]), "hex '" + row[0] + "'");
            // PTNO and BitByte fields: 0..2047 is the SOSTAT identity range.
            assertEquals(expected.intValue(), Calculos.calcula_1(row[0]), "PTNO field '" + row[0] + "'");
            assertEquals(expected.intValue(), Calculos.calcula_raw(row[0]), "raw field '" + row[0] + "'");
            assertEquals(String.format("0x%04x", expected),
                AnalogCalculator.calculate("4", "20", "0", "10", row[0], AnalogCalculator.Mode.RAW_INT16).rawHex16);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "\uff11\uff12", "\u0663", "\u0969", "1 2", "1_0", "++1", "", " ", "\u3000", "+-1", "--1", "1+", "+", "-",
        "1\u00a02", "\u0661\u0662", "12xyz"})
    void rejectedTable(String text) {
        assertNull(NumberInput.parseInteger(text));
        assertNull(NumberInput.parseDecimal(text));
        assertNull(NumberInput.parseHex(text));
        assertEquals(-1, Calculos.calcula_1(text));
        assertEquals(-1, Calculos.calcula_2(text));
        for (AnalogCalculator.Mode mode : AnalogCalculator.Mode.values()) {
            assertThrows(IllegalArgumentException.class,
                () -> AnalogCalculator.calculate("4", "20", "0", "10", text, mode), mode.name());
        }
        assertThrows(IllegalArgumentException.class,
            () -> AnalogCalculator.calculate(text, "20", "0", "10", "5", AnalogCalculator.Mode.MEASURED));
    }

    @Test
    void decimalSeparatorIsDotOrCommaOnce() {
        assertEquals(4.5, NumberInput.parseDecimal(" 4,5\t"));
        assertEquals(-4.5, NumberInput.parseDecimal("-4.5"));
        assertEquals(0.5, NumberInput.parseDecimal(".5"));
        assertEquals(5.0, NumberInput.parseDecimal("5,"));
        for (String text : new String[] {"1.234,5", "1,2,3", "1..2", ".", ",", "1e3", "inf", "nan", "1E3", "1e-3", "+inf", "NaN", "Infinity", "0x10", "1.5f", "1d"}) {
            assertNull(NumberInput.parseDecimal(text), text);
        }
        // Integer fields take no separator.
        assertNull(NumberInput.parseInteger("12.0"));
        assertNull(NumberInput.parseInteger("12,0"));
    }

    @Test
    void hexTakesAsciiHexDigitsAndOptionalPrefix() {
        assertEquals(0xFFFF, NumberInput.parseHex(" 0XFFFF "));
        assertEquals(0x4ccc, NumberInput.parseHex("4ccc"));
        assertEquals(-1, NumberInput.parseHex("-0x1"));
        assertEquals(255, NumberInput.parseHex("+0xff"));
        assertEquals(255, NumberInput.parseHex("+FF"));
        for (String text : new String[] {"0x", "0x-1", "zz", "\uff21", "4c cc", "0x0x1", "0x0x10", "0x+ff", "ffffffffff"}) {
            assertNull(NumberInput.parseHex(text), text);
        }
    }

    @Test
    void integerOutsideIntIsRejected() {
        assertEquals(Integer.MAX_VALUE, NumberInput.parseInteger("2147483647"));
        assertNull(NumberInput.parseInteger("2147483648"));
        assertNull(NumberInput.parseInteger(null));
    }
}
