
// 30-BankStatementGenerator.java
// Author: Furkan Yavuz Genç
// Description: A bank statement generator that manages bank accounts,
// records deposits and withdrawals, tracks balances, and generates statements.

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class BankStatementGenerator {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<Transaction> transactions = new ArrayList<>();

    static final String FILE_NAME = "bank_transactions.txt";

    static String accountHolder = "";
    static String accountNumber = "";
    static double balance = 0;

    static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public static void main(String[] args) {

        loadTransactionsFromFile();

        int choice;

        do {
            System.out.println("\n===== BANK STATEMENT GENERATOR =====");
            System.out.println("Account Holder: " +
                    (accountHolder.isEmpty() ? "Not Set" : accountHolder));

            System.out.println("-----------------------------------");
            System.out.println("1. Create Bank Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. View Account Balance");
            System.out.println("5. View All Transactions");
            System.out.println("6. Search Transactions");
            System.out.println("7. Generate Bank Statement");
            System.out.println("8. View Transaction Statistics");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    createAccount();
                    break;
                case 2:
                    depositMoney();
                    break;
                case 3:
                    withdrawMoney();
                    break;
                case 4:
                    viewAccountBalance();
                    break;
                case 5:
                    viewAllTransactions();
                    break;
                case 6:
                    searchTransactions();
                    break;
                case 7:
                    generateBankStatement();
                    break;
                case 8:
                    viewStatistics();
                    break;
                case 9:
                    saveTransactionsToFile();
                    System.out.println("Bank data saved. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 9);

        scanner.close();
    }

    // Create a new bank account.
    public static void createAccount() {

        System.out.println("\n===== CREATE BANK ACCOUNT =====");

        if (!accountNumber.isEmpty()) {
            System.out.println("A bank account has already been created.");
            return;
        }

        System.out.print("Enter account holder name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Account holder name cannot be empty.");
            return;
        }

        System.out.print("Enter account number: ");
        String number = scanner.nextLine().trim();

        if (number.isEmpty()) {
            System.out.println("Account number cannot be empty.");
            return;
        }

        System.out.print("Enter initial deposit: ");
        double initialDeposit = readDouble();

        if (initialDeposit < 0) {
            System.out.println("Initial deposit cannot be negative.");
            return;
        }

        accountHolder = name;
        accountNumber = number;
        balance = initialDeposit;

        if (initialDeposit > 0) {
            addTransaction("DEPOSIT", initialDeposit,
                    "Initial account deposit.");
        }

        saveTransactionsToFile();

        System.out.println("Bank account created successfully!");
        System.out.println("Account Number: " + accountNumber);
        System.out.printf("Initial Balance: %.2f%n", balance);
    }

    // Deposit money into the bank account.
    public static void depositMoney() {

        System.out.println("\n===== DEPOSIT MONEY =====");

        if (!checkAccount()) {
            return;
        }

        System.out.print("Enter deposit amount: ");
        double amount = readDouble();

        if (amount <= 0) {
            System.out.println("Deposit amount must be greater than zero.");
            return;
        }

        balance += amount;

        addTransaction("DEPOSIT", amount, "Money deposited into account.");

        saveTransactionsToFile();

        System.out.println("Deposit completed successfully!");
        System.out.printf("New Balance: %.2f%n", balance);
    }

    // Withdraw money from the bank account.
    public static void withdrawMoney() {

        System.out.println("\n===== WITHDRAW MONEY =====");

        if (!checkAccount()) {
            return;
        }

        System.out.print("Enter withdrawal amount: ");
        double amount = readDouble();

        if (amount <= 0) {
            System.out.println("Withdrawal amount must be greater than zero.");
            return;
        }

        if (amount > balance) {
            System.out.println("Insufficient balance.");
            return;
        }

        balance -= amount;

        addTransaction("WITHDRAWAL", amount,
                "Money withdrawn from account.");

        saveTransactionsToFile();

        System.out.println("Withdrawal completed successfully!");
        System.out.printf("Remaining Balance: %.2f%n", balance);
    }

    // Check whether a bank account exists.
    public static boolean checkAccount() {

        if (accountNumber.isEmpty()) {
            System.out.println("Please create a bank account first.");
            return false;
        }

        return true;
    }

    // Add a new transaction to the transaction history.
    public static void addTransaction(String type,
                                      double amount,
                                      String description) {

        String timestamp = LocalDateTime.now().format(formatter);

        Transaction transaction = new Transaction(
                transactions.size() + 1,
                type,
                amount,
                balance,
                description,
                timestamp
        );

        transactions.add(transaction);
    }

    // Display the current account balance.
    public static void viewAccountBalance() {

        System.out.println("\n===== ACCOUNT BALANCE =====");

        if (!checkAccount()) {
            return;
        }

        System.out.println("Account Holder: " + accountHolder);
        System.out.println("Account Number: " + accountNumber);

        System.out.printf("Current Balance: %.2f%n", balance);
    }

    // Display all transactions.
    public static void viewAllTransactions() {

        System.out.println("\n===== ALL TRANSACTIONS =====");

        if (!checkAccount()) {
            return;
        }

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction transaction : transactions) {

            System.out.println(transaction);

            System.out.println("-----------------------------------");
        }

        System.out.println("Total Transactions: " + transactions.size());
    }

    // Search transactions by transaction type.
    public static void searchTransactions() {

        System.out.println("\n===== SEARCH TRANSACTIONS =====");

        if (!checkAccount()) {
            return;
        }

        System.out.println("1. Search Deposits");
        System.out.println("2. Search Withdrawals");
        System.out.println("3. Search by Date");
        System.out.print("Enter your choice: ");

        int choice = readInt();

        boolean found = false;

        switch (choice) {

            case 1:
            case 2:

                String type = (choice == 1) ? "DEPOSIT" : "WITHDRAWAL";

                for (Transaction transaction : transactions) {

                    if (transaction.getType().equals(type)) {

                        System.out.println(transaction);

                        System.out.println("-----------------------------------");

                        found = true;
                    }
                }

                break;

            case 3:

                System.out.print("Enter date (dd-MM-yyyy): ");
                String date = scanner.nextLine().trim();

                if (date.isEmpty()) {
                    System.out.println("Date cannot be empty.");
                    return;
                }

                for (Transaction transaction : transactions) {

                    if (transaction.getTimestamp().startsWith(date)) {

                        System.out.println(transaction);

                        System.out.println("-----------------------------------");

                        found = true;
                    }
                }

                break;

            default:
                System.out.println("Invalid search choice.");
                return;
        }

        if (!found) {
            System.out.println("No matching transactions found.");
        }
    }

    // Generate a bank statement and save it as a text file.
    public static void generateBankStatement() {

        System.out.println("\n===== GENERATE BANK STATEMENT =====");

        if (!checkAccount()) {
            return;
        }

        String statementFile = "bank_statement_" + accountNumber + ".txt";

        double totalDeposits = 0;
        double totalWithdrawals = 0;

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(statementFile))) {

            writer.write("========================================");
            writer.newLine();
            writer.write("              BANK STATEMENT");
            writer.newLine();
            writer.write("========================================");
            writer.newLine();

            writer.write("Account Holder: " + accountHolder);
            writer.newLine();

            writer.write("Account Number: " + accountNumber);
            writer.newLine();

            writer.write("Statement Date: " +
                    LocalDateTime.now().format(formatter));

            writer.newLine();

            writer.write("----------------------------------------");
            writer.newLine();

            writer.write("TRANSACTION HISTORY");
            writer.newLine();

            writer.write("----------------------------------------");
            writer.newLine();

            for (Transaction transaction : transactions) {

                writer.write(transaction.toString());

                writer.newLine();

                writer.write("----------------------------------------");

                writer.newLine();

                if (transaction.getType().equals("DEPOSIT")) {
                    totalDeposits += transaction.getAmount();
                } else if (transaction.getType().equals("WITHDRAWAL")) {
                    totalWithdrawals += transaction.getAmount();
                }
            }

            writer.newLine();

            writer.write("TRANSACTION SUMMARY");
            writer.newLine();

            writer.write("----------------------------------------");
            writer.newLine();

            writer.write(String.format("Total Deposits: %.2f", totalDeposits));
            writer.newLine();

            writer.write(String.format("Total Withdrawals: %.2f",
                    totalWithdrawals));

            writer.newLine();

            writer.write(String.format("Current Balance: %.2f", balance));

            writer.newLine();

            writer.write("========================================");
            writer.newLine();

            writer.write("       END OF BANK STATEMENT");
            writer.newLine();

            writer.write("========================================");

            System.out.println("Bank statement generated successfully!");
            System.out.println("File: " + statementFile);

        } catch (IOException e) {

            System.out.println("Error generating bank statement: "
                    + e.getMessage());
        }
    }

    // Display transaction statistics.
    public static void viewStatistics() {

        System.out.println("\n===== TRANSACTION STATISTICS =====");

        if (!checkAccount()) {
            return;
        }

        int depositCount = 0;
        int withdrawalCount = 0;

        double totalDeposits = 0;
        double totalWithdrawals = 0;

        for (Transaction transaction : transactions) {

            if (transaction.getType().equals("DEPOSIT")) {

                depositCount++;

                totalDeposits += transaction.getAmount();

            } else if (transaction.getType().equals("WITHDRAWAL")) {

                withdrawalCount++;

                totalWithdrawals += transaction.getAmount();
            }
        }

        System.out.println("Total Transactions: " + transactions.size());

        System.out.println("Deposit Transactions: " + depositCount);

        System.out.println("Withdrawal Transactions: " + withdrawalCount);

        System.out.printf("Total Deposits: %.2f%n", totalDeposits);

        System.out.printf("Total Withdrawals: %.2f%n", totalWithdrawals);

        System.out.printf("Current Balance: %.2f%n", balance);
    }

    // Save account information and transactions to a text file.
    public static void saveTransactionsToFile() {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            writer.write(accountHolder);
            writer.newLine();

            writer.write(accountNumber);
            writer.newLine();

            writer.write(String.valueOf(balance));
            writer.newLine();

            for (Transaction transaction : transactions) {

                writer.write(
                        transaction.getId() + "|" +
                                transaction.getType() + "|" +
                                transaction.getAmount() + "|" +
                                transaction.getBalanceAfter() + "|" +
                                transaction.getDescription() + "|" +
                                transaction.getTimestamp()
                );

                writer.newLine();
            }

        } catch (IOException e) {

            System.out.println("Error saving bank data: " + e.getMessage());
        }
    }

    // Load account information and transactions from a text file.
    public static void loadTransactionsFromFile() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No previous bank records found.");
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            accountHolder = reader.readLine();
            accountNumber = reader.readLine();

            String balanceLine = reader.readLine();

            if (accountHolder == null ||
                    accountNumber == null ||
                    balanceLine == null) {

                accountHolder = "";
                accountNumber = "";
                balance = 0;

                System.out.println("Invalid bank account data.");
                return;
            }

            balance = Double.parseDouble(balanceLine);

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|", 6);

                if (parts.length == 6) {

                    try {

                        Transaction transaction = new Transaction(
                                Integer.parseInt(parts[0]),
                                parts[1],
                                Double.parseDouble(parts[2]),
                                Double.parseDouble(parts[3]),
                                parts[4],
                                parts[5]
                        );

                        transactions.add(transaction);

                    } catch (NumberFormatException e) {

                        System.out.println("Invalid transaction skipped.");
                    }
                }
            }

            System.out.println("Bank account data loaded successfully.");

            System.out.println("Loaded Transactions: " + transactions.size());

        } catch (IOException | NumberFormatException e) {

            System.out.println("Error loading bank data: " + e.getMessage());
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

    // Read a decimal number safely from the user.
    public static double readDouble() {

        while (true) {

            try {

                String input = scanner.nextLine().trim();

                double number = Double.parseDouble(
                        input.replace(',', '.')
                );

                if (Double.isFinite(number)) {
                    return number;
                }

                System.out.print("Please enter a finite number: ");

            } catch (NumberFormatException e) {

                System.out.print("Please enter a valid amount: ");
            }
        }
    }

    // Transaction class represents a single bank transaction.
    static class Transaction {

        private int id;
        private String type;
        private double amount;
        private double balanceAfter;
        private String description;
        private String timestamp;

        public Transaction(int id, String type, double amount,
                           double balanceAfter, String description,
                           String timestamp) {

            this.id = id;
            this.type = type;
            this.amount = amount;
            this.balanceAfter = balanceAfter;
            this.description = description;
            this.timestamp = timestamp;
        }

        public int getId() {
            return id;
        }

        public String getType() {
            return type;
        }

        public double getAmount() {
            return amount;
        }

        public double getBalanceAfter() {
            return balanceAfter;
        }

        public String getDescription() {
            return description;
        }

        public String getTimestamp() {
            return timestamp;
        }

        @Override
        public String toString() {

            return "Transaction ID: " + id
                    + "\nType: " + type
                    + "\nAmount: " + amount
                    + "\nBalance After Transaction: " + balanceAfter
                    + "\nDescription: " + description
                    + "\nDate: " + timestamp;
        }
    }
}
