package pl.jollycart.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** RFC 6266 / RFC 5987 filename encoding cases for both disposition modes. */
class ContentDispositionParityTest {
    static Stream<Arguments> filenameCases() {
        return Stream.of(
            Arguments.of(true, "report.pdf", "inline; filename=\"report.pdf\"; filename*=UTF-8''report.pdf"),
            Arguments.of(false, "report.pdf", "attachment; filename=\"report.pdf\"; filename*=UTF-8''report.pdf"),
            Arguments.of(true, "hello world.txt", "inline; filename=\"hello world.txt\"; filename*=UTF-8''hello%20world.txt"),
            Arguments.of(false, "hello world.txt", "attachment; filename=\"hello world.txt\"; filename*=UTF-8''hello%20world.txt"),
            Arguments.of(true, "żółć.txt", "inline; filename=\"____.txt\"; filename*=UTF-8''%C5%BC%C3%B3%C5%82%C4%87.txt"),
            Arguments.of(false, "żółć.txt", "attachment; filename=\"____.txt\"; filename*=UTF-8''%C5%BC%C3%B3%C5%82%C4%87.txt"),
            Arguments.of(true, "файл.txt", "inline; filename=\"____.txt\"; filename*=UTF-8''%D1%84%D0%B0%D0%B9%D0%BB.txt"),
            Arguments.of(false, "файл.txt", "attachment; filename=\"____.txt\"; filename*=UTF-8''%D1%84%D0%B0%D0%B9%D0%BB.txt"),
            Arguments.of(true, "a\"b.txt", "inline; filename=\"a_b.txt\"; filename*=UTF-8''a%22b.txt"),
            Arguments.of(false, "a\"b.txt", "attachment; filename=\"a_b.txt\"; filename*=UTF-8''a%22b.txt"),
            Arguments.of(true, "semi;colon.txt", "inline; filename=\"semi;colon.txt\"; filename*=UTF-8''semi%3Bcolon.txt"),
            Arguments.of(false, "semi;colon.txt", "attachment; filename=\"semi;colon.txt\"; filename*=UTF-8''semi%3Bcolon.txt"),
            Arguments.of(true, "plus+sign.txt", "inline; filename=\"plus+sign.txt\"; filename*=UTF-8''plus+sign.txt"),
            Arguments.of(false, "plus+sign.txt", "attachment; filename=\"plus+sign.txt\"; filename*=UTF-8''plus+sign.txt"),
            Arguments.of(true, "hash#name.txt", "inline; filename=\"hash#name.txt\"; filename*=UTF-8''hash#name.txt"),
            Arguments.of(false, "hash#name.txt", "attachment; filename=\"hash#name.txt\"; filename*=UTF-8''hash#name.txt"),
            Arguments.of(true, "emoji😀.png", "inline; filename=\"emoji_.png\"; filename*=UTF-8''emoji%F0%9F%98%80.png"),
            Arguments.of(false, "emoji😀.png", "attachment; filename=\"emoji_.png\"; filename*=UTF-8''emoji%F0%9F%98%80.png")
        );
    }

    @ParameterizedTest(name = "filename disposition case {index}")
    @MethodSource("filenameCases")
    void encodesFilenameSafely(boolean inline, String filename, String expected) {
        assertEquals(expected, ContentDisposition.of(inline, filename));
    }
}
