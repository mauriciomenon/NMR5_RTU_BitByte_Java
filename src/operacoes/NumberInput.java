package operacoes;

import java.util.regex.Pattern;

/**
 * Input grammar of every numeric field (same in the Python and C++ apps): Unicode whitespace around the text is
 * dropped, then an optional sign and ASCII digits only. Each parser returns null for text outside the grammar.
 */
public final class NumberInput {

    // [0-9] and not \d or Character.isDigit: Integer.parseInt alone accepts fullwidth and Arabic-Indic digits.
    private static final Pattern INTEGER = Pattern.compile("[+-]?[0-9]+");
    private static final Pattern DECIMAL = Pattern.compile("[+-]?([0-9]+[.,]?[0-9]*|[.,][0-9]+)");
    private static final Pattern HEX = Pattern.compile("[+-]?(0[xX])?[0-9a-fA-F]+");

    private NumberInput() {
    }

    /** Removes leading and trailing whitespace of any Unicode kind (String.trim keeps NBSP and U+3000). */
    public static String strip(String text) {
        if (text == null) {
            return "";
        }
        int start = 0;
        int end = text.length();
        while (start < end && isSpace(text.charAt(start))) {
            start++;
        }
        while (end > start && isSpace(text.charAt(end - 1))) {
            end--;
        }
        return text.substring(start, end);
    }

    private static boolean isSpace(char c) {
        // isWhitespace leaves out the no-break spaces (U+00A0, U+2007, U+202F); isSpaceChar leaves out tab and newline.
        return Character.isWhitespace(c) || Character.isSpaceChar(c);
    }

    /** Integer that fits an int, or null. */
    public static Integer parseInteger(String text) {
        String value = strip(text);
        if (!INTEGER.matcher(value).matches()) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException overflow) {
            return null;
        }
    }

    /** Decimal with '.' or ',' as separator, or null. Text with too many digits returns an infinite value. */
    public static Double parseDecimal(String text) {
        String value = strip(text);
        if (!DECIMAL.matcher(value).matches()) {
            return null;
        }
        return Double.valueOf(value.replace(',', '.'));
    }

    /** Hexadecimal integer with optional 0x prefix that fits an int, or null. */
    public static Integer parseHex(String text) {
        String value = strip(text);
        if (!HEX.matcher(value).matches()) {
            return null;
        }
        try {
            return Integer.valueOf(value.replaceFirst("0[xX]", ""), 16);
        } catch (NumberFormatException overflow) {
            return null;
        }
    }
}
