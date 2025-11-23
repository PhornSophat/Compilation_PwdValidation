import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class PasswordUI extends JFrame {

    private JPasswordField passwordField;
    private JButton toggleButton;
    private JTextArea historyArea;
    private JLabel resultLabel;
    private boolean isHidden = true;

    public PasswordUI() {
        setTitle("Password Validator");
        setSize(550, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        // ---------------- HEADER ----------------
        JLabel title = new JLabel("Password Strength Checker", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setOpaque(true);
        title.setBackground(new Color(70, 130, 180));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(title, BorderLayout.NORTH);

        // ---------------- MAIN PANEL ----------------
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 5, 10, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        // Password label
        c.gridx = 0; c.gridy = 0;
        mainPanel.add(new JLabel("Enter Password:"), c);

        // Password field
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));
        c.gridx = 1; c.gridy = 0;
        mainPanel.add(passwordField, c);

        // Show/Hide button
        toggleButton = new JButton("Show");
        toggleButton.addActionListener(e -> togglePassword());
        c.gridx = 2; c.gridy = 0;
        mainPanel.add(toggleButton, c);

        // Validate button
        JButton validateBtn = new JButton("Validate");
        validateBtn.setFont(new Font("Arial", Font.BOLD, 14));
        validateBtn.setBackground(new Color(46, 139, 87));
        validateBtn.setForeground(Color.WHITE);
        validateBtn.setFocusPainted(false);
        validateBtn.addActionListener(e -> validatePassword());

        c.gridx = 1; c.gridy = 1;
        mainPanel.add(validateBtn, c);

        // Result label
        resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 16));
        c.gridx = 1; c.gridy = 2;
        mainPanel.add(resultLabel, c);

        add(mainPanel, BorderLayout.CENTER);

        // ---------------- HISTORY AREA ----------------
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Validation History"));
        add(scrollPane, BorderLayout.SOUTH);
    }

    // Toggle show/hide password
    private void togglePassword() {
        if (isHidden) {
            passwordField.setEchoChar((char)0); // show
            toggleButton.setText("Hide");
        } else {
            passwordField.setEchoChar('•'); // hide
            toggleButton.setText("Show");
        }
        isHidden = !isHidden;
    }

    // Validate password using JFlex Lexer
    private void validatePassword() {
        try {
            String pass = new String(passwordField.getPassword());

            if (pass.isEmpty()) {
                resultLabel.setForeground(Color.RED);
                resultLabel.setText("Please enter a password.");
                return;
            }

            // Redirect System.out to capture lexer output
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PrintStream ps = new PrintStream(baos);
            PrintStream old = System.out;
            System.setOut(ps);

            // Run lexer
            PasswordLexer lexer = new PasswordLexer(new StringReader(pass));
            String token;
            while ((token = lexer.yylex()) != null) {}

            // Restore normal System.out
            System.setOut(old);

            String lexerOutput = baos.toString().trim();

            // Update result label with color
            if (lexerOutput.contains("Valid password")) {
                resultLabel.setForeground(new Color(0, 128, 0));  // green
                resultLabel.setText("VALID PASSWORD");
            } else {
                resultLabel.setForeground(Color.RED);
                resultLabel.setText("INVALID PASSWORD");
            }

            // Add to history
            historyArea.append(pass + " → " + lexerOutput + "\n");

        } catch (Exception ex) {
            resultLabel.setForeground(Color.RED);
            resultLabel.setText("Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PasswordUI ui = new PasswordUI();
            ui.setVisible(true);
        });
    }
}
