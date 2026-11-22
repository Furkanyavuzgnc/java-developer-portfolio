// 38-MultiplayerNumberGuessingGame.java
// Author: Furkan Yavuz Genç
// Description: A multiplayer number guessing game that allows
// multiple players to connect to a server and compete to guess
// a randomly generated number.

import java.io.*;
import java.net.*;
import java.util.*;

public class MultiplayerNumberGuessingGame {

    private static final int PORT = 5000;

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("\n===== MULTIPLAYER NUMBER GUESSING GAME =====");
        System.out.println("1. Start Server");
        System.out.println("2. Join Game");
        System.out.print("Enter your choice: ");

        int choice = readInt();

        switch (choice) {

            case 1:
                startServer();
                break;

            case 2:
                startClient();
                break;

            default:
                System.out.println("Invalid choice!");
        }
    }

    // Start the game server.
    public static void startServer() {

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("\n===== GAME SERVER STARTED =====");
            System.out.println("Waiting for players on port " + PORT + "...");

            GameServer gameServer = new GameServer();

            while (!gameServer.isGameOver()) {

                Socket socket = serverSocket.accept();

                gameServer.addPlayer(socket);
            }

        } catch (IOException e) {

            System.out.println("Server error: " + e.getMessage());
        }
    }

    // Connect a player to the game server.
    public static void startClient() {

        System.out.print("Enter your username: ");

        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return;
        }

        System.out.print("Enter server IP address: ");

        String serverAddress = scanner.nextLine().trim();

        try (
                Socket socket = new Socket(serverAddress, PORT);

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                PrintWriter output = new PrintWriter(
                        socket.getOutputStream(), true
                );

        ) {

            output.println(username);

            System.out.println("\nConnected to game server!");
            System.out.println("Waiting for the game to finish...\n");

            String message;

            while ((message = input.readLine()) != null) {

                if (message.equals("YOUR_TURN")) {

                    System.out.print("Enter your guess: ");

                    int guess = readInt();

                    output.println(guess);

                } else {

                    System.out.println(message);

                    if (message.equals("GAME_OVER")) {
                        break;
                    }
                }
            }

        } catch (IOException e) {

            System.out.println("Connection error: " + e.getMessage());
        }
    }

    // Safely read an integer from the console.
    public static int readInt() {

        while (!scanner.hasNextInt()) {

            System.out.print("Please enter a valid number: ");

            scanner.next();
        }

        int number = scanner.nextInt();

        scanner.nextLine();

        return number;
    }

    // Game server manages all connected players.
    static class GameServer {

        private final List<PlayerHandler> players = new ArrayList<>();

        private final Random random = new Random();

        private final int secretNumber = random.nextInt(100) + 1;

        private boolean gameOver = false;

        private int currentPlayerIndex = 0;

        // Add a new player to the game.
        public synchronized void addPlayer(Socket socket) {

            if (gameOver) {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
                return;
            }

            PlayerHandler player = new PlayerHandler(socket, this);

            players.add(player);

            Thread playerThread = new Thread(player);

            playerThread.start();

            System.out.println("A player connected.");
        }

        // Register a player after receiving their username.
        public synchronized void registerPlayer(PlayerHandler player) {

            System.out.println(
                    player.getUsername() + " joined the game."
            );

            broadcast(
                    player.getUsername() + " joined the game!"
            );

            if (players.size() == 1) {

                sendMessage(player, "The game will start when another player joins.");
            }

            if (players.size() >= 2) {

                broadcast("The game is ready!");

                notifyCurrentPlayer();
            }
        }

        // Notify the current player that it is their turn.
        private synchronized void notifyCurrentPlayer() {

            if (gameOver || players.size() < 2) {
                return;
            }

            PlayerHandler currentPlayer =
                    players.get(currentPlayerIndex % players.size());

            sendMessage(
                    currentPlayer,
                    "YOUR_TURN"
            );
        }

        // Process a player's guess.
        public synchronized void processGuess(
                PlayerHandler player,
                int guess
        ) {

            if (gameOver) {
                return;
            }

            PlayerHandler currentPlayer =
                    players.get(currentPlayerIndex % players.size());

            if (player != currentPlayer) {
                sendMessage(player, "It is not your turn.");
                return;
            }

            System.out.println(
                    player.getUsername() + " guessed: " + guess
            );

            if (guess < 1 || guess > 100) {

                sendMessage(
                        player,
                        "Please enter a number between 1 and 100."
                );

                sendMessage(player, "YOUR_TURN");

                return;
            }

            if (guess == secretNumber) {

                gameOver = true;

                broadcast(
                        player.getUsername() + " guessed the correct number!"
                );

                broadcast(
                        "The secret number was " + secretNumber + "."
                );

                broadcast("GAME_OVER");

                System.out.println(
                        "Winner: " + player.getUsername()
                );

                return;
            }

            if (guess < secretNumber) {

                sendMessage(player, "Too low! Try a higher number.");

            } else {

                sendMessage(player, "Too high! Try a lower number.");
            }

            broadcast(
                    player.getUsername() + " made a guess."
            );

            currentPlayerIndex++;

            notifyCurrentPlayer();
        }

        // Send a message to a specific player.
        private void sendMessage(
                PlayerHandler player,
                String message
        ) {

            player.sendMessage(message);
        }

        // Send a message to all connected players.
        public synchronized void broadcast(String message) {

            for (PlayerHandler player : players) {

                player.sendMessage(message);
            }
        }

        public synchronized boolean isGameOver() {

            return gameOver;
        }
    }

    // Handles communication with an individual player.
    static class PlayerHandler implements Runnable {

        private final Socket socket;

        private final GameServer gameServer;

        private BufferedReader input;

        private PrintWriter output;

        private String username = "Unknown";

        public PlayerHandler(
                Socket socket,
                GameServer gameServer
        ) {

            this.socket = socket;

            this.gameServer = gameServer;
        }

        @Override
        public void run() {

            try {

                input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                output = new PrintWriter(
                        socket.getOutputStream(), true
                );

                username = input.readLine();

                if (username == null || username.trim().isEmpty()) {
                    return;
                }

                username = username.trim();

                gameServer.registerPlayer(this);

                String message;

                while (!gameServer.isGameOver()
                        && (message = input.readLine()) != null) {

                    try {

                        int guess = Integer.parseInt(message);

                        gameServer.processGuess(this, guess);

                    } catch (NumberFormatException e) {

                        sendMessage("Please enter a valid number.");
                    }
                }

            } catch (IOException e) {

                System.out.println(
                        username + " disconnected."
                );

            } finally {

                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }

        // Send a message to this player.
        public void sendMessage(String message) {

            if (output != null) {

                output.println(message);
            }
        }

        public String getUsername() {

            return username;
        }
    }
}