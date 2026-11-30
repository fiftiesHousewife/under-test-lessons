package io.github.fiftieshousewife.undertest.lessons.video.publish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;

/* Tests escaping text from the lesson files, and the catalogue's markdown written as HTML. */
class HtmlTest {

    @Test
    void escapesTextForAnElementOrAnAttribute() {
        assertAll(
                () -> assertThat(Html.escape("<a & \"b\" 'c'>"))
                        .isEqualTo("&lt;a &amp; &quot;b&quot; &#x27;c&#x27;&gt;"),
                () -> assertThat(Html.escapeText("<a & \"b\">")).isEqualTo("&lt;a &amp; \"b\"&gt;"));
    }

    @Test
    void writesLinksBoldAndItalics() {
        assertThat(Html.inline("**Tools:** [JUnit](https://junit.org/?a=1&b=2), *a book* and snake_case*x*"))
                .isEqualTo("<b>Tools:</b> <a href=\"https://junit.org/?a=1&amp;amp;b=2\">JUnit</a>, <i>a book</i>"
                        + " and snake_case*x*");
    }

    @Test
    void escapesMarkupInTheMarkdown() {
        assertThat(Html.inline("<script> & $1 \\")).isEqualTo("&lt;script&gt; &amp; $1 \\");
    }
}
