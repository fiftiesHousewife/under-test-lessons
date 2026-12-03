package io.github.fiftieshousewife.undertest.lessons.video;

import java.nio.file.Files;
import java.nio.file.Path;
import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.core.util.Separators;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectWriter;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/*
 * JSON as the voice review keeps it: read into nodes that keep their keys in order, and written to files laid out as
 * Python's json module laid them out (one space an indent, "key": value), so the kept files read as before.
 */
final class Json {

    private static final ObjectMapper MAPPER = JsonMapper.builder().build();
    private static final ObjectWriter PRETTY = MAPPER.writer().with(printer());

    private Json() {
    }

    static JsonNode parse(final String text) {
        return MAPPER.readTree(text);
    }

    /* The file's JSON, or {@code otherwise} when there is no file. */
    static JsonNode read(final Path file, final JsonNode otherwise) {
        return Files.isRegularFile(file) ? parse(ReviewText.read(file)) : otherwise;
    }

    static void write(final Path file, final JsonNode json) {
        ReviewText.write(file, PRETTY.writeValueAsString(json));
    }

    static String compact(final JsonNode json) {
        return MAPPER.writeValueAsString(json);
    }

    static ObjectNode object() {
        return MAPPER.createObjectNode();
    }

    static ArrayNode array() {
        return MAPPER.createArrayNode();
    }

    /* Whether a value counts as given, as Python's truth test has it: not missing, null, false, zero or empty. */
    static boolean truthy(final JsonNode value) {
        if (absent(value)) {
            return false;
        }
        if (value.isBoolean()) {
            return value.booleanValue();
        }
        return value.isNumber() ? value.doubleValue() != 0 : filled(value);
    }

    private static boolean absent(final JsonNode value) {
        return value == null || value.isNull() || value.isMissingNode();
    }

    private static boolean filled(final JsonNode value) {
        return value.isString() ? !value.stringValue().isEmpty() : !value.isEmpty();
    }

    /* A value as text, as Python's {@code str()} gives a string or a number. */
    static String text(final JsonNode value) {
        return value.isString() ? value.stringValue() : value.toString();
    }

    /* A value that is a string, or null for anything else. */
    static String string(final JsonNode value) {
        return value != null && value.isString() ? value.stringValue() : null;
    }

    private static DefaultPrettyPrinter printer() {
        final DefaultIndenter oneSpace = new DefaultIndenter(" ", "\n");
        final Separators separators = Separators.createDefaultInstance()
                .withObjectNameValueSpacing(Separators.Spacing.AFTER)
                .withObjectEmptySeparator("")
                .withArrayEmptySeparator("");
        return new DefaultPrettyPrinter(separators).withObjectIndenter(oneSpace).withArrayIndenter(oneSpace);
    }
}
