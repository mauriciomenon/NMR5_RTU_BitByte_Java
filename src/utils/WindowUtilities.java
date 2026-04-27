package utils;

import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WindowUtilities {
	private static final Logger LOGGER = Logger.getLogger(WindowUtilities.class.getName());

	public static void setNativeLookAndFeel() {
		setLookAndFeel(UIManager.getSystemLookAndFeelClassName(), "native");
	}

	public static void setJavaLookAndFeel() {
		setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName(), "Java");
	}

	public static void setMotifLookAndFeel() {
		setLookAndFeel("com.sun.java.swing.plaf.motif.MotifLookAndFeel", "Motif");
	}

	private static void setLookAndFeel(String className, String label) {
		try {
			UIManager.setLookAndFeel(className);
		} catch (ClassNotFoundException | InstantiationException | IllegalAccessException |
		         UnsupportedLookAndFeelException e) {
			LOGGER.log(Level.WARNING, "Error setting {0} LAF: {1}", new Object[]{label, e.toString()});
		}
	}
}
