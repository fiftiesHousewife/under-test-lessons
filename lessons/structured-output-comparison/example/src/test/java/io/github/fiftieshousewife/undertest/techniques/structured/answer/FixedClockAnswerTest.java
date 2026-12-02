package io.github.fiftieshousewife.undertest.techniques.structured.answer;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;

import io.github.fiftieshousewife.undertest.techniques.structured.Summaries;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/*
 * THE EXERCISE'S ANSWER: the time comes from a clock, so a test can give the summary a stopped clock and check the
 * time exactly, instead of accepting any text. Only the id, which is new on every run, stays a placeholder. Run it
 * against today's summary with {@code -Pcode=answer}: beside the total, it finds what CompareJsonTest can't, that
 * today's summary ignores its clock and writes the machine's own time.
 */
class FixedClockAnswerTest {

    private static final Clock STOPPED = Clock.fixed(Instant.parse("2026-03-01T09:30:00Z"), ZoneOffset.UTC);

    @Test
    void summaryHasTheTimeFromItsClock() {
        assertThatJson(Summaries.summary(STOPPED).json(Summaries.ORDER))
                .isEqualTo("""
                        {
                          "lines": [
                            {"item": "Tea", "pricePence": 250, "quantity": 4},
                            {"item": "Biscuits", "pricePence": 120, "quantity": 1}
                          ],
                          "totalPence": 1120,
                          "id": "${json-unit.any-string}",
                          "generatedAt": "2026-03-01T09:30:00Z"
                        }
                        """);
    }
}
