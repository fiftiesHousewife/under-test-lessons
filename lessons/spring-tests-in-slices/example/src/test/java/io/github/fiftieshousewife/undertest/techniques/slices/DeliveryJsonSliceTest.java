package io.github.fiftieshousewife.undertest.techniques.slices;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.fiftieshousewife.undertest.techniques.slices.choice.AnswerChoice;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.context.annotation.Import;

/*
 * AFTER: the JSON slice. Only Jackson starts, set up as the application sets it up, with the application's own choice
 * of answer. It checks the JSON written for one delivery, field by field, as the service's description gives it. The
 * tester takes Object, so Jackson writes the record the answer really is.
 */
@JsonTest
@Import(AnswerChoice.class)
class DeliveryJsonSliceTest {

    @Autowired
    private JacksonTester<Object> json;

    @Autowired
    private DeliveryAnswers answers;

    @Test
    void writesTheFieldsTheDescriptionPromises() throws IOException {
        final DeliveryAnswer answer = answers.answer(ExampleDeliveries.ovenGloves(), "At the depot");

        assertThat(json.write(answer)).isStrictlyEqualToJson("""
                {"reference": "D-1001", "dueOn": "2026-11-23", "tracking": "At the depot"}""");
    }
}
