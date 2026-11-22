
// 31-SwingCalculator.java
// Author: Furkan Yavuz Genç
// Description: A graphical calculator application built with Java Swing
// that performs basic arithmetic operations using buttons and event handling.

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SwingCalculator extends JFrame implements ActionListener {

    private JTextField display;

    private double firstNumber = 0;
    private double secondNumber = 0;

    private String operator = "";

    private boolean startNewNumber = true;

    public SwingCalculator() {

        setTitle("Swing Calculator");
        setSize(350, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Create the main panel.
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15
        ));

        // Create the calculator display.
        display = new JTextField("0");

        display.setFont(new Font("Arial", Font.BOLD, 30));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);

        mainPanel.add(display, BorderLayout.NORTH);

        // Create the calculator button panel.
        JPanel buttonPanel = new JPanel();

        buttonPanel.setLayout(new GridLayout(5, 4, 8, 8));

        String[] buttons = {
                "C", "CE", "DEL", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "0", ".", "=", "%"
        };

        // Create buttons and register event listeners.
        for (String text : buttons) {

            JButton button = new JButton(text);

            button.setFont(new Font("Arial", Font.BOLD, 20));

            button.setFocusPainted(false);

            button.addActionListener(this);

            buttonPanel.add(button);
        }

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        add(mainPanel);

        setVisible(true);
    }

    // Handle button click events.
    @Override
    public void actionPerformed(ActionEvent e) {

        String command = e.getActionCommand();

        // Handle numeric buttons.
        if (command.matches("[0-9]")) {

            appendNumber(command);

        } else {

            switch (command) {

                case ".":
                    appendDecimal();
                    break;

                case "+":
                case "-":
                case "*":
                case "/":
                case "%":
                    setOperator(command);
                    break;

                case "=":
                    calculateResult();
                    break;

                case "C":
                    clearAll();
                    break;

                case "CE":
                    clearEntry();
                    break;

                case "DEL":
                    deleteLastDigit();
                    break;
            }
        }
    }

    // Append a number to the display.
    private void appendNumber(String number) {

        if (startNewNumber || display.getText().equals("Error")) {

            display.setText(number);

            startNewNumber = false;

        } else if (display.getText().equals("0")) {

            display.setText(number);

        } else {

            display.setText(display.getText() + number);
        }
    }

    // Add a decimal point to the current number.
    private void appendDecimal() {

        if (startNewNumber || display.getText().equals("Error")) {

            display.setText("0.");

            startNewNumber = false;

        } else if (!display.getText().contains(".")) {

            display.setText(display.getText() + ".");
        }
    }

    // Store the first number and selected operator.
    private void setOperator(String selectedOperator) {

        if (display.getText().equals("Error")) {
            return;
        }

        try {

            if (!operator.isEmpty() && !startNewNumber) {

                calculateResult();

                if (display.getText().equals("Error")) {
                    return;
                }

            } else {

                firstNumber = Double.parseDouble(display.getText());
            }

            operator = selectedOperator;

            startNewNumber = true;

        } catch (NumberFormatException ex) {

            display.setText("Error");

            clearCalculation();
        }
    }

    // Perform the selected arithmetic operation.
    private void calculateResult() {

        if (operator.isEmpty() || startNewNumber) {
            return;
        }

        try {

            secondNumber = Double.parseDouble(display.getText());

            double result = 0;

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

                        display.setText("Error");

                        clearCalculation();

                        return;
                    }

                    result = firstNumber / secondNumber;
                    break;

                case "%":

                    if (secondNumber == 0) {

                        display.setText("Error");

                        clearCalculation();

                        return;
                    }

                    result = firstNumber % secondNumber;
                    break;
            }

            if (!Double.isFinite(result)) {

                display.setText("Error");

                clearCalculation();

                return;
            }

            display.setText(formatResult(result));

            firstNumber = result;

            operator = "";

            startNewNumber = true;

        } catch (NumberFormatException ex) {

            display.setText("Error");

            clearCalculation();
        }
    }

    // Format the calculation result.
    private String formatResult(double result) {

        if (result == Math.floor(result)
                && Math.abs(result) < 1.0E15) {

            return String.valueOf((long) result);
        }

        return String.valueOf(result);
    }

    // Clear the entire calculator.
    private void clearAll() {

        display.setText("0");

        clearCalculation();
    }

    // Clear the current displayed number.
    private void clearEntry() {

        display.setText("0");

        startNewNumber = true;
    }

    // Delete the last digit.
    private void deleteLastDigit() {

        if (display.getText().equals("Error")) {

            clearAll();

            return;
        }

        if (startNewNumber) {
            return;
        }

        String currentText = display.getText();

        if (currentText.length() > 1) {

            currentText = currentText.substring(
                    0, currentText.length() - 1
            );

            if (currentText.equals("-") || currentText.isEmpty()) {
                currentText = "0";
            }

        } else {

            currentText = "0";
        }

        display.setText(currentText);
    }

    // Reset calculation variables.
    private void clearCalculation() {

        firstNumber = 0;

        secondNumber = 0;

        operator = "";

        startNewNumber = true;
    }

    // Application entry point.
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new SwingCalculator();

        });
    }
}
