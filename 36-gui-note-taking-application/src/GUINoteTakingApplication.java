
// 36-GUINoteTakingApplication.java
// Author: Furkan Yavuz Genç
// Description: A graphical note-taking application that allows users to create, edit, delete, and save notes.

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

class Note implements Serializable {
    private static final long serialVersionUID = 1L;

    private String title;
    private String content;
    private String date;

    public Note(String title, String content) {
        this.title = title;
        this.content = content;
        this.date = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        );
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getDate() {
        return date;
    }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
        this.date = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        );
    }

    @Override
    public String toString() {
        return title + " (" + date + ")";
    }
}

public class GUINoteTakingApplication extends JFrame {

    private final DefaultListModel<Note> listModel;
    private final JList<Note> noteList;
    private final JTextField titleField;
    private final JTextArea contentArea;

    private final ArrayList<Note> notes;
    private static final String FILE_NAME = "notes.dat";

    public GUINoteTakingApplication() {
        setTitle("GUI Note Taking Application");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        notes = loadNotes();
        listModel = new DefaultListModel<>();

        for (Note note : notes) {
            listModel.addElement(note);
        }

        noteList = new JList<>(listModel);
        noteList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        titleField = new JTextField();
        contentArea = new JTextArea();
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);

        createInterface();

        noteList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedNote();
            }
        });
    }

    private void createInterface() {
        setLayout(new BorderLayout(10, 10));

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(
                BorderFactory.createTitledBorder("Saved Notes")
        );

        leftPanel.add(new JScrollPane(noteList), BorderLayout.CENTER);
        leftPanel.setPreferredSize(new Dimension(250, 0));

        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 5, 10, 10)
        );

        JPanel titlePanel = new JPanel(new BorderLayout(5, 5));
        titlePanel.add(new JLabel("Note Title:"), BorderLayout.NORTH);
        titlePanel.add(titleField, BorderLayout.CENTER);

        JPanel contentPanel = new JPanel(new BorderLayout(5, 5));
        contentPanel.add(new JLabel("Note Content:"), BorderLayout.NORTH);
        contentPanel.add(new JScrollPane(contentArea), BorderLayout.CENTER);

        JPanel editorPanel = new JPanel(new BorderLayout(5, 10));
        editorPanel.add(titlePanel, BorderLayout.NORTH);
        editorPanel.add(contentPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 5)
        );

        JButton addButton = new JButton("Add Note");
        JButton updateButton = new JButton("Update Note");
        JButton deleteButton = new JButton("Delete Note");
        JButton clearButton = new JButton("Clear");

        addButton.addActionListener(e -> addNote());
        updateButton.addActionListener(e -> updateNote());
        deleteButton.addActionListener(e -> deleteNote());
        clearButton.addActionListener(e -> clearFields());

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        rightPanel.add(editorPanel, BorderLayout.CENTER);
        rightPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
    }

    private void addNote() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();

        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both title and content.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Note note = new Note(title, content);

        notes.add(note);
        listModel.addElement(note);

        saveNotes();
        clearFields();

        JOptionPane.showMessageDialog(
                this,
                "Note added successfully!"
        );
    }

    private void updateNote() {
        int selectedIndex = noteList.getSelectedIndex();

        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a note to update."
            );
            return;
        }

        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();

        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Title and content cannot be empty."
            );
            return;
        }

        Note selectedNote = notes.get(selectedIndex);
        selectedNote.update(title, content);

        listModel.setElementAt(selectedNote, selectedIndex);

        saveNotes();
        clearFields();

        JOptionPane.showMessageDialog(
                this,
                "Note updated successfully!"
        );
    }

    private void deleteNote() {
        int selectedIndex = noteList.getSelectedIndex();

        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a note to delete."
            );
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this note?",
                "Delete Note",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {
            notes.remove(selectedIndex);
            listModel.remove(selectedIndex);

            saveNotes();
            clearFields();

            JOptionPane.showMessageDialog(
                    this,
                    "Note deleted successfully!"
            );
        }
    }

    private void displaySelectedNote() {
        Note selectedNote = noteList.getSelectedValue();

        if (selectedNote != null) {
            titleField.setText(selectedNote.getTitle());
            contentArea.setText(selectedNote.getContent());
        }
    }

    private void clearFields() {
        titleField.setText("");
        contentArea.setText("");
        noteList.clearSelection();
    }

    private void saveNotes() {
        try (ObjectOutputStream output = new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {

            output.writeObject(notes);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error saving notes: " + e.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    @SuppressWarnings("unchecked")
    private ArrayList<Note> loadNotes() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input = new ObjectInputStream(
                new FileInputStream(FILE_NAME))) {

            return (ArrayList<Note>) input.readObject();

        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Could not load saved notes: " + e.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return new ArrayList<>();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GUINoteTakingApplication application =
                    new GUINoteTakingApplication();

            application.setVisible(true);
        });
    }
}
