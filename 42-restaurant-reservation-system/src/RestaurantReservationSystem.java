// 42-RestaurantReservationSystem.java
// Author: Furkan Yavuz Genç
// Description: A restaurant reservation system with file-based data storage.

import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class RestaurantReservationSystem {

    private static final Scanner scanner = new Scanner(System.in);

    private static final String FILE_NAME = "reservations.csv";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final ArrayList<Reservation> reservations =
            new ArrayList<>();

    private static int nextReservationId = 1;

    public static void main(String[] args) {

        loadReservations();

        boolean running = true;

        System.out.println("====================================");
        System.out.println("     RESTAURANT RESERVATION SYSTEM");
        System.out.println("====================================");

        while (running) {

            showMenu();

            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    addReservation();
                    break;

                case "2":
                    listReservations();
                    break;

                case "3":
                    searchReservation();
                    break;

                case "4":
                    updateReservation();
                    break;

                case "5":
                    cancelReservation();
                    break;

                case "6":
                    showAvailableTables();
                    break;

                case "7":
                    running = false;
                    saveReservations();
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
        System.out.println("1. Add Reservation");
        System.out.println("2. List Reservations");
        System.out.println("3. Search Reservation");
        System.out.println("4. Update Reservation");
        System.out.println("5. Cancel Reservation");
        System.out.println("6. Check Available Tables");
        System.out.println("7. Exit");
        System.out.println("==========================");
    }

    // Add a new reservation
    private static void addReservation() {

        System.out.println("\n--- Add Reservation ---");

        System.out.print("Customer name: ");
        String customerName = scanner.nextLine().trim();

        System.out.print("Phone number: ");
        String phone = scanner.nextLine().trim();

        System.out.print("Reservation date (yyyy-MM-dd): ");
        LocalDate date = readDate();

        System.out.print("Reservation time (HH:mm): ");
        LocalTime time = readTime();

        System.out.print("Number of guests: ");
        int guests = readInteger();

        System.out.print("Table number (1-10): ");
        int tableNumber = readInteger();

        if (customerName.isEmpty() || phone.isEmpty() || guests <= 0) {
            System.out.println("Invalid reservation information.");
            return;
        }

        if (date.isBefore(LocalDate.now())) {
            System.out.println("Reservation date cannot be in the past.");
            return;
        }

        if (tableNumber < 1 || tableNumber > 10) {
            System.out.println("Invalid table number. Choose between 1 and 10.");
            return;
        }

        if (guests > 8) {
            System.out.println("A table can accommodate a maximum of 8 guests.");
            return;
        }

        if (!isTableAvailable(tableNumber, date, time, -1)) {
            System.out.println("This table is already reserved at that time.");
            return;
        }

        Reservation reservation = new Reservation(
                nextReservationId++,
                customerName,
                phone,
                date,
                time,
                guests,
                tableNumber
        );

        reservations.add(reservation);

        saveReservations();

        System.out.println("Reservation created successfully!");
        System.out.println("Reservation ID: " + reservation.getId());
    }

    // Display all reservations
    private static void listReservations() {

        System.out.println("\n--- All Reservations ---");

        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }

        for (Reservation reservation : reservations) {
            displayReservation(reservation);
        }
    }

    // Search reservation by ID
    private static void searchReservation() {

        System.out.println("\n--- Search Reservation ---");

        System.out.print("Enter reservation ID: ");
        int id = readInteger();

        Reservation reservation = findReservation(id);

        if (reservation == null) {
            System.out.println("Reservation not found.");
        } else {
            displayReservation(reservation);
        }
    }

    // Update an existing reservation
    private static void updateReservation() {

        System.out.println("\n--- Update Reservation ---");

        System.out.print("Enter reservation ID: ");
        int id = readInteger();

        Reservation reservation = findReservation(id);

        if (reservation == null) {
            System.out.println("Reservation not found.");
            return;
        }

        System.out.print("New customer name: ");
        String customerName = scanner.nextLine().trim();

        System.out.print("New phone number: ");
        String phone = scanner.nextLine().trim();

        System.out.print("New reservation date (yyyy-MM-dd): ");
        LocalDate date = readDate();

        System.out.print("New reservation time (HH:mm): ");
        LocalTime time = readTime();

        System.out.print("New number of guests: ");
        int guests = readInteger();

        System.out.print("New table number (1-10): ");
        int tableNumber = readInteger();

        if (customerName.isEmpty() || phone.isEmpty()
                || guests <= 0 || guests > 8
                || tableNumber < 1 || tableNumber > 10) {

            System.out.println("Invalid reservation information.");
            return;
        }

        if (date.isBefore(LocalDate.now())) {
            System.out.println("Reservation date cannot be in the past.");
            return;
        }

        if (!isTableAvailable(tableNumber, date, time, id)) {
            System.out.println("This table is already reserved at that time.");
            return;
        }

        reservation.setCustomerName(customerName);
        reservation.setPhone(phone);
        reservation.setDate(date);
        reservation.setTime(time);
        reservation.setGuests(guests);
        reservation.setTableNumber(tableNumber);

        saveReservations();

        System.out.println("Reservation updated successfully!");
    }

    // Cancel a reservation
    private static void cancelReservation() {

        System.out.println("\n--- Cancel Reservation ---");

        System.out.print("Enter reservation ID: ");
        int id = readInteger();

        Reservation reservation = findReservation(id);

        if (reservation == null) {
            System.out.println("Reservation not found.");
            return;
        }

        reservations.remove(reservation);

        saveReservations();

        System.out.println("Reservation cancelled successfully!");
    }

    // Display tables available for a specific date and time
    private static void showAvailableTables() {

        System.out.println("\n--- Available Tables ---");

        System.out.print("Reservation date (yyyy-MM-dd): ");
        LocalDate date = readDate();

        System.out.print("Reservation time (HH:mm): ");
        LocalTime time = readTime();

        System.out.println("\nAvailable tables:");

        boolean found = false;

        for (int table = 1; table <= 10; table++) {

            if (isTableAvailable(table, date, time, -1)) {

                System.out.println("Table " + table);

                found = true;
            }
        }

        if (!found) {
            System.out.println("No tables available at this time.");
        }
    }

    // Check whether a table is available
    private static boolean isTableAvailable(
            int tableNumber,
            LocalDate date,
            LocalTime time,
            int excludedReservationId) {

        for (Reservation reservation : reservations) {

            if (reservation.getId() == excludedReservationId) {
                continue;
            }

            if (reservation.getTableNumber() == tableNumber
                    && reservation.getDate().equals(date)
                    && reservation.getTime().equals(time)) {

                return false;
            }
        }

        return true;
    }

    // Find reservation by ID
    private static Reservation findReservation(int id) {

        for (Reservation reservation : reservations) {

            if (reservation.getId() == id) {
                return reservation;
            }
        }

        return null;
    }

    // Display reservation details
    private static void displayReservation(Reservation reservation) {

        System.out.println("------------------------------------");
        System.out.println("Reservation ID : " + reservation.getId());
        System.out.println("Customer Name  : " + reservation.getCustomerName());
        System.out.println("Phone          : " + reservation.getPhone());
        System.out.println("Date           : " + reservation.getDate());
        System.out.println("Time           : " + reservation.getTime());
        System.out.println("Guests         : " + reservation.getGuests());
        System.out.println("Table Number   : " + reservation.getTableNumber());
        System.out.println("------------------------------------");
    }

    // Save reservations to CSV file
    private static void saveReservations() {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (Reservation reservation : reservations) {

                writer.write(
                        reservation.getId() + "," +
                                reservation.getCustomerName() + "," +
                                reservation.getPhone() + "," +
                                reservation.getDate() + "," +
                                reservation.getTime() + "," +
                                reservation.getGuests() + "," +
                                reservation.getTableNumber()
                );

                writer.newLine();
            }

        } catch (IOException e) {

            System.out.println("Error saving reservations: " + e.getMessage());
        }
    }

    // Load reservations from CSV file
    private static void loadReservations() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length != 7) {
                    continue;
                }

                try {

                    Reservation reservation = new Reservation(
                            Integer.parseInt(data[0]),
                            data[1],
                            data[2],
                            LocalDate.parse(data[3]),
                            LocalTime.parse(data[4]),
                            Integer.parseInt(data[5]),
                            Integer.parseInt(data[6])
                    );

                    reservations.add(reservation);

                    nextReservationId = Math.max(
                            nextReservationId,
                            reservation.getId() + 1
                    );

                } catch (RuntimeException e) {

                    System.out.println("Skipping invalid reservation record.");
                }
            }

            System.out.println("Reservations loaded successfully.");

        } catch (IOException e) {

            System.out.println("Error loading reservations: " + e.getMessage());
        }
    }

    // Read integer input safely
    private static int readInteger() {

        while (true) {

            try {

                return Integer.parseInt(scanner.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.print("Please enter a valid number: ");
            }
        }
    }

    // Read and validate date
    private static LocalDate readDate() {

        while (true) {

            try {

                return LocalDate.parse(
                        scanner.nextLine().trim(),
                        DATE_FORMAT
                );

            } catch (DateTimeParseException e) {

                System.out.print("Invalid date. Use yyyy-MM-dd: ");
            }
        }
    }

    // Read and validate time
    private static LocalTime readTime() {

        while (true) {

            try {

                return LocalTime.parse(
                        scanner.nextLine().trim(),
                        TIME_FORMAT
                );

            } catch (DateTimeParseException e) {

                System.out.print("Invalid time. Use HH:mm: ");
            }
        }
    }

    // Reservation model class
    static class Reservation {

        private final int id;
        private String customerName;
        private String phone;
        private LocalDate date;
        private LocalTime time;
        private int guests;
        private int tableNumber;

        public Reservation(
                int id,
                String customerName,
                String phone,
                LocalDate date,
                LocalTime time,
                int guests,
                int tableNumber) {

            this.id = id;
            this.customerName = customerName;
            this.phone = phone;
            this.date = date;
            this.time = time;
            this.guests = guests;
            this.tableNumber = tableNumber;
        }

        public int getId() {
            return id;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public LocalDate getDate() {
            return date;
        }

        public void setDate(LocalDate date) {
            this.date = date;
        }

        public LocalTime getTime() {
            return time;
        }

        public void setTime(LocalTime time) {
            this.time = time;
        }

        public int getGuests() {
            return guests;
        }

        public void setGuests(int guests) {
            this.guests = guests;
        }

        public int getTableNumber() {
            return tableNumber;
        }

        public void setTableNumber(int tableNumber) {
            this.tableNumber = tableNumber;
        }
    }
}