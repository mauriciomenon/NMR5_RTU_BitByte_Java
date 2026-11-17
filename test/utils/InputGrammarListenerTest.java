package utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The converter field follows the shared input grammar (operacoes.NumberInput). */
public class InputGrammarListenerTest {

    private static final String NBSP = String.valueOf((char) 0x00A0);
    private static final String IDEOGRAPHIC_SPACE = String.valueOf((char) 0x3000);
    private static final String FULLWIDTH_12 = new String(new char[] {0xFF11, 0xFF12});
    private static final String ARABIC_INDIC_3 = String.valueOf((char) 0x0663);
    private static final String DEVANAGARI_3 = String.valueOf((char) 0x0969);

    // BITBYT -> PNTNO is opcode btBitByte; PNTNO -> BITBYT is btPTNO (first names kept).
    private static String[] convert(boolean pntnoToBitbyt, String input) {
        return MeuListenerTest.press(pntnoToBitbyt ? "btPTNO" : "btBitByte", input);
    }

    @Test
    void acceptedTexts() {
        String[][] table = {
            {" 7 ", "7"}, {"\t+5" + NBSP, "5"}, {"-0", "0"}, {IDEOGRAPHIC_SPACE + " 9 " + IDEOGRAPHIC_SPACE, "9"}};
        for (String[] row : table) {
            assertEquals(row[1], convert(false, row[0])[0], "BITBYT '" + row[0] + "'");
            assertEquals("Resultado: Faixa 0-2047: mesmo numero (analogico, SOANLG).", convert(false, row[0])[2]);
        }
        // PNTNO 0 -> BITBYT 10000; the caption shows the input without the spaces around it.
        assertEquals("10000", convert(true, "-0")[0]);
        assertEquals("10004", convert(true, IDEOGRAPHIC_SPACE + "+8" + NBSP)[0]);
        assertEquals("BITBYT do PNTNO +8", convert(true, IDEOGRAPHIC_SPACE + "+8" + NBSP)[1]);
    }

    @Test
    void rejectedTextsGiveTheErrorMessage() {
        for (String text : new String[] {FULLWIDTH_12, ARABIC_INDIC_3, DEVANAGARI_3, "1 2", "1_0", "++1", "", " "}) {
            for (boolean direction : new boolean[] {false, true}) {
                assertEquals("Erro: Entrada invalida ou fora das faixas do SDRM.", convert(direction, text)[2], text);
                assertEquals("--", convert(direction, text)[0]);
            }
        }
    }
}
