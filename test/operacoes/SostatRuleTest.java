package operacoes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Digital converter against the SDRM Section 21 rule: the vectors shared by the five NMR5 apps (AUDITORIA_SOSTAT
 * 6.2 and 6.3) and the proof that no answer that was already a number changed in 7.6.0.
 */
public class SostatRuleTest {

    private static final int ERROR = -1;

    @ParameterizedTest(name = "BITBYT {0} -> PNTNO {1}")
    @CsvSource({
        "10000, 0", "10001, 2", "10590, 1180", "11023, 2046",
        "15000, 2048", "15134, 2316", "16023, 4094",
        "20000, 4096", "20007, 4103", "20008, 4112", "20064, 4224", "20255, 4599",
        "25000, 4608", "25007, 4615", "25008, 4624", "25063, 4727", "25064, 4736", "25133, 4869", "25143, 4887",
        "25255, 5111",
        "33000, 5120", "33008, 5136", "33255, 5623",
        "36000, 5632", "36023, 5671", "36063, 5751", "36064, 5760", "36086, 5798", "36087, 5799", "36088, 5808",
        "36094, 5814", "36095, 5815", "36255, 6135",
        "0, 0", "1, 1", "156, 156", "2047, 2047"
    })
    void ptnoToBitByteVectors(String ptno, int bitByte) {
        assertEquals(bitByte, Calculos.calcula_1(ptno));
    }

    @ParameterizedTest(name = "BITBYT [{0}] -> erro")
    @ValueSource(strings = {"11024", "16024", "20256", "25256", "33256", "36256", "2048", "9999", "40000", "66817",
        "-1", "abc", ""})
    void ptnoToBitByteErrors(String ptno) {
        assertEquals(ERROR, Calculos.calcula_1(ptno));
    }

    @ParameterizedTest(name = "PNTNO {0} -> BITBYT {1}")
    @CsvSource({
        "0, 10000", "2, 10001", "1180, 10590", "2046, 11023",
        "2048, 15000", "2316, 15134", "4094, 16023",
        "4096, 20000", "4103, 20007", "4112, 20008", "4599, 20255",
        "4608, 25000", "4615, 25007", "4624, 25008", "4727, 25063", "4736, 25064", "4869, 25133", "4887, 25143",
        "5111, 25255",
        "5120, 33000", "5127, 33007", "5136, 33008", "5623, 33255",
        "5632, 36000", "5671, 36023", "5751, 36063", "5760, 36064", "5798, 36086", "5799, 36087", "5808, 36088",
        "5814, 36094", "5815, 36095", "6135, 36255",
        "7000, 0", "7934, 0", "8192, 0"
    })
    void bitByteToPtnoVectors(String bitByte, int ptno) {
        assertEquals(ptno, Calculos.calcula_2(bitByte));
    }

    @ParameterizedTest(name = "PNTNO [{0}] -> erro")
    @ValueSource(strings = {"1", "2047", "2049", "4095", "4104", "4600", "4616", "4728", "5112", "5128", "5752",
        "5816", "6136", "6144", "6999", "8193", "-1", "abc", ""})
    void bitByteToPtnoErrors(String bitByte) {
        assertEquals(ERROR, Calculos.calcula_2(bitByte));
    }

    @Test
    void everyAddressOfTheSixBlocksRoundTrips() {
        int[][] blocks = {{10000, 11023}, {15000, 16023}, {20000, 20255}, {25000, 25255}, {33000, 33255},
            {36000, 36255}};
        java.util.Set<Integer> points = new java.util.HashSet<>();
        for (int[] block : blocks) {
            for (int ptno = block[0]; ptno <= block[1]; ptno++) {
                int bitByte = Calculos.calcula_1(Integer.toString(ptno));
                points.add(bitByte);
                assertEquals(ptno, Calculos.calcula_2(Integer.toString(bitByte)), "BITBYT " + ptno);
            }
        }
        assertEquals(3072, points.size(), "3072 addresses, no PNTNO twice");
    }

    // Non-regression: every input that gave a number under the 7.5.0 rule gives the same number; only "error"
    // answers changed, 888 in each direction (the rest of the four 2-bit blocks).
    @Test
    void noAnswerThatWasANumberChanged() {
        int newPtno = 0;
        int newBitByte = 0;
        for (int value = -5; value <= 70000; value++) {
            String text = Integer.toString(value);
            int now1 = Calculos.calcula_1(text);
            int now2 = Calculos.calcula_2(text);
            if (old1(value) != ERROR) {
                assertEquals(old1(value), now1, "PTNO " + value);
            } else if (now1 != ERROR) {
                newPtno++;
            }
            if (old2(value) != ERROR) {
                assertEquals(old2(value), now2, "BitByte " + value);
            } else if (now2 != ERROR) {
                newBitByte++;
            }
        }
        assertEquals(888, newPtno);
        assertEquals(888, newBitByte);
    }

