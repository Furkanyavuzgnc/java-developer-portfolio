
// 19-ECommerceShoppingCart.java
// Author: Furkan Yavuz Genç
// Description: A simple e-commerce shopping cart system that allows users to
// view products, add products to the cart, remove products, and calculate the total price.

import java.util.ArrayList;
import java.util.Scanner;

public class ECommerceShoppingCart {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<Product> products = new ArrayList<>();
    static ArrayList<CartItem> cart = new ArrayList<>();

    public static void main(String[] args) {

        addSampleProducts();

        int choice;

        do {
            System.out.println("\n===== E-COMMERCE SHOPPING CART =====");
            System.out.println("1. View Products");
            System.out.println("2. Add Product to Cart");
            System.out.println("3. View Shopping Cart");
            System.out.println("4. Remove Product from Cart");
            System.out.println("5. Clear Shopping Cart");
            System.out.println("6. Checkout");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    viewProducts();
                    break;
                case 2:
                    addProductToCart();
                    break;
                case 3:
                    viewShoppingCart();
                    break;
                case 4:
                    removeProductFromCart();
                    break;
                case 5:
                    clearShoppingCart();
                    break;
                case 6:
                    checkout();
                    break;
                case 7:
                    System.out.println("Thank you for visiting our store!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 7);

        scanner.close();
    }

    // Add sample products to the store.
    public static void addSampleProducts() {
        products.add(new Product(1, "Laptop", 25000.00, 10));
        products.add(new Product(2, "Smartphone", 15000.00, 15));
        products.add(new Product(3, "Headphones", 1200.00, 20));
        products.add(new Product(4, "Keyboard", 850.00, 12));
        products.add(new Product(5, "Mouse", 450.00, 25));
        products.add(new Product(6, "Monitor", 7500.00, 8));
    }

    // Display all available products.
    public static void viewProducts() {
        System.out.println("\n===== AVAILABLE PRODUCTS =====");

        if (products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }

        for (Product product : products) {
            System.out.println(product);
        }
    }

    // Add a selected product to the shopping cart.
    public static void addProductToCart() {
        viewProducts();

        if (products.isEmpty()) {
            return;
        }

        System.out.print("\nEnter product ID: ");
        int productId = readInt();

        Product selectedProduct = findProductById(productId);

        if (selectedProduct == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.print("Enter quantity: ");
        int quantity = readInt();

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        if (quantity > selectedProduct.getStock()) {
            System.out.println("Not enough stock available.");
            return;
        }

        CartItem existingItem = findCartItem(productId);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
        } else {
            cart.add(new CartItem(selectedProduct, quantity));
        }

        selectedProduct.setStock(selectedProduct.getStock() - quantity);

        System.out.println(quantity + " x " + selectedProduct.getName()
                + " added to your cart successfully.");
    }

    // Display all items currently in the shopping cart.
    public static void viewShoppingCart() {
        System.out.println("\n===== YOUR SHOPPING CART =====");

        if (cart.isEmpty()) {
            System.out.println("Your shopping cart is empty.");
            return;
        }

        for (CartItem item : cart) {
            System.out.println(item);
        }

        System.out.printf("Total Price: %.2f TL%n", calculateTotal());
    }

    // Remove a product from the shopping cart and restore its stock.
    public static void removeProductFromCart() {
        if (cart.isEmpty()) {
            System.out.println("Your shopping cart is empty.");
            return;
        }

        viewShoppingCart();

        System.out.print("\nEnter product ID to remove: ");
        int productId = readInt();

        CartItem selectedItem = findCartItem(productId);

        if (selectedItem == null) {
            System.out.println("Product is not in your shopping cart.");
            return;
        }

        Product product = selectedItem.getProduct();
        product.setStock(product.getStock() + selectedItem.getQuantity());

        cart.remove(selectedItem);

        System.out.println(product.getName() + " removed from your cart.");
    }

    // Remove all items from the shopping cart and restore their stock.
    public static void clearShoppingCart() {
        if (cart.isEmpty()) {
            System.out.println("Your shopping cart is already empty.");
            return;
        }

        for (CartItem item : cart) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
        }

        cart.clear();

        System.out.println("Shopping cart cleared successfully.");
    }

    // Complete the purchase and clear the cart.
    public static void checkout() {
        if (cart.isEmpty()) {
            System.out.println("Your shopping cart is empty.");
            return;
        }

        viewShoppingCart();

        System.out.print("\nDo you want to complete the purchase? (Y/N): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("Y")) {
            double total = calculateTotal();

            System.out.printf("\nPayment successful! Total paid: %.2f TL%n", total);
            System.out.println("Thank you for your purchase!");

            cart.clear();
        } else {
            System.out.println("Checkout cancelled.");
        }
    }

    // Calculate the total price of all items in the cart.
    public static double calculateTotal() {
        double total = 0;

        for (CartItem item : cart) {
            total += item.getSubtotal();
        }

        return total;
    }

    // Find a product by its ID.
    public static Product findProductById(int productId) {
        for (Product product : products) {
            if (product.getId() == productId) {
                return product;
            }
        }

        return null;
    }

    // Find a cart item by its product ID.
    public static CartItem findCartItem(int productId) {
        for (CartItem item : cart) {
            if (item.getProduct().getId() == productId) {
                return item;
            }
        }

        return null;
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

    // Product class represents a product in the store.
    static class Product {
        private int id;
        private String name;
        private double price;
        private int stock;

        public Product(int id, String name, double price, int stock) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.stock = stock;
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

        public int getStock() {
            return stock;
        }

        public void setStock(int stock) {
            this.stock = stock;
        }

        @Override
        public String toString() {
            return "ID: " + id
                    + " | Product: " + name
                    + " | Price: " + String.format("%.2f TL", price)
                    + " | Stock: " + stock;
        }
    }

    // CartItem class represents a product and its quantity in the cart.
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

        public double getSubtotal() {
            return product.getPrice() * quantity;
        }

        @Override
        public String toString() {
            return product.getName()
                    + " | Quantity: " + quantity
                    + " | Unit Price: " + String.format("%.2f TL", product.getPrice())
                    + " | Subtotal: " + String.format("%.2f TL", getSubtotal());
        }
    }
}
