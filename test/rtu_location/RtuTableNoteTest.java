package rtu_location;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import java.awt.Component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The RTU table shows the protocol note for the IEC 104 units below the table. */
public class RtuTableNoteTest {

    @Test
    void noteNamesTheFullProtocols() {
        assertTrue(TableData.RTU_TABLE_NOTE.contains("UTR506 e UTR506-1"));
        assertTrue(TableData.RTU_TABLE_NOTE.contains("IEC 60870-5-104"));
        assertEquals("Obs.: UTR506 e UTR506-1 utilizam o protocolo IEC 60870-5-104 (TCP); os valores de Link mantidos"
            + " sao os do enlace anterior.", TableData.RTU_TABLE_NOTE);
    }

    @Test
    void panelShowsTheNote() {
        JLabel note = null;
        for (Component component : new TableRTU().getComponents()) {
            if ("rtuTableNote".equals(component.getName())) {
                note = (JLabel) component;
            }
        }
        assertNotNull(note, "note label missing below the RTU table");
        assertTrue(note.getText().contains(TableData.RTU_TABLE_NOTE));
    }
}
