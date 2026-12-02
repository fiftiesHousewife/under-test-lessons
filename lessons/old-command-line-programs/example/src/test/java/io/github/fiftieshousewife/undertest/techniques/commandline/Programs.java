package io.github.fiftieshousewife.undertest.techniques.commandline;

import io.github.fiftieshousewife.undertest.techniques.commandline.fixed.PaymentImport;
import io.github.fiftieshousewife.undertest.techniques.commandline.today.TodaysPaymentImport;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.function.Executable;
import uk.org.webcompere.systemstubs.stream.SystemOut;

/** The program the tests run: the one given its exit, or today's with -Pcode=today (and -Pcode=answer). */
public final class Programs {

    private Programs() {
    }

    /**
     * Today's program has nowhere to take the exit, and prints to System.out, which System Stubs captures. When it
     * returns, its process would end with 0, so that is the exit recorded; on an error it calls System.exit itself.
     * The fixed one is given the same captured output to print to.
     */
    public static Executable paymentImport(final SystemOut output, final IntConsumer exit) {
        if (Set.of("today", "answer").contains(System.getProperty("code"))) {
            return () -> {
                TodaysPaymentImport.main(new String[0]);
                exit.accept(0);
            };
        }
        final PrintStream screen = new PrintStream(output.getOutputStream(), true, StandardCharsets.UTF_8);
        return new PaymentImport(screen::println, exit)::run;
    }
}
