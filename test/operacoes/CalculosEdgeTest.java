package operacoes;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class CalculosEdgeTest {

    @ParameterizedTest
    @DisplayName("calcula_1: SOSTAT identity range [0,2047]")
    @ValueSource(strings = {"0", "1", "2047"})
    void testCalcula1_SostatIdentity(String input) {
        int n = Integer.parseInt(input);
        assertEquals(n, Calculos.calcula_1(input));
    }

    @ParameterizedTest
    @DisplayName("calcula_1: invalid PTNO ranges return -1")
    @ValueSource(strings = {"-1", "2050", "12000", "20256", "36256", "999999"})
    void testCalcula1_InvalidRanges(String input) {
        assertEquals(-1, Calculos.calcula_1(input));
    }

    @Test
    @DisplayName("calcula_1: former partial latch range [36088,36095] follows the block rule")
    void testCalcula1_PartialLatch() {
        assertEquals(5808, Calculos.calcula_1("36088"));
        assertEquals(5815, Calculos.calcula_1("36095"));
    }

    @ParameterizedTest
    @DisplayName("valid conversion ranges round trip through BitByte")
    @CsvSource({
        "10000, 0",
        "11023, 2046",
        "15000, 2048",
        "16023, 4094",
        "25000, 4608",
        "25007, 4615",
        "25008, 4624",
        "25063, 4727",
        "36000, 5632",
        "36007, 5639",
        "36008, 5648",
        "36063, 5751",
        "36088, 5808",
        "36095, 5815"
    })
    void testRoundTripValidRanges(int ptno, int bitByte) {
        assertEquals(bitByte, Calculos.calcula_1(Integer.toString(ptno)));
        assertEquals(ptno, Calculos.calcula_2(Integer.toString(bitByte)));
    }

    @Test
    @DisplayName("calcula_2: 2W no timestamp lower bound")
    void testCalcula2_2W_NoTS_LB() {
        assertEquals(10000, Calculos.calcula_2("0"));
        assertEquals(-1, Calculos.calcula_2("1"));
        assertEquals(11023, Calculos.calcula_2("2046"));
        assertEquals(-1, Calculos.calcula_2("2047"));
    }

    @Test
    @DisplayName("calcula_2: 4W with TS valid and invalid inner slots")
    void testCalcula2_4W_TS_ValidInvalid() {
        assertEquals(25000, Calculos.calcula_2("4608"));
        assertEquals(25063, Calculos.calcula_2("4727"));
        assertEquals(-1, Calculos.calcula_2("4616"));
        assertEquals(25064, Calculos.calcula_2("4736"));
    }

    @Test
    @DisplayName("calcula_2: latch with TS valid ranges and gaps")
    void testCalcula2_Latch_TS_Ranges() {
        assertEquals(36000, Calculos.calcula_2("5632"));
        assertEquals(36063, Calculos.calcula_2("5751"));
        assertEquals(36064, Calculos.calcula_2("5760"));
        assertEquals(36088, Calculos.calcula_2("5808"));
        assertEquals(36095, Calculos.calcula_2("5815"));
        assertEquals(-1, Calculos.calcula_2("5816"));
        assertEquals(36088, Calculos.calcula_2(Integer.toString(Calculos.calcula_1("36088"))));
    }

    @Test
    @DisplayName("calcula_2: negative input and too-large return -1")
    void testCalcula2_OutOfRangeAndNegative() {
        assertEquals(-1, Calculos.calcula_2("-5"));
        assertEquals(-1, Calculos.calcula_2("900000"));
    }

    @ParameterizedTest
    @DisplayName("calcula_2: pseudo range keeps legacy zero result")
    @ValueSource(strings = {"7000", "8192"})
    void testCalcula2_PseudoRange(String input) {
        assertEquals(0, Calculos.calcula_2(input));
    }

    @Test
    @DisplayName("calcula_raw: valid and invalid")
    void testCalculaRaw() {
        assertEquals(123, Calculos.calcula_raw("123"));
        assertEquals(-1, Calculos.calcula_raw("abc"));
    }

    @Test
    @DisplayName("numeric inputs: trim spaces and reject null")
    void testTrimmedAndNullInputs() {
        assertAll(
                () -> assertEquals(2248, Calculos.calcula_1(" 15100 ")),
                () -> assertEquals(15100, Calculos.calcula_2("\t2248\n")),
                () -> assertEquals(123, Calculos.calcula_raw(" 123 ")),
                () -> assertEquals(-1, Calculos.calcula_1(null)),
                () -> assertEquals(-1, Calculos.calcula_2(null)),
                () -> assertEquals(-1, Calculos.calcula_raw(null))
        );
    }

    @ParameterizedTest
    @DisplayName("calcula_1: values just outside each PTNO range return -1")
    @ValueSource(strings = {"2048", "9999", "11024", "14999", "16024", "19999", "20256", "24999", "25256", "33256", "35999", "36256"})
    void testCalcula1_RangeEdgesOutside(String input) {
        assertEquals(-1, Calculos.calcula_1(input));
    }

    @Test
    @DisplayName("calcula_1: the former latch hole [36064,36087] follows the block rule (5760-5799)")
    void testCalcula1_FormerLatchHole() {
        for (int ptno = 36064; ptno <= 36087; ptno++) {
            int d = ptno - 36000;
            assertEquals(d / 8 * 16 + d % 8 + 5632, Calculos.calcula_1(Integer.toString(ptno)), "PTNO " + ptno);
        }
    }

    @ParameterizedTest
    @DisplayName("calcula_2: values just outside each BitByte range return -1")
    @ValueSource(strings = {"4095", "4600", "4607", "4728", "5631", "5752", "5807", "6136", "6999", "8193"})
    void testCalcula2_RangeEdgesOutside(String input) {
        assertEquals(-1, Calculos.calcula_2(input));
    }

    @Test
    @DisplayName("calcula_2: in [4096,6143] only the first 8 of every 16 points have an address")
    void testCalcula2_TwoBitHalves() {
        for (int bitByte = 4096; bitByte <= 6143; bitByte++) {
            boolean used = (bitByte - 4096) % 16 <= 7;
            assertEquals(used, Calculos.calcula_2(Integer.toString(bitByte)) > 0, "BitByte " + bitByte);
        }
    }

    @Test
    @DisplayName("block interior: slot 7 is valid, slot 8 is not")
    void testBlockInteriorSlots() {
        assertAll(
                () -> assertEquals(25015, Calculos.calcula_2("4631")),
                () -> assertEquals(4631, Calculos.calcula_1("25015")),
                () -> assertEquals(-1, Calculos.calcula_2("4632")),
                () -> assertEquals(36015, Calculos.calcula_2("5655")),
                () -> assertEquals(5655, Calculos.calcula_1("36015")),
                () -> assertEquals(-1, Calculos.calcula_2("5656"))
        );
    }

    @ParameterizedTest
    @DisplayName("input parsing: anything that is not an int returns -1")
    @ValueSource(strings = {"", "   ", "2147483648", "1e3", "12.0"})
    void testNonIntegerInputs(String input) {
        assertAll(
                () -> assertEquals(-1, Calculos.calcula_1(input)),
                () -> assertEquals(-1, Calculos.calcula_2(input)),
                () -> assertEquals(-1, Calculos.calcula_raw(input))
        );
    }

    @Test
    @DisplayName("input parsing: explicit plus sign is accepted")
    void testPlusSignInput() {
        assertAll(
                () -> assertEquals(100, Calculos.calcula_1("+100")),
                () -> assertEquals(10050, Calculos.calcula_2("+100")),
                () -> assertEquals(100, Calculos.calcula_raw("+100"))
        );
    }
}
