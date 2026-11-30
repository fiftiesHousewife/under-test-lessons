package io.github.fiftieshousewife.undertest.techniques.verification.answer;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.fiftieshousewife.undertest.techniques.verification.Searches;
import io.github.fiftieshousewife.undertest.techniques.verification.answer.MidpointSolver.Indexes;
import org.junit.jupiter.api.Test;
import org.sosy_lab.common.configuration.InvalidConfigurationException;
import org.sosy_lab.java_smt.api.SolverException;

/*
 * The exercise's answer: today's midpoint, written by hand as a formula on 32-bit numbers, and a solver asked for two
 * indexes that put it outside them. The code under test then gets the solver's indexes: its midpoint must lie
 * between them. The fix, as a formula, has no such indexes at all.
 */
class MidpointCounterexampleAnswerTest {

    @Test
    void theMidpointLiesBetweenTheSolversIndexes()
            throws InvalidConfigurationException, SolverException, InterruptedException {
        final Indexes found = MidpointSolver.counterexample(MidpointFormula.TODAYS).orElseThrow();
        assertThat(Searches.current().midpoint(found.low(), found.high()))
                .as("the midpoint of %,d and %,d", found.low(), found.high())
                .isBetween(found.low(), found.high());
    }

    @Test
    void theFixedFormulaHasNoCounterexample()
            throws InvalidConfigurationException, SolverException, InterruptedException {
        assertThat(MidpointSolver.counterexample(MidpointFormula.FIXED)).as("indexes outside the fixed midpoint")
                .isEmpty();
    }
}
