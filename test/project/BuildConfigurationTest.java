package project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bitbyte.AppInfo;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

public class BuildConfigurationTest {

    @Test
    void antBuildTargetsJava8() throws IOException {
        String buildXml = readProjectFile("legado_java8/build.xml");

        assertTrue(buildXml.contains("source=\"1.8\""));
        assertTrue(buildXml.contains("target=\"1.8\""));
        assertFalse(buildXml.contains("source=\"25\""));
        assertFalse(buildXml.contains("target=\"25\""));
    }

    @Test
    void netBeansProjectTargetsJava8() throws IOException {
        String properties = readProjectFile("legado_java8/nbproject/project.properties");

        assertTrue(properties.contains("javac.source=1.8"));
        assertTrue(properties.contains("javac.target=1.8"));
        assertFalse(properties.contains("javac.source=25"));
        assertFalse(properties.contains("javac.target=25"));
    }

    @Test
    void gradleBuildUsesActiveSourceTreeOnly() throws IOException {
        String gradleBuild = readProjectFile("build.gradle");

        assertTrue(gradleBuild.contains("setSrcDirs(['src'])"));
        assertTrue(gradleBuild.contains("setSrcDirs(['test'])"));
        assertFalse(gradleBuild.contains("Bitbyte/src"));
    }

    // 7.6.0: the converter is bitbyte.ConverterPanel (one field), added to jPanel1 in code; the NetBeans form and
    // its generated code keep only the frame of it, so neither holds the old two-field converter.
    @Test
    void swingFormHoldsOnlyTheConverterFrame() throws IOException {
        String form = readProjectFile("src/bitbyte/MyJFrame.form");
        String frame = readProjectFile("src/bitbyte/MyJFrame.java");
        String generated = frame.substring(frame.indexOf("GEN-BEGIN:initComponents"), frame.indexOf("GEN-END:variables"));
        for (String old : new String[] {"bitByteInput", "ptnoInput", "ptnoOutput", "bitByteOutput", "btPTNO",
                "btBitByte", "btLimparTudo", "errorLabel", "jLabel8", "PTNO", "BitByte"}) {
            assertFalse(form.contains(old), "form: " + old);
            assertFalse(generated.contains(old), "generated code: " + old);
        }
        assertTrue(form.contains("name=\"jPanel1\"") && form.contains("DesignBorderLayout"));
        assertTrue(generated.contains("jPanel1.setLayout(new java.awt.BorderLayout());"));
        assertTrue(form.contains("value=\"Conversor BITBYT/PNTNO\"")
            && generated.contains("jLabel7.setText(\"Conversor BITBYT/PNTNO\");"));
        assertTrue(frame.contains("jPanel1.add(converter, java.awt.BorderLayout.CENTER);"));
        assertTrue(frame.contains("private void clearAllFields() {\n        converter.reset();")
            || frame.contains("private void clearAllFields() {\r\n        converter.reset();"));
    }

    // Owner 2026-11-17: GPL v2 or later in the repo, the build metadata, the products and About.
    @Test
    void licenseIsGpl2OrLater() throws IOException {
        String license = readProjectFile("LICENSE");
        assertTrue(license.startsWith("                    GNU GENERAL PUBLIC LICENSE\r\n                       Version 2,"),
            "LICENSE = GPL v2 text, CRLF as the source file");
        assertTrue(readProjectFile(".gitattributes").contains("LICENSE -text"));
        assertTrue(readProjectFile("build.gradle").contains("'Bundle-License': 'GPL-2.0-or-later'"));
        assertTrue(readProjectFile("build.gradle").contains("from('LICENSE') { into 'META-INF' }"));
        assertTrue(readProjectFile("scripts/package-win-dist.ps1").contains("Join-Path $repo 'LICENSE'"));
        assertTrue(readProjectFile("tools/nsis/installer.nsi").contains("Delete \"$INSTDIR\\LICENSE\""));
        String deb = readProjectFile("scripts/package-debian-dist.sh");
        assertTrue(readProjectFile("scripts/package-win-dist.ps1").contains("'--copyright', 'GPL-2.0-or-later'"));
        assertTrue(readProjectFile("tools/nsis/installer.nsi").contains("\"LegalCopyright\" \"GPL-2.0-or-later\""));
        assertTrue(deb.contains("'Licenca: GPL-2.0-or-later. Texto completo em /usr/share/common-licenses/GPL-2.'")
            && deb.contains("\"$pkg_root/opt/$APP_NAME/LICENSE\"")
            && deb.contains("\"$work_dir/app/$APP_NAME/LICENSE\""));
        assertEquals("Licenca: GPL v2 ou posterior", AppInfo.LICENSE_LINE);
        assertTrue(readProjectFile("README.md").contains("Licenca: GPL v2 ou posterior"));
    }

