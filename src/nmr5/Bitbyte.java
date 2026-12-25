package nmr5;

import java.util.List;
import java.util.OptionalLong;
import java.util.function.Function;

/**
 * Digital point converter (SOSTAT): SDRM Section 21 (IEC-870-5 unbalanced), rule 6.1 of AUDITORIA_SOSTAT.md (Rust
 * bitbyte.rs). Same rule, texts and vectors as the Web (canonical, TEXTOS_sostat.md), Rust, Python and C++ versions.
 * BITBYTE is the IEC address (database column BITBYT), PNTNO the Network Manager point. Not a strict inverse:
 * BITBYTE 0-2047 (analog identity) and the 2WAY block share PNTNO values.
 */
public final class Bitbyte {

    /** The only message of the converter (owner 20/11: no informative texts, a short error only). */
    public static final String INVALID_INPUT = "Entrada inv\u00e1lida.";

    // Visible texts of the converter tab (TEXTOS_sostat.md sections 1, 2 and 4).
    public static final String TAB = "Pontos Digitais";
    public static final String TITLE = "Convers\u00e3o";
    public static final String REFERENCE_TITLE = "Refer\u00eancia";
    public static final String SCOPE_LINE = "Fonte: SDRM Se\u00e7\u00e3o 21 (ABB/Hitachi) e database SCADA NMR5.";
    public static final String EXCEPTIONS = "Aten\u00e7\u00e3o: c\u00e1lculo n\u00e3o aplic\u00e1vel para SEMD1, SEMD3, "
        + "SEMD4, CAG60, UTRCLP, pseudo (UTR), CD-01 (4WAY), ECCANDE e 765kV.";
    public static final String TO_PNTNO = "BITBYTE \u2192 PNTNO";
    public static final String TO_BITBYT = "PNTNO \u2192 BITBYTE";
    public static final String CONVERT = "Converter";
    /** In place of a number that does not exist: the converter result of an invalid input, a count outside 16 bits. */
    public static final String NO_VALUE = "--";
    public static final String RANGE_TITLE = "Faixas definidas";
    /** "S_F" is TeX notation: the screen writes S with a subscript F (start of the BITBYTE range of the row). */
    public static final List<String> RANGE_HEADERS = List.of("Tipo", "S_F", "BITBYTE", "PNTNO", "Equa\u00e7\u00e3o");
    /** Column of the equations in RANGE_HEADERS and RANGES. */
    public static final int EQUATION = 4;
    // Owner 19/11: one short line per equation, all with d = BITBYTE - S_F (RANGE_NOTE); 20/11: no dot for thousands.
    // U+2212 minus, U+00B7 product; "div" (integer division) pairs with "mod". S_F only where an equation uses d.
    public static final List<List<String>> RANGES = List.of(
        List.of("Anal\u00f3gico", "", "0-2047", "0-2047", "PNTNO = BITBYTE"),
        List.of("2WAY sem timestamp", "10000", "10000-11023", "0-2046", "PNTNO = 2\u00b7d"),
        List.of("2WAY com timestamp", "15000", "15000-16023", "2048-4094", "PNTNO = 2048 + 2\u00b7d"),
        List.of("4WAY sem timestamp", "20000", "20000-20255", "4096-4599", "PNTNO = 4096 + 16\u00b7(d div 8) + (d mod 8)"),
        List.of("4WAY com timestamp", "25000", "25000-25255", "4608-5111", "PNTNO = 4608 + 16\u00b7(d div 8) + (d mod 8)"),
        List.of("LACH sem timestamp", "33000", "33000-33255", "5120-5623", "PNTNO = 5120 + 16\u00b7(d div 8) + (d mod 8)"),
        List.of("LACH com timestamp", "36000", "36000-36255", "5632-6135", "PNTNO = 5632 + 16\u00b7(d div 8) + (d mod 8)"),
        List.of("Pseudoponto", "", "-", "7000-8192", "PNTNO \u2192 BITBYTE \u00e9 0"));
    /** Legend under the table, one line: d with its example, a wide gap (about 5 tabs), div and mod. */
    public static final List<String> RANGE_NOTE = List.of(
        "Legenda: d = BITBYTE \u2212 S_F  (Exemplo: no 4WAY sem timestamp S_F \u00e9 20000)",
        "div e mod: quociente e resto da divis\u00e3o inteira.");

