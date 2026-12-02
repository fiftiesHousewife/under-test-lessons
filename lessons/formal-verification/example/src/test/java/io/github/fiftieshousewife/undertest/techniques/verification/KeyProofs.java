package io.github.fiftieshousewife.undertest.techniques.verification;

import de.uka.ilkd.key.control.KeYEnvironment;
import de.uka.ilkd.key.java.ast.abstraction.KeYJavaType;
import de.uka.ilkd.key.proof.Proof;
import de.uka.ilkd.key.proof.init.ProofInputException;
import de.uka.ilkd.key.proof.io.ProblemLoaderException;
import de.uka.ilkd.key.settings.ChoiceSettings;
import de.uka.ilkd.key.settings.ProofSettings;
import de.uka.ilkd.key.speclang.Contract;
import de.uka.ilkd.key.strategy.StrategyProperties;
import de.uka.ilkd.key.util.MiscTools;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/*
 * Proves every JML contract of one class with KeY, without its windows, as KeY's own example program does, and names
 * each method whose proof KeY couldn't close. KeY reads the lesson's source folder, and proves each method on its
 * own, trusting the contracts of the methods it calls.
 */
final class KeyProofs {

    private static final Path SOURCES = Path.of(System.getProperty("sources"));
    private static final int MOST_STEPS = 10_000;

    private KeyProofs() {
    }

    // The methods of the type whose proofs stay open under the rules, by name: none when every one is proved.
    static List<String> stillOpen(final Class<?> type, final IntegerRules rules) throws ProblemLoaderException {
        useRules(rules);
        final KeYEnvironment<?> key = KeYEnvironment.load(SOURCES);
        try {
            return contractsOf(key, type).stream().filter(contract -> !proved(key, contract))
                    .map(contract -> type.getSimpleName() + "." + methodOf(contract)).toList();
        } finally {
            key.dispose();
        }
    }

    private static void useRules(final IntegerRules rules) throws ProblemLoaderException {
        if (!ProofSettings.isChoiceSettingInitialised()) {
            KeYEnvironment.load(SOURCES).dispose();
        }
        final ChoiceSettings settings = ProofSettings.DEFAULT_SETTINGS.getChoiceSettings();
        final Map<String, String> choices = MiscTools.getDefaultTacletOptions();
        choices.putAll(rules.choices());
        settings.setDefaultChoices(choices);
    }

    private static List<Contract> contractsOf(final KeYEnvironment<?> key, final Class<?> type) {
        final KeYJavaType keyType = key.getJavaInfo().getKeYJavaType(type.getName());
        return key.getSpecificationRepository().getContractTargets(keyType).stream()
                .flatMap(target -> key.getSpecificationRepository().getContracts(keyType, target).stream())
                .sorted(Comparator.comparing(Contract::getName)).toList();
    }

    private static String methodOf(final Contract contract) {
        final String target = contract.getTarget().name().toString();
        return target.substring(target.indexOf("::") + 2);
    }

    private static boolean proved(final KeYEnvironment<?> key, final Contract contract) {
        final Proof proof;
        try {
            proof = key.createProof(contract.createProofObl(key.getInitConfig(), contract));
        } catch (ProofInputException e) {
            throw new IllegalStateException("KeY couldn't set out the proof of " + methodOf(contract), e);
        }
        try {
            useStrategy(proof);
            key.getProofControl().startAndWaitForAutoMode(proof);
            return proof.openGoals().isEmpty();
        } finally {
            proof.dispose();
        }
    }

    private static void useStrategy(final Proof proof) {
        final StrategyProperties strategy =
                proof.getSettings().getStrategySettings().getActiveStrategyProperties();
        strategy.setProperty(StrategyProperties.METHOD_OPTIONS_KEY, StrategyProperties.METHOD_CONTRACT);
        strategy.setProperty(StrategyProperties.DEP_OPTIONS_KEY, StrategyProperties.DEP_ON);
        strategy.setProperty(StrategyProperties.QUERY_OPTIONS_KEY, StrategyProperties.QUERY_ON);
        strategy.setProperty(StrategyProperties.NON_LIN_ARITH_OPTIONS_KEY, StrategyProperties.NON_LIN_ARITH_DEF_OPS);
        strategy.setProperty(StrategyProperties.STOPMODE_OPTIONS_KEY, StrategyProperties.STOPMODE_NONCLOSE);
        proof.getSettings().getStrategySettings().setActiveStrategyProperties(strategy);
        proof.getSettings().getStrategySettings().setMaxSteps(MOST_STEPS);
        proof.setActiveStrategy(proof.getServices().getProfile().getDefaultStrategyFactory().create(proof, strategy));
    }
}