    @Test
    void legacyTreeIsDocumentedAsInactiveSnapshot() throws IOException {
        String readme = readProjectFile("README.md");
        String gradleBuild = readProjectFile("build.gradle");
        String antBuild = readProjectFile("legado_java8/build.xml");

        assertTrue(readme.contains("fora do build ativo. NAO usar como fonte."));
        assertFalse(gradleBuild.contains("Bitbyte/src"));
        assertTrue(antBuild.contains("<property name=\"src.dir\" value=\"src\"/>"));
    }

    @Test
    void nativePackagingValidatesRequiredFiles() throws IOException {
        String distribution = readProjectFile("distribution.gradle");
        String unixCommon = readProjectFile("scripts/jpackage-unix-common.sh");
        String winCommon = readProjectFile("scripts/jpackage-win-common.ps1");
        String validator = readProjectFile("scripts/ValidatePackageEnv.java");

        assertTrue(distribution.contains("requireExistingFile(script"));
        assertTrue(distribution.contains("requireExistingFile(icon"));
        assertTrue(distribution.contains("JAR_DIR"));
        assertTrue(unixCommon.contains("ValidatePackageEnv.java"));
        assertTrue(winCommon.contains("ValidatePackageEnv.java"));
        assertTrue(validator.contains("Icon not found:"));
    }

    @Test
    void secondaryTableWindowsDisposeOnClose() throws IOException {
        String frame = readProjectFile("src/bitbyte/MyJFrame.java");

        assertTrue(frame.contains("frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);"));
    }

    @Test
    void tableModelsUseSharedDataModelAndDedicatedLauncher() throws IOException {
        String sharedModel = readProjectFile("src/rtu_location/StaticTableModel.java");
        String tablePanelSupport = readProjectFile("src/rtu_location/TablePanelSupport.java");
        String tableData = readProjectFile("src/rtu_location/TableData.java");
        String tableRtu = readProjectFile("src/rtu_location/TableRTU.java");
        String tableCableColor = readProjectFile("src/rtu_location/TableCableColor.java");
        String cableColorLauncher = readProjectFile("src/rtu_location/TableCableColorLauncher.java");

        assertTrue(sharedModel.contains("public Class<?> getColumnClass"));
        assertTrue(tablePanelSupport.contains("static JScrollPane createScrollPane"));
        assertTrue(tableData.contains("RTU_DATA"));
        assertTrue(tableData.contains("CABLE_COLOR_DATA"));
        assertTrue(tableRtu.contains("TablePanelSupport.createScrollPane"));
        assertTrue(tableCableColor.contains("TablePanelSupport.createScrollPane"));
        assertFalse(tableRtu.contains("new JTable"));
        assertFalse(tableCableColor.contains("new JTable"));
        assertTrue(tableRtu.contains("TableData.RTU_COLUMN_NAMES"));
        assertTrue(tableRtu.contains("TableData.rtuRows()"));
        assertTrue(tableCableColor.contains("TableData.CABLE_COLOR_COLUMN_NAMES"));
        assertTrue(tableCableColor.contains("TableData.cableRows()"));
        assertFalse(tableRtu.contains("extends AbstractTableModel"));
        assertFalse(tableCableColor.contains("extends AbstractTableModel"));
        assertFalse(tableRtu.contains("Object[][]"));
        assertFalse(tableCableColor.contains("Object[][]"));
        assertFalse(tableRtu.contains("public Class getColumnClass"));
        assertFalse(tableCableColor.contains("public Class getColumnClass"));
        assertFalse(tableCableColor.contains("public static void main"));
        assertFalse(tableCableColor.contains("new JFrame"));
        assertTrue(cableColorLauncher.contains("public static void main"));
        assertTrue(cableColorLauncher.contains("new JFrame(\"Codigo e Cores dos Cabos de UTRs\")"));
        assertTrue(cableColorLauncher.contains("frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);"));
    }

