
// 17-MovieAndTVShowArchive.java
// Author: Furkan Yavuz Genç
// Description: A simple movie and TV show archive system that allows users to add, view, search, update, and remove movies and TV shows.

import java.util.ArrayList;
import java.util.Scanner;

public class MovieAndTVShowArchive {

    // Store all movies and TV shows in an ArrayList.
    static ArrayList<Media> archive = new ArrayList<>();

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== MOVIE AND TV SHOW ARCHIVE =====");
            System.out.println("1. Add Movie or TV Show");
            System.out.println("2. View All Media");
            System.out.println("3. Search Media");
            System.out.println("4. Update Media Rating");
            System.out.println("5. Remove Media");
            System.out.println("6. View Movies Only");
            System.out.println("7. View TV Shows Only");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addMedia();
                    break;

                case 2:
                    viewAllMedia();
                    break;

                case 3:
                    searchMedia();
                    break;

                case 4:
                    updateRating();
                    break;

                case 5:
                    removeMedia();
                    break;

                case 6:
                    viewMovies();
                    break;

                case 7:
                    viewTVShows();
                    break;

                case 8:
                    System.out.println("Exiting Movie and TV Show Archive...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 8);

        scanner.close();
    }

    // Add a new movie or TV show to the archive.
    public static void addMedia() {

        System.out.println("\n===== ADD NEW MEDIA =====");
        System.out.println("1. Movie");
        System.out.println("2. TV Show");
        System.out.print("Select media type: ");

        int type = scanner.nextInt();
        scanner.nextLine();

        if (type != 1 && type != 2) {
            System.out.println("Invalid media type!");
            return;
        }

        System.out.print("Enter title: ");
        String title = scanner.nextLine();

        // Check if the title already exists.
        for (Media media : archive) {
            if (media.getTitle().equalsIgnoreCase(title)) {
                System.out.println("This title already exists in the archive.");
                return;
            }
        }

        System.out.print("Enter release year: ");
        int year = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter genre: ");
        String genre = scanner.nextLine();

        System.out.print("Enter rating (0-10): ");
        double rating = scanner.nextDouble();
        scanner.nextLine();

        if (year <= 0 || rating < 0 || rating > 10) {
            System.out.println("Invalid year or rating!");
            return;
        }

        Media newMedia;

        if (type == 1) {
            newMedia = new Media(title, year, genre, rating, "Movie");
        } else {
            newMedia = new Media(title, year, genre, rating, "TV Show");
        }

        archive.add(newMedia);

        System.out.println("Media added successfully!");
    }

    // Display all movies and TV shows.
    public static void viewAllMedia() {

        if (archive.isEmpty()) {
            System.out.println("The archive is currently empty.");
            return;
        }

        System.out.println("\n===== COMPLETE MEDIA ARCHIVE =====");

        for (int i = 0; i < archive.size(); i++) {
            System.out.println((i + 1) + ". " + archive.get(i));
        }
    }

    // Search for a movie or TV show by its title.
    public static void searchMedia() {

        System.out.print("Enter title to search: ");
        String searchTitle = scanner.nextLine();

        for (Media media : archive) {

            if (media.getTitle().equalsIgnoreCase(searchTitle)) {
                System.out.println("Media found: " + media);
                return;
            }
        }

        System.out.println("Media not found.");
    }

    // Update the rating of an existing movie or TV show.
    public static void updateRating() {

        System.out.print("Enter title to update rating: ");
        String title = scanner.nextLine();

        for (Media media : archive) {

            if (media.getTitle().equalsIgnoreCase(title)) {

                System.out.print("Enter new rating (0-10): ");
                double newRating = scanner.nextDouble();
                scanner.nextLine();

                if (newRating < 0 || newRating > 10) {
                    System.out.println("Rating must be between 0 and 10.");
                    return;
                }

                media.setRating(newRating);

                System.out.println("Rating updated successfully!");
                return;
            }
        }

        System.out.println("Media not found.");
    }

    // Remove a movie or TV show from the archive.
    public static void removeMedia() {

        System.out.print("Enter title to remove: ");
        String title = scanner.nextLine();

        for (Media media : archive) {

            if (media.getTitle().equalsIgnoreCase(title)) {
                archive.remove(media);

                System.out.println("Media removed successfully!");
                return;
            }
        }

        System.out.println("Media not found.");
    }

    // Display only movies from the archive.
    public static void viewMovies() {

        boolean found = false;

        System.out.println("\n===== MOVIE LIST =====");

        for (Media media : archive) {

            if (media.getType().equals("Movie")) {
                System.out.println(media);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No movies found.");
        }
    }

    // Display only TV shows from the archive.
    public static void viewTVShows() {

        boolean found = false;

        System.out.println("\n===== TV SHOW LIST =====");

        for (Media media : archive) {

            if (media.getType().equals("TV Show")) {
                System.out.println(media);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No TV shows found.");
        }
    }

    // Media class represents a movie or a TV show.
    static class Media {

        private String title;
        private int year;
        private String genre;
        private double rating;
        private String type;

        public Media(String title, int year, String genre, double rating, String type) {
            this.title = title;
            this.year = year;
            this.genre = genre;
            this.rating = rating;
            this.type = type;
        }

        public String getTitle() {
            return title;
        }

        public int getYear() {
            return year;
        }

        public String getGenre() {
            return genre;
        }

        public double getRating() {
            return rating;
        }

        public String getType() {
            return type;
        }

        public void setRating(double rating) {
            this.rating = rating;
        }

        @Override
        public String toString() {
            return "Type: " + type
                    + " | Title: " + title
                    + " | Year: " + year
                    + " | Genre: " + genre
                    + " | Rating: " + String.format("%.1f", rating) + "/10";
        }
    }
}
