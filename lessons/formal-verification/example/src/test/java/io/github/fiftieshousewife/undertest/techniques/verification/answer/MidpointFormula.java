package io.github.fiftieshousewife.undertest.techniques.verification.answer;

import org.sosy_lab.java_smt.api.BitvectorFormula;
import org.sosy_lab.java_smt.api.BitvectorFormulaManager;

/*
 * A midpoint written by hand as a formula on 32-bit numbers, which a solver can reason about for every input. TODAYS
 * adds low and high, then halves the sum, as Java does with signed 32-bit numbers. FIXED adds half the distance from
 * low to high on to low.
 */
interface MidpointFormula {

    int BITS = 32;

    MidpointFormula TODAYS = (ints, low, high) -> ints.divide(ints.add(low, high), ints.makeBitvector(BITS, 2), true);

    MidpointFormula FIXED = (ints, low, high) ->
            ints.add(low, ints.divide(ints.subtract(high, low), ints.makeBitvector(BITS, 2), true));

    BitvectorFormula of(BitvectorFormulaManager ints, BitvectorFormula low, BitvectorFormula high);
}
