
// 34-MultithreadedWordCounter.java
// Author: Furkan Yavuz Genç
// Description: A multithreaded word counter application that analyzes
// multiple text files concurrently and calculates word frequencies.

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Callable;
import java.util.List;
import java.util.ArrayList;

class WordCountTask implements Callable<Map<String, Integer>> {

    private final File file;

    public WordCountTask(File file) {
        this.file = file;
    }

    @Override
    public Map<String, Integer> call() throws Exception {

        Map<String, Integer> wordCounts = new HashMap<>();

        List<String> lines = Files.readAllLines(file.toPath());

        for (String line : lines) {

            String[] words = line.toLowerCase()
                    .replaceAll("[^a-zA-Z0-9\\s]", "")
                    .split("\\s+");

            for (String word : words) {

                if (!word.isEmpty()) {
                    wordCounts.merge(word, 1, Integer::sum);
                }
            }
        }

        System.out.println(
                Thread.currentThread().getName() +
                        " analyzed: " + file.getName()
        );

        return wordCounts;
    }
}

public class MultithreadedWordCounter {

    public static void main(String[] args) {

        // Create sample text files.
        List<File> files = new ArrayList<>();

        try {

            File file1 = new File("text1.txt");
            File file2 = new File("text2.txt");
            File file3 = new File("text3.txt");

            Files.writeString(
                    file1.toPath(),
                    "Java is a programming language. Java is powerful."
            );

            Files.writeString(
                    file2.toPath(),
                    "Multithreading allows multiple tasks to run concurrently."
            );

            Files.writeString(
                    file3.toPath(),
                    "Java supports multithreading and concurrent programming."
            );

            files.add(file1);
            files.add(file2);
            files.add(file3);

        } catch (IOException e) {

            System.out.println("Error creating files: " + e.getMessage());
            return;
        }

        ExecutorService executor = Executors.newFixedThreadPool(3);

        List<Future<Map<String, Integer>>> results = new ArrayList<>();

        System.out.println("Multithreaded Word Counter Started");
        System.out.println("-----------------------------------");

        // Submit each file for parallel processing.
        for (File file : files) {

            results.add(executor.submit(new WordCountTask(file)));
        }

        // Collect and merge word frequencies.
        Map<String, Integer> totalWordCounts = new HashMap<>();

        try {

            for (Future<Map<String, Integer>> future : results) {

                Map<String, Integer> wordCounts = future.get();

                for (Map.Entry<String, Integer> entry : wordCounts.entrySet()) {

                    totalWordCounts.merge(
                            entry.getKey(),
                            entry.getValue(),
                            Integer::sum
                    );
                }
            }

        } catch (Exception e) {

            System.out.println("Error processing files: " + e.getMessage());

        } finally {

            executor.shutdown();
        }

        // Display word frequencies.
        System.out.println("\nWord Frequency Results");
        System.out.println("-----------------------------------");

        totalWordCounts.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue()
                        .reversed())
                .forEach(entry -> System.out.println(
                        entry.getKey() + " : " + entry.getValue()
                ));

        // Display total number of words.
        int totalWords = totalWordCounts.values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

        System.out.println("-----------------------------------");
        System.out.println("Total Unique Words: " + totalWordCounts.size());
        System.out.println("Total Words: " + totalWords);

        System.out.println("Multithreaded Word Counter Finished.");
    }
}
