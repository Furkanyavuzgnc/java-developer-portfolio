
// 09-RandomPasswordGenerator.java
// Author: Furkan Yavuz Genç
// Description: A simple Java program that generates a random password
// based on the length specified by the user.
// The generated password contains uppercase letters, lowercase letters,
// digits, and special characters.

import java.util.Random;
import java.util.Scanner;

public class RandomPasswordGenerator {

    public static void main(String[] args) {

        // Create a Scanner object to get user input.
        Scanner scanner = new Scanner(System.in);

        // Create a Random object to generate random characters.
        Random random = new Random();

        // Define the characters that can be used in the password.
        String uppercaseLetters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowercaseLetters = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String specialCharacters = "!@#$%^&*()-_=+";

        // Combine all character types into one character pool.
        String allCharacters = uppercaseLetters + lowercaseLetters
                + digits + specialCharacters;

        // Display the welcome message.
        System.out.println("Welcome to the Random Password Generator!");

        // Ask the user to enter the desired password length.
        System.out.print("Enter password length (minimum 8): ");
        int passwordLength = scanner.nextInt();

        // Check whether the password length is valid.
        if (passwordLength < 8) {

            System.out.println("Error: Password length must be at least 8 characters!");

        } else {

            // Create a StringBuilder to store the generated password.
            StringBuilder password = new StringBuilder();

            // Add at least one uppercase letter.
            password.append(
                    uppercaseLetters.charAt(random.nextInt(uppercaseLetters.length()))
            );

            // Add at least one lowercase letter.
            password.append(
                    lowercaseLetters.charAt(random.nextInt(lowercaseLetters.length()))
            );

            // Add at least one digit.
            password.append(
                    digits.charAt(random.nextInt(digits.length()))
            );

            // Add at least one special character.
            password.append(
                    specialCharacters.charAt(random.nextInt(specialCharacters.length()))
            );

            // Generate random characters until the desired length is reached.
            while (password.length() < passwordLength) {

                // Select a random character from all available characters.
                char randomCharacter = allCharacters.charAt(
                        random.nextInt(allCharacters.length())
                );

                // Add the random character to the password.
                password.append(randomCharacter);
            }

            // Shuffle the password characters to randomize their positions.
            for (int i = 0; i < password.length(); i++) {

                // Generate a random position.
                int randomIndex = random.nextInt(password.length());

                // Swap the current character with the randomly selected character.
                char temp = password.charAt(i);

                password.setCharAt(i, password.charAt(randomIndex));

                password.setCharAt(randomIndex, temp);
            }

            // Display the generated password.
            System.out.println("\n========== GENERATED PASSWORD ==========");
            System.out.println("Password: " + password);
            System.out.println("Password Length: " + password.length());
            System.out.println("========================================");
        }

        // Display the closing message.
        System.out.println("Thank you for using the Random Password Generator!");

        // Close the Scanner object.
        scanner.close();
    }
}
