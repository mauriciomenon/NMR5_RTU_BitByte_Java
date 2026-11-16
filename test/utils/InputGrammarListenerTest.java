package utils;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JTextField;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** PTNO and BitByte fields of the main window follow the shared input grammar (operacoes.NumberInput). */
public class InputGrammarListenerTest {

    private static final String NBSP = String.valueOf((char) 0x00A0);
    private static final String IDEOGRAPHIC_SPACE = String.valueOf((char) 0x3000);
    private static final String FULLWIDTH_12 = new String(new char[] {0xFF11, 0xFF12});
    private static final String ARABIC_INDIC_3 = String.valueOf((char) 0x0663);
    private static final String DEVANAGARI_3 = String.valueOf((char) 0x0969);

    private static String[] convert(boolean bitByteToPtno, String input) {
        JTextField in = new JTextField(input);
        JTextField out = new JTextField("stale");
        JLabel err = new JLabel();
        (bitByteToPtno ? MeuListener.bitByteToPtno(in, out, err) : MeuListener.ptnoToBitByte(in, out, err))
            .actionPerformed(null);
        return new String[] {out.getText(), err.getText()};
    }

    @Test
    void acceptedTexts() {
        String[][] table = {
            {" 7 ", "7"}, {"\t+5" + NBSP, "5"}, {"-0", "0"}, {IDEOGRAPHIC_SPACE + " 9 " + IDEOGRAPHIC_SPACE, "9"}};
        for (String[] row : table) {
            assertEquals(row[1], convert(false, row[0])[0], "PTNO '" + row[0] + "'");
            assertEquals("SOSTAT", convert(false, row[0])[1], "valid, no error: only the range note");
        }
        // BitByte 0 -> PTNO 10000.
        assertEquals("10000", convert(true, "-0")[0]);
        assertEquals("10004", convert(true, IDEOGRAPHIC_SPACE + "+8" + NBSP)[0]);
    }

    @Test
    void rejectedTextsKeepTheFillInMessage() {
        for (String text : new String[] {FULLWIDTH_12, ARABIC_INDIC_3, DEVANAGARI_3, "1 2", "1_0", "++1", "", " "}) {
            assertEquals("Por favor, preencha o campo PTNO com um numero valido.", convert(false, text)[1], text);
            assertEquals("", convert(false, text)[0]);
            assertEquals("Por favor, preencha o campo Bit/Byte com um numero valido.", convert(true, text)[1], text);
        }
    }
}
