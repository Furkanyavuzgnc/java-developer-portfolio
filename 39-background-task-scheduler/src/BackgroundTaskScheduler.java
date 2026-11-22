// 39-BackgroundTaskScheduler.java
// Author: Furkan Yavuz Genç
// Description: A background task scheduler that allows users to
// schedule, execute, repeat, list, and cancel background tasks.

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.*;

public class BackgroundTaskScheduler {

    static Scanner scanner = new Scanner(System.in);

    static ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(3);

    static List<ScheduledTask> tasks = new ArrayList<>();

    static int nextTaskId = 1;

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== BACKGROUND TASK SCHEDULER =====");
            System.out.println("1. Schedule One-Time Task");
            System.out.println("2. Schedule Repeating Task");
            System.out.println("3. View All Tasks");
            System.out.println("4. Cancel Task");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    scheduleOneTimeTask();
                    break;

                case 2:
                    scheduleRepeatingTask();
                    break;

                case 3:
                    viewTasks();
                    break;

                case 4:
                    cancelTask();
                    break;

                case 5:
                    shutdownScheduler();
                    System.out.println("Exiting Background Task Scheduler...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 5);

        scanner.close();
    }

    // Schedule a task that runs only once.
    public static void scheduleOneTimeTask() {

        System.out.println("\n===== SCHEDULE ONE-TIME TASK =====");

        System.out.print("Enter task description: ");
        String description = scanner.nextLine().trim();

        System.out.print("Enter delay in seconds: ");
        int delay = readInt();

        if (description.isEmpty() || delay < 0) {
            System.out.println("Invalid task information.");
            return;
        }

        int taskId = nextTaskId++;

        ScheduledTask task = new ScheduledTask(
                taskId,
                description,
                false
        );

        ScheduledFuture<?> future = scheduler.schedule(
                () -> executeTask(task),
                delay,
                TimeUnit.SECONDS
        );

        task.setFuture(future);

        tasks.add(task);

        System.out.println("Task scheduled successfully!");
        System.out.println("Task ID: " + taskId);
        System.out.println("Execution delay: " + delay + " seconds");
    }

    // Schedule a task that repeats at fixed intervals.
    public static void scheduleRepeatingTask() {

        System.out.println("\n===== SCHEDULE REPEATING TASK =====");

        System.out.print("Enter task description: ");
        String description = scanner.nextLine().trim();

        System.out.print("Enter initial delay in seconds: ");
        int delay = readInt();

        System.out.print("Enter repeat interval in seconds: ");
        int interval = readInt();

        if (description.isEmpty() || delay < 0 || interval <= 0) {
            System.out.println("Invalid task information.");
            return;
        }

        int taskId = nextTaskId++;

        ScheduledTask task = new ScheduledTask(
                taskId,
                description,
                true
        );

        ScheduledFuture<?> future =
                scheduler.scheduleAtFixedRate(
                        () -> executeTask(task),
                        delay,
                        interval,
                        TimeUnit.SECONDS
                );

        task.setFuture(future);

        tasks.add(task);

        System.out.println("Repeating task scheduled successfully!");
        System.out.println("Task ID: " + taskId);
        System.out.println("Repeat interval: " + interval + " seconds");
    }

    // Execute a scheduled background task.
    public static void executeTask(ScheduledTask task) {

        if (task.isCancelled()) {
            return;
        }

        task.setRunning(true);

        System.out.println(
                "\n[BACKGROUND TASK] Task #" + task.getId()
                        + " started: " + task.getDescription()
        );

        try {

            // Simulate a background operation.
            Thread.sleep(2000);

            System.out.println(
                    "[BACKGROUND TASK] Task #" + task.getId()
                            + " completed successfully!"
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                    "[BACKGROUND TASK] Task #" + task.getId()
                            + " was interrupted."
            );

        } finally {

            task.setRunning(false);

            if (!task.isRepeating()) {
                task.setCompleted(true);
            }

            task.incrementExecutionCount();
        }
    }

