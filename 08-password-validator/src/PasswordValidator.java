
// 08-PasswordValidator.java
// Author: Furkan Yavuz Genç
// Description: A simple Java program that validates a password
// based on length, uppercase letters, lowercase letters,
// digits, and special characters.

import java.util.Scanner;

public class PasswordValidator {

    public static void main(String[] args) {

        // Create a Scanner object to get user input.
        Scanner scanner = new Scanner(System.in);

        // Display the welcome message.
        System.out.println("Welcome to the Password Validator!");

        // Ask the user to enter a password.
        System.out.print("Enter your password: ");
        String password = scanner.nextLine();

        // Initialize password validation conditions.
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecialCharacter = false;

        // Check whether the password has at least 8 characters.
        boolean hasValidLength = password.length() >= 8;

        // Loop through each character in the password.
        for (int i = 0; i < password.length(); i++) {

            // Get the current character.
            char character = password.charAt(i);

            // Check whether the character is uppercase.
            if (Character.isUpperCase(character)) {
                hasUppercase = true;

                // Check whether the character is lowercase.
            } else if (Character.isLowerCase(character)) {
                hasLowercase = true;

                // Check whether the character is a digit.
            } else if (Character.isDigit(character)) {
                hasDigit = true;

                // Check whether the character is a special character.
            } else {
                hasSpecialCharacter = true;
            }
        }

        // Display the password validation results.
        System.out.println("\n========== PASSWORD VALIDATION ==========");

        System.out.println("Minimum 8 Characters: " +
                (hasValidLength ? "Passed" : "Failed"));

        System.out.println("Uppercase Letter: " +
                (hasUppercase ? "Passed" : "Failed"));

        System.out.println("Lowercase Letter: " +
                (hasLowercase ? "Passed" : "Failed"));

        System.out.println("Digit: " +
                (hasDigit ? "Passed" : "Failed"));

        System.out.println("Special Character: " +
                (hasSpecialCharacter ? "Passed" : "Failed"));

        // Check whether all password requirements are satisfied.
        if (hasValidLength && hasUppercase && hasLowercase &&
                hasDigit && hasSpecialCharacter) {

            System.out.println("\nPassword Status: VALID");
            System.out.println("Your password is strong!");

        } else {

            System.out.println("\nPassword Status: INVALID");
            System.out.println("Your password does not meet all requirements.");
        }

        System.out.println("=========================================");

        // Display the closing message.
        System.out.println("Thank you for using the Password Validator!");

        // Close the Scanner object.
        scanner.close();
    }
}
