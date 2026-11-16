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
