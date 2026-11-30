package io.github.fiftieshousewife.undertest.techniques.verification.answer;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;
import org.sosy_lab.common.ShutdownNotifier;
import org.sosy_lab.common.configuration.Configuration;
import org.sosy_lab.common.configuration.InvalidConfigurationException;
import org.sosy_lab.common.log.LogManager;
import org.sosy_lab.java_smt.SolverContextFactory;
import org.sosy_lab.java_smt.SolverContextFactory.Solvers;
import org.sosy_lab.java_smt.api.BitvectorFormula;
import org.sosy_lab.java_smt.api.BitvectorFormulaManager;
import org.sosy_lab.java_smt.api.BooleanFormula;
import org.sosy_lab.java_smt.api.FormulaManager;
import org.sosy_lab.java_smt.api.Model;
import org.sosy_lab.java_smt.api.ProverEnvironment;
import org.sosy_lab.java_smt.api.SolverContext;
import org.sosy_lab.java_smt.api.SolverContext.ProverOptions;
import org.sosy_lab.java_smt.api.SolverException;

/*
 * Asks Princess, a solver written in Scala that needs no native code, through JavaSMT, for two indexes, neither
 * negative and low no more than high, whose midpoint falls outside them. No answer means there are none, for any int.
 */
final class MidpointSolver {

    private MidpointSolver() {
    }

    static Optional<Indexes> counterexample(final MidpointFormula midpoint)
            throws InvalidConfigurationException, SolverException, InterruptedException {
        try (SolverContext solver = princess();
             ProverEnvironment prover = solver.newProverEnvironment(ProverOptions.GENERATE_MODELS)) {
            final FormulaManager formulas = solver.getFormulaManager();
            final BitvectorFormulaManager ints = formulas.getBitvectorFormulaManager();
            final BitvectorFormula low = ints.makeVariable(MidpointFormula.BITS, "low");
            final BitvectorFormula high = ints.makeVariable(MidpointFormula.BITS, "high");
            prover.addConstraint(inOrder(formulas, ints.makeBitvector(MidpointFormula.BITS, 0), low, high));
            final BitvectorFormula mid = midpoint.of(ints, low, high);
            prover.addConstraint(formulas.getBooleanFormulaManager().not(inOrder(formulas, low, mid, high)));
            if (prover.isUnsat()) {
                return Optional.empty();
            }
            try (Model model = prover.getModel()) {
                return Optional.of(new Indexes(valueOf(model, low), valueOf(model, high)));
            }
        }
    }

    private static SolverContext princess() throws InvalidConfigurationException {
        return SolverContextFactory.createSolverContext(Configuration.defaultConfiguration(),
                LogManager.createNullLogManager(), ShutdownNotifier.createDummy(), Solvers.PRINCESS);
    }

    // Each value no more than the next, as signed 32-bit numbers.
    private static BooleanFormula inOrder(final FormulaManager formulas, final BitvectorFormula... values) {
        final BitvectorFormulaManager ints = formulas.getBitvectorFormulaManager();
        return formulas.getBooleanFormulaManager().and(IntStream.range(1, values.length)
                .mapToObj(next -> ints.lessOrEquals(values[next - 1], values[next], true)).toList());
    }

    private static int valueOf(final Model model, final BitvectorFormula variable) {
        return Objects.requireNonNull(model.evaluate(variable), "the solver's value").intValue();
    }

    // Two indexes into an array, the lower first.
    record Indexes(int low, int high) {
    }
}
