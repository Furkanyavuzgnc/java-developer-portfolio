
// 11-StudentManagementSystem.java
// Author: Furkan Yavuz Genç
// Description: A simple student management system that allows users
// to add, view, search, and remove students.

import java.util.ArrayList;
import java.util.Scanner;

public class StudentManagementSystem {

    public static void main(String[] args) {

        // Create a Scanner object to get user input.
        Scanner scanner = new Scanner(System.in);

        // Create an ArrayList to store student names.
        ArrayList<String> students = new ArrayList<>();

        // Store the user's menu choice.
        int choice;

        // Display the welcome message.
        System.out.println("Welcome to the Student Management System!");

        // Keep the system running until the user chooses to exit.
        do {

            // Display the main menu.
            System.out.println("\n========== STUDENT MANAGEMENT SYSTEM ==========");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Remove Student");
            System.out.println("5. Exit");
            System.out.println("===============================================");

            // Ask the user to select an option.
            System.out.print("Enter your choice: ");
            choice = scanner.nextInt();

            // Consume the remaining newline character.
            scanner.nextLine();

            // Perform an operation based on the user's choice.
            switch (choice) {

                case 1:

                    // Ask for the student's name.
                    System.out.print("Enter student name: ");
                    String studentName = scanner.nextLine().trim();

                    // Check whether the entered name is empty.
                    if (studentName.isEmpty()) {

                        System.out.println("Error: Student name cannot be empty!");

                    } else if (students.contains(studentName)) {

                        // Prevent duplicate student names.
                        System.out.println("Student already exists!");

                    } else {

                        // Add the student to the ArrayList.
                        students.add(studentName);

                        System.out.println("Student added successfully!");
                    }

                    break;

                case 2:

                    // Check whether the student list is empty.
                    if (students.isEmpty()) {

                        System.out.println("No students found!");

                    } else {

                        // Display all registered students.
                        System.out.println("\n========== STUDENT LIST ==========");

                        for (int i = 0; i < students.size(); i++) {

                            System.out.println((i + 1) + ". " + students.get(i));
                        }

                        System.out.println("==================================");
                    }

                    break;

                case 3:

                    // Ask for the student name to search.
                    System.out.print("Enter student name to search: ");
                    String searchName = scanner.nextLine().trim();

                    // Check whether the student exists.
                    if (students.contains(searchName)) {

                        System.out.println("Student found: " + searchName);

                    } else {

                        System.out.println("Student not found!");
                    }

                    break;

                case 4:

                    // Ask for the student name to remove.
                    System.out.print("Enter student name to remove: ");
                    String removeName = scanner.nextLine().trim();

                    // Remove the student if they exist.
                    if (students.remove(removeName)) {

                        System.out.println("Student removed successfully!");

                    } else {

                        System.out.println("Student not found!");
                    }

                    break;

                case 5:

                    // Display the exit message.
                    System.out.println("Thank you for using the Student Management System!");
                    break;

                default:

                    // Handle invalid menu choices.
                    System.out.println("Invalid choice! Please select an option between 1 and 5.");
                    break;
            }

        } while (choice != 5);

        // Close the Scanner object.
        scanner.close();
    }
}
