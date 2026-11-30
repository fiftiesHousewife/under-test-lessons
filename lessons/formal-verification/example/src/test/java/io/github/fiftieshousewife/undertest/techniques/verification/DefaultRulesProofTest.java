package io.github.fiftieshousewife.undertest.techniques.verification;

import static org.assertj.core.api.Assertions.assertThat;

import de.uka.ilkd.key.proof.io.ProblemLoaderException;
import org.junit.jupiter.api.Test;

/*
 * BEFORE: KeY proves the binary search against its contract with its default rules, under which an int is a
 * mathematical whole number and adding two never overflows. Every proof closes, today's code included.
 */
class DefaultRulesProofTest {

    @Test
    void keyProvesEveryContractWithItsDefaultRules() throws ProblemLoaderException {
        final Class<?> search = Searches.current().getClass();
        assertThat(KeyProofs.stillOpen(search, IntegerRules.KEYS_DEFAULT)).as("proofs KeY couldn't close").isEmpty();
    }
}
