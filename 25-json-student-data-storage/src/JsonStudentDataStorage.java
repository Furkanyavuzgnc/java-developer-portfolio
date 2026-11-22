
// 25-JsonStudentDataStorage.java
// Author: Furkan Yavuz Genç
// Description: A student data storage system that allows users to add,
// view, search, update, and store student records in a JSON file.

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class JsonStudentDataStorage {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<Student> students = new ArrayList<>();

    static final String FILE_NAME = "students.json";

    public static void main(String[] args) {

        loadStudentsFromFile();

        int choice;

        do {
            System.out.println("\n===== JSON STUDENT DATA STORAGE =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("6. Save Students to JSON");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    addStudent();
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    searchStudent();
                    break;

                case 4:
                    updateStudent();
                    break;

                case 5:
                    deleteStudent();
                    break;

                case 6:
                    saveStudentsToFile();
                    break;

                case 7:
                    saveStudentsToFile();
                    System.out.println("Exiting JSON Student Data Storage...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 7);

        scanner.close();
    }

    // Add a new student to the system.
    public static void addStudent() {

        System.out.println("\n===== ADD STUDENT =====");

        System.out.print("Enter student ID: ");
        int id = readInt();

        if (findStudent(id) != null) {
            System.out.println("A student with this ID already exists.");
            return;
        }

        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter student age: ");
        int age = readInt();

        System.out.print("Enter student department: ");
        String department = scanner.nextLine().trim();

        System.out.print("Enter student GPA: ");
        double gpa = readDouble();

        if (name.isEmpty() || department.isEmpty() || age <= 0
                || gpa < 0 || gpa > 4.0) {
            System.out.println("Invalid student information.");
            return;
        }

        Student student = new Student(id, name, age, department, gpa);

        students.add(student);

        saveStudentsToFile();

        System.out.println("Student added successfully!");
    }

    // Display all students stored in the system.
    public static void viewStudents() {

        System.out.println("\n===== STUDENT LIST =====");

        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        for (Student student : students) {
            System.out.println(student);
            System.out.println("-----------------------------------");
        }
    }

    // Search for a student using their ID.
    public static void searchStudent() {

        System.out.println("\n===== SEARCH STUDENT =====");

        System.out.print("Enter student ID: ");
        int id = readInt();

        Student student = findStudent(id);

        if (student != null) {
            System.out.println("Student found:");
            System.out.println(student);
        } else {
            System.out.println("Student not found.");
        }
    }

    // Update the information of an existing student.
    public static void updateStudent() {

        System.out.println("\n===== UPDATE STUDENT =====");

        System.out.print("Enter student ID to update: ");
        int id = readInt();

        Student student = findStudent(id);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.print("Enter new name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter new age: ");
        int age = readInt();

        System.out.print("Enter new department: ");
        String department = scanner.nextLine().trim();

        System.out.print("Enter new GPA: ");
        double gpa = readDouble();

        if (name.isEmpty() || department.isEmpty() || age <= 0
                || gpa < 0 || gpa > 4.0) {
            System.out.println("Invalid student information.");
            return;
        }

        student.setName(name);
        student.setAge(age);
        student.setDepartment(department);
        student.setGpa(gpa);

        saveStudentsToFile();

        System.out.println("Student information updated successfully!");
    }

    // Delete a student from the system.
    public static void deleteStudent() {

        System.out.println("\n===== DELETE STUDENT =====");

        System.out.print("Enter student ID to delete: ");
        int id = readInt();

        Student student = findStudent(id);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        students.remove(student);

        saveStudentsToFile();

        System.out.println("Student deleted successfully!");
    }

    // Find a student by their ID.
    public static Student findStudent(int id) {

        for (Student student : students) {

            if (student.getId() == id) {
                return student;
            }
        }

        return null;
    }

    // Save all student records to a JSON file.
    public static void saveStudentsToFile() {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            writer.write("[");
            writer.newLine();

            for (int i = 0; i < students.size(); i++) {

                Student student = students.get(i);

                writer.write("  {");
                writer.newLine();

                writer.write("    \"id\": " + student.getId() + ",");
                writer.newLine();

                writer.write("    \"name\": \"" + escapeJson(student.getName()) + "\",");
                writer.newLine();

                writer.write("    \"age\": " + student.getAge() + ",");
                writer.newLine();

                writer.write("    \"department\": \"" + escapeJson(student.getDepartment()) + "\",");
                writer.newLine();

                writer.write("    \"gpa\": " + student.getGpa());
                writer.newLine();

                writer.write("  }");

                if (i < students.size() - 1) {
                    writer.write(",");
                }

                writer.newLine();
            }

            writer.write("]");

            System.out.println("Student data saved to JSON file.");

        } catch (IOException e) {
            System.out.println("Error saving student data: " + e.getMessage());
        }
    }

    // Escape special characters before writing JSON strings.
    public static String escapeJson(String value) {

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // Load student records from the JSON file.
    // This basic implementation reads the JSON format generated by this program.
    public static void loadStudentsFromFile() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No previous student data found.");
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;
            StringBuilder json = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                json.append(line.trim());
            }

            String content = json.toString();

            students.clear();

            java.util.regex.Pattern pattern =
                    java.util.regex.Pattern.compile(
                            "\\{\\s*\"id\"\\s*:\\s*(\\d+),\\s*" +
                                    "\"name\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\",\\s*" +
                                    "\"age\"\\s*:\\s*(\\d+),\\s*" +
                                    "\"department\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\",\\s*" +
                                    "\"gpa\"\\s*:\\s*([\\d.]+)\\s*\\}"
                    );

            java.util.regex.Matcher matcher = pattern.matcher(content);

            while (matcher.find()) {

                int id = Integer.parseInt(matcher.group(1));
                String name = unescapeJson(matcher.group(2));
                int age = Integer.parseInt(matcher.group(3));
                String department = unescapeJson(matcher.group(4));
                double gpa = Double.parseDouble(matcher.group(5));

                Student student = new Student(
                        id, name, age, department, gpa
                );

                students.add(student);
            }

            System.out.println(students.size() + " student record(s) loaded.");

        } catch (IOException e) {
            System.out.println("Error loading student data: " + e.getMessage());
        }
    }

    // Convert escaped JSON characters back to their original values.
    public static String unescapeJson(String value) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {

            char character = value.charAt(i);

            if (character == '\\' && i + 1 < value.length()) {

                char next = value.charAt(++i);

                switch (next) {
                    case '"':
                        result.append('"');
                        break;
                    case '\\':
                        result.append('\\');
                        break;
                    case 'n':
                        result.append('\n');
                        break;
                    case 'r':
                        result.append('\r');
                        break;
                    case 't':
                        result.append('\t');
                        break;
                    default:
                        result.append(next);
                }

            } else {
                result.append(character);
            }
        }

        return result.toString();
    }

    // Read an integer safely from the user.
    public static int readInt() {

        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            scanner.next();
        }

        int number = scanner.nextInt();
        scanner.nextLine();

        return number;
    }

    // Read a decimal number safely from the user.
    public static double readDouble() {

        while (!scanner.hasNextDouble()) {
            System.out.print("Please enter a valid GPA: ");
            scanner.next();
        }

        double number = scanner.nextDouble();
        scanner.nextLine();

        return number;
    }

    // Student class represents a single student record.
    static class Student {

        private int id;
        private String name;
        private int age;
        private String department;
        private double gpa;

        public Student(int id, String name, int age,
                       String department, double gpa) {

            this.id = id;
            this.name = name;
            this.age = age;
            this.department = department;
            this.gpa = gpa;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }

        public String getDepartment() {
            return department;
        }

        public double getGpa() {
            return gpa;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public void setGpa(double gpa) {
            this.gpa = gpa;
        }

        @Override
        public String toString() {

            return "Student ID: " + id
                    + "\nName: " + name
                    + "\nAge: " + age
                    + "\nDepartment: " + department
                    + "\nGPA: " + gpa;
        }
    }
}
