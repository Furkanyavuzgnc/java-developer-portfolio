
// 14-InventoryManagementSystem.java
// Author: Furkan Yavuz Genç
// Description: A simple inventory management system that allows users to add, view, search, update, and remove products while tracking stock quantities.

import java.util.ArrayList;
import java.util.Scanner;

public class InventoryManagementSystem {

    // Store all products in an ArrayList.
    static ArrayList<Product> products = new ArrayList<>();

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== INVENTORY MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Product");
            System.out.println("2. View All Products");
            System.out.println("3. Search Product");
            System.out.println("4. Update Product Stock");
            System.out.println("5. Remove Product");
            System.out.println("6. View Total Inventory Value");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addProduct();
                    break;

                case 2:
                    viewProducts();
                    break;

                case 3:
                    searchProduct();
                    break;

                case 4:
                    updateStock();
                    break;

                case 5:
                    removeProduct();
                    break;

                case 6:
                    viewTotalInventoryValue();
                    break;

                case 7:
                    System.out.println("Exiting Inventory Management System...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 7);

        scanner.close();
    }

    // Add a new product to the inventory.
    public static void addProduct() {

        System.out.print("Enter product ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        // Check if the product ID already exists.
        for (Product product : products) {
            if (product.getId() == id) {
                System.out.println("A product with this ID already exists.");
                return;
            }
        }

        System.out.print("Enter product name: ");
        String name = scanner.nextLine();

        System.out.print("Enter product price: ");
        double price = scanner.nextDouble();

        System.out.print("Enter product quantity: ");
        int quantity = scanner.nextInt();
        scanner.nextLine();

        if (price < 0 || quantity < 0) {
            System.out.println("Price and quantity cannot be negative.");
            return;
        }

        Product newProduct = new Product(id, name, price, quantity);

        products.add(newProduct);

        System.out.println("Product added successfully!");
    }

    // Display all products in the inventory.
    public static void viewProducts() {

        if (products.isEmpty()) {
            System.out.println("No products available in the inventory.");
            return;
        }

        System.out.println("\n===== PRODUCT LIST =====");

        for (int i = 0; i < products.size(); i++) {
            System.out.println((i + 1) + ". " + products.get(i));
        }
    }

    // Search for a product by its ID.
    public static void searchProduct() {

        System.out.print("Enter product ID to search: ");
        int searchId = scanner.nextInt();
        scanner.nextLine();

        for (Product product : products) {

            if (product.getId() == searchId) {
                System.out.println("Product found: " + product);
                return;
            }
        }

        System.out.println("Product not found.");
    }

    // Update the stock quantity of an existing product.
    public static void updateStock() {

        System.out.print("Enter product ID: ");
        int id = scanner.nextInt();

        for (Product product : products) {

            if (product.getId() == id) {

                System.out.println("Current Stock: " + product.getQuantity());

                System.out.print("Enter new stock quantity: ");
                int newQuantity = scanner.nextInt();
                scanner.nextLine();

                if (newQuantity < 0) {
                    System.out.println("Stock quantity cannot be negative.");
                    return;
                }

                product.setQuantity(newQuantity);

                System.out.println("Product stock updated successfully!");
                return;
            }
        }

        scanner.nextLine();
        System.out.println("Product not found.");
    }

    // Remove a product from the inventory.
    public static void removeProduct() {

        System.out.print("Enter product ID to remove: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        for (Product product : products) {

            if (product.getId() == id) {
                products.remove(product);
                System.out.println("Product removed successfully!");
                return;
            }
        }

        System.out.println("Product not found.");
    }

    // Calculate and display the total value of all inventory products.
    public static void viewTotalInventoryValue() {

        if (products.isEmpty()) {
            System.out.println("No products available to calculate inventory value.");
            return;
        }

        double totalValue = 0;

        for (Product product : products) {
            totalValue += product.getPrice() * product.getQuantity();
        }

        System.out.printf("Total Inventory Value: %.2f%n", totalValue);
    }

    // Product class represents a single inventory product.
    static class Product {

        private int id;
        private String name;
        private double price;
        private int quantity;

        public Product(int id, String name, double price, int quantity) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        @Override
        public String toString() {
            return "ID: " + id
                    + " | Name: " + name
                    + " | Price: " + String.format("%.2f", price)
                    + " | Quantity: " + quantity
                    + " | Total Value: " + String.format("%.2f", price * quantity);
        }
    }
}