    // gradle.properties projVersion is the single source of truth for the version.
    @Test
    void docsMentionOnlyTheGradleVersion() throws IOException {
        Matcher source = Pattern.compile("(?m)^projVersion=(\\d+\\.\\d+\\.\\d+)\\s*$").matcher(readProjectFile("gradle.properties"));
        assertTrue(source.find(), "projVersion=x.y.z not found in gradle.properties");
        String version = source.group(1);

        // Current-version mentions only: artifact names and the README "Versao atual" line (not the history table).
        Pattern mention = Pattern.compile("(?:" + AppInfo.SLUG + "-|Versao atual: )(\\d+\\.\\d+\\.\\d+)");
        for (String doc : new String[] {"README.md", "RELEASE-NOTES-default.md", "RELEASE-DISTRIBUTION.md", "runtimes/README.md", "tools/sfx/README.md"}) {
            Matcher found = mention.matcher(readProjectFile(doc));
            while (found.find()) {
                assertEquals(version, found.group(1), doc + " mentions '" + found.group() + "' but gradle.properties says " + version);
            }
        }
        assertTrue(readProjectFile("README.md").contains("Versao atual: " + version), "README must state 'Versao atual: " + version + "'");
        Matcher changelog = Pattern.compile("(?m)^## (\\d+\\.\\d+\\.\\d+) - ").matcher(readProjectFile("CHANGELOG.md"));
        assertTrue(changelog.find(), "CHANGELOG.md needs a '## x.y.z - date' section");
        assertEquals(version, changelog.group(1), "newest CHANGELOG.md section must be the gradle.properties version");
        // The app reads its version from the jar manifest, which the build fills from projVersion.
        assertTrue(readProjectFile("build.gradle").contains("'Implementation-Version': project.version"));
    }

    // Display name and slug: bitbyte.AppInfo (app) and distribution.gradle (packages) must agree, and no
    // packaging file may bring back a name of its own.
    @Test
    void displayNameAndSlugAgreeEverywhere() throws IOException {
        assertEquals("NMR5 RTU BitByte (Java)", AppInfo.DISPLAY_NAME);
        assertEquals("nmr5-rtu-bitbyte-java", AppInfo.SLUG);
        assertEquals("https://github.com/mauriciomenon/NMR5_RTU_BitByte_Java", AppInfo.REPO_URL);

        String distribution = readProjectFile("distribution.gradle");
        assertTrue(distribution.contains("def appName = '" + AppInfo.SLUG + "'"));
        assertTrue(distribution.contains("def appDisplayName = '" + AppInfo.DISPLAY_NAME + "'"));
        assertTrue(readProjectFile("settings.gradle").contains("rootProject.name = '" + AppInfo.SLUG + "'"), "jar base name");

        // Installer and .deb take both names from Gradle; only the old names they replace are written out.
        String installer = readProjectFile("tools/nsis/installer.nsi");
        assertTrue(installer.contains("InstallDir \"$PROGRAMFILES64\\${DISPLAY_NAME}\""));
        assertTrue(installer.contains("\"${UNINSTALL_ROOT}\\${APP_NAME}\""));
        assertTrue(installer.contains("!define OLD_UNINSTALL_KEY \"${UNINSTALL_ROOT}\\BitByte\""));
        String deb = readProjectFile("scripts/package-debian-dist.sh");
        assertTrue(deb.contains("--linux-package-name \"$APP_NAME\""));
        assertTrue(deb.contains("Conflicts: bibyte, bitbyte\\nReplaces: bibyte, bitbyte\\nProvides: bibyte, bitbyte"));
        assertTrue(deb.contains("\"Name=$APP_DISPLAY_NAME\""));

        String readme = readProjectFile("README.md");
        assertTrue(readme.startsWith("# " + AppInfo.DISPLAY_NAME));
        assertTrue(readme.contains(AppInfo.REPO_URL + "/releases/latest"));
        assertFalse(readme.contains("mauriciomenon/BiByte_java"), "old repo URL in README");
    }

