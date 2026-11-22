// 49-RuleBasedChatbot.java
// Author: Furkan Yavuz Genç
// Description: A rule-based chatbot that interacts with users
// using predefined keywords, patterns, and responses.

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class RuleBasedChatbot {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<String> chatHistory = new ArrayList<>();

    static HashMap<String, String> responses = new HashMap<>();

    public static void main(String[] args) {

        initializeResponses();

        System.out.println("\n===== RULE-BASED CHATBOT =====");

        System.out.println("Chatbot: Hello! I am JavaBot.");

        System.out.println("Chatbot: You can start chatting with me.");

        System.out.println("Chatbot: Type 'help' to see available commands.");

        System.out.println("Chatbot: Type 'exit' to end the conversation.");

        String userMessage;

        do {

            System.out.print("\nYou: ");

            userMessage = scanner.nextLine().trim();

            if (userMessage.isEmpty()) {

                System.out.println(
                        "Chatbot: Please enter a message."
                );

                continue;
            }

            String botResponse = generateResponse(userMessage);

            if (!userMessage.equalsIgnoreCase("exit")) {

                chatHistory.add("You: " + userMessage);

                chatHistory.add("Chatbot: " + botResponse);
            }

            System.out.println("Chatbot: " + botResponse);

        } while (!userMessage.equalsIgnoreCase("exit"));

        System.out.println("\nThank you for chatting with JavaBot!");

        scanner.close();
    }

    // Initialize predefined chatbot responses.
    public static void initializeResponses() {

        responses.put(
                "hello",
                "Hello! How can I help you today?"
        );

        responses.put(
                "hi",
                "Hi there! Nice to meet you."
        );

        responses.put(
                "how are you",
                "I'm doing great! Thanks for asking."
        );

        responses.put(
                "your name",
                "My name is JavaBot. I am a rule-based chatbot."
        );

        responses.put(
                "who are you",
                "I am JavaBot, a chatbot developed using Java."
        );

        responses.put(
                "java",
                "Java is an object-oriented programming language."
        );

        responses.put(
                "programming",
                "Programming is the process of creating software."
        );

        responses.put(
                "help",
                "You can ask me about Java, programming, date, time, or my name."
        );

        responses.put(
                "thank you",
                "You're welcome! Happy to help."
        );

        responses.put(
                "bye",
                "Goodbye! Have a wonderful day."
        );

        responses.put(
                "good morning",
                "Good morning! I hope you have a great day."
        );

        responses.put(
                "good night",
                "Good night! See you next time."
        );
    }

    // Generate a response based on the user's message.
    public static String generateResponse(String message) {

        String normalizedMessage = message.toLowerCase().trim();

        // Handle exit command.
        if (normalizedMessage.equals("exit")) {

            return "Goodbye! It was nice talking to you.";
        }

        // Handle date-related questions.
        if (normalizedMessage.contains("date")
                || normalizedMessage.contains("today")) {

            LocalDate today = LocalDate.now();

            return "Today's date is "
                    + today.format(
                    DateTimeFormatter.ofPattern("dd-MM-yyyy")
            );
        }

        // Handle time-related questions.
        if (normalizedMessage.contains("time")) {

            LocalTime currentTime = LocalTime.now();

            return "Current time is "
                    + currentTime.format(
                    DateTimeFormatter.ofPattern("HH:mm:ss")
            );
        }

        // Handle simple mathematical questions.
        if (normalizedMessage.startsWith("calculate ")) {

            return calculateExpression(
                    normalizedMessage.substring(10).trim()
            );
        }

        // Handle greetings.
        if (normalizedMessage.matches(
                "^(hello|hi|hey|good morning|good evening)[!. ]*$")) {

            return "Hello! How can I assist you?";
        }

        // Search predefined responses.
        for (Map.Entry<String, String> entry
                : responses.entrySet()) {

            if (normalizedMessage.contains(entry.getKey())) {

                return entry.getValue();
            }
        }

        // Handle questions about the chatbot.
        if (normalizedMessage.contains("how do you work")) {

            return "I use predefined rules and keywords "
                    + "to understand your messages.";
        }

        // Default response when no rule matches.
        return "I'm not sure I understand. "
                + "Could you ask something else?";
    }

    // Calculate a simple mathematical expression.
    public static String calculateExpression(String expression) {

        try {

            String[] operators = {"+", "-", "*", "/"};

            for (String operator : operators) {

                int position = expression.indexOf(operator);

                if (position > 0) {

                    double firstNumber = Double.parseDouble(
                            expression.substring(0, position).trim()
                    );

                    double secondNumber = Double.parseDouble(
                            expression.substring(position + 1).trim()
                    );

                    double result;

                    switch (operator) {

                        case "+":
                            result = firstNumber + secondNumber;
                            break;

                        case "-":
                            result = firstNumber - secondNumber;
                            break;

                        case "*":
                            result = firstNumber * secondNumber;
                            break;

                        case "/":

                            if (secondNumber == 0) {

                                return "Division by zero is not allowed.";
                            }

                            result = firstNumber / secondNumber;
                            break;

                        default:
                            return "Unsupported mathematical operation.";
                    }

                    return "The result is: " + result;
                }
            }

            return "Invalid expression. Example: calculate 10 + 5";

        } catch (NumberFormatException e) {

            return "Please enter a valid mathematical expression.";
        }
    }

    // Display conversation history.
    public static void displayChatHistory() {

        System.out.println("\n===== CHAT HISTORY =====");

        if (chatHistory.isEmpty()) {

            System.out.println("No conversation history found.");

            return;
        }

        for (String message : chatHistory) {

            System.out.println(message);
        }
    }

    // Clear conversation history.
    public static void clearChatHistory() {

        chatHistory.clear();

        System.out.println("Chat history cleared.");
    }
}

