package edu.course.lab08;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;

/** Учебный каркас: оба метода реализует студент в ЛР 8. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        List<TaskResult<R>> results = new ArrayList<>();
        int index = 0;

        for (T input : inputs) {
            try {
                R value = function.apply(input);
                results.add(TaskResult.success(index, value));
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Обработка прервана", error);
            } catch (Exception error) {
                results.add(TaskResult.failure(index, error));
            }

            index++;
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
        List<T> inputs,
        TaskFunction<T, R> function,
        ExecutorService executor) throws InterruptedException {
    List<Future<R>> futures = new ArrayList<>();
    List<TaskResult<R>> results = new ArrayList<>();

    try {
        for (T input : inputs) {
            if (Thread.interrupted()) {
                throw new InterruptedException();
            }

            Callable<R> task = () -> function.apply(input);
            futures.add(executor.submit(task));
        }

        for (int index = 0; index < futures.size(); index++) {
            if (Thread.interrupted()) {
                throw new InterruptedException();
            }

            try {
                R value = futures.get(index).get();
                results.add(TaskResult.success(index, value));
            } catch (ExecutionException error) {
                Throwable cause = error.getCause();
                if (cause instanceof Error fatalError) {
                    throw fatalError;
                }
                Exception taskError = cause instanceof Exception exception ? exception : error;
                results.add(TaskResult.failure(index, taskError));
            } catch (CancellationException error) {
                results.add(TaskResult.failure(index, error));
            }
        }

        return results;
    } catch (InterruptedException | RejectedExecutionException | Error error) {
        for (Future<R> future : futures) {
            if (!future.isDone()) {
                future.cancel(true);
            }
        }
        throw error;
    }
}





}
