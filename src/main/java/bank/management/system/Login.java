package bank.management.system;

import javax.swing.*;
import java.awt.Font;

public class Login extends JFrame {

    private final JTextField cardField = new JTextField();
    private final JPasswordField pinField = new JPasswordField();

    public Login() {
        setTitle("AUTOMATED TELLER MACHINE");
        setSize(800, 480);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Welcome to ATM");
        title.setFont(new Font("Osward", Font.BOLD, 34));
        title.setBounds(230, 40, 400, 40);
        add(title);

        JLabel cardLabel = new JLabel("Card No:");
        cardLabel.setFont(new Font("Raleway", Font.BOLD, 24));
        cardLabel.setBounds(120, 150, 150, 30);
        add(cardLabel);
        cardField.setBounds(300, 150, 250, 30);
        add(cardField);

        JLabel pinLabel = new JLabel("PIN:");
        pinLabel.setFont(new Font("Raleway", Font.BOLD, 24));
        pinLabel.setBounds(120, 220, 150, 30);
        add(pinLabel);
        pinField.setBounds(300, 220, 250, 30);
        add(pinField);

        JButton login = new JButton("SIGN IN");
        login.setBounds(300, 300, 100, 30);
        add(login);

        JButton clear = new JButton("CLEAR");
        clear.setBounds(430, 300, 100, 30);
        clear.addActionListener(e -> {
            cardField.setText("");
            pinField.setText("");
        });
        add(clear);

        JButton signup = new JButton("SIGN UP");
        signup.setBounds(300, 350, 230, 30);
        add(signup);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}