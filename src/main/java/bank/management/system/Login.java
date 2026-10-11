package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public class Login extends JFrame implements ActionListener {

    private static final String LOGO_PATH = "/icons/logo.jpg";
    private static final String CARD_REGEX = "\\d{16}";
    private static final String PIN_REGEX = "\\d{4}";

    private final JButton loginButton;
    private final JButton clearButton;
    private final JButton signupButton;
    private final JTextField cardTextField;
    private final JPasswordField pinTextField;

    public Login() {
        setTitle("AUTOMATED TELLER MACHINE");
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        // Logo (null-safe: UI still loads if the image is missing)
        URL logoUrl = Login.class.getResource(LOGO_PATH);
        if (logoUrl != null) {
            Image scaled = new ImageIcon(logoUrl).getImage()
                    .getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(scaled));
            logoLabel.setBounds(70, 10, 100, 100);
            add(logoLabel);
        } else {
            System.err.println("Logo not found on classpath: " + LOGO_PATH);
        }

        // Heading
        JLabel heading = new JLabel("Welcome to ATM");
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 38));
        heading.setBounds(200, 40, 400, 40);
        add(heading);

        // Card number
        JLabel cardLabel = new JLabel("Card No:");
        cardLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        cardLabel.setBounds(120, 150, 170, 30);
        add(cardLabel);

        cardTextField = new JTextField();
        cardTextField.setBounds(300, 150, 230, 30);
        cardTextField.setFont(new Font("Arial", Font.BOLD, 14));
        add(cardTextField);

        // PIN
        JLabel pinLabel = new JLabel("PIN:");
        pinLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        pinLabel.setBounds(120, 220, 170, 30);
        add(pinLabel);

        pinTextField = new JPasswordField();
        pinTextField.setBounds(300, 220, 230, 30);
        pinTextField.setFont(new Font("Arial", Font.BOLD, 14));
        add(pinTextField);

        // Buttons
        loginButton = createButton("SIGN IN", 300, 300, 100, 30);
        clearButton = createButton("CLEAR", 430, 300, 100, 30);
        signupButton = createButton("SIGN UP", 300, 350, 230, 30);

        // Frame setup (setVisible always last)
        setSize(800, 480);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createButton(String text, int x, int y, int width, int height) {
        JButton button = new JButton(text);
        button.setBounds(x, y, width, height);
        button.setBackground(Color.BLACK);
        button.setForeground(Color.WHITE);
        button.addActionListener(this);
        add(button);
        return button;
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        Object source = ae.getSource();

        if (source == clearButton) {
            clearFields();
        } else if (source == loginButton) {
            handleLogin();
        } else if (source == signupButton) {
            dispose();
            new SignupOne();
        }
    }

    private void clearFields() {
        cardTextField.setText("");
        pinTextField.setText("");
    }

    private void handleLogin() {
        String cardNumber = cardTextField.getText().trim();
        char[] pin = pinTextField.getPassword();

        try {
            if (!cardNumber.matches(CARD_REGEX)) {
                showError("Card number must be exactly 16 digits.");
                return;
            }
            if (!new String(pin).matches(PIN_REGEX)) {
                showError("PIN must be exactly 4 digits.");
                return;
            }

            String pinValue = new String(pin);
            long formNo;
            String sql = "SELECT form_no FROM login WHERE card_number = ? AND pin = ?";
            try (Connection con = Conn.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, cardNumber);
                ps.setString(2, pinValue);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        showError("Invalid card number or PIN.");
                        return;
                    }
                    formNo = rs.getLong("form_no");
                }
            }

            dispose();
            new Transactions(formNo);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not verify your login. Check the database connection and try again.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(pin, '0'); // wipe PIN from memory
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}