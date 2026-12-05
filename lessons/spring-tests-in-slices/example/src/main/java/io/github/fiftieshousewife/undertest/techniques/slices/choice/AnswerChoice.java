package io.github.fiftieshousewife.undertest.techniques.slices.choice;

import io.github.fiftieshousewife.undertest.techniques.slices.DeliveryAnswers;
import io.github.fiftieshousewife.undertest.techniques.slices.fixed.DeliveryView;
import io.github.fiftieshousewife.undertest.techniques.slices.today.TodaysDeliveryView;
import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The lesson's switch: today's answer with -Pcode=today (and -Pcode=answer, the exercise's), the fixed one otherwise.
 * The application wires the answer chosen here, and the slice tests import it, so both use the same one.
 */
@Configuration(proxyBeanMethods = false)
public class AnswerChoice {

    /** The answer the application writes for each delivery. */
    @Bean
    public DeliveryAnswers deliveryAnswers() {
        return Set.of("today", "answer").contains(System.getProperty("code"))
                ? TodaysDeliveryView::of : DeliveryView::of;
    }
}
