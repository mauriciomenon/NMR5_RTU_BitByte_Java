package utils;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JTextField;
import operacoes.Calculos;

public class ListenerRaw implements ActionListener {

    private static final String OPCODE_RAW = "btRaw";

    private final boolean enabled;
    private final JTextField inputField;
    private final JTextField outputField;

    public ListenerRaw(String opcode, JTextField inputField, JTextField outputField) {
        this.enabled = OPCODE_RAW.equals(opcode);
        this.inputField = inputField;
        this.outputField = outputField;
    }

    public static ListenerRaw raw(JTextField inputField, JTextField outputField) {
        return new ListenerRaw(OPCODE_RAW, inputField, outputField);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!enabled) {
            return;
        }

        int result = Calculos.calcula_raw(inputField.getText());
        if (result >= 0) {
            outputField.setText(String.valueOf(result));
        } else {
            outputField.setText("");
        }
    }
}
