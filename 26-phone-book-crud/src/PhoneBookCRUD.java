
// 26-PhoneBookCRUD.java
// Author: Furkan Yavuz Genç
// Description: A phone book application that allows users to
// add, view, search, update, and delete contacts using file storage.

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class PhoneBookCRUD {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<Contact> contacts = new ArrayList<>();

    static final String FILE_NAME = "contacts.txt";

    public static void main(String[] args) {

        loadContactsFromFile();

        int choice;

        do {
            System.out.println("\n===== PHONE BOOK CRUD =====");
            System.out.println("1. Add Contact");
            System.out.println("2. View All Contacts");
            System.out.println("3. Search Contact");
            System.out.println("4. Update Contact");
            System.out.println("5. Delete Contact");
            System.out.println("6. View Contact Statistics");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    addContact();
                    break;
                case 2:
                    viewAllContacts();
                    break;
                case 3:
                    searchContact();
                    break;
                case 4:
                    updateContact();
                    break;
                case 5:
                    deleteContact();
                    break;
                case 6:
                    viewStatistics();
                    break;
                case 7:
                    saveContactsToFile();
                    System.out.println("Phone book saved. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 7);

        scanner.close();
    }

    // Add a new contact to the phone book.
    public static void addContact() {

        System.out.println("\n===== ADD CONTACT =====");

        System.out.print("Enter full name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine().trim();

        if (phone.isEmpty()) {
            System.out.println("Phone number cannot be empty.");
            return;
        }

        if (findContactByPhone(phone) != null) {
            System.out.println("This phone number already exists.");
            return;
        }

        System.out.print("Enter email address: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter address: ");
        String address = scanner.nextLine().trim();

        Contact contact = new Contact(name, phone, email, address);

        contacts.add(contact);

        saveContactsToFile();

        System.out.println("Contact added successfully!");
    }

    // Display all registered contacts.
    public static void viewAllContacts() {

        System.out.println("\n===== ALL CONTACTS =====");

        if (contacts.isEmpty()) {
            System.out.println("No contacts found.");
            return;
        }

        for (int i = 0; i < contacts.size(); i++) {

            System.out.println("\nContact #" + (i + 1));
            System.out.println(contacts.get(i));

            System.out.println("-----------------------------------");
        }

        System.out.println("Total Contacts: " + contacts.size());
    }

    // Search for a contact by name or phone number.
    public static void searchContact() {

        System.out.println("\n===== SEARCH CONTACT =====");

        System.out.print("Enter name or phone number: ");
        String keyword = scanner.nextLine().trim();

        if (keyword.isEmpty()) {
            System.out.println("Search field cannot be empty.");
            return;
        }

        boolean found = false;

        for (Contact contact : contacts) {

            if (contact.getName().toLowerCase()
                    .contains(keyword.toLowerCase())
                    || contact.getPhone().contains(keyword)) {

                System.out.println("\n" + contact);
                System.out.println("-----------------------------------");

                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching contact found.");
        }
    }

    // Update an existing contact.
    public static void updateContact() {

        System.out.println("\n===== UPDATE CONTACT =====");

        System.out.print("Enter phone number of the contact: ");
        String phone = scanner.nextLine().trim();

        Contact contact = findContactByPhone(phone);

        if (contact == null) {
            System.out.println("Contact not found.");
            return;
        }

        System.out.println("\nCurrent Contact Information:");
        System.out.println(contact);

        System.out.println("\nEnter new information (leave empty to keep current value).");

        System.out.print("New name: ");
        String name = scanner.nextLine().trim();

        System.out.print("New phone number: ");
        String newPhone = scanner.nextLine().trim();

        System.out.print("New email: ");
        String email = scanner.nextLine().trim();

        System.out.print("New address: ");
        String address = scanner.nextLine().trim();

        if (!name.isEmpty()) {
            contact.setName(name);
        }

        if (!newPhone.isEmpty()) {

            Contact existing = findContactByPhone(newPhone);

            if (existing != null && existing != contact) {
                System.out.println("This phone number belongs to another contact.");
                return;
            }

            contact.setPhone(newPhone);
        }

        if (!email.isEmpty()) {
            contact.setEmail(email);
        }

        if (!address.isEmpty()) {
            contact.setAddress(address);
        }

        saveContactsToFile();

        System.out.println("Contact updated successfully!");
    }

    // Delete a contact from the phone book.
    public static void deleteContact() {

        System.out.println("\n===== DELETE CONTACT =====");

        System.out.print("Enter phone number of the contact: ");
        String phone = scanner.nextLine().trim();

        Contact contact = findContactByPhone(phone);

        if (contact == null) {
            System.out.println("Contact not found.");
            return;
        }

        System.out.println("\nContact to be deleted:");
        System.out.println(contact);

        System.out.print("Are you sure? (Y/N): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("Y")) {

            contacts.remove(contact);

            saveContactsToFile();

            System.out.println("Contact deleted successfully!");

        } else {

            System.out.println("Delete operation cancelled.");
        }
    }

    // Find a contact using its phone number.
    public static Contact findContactByPhone(String phone) {

        for (Contact contact : contacts) {

            if (contact.getPhone().equals(phone)) {
                return contact;
            }
        }

        return null;
    }

    // Display phone book statistics.
    public static void viewStatistics() {

        System.out.println("\n===== CONTACT STATISTICS =====");

        System.out.println("Total Contacts: " + contacts.size());

        int emailCount = 0;
        int addressCount = 0;

        for (Contact contact : contacts) {

            if (!contact.getEmail().isEmpty()) {
                emailCount++;
            }

            if (!contact.getAddress().isEmpty()) {
                addressCount++;
            }
        }

        System.out.println("Contacts with Email: " + emailCount);
        System.out.println("Contacts with Address: " + addressCount);
        System.out.println("Contacts without Email: " +
                (contacts.size() - emailCount));
    }

    // Save all contacts to a text file.
    public static void saveContactsToFile() {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (Contact contact : contacts) {

                writer.write(
                        contact.getName() + "|" +
                                contact.getPhone() + "|" +
                                contact.getEmail() + "|" +
                                contact.getAddress()
                );

                writer.newLine();
            }

        } catch (IOException e) {

            System.out.println("Error saving contacts: " + e.getMessage());
        }
    }

    // Load contacts from a text file.
    public static void loadContactsFromFile() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No previous contacts found.");
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|", -1);

                if (parts.length == 4) {

                    Contact contact = new Contact(
                            parts[0],
                            parts[1],
                            parts[2],
                            parts[3]
                    );

                    contacts.add(contact);
                }
            }

            System.out.println(contacts.size() + " contact(s) loaded.");

        } catch (IOException e) {

            System.out.println("Error loading contacts: " + e.getMessage());
        }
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

    // Contact class represents a single phone book entry.
    static class Contact {

        private String name;
        private String phone;
        private String email;
        private String address;

        public Contact(String name, String phone,
                       String email, String address) {

            this.name = name;
            this.phone = phone;
            this.email = email;
            this.address = address;
        }

        public String getName() {
            return name;
        }

        public String getPhone() {
            return phone;
        }

        public String getEmail() {
            return email;
        }

        public String getAddress() {
            return address;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        @Override
        public String toString() {

            return "Name: " + name
                    + "\nPhone: " + phone
                    + "\nEmail: " + email
                    + "\nAddress: " + address;
        }
    }
}
