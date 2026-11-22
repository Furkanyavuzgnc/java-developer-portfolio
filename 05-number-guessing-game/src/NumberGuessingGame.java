
// 05-NumberGuessingGame.java
// Author: Furkan Yavuz Genç
// Description: A number guessing game where the computer generates
// a random number between 1 and 100.
// The user tries to guess the correct number with hints from the program.

import java.util.Random;
import java.util.Scanner;

public class NumberGuessingGame {

    public static void main(String[] args) {

        // Create a Scanner object to get user input.
        Scanner scanner = new Scanner(System.in);

        // Create a Random object to generate a random number.
        Random random = new Random();

        // Generate a random number between 1 and 100.
        int secretNumber = random.nextInt(100) + 1;

        // Initialize the number of attempts.
        int attempts = 0;

        // Store the user's guess.
        int guess = 0;

        // Display the welcome message.
        System.out.println("Welcome to the Number Guessing Game!");
        System.out.println("I have selected a number between 1 and 100.");
        System.out.println("Can you guess the correct number?");

        // Continue the game until the user guesses correctly.
        while (guess != secretNumber) {

            // Ask the user to enter a guess.
            System.out.print("\nEnter your guess: ");
            guess = scanner.nextInt();

            // Increase the attempt counter.
            attempts++;

            // Check whether the guess is within the valid range.
            if (guess < 1 || guess > 100) {

                System.out.println("Invalid guess! Please enter a number between 1 and 100.");

            } else if (guess < secretNumber) {

                // Inform the user that the guess is too low.
                System.out.println("Too low! Try a higher number.");

            } else if (guess > secretNumber) {

                // Inform the user that the guess is too high.
                System.out.println("Too high! Try a lower number.");

            } else {

                // The user guessed the correct number.
                System.out.println("\nCongratulations! You guessed the correct number!");
                System.out.println("Secret Number: " + secretNumber);
                System.out.println("Number of Attempts: " + attempts);
            }
        }

        // Display the closing message.
        System.out.println("Thank you for playing!");

        // Close the Scanner object.
        scanner.close();
    }
}
