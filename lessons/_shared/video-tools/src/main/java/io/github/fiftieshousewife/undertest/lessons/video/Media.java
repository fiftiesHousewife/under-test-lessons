package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedMap;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import io.github.fiftieshousewife.undertest.lessons.video.maps.TestMap;
import io.github.fiftieshousewife.undertest.lessons.video.maps.TestMaps;
import io.github.fiftieshousewife.undertest.lessons.video.pictures.Cast;
import io.github.fiftieshousewife.undertest.lessons.video.publish.SeriesOrder;

/* Where a lesson's deck and the files it is built from live: lessons/<id>/media/<id>.*. */
record Media(Path root, String lesson) {

    static final String SCENES = ".scenes";
    static final String MAP = ".map";

    /* The lesson named, or every lesson with a slides file when the name is "all". */
    static List<Media> lessons(final Path root, final String lesson) {
        if (!"all".equals(lesson)) {
            return List.of(new Media(root, lesson));
        }
        try (Stream<Path> folders = Files.list(root.resolve("lessons"))) {
            return folders.map(folder -> new Media(root, String.valueOf(folder.getFileName())))
                    .filter(media -> Files.isRegularFile(media.file(".slides.md")))
                    .sorted(Comparator.comparing(Media::safeLesson)).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    Path folder() {
        return root.resolve("lessons").resolve(lesson).resolve("media");
    }

    Path file(final String suffix) {
        return folder().resolve(lesson + suffix);
    }

    /* The lesson's folder with this suffix, such as its deck voice, made first if it isn't there. */
    Path madeFolder(final String suffix) {
        try {
            return Files.createDirectories(file(suffix));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    String name(final String suffix) {
        return lesson + suffix;
    }

    /* The lesson's scene file: what each scene's slide shows. */
    Path scenes() {
        return file(SCENES);
    }

    /* The lesson's slides, with shared slides from lessons/_shared/slides. */
    Slides slides() {
        return Slides.read(file(".slides.md"), sharedSlides());
    }

    /*
     * The lesson's slides as its deck shows them: each picture the person this lesson shows, handed out along the
     * series ({@link Cast}), and each diagram drawn from the lesson's test map; with no diagrams, the map isn't read.
     */
    Slides drawnSlides() {
        final Slides slides = cast(slides());
        if (slides.diagramViews().isEmpty()) {
            return slides;
        }
        final TestMap map = TestMaps.read(file(MAP));
        return new Slides(drawn(slides.intro(), map), drawn(slides.closing(), map));
    }

    /* The slides, each picture chosen for this lesson from the drawings of it there are. */
    private Slides cast(final Slides slides) {
        final List<Slide> all = Stream.concat(slides.intro().stream(), slides.closing().stream()).toList();
        final SequencedMap<String, List<String>> series = seriesPictures(root);
        series.putIfAbsent(lesson, pictures(slides));
        final List<String> chosen = Cast.choose(series, pictureFolders()).get(lesson);
        final List<Slide> pictured = IntStream.range(0, all.size()).mapToObj(i -> all.get(i).pictured(chosen.get(i)))
                .toList();
        final int intro = slides.intro().size();
        return new Slides(pictured.subList(0, intro), pictured.subList(intro, all.size()));
    }

    /*
     * Every lesson's slides' pictures, in the series' order: the catalogue's order, as the published index has it,
     * then any lesson with slides the catalogue doesn't list yet, by id.
     */
    private static SequencedMap<String, List<String>> seriesPictures(final Path root) {
        final List<String> order = new ArrayList<>(SeriesOrder.of(root,
                id -> Files.isRegularFile(new Media(root, id).file(".slides.md"))));
        lessons(root, "all").stream().map(Media::lesson).filter(id -> !order.contains(id)).forEach(order::add);
        final SequencedMap<String, List<String>> pictures = new LinkedHashMap<>();
        order.forEach(id -> pictures.put(id, pictures(new Media(root, id).slides())));
        return pictures;
    }

    /* Each slide's picture name, empty for none, in the slides' order. */
    private static List<String> pictures(final Slides slides) {
        return Stream.concat(slides.intro().stream(), slides.closing().stream())
                .map(slide -> slide.heading().picture()).toList();
    }

    private static List<Slide> drawn(final List<Slide> slides, final TestMap map) {
        return slides.stream().map(slide -> slide.heading().diagram().view().isEmpty() ? slide
                : slide.drawn(TestMaps.figure(map, slide.heading().diagram().view()))).toList();
    }

    /* Where pictures come from: the branding folder's, else those in {@code video.pictures}, then the shared ones. */
    List<Path> pictureFolders() {
        final Path shared = sharedSlides().resolve("pictures");
        final String chosen = CompanyDeck.userPictures();
        return chosen.isEmpty() ? List.of(shared) : List.of(Path.of(chosen), shared);
    }

    Path sharedSlides() {
        return root.resolve("lessons/_shared/slides");
    }

    String safeLesson() {
        return lesson.replace('\r', ' ').replace('\n', ' ');
    }
}
