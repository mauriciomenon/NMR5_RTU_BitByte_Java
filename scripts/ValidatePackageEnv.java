import java.io.File;
import java.io.IOException;

public class ValidatePackageEnv {
    public static void main(String[] args) {
        try {
            validate(args);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    private static void validate(String[] args) {
        if (args.length < 3) {
            throw new IllegalArgumentException("Usage: java ValidatePackageEnv.java <mode> <package-type> <icon-extension>");
        }

        String mode = args[0];
        String packageType = args[1];
        String iconExtension = args[2];
        if (!"jpackage".equals(mode)) {
            throw new IllegalArgumentException("Unsupported package validation mode: " + mode);
        }

        validateSafeNamePart("PACKAGE_TYPE", packageType);
        validateSafeNamePart("ICON_EXTENSION", iconExtension);

        requireSafeEnvFields(packageType);
        validateMainClass(env("MAIN_CLASS"));
        validateMainJar(env("MAIN_JAR"));
        validateOutputRoot("DEST", env("DEST"));
        validateJarExists(env("JAR_DIR"), env("MAIN_JAR"));
        validateIcon(iconExtension);
    }

    private static void requireSafeEnvFields(String packageType) {
        validateSafeNamePart("VERSION", env("VERSION"));
        validateSafeNamePart("APP_NAME", env("APP_NAME"));
        validateSafeNamePart("MAIN_JAR", env("MAIN_JAR"));
        validateSafeNamePart("ARCH", env("ARCH"));

        String packageName = env("PACKAGE_NAME");
        if ("deb".equals(packageType)) {
            validateSafeNamePart("PACKAGE_NAME", packageName);
        } else if (!packageName.isEmpty()) {
            validateSafeNamePart("PACKAGE_NAME", packageName);
        }
    }

    private static String env(String name) {
        String value = System.getenv(name);
        return value == null ? "" : value.trim();
    }

    private static void validateSafeNamePart(String name, String value) {
        if (value.isEmpty()) {
            throw new IllegalArgumentException(name + " is empty");
        }
        if (value.contains("/") || value.contains("\\") || value.contains("..")) {
            throw new IllegalArgumentException(name + " must not contain path separators or '..': " + value);
        }
        if (!value.matches("[A-Za-z0-9._+-]+")) {
            throw new IllegalArgumentException(name + " contains unsupported characters: " + value);
        }
    }

    private static void validateMainClass(String value) {
        if (!value.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*")) {
            throw new IllegalArgumentException("MAIN_CLASS contains unsupported characters: " + value);
        }
    }

    private static void validateMainJar(String value) {
        validateSafeNamePart("MAIN_JAR", value);
        if (!value.toLowerCase().endsWith(".jar")) {
            throw new IllegalArgumentException("MAIN_JAR must end with .jar: " + value);
        }
    }

    private static void validateOutputRoot(String name, String value) {
        if (value.isEmpty()) {
            throw new IllegalArgumentException(name + " must be a non-root output directory");
        }
        try {
            File full = new File(value).getCanonicalFile();
            File root = full.toPath().getRoot() == null ? null : full.toPath().getRoot().toFile();
            if (".".equals(value) || (root != null && full.equals(root))) {
                throw new IllegalArgumentException(name + " must not be current directory or a filesystem root");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException(name + " is invalid: " + value);
        }
        String normalized = value.replace('\\', '/');
        if (normalized.equals("..") || normalized.startsWith("../")
            || normalized.endsWith("/..") || normalized.contains("/../")) {
            throw new IllegalArgumentException(name + " must not contain '..' path components: " + value);
        }
    }

    private static void validateJarExists(String jarDir, String mainJar) {
        if (jarDir.isEmpty()) {
            throw new IllegalArgumentException("JAR_DIR is empty");
        }
        File jar = new File(jarDir, mainJar);
        if (!jar.isFile()) {
            throw new IllegalArgumentException("Main JAR not found: " + jar);
        }
    }

    private static void validateIcon(String extension) {
        String icon = env("ICON");
        if (icon.isEmpty()) {
            return;
        }
        if (!icon.endsWith("." + extension)) {
            throw new IllegalArgumentException("Icon must end with ." + extension + ": " + icon);
        }
        if (!new File(icon).isFile()) {
            throw new IllegalArgumentException("Icon not found: " + icon);
        }
    }
}
