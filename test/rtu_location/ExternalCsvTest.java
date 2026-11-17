package rtu_location;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** CSV files that replace the embedded rows (same names, headers and parsing as the C++ app). */
public class ExternalCsvTest {

    @TempDir
    Path dir;

    private Path write(String name, String text) throws IOException {
        return Files.write(dir.resolve(name), text.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void splitFollowsTheCppRules() {
        assertEquals(List.of("a", "b, c", "d \"e\"", ""), TableData.splitCsvLine(" a ,\"b, c\",\"d \"\"e\"\"\","));
    }

    @Test
    void validFileGivesItsRows() throws IOException {
        Path file = write("rtu_rows.csv", (char) 0xFEFF + "utr,som,logic,link,localizacao,unidade,cota,eixo\r\n"
            + "UTR999,Z99R01,99,98,Casa de Forca,U99,108,C-D\r\n\r\n");
        Object[][] rows = TableData.readCsv(file, TableData.RTU_CSV_HEADER);
        assertEquals(1, rows.length);
        assertArrayEquals(new Object[] {"UTR999", "Z99R01", "99", "98", "Casa de Forca", "U99", "108", "C-D"}, rows[0]);
    }

    @Test
    void wrongHeaderShortLineOrNoRowsIsInvalid() throws IOException {
        assertNull(TableData.readCsv(write("a.csv", "utr,som\nUTR1,A\n"), TableData.RTU_CSV_HEADER));
        assertNull(TableData.readCsv(write("b.csv", "cor,pb,par,fio,anilha,corAnilha\nAzul,Preto,1\n"),
            TableData.CABLE_CSV_HEADER));
        assertNull(TableData.readCsv(write("c.csv", "cor,pb,par,fio,anilha,corAnilha\n"), TableData.CABLE_CSV_HEADER));
        assertNull(TableData.readCsv(dir.resolve("missing.csv"), TableData.CABLE_CSV_HEADER));
    }

    private static final String CABLE_HEADER = "cor,pb,par,fio,anilha,corAnilha\n";
    private static final String PATTERN = "Azul,Preto,1,11,I,Rosa\nVermelho,Branco,1,12,I,Rosa\nCinza,Preto,2,13,I,Rosa\n"
        + "Amarelo,Branco,2,14,I,Rosa\nVerde,Preto,3,15,I,Rosa\nMarrom,Branco,3,16,I,Rosa\nPreto,Preto,4,17,I,Rosa\n"
        + "Branco,Branco,4,18,I,Rosa\nCiano,-,-,19,I,Rosa\n";

    // External audit 2026-11-17, item 6: a cable file with only a group line was accepted, then search and opening
    // the group failed (the 9 conductor colors come from the first 9 rows). Item 14: a group whose ranges do not
    // span 4 pairs and 9 wires (17-18, 51-52) opened into rows outside them. Both files now keep the embedded rows.
    @Test
    void cableFileWithoutThePatternOrWithBadGroupRangesKeepsTheEmbeddedRows() throws IOException {
        String[] bad = {
            CABLE_HEADER + "9 condutores,9 condutores,17-20,51-59,I,Laranja\n",
            CABLE_HEADER + PATTERN + "9 condutores,9 condutores,17-18,51-52,I,Laranja\n",
            CABLE_HEADER + PATTERN + "9 condutores,9 condutores,17-20,51-58,I,Laranja\n"};
        for (String text : bad) {
            Path file = write("cable_rows.csv", text);
            assertSame(TableData.CABLE_COLOR_DATA, TableData.load(List.of(file), TableData.CABLE_CSV_HEADER,
                TableData.CABLE_COLOR_DATA, CableTableModel::validRows), text);
        }
        Path good = write("cable_rows.csv", CABLE_HEADER + PATTERN + "9 condutores,9 condutores,17-20,51-59,I,Laranja\n");
        Object[][] rows = TableData.load(List.of(good), TableData.CABLE_CSV_HEADER, TableData.CABLE_COLOR_DATA,
            CableTableModel::validRows);
        assertEquals(10, rows.length);
        CableTableModel model = new CableTableModel(TableData.CABLE_COLOR_COLUMN_NAMES, rows);
        model.toggle(9);
        assertEquals("59", model.getValueAt(18, 3));
        assertTrue(CableTableModel.validRows(TableData.CABLE_COLOR_DATA), "embedded rows");
    }

    @Test
    void candidatesEndWithTheCurrentDirectoryDataFolder() {
        List<Path> candidates = TableData.candidates("cable_rows.csv");
        assertTrue(candidates.get(candidates.size() - 1).endsWith(Path.of("data", "cable_rows.csv")));
    }

    @Test
    void noFileKeepsTheEmbeddedRows_theRepoFileIsRead() {
        // No data/cable_rows.csv in the repo: the embedded rows are used.
        assertSame(TableData.CABLE_COLOR_DATA, TableData.cableRows());
        // The repo's data/rtu_channel_rows.csv (current dir) is read and equals the embedded rows.
        assertArrayEquals(TableData.RTU_CHANNEL_DATA, TableData.channelRows());
    }
}
