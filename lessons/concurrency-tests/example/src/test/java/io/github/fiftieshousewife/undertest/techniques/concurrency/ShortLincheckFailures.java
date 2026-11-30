package io.github.fiftieshousewife.undertest.techniques.concurrency;

import org.jetbrains.lincheck.LincheckAssertionError;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;

/**
 * Keeps a Lincheck failure to what fits on a screen: the results no one-at-a-time order could give, and the
 * interleaving that led to them. Lincheck's detailed trace, which repeats the interleaving with each step's file and
 * line, stays in the test report, in the failure's cause.
 */
public final class ShortLincheckFailures implements TestExecutionExceptionHandler {

    private static final String DETAILED_TRACE = "Detailed trace:";

    @Override
    public void handleTestExecutionException(final ExtensionContext context, final Throwable thrown) throws Throwable {
        for (Throwable cause = thrown; cause != null; cause = cause.getCause()) {
            if (cause instanceof LincheckAssertionError) {
                throw new AssertionError(shortened(cause.getMessage()), cause);
            }
        }
        throw thrown;
    }

    // The failure's message up to Lincheck's detailed trace.
    private static String shortened(final String message) {
        final int detail = message.indexOf(DETAILED_TRACE);
        return detail < 0 ? message : message.substring(0, detail).stripTrailing();
    }
}
