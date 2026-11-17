package utils;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JLabel;
import javax.swing.JTextField;
import operacoes.Calculos;
import operacoes.NumberInput;

/**
 * Buttons of the digital converter. The opcodes keep the first names: btBitByte = BITBYT -> PNTNO (calcula_1),
 * btPTNO = PNTNO -> BITBYT (calcula_2). Writes the result ("--" when there is none), its caption and the message
 * ("title: text", or nothing).
 */
public class MeuListener implements ActionListener {

    private static final String OPCODE_BITBYTE_TO_PTNO = "btPTNO";
    private static final String OPCODE_PTNO_TO_BITBYTE = "btBitByte";
    private static final String OPCODE_CLEAR_BIT = "btLimparBit";
    private static final String OPCODE_CLEAR_PTNO = "btLimparPTNO";
    private static final String OPCODE_CLEAR_ALL = "btLimparTudo";
    static final String IDLE_CAPTION = "Resultado";
    static final String NO_RESULT = "--";

    private final Operation operation;
    private final JTextField inputField;
    private final JTextField outputField;
    private final JLabel messageLabel;
    private final JLabel captionLabel;

    public MeuListener(String opcode, JTextField inputField, JTextField outputField, JLabel messageLabel,
            JLabel captionLabel) {
        this.operation = Operation.fromOpcode(opcode);
        this.inputField = inputField;
        this.outputField = outputField;
        this.messageLabel = messageLabel;
        this.captionLabel = captionLabel;
    }

    /** PNTNO -> BITBYT. */
    public static MeuListener bitByteToPtno(JTextField in, JTextField out, JLabel message, JLabel caption) {
        return new MeuListener(OPCODE_BITBYTE_TO_PTNO, in, out, message, caption);
    }

    /** BITBYT -> PNTNO. */
    public static MeuListener ptnoToBitByte(JTextField in, JTextField out, JLabel message, JLabel caption) {
        return new MeuListener(OPCODE_PTNO_TO_BITBYTE, in, out, message, caption);
    }

    public static MeuListener clear(JTextField in, JTextField out, JLabel message, JLabel caption) {
        return new MeuListener(OPCODE_CLEAR_ALL, in, out, message, caption);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String text = inputField.getText();
        switch (operation) {
            case CLEAR:
                inputField.setText("");
                show(-1, "", null);
                break;
            case BITBYTE_TO_PTNO:
                show(Calculos.calcula_2(text), "BITBYT do PNTNO " + NumberInput.strip(text), Calculos.message2(text));
                break;
            case PTNO_TO_BITBYTE:
                show(Calculos.calcula_1(text), "PNTNO do BITBYT " + NumberInput.strip(text), Calculos.message1(text));
                break;
            default:
                show(-1, "", new Calculos.Message("Erro", "Este botao ainda nao foi configurado."));
                break;
        }
    }

    private void show(int result, String caption, Calculos.Message message) {
        outputField.setText(result >= 0 ? String.valueOf(result) : NO_RESULT);
        captionLabel.setText(result >= 0 ? caption : IDLE_CAPTION);
        messageLabel.setText(message == null || message.text().isEmpty() ? " " : message.title() + ": " + message.text());
    }

    private enum Operation {
        CLEAR,
        BITBYTE_TO_PTNO,
        PTNO_TO_BITBYTE,
        UNKNOWN;

        private static Operation fromOpcode(String opcode) {
            if (OPCODE_CLEAR_BIT.equals(opcode)
                    || OPCODE_CLEAR_PTNO.equals(opcode)
                    || OPCODE_CLEAR_ALL.equals(opcode)) {
                return CLEAR;
            }
            if (OPCODE_BITBYTE_TO_PTNO.equals(opcode)) {
                return BITBYTE_TO_PTNO;
            }
            if (OPCODE_PTNO_TO_BITBYTE.equals(opcode)) {
                return PTNO_TO_BITBYTE;
            }
            return UNKNOWN;
        }
    }
}