    /** A block of addresses: first and last BITBYTE, first PNTNO. */
    public record Block(long first, long last, long pntno) {
    }

    /** The 1-bit blocks, SDRM 21.4 a: 2WAY without and with timestamp. */
    public static final List<Block> ONE_BIT_BLOCKS = List.of(new Block(10000, 11023, 0), new Block(15000, 16023, 2048));
    /** The 2-bit blocks, SDRM 21.4 b/c: 4WAY and LACH, without and with timestamp; 8 BITBYTE per group of 16 PNTNO. */
    public static final List<Block> TWO_BIT_BLOCKS = List.of(new Block(20000, 20255, 4096),
        new Block(25000, 25255, 4608), new Block(33000, 33255, 5120), new Block(36000, 36255, 5632));

    /** One direction of the converter: its label and its conversion. */
    public record Direction(String label, Function<String, OptionalLong> convert) {
    }

    /** The two directions of the converter, in the order on screen. */
    public static final List<Direction> DIRECTIONS = List.of(
        new Direction(TO_PNTNO, Bitbyte::pntnoFromBitbyte), new Direction(TO_BITBYT, Bitbyte::bitbyteFromPntno));

    private Bitbyte() {
    }

    /** Optional sign and ASCII digits after trimming; empty for anything else (and for a number past a long). */
    public static OptionalLong parseInput(String text) {
        String t = Analog.trimPy(text);
        if (!Analog.asciiDigits(Analog.unsigned(t))) {
            return OptionalLong.empty();
        }
        try {
            return OptionalLong.of(Long.parseLong(t));
        } catch (NumberFormatException pastLong) {
            return OptionalLong.empty();
        }
    }

    /** PNTNO of a typed BITBYTE; empty for an invalid input or an address outside the blocks. */
    public static OptionalLong pntnoFromBitbyte(String text) {
        OptionalLong input = parseInput(text);
        if (input.isEmpty()) {
            return input;
        }
        long bitbyte = input.getAsLong();
        if (bitbyte >= 0 && bitbyte <= 2047) {
            return input;
        }
        for (Block b : ONE_BIT_BLOCKS) {
            if (bitbyte >= b.first() && bitbyte <= b.last()) {
                return OptionalLong.of(b.pntno() + 2 * (bitbyte - b.first()));
            }
        }
        for (Block b : TWO_BIT_BLOCKS) {
            if (bitbyte >= b.first() && bitbyte <= b.last()) {
                long d = bitbyte - b.first();
                return OptionalLong.of(b.pntno() + 16 * (d / 8) + d % 8);
            }
        }
        return OptionalLong.empty();
    }

    /**
     * BITBYTE of a typed PNTNO; 0 for a pseudo point (7000-8192); empty for an invalid input or a PNTNO no address
     * gives (odd in a 1-bit block, the last 8 of each group of 16 in a 2-bit block).
     */
    public static OptionalLong bitbyteFromPntno(String text) {
        OptionalLong input = parseInput(text);
        if (input.isEmpty()) {
            return input;
        }
        long pntno = input.getAsLong();
        // Every block spans two PNTNO per address.
        for (Block b : ONE_BIT_BLOCKS) {
            long d = pntno - b.pntno();
            if (d >= 0 && d < 2 * (b.last() - b.first() + 1)) {
                return d % 2 == 0 ? OptionalLong.of(b.first() + d / 2) : OptionalLong.empty();
            }
        }
        for (Block b : TWO_BIT_BLOCKS) {
            long d = pntno - b.pntno();
            if (d >= 0 && d < 2 * (b.last() - b.first() + 1)) {
                // Only the first 8 NM points of each group of 16 exist.
                return d % 16 <= 7 ? OptionalLong.of(b.first() + d / 16 * 8 + d % 16) : OptionalLong.empty();
            }
        }
        return pntno >= 7000 && pntno <= 8192 ? OptionalLong.of(0) : OptionalLong.empty();
    }
}
