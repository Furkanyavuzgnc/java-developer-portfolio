
// 16-BankCustomerManagementSystem.java
// Author: Furkan Yavuz Genç
// Description: A simple bank customer management system that allows users to add, view, search, deposit, withdraw, and check customer account balances.

import java.util.ArrayList;
import java.util.Scanner;

public class BankCustomerManagementSystem {

    // Store all bank customers in an ArrayList.
    static ArrayList<Customer> customers = new ArrayList<>();

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== BANK CUSTOMER MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Customer");
            System.out.println("2. View All Customers");
            System.out.println("3. Search Customer");
            System.out.println("4. Deposit Money");
            System.out.println("5. Withdraw Money");
            System.out.println("6. Check Account Balance");
            System.out.println("7. Remove Customer");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addCustomer();
                    break;

                case 2:
                    viewCustomers();
                    break;

                case 3:
                    searchCustomer();
                    break;

                case 4:
                    depositMoney();
                    break;

                case 5:
                    withdrawMoney();
                    break;

                case 6:
                    checkBalance();
                    break;

                case 7:
                    removeCustomer();
                    break;

                case 8:
                    System.out.println("Exiting Bank Customer Management System...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 8);

        scanner.close();
    }

    // Add a new customer to the bank system.
    public static void addCustomer() {

        System.out.print("Enter customer ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        // Check if the customer ID already exists.
        for (Customer customer : customers) {
            if (customer.getId() == id) {
                System.out.println("A customer with this ID already exists.");
                return;
            }
        }

        System.out.print("Enter customer name: ");
        String name = scanner.nextLine();

        System.out.print("Enter initial deposit amount: ");
        double balance = scanner.nextDouble();
        scanner.nextLine();

        if (balance < 0) {
            System.out.println("Initial deposit cannot be negative.");
            return;
        }

        Customer newCustomer = new Customer(id, name, balance);

        customers.add(newCustomer);

        System.out.println("Customer added successfully!");
    }

    // Display all registered bank customers.
    public static void viewCustomers() {

        if (customers.isEmpty()) {
            System.out.println("No customers found in the bank system.");
            return;
        }

        System.out.println("\n===== CUSTOMER LIST =====");

        for (int i = 0; i < customers.size(); i++) {
            System.out.println((i + 1) + ". " + customers.get(i));
        }
    }

    // Search for a customer by their ID.
    public static void searchCustomer() {

        System.out.print("Enter customer ID to search: ");
        int searchId = scanner.nextInt();
        scanner.nextLine();

        for (Customer customer : customers) {

            if (customer.getId() == searchId) {
                System.out.println("Customer found: " + customer);
                return;
            }
        }

        System.out.println("Customer not found.");
    }

    // Deposit money into a customer's bank account.
    public static void depositMoney() {

        System.out.print("Enter customer ID: ");
        int id = scanner.nextInt();

        System.out.print("Enter deposit amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();

        if (amount <= 0) {
            System.out.println("Deposit amount must be greater than zero.");
            return;
        }

        for (Customer customer : customers) {

            if (customer.getId() == id) {

                customer.deposit(amount);

                System.out.println("Money deposited successfully!");
                System.out.printf("New Balance: %.2f%n", customer.getBalance());

                return;
            }
        }

        System.out.println("Customer not found.");
    }

    // Withdraw money from a customer's bank account.
    public static void withdrawMoney() {

        System.out.print("Enter customer ID: ");
        int id = scanner.nextInt();

        System.out.print("Enter withdrawal amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();

        if (amount <= 0) {
            System.out.println("Withdrawal amount must be greater than zero.");
            return;
        }

        for (Customer customer : customers) {

            if (customer.getId() == id) {

                if (customer.withdraw(amount)) {
                    System.out.println("Money withdrawn successfully!");
                    System.out.printf("Remaining Balance: %.2f%n", customer.getBalance());
                } else {
                    System.out.println("Insufficient balance!");
                }

                return;
            }
        }

        System.out.println("Customer not found.");
    }

    // Display the current account balance of a customer.
    public static void checkBalance() {

        System.out.print("Enter customer ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        for (Customer customer : customers) {

            if (customer.getId() == id) {

                System.out.println("Customer Name: " + customer.getName());
                System.out.printf("Account Balance: %.2f%n", customer.getBalance());

                return;
            }
        }

        System.out.println("Customer not found.");
    }

    // Remove a customer from the bank system.
    public static void removeCustomer() {

        System.out.print("Enter customer ID to remove: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        for (Customer customer : customers) {

            if (customer.getId() == id) {

                customers.remove(customer);

                System.out.println("Customer removed successfully!");
                return;
            }
        }

        System.out.println("Customer not found.");
    }

    // Customer class represents a single bank customer.
    static class Customer {

        private int id;
        private String name;
        private double balance;

        public Customer(int id, String name, double balance) {
            this.id = id;
            this.name = name;
            this.balance = balance;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public double getBalance() {
            return balance;
        }

        // Add money to the customer's account.
        public void deposit(double amount) {
            balance += amount;
        }

        // Withdraw money if the account has sufficient balance.
        public boolean withdraw(double amount) {

            if (amount > balance) {
                return false;
            }

            balance -= amount;
            return true;
        }

        @Override
        public String toString() {
            return "ID: " + id
                    + " | Name: " + name
                    + " | Balance: " + String.format("%.2f", balance);
        }
    }
}
