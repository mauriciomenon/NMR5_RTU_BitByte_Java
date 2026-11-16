package utils;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JLabel;
import javax.swing.JTextField;
import operacoes.Calculos;
import operacoes.NumberInput;

public class MeuListener implements ActionListener {

    private static final String OPCODE_BITBYTE_TO_PTNO = "btPTNO";
    private static final String OPCODE_PTNO_TO_BITBYTE = "btBitByte";
    private static final String OPCODE_CLEAR_BIT = "btLimparBit";
    private static final String OPCODE_CLEAR_PTNO = "btLimparPTNO";
    private static final String OPCODE_CLEAR_ALL = "btLimparTudo";
    static final String OUT_OF_RANGE_MESSAGE = "Valor fora das faixas conhecidas ou endereco invalido.";

    private final Operation operation;
    private final JTextField inputField;
    private final JTextField outputField;
    private final JLabel errorLabel;

    public MeuListener(String opcode, JTextField inputField, JTextField outputField, JLabel errorLabel) {
        this.operation = Operation.fromOpcode(opcode);
        this.inputField = inputField;
        this.outputField = outputField;
        this.errorLabel = errorLabel;
    }

    public static MeuListener bitByteToPtno(JTextField inputField, JTextField outputField, JLabel errorLabel) {
        return new MeuListener(OPCODE_BITBYTE_TO_PTNO, inputField, outputField, errorLabel);
    }

    public static MeuListener ptnoToBitByte(JTextField inputField, JTextField outputField, JLabel errorLabel) {
        return new MeuListener(OPCODE_PTNO_TO_BITBYTE, inputField, outputField, errorLabel);
    }

    public static MeuListener clear(JTextField inputField, JTextField outputField, JLabel errorLabel) {
        return new MeuListener(OPCODE_CLEAR_ALL, inputField, outputField, errorLabel);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        errorLabel.setText("");

        switch (operation) {
            case CLEAR:
                clearFields();
                break;
            case BITBYTE_TO_PTNO:
                if (convert(Calculos.calcula_2(inputField.getText()),
                        "Por favor, preencha o campo Bit/Byte com um numero valido.")) {
                    errorLabel.setText(Calculos.bitByteNote(NumberInput.parseInteger(inputField.getText())));
                }
                break;
            case PTNO_TO_BITBYTE:
                if (convert(Calculos.calcula_1(inputField.getText()),
                        "Por favor, preencha o campo PTNO com um numero valido.")) {
                    errorLabel.setText(Calculos.ptnoNote(NumberInput.parseInteger(inputField.getText())));
                }
                break;
            default:
                outputField.setText("");
                errorLabel.setText("Este botao ainda nao foi configurado.");
                break;
        }
    }

    private void clearFields() {
        inputField.setText("");
        outputField.setText("");
    }

    // True when the result is valid; the status line then shows the range note (SOSTAT, 2WAY, PseudoPoint).
    private boolean convert(int result, String invalidInputMessage) {
        if (result >= 0) {
            outputField.setText(String.valueOf(result));
            return true;
        }
        outputField.setText("");
        errorLabel.setText(isInteger(inputField.getText()) ? OUT_OF_RANGE_MESSAGE : invalidInputMessage);
        return false;
    }

    // Calculos returns -1 for both cases, so the listener tells them apart with the same parse rule.
    private static boolean isInteger(String text) {
        return NumberInput.parseInteger(text) != null;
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
