package io.github.fiftieshousewife.undertest.lessons.annotations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests finding the failed tests in a folder's JUnit XML results. */
class TestResultsTest {

    @TempDir
    Path folder;

    static Path result(final Path folder, final String where, final String cases) throws IOException {
        final Path file = folder.resolve(where);
        Files.createDirectories(Objects.requireNonNull(file.getParent()));
        return Files.writeString(file, "<?xml version=\"1.0\"?><testsuite>" + cases + "</testsuite>");
    }

    @Test
    void listsFailuresThenErrorsOfEachTestInPathOrder() throws IOException {
        result(folder, "b/build/test-results/test/TEST-B.xml", "<testcase classname=\"B\" name=\"one\">"
                + "<error message=\"boom\"/><failure message=\"wrong\"/></testcase>");
        result(folder, "a/build/test-results/test/TEST-A.xml", "<testcase classname=\"A\" name=\"two\"/>"
                + "<testcase name=\"three\"><failure><![CDATA[\n  expected 1\n but was 2]]><!-- c --> more"
                + "<trace/></failure></testcase>");
        assertThat(TestResults.failures(folder)).containsExactly("None > three: expected 1", "B > one: wrong",
                "B > one: boom");
    }

    @Test
    void leavesOutHiddenFoldersOtherFilesAndMissingFolders() throws IOException {
        result(folder, ".hidden/build/test-results/test/TEST-A.xml", "<testcase><failure message=\"x\"/></testcase>");
        result(folder, "a/build/test-results/test/other.xml", "<testcase><failure message=\"x\"/></testcase>");
        assertAll(
                () -> assertThat(TestResults.failures(folder)).isEmpty(),
                () -> assertThat(TestResults.failures(folder.resolve("missing"))).isEmpty(),
                () -> assertThat(TestResults.isResult(Path.of("build/test-results/test/TEST-A.xml"))).isTrue(),
                () -> assertThat(TestResults.isResult(Path.of("test-results/test/TEST-A.xml"))).isFalse());
    }

    @Test
    void failsOnAResultThatIsNotXml() throws IOException {
        result(folder, "build/test-results/test/TEST-A.xml", "");
        Files.writeString(folder.resolve("build/test-results/test/TEST-A.xml"), "not xml");
        assertThatThrownBy(() -> TestResults.failures(folder)).isInstanceOf(IOException.class);
    }
}
