package edu.course.lab08;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExecutorWarmupTest {

    @Test
    void returnsValuesInSubmissionOrder() throws Exception {
        List<Integer> actual = ExecutorWarmup.run();
        assertEquals(List.of(10, 20, 30), actual);
    }
}