    private static final String ERRO = "Erro|Entrada invalida ou fora das faixas do SDRM.";
    private static final String ANALOG = "Resultado|Faixa 0-2047: mesmo numero (analogico, SOANLG).";
    private static final String TWO_WAY = "Resultado|Bloco 2WAY sem timestamp (Secao 21). Se for analogico (SOANLG):"
        + " BITBYT = PNTNO.";
    private static final String PSEUDO = "Aviso|Faixa de pseudo ponto: BITBYT 0 nas UTRs padrao. SEMD1, SEMD3 e SEMD4"
        + " tem pontos reais aqui.";
    private static final String PLAIN = "Resultado|";

    private static String text(Calculos.Message message) {
        return message.title() + "|" + message.text();
    }

    // TEXTOS_sostat section 3: title and text of each case, both directions.
    @Test
    void messagesOfTheVectors() {
        for (String x : new String[] {"0", "1", "156", "2047"}) {
            assertEquals(ANALOG, text(Calculos.message1(x)), "BITBYT " + x);
        }
        for (String x : new String[] {"10000", "15134", "20000", "25133", "33255", "36086", "36255"}) {
            assertEquals(PLAIN, text(Calculos.message1(x)), "BITBYT " + x);
        }
        for (String x : new String[] {"11024", "16024", "20256", "25256", "33256", "36256", "2048", "9999", "40000",
                "66817", "-1", "abc", "", "1.5"}) {
            assertEquals(ERRO, text(Calculos.message1(x)), "BITBYT " + x);
        }
        for (String n : new String[] {"0", "2", "1180", "2046"}) {
            assertEquals(TWO_WAY, text(Calculos.message2(n)), "PNTNO " + n);
        }
        for (String n : new String[] {"7000", "7934", "8192"}) {
            assertEquals(PSEUDO, text(Calculos.message2(n)), "PNTNO " + n);
        }
        for (String n : new String[] {"2048", "2316", "4096", "4869", "5798", "6135"}) {
            assertEquals(PLAIN, text(Calculos.message2(n)), "PNTNO " + n);
        }
        for (String n : new String[] {"1", "2047", "4104", "5816", "6136", "6144", "6999", "8193", "-1", "abc", ""}) {
            assertEquals(ERRO, text(Calculos.message2(n)), "PNTNO " + n);
        }
    }

    // Sweeping -5..9000 in both directions shows only the five title+text pairs of section 3, and "Erro" exactly
    // when there is no number.
    @Test
    void onlyFiveMessagesExist() {
        java.util.Set<String> seen = new java.util.TreeSet<>();
        for (int value = -5; value <= 9000; value++) {
            String x = Integer.toString(value);
            seen.add(text(Calculos.message1(x)));
            seen.add(text(Calculos.message2(x)));
            assertEquals(Calculos.calcula_1(x) < 0, text(Calculos.message1(x)).equals(ERRO), "BITBYT " + x);
            assertEquals(Calculos.calcula_2(x) < 0, text(Calculos.message2(x)).equals(ERRO), "PNTNO " + x);
        }
        assertEquals(new java.util.TreeSet<>(java.util.List.of(ERRO, ANALOG, TWO_WAY, PSEUDO, PLAIN)), seen);
    }

    // PTNO -> BitByte as released in 7.5.0.
    private static int old1(int x) {
        if (x < 0) {
            return ERROR;
        }
        if (x <= 2047) {
            return x;
        }
        if (x >= 10000 && x <= 11023) {
            return (x - 10000) * 2;
        }
        if (x >= 15000 && x <= 16023) {
            return (x - 15000) * 2 + 2048;
        }
        if (x >= 25000 && x <= 25063) {
            return oldBlock(x - 25000) + 4608;
        }
        if (x >= 36000 && x <= 36063) {
            return oldBlock(x - 36000) + 5632;
        }
        return x >= 36088 && x <= 36095 ? oldBlock(x - 36064) + 5760 : ERROR;
    }

    private static int oldBlock(int d) {
        return (d / 8) * 16 + d % 8;
    }

    // BitByte -> PTNO as released in 7.5.0.
    private static int old2(int n) {
        if (n < 0) {
            return ERROR;
        }
        if (n <= 2047) {
            return n % 2 != 0 ? ERROR : n / 2 + 10000;
        }
        if (n <= 4095) {
            return n % 2 != 0 ? ERROR : (n + 27952) / 2;
        }
        if (n >= 4608 && n <= 4727) {
            return (n - 4608) % 16 > 7 ? ERROR : n + 20392 - 8 * ((n - 4608) / 16);
        }
        if (n >= 5632 && n <= 5751) {
            return (n - 5632) % 16 > 7 ? ERROR : n + 30368 - 8 * ((n - 5632) / 16);
        }
        if (n >= 5808 && n <= 5815) {
            return 36088 + (n - 5808);
        }
        return n >= 7000 && n <= 8192 ? 0 : ERROR;
    }
}
