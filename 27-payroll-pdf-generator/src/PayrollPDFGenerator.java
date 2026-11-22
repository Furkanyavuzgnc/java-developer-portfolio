
// 27-PayrollPDFGenerator.java
// Author: Furkan Yavuz Genç
// Description: A payroll management system that calculates employee
// salaries and generates PDF payroll reports.

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class PayrollPDFGenerator {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<Employee> employees = new ArrayList<>();

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== PAYROLL PDF GENERATOR =====");
            System.out.println("1. Add Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Search Employee");
            System.out.println("4. Calculate Payroll");
            System.out.println("5. Generate Payroll PDF");
            System.out.println("6. View Payroll Statistics");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    addEmployee();
                    break;
                case 2:
                    viewAllEmployees();
                    break;
                case 3:
                    searchEmployee();
                    break;
                case 4:
                    calculatePayroll();
                    break;
                case 5:
                    generatePayrollPDF();
                    break;
                case 6:
                    viewStatistics();
                    break;
                case 7:
                    System.out.println("Payroll system closed. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 7);

        scanner.close();
    }

    // Add a new employee.
    public static void addEmployee() {

        System.out.println("\n===== ADD EMPLOYEE =====");

        System.out.print("Enter employee ID: ");
        int id = readInt();

        if (findEmployeeById(id) != null) {
            System.out.println("Employee ID already exists.");
            return;
        }

        System.out.print("Enter employee name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        System.out.print("Enter department: ");
        String department = scanner.nextLine().trim();

        System.out.print("Enter monthly gross salary: ");
        double grossSalary = readDouble();

        if (grossSalary <= 0) {
            System.out.println("Salary must be greater than zero.");
            return;
        }

        System.out.print("Enter tax percentage: ");
        double taxRate = readDouble();

        if (taxRate < 0 || taxRate > 100) {
            System.out.println("Tax rate must be between 0 and 100.");
            return;
        }

        Employee employee = new Employee(
                id, name, department, grossSalary, taxRate
        );

        employees.add(employee);

        System.out.println("Employee added successfully!");
    }

    // Display all employees.
    public static void viewAllEmployees() {

        System.out.println("\n===== ALL EMPLOYEES =====");

        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }

        for (Employee employee : employees) {
            System.out.println(employee);
            System.out.println("-----------------------------------");
        }

        System.out.println("Total Employees: " + employees.size());
    }

    // Search for an employee by ID.
    public static void searchEmployee() {

        System.out.println("\n===== SEARCH EMPLOYEE =====");

        System.out.print("Enter employee ID: ");
        int id = readInt();

        Employee employee = findEmployeeById(id);

        if (employee == null) {
            System.out.println("Employee not found.");
            return;
        }

        System.out.println("\nEmployee Information:");
        System.out.println(employee);
    }

    // Find an employee using their ID.
    public static Employee findEmployeeById(int id) {

        for (Employee employee : employees) {

            if (employee.getId() == id) {
                return employee;
            }
        }

        return null;
    }

    // Calculate the payroll of all employees.
    public static void calculatePayroll() {

        System.out.println("\n===== PAYROLL CALCULATION =====");

        if (employees.isEmpty()) {
            System.out.println("No employees available.");
            return;
        }

        for (Employee employee : employees) {

            System.out.println("\nEmployee: " + employee.getName());

            System.out.printf("Gross Salary: %.2f%n",
                    employee.getGrossSalary());

            System.out.printf("Tax Amount: %.2f%n",
                    employee.getTaxAmount());

            System.out.printf("Net Salary: %.2f%n",
                    employee.getNetSalary());

            System.out.println("-----------------------------------");
        }
    }

    // Generate a PDF payroll report for an employee.
    public static void generatePayrollPDF() {

        System.out.println("\n===== GENERATE PAYROLL PDF =====");

        if (employees.isEmpty()) {
            System.out.println("No employees available.");
            return;
        }

        System.out.print("Enter employee ID: ");
        int id = readInt();

        Employee employee = findEmployeeById(id);

        if (employee == null) {
            System.out.println("Employee not found.");
            return;
        }

        String fileName = "payroll_" + employee.getId() + ".pdf";

        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage();

            document.addPage(page);

            try (PDPageContentStream content =
                         new PDPageContentStream(document, page)) {

                PDType1Font boldFont = new PDType1Font(
                        Standard14Fonts.FontName.HELVETICA_BOLD
                );

                PDType1Font regularFont = new PDType1Font(
                        Standard14Fonts.FontName.HELVETICA
                );

                content.beginText();

                content.setFont(boldFont, 20);

                content.newLineAtOffset(50, 750);

                content.showText("EMPLOYEE PAYROLL REPORT");

                content.endText();

                content.beginText();

                content.setFont(regularFont, 12);

                content.newLineAtOffset(50, 700);

                content.showText("Employee ID: " + employee.getId());

                content.newLineAtOffset(0, -25);

                content.showText("Employee Name: " + employee.getName());

                content.newLineAtOffset(0, -25);

                content.showText("Department: " + employee.getDepartment());

                content.newLineAtOffset(0, -40);

                content.showText("-----------------------------------");

                content.newLineAtOffset(0, -30);

                content.showText(
                        String.format("Gross Salary: %.2f",
                                employee.getGrossSalary())
                );

                content.newLineAtOffset(0, -25);

                content.showText(
                        String.format("Tax Rate: %.2f%%",
                                employee.getTaxRate())
                );

                content.newLineAtOffset(0, -25);

                content.showText(
                        String.format("Tax Amount: %.2f",
                                employee.getTaxAmount())
                );

                content.newLineAtOffset(0, -25);

                content.showText(
                        String.format("Net Salary: %.2f",
                                employee.getNetSalary())
                );

                content.newLineAtOffset(0, -40);

                content.showText("-----------------------------------");

                content.newLineAtOffset(0, -35);

                content.showText("Generated by Payroll PDF Generator");

                content.endText();
            }

            document.save(new File(fileName));

            System.out.println("Payroll PDF generated successfully!");
            System.out.println("File: " + fileName);

        } catch (IOException e) {

            System.out.println("Error generating PDF: " + e.getMessage());
        }
    }

    // Display payroll statistics.
    public static void viewStatistics() {

        System.out.println("\n===== PAYROLL STATISTICS =====");

        if (employees.isEmpty()) {
            System.out.println("No payroll data available.");
            return;
        }

        double totalGrossSalary = 0;
        double totalNetSalary = 0;
        double totalTax = 0;

        for (Employee employee : employees) {

            totalGrossSalary += employee.getGrossSalary();

            totalNetSalary += employee.getNetSalary();

            totalTax += employee.getTaxAmount();
        }

        System.out.println("Total Employees: " + employees.size());

        System.out.printf("Total Gross Salary: %.2f%n",
                totalGrossSalary);

        System.out.printf("Total Tax Amount: %.2f%n",
                totalTax);

        System.out.printf("Total Net Salary: %.2f%n",
                totalNetSalary);

        System.out.printf("Average Net Salary: %.2f%n",
                totalNetSalary / employees.size());
    }

    // Read an integer safely.
    public static int readInt() {

        while (!scanner.hasNextInt()) {

            System.out.print("Please enter a valid number: ");
            scanner.next();
        }

        int number = scanner.nextInt();

        scanner.nextLine();

        return number;
    }

    // Read a decimal number safely.
    public static double readDouble() {

        while (true) {

            try {

                String input = scanner.nextLine().trim();

                double number = Double.parseDouble(
                        input.replace(',', '.')
                );

                if (Double.isFinite(number)) {
                    return number;
                }

                System.out.print("Please enter a finite number: ");

            } catch (NumberFormatException e) {

                System.out.print("Please enter a valid decimal number: ");
            }
        }
    }

    // Employee class represents a company employee.
    static class Employee {

        private int id;
        private String name;
        private String department;
        private double grossSalary;
        private double taxRate;

        public Employee(int id, String name, String department,
                        double grossSalary, double taxRate) {

            this.id = id;
            this.name = name;
            this.department = department;
            this.grossSalary = grossSalary;
            this.taxRate = taxRate;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getDepartment() {
            return department;
        }

        public double getGrossSalary() {
            return grossSalary;
        }

        public double getTaxRate() {
            return taxRate;
        }

        public double getTaxAmount() {
            return grossSalary * taxRate / 100;
        }

        public double getNetSalary() {
            return grossSalary - getTaxAmount();
        }

        @Override
        public String toString() {

            return "Employee ID: " + id
                    + "\nName: " + name
                    + "\nDepartment: " + department
                    + "\nGross Salary: " + grossSalary
                    + "\nTax Rate: " + taxRate + "%"
                    + "\nTax Amount: " + getTaxAmount()
                    + "\nNet Salary: " + getNetSalary();
        }
    }
}
