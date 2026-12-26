package nmr5;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** REGRA_X11: the message when Swing cannot reach X11, per distribution family and cause. */
public class DisplayTest {

    private static final String HELP = "Ajuda: https://github.com/mauriciomenon/NMR5_RTU_BitByte_Java#linux-x11-e-wayland";
    private static final String DEBIAN = "PRETTY_NAME=\"Debian GNU/Linux 13 (trixie)\"\nNAME=\"Debian GNU/Linux\"\nID=debian\n";
    private static final String UBUNTU = "PRETTY_NAME=\"Ubuntu 24.04.3 LTS\"\nID=ubuntu\nID_LIKE=debian\n";
    private static final String FEDORA = "NAME=\"Fedora Linux\"\nID=fedora\nPRETTY_NAME=\"Fedora Linux 43 (Workstation Edition)\"\n";
    private static final String ROCKY = "ID=\"rocky\"\nID_LIKE=\"rhel centos fedora\"\nPRETTY_NAME=\"Rocky Linux 10.0\"\n";
    private static final String ARCH = "NAME=\"Arch Linux\"\nPRETTY_NAME=\"Arch Linux\"\nID=arch\n";
    private static final String OPENSUSE = "NAME=\"openSUSE Tumbleweed\"\nID=\"opensuse-tumbleweed\"\n"
        + "ID_LIKE=\"opensuse suse\"\nPRETTY_NAME=\"openSUSE Tumbleweed\"\n";
    private static final String GENTOO = "NAME=Gentoo\nID=gentoo\nPRETTY_NAME=\"Gentoo Linux\"\n";

    private static String lines(String... lines) {
        return String.join("\n", lines);
    }

    @Test
    void noXServerOnWaylandAsksForXWayland() {
        assertEquals(lines("X11 indisponivel.", "Servidor X nao definido (DISPLAY)",
            "Debian GNU/Linux 13 (trixie): sudo apt install xwayland", HELP),
            Display.message(null, "wayland-0", DEBIAN, null));
        assertEquals(lines("X11 indisponivel.", "Servidor X nao definido (DISPLAY)",
            "Arch Linux: sudo pacman -S xorg-xwayland", HELP), Display.message("", "wayland-0", ARCH, null));
        assertEquals(lines("X11 indisponivel.", "Servidor X nao responde (DISPLAY=:0)",
            "Fedora Linux 43 (Workstation Edition): sudo dnf install xorg-x11-server-Xwayland", HELP),
            Display.message(":0", "wayland-0", FEDORA, null));
    }

    @Test
    void noServerAndNoWaylandHasNoCommand() {
        assertEquals(lines("X11 indisponivel.", "Servidor X nao definido (DISPLAY)", HELP),
            Display.message(null, null, DEBIAN, null));
    }

    @Test
    void missingLibraryNamesThePackageOfTheFamily() {
        assertEquals(lines("X11 indisponivel.", "libXtst.so.6 nao instalada", "Ubuntu 24.04.3 LTS: sudo apt install libxtst6",
            HELP), Display.message(":0", null, UBUNTU, "libXtst.so.6"));
        assertEquals(lines("X11 indisponivel.", "libXi.so.6 nao instalada",
            "Fedora Linux 43 (Workstation Edition): sudo dnf install libXi", HELP),
            Display.message(":0", null, FEDORA, "libXi.so.6"));
        assertEquals(lines("X11 indisponivel.", "libXext.so.6 nao instalada", "Rocky Linux 10.0: sudo dnf install libXext",
            HELP), Display.message(":0", null, ROCKY, "libXext.so.6"));
        assertEquals(lines("X11 indisponivel.", "libXrender.so.1 nao instalada", "Arch Linux: sudo pacman -S libxrender",
            HELP), Display.message(":0", null, ARCH, "libXrender.so.1"));
        assertEquals(lines("X11 indisponivel.", "libX11.so.6 nao instalada",
            "openSUSE Tumbleweed: sudo zypper install libX11-6", HELP),
            Display.message(":0", null, OPENSUSE, "libX11.so.6"));
    }

    @Test
    void otherDistributionListsTheLibraryWithoutCommand() {
        assertEquals(lines("X11 indisponivel.", "libXtst.so.6 nao instalada", HELP),
            Display.message(":0", null, GENTOO, "libXtst.so.6"));
        assertEquals(lines("X11 indisponivel.", "Servidor X nao definido (DISPLAY)", HELP),
            Display.message(null, "wayland-0", "", null));
    }

    @Test
    void missingLibraryIsReadFromTheLinkError() {
        UnsatisfiedLinkError link = new UnsatisfiedLinkError("/opt/nmr5-rtu-bitbyte-java/lib/runtime/lib/libawt_xawt.so:"
            + " libXtst.so.6: cannot open shared object file: No such file or directory");
        assertEquals("libXtst.so.6", Display.missingLibrary(link));
        assertEquals("libXtst.so.6", Display.missingLibrary(new ExceptionInInitializerError(link)));
        assertEquals("libXtst.so.6", Display.missingLibrary(new UnsatisfiedLinkError("/opt/lib/libawt_xawt.so: "
            + "Shared object \"libXtst.so.6\" not found, required by \"libawt_xawt.so\"")), "FreeBSD");
        assertNull(Display.missingLibrary(new java.awt.AWTError("Can't connect to X11 window server using ':0'")));
    }

}
