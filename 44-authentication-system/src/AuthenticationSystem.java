// 44-AuthenticationSystem.java
// Author: Furkan Yavuz Genç
// Description: A simple authentication system with secure password hashing.

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Scanner;

public class AuthenticationSystem {

    private static final Scanner scanner = new Scanner(System.in);

    private static final String FILE_NAME = "users.txt";

    private static final String HASH_ALGORITHM =
            "PBKDF2WithHmacSHA256";

    private static final int ITERATIONS = 600_000;

    private static final int KEY_LENGTH = 256;

    private static final int SALT_LENGTH = 16;

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    private static final ArrayList<User> users =
            new ArrayList<>();

    private static User loggedInUser = null;

    public static void main(String[] args) {

        loadUsers();

        boolean running = true;

        System.out.println("====================================");
        System.out.println("        AUTHENTICATION SYSTEM");
        System.out.println("====================================");

        while (running) {

            if (loggedInUser == null) {

                showMainMenu();

                System.out.print("Choose an option: ");
                String choice = scanner.nextLine().trim();

                switch (choice) {

                    case "1":
                        registerUser();
                        break;

                    case "2":
                        loginUser();
                        break;

                    case "3":
                        running = false;
                        System.out.println("Application closed.");
                        break;

                    default:
                        System.out.println("Invalid option!");
                }

            } else {

                showUserMenu();

                System.out.print("Choose an option: ");
                String choice = scanner.nextLine().trim();

                switch (choice) {

                    case "1":
                        showProfile();
                        break;

                    case "2":
                        changePassword();
                        break;

                    case "3":
                        logoutUser();
                        break;

                    case "4":
                        running = false;
                        System.out.println("Application closed.");
                        break;

                    default:
                        System.out.println("Invalid option!");
                }
            }
        }

        scanner.close();
    }

    // Display the main menu
    private static void showMainMenu() {

        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Exit");
        System.out.println("===============================");
    }

    // Display the authenticated user menu
    private static void showUserMenu() {

        System.out.println("\n========== USER MENU ==========");
        System.out.println("Welcome, " + loggedInUser.getUsername());
        System.out.println("1. View Profile");
        System.out.println("2. Change Password");
        System.out.println("3. Logout");
        System.out.println("4. Exit");
        System.out.println("===============================");
    }

    // Register a new user
    private static void registerUser() {

        System.out.println("\n--- User Registration ---");

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        if (!isValidUsername(username)) {
            System.out.println(
                    "Username must contain 3-20 letters, numbers or underscores."
            );
            return;
        }

        if (findUser(username) != null) {
            System.out.println("Username already exists.");
            return;
        }

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (!isValidPassword(password)) {
            System.out.println(
                    "Password must contain at least 8 characters."
            );
            return;
        }

        System.out.print("Confirm password: ");
        String confirmPassword = scanner.nextLine();

        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match.");
            return;
        }

