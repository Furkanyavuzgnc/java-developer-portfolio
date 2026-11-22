
// 10-CurrencyConverter.java
// Author: Furkan Yavuz Genç
// Description: A simple currency converter that allows users to
// convert between USD, EUR, and TRY using predefined exchange rates.

import java.util.Scanner;

public class CurrencyConverter {

    public static void main(String[] args) {

        // Create a Scanner object to get user input.
        Scanner scanner = new Scanner(System.in);

        // Define sample exchange rates.
        // These are fixed example rates, not live market rates.
        double usdRate = 1.0;
        double eurRate = 0.92;
        double tryRate = 32.0;

        // Display the welcome message.
        System.out.println("Welcome to the Currency Converter!");

        // Display available currencies.
        System.out.println("\n========== CURRENCIES ==========");
        System.out.println("1. USD - US Dollar");
        System.out.println("2. EUR - Euro");
        System.out.println("3. TRY - Turkish Lira");
        System.out.println("================================");

        // Ask the user to select the source currency.
        System.out.print("Select source currency (1-3): ");
        int fromCurrency = scanner.nextInt();

        // Ask the user to select the target currency.
        System.out.print("Select target currency (1-3): ");
        int toCurrency = scanner.nextInt();

        // Ask the user to enter the amount.
        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();

        // Check whether the selected currencies are valid.
        if (fromCurrency < 1 || fromCurrency > 3 ||
                toCurrency < 1 || toCurrency > 3) {

            System.out.println("Error: Invalid currency selection!");

        } else if (amount <= 0) {

            // Check whether the entered amount is valid.
            System.out.println("Error: Amount must be greater than zero!");

        } else {

            // Initialize currency rates.
            double sourceRate = 0;
            double targetRate = 0;

            // Get the source currency rate.
            switch (fromCurrency) {
                case 1:
                    sourceRate = usdRate;
                    break;
                case 2:
                    sourceRate = eurRate;
                    break;
                case 3:
                    sourceRate = tryRate;
                    break;
            }

            // Get the target currency rate.
            switch (toCurrency) {
                case 1:
                    targetRate = usdRate;
                    break;
                case 2:
                    targetRate = eurRate;
                    break;
                case 3:
                    targetRate = tryRate;
                    break;
            }

            // Convert the source amount into USD first.
            double amountInUSD = amount / sourceRate;

            // Convert the USD amount into the target currency.
            double convertedAmount = amountInUSD * targetRate;

            // Determine the source currency name.
            String sourceName = "";
            switch (fromCurrency) {
                case 1:
                    sourceName = "USD";
                    break;
                case 2:
                    sourceName = "EUR";
                    break;
                case 3:
                    sourceName = "TRY";
                    break;
            }

            // Determine the target currency name.
            String targetName = "";
            switch (toCurrency) {
                case 1:
                    targetName = "USD";
                    break;
                case 2:
                    targetName = "EUR";
                    break;
                case 3:
                    targetName = "TRY";
                    break;
            }

            // Display the conversion result.
            System.out.println("\n========== CONVERSION RESULT ==========");
            System.out.printf("Original Amount: %.2f %s%n", amount, sourceName);
            System.out.printf("Converted Amount: %.2f %s%n",
                    convertedAmount, targetName);
            System.out.println("=======================================");
        }

        // Display the closing message.
        System.out.println("Thank you for using the Currency Converter!");

        // Close the Scanner object.
        scanner.close();
    }
}
