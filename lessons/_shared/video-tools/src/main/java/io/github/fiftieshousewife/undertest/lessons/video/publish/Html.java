package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * Text from the lesson files made safe in HTML, and a line of the catalogue's markdown written as HTML, as the
 * published pages have always been written: links, bold and italics.
 */
final class Html {

    private static final Pattern LINK = Pattern.compile("\\[([^\\]]+)\\]\\(([^)]+)\\)");
    private static final Pattern BOLD = Pattern.compile("\\*\\*([^*]+)\\*\\*");
    private static final Pattern ITALIC = Pattern.compile("(?<![\\w*])\\*([^*]+)\\*(?![\\w*])",
            Pattern.UNICODE_CHARACTER_CLASS);

    private Html() {
    }

    /* The text with &, <, >, " and ' escaped, safe in an element or an attribute. */
    static String escape(final String text) {
        return escapeText(text).replace("\"", "&quot;").replace("'", "&#x27;");
    }

    /* The text with &, < and > escaped, safe in an element. */
    static String escapeText(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /*
     * A line of markdown as HTML, escaped first: [words](address) as a link, **words** bold and *words* in italics.
     * The address is escaped again, as an attribute, so an escaped & in it reads &amp;amp;, as it always has.
     */
    static String inline(final String markdown) {
        final String linked = LINK.matcher(escapeText(markdown)).replaceAll(link -> Matcher.quoteReplacement(
                "<a href=\"" + escape(link.group(2)) + "\">" + link.group(1) + "</a>"));
        final String bold = BOLD.matcher(linked).replaceAll("<b>$1</b>");
        return ITALIC.matcher(bold).replaceAll("<i>$1</i>");
    }
}
