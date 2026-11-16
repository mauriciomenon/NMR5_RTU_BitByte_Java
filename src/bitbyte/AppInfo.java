package bitbyte;

/**
 * Names and version shown by the app. DISPLAY_NAME and SLUG must equal appDisplayName and appName in
 * distribution.gradle (test/project/BuildConfigurationTest compares them).
 */
public final class AppInfo {

    public static final String DISPLAY_NAME = "NMR5 RTU BitByte (Java)";
    public static final String SLUG = "nmr5-rtu-bitbyte-java";
    public static final String REPO_URL = "https://github.com/mauriciomenon/NMR5_RTU_BitByte_Java";

    private AppInfo() {
    }

    /** Version from the jar manifest (Implementation-Version = gradle.properties projVersion). */
    public static String version() {
        String version = AppInfo.class.getPackage().getImplementationVersion();
        // Classes run outside the Gradle jar (IDE, Ant build) have no manifest version.
        return version != null ? version : "dev";
    }

    public static String windowTitle() {
        return DISPLAY_NAME + " " + version();
    }

    /**
     * "build N (AAAA-MM-DD)" from the jar manifest (Build-Number, Build-Date), which only the official build
     * shortcuts fill (git rev-list --count HEAD, UTC date); any other build shows "build dev".
     */
    public static String build() {
        return build(manifestValue("Build-Number"), manifestValue("Build-Date"));
    }

    public static String build(String number, String date) {
        return number == null || date == null ? "build dev" : "build " + number + " (" + date + ")";
    }

    // Reads the manifest of the jar holding this class (not the first one on the class path).
    private static String manifestValue(String name) {
        try (java.util.jar.JarFile jar = new java.util.jar.JarFile(
                new java.io.File(AppInfo.class.getProtectionDomain().getCodeSource().getLocation().toURI()))) {
            java.util.jar.Manifest manifest = jar.getManifest();
            String value = manifest == null ? null : manifest.getMainAttributes().getValue(name);
            return value == null || value.isBlank() ? null : value;
        } catch (Exception notAJar) {
            // Classes run from a folder (IDE, tests) have no manifest.
            return null;
        }
    }

    public static String aboutText() {
        return String.join("\n",
                DISPLAY_NAME,
                "Versao " + version() + " - " + build(),
                "Conversao BitByte/PTNO, calculadora analogica, UTRs e cabos do SCADA NMR5.",
                "Java " + System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ") + Swing",
                "Autor: Mauricio Menon",
                "Codigo: " + REPO_URL);
    }
}
