// 41-JdbcStudentManagementSystem.java
// Author: Furkan Yavuz Genç
// Description: A student management system using JDBC and SQLite.

import java.sql.*;
import java.util.Scanner;

public class JdbcStudentManagementSystem {

    private static final String DATABASE_URL = "jdbc:sqlite:students.db";

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        createTable();

        boolean running = true;

        System.out.println("====================================");
        System.out.println("      JDBC STUDENT MANAGEMENT");
        System.out.println("====================================");

        while (running) {

            showMenu();

            System.out.print("Choose an option: ");
            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    addStudent();
                    break;

                case "2":
                    listStudents();
                    break;

                case "3":
                    searchStudent();
                    break;

                case "4":
                    updateStudent();
                    break;

                case "5":
                    deleteStudent();
                    break;

                case "6":
                    running = false;
                    System.out.println("Application closed.");
                    break;

                default:
                    System.out.println("Invalid option!");
            }
        }

        scanner.close();
    }

    // Display application menu
    private static void showMenu() {

        System.out.println("\n========== MENU ==========");
        System.out.println("1. Add Student");
        System.out.println("2. List Students");
        System.out.println("3. Search Student");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("6. Exit");
        System.out.println("==========================");
    }

    // Establish database connection
    private static Connection connect() throws SQLException {

        return DriverManager.getConnection(DATABASE_URL);
    }

    // Create students table if it does not exist
    private static void createTable() {

        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    age INTEGER NOT NULL,
                    department TEXT NOT NULL,
                    email TEXT NOT NULL UNIQUE
                )
                """;

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);

            System.out.println("Database connected successfully.");

        } catch (SQLException e) {

            System.out.println("Database initialization error: " + e.getMessage());
        }
    }

    // Add a new student
    private static void addStudent() {

        System.out.println("\n--- Add Student ---");

        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter student age: ");
        int age = readInteger();

        System.out.print("Enter department: ");
        String department = scanner.nextLine().trim();

        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();

        if (name.isEmpty() || department.isEmpty() || email.isEmpty() || age <= 0) {
            System.out.println("Invalid student information.");
            return;
        }

        String sql = """
                INSERT INTO students (name, age, department, email)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setInt(2, age);
            statement.setString(3, department);
            statement.setString(4, email);

            statement.executeUpdate();

            System.out.println("Student added successfully!");

        } catch (SQLException e) {

            System.out.println("Could not add student: " + e.getMessage());
        }
    }

    // Display all students
    private static void listStudents() {

        System.out.println("\n--- Student List ---");

        String sql = "SELECT * FROM students ORDER BY id";

        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            boolean found = false;

            while (resultSet.next()) {

                found = true;

                displayStudent(resultSet);
            }

            if (!found) {
                System.out.println("No students found.");
            }

        } catch (SQLException e) {

            System.out.println("Could not retrieve students: " + e.getMessage());
        }
    }

    // Search for a student by ID
    private static void searchStudent() {

        System.out.println("\n--- Search Student ---");

        System.out.print("Enter student ID: ");
        int id = readInteger();

        String sql = "SELECT * FROM students WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    displayStudent(resultSet);

                } else {

                    System.out.println("Student not found.");
                }
            }

        } catch (SQLException e) {

            System.out.println("Search error: " + e.getMessage());
        }
    }

    // Update student information
    private static void updateStudent() {

        System.out.println("\n--- Update Student ---");

        System.out.print("Enter student ID: ");
        int id = readInteger();

        String checkSql = "SELECT * FROM students WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement checkStatement =
                     connection.prepareStatement(checkSql)) {

            checkStatement.setInt(1, id);

            try (ResultSet resultSet = checkStatement.executeQuery()) {

                if (!resultSet.next()) {
                    System.out.println("Student not found.");
                    return;
                }
            }

            System.out.print("Enter new name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Enter new age: ");
            int age = readInteger();

            System.out.print("Enter new department: ");
            String department = scanner.nextLine().trim();

            System.out.print("Enter new email: ");
            String email = scanner.nextLine().trim();

            if (name.isEmpty() || department.isEmpty()
                    || email.isEmpty() || age <= 0) {

                System.out.println("Invalid student information.");
                return;
            }

            String updateSql = """
                    UPDATE students
                    SET name = ?, age = ?, department = ?, email = ?
                    WHERE id = ?
                    """;

            try (PreparedStatement updateStatement =
                         connection.prepareStatement(updateSql)) {

                updateStatement.setString(1, name);
                updateStatement.setInt(2, age);
                updateStatement.setString(3, department);
                updateStatement.setString(4, email);
                updateStatement.setInt(5, id);

                int rows = updateStatement.executeUpdate();

                if (rows > 0) {
                    System.out.println("Student updated successfully!");
                } else {
                    System.out.println("No student was updated.");
                }
            }

        } catch (SQLException e) {

            System.out.println("Update error: " + e.getMessage());
        }
    }

    // Delete a student by ID
    private static void deleteStudent() {

        System.out.println("\n--- Delete Student ---");

        System.out.print("Enter student ID: ");
        int id = readInteger();

        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Student deleted successfully!");
            } else {
                System.out.println("Student not found.");
            }

        } catch (SQLException e) {

            System.out.println("Delete error: " + e.getMessage());
        }
    }

    // Display one student
    private static void displayStudent(ResultSet resultSet)
            throws SQLException {

        System.out.println("------------------------------------");
        System.out.println("ID         : " + resultSet.getInt("id"));
        System.out.println("Name       : " + resultSet.getString("name"));
        System.out.println("Age        : " + resultSet.getInt("age"));
        System.out.println("Department : " + resultSet.getString("department"));
        System.out.println("Email      : " + resultSet.getString("email"));
        System.out.println("------------------------------------");
    }

    // Read integer input safely
    private static int readInteger() {

        while (true) {

            try {

                int value = Integer.parseInt(scanner.nextLine().trim());

                return value;

            } catch (NumberFormatException e) {

                System.out.print("Please enter a valid number: ");
            }
        }
    }
}