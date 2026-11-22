
// 33-MultithreadedCounter.java
// Author: Furkan Yavuz Genç
// Description: A multithreaded counter application that allows multiple
// threads to increment and decrement a shared counter safely.

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

class SharedCounter {

    private int count = 0;

    // Increment the counter safely.
    public synchronized void increment() {
        count++;
    }

    // Decrement the counter safely.
    public synchronized void decrement() {
        count--;
    }

    // Get the current counter value.
    public synchronized int getCount() {
        return count;
    }
}

class CounterTask implements Runnable {

    private final SharedCounter counter;
    private final int operations;
    private final boolean increment;

    public CounterTask(
            SharedCounter counter,
            int operations,
            boolean increment
    ) {
        this.counter = counter;
        this.operations = operations;
        this.increment = increment;
    }

    @Override
    public void run() {

        for (int i = 0; i < operations; i++) {

            if (increment) {
                counter.increment();
            } else {
                counter.decrement();
            }
        }

        System.out.println(
                Thread.currentThread().getName() +
                        " completed " + operations + " operations."
        );
    }
}

public class MultithreadedCounter {

    public static void main(String[] args) {

        SharedCounter counter = new SharedCounter();

        int numberOfThreads = 5;
        int operationsPerThread = 1000;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfThreads);

        System.out.println("Multithreaded Counter Started");
        System.out.println("--------------------------------");

        // Submit increment tasks.
        for (int i = 0; i < numberOfThreads; i++) {

            executor.submit(
                    new CounterTask(
                            counter,
                            operationsPerThread,
                            true
                    )
            );
        }

        // Submit decrement tasks.
        for (int i = 0; i < numberOfThreads; i++) {

            executor.submit(
                    new CounterTask(
                            counter,
                            operationsPerThread,
                            false
                    )
            );
        }

        // Shut down the executor.
        executor.shutdown();

        try {

            if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {

                executor.shutdownNow();

                System.out.println(
                        "Some tasks did not finish in time."
                );
            }

        } catch (InterruptedException e) {

            executor.shutdownNow();

            Thread.currentThread().interrupt();

            System.out.println("Execution interrupted.");
        }

        // Display the final counter value.
        System.out.println("--------------------------------");
        System.out.println(
                "Final Counter Value: " + counter.getCount()
        );

        System.out.println("Multithreaded Counter Finished.");
    }
}
