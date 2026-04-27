package rtu_location;

import org.junit.jupiter.api.Test;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

public class ColumnAutoSizerTest {

    @Test
    void narrowTableReturnsWithoutLongReductionLoop() {
        JTable table = new JTable(new DefaultTableModel(
                new Object[][]{{"long content", "more long content"}},
                new Object[]{"Column A", "Column B"}));
        table.setSize(1, 20);

        assertTimeoutPreemptively(Duration.ofSeconds(1), () -> ColumnAutoSizer.sizeColumnsToFit(table));
    }
}
