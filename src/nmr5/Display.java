package nmr5;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Linux and FreeBSD: Swing draws only through X11 (this JDK has no Wayland backend, XWayland serves Wayland desktops).
 * When AWT cannot start, main prints a short message (what is missing, the install command of the distribution, the
 * README section) to stderr and exits with 2, instead of a Java stack trace. Owner rule REGRA_X11, 2026-11-18.
 */
public final class Display {

    static final String HELP = App.GITHUB_URL + "#linux-x11-e-wayland";
    public static final int EXIT_CODE = 2;
    // Install command and package names per family: apt (Debian/Ubuntu), dnf (Fedora/RHEL), pacman (Arch),
    // zypper (openSUSE). The libraries are the system ones libawt_xawt.so links (ldd); freetype ships in the runtime.
    private static final String[] INSTALL = {"sudo apt install ", "sudo dnf install ", "sudo pacman -S ",
        "sudo zypper install "};
    private static final String[] XWAYLAND = {"xwayland", "xorg-x11-server-Xwayland", "xorg-xwayland", "xwayland"};
    private static final Map<String, String[]> PACKAGES = Map.of(
        "libX11.so.6", new String[] {"libx11-6", "libX11", "libx11", "libX11-6"},
        "libXext.so.6", new String[] {"libxext6", "libXext", "libxext", "libXext6"},
        "libXi.so.6", new String[] {"libxi6", "libXi", "libxi", "libXi6"},
        "libXrender.so.1", new String[] {"libxrender1", "libXrender", "libxrender", "libXrender1"},
        "libXtst.so.6", new String[] {"libxtst6", "libXtst", "libxtst", "libXtst6"});
    // The loader of Linux: "libX.so.N: cannot open shared object file"; of FreeBSD: Shared object "libX.so.N" not found.
    private static final Pattern MISSING =
        Pattern.compile("(lib[\\w+-]+\\.so[.\\d]*)(?:: cannot open shared object file|\" not found)");

    private Display() {
    }

    /** null when the display works (or the system is not Linux nor FreeBSD); otherwise the message for stderr. */
    public static String check() {
        if (!List.of("Linux", "FreeBSD").contains(System.getProperty("os.name"))) {
            return null;
        }
        String display = System.getenv("DISPLAY");
        String wayland = System.getenv("WAYLAND_DISPLAY");
        if (display == null || display.isBlank()) {
            return message(display, wayland, osRelease(), null);
        }
        try {
            // Loads libawt_xawt.so (system X11 libraries) and connects to the X server.
            java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            java.awt.Toolkit.getDefaultToolkit();
            return null;
        } catch (LinkageError | InternalError | java.awt.AWTError | java.awt.HeadlessException failed) {
            return message(display, wayland, osRelease(), missingLibrary(failed));
        }
    }

    /**
     * The message: "X11 indisponivel.", what is missing (DISPLAY not set, X server not answering or a library),
     * "PRETTY_NAME: command" when the distribution family is known (XWayland only where Wayland runs), "Ajuda: url".
     */
    static String message(String display, String wayland, String osRelease, String missingLib) {
        List<String> lines = new ArrayList<>();
        lines.add("X11 indisponivel.");
        int family = family(osRelease);
        String pkg = null;
        if (missingLib != null) {
            lines.add(missingLib + " nao instalada");
            String[] names = PACKAGES.get(missingLib);
            pkg = names == null || family < 0 ? null : names[family];
        } else {
            lines.add(display == null || display.isBlank() ? "Servidor X nao definido (DISPLAY)"
                : "Servidor X nao responde (DISPLAY=" + display + ")");
            pkg = wayland == null || wayland.isBlank() || family < 0 ? null : XWAYLAND[family];
        }
        if (pkg != null) {
            lines.add(field(osRelease, "PRETTY_NAME", "Linux") + ": " + INSTALL[family] + pkg);
        }
        lines.add("Ajuda: " + HELP);
        return String.join("\n", lines);
    }

    /** 0 apt, 1 dnf, 2 pacman, 3 zypper, -1 unknown; from ID, then ID_LIKE of /etc/os-release. */
    static int family(String osRelease) {
        String ids = field(osRelease, "ID", "") + " " + field(osRelease, "ID_LIKE", "");
        for (String id : ids.trim().split("\\s+")) {
            switch (id) {
                case "debian", "ubuntu" -> {
                    return 0;
                }
                case "fedora", "rhel", "centos" -> {
                    return 1;
                }
                case "arch" -> {
                    return 2;
                }
                default -> {
                    if (id.contains("suse")) {
                        return 3;
                    }
                }
            }
        }
        return -1;
    }

    /** The library the loader did not find (MISSING), named in the error or its causes, or null. */
    static String missingLibrary(Throwable failure) {
        for (Throwable t = failure; t != null; t = t.getCause()) {
            Matcher m = MISSING.matcher(String.valueOf(t.getMessage()));
            if (m.find()) {
                return m.group(1);
            }
        }
        return null;
    }

    private static String field(String osRelease, String key, String fallback) {
        for (String line : osRelease.split("\n")) {
            if (line.startsWith(key + "=")) {
                return line.substring(key.length() + 1).trim().replaceAll("^[\"']|[\"']$", "");
            }
        }
        return fallback;
    }

    private static String osRelease() {
        for (String path : new String[] {"/etc/os-release", "/usr/lib/os-release"}) {
            try {
                return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
            } catch (java.io.IOException | SecurityException absent) {
                // Try the next one; without both the message has no install command.
            }
        }
        return "";
    }
}
