package rtu_location;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

public class ColumnAutoSizerTest {

    @Test
    void narrowTableReturnsWithoutLongReductionLoop() {
        int[] minWidths = {40, 50};
        int[] maxWidths = {5000, 4000};

        assertTimeoutPreemptively(Duration.ofSeconds(1), () -> ColumnAutoSizer.adjustMaximumWidths(1, minWidths, maxWidths));
        assertArrayEquals(minWidths, maxWidths);
    }
}
