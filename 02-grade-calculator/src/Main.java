
// 02-GradeCalculator.java
// Author: Furkan Yavuz Genç
// Description: A simple grade calculator that calculates a student's
// weighted average and determines whether the student passes or fails.

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Create a Scanner object to get user input.
        Scanner scanner = new Scanner(System.in);

        // Display the welcome message.
        System.out.println("Welcome to the Grade Calculator!");

        // Ask for the student's name.
        System.out.print("Enter student name: ");
        String studentName = scanner.nextLine();

        // Ask for the midterm grade.
        System.out.print("Enter midterm grade (0-100): ");
        double midtermGrade = scanner.nextDouble();

        // Ask for the final exam grade.
        System.out.print("Enter final grade (0-100): ");
        double finalGrade = scanner.nextDouble();

        // Check whether the entered grades are valid.
        if (midtermGrade < 0 || midtermGrade > 100 ||
                finalGrade < 0 || finalGrade > 100) {

            System.out.println("Error: Grades must be between 0 and 100!");

        } else {

            // Calculate the weighted average.
            // Midterm exam: 40%
            // Final exam: 60%
            double average = (midtermGrade * 0.40) + (finalGrade * 0.60);

            // Display the student's grades and average.
            System.out.println("\n========== GRADE RESULTS ==========");
            System.out.println("Student Name: " + studentName);
            System.out.println("Midterm Grade: " + midtermGrade);
            System.out.println("Final Grade: " + finalGrade);
            System.out.printf("Average Grade: %.2f%n", average);

            // Check whether the student passed or failed.
            // The student must have an average of at least 50
            // and a final exam grade of at least 50.
            if (average >= 50 && finalGrade >= 50) {
                System.out.println("Status: PASSED");
            } else {
                System.out.println("Status: FAILED");
            }

            System.out.println("===================================");
        }

        // Display the closing message.
        System.out.println("Thank you for using the Grade Calculator!");

        // Close the Scanner object.
        scanner.close();
    }
}
