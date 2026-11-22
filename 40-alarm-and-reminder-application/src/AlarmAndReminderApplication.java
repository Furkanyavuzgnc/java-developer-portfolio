// 40-AlarmAndReminderApplication.java
// Author: Furkan Yavuz Genç
// Description: An alarm and reminder application that allows users
// to create, view, and delete alarms and reminders.

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.concurrent.*;

public class AlarmAndReminderApplication {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<Reminder> reminders = new ArrayList<>();

    static ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    static int nextId = 1;

    static volatile boolean running = true;

    public static void main(String[] args) {

        startAlarmChecker();

        int choice;

        do {
            System.out.println("\n===== ALARM AND REMINDER APPLICATION =====");
            System.out.println("1. Add Alarm");
            System.out.println("2. Add Reminder");
            System.out.println("3. View All Alarms and Reminders");
            System.out.println("4. Delete Alarm or Reminder");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    addAlarm();
                    break;

                case 2:
                    addReminder();
                    break;

                case 3:
                    viewReminders();
                    break;

                case 4:
                    deleteReminder();
                    break;

                case 5:
                    running = false;
                    scheduler.shutdownNow();
                    System.out.println("Application closed.");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 5);

        scanner.close();
    }

    // Add a new alarm.
    public static void addAlarm() {

        System.out.println("\n===== ADD ALARM =====");

        System.out.print("Enter alarm title: ");

        String title = scanner.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("Alarm title cannot be empty.");
            return;
        }

        LocalDateTime alarmTime = readDateTime();

        if (alarmTime == null) {
            return;
        }

        if (!alarmTime.isAfter(LocalDateTime.now())) {
            System.out.println("Alarm time must be in the future.");
            return;
        }

        Reminder reminder = new Reminder(
                nextId++,
                title,
                alarmTime,
                true
        );

        reminders.add(reminder);

        System.out.println("Alarm created successfully!");
        System.out.println("Alarm ID: " + reminder.getId());
        System.out.println("Alarm time: " + alarmTime.format(FORMATTER));
    }

    // Add a regular reminder.
    public static void addReminder() {

        System.out.println("\n===== ADD REMINDER =====");

        System.out.print("Enter reminder title: ");

        String title = scanner.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("Reminder title cannot be empty.");
            return;
        }

        LocalDateTime reminderTime = readDateTime();

        if (reminderTime == null) {
            return;
        }

        if (!reminderTime.isAfter(LocalDateTime.now())) {
            System.out.println("Reminder time must be in the future.");
            return;
        }

        Reminder reminder = new Reminder(
                nextId++,
                title,
                reminderTime,
                false
        );

        reminders.add(reminder);

        System.out.println("Reminder created successfully!");
        System.out.println("Reminder ID: " + reminder.getId());
    }

    // Read a date and time from the user.
    public static LocalDateTime readDateTime() {

        System.out.println("Date format: yyyy-MM-dd HH:mm");

        System.out.print("Enter date and time: ");

        String input = scanner.nextLine().trim();

        try {

            return LocalDateTime.parse(input, FORMATTER);

        } catch (DateTimeParseException e) {

            System.out.println("Invalid date format.");

            return null;
        }
    }

    // Display all alarms and reminders.
    public static void viewReminders() {

        System.out.println("\n===== ALARMS AND REMINDERS =====");

        if (reminders.isEmpty()) {
            System.out.println("No alarms or reminders found.");
            return;
        }

        synchronized (reminders) {

            for (Reminder reminder : reminders) {

                System.out.println("--------------------------------");

                System.out.println("ID: " + reminder.getId());

                System.out.println("Title: " + reminder.getTitle());

                System.out.println(
                        "Type: " + (reminder.isAlarm()
                                ? "Alarm"
                                : "Reminder")
                );

                System.out.println(
                        "Date: " + reminder.getDateTime().format(FORMATTER)
                );

                System.out.println(
                        "Status: " + reminder.getStatus()
                );
            }
        }

        System.out.println("--------------------------------");
    }

    // Delete an alarm or reminder.
    public static void deleteReminder() {

        System.out.println("\n===== DELETE ALARM OR REMINDER =====");

        System.out.print("Enter ID: ");

        int id = readInt();

        synchronized (reminders) {

            boolean removed = reminders.removeIf(
                    reminder -> reminder.getId() == id
                            && !reminder.isTriggered()
            );

            if (removed) {
                System.out.println("Alarm or reminder deleted successfully!");
            } else {
                System.out.println("Active alarm or reminder not found.");
            }
        }
    }

    // Check scheduled alarms and reminders every second.
    public static void startAlarmChecker() {

        scheduler.scheduleAtFixedRate(() -> {

            if (!running) {
                return;
            }

            synchronized (reminders) {

                LocalDateTime now = LocalDateTime.now();

                for (Reminder reminder : reminders) {

                    if (!reminder.isTriggered()
                            && !reminder.getDateTime().isAfter(now)) {

                        triggerReminder(reminder);
                    }
                }
            }

        }, 0, 1, TimeUnit.SECONDS);
    }

    // Trigger an alarm or reminder.
    public static void triggerReminder(Reminder reminder) {

        reminder.setTriggered(true);

        System.out.println("\n\n================================");

        if (reminder.isAlarm()) {

            System.out.println("!!! ALARM !!!");

        } else {

            System.out.println("!!! REMINDER !!!");
        }

        System.out.println("Title: " + reminder.getTitle());

        System.out.println(
                "Scheduled time: "
                        + reminder.getDateTime().format(FORMATTER)
        );

        System.out.println("================================\n");

    }

    // Safely read an integer.
    public static int readInt() {

        while (!scanner.hasNextInt()) {

            System.out.print("Please enter a valid number: ");

            scanner.next();
        }

        int number = scanner.nextInt();

        scanner.nextLine();

        return number;
    }

    // Represents an alarm or reminder.
    static class Reminder {

        private int id;

        private String title;

        private LocalDateTime dateTime;

        private boolean alarm;

        private boolean triggered;

        public Reminder(
                int id,
                String title,
                LocalDateTime dateTime,
                boolean alarm
        ) {

            this.id = id;
            this.title = title;
            this.dateTime = dateTime;
            this.alarm = alarm;
            this.triggered = false;
        }

        public int getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public LocalDateTime getDateTime() {
            return dateTime;
        }

        public boolean isAlarm() {
            return alarm;
        }

        public boolean isTriggered() {
            return triggered;
        }

        public void setTriggered(boolean triggered) {
            this.triggered = triggered;
        }

        public String getStatus() {

            return triggered ? "Triggered" : "Pending";
        }
    }
}