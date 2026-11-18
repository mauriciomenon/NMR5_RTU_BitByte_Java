package utils;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JTextField;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Converter buttons: number ("--" when none), caption and "title: text" message, as in the Web app 0.3.0. */
public class MeuListenerTest {

    /** {number, caption, message} after pressing the button of the opcode with this input. */
    static String[] press(String opcode, String input) {
        JTextField in = new JTextField(input);
        JTextField out = new JTextField("stale");
        JLabel message = new JLabel("stale");
        JLabel caption = new JLabel("stale");
        new MeuListener(opcode, in, out, message, caption).actionPerformed(null);
        return new String[] {out.getText(), caption.getText(), message.getText().trim()};
    }

    private static final String TO_PNTNO = "btBitByte";
    private static final String TO_BITBYT = "btPTNO";

    @Test
    void bitbytToPntno() {
        assertEquals(java.util.List.of("5798", "PNTNO do BITBYT 36086", ""),
            java.util.List.of(press(TO_PNTNO, " 36086 ")));
        assertEquals(java.util.List.of("100", "PNTNO do BITBYT 100",
            "Resultado: Faixa 0-2047: mesmo numero (analogico, SOANLG)."), java.util.List.of(press(TO_PNTNO, "100")));
    }

    @Test
    void pntnoToBitbyt() {
        assertEquals(java.util.List.of("36086", "BITBYT do PNTNO 5798", ""), java.util.List.of(press(TO_BITBYT, "5798")));
        assertEquals(java.util.List.of("10005", "BITBYT do PNTNO 10",
            "Resultado: Bloco 2WAY sem timestamp (Secao 21). Se for analogico"
            + " (SOANLG): BITBYT = PNTNO."),
            java.util.List.of(press(TO_BITBYT, "10")));
        assertEquals(java.util.List.of("0", "BITBYT do PNTNO 7000", "Aviso: Faixa de pseudo ponto: BITBYT 0 nas UTRs"
            + " padrao. SEMD1, SEMD3 e SEMD4 tem pontos reais aqui."), java.util.List.of(press(TO_BITBYT, "7000")));
    }

    @Test
    void errorsShowNoNumberAndOneMessage() {
        java.util.List<String> error = java.util.List.of("--", "Resultado",
            "Erro: Entrada invalida ou fora das faixas do SDRM.");
        for (String input : new String[] {"", "   ", "oops", "12.0", "-5", "12000", "36256"}) {
            assertEquals(error, java.util.List.of(press(TO_PNTNO, input)), "BITBYT '" + input + "'");
        }
        for (String input : new String[] {"", "oops", "-5", "1", "4632", "6999", "8193"}) {
            assertEquals(error, java.util.List.of(press(TO_BITBYT, input)), "PNTNO '" + input + "'");
        }
    }

    @Test
    void clearGoesBackToTheStart() {
        for (String opcode : new String[] {"btLimparTudo", "btLimparBit", "btLimparPTNO"}) {
            JTextField in = new JTextField("123");
            JTextField out = new JTextField("456");
            JLabel message = new JLabel("x");
            JLabel caption = new JLabel("y");
            new MeuListener(opcode, in, out, message, caption).actionPerformed(null);
            assertEquals("", in.getText());
            assertEquals("--", out.getText());
            assertEquals("Resultado", caption.getText());
            assertEquals("", message.getText().trim());
        }
    }

    @Test
    void unknownOpcodeSaysSo() {
        assertEquals("Erro: Este botao ainda nao foi configurado.", press("nope", "1")[2]);
    }
}
