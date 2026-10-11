package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Deposit extends JFrame implements ActionListener {

    private final long formNo;
    private final JTextField amountField;
    private final JButton depositButton;
    private final JButton backButton;

    public Deposit(long formNo) {
        this.formNo = formNo;
        setLayout(null);

        JLabel screen = createAtmScreen();
        screen.setBounds(0, 0, 900, 900);
        add(screen);

        JLabel prompt = new JLabel("Enter the amount you want to deposit");
        prompt.setForeground(Color.WHITE);
        prompt.setFont(new Font("System", Font.BOLD, 16));
        prompt.setBounds(170, 300, 400, 20);
        screen.add(prompt);

        amountField = new JTextField();
        amountField.setFont(new Font("Raleway", Font.BOLD, 22));
        amountField.setBounds(170, 350, 320, 30);
        screen.add(amountField);

        depositButton = createButton("Deposit", 355, 485);
        backButton = createButton("Back", 355, 520);
        screen.add(depositButton);
        screen.add(backButton);

        setTitle("Deposit");
        setSize(900, 900);
        setLocation(300, 0);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    private JLabel createAtmScreen() {
        URL imageUrl = Deposit.class.getClassLoader().getResource("icons/atm.jpg");
        ImageIcon atmImage = imageUrl == null
                ? new ImageIcon(new File("src/icons/atm.jpg").getPath())
                : new ImageIcon(imageUrl);

        if (atmImage.getIconWidth() > 0) {
            Image scaledImage = atmImage.getImage().getScaledInstance(900, 900, Image.SCALE_DEFAULT);
            return new JLabel(new ImageIcon(scaledImage));
        }

        System.err.println("ATM background image not found: icons/atm.jpg");
        JLabel fallback = new JLabel();
        fallback.setOpaque(true);
        fallback.setBackground(Color.BLACK);
        return fallback;
    }

    private JButton createButton(String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 150, 30);
        button.addActionListener(this);
        return button;
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == depositButton) {
            saveDeposit();
        } else if (ae.getSource() == backButton) {
            dispose();
            new Transactions(formNo);
        }
    }

    private void saveDeposit() {
        String enteredAmount = amountField.getText().trim();
        if (!enteredAmount.matches("[0-9]+(?:\\.[0-9]{1,2})?")) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid amount with up to two decimal places.");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(enteredAmount).setScale(2, RoundingMode.UNNECESSARY);
        } catch (NumberFormatException | ArithmeticException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid deposit amount.");
            return;
        }

        if (amount.signum() <= 0
                || amount.compareTo(new BigDecimal("9999999999999.99")) > 0) {
            JOptionPane.showMessageDialog(this,
                    "Deposit amount must be greater than zero and no more than 9,999,999,999,999.99.");
            return;
        }

        try (Connection con = Conn.getConnection()) {
            con.setAutoCommit(false);
            try {
                String lockSql = "SELECT form_no FROM signupthree WHERE form_no = ? FOR UPDATE";
                try (PreparedStatement lockStatement = con.prepareStatement(lockSql)) {
                    lockStatement.setLong(1, formNo);
                    try (ResultSet rs = lockStatement.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No account found for form number " + formNo);
                        }
                    }
                }

                String insertSql = "INSERT INTO bank (form_no, transaction_type, amount) VALUES (?, ?, ?)";
                try (PreparedStatement insertStatement = con.prepareStatement(insertSql)) {
                    insertStatement.setLong(1, formNo);
                    insertStatement.setString(2, "DEPOSIT");
                    insertStatement.setBigDecimal(3, amount);
                    if (insertStatement.executeUpdate() != 1) {
                        throw new SQLException("The deposit transaction was not inserted.");
                    }
                }
                con.commit();
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }

            JOptionPane.showMessageDialog(this,
                    "Rs " + amount.toPlainString() + " deposited successfully.");
            dispose();
            new Transactions(formNo);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not save the deposit. Verify the database connection and bank table schema.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Deposit(1001L));
    }
}
