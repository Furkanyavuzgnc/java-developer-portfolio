
// 18-QuizExaminationSystem.java
// Author: Furkan Yavuz Genç
// Description: A simple quiz examination system that allows users to take quizzes, answer multiple-choice questions, view their scores, and review correct answers.

import java.util.ArrayList;
import java.util.Scanner;

public class QuizExaminationSystem {

    // Store all quiz questions in an ArrayList.
    static ArrayList<Question> questions = new ArrayList<>();

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        // Load sample questions into the quiz system.
        initializeQuestions();

        int choice;

        do {
            System.out.println("\n===== QUIZ EXAMINATION SYSTEM =====");
            System.out.println("1. Start Quiz");
            System.out.println("2. View All Questions");
            System.out.println("3. Add New Question");
            System.out.println("4. View Last Quiz Result");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    startQuiz();
                    break;

                case 2:
                    viewQuestions();
                    break;

                case 3:
                    addQuestion();
                    break;

                case 4:
                    viewLastResult();
                    break;

                case 5:
                    System.out.println("Exiting Quiz Examination System...");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 5);

        scanner.close();
    }

    // Initialize the quiz with sample questions.
    public static void initializeQuestions() {

        questions.add(new Question(
                "Which programming language is used for Android development?",
                "Python", "Java", "HTML", "CSS", "B"
        ));

        questions.add(new Question(
                "Which keyword is used to create a class in Java?",
                "class", "method", "object", "new", "A"
        ));

        questions.add(new Question(
                "Which data type is used to store true or false values?",
                "int", "double", "boolean", "String", "C"
        ));

        questions.add(new Question(
                "Which method is the entry point of a Java application?",
                "start()", "main()", "run()", "execute()", "B"
        ));

        questions.add(new Question(
                "Which collection allows dynamic resizing in Java?",
                "Array", "ArrayList", "String", "Scanner", "B"
        ));
    }

    // Start the quiz and calculate the final score.
    public static void startQuiz() {

        if (questions.isEmpty()) {
            System.out.println("No questions available.");
            return;
        }

        int score = 0;
        int questionNumber = 1;

        System.out.println("\n===== QUIZ STARTED =====");

        for (Question question : questions) {

            System.out.println("\nQuestion " + questionNumber + ":");
            System.out.println(question.getQuestion());

            System.out.println("A. " + question.getOptionA());
            System.out.println("B. " + question.getOptionB());
            System.out.println("C. " + question.getOptionC());
            System.out.println("D. " + question.getOptionD());

            System.out.print("Enter your answer (A/B/C/D): ");
            String answer = scanner.nextLine().trim().toUpperCase();

            if (answer.equals(question.getCorrectAnswer())) {
                System.out.println("Correct answer!");
                score++;
            } else {
                System.out.println("Wrong answer!");
            }

            questionNumber++;
        }

        // Calculate the final quiz percentage.
        double percentage = (double) score / questions.size() * 100;

        System.out.println("\n===== QUIZ RESULT =====");
        System.out.println("Total Questions: " + questions.size());
        System.out.println("Correct Answers: " + score);
        System.out.println("Wrong Answers: " + (questions.size() - score));
        System.out.printf("Your Score: %.2f%%%n", percentage);

        if (percentage >= 50) {
            System.out.println("Congratulations! You passed the quiz.");
        } else {
            System.out.println("Unfortunately, you failed the quiz.");
        }

        // Save the latest quiz result.
        lastResult = new QuizResult(questions.size(), score, percentage);
    }

    // Display all available quiz questions.
    public static void viewQuestions() {

        if (questions.isEmpty()) {
            System.out.println("No questions available.");
            return;
        }

        System.out.println("\n===== ALL QUIZ QUESTIONS =====");

        for (int i = 0; i < questions.size(); i++) {

            Question question = questions.get(i);

            System.out.println("\nQuestion " + (i + 1) + ": " + question.getQuestion());
            System.out.println("A. " + question.getOptionA());
            System.out.println("B. " + question.getOptionB());
            System.out.println("C. " + question.getOptionC());
            System.out.println("D. " + question.getOptionD());
        }
    }

    // Add a new multiple-choice question to the quiz.
    public static void addQuestion() {

        System.out.print("Enter question: ");
        String questionText = scanner.nextLine();

        System.out.print("Enter option A: ");
        String optionA = scanner.nextLine();

        System.out.print("Enter option B: ");
        String optionB = scanner.nextLine();

        System.out.print("Enter option C: ");
        String optionC = scanner.nextLine();

        System.out.print("Enter option D: ");
        String optionD = scanner.nextLine();

        System.out.print("Enter correct answer (A/B/C/D): ");
        String correctAnswer = scanner.nextLine().trim().toUpperCase();

        if (!correctAnswer.matches("[ABCD]")) {
            System.out.println("Invalid correct answer!");
            return;
        }

        Question newQuestion = new Question(
                questionText,
                optionA,
                optionB,
                optionC,
                optionD,
                correctAnswer
        );

        questions.add(newQuestion);

        System.out.println("Question added successfully!");
    }

    // Display the result of the most recent quiz.
    public static void viewLastResult() {

        if (lastResult == null) {
            System.out.println("No quiz results available yet.");
            return;
        }

        System.out.println("\n===== LAST QUIZ RESULT =====");
        System.out.println("Total Questions: " + lastResult.getTotalQuestions());
        System.out.println("Correct Answers: " + lastResult.getCorrectAnswers());
        System.out.println("Wrong Answers: " +
                (lastResult.getTotalQuestions() - lastResult.getCorrectAnswers()));

        System.out.printf("Final Score: %.2f%%%n", lastResult.getPercentage());
    }

    // Store the latest quiz result.
    static QuizResult lastResult = null;

    // Question class represents a single quiz question.
    static class Question {

        private String question;
        private String optionA;
        private String optionB;
        private String optionC;
        private String optionD;
        private String correctAnswer;

        public Question(String question, String optionA, String optionB,
                        String optionC, String optionD, String correctAnswer) {

            this.question = question;
            this.optionA = optionA;
            this.optionB = optionB;
            this.optionC = optionC;
            this.optionD = optionD;
            this.correctAnswer = correctAnswer;
        }

        public String getQuestion() {
            return question;
        }

        public String getOptionA() {
            return optionA;
        }

        public String getOptionB() {
            return optionB;
        }

        public String getOptionC() {
            return optionC;
        }

        public String getOptionD() {
            return optionD;
        }

        public String getCorrectAnswer() {
            return correctAnswer;
        }
    }

    // QuizResult class represents the result of a completed quiz.
    static class QuizResult {

        private int totalQuestions;
        private int correctAnswers;
        private double percentage;

        public QuizResult(int totalQuestions, int correctAnswers, double percentage) {
            this.totalQuestions = totalQuestions;
            this.correctAnswers = correctAnswers;
            this.percentage = percentage;
        }

        public int getTotalQuestions() {
            return totalQuestions;
        }

        public int getCorrectAnswers() {
            return correctAnswers;
        }

        public double getPercentage() {
            return percentage;
        }
    }
}
