// 50-MiniEcommerceSystem.java
// Author: Furkan Yavuz Genç
// Description: A mini e-commerce system that allows users to browse products, manage shopping carts, and place orders.

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class MiniEcommerceSystem {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ArrayList<Product> products = new ArrayList<>();
    private static final HashMap<Integer, CartItem> cart = new HashMap<>();

    private static int nextOrderId = 1001;

    public static void main(String[] args) {

        initializeProducts();

        boolean running = true;

        System.out.println("===== MINI E-COMMERCE SYSTEM =====");
        System.out.println("Welcome to JavaStore!");

        while (running) {

            displayMenu();

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    displayProducts();
                    break;

                case 2:
                    searchProduct();
                    break;

                case 3:
                    addToCart();
                    break;

                case 4:
                    removeFromCart();
                    break;

                case 5:
                    viewCart();
                    break;

                case 6:
                    checkout();
                    break;

                case 7:
                    running = false;
                    System.out.println("Thank you for shopping at JavaStore!");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }

        scanner.close();
    }

    // Initialize sample products
    private static void initializeProducts() {

        products.add(new Product(1, "Laptop", "Electronics",
                new BigDecimal("25000.00"), 10));

        products.add(new Product(2, "Smartphone", "Electronics",
                new BigDecimal("15000.00"), 15));

        products.add(new Product(3, "Headphones", "Accessories",
                new BigDecimal("1200.00"), 20));

        products.add(new Product(4, "Keyboard", "Accessories",
                new BigDecimal("850.00"), 12));

        products.add(new Product(5, "Gaming Mouse", "Accessories",
                new BigDecimal("650.00"), 18));

        products.add(new Product(6, "Monitor", "Electronics",
                new BigDecimal("7500.00"), 8));
    }

    // Display main menu
    private static void displayMenu() {

        System.out.println("\n===== MAIN MENU =====");
        System.out.println("1. Display Products");
        System.out.println("2. Search Product");
        System.out.println("3. Add Product to Cart");
        System.out.println("4. Remove Product from Cart");
        System.out.println("5. View Shopping Cart");
        System.out.println("6. Checkout");
        System.out.println("7. Exit");
        System.out.println("=====================");
    }

    // Display all available products
    private static void displayProducts() {

        System.out.println("\n===== AVAILABLE PRODUCTS =====");

        System.out.printf("%-5s %-20s %-15s %-12s %-10s%n",
                "ID", "Name", "Category", "Price", "Stock");

        System.out.println("---------------------------------------------------------------");

        for (Product product : products) {
            product.displayProduct();
        }
    }

    // Search for a product by name
    private static void searchProduct() {

        System.out.print("\nEnter product name: ");
        String searchName = scanner.nextLine().trim();

        if (searchName.isEmpty()) {
            System.out.println("Product name cannot be empty!");
            return;
        }

        boolean found = false;

        for (Product product : products) {

            if (product.getName().toLowerCase()
                    .contains(searchName.toLowerCase())) {

                System.out.println("\nProduct found:");
                product.displayProduct();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching product found.");
        }
    }

    // Add a product to the shopping cart
    private static void addToCart() {

        displayProducts();

        int productId = readInt("\nEnter product ID: ");

        Product product = findProductById(productId);

        if (product == null) {
            System.out.println("Product not found!");
            return;
        }

        int quantity = readInt("Enter quantity: ");

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero!");
            return;
        }

        CartItem existingItem = cart.get(productId);

        int currentQuantity = existingItem == null
                ? 0 : existingItem.getQuantity();

        if (currentQuantity + quantity > product.getStock()) {
            System.out.println("Not enough stock available!");
            System.out.println("Available stock: " + product.getStock());
            return;
        }

        if (existingItem == null) {

            cart.put(productId, new CartItem(product, quantity));

        } else {

            existingItem.setQuantity(currentQuantity + quantity);
        }

        System.out.println("Product added to cart successfully!");
    }

    // Remove a product from the shopping cart
    private static void removeFromCart() {

        if (cart.isEmpty()) {
            System.out.println("Your shopping cart is empty!");
            return;
        }

        viewCart();

        int productId = readInt("\nEnter product ID to remove: ");

        CartItem removedItem = cart.remove(productId);

        if (removedItem != null) {
            System.out.println("Product removed from cart successfully!");
        } else {
            System.out.println("Product not found in your cart!");
        }
    }

    // Display shopping cart
    private static void viewCart() {

        System.out.println("\n===== SHOPPING CART =====");

        if (cart.isEmpty()) {
            System.out.println("Your shopping cart is empty.");
            return;
        }

        System.out.printf("%-5s %-20s %-10s %-12s %-12s%n",
                "ID", "Product", "Quantity", "Unit Price", "Total");

        System.out.println("---------------------------------------------------------------");

        for (CartItem item : cart.values()) {
            item.displayCartItem();
        }

        System.out.println("---------------------------------------------------------------");
        System.out.println("Total Amount: $" + calculateTotal());
    }

    // Calculate shopping cart total
    private static BigDecimal calculateTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart.values()) {

            BigDecimal itemTotal = item.getProduct()
                    .getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(itemTotal);
        }

        return total;
    }

    // Complete the order
    private static void checkout() {

        if (cart.isEmpty()) {
            System.out.println("Your shopping cart is empty!");
            return;
        }

        // Check stock again before completing the order
        for (CartItem item : cart.values()) {

            if (item.getQuantity() > item.getProduct().getStock()) {
                System.out.println("Checkout failed! Insufficient stock for "
                        + item.getProduct().getName());
                return;
            }
        }

        viewCart();

        System.out.print("\nDo you want to complete your order? (yes/no): ");
        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Checkout cancelled.");
            return;
        }

        // Update product stocks
        for (CartItem item : cart.values()) {

            Product product = item.getProduct();

            product.setStock(product.getStock() - item.getQuantity());
        }

        BigDecimal orderTotal = calculateTotal();

        System.out.println("\n===== ORDER CONFIRMATION =====");
        System.out.println("Order ID: " + nextOrderId++);
        System.out.println("Order Status: Completed");
        System.out.println("Total Payment: $" + orderTotal);
        System.out.println("Your order has been placed successfully!");

        cart.clear();

        System.out.println("Shopping cart has been cleared.");
    }

    // Find product using its ID
    private static Product findProductById(int productId) {

        for (Product product : products) {

            if (product.getId() == productId) {
                return product;
            }
        }

        return null;
    }

    // Read integer input safely
    private static int readInt(String message) {

        while (true) {

            System.out.print(message);

            try {

                int value = Integer.parseInt(scanner.nextLine().trim());

                return value;

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid integer!");
            }
        }
    }

    // Product class
    static class Product {

        private int id;
        private String name;
        private String category;
        private BigDecimal price;
        private int stock;

        public Product(int id, String name, String category,
                       BigDecimal price, int stock) {

            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.stock = stock;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public int getStock() {
            return stock;
        }

        public void setStock(int stock) {
            this.stock = stock;
        }

        public void displayProduct() {

            System.out.printf("%-5d %-20s %-15s $%-11s %-10d%n",
                    id, name, category, price, stock);
        }
    }

    // Shopping cart item class
    static class CartItem {

        private Product product;
        private int quantity;

        public CartItem(Product product, int quantity) {

            this.product = product;
            this.quantity = quantity;
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public void displayCartItem() {

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            System.out.printf("%-5d %-20s %-10d $%-11s $%-11s%n",
                    product.getId(),
                    product.getName(),
                    quantity,
                    product.getPrice(),
                    itemTotal);
        }
    }
}