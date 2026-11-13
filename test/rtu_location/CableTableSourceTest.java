package rtu_location;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Cable color table must match the source document 6006-DC-7199-E R1 (Itaipu, TADMIC/SCADA). */
public class CableTableSourceTest {

    @Test
    void groupedRowsMatchSourceDocument() {
        // pairs | conductor numbers | group | ring color, as printed in the document.
        List<String> expected = List.of(
                "17-20|51-59|I|Laranja",
                "21-24|61-69|II|Laranja",
                "25-28|71-79|III|Laranja",
                "29-32|81-89|IV|Laranja",
                "33-36|91-99|I|Violeta",
                "37-40|01-09|II|Violeta");
        List<String> actual = new ArrayList<>();
        for (Object[] row : TableData.CABLE_COLOR_DATA) {
            String color = String.valueOf(row[5]).trim();
            if (color.equals("Laranja") || color.equals("Violeta")) {
                actual.add(String.join("|", String.valueOf(row[2]).trim(), String.valueOf(row[3]).trim(),
                        String.valueOf(row[4]).trim(), color));
            }
        }
        assertEquals(expected, actual);
    }
}