    @Test
    void windowTitleAndAboutShowNameVersionAndSource() {
        // Short title, same form in the four apps; the installer and menu keep DISPLAY_NAME.
        assertEquals("NMR5 RTU BitByte " + AppInfo.version() + " - Java", AppInfo.windowTitle());
        String[] about = AppInfo.aboutText().split("\n");
        assertEquals(8, about.length);
        assertEquals(AppInfo.DISPLAY_NAME, about[0]);
        assertEquals("Versao " + AppInfo.version() + " - build dev", about[1], "tests run from classes, not the jar");
        assertEquals("Conversao BITBYT/PNTNO, calculadora analogica, UTRs e cabos do SCADA NMR5.", about[2]);
        assertEquals("Java " + System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ") + Swing", about[3]);
        assertEquals("Autor: Mauricio Menon", about[4]);
        assertEquals("Licenca: GPL v2 ou posterior", about[5]);
        assertEquals("GitHub: https://github.com/mauriciomenon/NMR5_RTU_BitByte_Java", about[6]);
        assertEquals("GitLab: https://gitlab.com/mauricio.menon/nmr5_rtu_bitbyte_java", about[7]);
        String html = AppInfo.aboutHtml();
        assertTrue(html.contains("Licenca: GPL v2 ou posterior"), html);
        assertTrue(html.contains("<a href='" + AppInfo.REPO_URL + "'>"), html);
        assertTrue(html.contains("<a href='" + AppInfo.GITLAB_URL + "'>"), html);
        assertEquals("build 412 (2026-11-15)", AppInfo.build("412", "2026-11-15"));
        assertEquals("build dev", AppInfo.build(null, "2026-11-15"));
    }

    // Build number and date reach the jar manifest only from the official shortcuts (Windows and Unix).
    @Test
    void officialBuildStampsNumberAndDate() throws IOException {
        String gradle = readProjectFile("build.gradle");
        assertTrue(gradle.contains("'Build-Number'") && gradle.contains("'Build-Date'"));
        assertTrue(readProjectFile("scripts/build-dist.ps1").contains("rev-list --count HEAD"));
        assertTrue(readProjectFile("scripts/build-dist.sh").contains("rev-list --count HEAD"));
    }

    // tools/versions.env is the single source of truth for tool versions, URLs and checksums.
    @Test
    void toolManifestAgreesWithWrapperAndReadme() throws IOException {
        Properties manifest = new Properties();
        manifest.load(new StringReader(readProjectFile("tools/versions.env")));
        String jdk = manifest.getProperty("JDK_VERSION");
        String gradle = manifest.getProperty("GRADLE_VERSION");

        String wrapper = readProjectFile("gradle/wrapper/gradle-wrapper.properties");
        assertTrue(wrapper.contains("/gradle-" + gradle + "-bin.zip"), "wrapper distributionUrl must be Gradle " + gradle);
        assertTrue(wrapper.contains("distributionSha256Sum=" + manifest.getProperty("GRADLE_SHA256")),
                "wrapper distributionSha256Sum must equal GRADLE_SHA256");
        assertTrue(manifest.getProperty("GRADLE_URL").endsWith("/gradle-" + gradle + "-bin.zip"));

        for (String key : manifest.stringPropertyNames()) {
            if (key.startsWith("JDK_") && key.endsWith("_URL")) {
                // A platform served by another vendor pins its own build (JDK_<OS>_<ARCH>_VERSION) of the same update.
                String pinned = manifest.getProperty(key.replace("_URL", "_VERSION"), jdk);
                String url = manifest.getProperty(key);
                assertTrue(pinned.startsWith(jdk.substring(0, jdk.indexOf('+'))), key + " must be a build of JDK " + jdk);
                assertTrue(url.contains("/jdk-" + pinned.replace("+", "%2B") + "/")
                        || url.contains("-jdk-" + pinned.substring(0, pinned.indexOf('+')) + "-"), key + " must download JDK " + pinned);
                assertTrue(manifest.getProperty(key.replace("_URL", "_SHA256"), "").matches("[0-9a-f]{64}"), key + " needs a SHA-256");
            }
        }

        String readme = readProjectFile("README.md");
        assertTrue(readme.contains("`tools/versions.env`"), "README must point to tools/versions.env");
        assertTrue(readme.contains("| JDK | Eclipse Temurin " + jdk + " |"), "README JDK row must say " + jdk);
        assertTrue(readme.contains("| Gradle Wrapper | " + gradle + " |"), "README Gradle row must say " + gradle);
    }

    private static String readProjectFile(String path) throws IOException {
        return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
    }
}
