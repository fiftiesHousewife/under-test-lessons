package io.github.fiftieshousewife.undertest.techniques.verification;

import static org.assertj.core.api.Assertions.assertThat;

import de.uka.ilkd.key.proof.io.ProblemLoaderException;
import org.junit.jupiter.api.Test;

/*
 * AFTER: KeY proves the binary search against the same contract with Java's own rules for int, 32 bits that wrap
 * round to a negative number past the largest. Today's midpoint can't be proved, and the fix is.
 */
class JavaRulesProofTest {

    @Test
    void keyProvesEveryContractWithJavasIntegerRules() throws ProblemLoaderException {
        final Class<?> search = Searches.current().getClass();
        assertThat(KeyProofs.stillOpen(search, IntegerRules.JAVAS)).as("proofs KeY couldn't close").isEmpty();
    }
}
