package io.github.fiftieshousewife.undertest.techniques.load.answer;

import static io.gatling.javaapi.core.CoreDsl.global;

import io.gatling.javaapi.core.Simulation;
import io.github.fiftieshousewife.undertest.techniques.load.PriceServer;
import io.github.fiftieshousewife.undertest.techniques.load.PriceServers;
import io.github.fiftieshousewife.undertest.techniques.load.PriceSimulation;

/*
 * THE EXERCISE'S ANSWER: the same shoppers, held to a second agreed limit as well: the service answers at least 150
 * requests a second. Run it against today's service with -Pcode=answer.
 */
public final class PriceAnswerSimulation extends Simulation {

    private final PriceServer service = PriceServers.start();

    /** The load test, held to both limits. */
    public PriceAnswerSimulation() {
        setUp(PriceSimulation.shoppers(service))
                .assertions(PriceSimulation.AGREED_LIMIT, global().requestsPerSec().gte(150.0));
    }

    @Override
    public void after() {
        service.close();
    }
}
