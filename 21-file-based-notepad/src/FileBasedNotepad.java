
// 21-FileBasedNotepad.java
// Author: Furkan Yavuz Genç
// Description: A file-based notepad application that allows users to create,
// view, search, edit, and delete notes. Notes are stored in a text file.

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class FileBasedNotepad {

    static Scanner scanner = new Scanner(System.in);
    static ArrayList<Note> notes = new ArrayList<>();

    static final String FILE_NAME = "notes.txt";
    static int nextId = 1;

    public static void main(String[] args) {

        loadNotesFromFile();

        int choice;

        do {
            System.out.println("\n===== FILE-BASED NOTEPAD =====");
            System.out.println("1. Create New Note");
            System.out.println("2. View All Notes");
            System.out.println("3. Search Note");
            System.out.println("4. Edit Note");
            System.out.println("5. Delete Note");
            System.out.println("6. Save Notes");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    createNote();
                    break;
                case 2:
                    viewAllNotes();
                    break;
                case 3:
                    searchNote();
                    break;
                case 4:
                    editNote();
                    break;
                case 5:
                    deleteNote();
                    break;
                case 6:
                    saveNotesToFile();
                    break;
                case 7:
                    saveNotesToFile();
                    System.out.println("Notes saved. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 7);

        scanner.close();
    }

    // Load saved notes from the text file.
    public static void loadNotesFromFile() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No saved notes found. Starting with an empty notepad.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 3);

                if (parts.length == 3) {
                    try {
                        int id = Integer.parseInt(parts[0]);
                        String title = parts[1];
                        String content = parts[2];

                        notes.add(new Note(id, title, content));

                        if (id >= nextId) {
                            nextId = id + 1;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Skipping an invalid note record.");
                    }
                }
            }

            System.out.println(notes.size() + " note(s) loaded successfully.");

        } catch (IOException e) {
            System.out.println("Error loading notes: " + e.getMessage());
        }
    }

    // Create a new note.
    public static void createNote() {
        System.out.println("\n===== CREATE NEW NOTE =====");

        System.out.print("Enter note title: ");
        String title = scanner.nextLine().trim();

        if (title.isEmpty() || title.contains("|")) {
            System.out.println("Title cannot be empty or contain the '|' character.");
            return;
        }

        System.out.println("Enter note content:");
        String content = scanner.nextLine();

        if (content.contains("|")) {
            System.out.println("Content cannot contain the '|' character.");
            return;
        }

        Note note = new Note(nextId++, title, content);
        notes.add(note);

        saveNotesToFile();

        System.out.println("Note created successfully!");
        System.out.println("Note ID: " + note.getId());
    }

    // Display all notes.
    public static void viewAllNotes() {
        System.out.println("\n===== ALL NOTES =====");

        if (notes.isEmpty()) {
            System.out.println("No notes available.");
            return;
        }

        for (Note note : notes) {
            System.out.println(note);
            System.out.println("--------------------------------");
        }
    }

    // Search for a note by title or content.
    public static void searchNote() {
        System.out.println("\n===== SEARCH NOTE =====");

        if (notes.isEmpty()) {
            System.out.println("No notes available.");
            return;
        }

        System.out.print("Enter a keyword: ");
        String keyword = scanner.nextLine().trim().toLowerCase();

        if (keyword.isEmpty()) {
            System.out.println("Search keyword cannot be empty.");
            return;
        }

        boolean found = false;

        for (Note note : notes) {
            if (note.getTitle().toLowerCase().contains(keyword)
                    || note.getContent().toLowerCase().contains(keyword)) {

                System.out.println(note);
                System.out.println("--------------------------------");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching notes found.");
        }
    }

    // Edit an existing note.
    public static void editNote() {
        System.out.println("\n===== EDIT NOTE =====");

        if (notes.isEmpty()) {
            System.out.println("No notes available.");
            return;
        }

        viewAllNotes();

        System.out.print("Enter note ID to edit: ");
        int id = readInt();

        Note note = findNoteById(id);

        if (note == null) {
            System.out.println("Note not found.");
            return;
        }

        System.out.print("Enter new title: ");
        String newTitle = scanner.nextLine().trim();

        if (newTitle.isEmpty() || newTitle.contains("|")) {
            System.out.println("Title cannot be empty or contain the '|' character.");
            return;
        }

        System.out.println("Enter new content:");
        String newContent = scanner.nextLine();

        if (newContent.contains("|")) {
            System.out.println("Content cannot contain the '|' character.");
            return;
        }

        note.setTitle(newTitle);
        note.setContent(newContent);

        saveNotesToFile();

        System.out.println("Note updated successfully!");
    }

    // Delete a note by its ID.
    public static void deleteNote() {
        System.out.println("\n===== DELETE NOTE =====");

        if (notes.isEmpty()) {
            System.out.println("No notes available.");
            return;
        }

        viewAllNotes();

        System.out.print("Enter note ID to delete: ");
        int id = readInt();

        Note note = findNoteById(id);

        if (note == null) {
            System.out.println("Note not found.");
            return;
        }

        notes.remove(note);
        saveNotesToFile();

        System.out.println("Note deleted successfully!");
    }

    // Find a note by its ID.
    public static Note findNoteById(int id) {
        for (Note note : notes) {
            if (note.getId() == id) {
                return note;
            }
        }

        return null;
    }

    // Save all notes to the text file.
    public static void saveNotesToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (Note note : notes) {
                writer.write(note.getId() + "|" + note.getTitle()
                        + "|" + note.getContent());
                writer.newLine();
            }

            System.out.println("Notes saved to " + FILE_NAME + ".");

        } catch (IOException e) {
            System.out.println("Error saving notes: " + e.getMessage());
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

    // Note class represents a single note.
    static class Note {

        private int id;
        private String title;
        private String content;

        public Note(int id, String title, String content) {
            this.id = id;
            this.title = title;
            this.content = content;
        }

        public int getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getContent() {
            return content;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public void setContent(String content) {
            this.content = content;
        }

        @Override
        public String toString() {
            return "Note ID: " + id
                    + "\nTitle: " + title
                    + "\nContent: " + content;
        }
    }
}
