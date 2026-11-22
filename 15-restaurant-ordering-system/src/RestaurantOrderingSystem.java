
// 15-RestaurantOrderingSystem.java
// Author: Furkan Yavuz Genç
// Description: A simple restaurant ordering system that allows customers to view the menu, place orders, view their orders, remove items, and calculate the total bill.

import java.util.ArrayList;
import java.util.Scanner;

public class RestaurantOrderingSystem {

    // Store all menu items in an ArrayList.
    static ArrayList<MenuItem> menu = new ArrayList<>();

    // Store all customer orders in an ArrayList.
    static ArrayList<OrderItem> orders = new ArrayList<>();

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        // Add sample products to the restaurant menu.
        initializeMenu();

        int choice;

        do {
            System.out.println("\n===== RESTAURANT ORDERING SYSTEM =====");
            System.out.println("1. View Menu");
            System.out.println("2. Place Order");
            System.out.println("3. View Current Order");
            System.out.println("4. Remove Item from Order");
            System.out.println("5. Calculate Total Bill");
            System.out.println("6. Clear Order");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    viewMenu();
                    break;

                case 2:
                    placeOrder();
                    break;

                case 3:
                    viewOrder();
                    break;

                case 4:
                    removeOrderItem();
                    break;

                case 5:
                    calculateTotalBill();
                    break;

                case 6:
                    clearOrder();
                    break;

                case 7:
                    System.out.println("Exiting Restaurant Ordering System...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 7);

        scanner.close();
    }

    // Initialize the restaurant menu with sample items.
    public static void initializeMenu() {

        menu.add(new MenuItem(1, "Burger", 120.00));
        menu.add(new MenuItem(2, "Pizza", 180.00));
        menu.add(new MenuItem(3, "Pasta", 150.00));
        menu.add(new MenuItem(4, "Sandwich", 90.00));
        menu.add(new MenuItem(5, "Salad", 75.00));
        menu.add(new MenuItem(6, "Cola", 30.00));
        menu.add(new MenuItem(7, "Coffee", 45.00));
    }

    // Display all available menu items.
    public static void viewMenu() {

        System.out.println("\n===== RESTAURANT MENU =====");

        for (MenuItem item : menu) {
            System.out.println(item);
        }
    }

    // Allow customers to select menu items and place orders.
    public static void placeOrder() {

        viewMenu();

        System.out.print("\nEnter menu item ID: ");
        int id = scanner.nextInt();

        System.out.print("Enter quantity: ");
        int quantity = scanner.nextInt();
        scanner.nextLine();

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        for (MenuItem item : menu) {

            if (item.getId() == id) {

                // Check if the item already exists in the order.
                for (OrderItem order : orders) {

                    if (order.getMenuItem().getId() == id) {
                        order.setQuantity(order.getQuantity() + quantity);

                        System.out.println("Order quantity updated successfully!");
                        return;
                    }
                }

                // Add a new item to the customer order.
                orders.add(new OrderItem(item, quantity));

                System.out.println("Item added to your order successfully!");
                return;
            }
        }

        System.out.println("Menu item not found.");
    }

    // Display all items in the current customer order.
    public static void viewOrder() {

        if (orders.isEmpty()) {
            System.out.println("Your order is currently empty.");
            return;
        }

        System.out.println("\n===== CURRENT ORDER =====");

        for (int i = 0; i < orders.size(); i++) {
            System.out.println((i + 1) + ". " + orders.get(i));
        }
    }

    // Remove an item from the current order using its menu ID.
    public static void removeOrderItem() {

        if (orders.isEmpty()) {
            System.out.println("Your order is empty.");
            return;
        }

        viewOrder();

        System.out.print("\nEnter menu item ID to remove: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        for (OrderItem order : orders) {

            if (order.getMenuItem().getId() == id) {
                orders.remove(order);

                System.out.println("Item removed from your order successfully!");
                return;
            }
        }

        System.out.println("Item not found in your order.");
    }

    // Calculate and display the total bill.
    public static void calculateTotalBill() {

        if (orders.isEmpty()) {
            System.out.println("Your order is empty.");
            return;
        }

        double total = 0;

        System.out.println("\n===== BILL DETAILS =====");

        for (OrderItem order : orders) {

            double itemTotal = order.getMenuItem().getPrice()
                    * order.getQuantity();

            total += itemTotal;

            System.out.printf(
                    "%s x %d = %.2f%n",
                    order.getMenuItem().getName(),
                    order.getQuantity(),
                    itemTotal
            );
        }

        System.out.println("------------------------------");
        System.out.printf("Total Bill: %.2f%n", total);
    }

    // Remove all items from the current customer order.
    public static void clearOrder() {

        if (orders.isEmpty()) {
            System.out.println("Your order is already empty.");
            return;
        }

        orders.clear();

        System.out.println("Your order has been cleared successfully!");
    }

    // MenuItem class represents a single restaurant menu item.
    static class MenuItem {

        private int id;
        private String name;
        private double price;

        public MenuItem(int id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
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

        @Override
        public String toString() {
            return "ID: " + id
                    + " | Name: " + name
                    + " | Price: " + String.format("%.2f", price);
        }
    }

    // OrderItem class represents an item added to a customer order.
    static class OrderItem {

        private MenuItem menuItem;
        private int quantity;

        public OrderItem(MenuItem menuItem, int quantity) {
            this.menuItem = menuItem;
            this.quantity = quantity;
        }

        public MenuItem getMenuItem() {
            return menuItem;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        @Override
        public String toString() {
            return "Item: " + menuItem.getName()
                    + " | Quantity: " + quantity
                    + " | Unit Price: " + String.format("%.2f", menuItem.getPrice())
                    + " | Subtotal: " + String.format("%.2f", menuItem.getPrice() * quantity);
        }
    }
}
