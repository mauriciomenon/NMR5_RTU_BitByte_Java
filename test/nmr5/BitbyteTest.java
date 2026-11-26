package nmr5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Vectors of the Rust bitbyte.rs tests: AUDITORIA_SOSTAT.md 6.2 and 6.3, the input grammar, every block address. */
class BitbyteTest {

    private static OptionalLong some(long v) {
        return OptionalLong.of(v);
    }

    // Cases the audit vectors and the grammar below do not hold.
    @Test
    void trimmedInputsAndJavaCollision() {
        assertEquals(some(2248), Bitbyte.pntnoFromBitbyte(" 15100 "));
        assertEquals(some(15100), Bitbyte.bitbyteFromPntno("\t2248\n"));
        // Intentional, as in the Java 7.x app: two BITBYTE give the same PNTNO.
        assertEquals(some(100), Bitbyte.pntnoFromBitbyte("100"));
        assertEquals(some(100), Bitbyte.pntnoFromBitbyte("10050"));
        assertEquals(some(10050), Bitbyte.bitbyteFromPntno("100"));
        for (String text : new String[] {"1.5", " 99999 ", "99999999999999999999999"}) {
            assertTrue(Bitbyte.pntnoFromBitbyte(text).isEmpty(), text);
        }
        assertTrue(Bitbyte.bitbyteFromPntno("-5").isEmpty());
        // Pseudo point range: 0 is a result, not an error.
        assertEquals(some(0), Bitbyte.bitbyteFromPntno("7001"));
    }

    @Test
    void inputGrammar() {
        String[][] good = {{" 7 ", "7"}, {"\t+5\u00a0", "5"}, {"-0", "0"}, {"\u3000 9 \u3000", "9"},
            {"\u20078\u202f", "8"}, {"\u00857\u0085", "7"}};
        for (String[] g : good) {
            assertEquals(some(Long.parseLong(g[1])), Bitbyte.parseInput(g[0]), g[0]);
        }
        for (String text : new String[] {"\uff11\uff12", "\u0663", "\u0969", "1 2", "1_0", "1_000", "_12", "12_",
                "++1", "+-1", "--1", "1z", "", " ", "+", "\u200b7"}) {
            assertTrue(Bitbyte.parseInput(text).isEmpty(), text);
            assertTrue(Bitbyte.pntnoFromBitbyte(text).isEmpty(), text);
            assertTrue(Bitbyte.bitbyteFromPntno(text).isEmpty(), text);
        }
    }

    // AUDITORIA_SOSTAT.md 6.2 (BITBYT -> PNTNO), every row (-1 = erro).
    @Test
    void sostatVectorsBitbyteToPntno() {
        String[] vectors = {"10000 0", "10001 2", "10590 1180", "11023 2046", "11024 -1", "15000 2048", "15134 2316",
            "16023 4094", "16024 -1", "20000 4096", "20007 4103", "20008 4112", "20064 4224", "20255 4599", "20256 -1",
            "25000 4608", "25007 4615", "25008 4624", "25063 4727", "25064 4736", "25133 4869", "25143 4887",
            "25255 5111", "25256 -1", "33000 5120", "33008 5136", "33255 5623", "33256 -1", "36000 5632", "36023 5671",
            "36063 5751", "36064 5760", "36086 5798", "36087 5799", "36088 5808", "36094 5814", "36095 5815",
            "36255 6135", "36256 -1", "0 0", "1 1", "156 156", "2047 2047", "2048 -1", "9999 -1", "40000 -1",
            "66817 -1", "-1 -1", "abc -1",
            // Not in the audit table; kept from the range tests these lists replaced.
            "10100 200", "36008 5648", "2050 -1", "12000 -1"};
        for (String v : vectors) {
            String[] p = v.split(" ");
            long want = Long.parseLong(p[1]);
            assertEquals(want >= 0 ? some(want) : OptionalLong.empty(), Bitbyte.pntnoFromBitbyte(p[0]), v);
        }
        assertTrue(Bitbyte.pntnoFromBitbyte("").isEmpty());
    }

