package utils;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.event.ActionEvent;

import static org.junit.jupiter.api.Assertions.*;

public class MeuListenerTest {

    @Test
    void btPTNO_valid_setsOutput() {
        JTextField in = new JTextField("2248"); // BitByte -> PTNO = 15100
        JTextField out = new JTextField();
        JLabel err = new JLabel();
        MeuListener l = MeuListener.bitByteToPtno(in, out, err);
        l.actionPerformed((ActionEvent) null);
        assertEquals("15100", out.getText());
        assertEquals("", err.getText());
    }

    @Test
    void btPTNO_invalid_setsError() {
        JTextField in = new JTextField("oops");
        JTextField out = new JTextField("15100");
        JLabel err = new JLabel();
        MeuListener l = new MeuListener("btPTNO", in, out, err);
        l.actionPerformed((ActionEvent) null);
        assertEquals("", out.getText());
        assertTrue(err.getText().toLowerCase().contains("numero valido"));
    }

    @Test
    void btBitByte_valid_setsOutput() {
        JTextField in = new JTextField("15100"); // PTNO -> BitByte = 2248
        JTextField out = new JTextField();
        JLabel err = new JLabel();
        MeuListener l = MeuListener.ptnoToBitByte(in, out, err);
        l.actionPerformed((ActionEvent) null);
        assertEquals("2248", out.getText());
        assertEquals("", err.getText());
    }

    @Test
    void btBitByte_invalid_clearsStaleOutput() {
        JTextField in = new JTextField("oops");
        JTextField out = new JTextField("2248");
        JLabel err = new JLabel();
        MeuListener l = MeuListener.ptnoToBitByte(in, out, err);
        l.actionPerformed((ActionEvent) null);
        assertEquals("", out.getText());
        assertTrue(err.getText().contains("campo PTNO"));
    }

    @Test
    void btLimparPTNO_clearsFields() {
        JTextField in = new JTextField("123");
        JTextField out = new JTextField("456");
        JLabel err = new JLabel("x");
        MeuListener l = MeuListener.clear(in, out, err);
        l.actionPerformed((ActionEvent) null);
        assertEquals("", in.getText());
        assertEquals("", out.getText());
        assertEquals("", err.getText());
    }

    @Test
    void unknown_opcode_setsNotConfigured() {
        JTextField in = new JTextField();
        JTextField out = new JTextField("stale");
        JLabel err = new JLabel();
        MeuListener l = new MeuListener("nope", in, out, err);
        l.actionPerformed((ActionEvent) null);
        assertEquals("", out.getText());
        assertTrue(err.getText().toLowerCase().contains("nao foi configurado"));
    }

    @Test
    void legacy_clear_opcode_stillClearsFields() {
        JTextField in = new JTextField("123");
        JTextField out = new JTextField("456");
        JLabel err = new JLabel("x");
        MeuListener l = new MeuListener("btLimparBit", in, out, err);
        l.actionPerformed((ActionEvent) null);
        assertEquals("", in.getText());
        assertEquals("", out.getText());
        assertEquals("", err.getText());
    }

    private static String errorFor(boolean bitByteToPtno, String input) {
        JTextField in = new JTextField(input);
        JTextField out = new JTextField("stale");
        JLabel err = new JLabel();
        MeuListener l = bitByteToPtno
                ? MeuListener.bitByteToPtno(in, out, err)
                : MeuListener.ptnoToBitByte(in, out, err);
        l.actionPerformed((ActionEvent) null);
        assertEquals("", out.getText());
        return err.getText();
    }

    @Test
    void emptyField_keepsFillInMessage() {
        assertEquals("Por favor, preencha o campo Bit/Byte com um numero valido.", errorFor(true, ""));
        assertEquals("Por favor, preencha o campo PTNO com um numero valido.", errorFor(false, "   "));
        assertEquals("Por favor, preencha o campo PTNO com um numero valido.", errorFor(false, "12.0"));
    }

    @Test
    void validNumberOutsideRanges_setsOutOfRangeMessage() {
        String expected = "Valor fora das faixas conhecidas ou endereco invalido.";
        assertEquals(expected, errorFor(false, "12000"));
        assertEquals(expected, errorFor(false, " 36070 "));
        assertEquals(expected, errorFor(true, "6999"));
        assertEquals(expected, errorFor(true, "-5"));
    }

    @Test
    void validNumberInInvalidSlot_setsOutOfRangeMessage() {
        String expected = "Valor fora das faixas conhecidas ou endereco invalido.";
        assertEquals(expected, errorFor(true, "1"));
        assertEquals(expected, errorFor(true, "4632"));
    }

    @Test
    void pseudoRange_keepsLegacyZeroWithANote() {
        JTextField in = new JTextField("7000");
        JTextField out = new JTextField();
        JLabel err = new JLabel();
        MeuListener.bitByteToPtno(in, out, err).actionPerformed((ActionEvent) null);
        assertEquals("0", out.getText());
        assertEquals("PseudoPoint retorna PTNO 0", err.getText());
    }

    // Same notes as the C++ app; the output field keeps only the number (copyable).
    @Test
    void validResultsInNotedRangesShowTheNote() {
        JTextField in = new JTextField("10");
        JTextField out = new JTextField();
        JLabel err = new JLabel();
        MeuListener.bitByteToPtno(in, out, err).actionPerformed((ActionEvent) null);
        assertEquals("10005", out.getText());
        assertEquals("2WAY sem timestamp", err.getText());
        in.setText("100");
        MeuListener.ptnoToBitByte(in, out, err).actionPerformed((ActionEvent) null);
        assertEquals("100", out.getText());
        assertEquals("SOSTAT", err.getText());
        in.setText("15100");
        MeuListener.ptnoToBitByte(in, out, err).actionPerformed((ActionEvent) null);
        assertEquals("2248", out.getText());
        assertEquals("", err.getText(), "no note outside the noted ranges");
    }
}
