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

    public static String aboutText() {
        return String.join("\n",
                DISPLAY_NAME,
                "Versao " + version(),
                "Conversao BitByte/PTNO (pontos digitais IEC-870-5 SDRM), calculo analogico (Raw Counts BIAS/SCALE),"
                        + " localizacao das UTRs e codigo de cores dos cabos do SCADA NMR5 (Itaipu).",
                "Java " + System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ") + Swing",
                "Autor: Mauricio Menon",
                "Codigo: " + REPO_URL);
    }
}