        try {

            String salt = generateSalt();

            String passwordHash = hashPassword(password, salt);

            User user = new User(
                    username,
                    salt,
                    passwordHash
            );

            users.add(user);

            saveUsers();

            System.out.println("Registration successful!");

        } catch (GeneralSecurityException e) {

            System.out.println(
                    "Registration error: " + e.getMessage()
            );
        }
    }

    // Authenticate a user
    private static void loginUser() {

        System.out.println("\n--- User Login ---");

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = findUser(username);

        if (user == null) {
            System.out.println("Invalid username or password.");
            return;
        }

        try {

            String enteredHash = hashPassword(
                    password,
                    user.getSalt()
            );

            boolean passwordMatches = MessageDigest.isEqual(
                    enteredHash.getBytes(StandardCharsets.UTF_8),
                    user.getPasswordHash().getBytes(StandardCharsets.UTF_8)
            );

            if (passwordMatches) {

                loggedInUser = user;

                System.out.println("Login successful!");

            } else {

                System.out.println("Invalid username or password.");
            }

        } catch (GeneralSecurityException e) {

            System.out.println("Login error: " + e.getMessage());
        }
    }

    // Display the logged-in user's profile
    private static void showProfile() {

        System.out.println("\n--- User Profile ---");

        System.out.println("Username: " + loggedInUser.getUsername());

        System.out.println("Account Status: Active");
    }

    // Change the logged-in user's password
    private static void changePassword() {

        System.out.println("\n--- Change Password ---");

        System.out.print("Enter current password: ");
        String currentPassword = scanner.nextLine();

        try {

            String currentHash = hashPassword(
                    currentPassword,
                    loggedInUser.getSalt()
            );

            if (!MessageDigest.isEqual(
                    currentHash.getBytes(StandardCharsets.UTF_8),
                    loggedInUser.getPasswordHash()
                            .getBytes(StandardCharsets.UTF_8))) {

                System.out.println("Current password is incorrect.");
                return;
            }

            System.out.print("Enter new password: ");
            String newPassword = scanner.nextLine();

            if (!isValidPassword(newPassword)) {
                System.out.println(
                        "Password must contain at least 8 characters."
                );
                return;
            }

            if (currentPassword.equals(newPassword)) {
                System.out.println(
                        "New password must be different from the current password."
                );
                return;
            }

            System.out.print("Confirm new password: ");
            String confirmPassword = scanner.nextLine();

            if (!newPassword.equals(confirmPassword)) {
                System.out.println("Passwords do not match.");
                return;
            }

            String newSalt = generateSalt();

            String newHash = hashPassword(
                    newPassword,
                    newSalt
            );

            loggedInUser.setSalt(newSalt);
            loggedInUser.setPasswordHash(newHash);

            saveUsers();

            System.out.println("Password changed successfully!");

        } catch (GeneralSecurityException e) {

            System.out.println(
                    "Password change error: " + e.getMessage()
            );
        }
    }

    // Log out the current user
    private static void logoutUser() {

        System.out.println(
                "Goodbye, " + loggedInUser.getUsername() + "!"
        );

        loggedInUser = null;

        System.out.println("Logout successful.");
    }

    // Generate a cryptographically secure random salt
    private static String generateSalt() {

        byte[] salt = new byte[SALT_LENGTH];

        SECURE_RANDOM.nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    // Hash password using PBKDF2
    private static String hashPassword(
            String password,
            String salt)
            throws GeneralSecurityException {

        byte[] saltBytes = Base64.getDecoder().decode(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                saltBytes,
                ITERATIONS,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(HASH_ALGORITHM);

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(hash);

        } finally {

            spec.clearPassword();
        }
    }

    // Find user by username
    private static User findUser(String username) {

        for (User user : users) {

            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }

        return null;
    }

    // Validate username
    private static boolean isValidUsername(String username) {

        return username.matches("[a-zA-Z0-9_]{3,20}");
    }

    // Validate password
    private static boolean isValidPassword(String password) {

        return password != null && password.length() >= 8;
    }

    // Save users to file
    private static void saveUsers() {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (User user : users) {

                String line = user.getUsername() + "|"
                        + user.getSalt() + "|"
                        + user.getPasswordHash();

                writer.write(line);
                writer.newLine();
            }

        } catch (IOException e) {

            System.out.println(
                    "Error saving users: " + e.getMessage()
            );
        }
    }

    // Load users from file
    private static void loadUsers() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length != 3) {
                    continue;
                }

                if (!isValidUsername(data[0])
                        || data[1].isEmpty()
                        || data[2].isEmpty()) {
                    continue;
                }

                if (findUser(data[0]) != null) {
                    continue;
                }

                try {

                    Base64.getDecoder().decode(data[1]);
                    Base64.getDecoder().decode(data[2]);

                    users.add(new User(
                            data[0],
                            data[1],
                            data[2]
                    ));

                } catch (IllegalArgumentException e) {

                    System.out.println("Skipping invalid user record.");
                }
            }

            System.out.println("User data loaded successfully.");

        } catch (IOException e) {

            System.out.println(
                    "Error loading users: " + e.getMessage()
            );
        }
    }

    // User model class
    static class User {

        private final String username;

        private String salt;

        private String passwordHash;

        public User(
                String username,
                String salt,
                String passwordHash) {

            this.username = username;
            this.salt = salt;
            this.passwordHash = passwordHash;
        }

        public String getUsername() {
            return username;
        }

        public String getSalt() {
            return salt;
        }

        public void setSalt(String salt) {
            this.salt = salt;
        }

        public String getPasswordHash() {
            return passwordHash;
        }

        public void setPasswordHash(String passwordHash) {
            this.passwordHash = passwordHash;
        }
    }
}