    // Display all scheduled tasks.
    public static void viewTasks() {

        System.out.println("\n===== SCHEDULED TASKS =====");

        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        for (ScheduledTask task : tasks) {

            System.out.println("-----------------------------------");

            System.out.println("Task ID: " + task.getId());

            System.out.println(
                    "Description: " + task.getDescription()
            );

            System.out.println(
                    "Type: " + (task.isRepeating()
                            ? "Repeating"
                            : "One-Time")
            );

            System.out.println(
                    "Status: " + task.getStatus()
            );

            System.out.println(
                    "Execution Count: " + task.getExecutionCount()
            );
        }

        System.out.println("-----------------------------------");
    }

    // Cancel a scheduled task using its ID.
    public static void cancelTask() {

        System.out.println("\n===== CANCEL TASK =====");

        System.out.print("Enter task ID: ");

        int id = readInt();

        ScheduledTask task = findTask(id);

        if (task == null) {
            System.out.println("Task not found.");
            return;
        }

        if (task.isCompleted() || task.isCancelled()) {
            System.out.println("Task cannot be cancelled.");
            return;
        }

        if (task.getFuture().cancel(true)) {

            task.setCancelled(true);

            System.out.println("Task cancelled successfully!");

        } else {

            System.out.println("Task could not be cancelled.");
        }
    }

    // Find a task by its ID.
    public static ScheduledTask findTask(int id) {

        for (ScheduledTask task : tasks) {

            if (task.getId() == id) {
                return task;
            }
        }

        return null;
    }

    // Safely read an integer from the user.
    public static int readInt() {

        while (!scanner.hasNextInt()) {

            System.out.print("Please enter a valid number: ");

            scanner.next();
        }

        int number = scanner.nextInt();

        scanner.nextLine();

        return number;
    }

    // Stop the scheduler and terminate background tasks.
    public static void shutdownScheduler() {

        scheduler.shutdown();

        try {

            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {

                scheduler.shutdownNow();

                System.out.println(
                        "Remaining background tasks were stopped."
                );
            }

        } catch (InterruptedException e) {

            scheduler.shutdownNow();

            Thread.currentThread().interrupt();
        }
    }

    // Represents a scheduled background task.
    static class ScheduledTask {

        private int id;

        private String description;

        private boolean repeating;

        private boolean running;

        private boolean completed;

        private boolean cancelled;

        private int executionCount;

        private ScheduledFuture<?> future;

        public ScheduledTask(
                int id,
                String description,
                boolean repeating
        ) {

            this.id = id;
            this.description = description;
            this.repeating = repeating;
            this.running = false;
            this.completed = false;
            this.cancelled = false;
            this.executionCount = 0;
        }

        public int getId() {
            return id;
        }

        public String getDescription() {
            return description;
        }

        public boolean isRepeating() {
            return repeating;
        }

        public boolean isRunning() {
            return running;
        }

        public boolean isCompleted() {
            return completed;
        }

        public boolean isCancelled() {
            return cancelled;
        }

        public int getExecutionCount() {
            return executionCount;
        }

        public ScheduledFuture<?> getFuture() {
            return future;
        }

        public void setFuture(ScheduledFuture<?> future) {
            this.future = future;
        }

        public synchronized void setRunning(boolean running) {
            this.running = running;
        }

        public synchronized void setCompleted(boolean completed) {
            this.completed = completed;
        }

        public synchronized void setCancelled(boolean cancelled) {
            this.cancelled = cancelled;
        }

        public synchronized void incrementExecutionCount() {
            executionCount++;
        }

        public String getStatus() {

            if (cancelled) {
                return "Cancelled";
            }

            if (completed) {
                return "Completed";
            }

            if (running) {
                return "Running";
            }

            return "Scheduled";
        }
    }
}