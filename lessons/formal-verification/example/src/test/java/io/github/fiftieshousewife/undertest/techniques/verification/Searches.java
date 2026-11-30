package io.github.fiftieshousewife.undertest.techniques.verification;

import io.github.fiftieshousewife.undertest.techniques.verification.fixed.FixedBinarySearch;
import io.github.fiftieshousewife.undertest.techniques.verification.today.TodaysBinarySearch;
import java.util.Set;

/**
 * The binary search the tests check and KeY proves: the fixed one, or today's with -Pcode=today, and with
 * -Pcode=answer, which runs the exercise's answer against today's code.
 */
public final class Searches {

    private Searches() {
    }

    public static BinarySearch current() {
        final boolean today = Set.of("today", "answer").contains(System.getProperty("code"));
        return today ? new TodaysBinarySearch() : new FixedBinarySearch();
    }
}
