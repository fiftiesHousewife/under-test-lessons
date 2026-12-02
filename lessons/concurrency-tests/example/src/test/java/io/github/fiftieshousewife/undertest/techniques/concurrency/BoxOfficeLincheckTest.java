package io.github.fiftieshousewife.undertest.techniques.concurrency;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.jetbrains.lincheck.Lincheck;
import org.jetbrains.lincheck.LincheckSettings;
import org.jetbrains.lincheck.LincheckSettings.ScenarioGeneration;
import org.jetbrains.lincheck.LincheckSettings.TestingStrategy.ModelChecking;
import org.jetbrains.lincheck.datastructures.Operation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/*
 * AFTER: a Lincheck test. It names the box office's operations, and nothing else: no threads, no expected results.
 * Lincheck calls them from two threads in many orders, switching threads between the steps inside them, and throws if
 * a set of results couldn't come from the same calls made one at a time. With one seat left, two customers can't both
 * get it.
 */
@ExtendWith(ShortLincheckFailures.class)
public class BoxOfficeLincheckTest {

    private final BoxOffice office = BoxOffices.withSeats(1);

    @Operation
    public boolean reserve() {
        return office.reserve();
    }

    @Operation
    public int seatsLeft() {
        return office.seatsLeft();
    }

    @Test
    void customersBookingTogetherNeverShareASeat() {
        assertDoesNotThrow(() -> Lincheck.runConcurrentTest(settings(), getClass()));
    }

    /** Model checking, and ten random mixes of calls, with no calls made before the threads start. */
    public static LincheckSettings settings() {
        return new LincheckSettings()
                .strategy(new ModelChecking())
                .scenarioGeneration(new ScenarioGeneration().randomScenarios(10).operationsBefore(0));
    }
}
