package io.github.fiftieshousewife.undertest.techniques.testdata;

import io.github.fiftieshousewife.undertest.techniques.testdata.fixed.FixedDispatch;
import io.github.fiftieshousewife.undertest.techniques.testdata.today.TodaysDispatch;

/** The dispatch the tests check: today's with -Pcode=today or -Pcode=answer, otherwise the fix. */
public final class Dispatches {

    private Dispatches() {
    }

    /** The dispatch chosen by the lesson's switch. */
    public static Dispatch chosen() {
        final String code = System.getProperty("code", "fixed");
        return "fixed".equals(code) ? new FixedDispatch() : new TodaysDispatch();
    }
}
