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

    public static final String GITLAB_URL = "https://gitlab.com/mauricio.menon/nmr5_rtu_bitbyte_java";

    /** SPDX GPL-2.0-or-later, as in build.gradle (jar manifest) and the .deb copyright file. */
    public static final String LICENSE_LINE = "Licenca: GPL v2 ou posterior";

    /** Short title, the same form in the four apps: "NMR5 RTU BitByte <versao> - <linguagem>". */
    public static String windowTitle() {
        return "NMR5 RTU BitByte " + version() + " - Java";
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
                "Conversao BITBYT/PNTNO, calculadora analogica, UTRs e cabos do SCADA NMR5.",
                "Java " + System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ") + Swing",
                "Autor: Mauricio Menon",
                LICENSE_LINE,
                "GitHub: " + REPO_URL,
                "GitLab: " + GITLAB_URL);
    }

    /** The About text as HTML, with the repository links clickable. */
    public static String aboutHtml() {
        String[] lines = aboutText().split("\n");
        return "<html><body style='font-family:sans-serif; padding:4px'>"
            + "<div style='font-size:15pt; font-weight:bold'>" + lines[0] + "</div>"
            + "<div style='margin-top:2px'>" + lines[1] + "</div>"
            + "<p style='margin-top:10px'>" + lines[2] + "</p>"
            + "<p style='margin-top:8px'>" + lines[4] + "<br>" + lines[5] + "<br>" + lines[3] + "</p>"
            + "<p style='margin-top:8px'>Codigo:<br>"
            + "GitHub: <a href='" + REPO_URL + "'>" + REPO_URL + "</a><br>"
            + "GitLab: <a href='" + GITLAB_URL + "'>" + GITLAB_URL + "</a></p>"
            + "</body></html>";
    }
}
