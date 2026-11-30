package io.github.fiftieshousewife.undertest.lessons.video.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;

/* Tests the JSON a cast is written in. */
class JsonTest {

    @Test
    void escapesEverythingOutsidePrintableAscii() {
        assertAll(
                () -> assertThat(Json.string("a \"b\" \\ \n\r\t\b\f")).isEqualTo(
                        "\"a \\\"b\\\" \\\\ \\n\\r\\t\\b\\f\""),
                () -> assertThat(Json.string("\u001b[1m\u007f é 𝄞")).isEqualTo(
                        "\"\\u001b[1m\\u007f \\u00e9 \\ud834\\udd1e\""));
    }

    @Test
    void writesNumbersInTheirShortestFormWithADecimal() {
        assertAll(
                () -> assertThat(Json.number(0.0)).isEqualTo("0.0"),
                () -> assertThat(Json.number(1.0)).isEqualTo("1.0"),
                () -> assertThat(Json.number(1.15)).isEqualTo("1.15"),
                () -> assertThat(Json.number(12_345_678.5)).isEqualTo("12345678.5"),
                () -> assertThat(Json.number(1.0e7)).isEqualTo("10000000.0"));
    }

    @Test
    void roundsToAThousandthHalfToEvenOnTheExactValue() {
        assertAll(
                () -> assertThat(Json.thousandths(0.0625)).isEqualTo(0.062),
                () -> assertThat(Json.thousandths(1.0 + 0.15 * 3 + 0.01 * 4)).isEqualTo(1.49),
                () -> assertThat(Json.thousandths(4.95851)).isEqualTo(4.959));
    }
}
