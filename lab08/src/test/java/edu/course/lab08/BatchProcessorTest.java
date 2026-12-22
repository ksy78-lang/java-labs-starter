package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import org.junit.jupiter.api.Test;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {
    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    @Test
    void keepsResultsInOrderWhenOneTaskFails() {
        IllegalArgumentException error = new IllegalArgumentException("Некорректное число");
        List<TaskResult<Integer>> results = processor.processSequentially(
                List.of(1, 2, 3),
                input -> {
                    if (input == 2) {
                        throw error;
                    }
                    return input * 10;
                });

        assertEquals(List.of(0, 1, 2), results.stream().map(TaskResult::index).toList());
        assertEquals(10, results.get(0).value());
        assertSame(error, results.get(1).error());
        assertEquals(30, results.get(2).value());
    }

    @Test
    void handlesEmptyInput() throws InterruptedException {
        assertTrue(processor.processSequentially(List.of(), input -> input).isEmpty());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(List.of(), input -> input, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void returnsAllValuesAndLeavesInputAndExecutorWithCaller() throws Exception {
        List<Integer> original = List.of(3, 1, 2);
        List<Integer> inputs = new ArrayList<>(original);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(inputs, input -> input * 10, executor);

            assertEquals(List.of(30, 10, 20), results.stream().map(TaskResult::value).toList());
            assertEquals(original, inputs);
            assertFalse(executor.isShutdown());
            assertEquals(42, executor.submit(() -> 42).get(5, SECONDS));
        } finally {
            executor.shutdown();
        }

        assertTrue(executor.awaitTermination(5, SECONDS));
    }

    @Test
    void keepsInputOrderWhenALaterTaskFinishesFirst() throws InterruptedException {
        CountDownLatch aTaskFinished = new CountDownLatch(1);
        ExecutorService executor = new ThreadPoolExecutor(
                2, 2, 0, SECONDS, new LinkedBlockingQueue<>()) {
            @Override
            protected void afterExecute(Runnable task, Throwable error) {
                aTaskFinished.countDown();
            }
        };
        IllegalArgumentException error = new IllegalArgumentException("Некорректное число");

        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 2, 3),
                    input -> {
                        if (input == 1 && !aTaskFinished.await(5, SECONDS)) {
                            throw new IllegalStateException("Другая задача не завершилась");
                        }
                        if (input == 2) {
                            throw error;
                        }
                        return input * 10;
                    },
                    executor);

            assertEquals(List.of(0, 1, 2), results.stream().map(TaskResult::index).toList());
            assertEquals(10, results.get(0).value());
            assertSame(error, results.get(1).error());
            assertEquals(30, results.get(2).value());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void cancelsUnfinishedTasksWhenCallerIsInterrupted() throws Exception {
        CountDownLatch started = new CountDownLatch(2);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch interrupted = new CountDownLatch(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        FutureTask<List<TaskResult<Integer>>> call = new FutureTask<>(() ->
                processor.processConcurrently(List.of(1, 2), input -> {
                    started.countDown();
                    try {
                        release.await();
                        return input;
                    } catch (InterruptedException error) {
                        interrupted.countDown();
                        throw error;
                    }
                }, executor));

        Thread caller = new Thread(call);
        try {
            caller.start();
            assertTrue(started.await(5, SECONDS));
            caller.interrupt();

            ExecutionException error = assertThrows(ExecutionException.class,
                    () -> call.get(5, SECONDS));
            assertInstanceOf(InterruptedException.class, error.getCause());
            assertTrue(interrupted.await(5, SECONDS));
            assertFalse(executor.isShutdown());
        } finally {
            release.countDown();
            caller.interrupt();
            executor.shutdownNow();
        }
    }

    @Test
    void summarizesDatasetChunksAndReportsEmptyChunk() throws InterruptedException {
        List<TaskResult<DatasetBatch.Statistics>> results = DatasetBatch.process(
                List.of(new int[]{2, 4}, new int[0], new int[]{10, 20, 30}));

        assertEquals(new DatasetBatch.Statistics(6, 3.0), results.get(0).value());
        assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
        assertEquals(new DatasetBatch.Statistics(60, 20.0), results.get(2).value());
    }
}
