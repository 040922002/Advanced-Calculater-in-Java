import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;

public class MobileStyleCalculator extends JFrame implements ActionListener {

    private JTextField display;
    private JTextArea historyArea;
    private String currentInput = "";
    private double firstNumber = 0, secondNumber = 0, result = 0;
    private String operator = "";
    private boolean isOperatorClicked = false;
    private final LinkedList<String> history = new LinkedList<>();

    public MobileStyleCalculator() {
        // Frame setup
        setTitle("Mobile Calculator");
        setSize(500, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Display
        display = new JTextField("0");
        display.setFont(new Font("Arial", Font.BOLD, 36));
        display.setEditable(false);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(display, BorderLayout.NORTH);

        // History area
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setPreferredSize(new Dimension(160, 0));
        add(scrollPane, BorderLayout.EAST);

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 8, 8));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buttonPanel, BorderLayout.CENTER);

        String[] buttons = {
            "C", "√", "x²", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "+/-", "0", ".", "="
        };

        for (String label : buttons) {
            JButton button = new JButton(label);
            button.setFont(new Font("Arial", Font.BOLD, 20));
            button.addActionListener(this);
            styleButton(button, label);
            buttonPanel.add(button);
        }

        setVisible(true);
    }

    private void styleButton(JButton button, String label) {
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setForeground(Color.WHITE);

        switch (label) {
            case "+": case "-": case "*": case "/": case "=":
                button.setBackground(new Color(255, 149, 0)); // Orange
                break;
            case "C":
                button.setBackground(new Color(255, 69, 58)); // Red
                break;
            case "√": case "x²":
                button.setBackground(new Color(90, 90, 90));  // Medium gray
                break;
            default:
                button.setBackground(new Color(60, 60, 60));  // Dark gray
                break;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String input = e.getActionCommand();

        try {
            switch (input) {
                case "C":
                    currentInput = "";
                    operator = "";
                    firstNumber = secondNumber = result = 0;
                    display.setText("0");
                    break;

                case "+": case "-": case "*": case "/":
                    if (!currentInput.isEmpty()) {
                        firstNumber = Double.parseDouble(currentInput);
                        operator = input;
                        isOperatorClicked = true;
                    }
                    break;

                case "=":
                    if (!operator.isEmpty() && !currentInput.isEmpty()) {
                        secondNumber = Double.parseDouble(currentInput);
                        switch (operator) {
                            case "+": result = firstNumber + secondNumber; break;
                            case "-": result = firstNumber - secondNumber; break;
                            case "*": result = firstNumber * secondNumber; break;
                            case "/":
                                if (secondNumber == 0) {
                                    display.setText("Divide by 0");
                                    return;
                                }
                                result = firstNumber / secondNumber;
                                break;
                        }
                        String resultStr = removeTrailingZero(result);
                        display.setText(resultStr);
                        addToHistory(firstNumber + " " + operator + " " + secondNumber + " = " + resultStr);
                        currentInput = resultStr;
                        operator = "";
                        isOperatorClicked = true;
                    }
                    break;

                case ".":
                    if (!currentInput.contains(".")) {
                        currentInput += ".";
                        display.setText(currentInput);
                    }
                    break;

                case "+/-":
                    if (!currentInput.isEmpty()) {
                        double value = Double.parseDouble(currentInput);
                        currentInput = removeTrailingZero(-value);
                        display.setText(currentInput);
                    }
                    break;

                case "√":
                    if (!currentInput.isEmpty()) {
                        double value = Double.parseDouble(currentInput);
                        if (value < 0) {
                            display.setText("Invalid");
                            return;
                        }
                        result = Math.sqrt(value);
                        currentInput = removeTrailingZero(result);
                        display.setText(currentInput);
                        addToHistory("√" + value + " = " + currentInput);
                    }
                    break;

                case "x²":
                    if (!currentInput.isEmpty()) {
                        double value = Double.parseDouble(currentInput);
                        result = value * value;
                        currentInput = removeTrailingZero(result);
                        display.setText(currentInput);
                        addToHistory(value + "² = " + currentInput);
                    }
                    break;

                default:  // Numbers
                    if (isOperatorClicked) {
                        currentInput = input;
                        isOperatorClicked = false;
                    } else {
                        currentInput += input;
                    }
                    display.setText(currentInput);
                    break;
            }
        } catch (NumberFormatException ex) {
            display.setText("Error");
        }
    }

    private void addToHistory(String entry) {
        if (history.size() > 20) history.removeFirst();
        history.add(entry);
        StringBuilder sb = new StringBuilder();
        for (String item : history) sb.append(item).append("\n");
        historyArea.setText(sb.toString());
    }

    private String removeTrailingZero(double num) {
        if (num == (long) num)
            return String.format("%d", (long) num);
        else
            return String.format("%.10f", num).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MobileStyleCalculator());
    }
}
 