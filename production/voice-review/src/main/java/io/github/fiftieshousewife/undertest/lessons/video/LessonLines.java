package io.github.fiftieshousewife.undertest.lessons.video;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tools.jackson.databind.node.ObjectNode;

/*
 * Every sentence a lesson's deck says, in the deck's order (opening slides, the scenes, closing slides), each under its
 * slide's title or its scene's number, and named by its words ({@link #id}), so a saved answer stays with its sentence
 * when lines move around it.
 */
final class LessonLines {

    private static final Pattern TRAILING_STOPS = Pattern.compile("[. ]+$");
    private static final Pattern PAUSE = Pattern.compile("\\[pause \\d+m?s\\]\\s*", Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern SENTENCE_END = Pattern.compile("(?<=[.?!])\\s+(?=[A-Z0-9\"])",
            Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern SLIDE_HEADING = Pattern.compile("^## ", Pattern.MULTILINE);
    private static final int ID_LENGTH = 10;

    /* A paragraph of narration, under the title the page shows above it. */
    private record Paragraph(String title, String text) {
    }

    private LessonLines() {
    }

    static List<ObjectNode> items(final Path root, final String lesson) {
        final List<Paragraph> opening = new ArrayList<>();
        final List<Paragraph> closing = new ArrayList<>();
        Arrays.stream(SLIDE_HEADING.split(ReviewText.read(LessonParagraphs.slides(root, lesson)), -1)).skip(1)
                .forEach(block -> slide(block, opening, closing));
        final List<Paragraph> paragraphs = new ArrayList<>(opening);
        paragraphs.addAll(scenes(LessonParagraphs.scenes(root, lesson)));
        paragraphs.addAll(closing);
        return sentences(lesson, paragraphs);
    }

    /* A sentence without its pauses, as the page and the decks' sentences are compared. */
    static String plain(final String sentence) {
        return ReviewText.flat(PAUSE.matcher(sentence).replaceAll(""));
    }

    @SuppressFBWarnings(value = "WEAK_MESSAGE_DIGEST_SHA1",
            justification = "Names a line by its words, as the saved answers already name them; nothing secret")
    static String id(final String lesson, final String sentence) {
        try {
            final byte[] hash = MessageDigest.getInstance("SHA-1").digest(sentence.getBytes(StandardCharsets.UTF_8));
            return lesson + ":" + HexFormat.of().formatHex(hash).substring(0, ID_LENGTH);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /* A slide's spoken paragraph, if it has one, under its title, kept with the closing slides or the others. */
    private static void slide(final String block, final List<Paragraph> opening, final List<Paragraph> closing) {
        final String heading = block.split("\n", 2)[0];
        final int colon = heading.indexOf(':');
        final String kind = colon < 0 ? heading : heading.substring(0, colon);
        final String title = colon < 0 ? "" : heading.substring(colon + 1).strip();
        final Matcher said = LessonParagraphs.SAY.matcher(block);
        if (said.find()) {
            ("closing".equals(kind.strip()) ? closing : opening).add(new Paragraph(title, said.group(2)));
        }
    }

    private static List<Paragraph> scenes(final Path narration) {
        final List<Paragraph> scenes = new ArrayList<>();
        if (Files.exists(narration)) {
            final Matcher scene = LessonParagraphs.SCENE.matcher(ReviewText.read(narration));
            while (scene.find()) {
                final String title = TRAILING_STOPS.matcher(scene.group(1)).replaceAll("");
                scenes.add(new Paragraph("Scene " + title, scene.group(2)));
            }
        }
        return scenes;
    }

    private static List<ObjectNode> sentences(final String lesson, final List<Paragraph> paragraphs) {
        final List<ObjectNode> found = new ArrayList<>();
        final Map<String, Integer> seen = new HashMap<>();
        paragraphs.forEach(paragraph -> {
            final String flat = PAUSE.matcher(ReviewText.flat(paragraph.text())).replaceAll("").strip();
            for (final String sentence : SENTENCE_END.split(flat)) {
                final String key = id(lesson, plain(sentence));
                final int times = seen.merge(key, 1, Integer::sum);
                found.add(Json.object().put("id", times == 1 ? key : key + "-" + times)
                        .put("group", paragraph.title()).put("phrase", "").put("sentence", sentence)
                        .put("lesson", lesson));
            }
        });
        return found;
    }
}
