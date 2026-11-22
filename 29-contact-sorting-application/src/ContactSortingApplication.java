
// 29-ContactSortingApplication.java
// Author: Furkan Yavuz Genç
// Description: A contact management application that allows users to
// add, view, search, and sort contacts using different sorting criteria.

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;

public class ContactSortingApplication {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<Contact> contacts = new ArrayList<>();

    static final String FILE_NAME = "sorted_contacts.txt";

    public static void main(String[] args) {

        loadContactsFromFile();

        int choice;

        do {
            System.out.println("\n===== CONTACT SORTING APPLICATION =====");
            System.out.println("1. Add Contact");
            System.out.println("2. View All Contacts");
            System.out.println("3. Search Contact");
            System.out.println("4. Sort Contacts by Name");
            System.out.println("5. Sort Contacts by Phone Number");
            System.out.println("6. Sort Contacts by Email");
            System.out.println("7. Sort Contacts by Name (Descending)");
            System.out.println("8. Remove Contact");
            System.out.println("9. View Contact Statistics");
            System.out.println("10. Exit");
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
                    sortByName();
                    break;
                case 5:
                    sortByPhone();
                    break;
                case 6:
                    sortByEmail();
                    break;
                case 7:
                    sortByNameDescending();
                    break;
                case 8:
                    removeContact();
                    break;
                case 9:
                    viewStatistics();
                    break;
                case 10:
                    saveContactsToFile();
                    System.out.println("Contacts saved. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 10);

        scanner.close();
    }

    // Add a new contact.
    public static void addContact() {

        System.out.println("\n===== ADD CONTACT =====");

        System.out.print("Enter contact ID: ");
        int id = readInt();

        if (findContactById(id) != null) {
            System.out.println("Contact ID already exists.");
            return;
        }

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

        System.out.print("Enter email address: ");
        String email = scanner.nextLine().trim();

        if (email.isEmpty()) {
            System.out.println("Email cannot be empty.");
            return;
        }

        if (findContactByPhone(phone) != null) {
            System.out.println("Phone number already exists.");
            return;
        }

        Contact contact = new Contact(id, name, phone, email);

        contacts.add(contact);

        saveContactsToFile();

        System.out.println("Contact added successfully!");
    }

    // Display all contacts.
    public static void viewAllContacts() {

        System.out.println("\n===== ALL CONTACTS =====");

        if (contacts.isEmpty()) {
            System.out.println("No contacts found.");
            return;
        }

        for (Contact contact : contacts) {

            System.out.println(contact);

            System.out.println("-----------------------------------");
        }

        System.out.println("Total Contacts: " + contacts.size());
    }

    // Search contacts by name or phone number.
    public static void searchContact() {

        System.out.println("\n===== SEARCH CONTACT =====");

        System.out.print("Enter name or phone number: ");
        String keyword = scanner.nextLine().trim();

        if (keyword.isEmpty()) {
            System.out.println("Search keyword cannot be empty.");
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

    // Sort contacts alphabetically by name (ascending).
    public static void sortByName() {

        System.out.println("\n===== SORT BY NAME =====");

        if (contacts.isEmpty()) {
            System.out.println("No contacts available.");
            return;
        }

        Collections.sort(
                contacts,
                Comparator.comparing(
                        contact -> contact.getName().toLowerCase()
                )
        );

        saveContactsToFile();

        System.out.println("Contacts sorted by name (A-Z).");

        viewAllContacts();
    }

    // Sort contacts by phone number.
    public static void sortByPhone() {

        System.out.println("\n===== SORT BY PHONE NUMBER =====");

        if (contacts.isEmpty()) {
            System.out.println("No contacts available.");
            return;
        }

        contacts.sort(
                Comparator.comparing(Contact::getPhone)
        );

        saveContactsToFile();

        System.out.println("Contacts sorted by phone number.");

        viewAllContacts();
    }

    // Sort contacts alphabetically by email.
    public static void sortByEmail() {

        System.out.println("\n===== SORT BY EMAIL =====");

        if (contacts.isEmpty()) {
            System.out.println("No contacts available.");
            return;
        }

        contacts.sort(
                Comparator.comparing(
                        contact -> contact.getEmail().toLowerCase()
                )
        );

        saveContactsToFile();

        System.out.println("Contacts sorted by email.");

        viewAllContacts();
    }

    // Sort contacts alphabetically by name (descending).
    public static void sortByNameDescending() {

        System.out.println("\n===== SORT BY NAME (Z-A) =====");

        if (contacts.isEmpty()) {
            System.out.println("No contacts available.");
            return;
        }

        contacts.sort(
                Comparator.comparing(
                        (Contact contact) ->
                                contact.getName().toLowerCase()
                ).reversed()
        );

        saveContactsToFile();

        System.out.println("Contacts sorted by name (Z-A).");

        viewAllContacts();
    }

    // Remove a contact using its ID.
    public static void removeContact() {

        System.out.println("\n===== REMOVE CONTACT =====");

        System.out.print("Enter contact ID: ");
        int id = readInt();

        Contact contact = findContactById(id);

        if (contact == null) {
            System.out.println("Contact not found.");
            return;
        }

        System.out.println("\nContact to be removed:");
        System.out.println(contact);

        System.out.print("Are you sure? (Y/N): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("Y")) {

            contacts.remove(contact);

            saveContactsToFile();

            System.out.println("Contact removed successfully!");

        } else {

            System.out.println("Remove operation cancelled.");
        }
    }

    // Find a contact using its ID.
    public static Contact findContactById(int id) {

        for (Contact contact : contacts) {

            if (contact.getId() == id) {
                return contact;
            }
        }

        return null;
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

    // Display contact statistics.
    public static void viewStatistics() {

        System.out.println("\n===== CONTACT STATISTICS =====");

        if (contacts.isEmpty()) {
            System.out.println("No contact data available.");
            return;
        }

        int emailCount = 0;

        for (Contact contact : contacts) {

            if (!contact.getEmail().isEmpty()) {
                emailCount++;
            }
        }

        System.out.println("Total Contacts: " + contacts.size());

        System.out.println("Contacts with Email: " + emailCount);

        System.out.println("Contacts without Email: " +
                (contacts.size() - emailCount));
    }

    // Save contacts to a text file.
    public static void saveContactsToFile() {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (Contact contact : contacts) {

                writer.write(
                        contact.getId() + "|" +
                                contact.getName() + "|" +
                                contact.getPhone() + "|" +
                                contact.getEmail()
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

                String[] parts = line.split("\\|", 4);

                if (parts.length == 4) {

                    try {

                        Contact contact = new Contact(
                                Integer.parseInt(parts[0]),
                                parts[1],
                                parts[2],
                                parts[3]
                        );

                        contacts.add(contact);

                    } catch (NumberFormatException e) {

                        System.out.println("Invalid contact record skipped.");
                    }
                }
            }

            System.out.println(
                    contacts.size() + " contact(s) loaded."
            );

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

    // Contact class represents a single contact.
    static class Contact {

        private int id;
        private String name;
        private String phone;
        private String email;

        public Contact(int id, String name, String phone, String email) {

            this.id = id;
            this.name = name;
            this.phone = phone;
            this.email = email;
        }

        public int getId() {
            return id;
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

        public void setName(String name) {
            this.name = name;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        @Override
        public String toString() {

            return "Contact ID: " + id
                    + "\nName: " + name
                    + "\nPhone: " + phone
                    + "\nEmail: " + email;
        }
    }
}
