
// 06-EvenOddChecker.java
// Author: Furkan Yavuz Genç
// Description: A simple Java program that checks whether
// a given integer is even or odd.

import java.util.Scanner;

public class EvenOddChecker {

    public static void main(String[] args) {

        // Create a Scanner object to get user input.
        Scanner scanner = new Scanner(System.in);

        // Display the welcome message.
        System.out.println("Welcome to the Even-Odd Checker!");

        // Ask the user to enter an integer.
        System.out.print("Enter an integer: ");
        int number = scanner.nextInt();

        // Check whether the number is even or odd.
        if (number % 2 == 0) {

            // Display the result if the number is even.
            System.out.println("Result: " + number + " is an even number.");

        } else {

            // Display the result if the number is odd.
            System.out.println("Result: " + number + " is an odd number.");
        }

        // Display the closing message.
        System.out.println("Thank you for using the Even-Odd Checker!");

        // Close the Scanner object.
        scanner.close();
    }
}
