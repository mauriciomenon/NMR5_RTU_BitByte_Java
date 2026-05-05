package utils;

import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class WindowUtilitiesTest {

    private LookAndFeel originalLookAndFeel;

    @BeforeEach
    void rememberLookAndFeel() {
        originalLookAndFeel = UIManager.getLookAndFeel();
    }

    @AfterEach
    void restoreLookAndFeel() throws Exception {
        UIManager.setLookAndFeel(originalLookAndFeel);
    }

    @Test
    void lookAndFeel_methods_doNotThrow() {
        assertDoesNotThrow(WindowUtilities::setNativeLookAndFeel);
        assertDoesNotThrow(WindowUtilities::setJavaLookAndFeel);
        assertDoesNotThrow(WindowUtilities::setMotifLookAndFeel);
    }
}
