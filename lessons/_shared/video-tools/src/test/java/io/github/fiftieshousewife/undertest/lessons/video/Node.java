package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.File;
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

    /** Runs Node with these arguments in the folder, and returns what it printed. */
    public static String run(final Path folder, final String... arguments) {
        return ExternalCommand.run(Stream.concat(Stream.of("node"), Arrays.stream(arguments)).toList(), folder);
    }
}
