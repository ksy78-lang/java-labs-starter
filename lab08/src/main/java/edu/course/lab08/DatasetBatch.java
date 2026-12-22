package edu.course.lab08;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DatasetBatch {

    public record Statistics(long sum, double mean) {}

    public static List<TaskResult<Statistics>> process(List<int[]> chunks)
            throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            BatchProcessor<int[], Statistics> processor = new BatchProcessor<>();
            return processor.processConcurrently(chunks, DatasetBatch::summarize, executor);
        } finally {
            executor.shutdown();
        }
    }

    private static Statistics summarize(int[] chunk) {
        if (chunk == null || chunk.length == 0) {
            throw new IllegalArgumentException("Часть набора данных пуста");
        }

        long sum = 0;
        for (int value : chunk) {
            sum += value;
        }
        return new Statistics(sum, (double) sum / chunk.length);
    }
}
