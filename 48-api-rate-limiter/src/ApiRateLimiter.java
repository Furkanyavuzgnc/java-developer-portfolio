// 48-ApiRateLimiter.java
// Author: Furkan Yavuz Genç
// Description: An API rate limiter system that controls the
// number of requests users can make within a specific time window.

import java.util.*;

public class ApiRateLimiter {

    private final int maxRequests;

    private final long timeWindowMillis;

    private final Map<String, Queue<Long>> userRequests;

    public ApiRateLimiter(int maxRequests, long timeWindowMillis) {

        if (maxRequests <= 0 || timeWindowMillis <= 0) {
            throw new IllegalArgumentException(
                    "Limits must be greater than zero."
            );
        }

        this.maxRequests = maxRequests;

        this.timeWindowMillis = timeWindowMillis;

        this.userRequests = new HashMap<>();
    }

    // Check whether a user can send a new API request.
    public synchronized boolean allowRequest(String userId) {

        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "User ID cannot be empty."
            );
        }

        long currentTime = System.currentTimeMillis();

        Queue<Long> requests = userRequests.computeIfAbsent(
                userId,
                key -> new LinkedList<>()
        );

        // Remove requests outside the current time window.
        while (!requests.isEmpty()
                && currentTime - requests.peek() >= timeWindowMillis) {

            requests.poll();
        }

        // Check whether the request limit has been reached.
        if (requests.size() >= maxRequests) {

            return false;
        }

        // Record the new request.
        requests.offer(currentTime);

        return true;
    }

    // Get the remaining request allowance for a user.
    public synchronized int getRemainingRequests(String userId) {

        Queue<Long> requests = userRequests.get(userId);

        if (requests == null) {
            return maxRequests;
        }

        removeExpiredRequests(requests);

        return Math.max(0, maxRequests - requests.size());
    }

    // Get the time remaining until the next request is allowed.
    public synchronized long getRetryAfter(String userId) {

        Queue<Long> requests = userRequests.get(userId);

        if (requests == null || requests.isEmpty()) {
            return 0;
        }

        removeExpiredRequests(requests);

        if (requests.size() < maxRequests) {
            return 0;
        }

        long currentTime = System.currentTimeMillis();

        long oldestRequest = requests.peek();

        long remainingTime =
                timeWindowMillis - (currentTime - oldestRequest);

        return Math.max(0, remainingTime);
    }

    // Remove expired requests from a user's queue.
    private void removeExpiredRequests(Queue<Long> requests) {

        long currentTime = System.currentTimeMillis();

        while (!requests.isEmpty()
                && currentTime - requests.peek() >= timeWindowMillis) {

            requests.poll();
        }
    }

    // Remove a user's request history.
    public synchronized void removeUser(String userId) {

        userRequests.remove(userId);
    }

    // Display rate limiter statistics.
    public synchronized void displayStatistics() {

        System.out.println("\n===== RATE LIMITER STATISTICS =====");

        for (String userId : userRequests.keySet()) {

            Queue<Long> requests = userRequests.get(userId);

            removeExpiredRequests(requests);

            System.out.println("User ID: " + userId);

            System.out.println(
                    "Requests Used: " + requests.size()
            );

            System.out.println(
                    "Remaining Requests: "
                            + Math.max(0, maxRequests - requests.size())
            );

            System.out.println("-----------------------------------");
        }
    }

    // Main method.
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Maximum 5 requests within 60 seconds.
        ApiRateLimiter rateLimiter =
                new ApiRateLimiter(5, 60_000);

        int choice;

        do {

            System.out.println("\n===== API RATE LIMITER =====");

            System.out.println("1. Send API Request");

            System.out.println("2. Check Remaining Requests");

            System.out.println("3. Check Retry Time");

            System.out.println("4. Display Statistics");

            System.out.println("5. Remove User History");

            System.out.println("6. Exit");

            System.out.print("Enter your choice: ");

            while (!scanner.hasNextInt()) {

                System.out.print("Please enter a valid number: ");

                scanner.next();
            }

            choice = scanner.nextInt();

            scanner.nextLine();

            switch (choice) {

                case 1:

                    System.out.print("Enter user ID: ");

                    String userId = scanner.nextLine().trim();

                    try {

                        if (rateLimiter.allowRequest(userId)) {

                            System.out.println(
                                    "API request accepted!"
                            );

                            System.out.println(
                                    "Remaining requests: "
                                            + rateLimiter
                                            .getRemainingRequests(userId)
                            );

                        } else {

                            System.out.println(
                                    "Rate limit exceeded!"
                            );

                            System.out.println(
                                    "Please wait "
                                            + rateLimiter
                                            .getRetryAfter(userId)
                                            + " milliseconds."
                            );
                        }

                    } catch (IllegalArgumentException e) {

                        System.out.println(e.getMessage());
                    }

                    break;

                case 2:

                    System.out.print("Enter user ID: ");

                    String remainingUser = scanner.nextLine().trim();

                    if (remainingUser.isEmpty()) {

                        System.out.println("User ID cannot be empty.");

                        break;
                    }

                    System.out.println(
                            "Remaining requests: "
                                    + rateLimiter.getRemainingRequests(
                                    remainingUser
                            )
                    );

                    break;

                case 3:

                    System.out.print("Enter user ID: ");

                    String retryUser = scanner.nextLine().trim();

                    if (retryUser.isEmpty()) {

                        System.out.println("User ID cannot be empty.");

                        break;
                    }

                    long retryTime =
                            rateLimiter.getRetryAfter(retryUser);

                    if (retryTime == 0) {

                        System.out.println(
                                "You can send a request now."
                        );

                    } else {

                        System.out.println(
                                "Retry after " + retryTime
                                        + " milliseconds."
                        );
                    }

                    break;

                case 4:

                    rateLimiter.displayStatistics();

                    break;

                case 5:

                    System.out.print("Enter user ID: ");

                    String removeUser = scanner.nextLine().trim();

                    rateLimiter.removeUser(removeUser);

                    System.out.println(
                            "User request history removed."
                    );

                    break;

                case 6:

                    System.out.println(
                            "Exiting API Rate Limiter..."
                    );

                    break;

                default:

                    System.out.println(
                            "Invalid choice! Please try again."
                    );
            }

        } while (choice != 6);

        scanner.close();
    }
}