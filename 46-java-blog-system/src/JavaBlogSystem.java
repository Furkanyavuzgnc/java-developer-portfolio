// 46-JavaBlogSystem.java
// Author: Furkan Yavuz Genç
// Description: A blog management system that allows users to
// create, view, search, update, and delete blog posts.

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class JavaBlogSystem {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<BlogPost> posts = new ArrayList<>();

    static final String FILE_NAME = "blog_posts.txt";

    public static void main(String[] args) {

        loadPostsFromFile();

        int choice;

        do {
            System.out.println("\n===== JAVA BLOG SYSTEM =====");
            System.out.println("1. Create Blog Post");
            System.out.println("2. View All Blog Posts");
            System.out.println("3. Search Blog Post");
            System.out.println("4. Update Blog Post");
            System.out.println("5. Delete Blog Post");
            System.out.println("6. View Posts by Author");
            System.out.println("7. Save Blog Posts");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    createPost();
                    break;

                case 2:
                    viewAllPosts();
                    break;

                case 3:
                    searchPost();
                    break;

                case 4:
                    updatePost();
                    break;

                case 5:
                    deletePost();
                    break;

                case 6:
                    viewPostsByAuthor();
                    break;

                case 7:
                    savePostsToFile();
                    break;

                case 8:
                    savePostsToFile();
                    System.out.println("Exiting Java Blog System...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 8);

        scanner.close();
    }

    // Create a new blog post.
    public static void createPost() {

        System.out.println("\n===== CREATE BLOG POST =====");

        System.out.print("Enter post ID: ");
        int id = readInt();

        if (findPost(id) != null) {
            System.out.println("A post with this ID already exists.");
            return;
        }

        System.out.print("Enter post title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Enter author name: ");
        String author = scanner.nextLine().trim();

        System.out.print("Enter post category: ");
        String category = scanner.nextLine().trim();

        System.out.println("Enter post content:");
        String content = scanner.nextLine().trim();

        if (id <= 0 || title.isEmpty() || author.isEmpty()
                || category.isEmpty() || content.isEmpty()) {

            System.out.println("Invalid blog post information.");
            return;
        }

        BlogPost post = new BlogPost(
                id, title, author, category, content
        );

        posts.add(post);

        savePostsToFile();

        System.out.println("Blog post created successfully!");
    }

    // Display all blog posts.
    public static void viewAllPosts() {

        System.out.println("\n===== ALL BLOG POSTS =====");

        if (posts.isEmpty()) {
            System.out.println("No blog posts found.");
            return;
        }

        for (BlogPost post : posts) {

            System.out.println(post);

            System.out.println("-----------------------------------");
        }
    }

    // Search for a blog post using its title.
    public static void searchPost() {

        System.out.println("\n===== SEARCH BLOG POST =====");

        System.out.print("Enter post title or keyword: ");

        String keyword = scanner.nextLine().trim();

        boolean found = false;

        for (BlogPost post : posts) {

            if (post.getTitle().toLowerCase()
                    .contains(keyword.toLowerCase())) {

                System.out.println(post);

                System.out.println("-----------------------------------");

                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching blog post found.");
        }
    }

    // Update an existing blog post.
    public static void updatePost() {

        System.out.println("\n===== UPDATE BLOG POST =====");

        System.out.print("Enter post ID to update: ");

        int id = readInt();

        BlogPost post = findPost(id);

        if (post == null) {
            System.out.println("Blog post not found.");
            return;
        }

        System.out.print("Enter new title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Enter new author: ");
        String author = scanner.nextLine().trim();

        System.out.print("Enter new category: ");
        String category = scanner.nextLine().trim();

        System.out.println("Enter new content:");
        String content = scanner.nextLine().trim();

        if (title.isEmpty() || author.isEmpty()
                || category.isEmpty() || content.isEmpty()) {

            System.out.println("Invalid blog post information.");
            return;
        }

        post.setTitle(title);
        post.setAuthor(author);
        post.setCategory(category);
        post.setContent(content);

        savePostsToFile();

        System.out.println("Blog post updated successfully!");
    }

    // Delete a blog post.
    public static void deletePost() {

        System.out.println("\n===== DELETE BLOG POST =====");

        System.out.print("Enter post ID to delete: ");

        int id = readInt();

        BlogPost post = findPost(id);

        if (post == null) {
            System.out.println("Blog post not found.");
            return;
        }

        posts.remove(post);

        savePostsToFile();

        System.out.println("Blog post deleted successfully!");
    }

    // Display blog posts belonging to a specific author.
    public static void viewPostsByAuthor() {

        System.out.println("\n===== POSTS BY AUTHOR =====");

        System.out.print("Enter author name: ");

        String author = scanner.nextLine().trim();

        boolean found = false;

        for (BlogPost post : posts) {

            if (post.getAuthor().equalsIgnoreCase(author)) {

                System.out.println(post);

                System.out.println("-----------------------------------");

                found = true;
            }
        }

        if (!found) {
            System.out.println("No posts found for this author.");
        }
    }

    // Find a blog post using its ID.
    public static BlogPost findPost(int id) {

        for (BlogPost post : posts) {

            if (post.getId() == id) {
                return post;
            }
        }

        return null;
    }

    // Save all blog posts to a text file.
    public static void savePostsToFile() {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (BlogPost post : posts) {

                writer.write(post.getId() + "|"
                        + encode(post.getTitle()) + "|"
                        + encode(post.getAuthor()) + "|"
                        + encode(post.getCategory()) + "|"
                        + encode(post.getContent()));

                writer.newLine();
            }

            System.out.println("Blog posts saved successfully.");

        } catch (IOException e) {

            System.out.println(
                    "Error saving blog posts: " + e.getMessage()
            );
        }
    }

    // Encode special characters before saving.
    public static String encode(String value) {

        return value.replace("\\", "\\\\")
                .replace("|", "\\p")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    // Decode saved text values.
    public static String decode(String value) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {

            char current = value.charAt(i);

            if (current == '\\' && i + 1 < value.length()) {

                char next = value.charAt(++i);

                switch (next) {

                    case 'p':
                        result.append('|');
                        break;

                    case 'n':
                        result.append('\n');
                        break;

                    case 'r':
                        result.append('\r');
                        break;

                    case '\\':
                        result.append('\\');
                        break;

                    default:
                        result.append(next);
                }

            } else {
                result.append(current);
            }
        }

        return result.toString();
    }

    // Load blog posts from the text file.
    public static void loadPostsFromFile() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No previous blog posts found.");
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            posts.clear();

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", 5);

                if (data.length != 5) {
                    continue;
                }

                try {

                    int id = Integer.parseInt(data[0]);

                    String title = decode(data[1]);
                    String author = decode(data[2]);
                    String category = decode(data[3]);
                    String content = decode(data[4]);

                    BlogPost post = new BlogPost(
                            id, title, author, category, content
                    );

                    posts.add(post);

                } catch (NumberFormatException e) {

                    System.out.println(
                            "Invalid blog post record skipped."
                    );
                }
            }

            System.out.println(
                    posts.size() + " blog post(s) loaded."
            );

        } catch (IOException e) {

            System.out.println(
                    "Error loading blog posts: " + e.getMessage()
            );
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

    // BlogPost class represents a single blog post.
    static class BlogPost {

        private int id;
        private String title;
        private String author;
        private String category;
        private String content;

        public BlogPost(int id, String title, String author,
                        String category, String content) {

            this.id = id;
            this.title = title;
            this.author = author;
            this.category = category;
            this.content = content;
        }

        public int getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getAuthor() {
            return author;
        }

        public String getCategory() {
            return category;
        }

        public String getContent() {
            return content;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public void setAuthor(String author) {
            this.author = author;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public void setContent(String content) {
            this.content = content;
        }

        @Override
        public String toString() {

            return "Post ID: " + id
                    + "\nTitle: " + title
                    + "\nAuthor: " + author
                    + "\nCategory: " + category
                    + "\nContent: " + content;
        }
    }
}