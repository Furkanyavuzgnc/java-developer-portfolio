// 13-EmployeePayrollSystem.java
// Author: Furkan Yavuz Genç
// Description: A simple employee payroll system that allows users to add, view, search, and calculate employee salaries.

import java.util.ArrayList;
import java.util.Scanner;

public class EmployeePayrollSystem {

    // Store all employees in an ArrayList.
    static ArrayList<Employee> employees = new ArrayList<>();

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== EMPLOYEE PAYROLL SYSTEM =====");
            System.out.println("1. Add Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Search Employee");
            System.out.println("4. Calculate Employee Salary");
            System.out.println("5. View Total Payroll");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addEmployee();
                    break;

                case 2:
                    viewEmployees();
                    break;

                case 3:
                    searchEmployee();
                    break;

                case 4:
                    calculateSalary();
                    break;

                case 5:
                    viewTotalPayroll();
                    break;

                case 6:
                    System.out.println("Exiting Employee Payroll System...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 6);

        scanner.close();
    }

    // Add a new employee to the system.
    public static void addEmployee() {

        System.out.print("Enter employee name: ");
        String name = scanner.nextLine();

        System.out.print("Enter employee ID: ");
        int id = scanner.nextInt();

        System.out.print("Enter monthly salary: ");
        double salary = scanner.nextDouble();
        scanner.nextLine();

        Employee newEmployee = new Employee(name, id, salary);

        employees.add(newEmployee);

        System.out.println("Employee added successfully!");
    }

    // Display all employees.
    public static void viewEmployees() {

        if (employees.isEmpty()) {
            System.out.println("No employees found in the system.");
            return;
        }

        System.out.println("\n===== EMPLOYEE LIST =====");

        for (int i = 0; i < employees.size(); i++) {
            System.out.println((i + 1) + ". " + employees.get(i));
        }
    }

    // Search for an employee by their ID.
    public static void searchEmployee() {

        System.out.print("Enter employee ID to search: ");
        int searchId = scanner.nextInt();
        scanner.nextLine();

        boolean found = false;

        for (Employee employee : employees) {

            if (employee.getId() == searchId) {
                System.out.println("Employee found: " + employee);
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("Employee not found.");
        }
    }

    // Calculate and display an employee's monthly and yearly salary.
    public static void calculateSalary() {

        System.out.print("Enter employee ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        for (Employee employee : employees) {

            if (employee.getId() == id) {

                double monthlySalary = employee.getSalary();
                double yearlySalary = monthlySalary * 12;

                System.out.printf("Employee Name: %s%n", employee.getName());
                System.out.printf("Monthly Salary: %.2f%n", monthlySalary);
                System.out.printf("Yearly Salary: %.2f%n", yearlySalary);

                return;
            }
        }

        System.out.println("Employee not found.");
    }

    // Calculate and display the total monthly payroll.
    public static void viewTotalPayroll() {

        if (employees.isEmpty()) {
            System.out.println("No employees available to calculate payroll.");
            return;
        }

        double totalPayroll = 0;

        for (Employee employee : employees) {
            totalPayroll += employee.getSalary();
        }

        System.out.printf("Total Monthly Payroll: %.2f%n", totalPayroll);
        System.out.printf("Total Yearly Payroll: %.2f%n", totalPayroll * 12);
    }

    // Employee class represents a single employee.
    static class Employee {

        private String name;
        private int id;
        private double salary;

        public Employee(String name, int id, double salary) {
            this.name = name;
            this.id = id;
            this.salary = salary;
        }

        public String getName() {
            return name;
        }

        public int getId() {
            return id;
        }

        public double getSalary() {
            return salary;
        }

        @Override
        public String toString() {
            return "ID: " + id
                    + " | Name: " + name
                    + " | Monthly Salary: " + String.format("%.2f", salary);
        }
    }
}
