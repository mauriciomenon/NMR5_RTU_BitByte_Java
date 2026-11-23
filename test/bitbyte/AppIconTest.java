package bitbyte;

import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** NMR5 app icon: every size loads from the jar, the main window gets them all, the packages use the same drawing. */
public class AppIconTest {

    @Test
    void mainWindowGetsEveryIconSize() throws Exception {
        List<Integer> sizes = MyJFrame.ICONS.stream().map(icon -> icon.getWidth(null)).toList();
        assertEquals(List.of(16, 20, 24, 32, 40, 48, 64, 96, 128, 256), sizes);
        // exe/installer/.deb/.app icon (process-icon1.*) and window icon are the same 256 px image.
        assertArrayEquals(Files.readAllBytes(Paths.get("process-icon1.png")),
            Files.readAllBytes(Paths.get("resources/icon/nmr5_256.png")));
        if (GraphicsEnvironment.isHeadless()) {
            // Headless (CI) cannot open a JFrame: the constructor sets the icons.
            String frame = Files.readString(Paths.get("src/bitbyte/MyJFrame.java"));
            assertTrue(frame.contains("initComponents();") && frame.contains("setIconImages(ICONS);"));
            return;
        }
        SwingUtilities.invokeAndWait(() -> {
            MyJFrame frame = new MyJFrame();
            try {
                List<Image> icons = frame.getIconImages();
                assertTrue(icons.size() > 1, icons.toString());
                assertEquals(MyJFrame.ICONS, icons);
            } finally {
                frame.dispose();
            }
        });
    }
}
