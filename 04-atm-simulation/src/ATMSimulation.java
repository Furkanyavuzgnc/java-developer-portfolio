
// 04-ATMSimulation.java
// Author: Furkan Yavuz Genç
// Description: A simple ATM simulation that allows users to check
// their balance, deposit money, withdraw money, and exit the system.

import java.util.Scanner;

public class ATMSimulation {

    public static void main(String[] args) {

        // Create a Scanner object to get user input.
        Scanner scanner = new Scanner(System.in);

        // Set the initial account balance.
        double balance = 1000.00;

        // Store the user's menu choice.
        int choice;

        // Display the welcome message.
        System.out.println("Welcome to the ATM Simulation!");

        // Keep the ATM running until the user chooses to exit.
        do {

            // Display the ATM menu.
            System.out.println("\n========== ATM MENU ==========");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Exit");
            System.out.println("==============================");

            // Ask the user to select an option.
            System.out.print("Enter your choice: ");
            choice = scanner.nextInt();

            // Perform an operation based on the user's choice.
            switch (choice) {

                case 1:

                    // Display the current account balance.
                    System.out.printf("Your current balance: $%.2f%n", balance);
                    break;

                case 2:

                    // Ask the user how much money they want to deposit.
                    System.out.print("Enter deposit amount: $");
                    double depositAmount = scanner.nextDouble();

                    // Check whether the deposit amount is valid.
                    if (depositAmount > 0) {

                        // Add the deposit amount to the account balance.
                        balance += depositAmount;

                        System.out.printf("Successfully deposited: $%.2f%n", depositAmount);
                        System.out.printf("New balance: $%.2f%n", balance);

                    } else {

                        System.out.println("Error: Deposit amount must be greater than zero!");
                    }

                    break;

                case 3:

                    // Ask the user how much money they want to withdraw.
                    System.out.print("Enter withdrawal amount: $");
                    double withdrawAmount = scanner.nextDouble();

                    // Check whether the withdrawal amount is valid.
                    if (withdrawAmount <= 0) {

                        System.out.println("Error: Withdrawal amount must be greater than zero!");

                    } else if (withdrawAmount > balance) {

                        // Prevent the user from withdrawing more money than available.
                        System.out.println("Error: Insufficient balance!");

                    } else {

                        // Subtract the withdrawal amount from the account balance.
                        balance -= withdrawAmount;

                        System.out.printf("Successfully withdrawn: $%.2f%n", withdrawAmount);
                        System.out.printf("Remaining balance: $%.2f%n", balance);
                    }

                    break;

                case 4:

                    // Display the exit message.
                    System.out.println("Thank you for using our ATM. Goodbye!");
                    break;

                default:

                    // Handle invalid menu choices.
                    System.out.println("Invalid choice! Please select an option between 1 and 4.");
                    break;
            }

        } while (choice != 4);

        // Close the Scanner object.
        scanner.close();
    }
}
