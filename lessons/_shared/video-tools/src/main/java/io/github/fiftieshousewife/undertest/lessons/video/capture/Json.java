package io.github.fiftieshousewife.undertest.lessons.video.capture;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;

/*
 * The JSON a cast is written in, character for character as the capture step has always written it: strings in double
 * quotes with every character outside printable ASCII escaped (\n, \r, \t, \b and \f by name, the rest as backslash,
 * u and four lowercase hex digits), and numbers in the shortest form that reads back as the same number, with at least
 * one decimal.
 */
final class Json {

    private static final int SCALE = 3;
    private static final Map<Character, String> NAMED = Map.of('"', "\\\"", '\\', "\\\\", '\n', "\\n", '\r', "\\r",
            '\t', "\\t", '\b', "\\b", '\f', "\\f");

    private Json() {
    }

    static String string(final String text) {
        final StringBuilder json = new StringBuilder(text.length() + 2).append('"');
        for (int i = 0; i < text.length(); i++) {
            json.append(escaped(text.charAt(i)));
        }
        return json.append('"').toString();
    }

    private static String escaped(final char c) {
        final String named = NAMED.get(c);
        if (named != null) {
            return named;
        }
        return c >= ' ' && c <= '~' ? String.valueOf(c) : String.format(Locale.ROOT, "\\u%04x", (int) c);
    }

    /* A number of seconds as JSON: 0.0, 1.0, 1.15. */
    static String number(final double value) {
        if (value == 0) {
            return "0.0";
        }
        final String plain = new BigDecimal(Double.toString(value)).toPlainString();
        return plain.contains(".") ? plain : plain + ".0";
    }

    /* The number rounded to a thousandth, half to even on its exact value, as the nearest double. */
    static double thousandths(final double value) {
        return Double.parseDouble(new BigDecimal(value).setScale(SCALE, RoundingMode.HALF_EVEN).toPlainString());
    }
}
