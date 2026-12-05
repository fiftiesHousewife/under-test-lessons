package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Stream;

/** Runs a JavaScript test with Node, for the tests of the deck's and the site's scripts. */
public final class Node {

    private Node() {
    }

    /** Whether Node is on the PATH; the script tests run only where it is. */
    public static boolean installed() {
        return Arrays.stream(System.getenv().getOrDefault("PATH", "").split(File.pathSeparator))
                .anyMatch(folder -> Files.isExecutable(Path.of(folder, "node")));
    }

    /** Runs one of the tests' scripts on the deck's own script, deck.js, and returns what it printed. */
    public static String onTheDeck(final String script) {
        try {
            final Path test = Path.of(Node.class.getResource(script).toURI());
            return run(test.getParent(), test.toString(), Path.of("../slides/deck.js").toAbsolutePath().normalize()
                    .toString());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Runs Node with these arguments in the folder, and returns what it printed. */
    public static String run(final Path folder, final String... arguments) {
        return ExternalCommand.run(Stream.concat(Stream.of("node"), Arrays.stream(arguments)).toList(), folder);
    }
}
