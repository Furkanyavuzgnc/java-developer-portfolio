// 23-CsvReaderWriter.java
// Author: Furkan Yavuz Genç
// Description: A simple CSV reader and writer application that allows users to create, read, and display CSV files.

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class CsvReaderWriter {

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== CSV READER AND WRITER =====");
            System.out.println("1. Write CSV File");
            System.out.println("2. Read CSV File");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    writeCsvFile();
                    break;

                case 2:
                    readCsvFile();
                    break;

                case 3:
                    System.out.println("Exiting CSV Reader and Writer...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 3);

        scanner.close();
    }

    // Write data into a CSV file.
    public static void writeCsvFile() {

        System.out.print("Enter CSV file name: ");
        String fileName = scanner.nextLine();

        if (!fileName.toLowerCase().endsWith(".csv")) {
            fileName += ".csv";
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {

            System.out.print("How many records do you want to add? ");
            int numberOfRecords = scanner.nextInt();
            scanner.nextLine();

            for (int i = 0; i < numberOfRecords; i++) {

                System.out.println("\nRecord " + (i + 1));

                System.out.print("Enter name: ");
                String name = scanner.nextLine();

                System.out.print("Enter age: ");
                String age = scanner.nextLine();

                System.out.print("Enter city: ");
                String city = scanner.nextLine();

                // Write record data as comma-separated values.
                writer.write(name + "," + age + "," + city);
                writer.newLine();
            }

            System.out.println("CSV file created successfully!");

        } catch (IOException e) {
            System.out.println("Error writing CSV file: " + e.getMessage());
        }
    }

    // Read and display data from a CSV file.
    public static void readCsvFile() {

        System.out.print("Enter CSV file name to read: ");
        String fileName = scanner.nextLine();

        if (!fileName.toLowerCase().endsWith(".csv")) {
            fileName += ".csv";
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {

            String line;
            int recordNumber = 1;

            System.out.println("\n===== CSV FILE CONTENTS =====");

            while ((line = reader.readLine()) != null) {

                // Split each line into separate columns.
                String[] data = line.split(",", -1);

                System.out.println("\nRecord " + recordNumber);

                for (int i = 0; i < data.length; i++) {
                    System.out.println("Column " + (i + 1) + ": " + data[i]);
                }

                recordNumber++;
            }

            if (recordNumber == 1) {
                System.out.println("The CSV file is empty.");
            }

        } catch (IOException e) {
            System.out.println("Error reading CSV file: " + e.getMessage());
        }
    }
}