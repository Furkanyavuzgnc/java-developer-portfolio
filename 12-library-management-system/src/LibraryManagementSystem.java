
// 12-LibraryManagementSystem.java
// Author: Furkan Yavuz Genç
// Description: A simple library management system that allows users to add, search, borrow, and return books.

import java.util.ArrayList;
import java.util.Scanner;

public class LibraryManagementSystem {

    // Store all books in an ArrayList.
    static ArrayList<Book> books = new ArrayList<>();

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Search Book");
            System.out.println("4. Borrow Book");
            System.out.println("5. Return Book");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addBook();
                    break;

                case 2:
                    viewBooks();
                    break;

                case 3:
                    searchBook();
                    break;

                case 4:
                    borrowBook();
                    break;

                case 5:
                    returnBook();
                    break;

                case 6:
                    System.out.println("Exiting Library Management System...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 6);

        scanner.close();
    }

    // Add a new book to the library.
    public static void addBook() {

        System.out.print("Enter book title: ");
        String title = scanner.nextLine();

        System.out.print("Enter author name: ");
        String author = scanner.nextLine();

        Book newBook = new Book(title, author);

        books.add(newBook);

        System.out.println("Book added successfully!");
    }

    // Display all books.
    public static void viewBooks() {

        if (books.isEmpty()) {
            System.out.println("No books available in the library.");
            return;
        }

        System.out.println("\n===== BOOK LIST =====");

        for (int i = 0; i < books.size(); i++) {
            System.out.println((i + 1) + ". " + books.get(i));
        }
    }

    // Search for a book by its title.
    public static void searchBook() {

        System.out.print("Enter book title to search: ");
        String searchTitle = scanner.nextLine();

        boolean found = false;

        for (Book book : books) {

            if (book.getTitle().equalsIgnoreCase(searchTitle)) {
                System.out.println("Book found: " + book);
                found = true;
            }
        }

        if (!found) {
            System.out.println("Book not found.");
        }
    }

    // Borrow a book if it is available.
    public static void borrowBook() {

        System.out.print("Enter book title to borrow: ");
        String title = scanner.nextLine();

        for (Book book : books) {

            if (book.getTitle().equalsIgnoreCase(title)) {

                if (book.isAvailable()) {
                    book.setAvailable(false);
                    System.out.println("You have successfully borrowed the book.");
                } else {
                    System.out.println("This book is already borrowed.");
                }

                return;
            }
        }

        System.out.println("Book not found.");
    }

    // Return a borrowed book.
    public static void returnBook() {

        System.out.print("Enter book title to return: ");
        String title = scanner.nextLine();

        for (Book book : books) {

            if (book.getTitle().equalsIgnoreCase(title)) {

                if (!book.isAvailable()) {
                    book.setAvailable(true);
                    System.out.println("Book returned successfully!");
                } else {
                    System.out.println("This book is already available.");
                }

                return;
            }
        }

        System.out.println("Book not found.");
    }

    // Book class represents a single book.
    static class Book {

        private String title;
        private String author;
        private boolean available;

        public Book(String title, String author) {
            this.title = title;
            this.author = author;
            this.available = true;
        }

        public String getTitle() {
            return title;
        }

        public boolean isAvailable() {
            return available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        @Override
        public String toString() {
            String status = available ? "Available" : "Borrowed";

            return "Title: " + title
                    + " | Author: " + author
                    + " | Status: " + status;
        }
    }
}
