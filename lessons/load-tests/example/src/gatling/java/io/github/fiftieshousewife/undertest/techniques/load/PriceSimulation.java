package io.github.fiftieshousewife.undertest.techniques.load;

import static io.gatling.javaapi.core.CoreDsl.constantConcurrentUsers;
import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.rampConcurrentUsers;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

import io.gatling.javaapi.core.Assertion;
import io.gatling.javaapi.core.PopulationBuilder;
import io.gatling.javaapi.core.Simulation;
import java.time.Duration;

/* AFTER: a load test. Thirty shoppers ask the price service for prices at once, against the agreed limit. */
public final class PriceSimulation extends Simulation {

    public static final Assertion AGREED_LIMIT = global().responseTime().percentile(95.0).lt(200);

    private final PriceServer service = PriceServers.start();

    /** The load test, held to the agreed limit: 95 of every 100 requests answered within 200 ms. */
    public PriceSimulation() {
        setUp(shoppers(service)).assertions(AGREED_LIMIT);
    }

    /**
     * Thirty shoppers at once, each asking for the price of a tent, then pausing, for 15 seconds. They share their
     * connections, as the shop's web pages share a pool of connections to the price service.
     */
    public static PopulationBuilder shoppers(final PriceServer service) {
        return scenario("Shoppers")
                .exec(http("price of a tent").get("/prices/tent").check(status().is(200)))
                .pause(Duration.ofMillis(100))
                .injectClosed(
                        rampConcurrentUsers(0).to(30).during(Duration.ofSeconds(5)),
                        constantConcurrentUsers(30).during(Duration.ofSeconds(10)))
                .protocols(http.baseUrl("http://127.0.0.1:" + service.port()).shareConnections());
    }

    @Override
    public void after() {
        service.close();
    }
}
