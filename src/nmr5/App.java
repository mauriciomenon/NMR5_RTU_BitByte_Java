package nmr5;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

/**
 * Names, version, links, build label and error log of the app (Rust lib.rs). Plain logic: no Swing in this package,
 * so the JUnit tests cover all of it headless. DISPLAY_NAME and SLUG must equal appDisplayName and appName in
 * distribution.gradle (test/project/BuildConfigurationTest compares them).
 */
public final class App {

    /** The language of this version, in its names ("NMR5 RTU BitByte (Java)", "NMR5 RTU BitByte 8.0.0 - Java"). */
    public static final String APP_LANGUAGE = "Java";
    /** After the name of every other window ("Sobre - NMR5 RTU BitByte"). */
    public static final String APP_SHORT_NAME = "NMR5 RTU BitByte";
    public static final String DISPLAY_NAME = APP_SHORT_NAME + " (" + APP_LANGUAGE + ")";
    public static final String SLUG = "nmr5-rtu-bitbyte-java";
    public static final String APP_FUNCTION =
        "Convers\u00e3o BITBYTE/PNTNO, calculadora anal\u00f3gica, UTRs e cabos do SCADA NMR5.";
    public static final String APP_AUTHOR = "Mauricio Menon";
    /** SPDX GPL-2.0-or-later (build.gradle manifest, LICENSE); the package with FlatLaf goes out as GPLv3. */
    public static final String LICENSE_LINE = "Licen\u00e7a: GPL v2 ou posterior";
    /** Look and feel of the screen, pinned in build.gradle (a test compares). */
    public static final String FLATLAF_VERSION = "3.8";
    // Repositories (same names as the other NMR5 RTU BitByte versions).
    public static final String GITHUB_URL = "https://github.com/mauriciomenon/NMR5_RTU_BitByte_Java";
    public static final String GITLAB_URL = "https://gitlab.com/mauricio.menon/nmr5_rtu_bitbyte_java";
    public static final String LOG_FILE = SLUG + "-erro.log";

    private App() {
    }

    /** Version from the jar manifest (Implementation-Version = gradle.properties projVersion); "dev" outside it. */
    public static String version() {
        String version = App.class.getPackage().getImplementationVersion();
        return version != null ? version : "dev";
    }

    public static String windowTitle() {
        return APP_SHORT_NAME + " " + version() + " - " + APP_LANGUAGE;
    }

    /** Title of a window other than the main one: "<name> - NMR5 RTU BitByte". */
    public static String subWindowTitle(String name) {
        return name + " - " + APP_SHORT_NAME;
    }

    /** "commit <full hash> - AAAA-MM-DD" from the official build (Build-Commit, Build-Date), else "dev". */
    public static String buildLabel() {
        return buildLabel(manifestValue("Build-Commit"), manifestValue("Build-Date"));
    }

    public static String buildLabel(String commit, String date) {
        return commit == null || date == null ? "dev" : "commit " + commit + " - " + date;
    }

    /** Runtime line of Sobre, as the Rust "Rust <versao>, GPUI <versao>". */
    public static String runtimeLine() {
        return "Java " + System.getProperty("java.version") + ", FlatLaf " + FLATLAF_VERSION;
    }

    // Reads the manifest of the jar holding this class (not the first one on the class path).
    private static String manifestValue(String name) {
        try (JarFile jar = new JarFile(Path.of(App.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                .toFile())) {
            Manifest manifest = jar.getManifest();
            String value = manifest == null ? null : manifest.getMainAttributes().getValue(name);
            return value == null || value.isBlank() ? null : value;
        } catch (Exception notAJar) {
            // Classes run from a folder (tests) have no manifest.
            return null;
        }
    }

    /** A folder named by environment variable `name`, when it is set and not empty. */
    static Path envDir(String name) {
        String value = System.getenv(name);
        return value == null || value.isEmpty() ? null : Path.of(value);
    }

    /**
     * Folder of the error log (and of the web copy of the guide): Windows %LOCALAPPDATA%\NMR5, else
     * $XDG_STATE_HOME/nmr5 or ~/.local/state/nmr5; null without one.
     */
    public static Path logDir() {
        if (System.getProperty("os.name", "").startsWith("Windows")) {
            Path local = envDir("LOCALAPPDATA");
            return local == null ? null : local.resolve("NMR5");
        }
        Path state = envDir("XDG_STATE_HOME");
        if (state != null) {
            return state.resolve("nmr5");
        }
        Path home = envDir("HOME");
        return home == null ? null : home.resolve(".local/state/nmr5");
    }

    /** One report to the log when its folder is known: a failure the app goes on after. */
    public static void log(String report) {
        Path dir = logDir();
        if (dir != null) {
            appendLog(dir, report);
        }
    }

    /** Appends one report to the log in `dir` (created if missing). Called from the error hook: IO errors only go to stderr. */
    public static void appendLog(Path dir, String report) {
        try {
            Files.createDirectories(dir);
            Files.writeString(dir.resolve(LOG_FILE), report + System.lineSeparator(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException | RuntimeException e) {
            System.err.println("log nao gravado: " + e);
        }
    }
}
