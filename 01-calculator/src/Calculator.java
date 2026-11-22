// 01-Calculator.java
// Author: Furkan Yavuz Genç
// Description: A simple calculator that performs basic arithmetic operations (add, subtract, multiply, divide).

import java.util.Scanner;

public class Calculator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to the Simple Calculator!");

        // Ask for the first number
        System.out.print("Enter the first number: ");
        double firstNumber = scanner.nextDouble();

        // Ask for the second number
        System.out.print("Enter the second number: ");
        double secondNumber = scanner.nextDouble();

        // Ask for the operation
        System.out.println("Select operation: +  -  *  /");
        System.out.print("Enter your choice: ");
        char operation = scanner.next().charAt(0);

        double result;

        // Perform calculation based on operation
        switch (operation) {
            case '+':
                result = firstNumber + secondNumber;
                System.out.println("Result: " + result);
                break;
            case '-':
                result = firstNumber - secondNumber;
                System.out.println("Result: " + result);
                break;
            case '*':
                result = firstNumber * secondNumber;
                System.out.println("Result: " + result);
                break;
            case '/':
                if (secondNumber != 0) {
                    result = firstNumber / secondNumber;
                    System.out.println("Result: " + result);
                } else {
                    System.out.println("Error: Division by zero is not allowed!");
                }
                break;
            default:
                System.out.println("Invalid operation selected!");
                break;
        }

        System.out.println("Thank you for using the Simple Calculator!");
        scanner.close();
    }
}