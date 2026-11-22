
// 28-NewsArchiveSearchSystem.java
// Author: Furkan Yavuz Genç
// Description: A news archive management system that allows users to
// add, view, search, update, and delete news articles using file storage.

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class NewsArchiveSearchSystem {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<News> newsList = new ArrayList<>();

    static final String FILE_NAME = "news_archive.txt";

    public static void main(String[] args) {

        loadNewsFromFile();

        int choice;

        do {
            System.out.println("\n===== NEWS ARCHIVE SEARCH SYSTEM =====");
            System.out.println("1. Add News");
            System.out.println("2. View All News");
            System.out.println("3. Search News");
            System.out.println("4. Update News");
            System.out.println("5. Delete News");
            System.out.println("6. View News Statistics");
            System.out.println("7. View News by Category");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    addNews();
                    break;
                case 2:
                    viewAllNews();
                    break;
                case 3:
                    searchNews();
                    break;
                case 4:
                    updateNews();
                    break;
                case 5:
                    deleteNews();
                    break;
                case 6:
                    viewStatistics();
                    break;
                case 7:
                    viewNewsByCategory();
                    break;
                case 8:
                    saveNewsToFile();
                    System.out.println("News archive saved. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 8);

        scanner.close();
    }

    // Add a new news article to the archive.
    public static void addNews() {

        System.out.println("\n===== ADD NEWS =====");

        System.out.print("Enter news ID: ");
        int id = readInt();

        if (findNewsById(id) != null) {
            System.out.println("News ID already exists.");
            return;
        }

        System.out.print("Enter news title: ");
        String title = scanner.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("Title cannot be empty.");
            return;
        }

        System.out.print("Enter news category: ");
        String category = scanner.nextLine().trim();

        if (category.isEmpty()) {
            System.out.println("Category cannot be empty.");
            return;
        }

        System.out.print("Enter author name: ");
        String author = scanner.nextLine().trim();

        if (author.isEmpty()) {
            System.out.println("Author cannot be empty.");
            return;
        }

        System.out.print("Enter news content: ");
        String content = scanner.nextLine().trim();

        if (content.isEmpty()) {
            System.out.println("News content cannot be empty.");
            return;
        }

        String date = LocalDate.now().toString();

        News news = new News(
                id, title, category, author, content, date
        );

        newsList.add(news);

        saveNewsToFile();

        System.out.println("News added successfully!");
    }

    // Display all news articles.
    public static void viewAllNews() {

        System.out.println("\n===== ALL NEWS ARTICLES =====");

        if (newsList.isEmpty()) {
            System.out.println("No news articles found.");
            return;
        }

        for (News news : newsList) {

            System.out.println(news);

            System.out.println("-----------------------------------");
        }

        System.out.println("Total News Articles: " + newsList.size());
    }

    // Search news by title, category, author, or content.
    public static void searchNews() {

        System.out.println("\n===== SEARCH NEWS =====");

        System.out.print("Enter search keyword: ");
        String keyword = scanner.nextLine().trim();

        if (keyword.isEmpty()) {
            System.out.println("Search keyword cannot be empty.");
            return;
        }

        boolean found = false;

        for (News news : newsList) {

            if (news.getTitle().toLowerCase()
                    .contains(keyword.toLowerCase())
                    || news.getCategory().toLowerCase()
                    .contains(keyword.toLowerCase())
                    || news.getAuthor().toLowerCase()
                    .contains(keyword.toLowerCase())
                    || news.getContent().toLowerCase()
                    .contains(keyword.toLowerCase())) {

                System.out.println("\n" + news);

                System.out.println("-----------------------------------");

                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching news articles found.");
        }
    }

    // Update an existing news article.
    public static void updateNews() {

        System.out.println("\n===== UPDATE NEWS =====");

        System.out.print("Enter news ID: ");
        int id = readInt();

        News news = findNewsById(id);

        if (news == null) {
            System.out.println("News article not found.");
            return;
        }

        System.out.println("\nCurrent News Information:");
        System.out.println(news);

        System.out.println("\nLeave fields empty to keep current values.");

        System.out.print("New title: ");
        String title = scanner.nextLine().trim();

        System.out.print("New category: ");
        String category = scanner.nextLine().trim();

        System.out.print("New author: ");
        String author = scanner.nextLine().trim();

        System.out.print("New content: ");
        String content = scanner.nextLine().trim();

        if (!title.isEmpty()) {
            news.setTitle(title);
        }

        if (!category.isEmpty()) {
            news.setCategory(category);
        }

        if (!author.isEmpty()) {
            news.setAuthor(author);
        }

        if (!content.isEmpty()) {
            news.setContent(content);
        }

        saveNewsToFile();

        System.out.println("News updated successfully!");
    }

    // Delete a news article from the archive.
    public static void deleteNews() {

        System.out.println("\n===== DELETE NEWS =====");

        System.out.print("Enter news ID: ");
        int id = readInt();

        News news = findNewsById(id);

        if (news == null) {
            System.out.println("News article not found.");
            return;
        }

        System.out.println("\nNews to be deleted:");
        System.out.println(news);

        System.out.print("Are you sure? (Y/N): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("Y")) {

            newsList.remove(news);

            saveNewsToFile();

            System.out.println("News deleted successfully!");

        } else {

            System.out.println("Delete operation cancelled.");
        }
    }

    // Find a news article using its ID.
    public static News findNewsById(int id) {

        for (News news : newsList) {

            if (news.getId() == id) {
                return news;
            }
        }

        return null;
    }

    // Display statistics about archived news.
    public static void viewStatistics() {

        System.out.println("\n===== NEWS ARCHIVE STATISTICS =====");

        if (newsList.isEmpty()) {
            System.out.println("No news data available.");
            return;
        }

        ArrayList<String> categories = new ArrayList<>();

        for (News news : newsList) {

            String category = news.getCategory();

            if (!categories.contains(category)) {
                categories.add(category);
            }
        }

        System.out.println("Total News Articles: " + newsList.size());

        System.out.println("Total Categories: " + categories.size());

        System.out.println("\nCategory Breakdown:");

        for (String category : categories) {

            int count = 0;

            for (News news : newsList) {

                if (news.getCategory().equalsIgnoreCase(category)) {
                    count++;
                }
            }

            System.out.println(category + ": " + count + " article(s)");
        }
    }

    // Display news articles belonging to a specific category.
    public static void viewNewsByCategory() {

        System.out.println("\n===== NEWS BY CATEGORY =====");

        System.out.print("Enter category: ");
        String category = scanner.nextLine().trim();

        if (category.isEmpty()) {
            System.out.println("Category cannot be empty.");
            return;
        }

        boolean found = false;

        for (News news : newsList) {

            if (news.getCategory().equalsIgnoreCase(category)) {

                System.out.println("\n" + news);

                System.out.println("-----------------------------------");

                found = true;
            }
        }

        if (!found) {
            System.out.println("No news found in this category.");
        }
    }

    // Save all news articles to a text file.
    public static void saveNewsToFile() {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (News news : newsList) {

                writer.write(
                        news.getId() + "|" +
                                news.getTitle() + "|" +
                                news.getCategory() + "|" +
                                news.getAuthor() + "|" +
                                news.getContent() + "|" +
                                news.getDate()
                );

                writer.newLine();
            }

        } catch (IOException e) {

            System.out.println("Error saving news archive: " + e.getMessage());
        }
    }

    // Load news articles from a text file.
    public static void loadNewsFromFile() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No previous news archive found.");
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|", 6);

                if (parts.length == 6) {

                    try {

                        News news = new News(
                                Integer.parseInt(parts[0]),
                                parts[1],
                                parts[2],
                                parts[3],
                                parts[4],
                                parts[5]
                        );

                        newsList.add(news);

                    } catch (NumberFormatException e) {

                        System.out.println("Invalid news record skipped.");
                    }
                }
            }

            System.out.println(
                    newsList.size() + " news article(s) loaded."
            );

        } catch (IOException e) {

            System.out.println("Error loading news archive: " + e.getMessage());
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

    // News class represents a single news article.
    static class News {

        private int id;
        private String title;
        private String category;
        private String author;
        private String content;
        private String date;

        public News(int id, String title, String category,
                    String author, String content, String date) {

            this.id = id;
            this.title = title;
            this.category = category;
            this.author = author;
            this.content = content;
            this.date = date;
        }

        public int getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getCategory() {
            return category;
        }

        public String getAuthor() {
            return author;
        }

        public String getContent() {
            return content;
        }

        public String getDate() {
            return date;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public void setAuthor(String author) {
            this.author = author;
        }

        public void setContent(String content) {
            this.content = content;
        }

        @Override
        public String toString() {

            return "News ID: " + id
                    + "\nTitle: " + title
                    + "\nCategory: " + category
                    + "\nAuthor: " + author
                    + "\nContent: " + content
                    + "\nPublication Date: " + date;
        }
    }
}
