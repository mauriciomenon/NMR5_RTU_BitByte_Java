package rtu_location;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import java.awt.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** RTU table rows (66 with SEMD1/SEMD3) and the channel/protocol table from the NMR5 database of 2026-07-14. */
public class RtuChannelTableTest {

    private static Object[] row(Object[][] data, String utr) {
        for (Object[] row : data) {
            if (utr.equals(row[0])) {
                return row;
            }
        }
        throw new AssertionError(utr + " not in the table");
    }

    @Test
    void rtuTableHas66RowsEndingWithTheSubstations() {
        assertEquals(66, TableData.RTU_DATA.length);
        assertArrayEquals(new Object[] {"SEMD1", "-", "102", "68", "-", "-", "-", "-"}, TableData.RTU_DATA[64]);
        assertArrayEquals(new Object[] {"SEMD3", "-", "105", "72", "-", "-", "-", "-"}, TableData.RTU_DATA[65]);
    }

    @Test
    void channelTableHas66RowsInRtuTableOrder() {
        assertEquals(66, TableData.RTU_CHANNEL_DATA.length);
        for (int i = 0; i < TableData.RTU_DATA.length; i++) {
            assertEquals(TableData.RTU_DATA[i][0], TableData.RTU_CHANNEL_DATA[i][0]);
            // Logic is RTUNUM in both tables.
            assertEquals(TableData.RTU_DATA[i][2], TableData.RTU_CHANNEL_DATA[i][1]);
        }
        assertArrayEquals(new String[] {"UTR", "Logic", "Canal", "Canal alternativo", "Endereco no canal", "Protocolo",
            "Tipo do canal", "Baud", "IP", "Porta"}, TableData.RTU_CHANNEL_COLUMN_NAMES);
    }

    @Test
    void channelRowsMatchTheDatabase() {
        assertArrayEquals(new Object[] {"UTR501", "1", "1", "129", "1", "IEC 60870-5-101", "PCI", "19200", "", ""},
            row(TableData.RTU_CHANNEL_DATA, "UTR501"));
        assertArrayEquals(
            new Object[] {"UTR506", "6", "73", "201", "1", "IEC 60870-5-104", "TCP", "", "172.31.93.14", "2404"},
            row(TableData.RTU_CHANNEL_DATA, "UTR506"));
        assertEquals("172.31.93.56", row(TableData.RTU_CHANNEL_DATA, "UTR506-1")[8]);
        assertEquals("105", row(TableData.RTU_CHANNEL_DATA, "SEMD3")[1]);
        assertEquals("71", row(TableData.RTU_CHANNEL_DATA, "SEMD3")[2]);
    }

    // data/rtu_channel_rows.csv is the output of tools/gen_rtu_channel_table.py; TableData is what the app shows.
    @Test
    void embeddedRowsEqualTheGeneratedCsv() throws IOException {
        List<String> lines = Files.readAllLines(Paths.get("data/rtu_channel_rows.csv"), StandardCharsets.UTF_8);
        assertEquals("utr,logic,canal,canal_alternativo,endereco,protocolo,tipo_canal,baud,ip,porta", lines.get(0));
        assertEquals(TableData.RTU_CHANNEL_DATA.length, lines.size() - 1);
        for (int i = 0; i < TableData.RTU_CHANNEL_DATA.length; i++) {
            // -1 keeps the empty trailing cells (ip and port of serial channels).
            assertEquals(Arrays.asList(lines.get(i + 1).split(",", -1)), Arrays.asList(TableData.RTU_CHANNEL_DATA[i]));
        }
    }

    @Test
    void panelShowsTheSourceNoteBelowTheTable() {
        assertEquals("Fonte: base SCADA NMR5 de 2026-07-14 (RANGER_SORTU + RANGER_SOPCP). Tipo do canal como na base: "
            + "PCI = canal serial, TCP = canal de rede. Baud so em canal serial; IP e porta so em canal TCP.",
            TableData.RTU_CHANNEL_NOTE);
        JLabel note = null;
        for (Component component : new TableRtuChannels().getComponents()) {
            if ("rtuChannelNote".equals(component.getName())) {
                note = (JLabel) component;
            }
        }
        assertNotNull(note, "note label missing below the channel table");
        assertTrue(note.getText().contains(TableData.RTU_CHANNEL_NOTE));
    }

    // The table opens only from the menu: nothing in the generated main layout refers to it.
    @Test
    void channelTableIsOpenedOnlyFromTheMenu() throws IOException {
        String frame = new String(Files.readAllBytes(Paths.get("src/bitbyte/MyJFrame.java")), StandardCharsets.UTF_8);
        String generated = frame.substring(frame.indexOf("GEN-BEGIN:initComponents"), frame.indexOf("GEN-END:initComponents"));
        assertFalse(generated.contains("TableRtuChannels") || generated.contains("AnalogCalculatorPanel"));
        assertTrue(frame.contains("new JMenu(\"Tabelas\")") && frame.contains("new JMenuItem(\"Canais e protocolos\")"));
        assertTrue(frame.contains("new JMenu(\"Ferramentas\")"));
        String form = new String(Files.readAllBytes(Paths.get("src/bitbyte/MyJFrame.form")), StandardCharsets.UTF_8);
        assertFalse(form.contains("Canais") || form.contains("Calculadora"));
    }
}
