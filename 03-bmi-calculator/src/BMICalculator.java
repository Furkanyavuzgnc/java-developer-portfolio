
// 03-BMICalculator.java
// Author: Furkan Yavuz Genç
// Description: A simple BMI calculator that calculates a person's
// Body Mass Index based on their weight and height.
// It also determines the person's BMI category.

import java.util.Scanner;

public class BMICalculator {

    public static void main(String[] args) {

        // Create a Scanner object to get user input.
        Scanner scanner = new Scanner(System.in);

        // Display the welcome message.
        System.out.println("Welcome to the BMI Calculator!");

        // Ask for the user's name.
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();

        // Ask for the user's weight in kilograms.
        System.out.print("Enter your weight (kg): ");
        double weight = scanner.nextDouble();

        // Ask for the user's height in meters.
        System.out.print("Enter your height (m): ");
        double height = scanner.nextDouble();

        // Check whether the entered values are valid.
        if (weight <= 0 || height <= 0) {

            System.out.println("Error: Weight and height must be greater than zero!");

        } else {

            // Calculate Body Mass Index (BMI).
            // BMI = Weight (kg) / Height (m) * Height (m)
            double bmi = weight / (height * height);

            // Display the user's information and BMI result.
            System.out.println("\n========== BMI RESULTS ==========");
            System.out.println("Name: " + name);
            System.out.printf("Weight: %.2f kg%n", weight);
            System.out.printf("Height: %.2f m%n", height);
            System.out.printf("Your BMI: %.2f%n", bmi);

            // Determine the BMI category.
            if (bmi < 18.5) {
                System.out.println("Category: Underweight");

            } else if (bmi < 25) {
                System.out.println("Category: Normal weight");

            } else if (bmi < 30) {
                System.out.println("Category: Overweight");

            } else {
                System.out.println("Category: Obese");
            }

            System.out.println("=================================");
        }

        // Display the closing message.
        System.out.println("Thank you for using the BMI Calculator!");

        // Close the Scanner object.
        scanner.close();
    }
}
