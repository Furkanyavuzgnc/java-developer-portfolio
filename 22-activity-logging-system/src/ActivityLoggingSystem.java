
// 22-ActivityLoggingSystem.java
// Author: Furkan Yavuz Genç
// Description: An activity logging system that records user actions,
// displays activity history, searches logs, and stores records in a text file.

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class ActivityLoggingSystem {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<ActivityLog> logs = new ArrayList<>();

    static final String FILE_NAME = "activity_logs.txt";

    static String currentUser = "Guest";

    static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public static void main(String[] args) {

        loadLogsFromFile();

        int choice;

        do {
            System.out.println("\n===== ACTIVITY LOGGING SYSTEM =====");
            System.out.println("Current User: " + currentUser);
            System.out.println("-----------------------------------");
            System.out.println("1. Login");
            System.out.println("2. Perform an Activity");
            System.out.println("3. View All Activity Logs");
            System.out.println("4. Search Logs by Username");
            System.out.println("5. View Activity Statistics");
            System.out.println("6. Clear All Logs");
            System.out.println("7. Logout");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    performActivity();
                    break;
                case 3:
                    viewAllLogs();
                    break;
                case 4:
                    searchLogsByUsername();
                    break;
                case 5:
                    viewStatistics();
                    break;
                case 6:
                    clearAllLogs();
                    break;
                case 7:
                    logout();
                    break;
                case 8:
                    saveLogsToFile();
                    System.out.println("Activity logs saved. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 8);

        scanner.close();
    }

    // Log in with a username.
    public static void login() {
        System.out.println("\n===== USER LOGIN =====");

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return;
        }

        if (!currentUser.equals("Guest")) {
            System.out.println("Please logout before logging in as another user.");
            return;
        }

        currentUser = username;

        addLog("LOGIN", "User logged into the system.");

        System.out.println("Welcome, " + currentUser + "!");
    }

    // Record an activity performed by the current user.
    public static void performActivity() {
        System.out.println("\n===== PERFORM ACTIVITY =====");

        if (currentUser.equals("Guest")) {
            System.out.println("Please login first.");
            return;
        }

        System.out.println("Select an activity:");
        System.out.println("1. Create Document");
        System.out.println("2. Update Document");
        System.out.println("3. Delete Document");
        System.out.println("4. Upload File");
        System.out.println("5. Download File");
        System.out.println("6. Send Message");
        System.out.println("7. Custom Activity");
        System.out.print("Enter your choice: ");

        int choice = readInt();

        String action;
        String description;

        switch (choice) {
            case 1:
                action = "CREATE";
                description = "Created a new document.";
                break;
            case 2:
                action = "UPDATE";
                description = "Updated an existing document.";
                break;
            case 3:
                action = "DELETE";
                description = "Deleted a document.";
                break;
            case 4:
                action = "UPLOAD";
                description = "Uploaded a file.";
                break;
            case 5:
                action = "DOWNLOAD";
                description = "Downloaded a file.";
                break;
            case 6:
                action = "MESSAGE";
                description = "Sent a message.";
                break;
            case 7:
                System.out.print("Enter activity description: ");
                description = scanner.nextLine().trim();

                if (description.isEmpty()) {
                    System.out.println("Description cannot be empty.");
                    return;
                }

                action = "CUSTOM";
                break;
            default:
                System.out.println("Invalid activity choice.");
                return;
        }

        addLog(action, description);

        System.out.println("Activity recorded successfully!");
    }

    // Add a new activity log to the list.
    public static void addLog(String action, String description) {
        String timestamp = LocalDateTime.now().format(formatter);

        ActivityLog log = new ActivityLog(
                currentUser,
                action,
                description,
                timestamp
        );

        logs.add(log);
        saveLogsToFile();
    }

    // Display all activity logs.
    public static void viewAllLogs() {
        System.out.println("\n===== ALL ACTIVITY LOGS =====");

        if (logs.isEmpty()) {
            System.out.println("No activity logs found.");
            return;
        }

        for (ActivityLog log : logs) {
            System.out.println(log);
            System.out.println("-----------------------------------");
        }
    }

    // Search activity logs by username.
    public static void searchLogsByUsername() {
        System.out.println("\n===== SEARCH LOGS =====");

        System.out.print("Enter username to search: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return;
        }

        boolean found = false;

        for (ActivityLog log : logs) {
            if (log.getUsername().equalsIgnoreCase(username)) {
                System.out.println(log);
                System.out.println("-----------------------------------");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No logs found for this user.");
        }
    }

    // Display statistics about recorded activities.
    public static void viewStatistics() {
        System.out.println("\n===== ACTIVITY STATISTICS =====");

        if (logs.isEmpty()) {
            System.out.println("No activity data available.");
            return;
        }

        int loginCount = 0;
        int createCount = 0;
        int updateCount = 0;
        int deleteCount = 0;
        int uploadCount = 0;
        int downloadCount = 0;
        int messageCount = 0;
        int customCount = 0;

        for (ActivityLog log : logs) {
            switch (log.getAction()) {
                case "LOGIN":
                    loginCount++;
                    break;
                case "CREATE":
                    createCount++;
                    break;
                case "UPDATE":
                    updateCount++;
                    break;
                case "DELETE":
                    deleteCount++;
                    break;
                case "UPLOAD":
                    uploadCount++;
                    break;
                case "DOWNLOAD":
                    downloadCount++;
                    break;
                case "MESSAGE":
                    messageCount++;
                    break;
                case "CUSTOM":
                    customCount++;
                    break;
            }
        }

        System.out.println("Total Logs: " + logs.size());
        System.out.println("Login Activities: " + loginCount);
        System.out.println("Create Activities: " + createCount);
        System.out.println("Update Activities: " + updateCount);
        System.out.println("Delete Activities: " + deleteCount);
        System.out.println("Upload Activities: " + uploadCount);
        System.out.println("Download Activities: " + downloadCount);
        System.out.println("Message Activities: " + messageCount);
        System.out.println("Custom Activities: " + customCount);
    }

    // Clear all activity logs after confirmation.
    public static void clearAllLogs() {
        System.out.println("\n===== CLEAR ALL LOGS =====");

        if (logs.isEmpty()) {
            System.out.println("There are no logs to clear.");
            return;
        }

        System.out.print("Are you sure you want to delete all logs? (Y/N): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("Y")) {
            logs.clear();
            saveLogsToFile();

            System.out.println("All activity logs have been deleted.");
        } else {
            System.out.println("Operation cancelled.");
        }
    }

    // Log out the current user.
    public static void logout() {
        if (currentUser.equals("Guest")) {
            System.out.println("No user is currently logged in.");
            return;
        }

        addLog("LOGOUT", "User logged out of the system.");

        System.out.println("Goodbye, " + currentUser + "!");

        currentUser = "Guest";
    }

    // Save all activity logs to a text file.
    public static void saveLogsToFile() {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (ActivityLog log : logs) {
                writer.write(
                        log.getUsername() + "|" +
                                log.getAction() + "|" +
                                log.getDescription() + "|" +
                                log.getTimestamp()
                );

                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving activity logs: " + e.getMessage());
        }
    }

    // Load activity logs from a text file.
    public static void loadLogsFromFile() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No previous activity logs found.");
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 4);

                if (parts.length == 4) {
                    ActivityLog log = new ActivityLog(
                            parts[0],
                            parts[1],
                            parts[2],
                            parts[3]
                    );

                    logs.add(log);
                }
            }

            System.out.println(logs.size() + " activity log(s) loaded.");

        } catch (IOException e) {
            System.out.println("Error loading activity logs: " + e.getMessage());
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

    // ActivityLog class represents a single activity record.
    static class ActivityLog {

        private String username;
        private String action;
        private String description;
        private String timestamp;

        public ActivityLog(String username, String action,
                           String description, String timestamp) {
            this.username = username;
            this.action = action;
            this.description = description;
            this.timestamp = timestamp;
        }

        public String getUsername() {
            return username;
        }

        public String getAction() {
            return action;
        }

        public String getDescription() {
            return description;
        }

        public String getTimestamp() {
            return timestamp;
        }

        @Override
        public String toString() {
            return "Username: " + username
                    + "\nAction: " + action
                    + "\nDescription: " + description
                    + "\nTimestamp: " + timestamp;
        }
    }
}
