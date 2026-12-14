package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StreamWarmupTest {

    @Test
    void preparesWordsWithoutChangingInput() {
        var words = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        var before = new ArrayList<>(words);

        var result = StreamWarmup.prepareWords(words);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(before, words);
    }
}