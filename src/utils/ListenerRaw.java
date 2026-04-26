package utils;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JTextField;
import operacoes.Calculos;

/**
 *
 * @author menon
 */
public class ListenerRaw implements ActionListener {

	private final String opcode;
	private final JTextField inputField;
	private final JTextField outputField;

	/**
	 *
	 * @param opcode
	 * @param inputField
	 * @param outputField
	 */
	public ListenerRaw(String opcode, JTextField inputField, JTextField outputField) {
		this.opcode = opcode;
		this.inputField = inputField;
		this.outputField = outputField;
	}

	@Override
	public void actionPerformed(ActionEvent e) {

		int result;

		switch (opcode) {

			case "btRaw":
				result = Calculos.calcula_raw(inputField.getText());
				outputField.setText("" + result);
				break;
		}
	}
}
