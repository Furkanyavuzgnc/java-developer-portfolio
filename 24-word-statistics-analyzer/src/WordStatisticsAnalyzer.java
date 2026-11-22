
// 24-WordStatisticsAnalyzer.java
// Author: Furkan Yavuz Genç
// Description: A word statistics analyzer that counts words, characters,
// sentences, and word frequencies in a given text.

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class WordStatisticsAnalyzer {

    static Scanner scanner = new Scanner(System.in);

    static String text = "";

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== WORD STATISTICS ANALYZER =====");
            System.out.println("1. Enter Text");
            System.out.println("2. Display Text Statistics");
            System.out.println("3. Search for a Word");
            System.out.println("4. Display Word Frequencies");
            System.out.println("5. Save Analysis to File");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    enterText();
                    break;

                case 2:
                    displayStatistics();
                    break;

                case 3:
                    searchWord();
                    break;

                case 4:
                    displayWordFrequencies();
                    break;

                case 5:
                    saveAnalysisToFile();
                    break;

                case 6:
                    System.out.println("Exiting Word Statistics Analyzer...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 6);

        scanner.close();
    }

    // Enter text to be analyzed.
    public static void enterText() {

        System.out.println("\n===== ENTER TEXT =====");
        System.out.println("Enter your text:");

        text = scanner.nextLine().trim();

        if (text.isEmpty()) {
            System.out.println("Text cannot be empty.");
            return;
        }

        System.out.println("Text entered successfully!");
    }

    // Display general statistics about the entered text.
    public static void displayStatistics() {

        if (text.isEmpty()) {
            System.out.println("Please enter text first.");
            return;
        }

        String[] words = text.split("\\s+");

        int wordCount = words.length;
        int characterCount = text.length();
        int characterCountWithoutSpaces = text.replaceAll("\\s", "").length();
        int sentenceCount = text.split("[.!?]+").length;

        int vowelCount = 0;
        int consonantCount = 0;

        // Count vowels and consonants.
        for (char character : text.toLowerCase().toCharArray()) {

            if (Character.isLetter(character)) {

                if ("aeiou".indexOf(character) != -1) {
                    vowelCount++;
                } else {
                    consonantCount++;
                }
            }
        }

        System.out.println("\n===== TEXT STATISTICS =====");
        System.out.println("Total Words: " + wordCount);
        System.out.println("Total Characters: " + characterCount);
        System.out.println("Characters Without Spaces: " + characterCountWithoutSpaces);
        System.out.println("Total Sentences: " + sentenceCount);
        System.out.println("Total Vowels: " + vowelCount);
        System.out.println("Total Consonants: " + consonantCount);
    }

    // Search for a specific word in the entered text.
    public static void searchWord() {

        if (text.isEmpty()) {
            System.out.println("Please enter text first.");
            return;
        }

        System.out.print("Enter the word to search: ");
        String searchWord = scanner.nextLine().trim();

        if (searchWord.isEmpty()) {
            System.out.println("Search word cannot be empty.");
            return;
        }

        String[] words = text.toLowerCase().split("\\s+");

        int count = 0;

        for (String word : words) {

            word = word.replaceAll("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$", "");

            if (word.equals(searchWord.toLowerCase())) {
                count++;
            }
        }

        if (count > 0) {
            System.out.println("'" + searchWord + "' appears " + count + " time(s).");
        } else {
            System.out.println("Word not found.");
        }
    }

    // Display the frequency of each word in the text.
    public static void displayWordFrequencies() {

        if (text.isEmpty()) {
            System.out.println("Please enter text first.");
            return;
        }

        HashMap<String, Integer> wordFrequencies = new HashMap<>();

        String[] words = text.toLowerCase().split("\\s+");

        for (String word : words) {

            word = word.replaceAll("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$", "");

            if (!word.isEmpty()) {
                wordFrequencies.put(
                        word,
                        wordFrequencies.getOrDefault(word, 0) + 1
                );
            }
        }

        System.out.println("\n===== WORD FREQUENCIES =====");

        for (Map.Entry<String, Integer> entry : wordFrequencies.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }

    // Save text statistics to a file.
    public static void saveAnalysisToFile() {

        if (text.isEmpty()) {
            System.out.println("Please enter text first.");
            return;
        }

        String fileName = "word_analysis.txt";

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(fileName))) {

            String[] words = text.split("\\s+");

            writer.write("===== WORD STATISTICS ANALYSIS =====");
            writer.newLine();

            writer.write("Original Text: " + text);
            writer.newLine();

            writer.write("Total Words: " + words.length);
            writer.newLine();

            writer.write("Total Characters: " + text.length());
            writer.newLine();

            writer.write("Characters Without Spaces: "
                    + text.replaceAll("\\s", "").length());
            writer.newLine();

            writer.write("Total Sentences: " + text.split("[.!?]+").length);
            writer.newLine();

            writer.write("\n===== WORD FREQUENCIES =====");
            writer.newLine();

            HashMap<String, Integer> wordFrequencies = new HashMap<>();

            for (String word : text.toLowerCase().split("\\s+")) {

                word = word.replaceAll(
                        "^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$", ""
                );

                if (!word.isEmpty()) {
                    wordFrequencies.put(
                            word,
                            wordFrequencies.getOrDefault(word, 0) + 1
                    );
                }
            }

            for (Map.Entry<String, Integer> entry : wordFrequencies.entrySet()) {
                writer.write(entry.getKey() + ": " + entry.getValue());
                writer.newLine();
            }

            System.out.println("Analysis saved successfully to " + fileName);

        } catch (IOException e) {
            System.out.println("Error saving analysis: " + e.getMessage());
        }
    }

    // Read an integer safely from the user.
    public static int readInt() {

        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            scanner.next();
        }

        int number = scanner.nextInt();
        scanner.nextLine();

        return number;
    }
}
