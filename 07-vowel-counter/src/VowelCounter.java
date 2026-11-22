
// 07-VowelCounter.java
// Author: Furkan Yavuz Genç
// Description: A simple Java program that counts the number
// of vowels (a, e, i, o, u) in a given word or sentence.

import java.util.Scanner;

public class VowelCounter {

    public static void main(String[] args) {

        // Create a Scanner object to get user input.
        Scanner scanner = new Scanner(System.in);

        // Display the welcome message.
        System.out.println("Welcome to the Vowel Counter!");

        // Ask the user to enter a word or sentence.
        System.out.print("Enter a word or sentence: ");
        String text = scanner.nextLine();

        // Initialize the vowel counter.
        int vowelCount = 0;

        // Convert the input text to lowercase.
        // This allows us to check both uppercase and lowercase vowels.
        text = text.toLowerCase();

        // Loop through each character in the text.
        for (int i = 0; i < text.length(); i++) {

            // Get the current character.
            char character = text.charAt(i);

            // Check whether the current character is a vowel.
            if (character == 'a' ||
                    character == 'e' ||
                    character == 'i' ||
                    character == 'o' ||
                    character == 'u') {

                // Increase the vowel counter.
                vowelCount++;
            }
        }

        // Display the total number of vowels.
        System.out.println("\n========== RESULTS ==========");
        System.out.println("Entered Text: " + text);
        System.out.println("Total Vowels: " + vowelCount);
        System.out.println("=============================");

        // Display the closing message.
        System.out.println("Thank you for using the Vowel Counter!");

        // Close the Scanner object.
        scanner.close();
    }
}
