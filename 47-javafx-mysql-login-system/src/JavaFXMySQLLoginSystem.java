// 47-JavaFXMySQLLoginSystem.java
// Author: Furkan Yavuz Genç
// Description: A JavaFX login and registration system
// connected to a MySQL database using JDBC.

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;

public class JavaFXMySQLLoginSystem extends Application {

    private static final String URL =
            "jdbc:mysql://localhost:3306/login_system";

    private static final String USER = "root";

    private static final String PASSWORD = "your_mysql_password";

    private Stage stage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        stage.setTitle("JavaFX MySQL Login System");

        showLoginScreen();

        stage.show();
    }

    // Establish a connection to the MySQL database.
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL, USER, PASSWORD
        );
    }

    // Display the login screen.
    public void showLoginScreen() {

        Label title = new Label("USER LOGIN");

        title.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        TextField usernameField = new TextField();

        usernameField.setPromptText("Enter username");

        PasswordField passwordField = new PasswordField();

        passwordField.setPromptText("Enter password");

        Button loginButton = new Button("Login");

        Button registerButton = new Button("Create Account");

        Label messageLabel = new Label();

        loginButton.setMaxWidth(Double.MAX_VALUE);

        registerButton.setMaxWidth(Double.MAX_VALUE);

        loginButton.setOnAction(event -> {

            String username = usernameField.getText().trim();

            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {

                messageLabel.setText(
                        "Please fill in all fields."
                );

                return;
            }

            if (loginUser(username, password)) {

                showDashboard(username);

            } else {

                messageLabel.setText(
                        "Invalid username or password!"
                );
            }
        });

        registerButton.setOnAction(event -> showRegisterScreen());

        VBox layout = new VBox(
                15,
                title,
                usernameField,
                passwordField,
                loginButton,
                registerButton,
                messageLabel
        );

        layout.setAlignment(Pos.CENTER);

        layout.setPadding(new Insets(30));

        layout.setMaxWidth(350);

        Scene scene = new Scene(layout, 400, 400);

        stage.setScene(scene);
    }

    // Check user credentials in the database.
    public static boolean loginUser(
            String username, String password) {

        String sql =
                "SELECT password FROM users WHERE username = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String storedPassword = result.getString("password");

                    return PasswordUtil.verify(
                            password, storedPassword
                    );
                }
            }

        } catch (SQLException e) {

            showDatabaseError(e);
        }

        return false;
    }

    // Display the registration screen.
    public void showRegisterScreen() {

        Label title = new Label("CREATE ACCOUNT");

        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;"
        );

        TextField usernameField = new TextField();

        usernameField.setPromptText("Username");

        TextField emailField = new TextField();

        emailField.setPromptText("Email address");

        PasswordField passwordField = new PasswordField();

        passwordField.setPromptText("Password");

        PasswordField confirmPasswordField = new PasswordField();

        confirmPasswordField.setPromptText("Confirm password");

        Button registerButton = new Button("Register");

        Button backButton = new Button("Back to Login");

        Label messageLabel = new Label();

        registerButton.setMaxWidth(Double.MAX_VALUE);

        backButton.setMaxWidth(Double.MAX_VALUE);

        registerButton.setOnAction(event -> {

            String username = usernameField.getText().trim();

            String email = emailField.getText().trim();

            String password = passwordField.getText();

            String confirmPassword =
                    confirmPasswordField.getText();

            if (username.isEmpty() || email.isEmpty()
                    || password.isEmpty()
                    || confirmPassword.isEmpty()) {

                messageLabel.setText(
                        "Please fill in all fields."
                );

                return;
            }

            if (!email.matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

                messageLabel.setText("Invalid email address.");

                return;
            }

            if (password.length() < 8) {

                messageLabel.setText(
                        "Password must contain at least 8 characters."
                );

                return;
            }

            if (!password.equals(confirmPassword)) {

                messageLabel.setText(
                        "Passwords do not match."
                );

                return;
            }

            if (registerUser(username, email, password)) {

                messageLabel.setText(
                        "Account created successfully!"
                );

                usernameField.clear();
                emailField.clear();
                passwordField.clear();
                confirmPasswordField.clear();

            } else {

                messageLabel.setText(
                        "Registration failed. Username or email may exist."
                );
            }
        });

        backButton.setOnAction(event -> showLoginScreen());

        VBox layout = new VBox(
                15,
                title,
                usernameField,
                emailField,
                passwordField,
                confirmPasswordField,
                registerButton,
                backButton,
                messageLabel
        );

        layout.setAlignment(Pos.CENTER);

        layout.setPadding(new Insets(30));

        layout.setMaxWidth(350);

        Scene scene = new Scene(layout, 420, 500);

        stage.setScene(scene);
    }

    // Register a new user in the database.
    public static boolean registerUser(
            String username, String email, String password) {

        String sql =
                "INSERT INTO users (username, password, email) " +
                        "VALUES (?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            String hashedPassword = PasswordUtil.hash(password);

            statement.setString(1, username);

            statement.setString(2, hashedPassword);

            statement.setString(3, email);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            showDatabaseError(e);

            return false;
        }
    }

    // Display the dashboard after successful login.
    public void showDashboard(String username) {

        Label welcomeLabel = new Label(
                "Welcome, " + username + "!"
        );

        welcomeLabel.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;"
        );

        Label informationLabel = new Label(
                "You have successfully logged in."
        );

        Button logoutButton = new Button("Logout");

        logoutButton.setOnAction(event -> showLoginScreen());

        VBox layout = new VBox(
                20,
                welcomeLabel,
                informationLabel,
                logoutButton
        );

        layout.setAlignment(Pos.CENTER);

        layout.setPadding(new Insets(30));

        Scene scene = new Scene(layout, 400, 300);

        stage.setScene(scene);
    }

    // Display database errors.
    public static void showDatabaseError(SQLException e) {

        System.err.println(
                "Database error: " + e.getMessage()
        );
    }

    // Password hashing utilities.
    static class PasswordUtil {

        // Hash passwords using PBKDF2.
        public static String hash(String password) {

            try {

                byte[] salt = new byte[16];

                java.security.SecureRandom random =
                        new java.security.SecureRandom();

                random.nextBytes(salt);

                javax.crypto.SecretKeyFactory factory =
                        javax.crypto.SecretKeyFactory.getInstance(
                                "PBKDF2WithHmacSHA256"
                        );

                javax.crypto.spec.PBEKeySpec spec =
                        new javax.crypto.spec.PBEKeySpec(
                                password.toCharArray(),
                                salt,
                                210000,
                                256
                        );

                byte[] hash = factory.generateSecret(spec).getEncoded();

                return "pbkdf2$210000$"
                        + java.util.Base64.getEncoder().encodeToString(salt)
                        + "$"
                        + java.util.Base64.getEncoder().encodeToString(hash);

            } catch (Exception e) {

                throw new IllegalStateException(
                        "Password hashing failed.", e
                );
            }
        }

        // Verify a password against its stored hash.
        public static boolean verify(
                String password, String storedPassword) {

            try {

                String[] parts = storedPassword.split("\\$");

                if (parts.length != 4
                        || !parts[0].equals("pbkdf2")) {
                    return false;
                }

                int iterations = Integer.parseInt(parts[1]);

                if (iterations != 210000) {
                    return false;
                }

                byte[] salt = java.util.Base64.getDecoder()
                        .decode(parts[2]);

                byte[] expectedHash = java.util.Base64.getDecoder()
                        .decode(parts[3]);

                javax.crypto.SecretKeyFactory factory =
                        javax.crypto.SecretKeyFactory.getInstance(
                                "PBKDF2WithHmacSHA256"
                        );

                javax.crypto.spec.PBEKeySpec spec =
                        new javax.crypto.spec.PBEKeySpec(
                                password.toCharArray(),
                                salt,
                                iterations,
                                256
                        );

                byte[] actualHash =
                        factory.generateSecret(spec).getEncoded();

                return java.security.MessageDigest.isEqual(
                        expectedHash, actualHash
                );

            } catch (Exception e) {

                return false;
            }
        }
    }
}