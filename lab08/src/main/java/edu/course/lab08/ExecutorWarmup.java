package edu.course.lab08;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ExecutorWarmup {
    public static List<Integer> run() throws InterruptedException, ExecutionException {
        Callable<Integer> first = () -> 10;
        Callable<Integer> second = () -> 20;
        Callable<Integer> third = () -> 30;

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<Integer> firstFuture = executor.submit(first);
            Future<Integer> secondFuture = executor.submit(second);
            Future<Integer> thirdFuture = executor.submit(third);
            return List.of(firstFuture.get(), secondFuture.get(), thirdFuture.get());
        } finally {
            executor.shutdown();
        }
    }
}