    // AUDITORIA_SOSTAT.md 6.3 (PNTNO -> BITBYT), every row (-1 = erro).
    @Test
    void sostatVectorsPntnoToBitbyte() {
        String[] vectors = {"0 10000", "2 10001", "1180 10590", "2046 11023", "1 -1", "2047 -1", "2049 -1", "4095 -1",
            "2048 15000", "2316 15134", "4094 16023", "4096 20000", "4103 20007", "4104 -1", "4112 20008", "4599 20255",
            "4600 -1", "4608 25000", "4615 25007", "4616 -1", "4624 25008", "4727 25063", "4728 -1", "4736 25064",
            "4869 25133", "4887 25143", "5111 25255", "5112 -1", "5120 33000", "5127 33007", "5128 -1", "5136 33008",
            "5623 33255", "5632 36000", "5671 36023", "5751 36063", "5752 -1", "5760 36064", "5798 36086",
            "5799 36087", "5808 36088", "5814 36094", "5815 36095", "5816 -1", "6135 36255", "6136 -1", "6144 -1",
            "6999 -1", "8193 -1",
            // Not in the audit table; kept from the range tests these lists replaced.
            "200 10100", "5648 36008", "4607 -1", "9000 -1"};
        for (String v : vectors) {
            String[] p = v.split(" ");
            long want = Long.parseLong(p[1]);
            assertEquals(want >= 0 ? some(want) : OptionalLong.empty(), Bitbyte.bitbyteFromPntno(p[0]), v);
        }
        for (String pntno : new String[] {"7000", "7934", "8192"}) {
            assertEquals(some(0), Bitbyte.bitbyteFromPntno(pntno), pntno);
        }
    }

    // Each written equation, with d = BITBYTE - S_F, gives the converter's answer at both ends; S_F is the start of
    // the BITBYTE range and the PNTNO range written next to it is what those ends give.
    @Test
    void writtenRulesMatchTheConverter() {
        for (List<String> row : Bitbyte.RANGES.subList(0, 7)) {
            String[] bitbyte = row.get(2).split("-");
            String[] pntno = row.get(3).split("-");
            String rule = row.get(Bitbyte.EQUATION);
            boolean usesD = rule.contains("d");
            assertEquals(row.get(1).isEmpty(), !usesD, row.get(0));
            if (usesD) {
                assertEquals(row.get(1), bitbyte[0], row.get(0));
            }
            long first = Long.parseLong(rule.replaceAll("^\\D*(\\d*).*", "0$1"));
            for (int end = 0; end < 2; end++) {
                long b = Long.parseLong(bitbyte[end]);
                long d = b - Long.parseLong(bitbyte[0]);
                long got = rule.contains("div") ? first + 16 * (d / 8) + d % 8
                    : rule.contains("2\u00b7d") ? (rule.contains("+") ? first : 0) + 2 * d : b;
                assertEquals(some(got), Bitbyte.pntnoFromBitbyte(Long.toString(b)), row.get(0) + " " + b);
                assertEquals(Long.parseLong(pntno[end]), got, row.get(0) + " " + b);
            }
        }
    }

    @Test
    void roundTripOfEveryBlockAddress() {
        int count = 0;
        for (List<Bitbyte.Block> blocks : List.of(Bitbyte.ONE_BIT_BLOCKS, Bitbyte.TWO_BIT_BLOCKS)) {
            for (Bitbyte.Block b : blocks) {
                for (long x = b.first(); x <= b.last(); x++) {
                    long pntno = Bitbyte.pntnoFromBitbyte(Long.toString(x)).orElseThrow();
                    assertEquals(some(x), Bitbyte.bitbyteFromPntno(Long.toString(pntno)), Long.toString(x));
                    count++;
                }
            }
        }
        assertEquals(3072, count);
    }

    // No visible text says "PTNO" or "BitByte" (the app name "NMR5 RTU BitByte" is the only exception), no lecturing
    // hint nor "->" arrow in a string of the app (REGRA_VISUAL.md), and the converter labels are the Rust ones.
    @Test
    void visibleTextsUseTheDatabaseNames() throws IOException {
        assertEquals("BITBYTE \u2192 PNTNO", Bitbyte.DIRECTIONS.get(0).label());
        assertEquals("PNTNO \u2192 BITBYTE", Bitbyte.DIRECTIONS.get(1).label());
        assertEquals("Entrada inv\u00e1lida.", Bitbyte.INVALID_INPUT);
        String[] hints = {"recalcula", "verifique", "confira", "lembre", "Com/sem", "clique", "Copyright", "eng.", "->",
            "eng = "};
        List<String> literals = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/nmr5"))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                // Without the quote char literal and escaped quotes, every other piece is a string literal.
                String source = Files.readString(file, StandardCharsets.UTF_8).replace("'\"'", "").replace("\\\"", "");
                String[] parts = source.split("\"");
                for (int i = 1; i < parts.length; i += 2) {
                    literals.add(parts[i]);
                }
            }
        }
        assertTrue(literals.size() > 100, "literals read: " + literals.size());
        for (String literal : literals) {
            String text = literal.replace("NMR5 RTU BitByte", "").replace("NMR5_RTU_BitByte", "");
            assertFalse(text.contains("PTNO") || text.contains("BitByte"), literal);
            assertFalse(text.replace("BITBYTE", "").contains("BITBYT"), literal);
            for (String hint : hints) {
                assertFalse(text.contains(hint), literal);
            }
        }
    }
}
