
// 20-CourierTrackingSystem.java
// Author: Furkan Yavuz Genç
// Description: A simple courier tracking system that allows users to create shipments,
// track packages, update delivery statuses, and view all shipments.

import java.util.ArrayList;
import java.util.Scanner;

public class CourierTrackingSystem {

    static Scanner scanner = new Scanner(System.in);
    static ArrayList<Shipment> shipments = new ArrayList<>();

    static int nextTrackingNumber = 1001;

    public static void main(String[] args) {

        addSampleShipments();

        int choice;

        do {
            System.out.println("\n===== COURIER TRACKING SYSTEM =====");
            System.out.println("1. Create New Shipment");
            System.out.println("2. Track Shipment");
            System.out.println("3. View All Shipments");
            System.out.println("4. Update Shipment Status");
            System.out.println("5. Cancel Shipment");
            System.out.println("6. View Shipment Statistics");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    createShipment();
                    break;
                case 2:
                    trackShipment();
                    break;
                case 3:
                    viewAllShipments();
                    break;
                case 4:
                    updateShipmentStatus();
                    break;
                case 5:
                    cancelShipment();
                    break;
                case 6:
                    viewStatistics();
                    break;
                case 7:
                    System.out.println("Thank you for using the courier tracking system!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 7);

        scanner.close();
    }

    // Add sample shipments to the system.
    public static void addSampleShipments() {
        shipments.add(new Shipment(
                "1001", "Ahmet Yilmaz", "Mehmet Demir",
                "Istanbul", "Ankara", "Preparing"
        ));

        shipments.add(new Shipment(
                "1002", "Ayse Kaya", "Zeynep Arslan",
                "Izmir", "Bursa", "In Transit"
        ));

        shipments.add(new Shipment(
                "1003", "Mustafa Can", "Ali Veli",
                "Antalya", "Istanbul", "Delivered"
        ));

        nextTrackingNumber = 1004;
    }

    // Create a new shipment.
    public static void createShipment() {
        System.out.println("\n===== CREATE NEW SHIPMENT =====");

        System.out.print("Sender name: ");
        String sender = scanner.nextLine();

        System.out.print("Receiver name: ");
        String receiver = scanner.nextLine();

        System.out.print("Origin city: ");
        String origin = scanner.nextLine();

        System.out.print("Destination city: ");
        String destination = scanner.nextLine();

        if (sender.trim().isEmpty() || receiver.trim().isEmpty()
                || origin.trim().isEmpty() || destination.trim().isEmpty()) {
            System.out.println("All fields are required.");
            return;
        }

        String trackingNumber = String.valueOf(nextTrackingNumber++);

        Shipment shipment = new Shipment(
                trackingNumber,
                sender,
                receiver,
                origin,
                destination,
                "Preparing"
        );

        shipments.add(shipment);

        System.out.println("\nShipment created successfully!");
        System.out.println("Your tracking number is: " + trackingNumber);
    }

    // Search for a shipment using its tracking number.
    public static void trackShipment() {
        System.out.println("\n===== TRACK SHIPMENT =====");

        System.out.print("Enter tracking number: ");
        String trackingNumber = scanner.nextLine().trim();

        Shipment shipment = findShipment(trackingNumber);

        if (shipment == null) {
            System.out.println("Shipment not found.");
            return;
        }

        System.out.println("\nShipment Details:");
        System.out.println(shipment);
    }

    // Display all shipments.
    public static void viewAllShipments() {
        System.out.println("\n===== ALL SHIPMENTS =====");

        if (shipments.isEmpty()) {
            System.out.println("No shipments found.");
            return;
        }

        for (Shipment shipment : shipments) {
            System.out.println(shipment);
            System.out.println("--------------------------------");
        }
    }

    // Update the status of a shipment.
    public static void updateShipmentStatus() {
        System.out.println("\n===== UPDATE SHIPMENT STATUS =====");

        System.out.print("Enter tracking number: ");
        String trackingNumber = scanner.nextLine().trim();

        Shipment shipment = findShipment(trackingNumber);

        if (shipment == null) {
            System.out.println("Shipment not found.");
            return;
        }

        if (shipment.getStatus().equals("Delivered")
                || shipment.getStatus().equals("Cancelled")) {
            System.out.println("This shipment cannot be updated.");
            return;
        }

        System.out.println("\nSelect new status:");
        System.out.println("1. Preparing");
        System.out.println("2. In Transit");
        System.out.println("3. Out for Delivery");
        System.out.println("4. Delivered");

        System.out.print("Enter your choice: ");
        int statusChoice = readInt();

        String newStatus;

        switch (statusChoice) {
            case 1:
                newStatus = "Preparing";
                break;
            case 2:
                newStatus = "In Transit";
                break;
            case 3:
                newStatus = "Out for Delivery";
                break;
            case 4:
                newStatus = "Delivered";
                break;
            default:
                System.out.println("Invalid status choice.");
                return;
        }

        shipment.setStatus(newStatus);

        System.out.println("Shipment status updated successfully!");
        System.out.println("New status: " + newStatus);
    }

    // Cancel a shipment.
    public static void cancelShipment() {
        System.out.println("\n===== CANCEL SHIPMENT =====");

        System.out.print("Enter tracking number: ");
        String trackingNumber = scanner.nextLine().trim();

        Shipment shipment = findShipment(trackingNumber);

        if (shipment == null) {
            System.out.println("Shipment not found.");
            return;
        }

        if (shipment.getStatus().equals("Delivered")) {
            System.out.println("Delivered shipments cannot be cancelled.");
            return;
        }

        if (shipment.getStatus().equals("Cancelled")) {
            System.out.println("This shipment is already cancelled.");
            return;
        }

        shipment.setStatus("Cancelled");

        System.out.println("Shipment cancelled successfully.");
    }

    // Display shipment statistics.
    public static void viewStatistics() {
        System.out.println("\n===== SHIPMENT STATISTICS =====");

        int preparing = 0;
        int inTransit = 0;
        int outForDelivery = 0;
        int delivered = 0;
        int cancelled = 0;

        for (Shipment shipment : shipments) {
            switch (shipment.getStatus()) {
                case "Preparing":
                    preparing++;
                    break;
                case "In Transit":
                    inTransit++;
                    break;
                case "Out for Delivery":
                    outForDelivery++;
                    break;
                case "Delivered":
                    delivered++;
                    break;
                case "Cancelled":
                    cancelled++;
                    break;
            }
        }

        System.out.println("Total Shipments: " + shipments.size());
        System.out.println("Preparing: " + preparing);
        System.out.println("In Transit: " + inTransit);
        System.out.println("Out for Delivery: " + outForDelivery);
        System.out.println("Delivered: " + delivered);
        System.out.println("Cancelled: " + cancelled);
    }

    // Find a shipment by tracking number.
    public static Shipment findShipment(String trackingNumber) {
        for (Shipment shipment : shipments) {
            if (shipment.getTrackingNumber().equals(trackingNumber)) {
                return shipment;
            }
        }

        return null;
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

    // Shipment class represents a courier shipment.
    static class Shipment {

        private String trackingNumber;
        private String sender;
        private String receiver;
        private String origin;
        private String destination;
        private String status;

        public Shipment(String trackingNumber, String sender, String receiver,
                        String origin, String destination, String status) {
            this.trackingNumber = trackingNumber;
            this.sender = sender;
            this.receiver = receiver;
            this.origin = origin;
            this.destination = destination;
            this.status = status;
        }

        public String getTrackingNumber() {
            return trackingNumber;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        @Override
        public String toString() {
            return "Tracking Number: " + trackingNumber
                    + "\nSender: " + sender
                    + "\nReceiver: " + receiver
                    + "\nOrigin: " + origin
                    + "\nDestination: " + destination
                    + "\nStatus: " + status;
        }
    }
}
