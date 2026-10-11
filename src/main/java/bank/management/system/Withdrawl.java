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

public class Withdrawl extends JFrame implements ActionListener {

    private final long formNo;
    private final JTextField amountField;
    private final JButton withdrawButton;
    private final JButton backButton;

    public Withdrawl(long formNo) {
        this.formNo = formNo;
        setLayout(null);

        JLabel screen = createAtmScreen();
        screen.setBounds(0, 0, 900, 900);
        add(screen);

        JLabel prompt = new JLabel("Enter the amount you want to withdraw");
        prompt.setForeground(Color.WHITE);
        prompt.setFont(new Font("System", Font.BOLD, 16));
        prompt.setBounds(170, 300, 400, 20);
        screen.add(prompt);

        amountField = new JTextField();
        amountField.setFont(new Font("Raleway", Font.BOLD, 22));
        amountField.setBounds(170, 350, 320, 30);
        screen.add(amountField);

        withdrawButton = createButton("Withdraw", 355, 485);
        backButton = createButton("Back", 355, 520);
        screen.add(withdrawButton);
        screen.add(backButton);

        setTitle("Cash Withdrawal");
        setSize(900, 900);
        setLocation(300, 0);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    private JLabel createAtmScreen() {
        URL imageUrl = Withdrawl.class.getClassLoader().getResource("icons/atm.jpg");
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
        if (ae.getSource() == withdrawButton) {
            saveWithdrawal();
        } else if (ae.getSource() == backButton) {
            dispose();
            new Transactions(formNo);
        }
    }

    private void saveWithdrawal() {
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
            JOptionPane.showMessageDialog(this, "Enter a valid withdrawal amount.");
            return;
        }

        if (amount.signum() <= 0
                || amount.compareTo(new BigDecimal("9999999999999.99")) > 0) {
            JOptionPane.showMessageDialog(this,
                    "Withdrawal amount must be greater than zero and no more than 9,999,999,999,999.99.");
            return;
        }

        try (Connection con = Conn.getConnection()) {
            con.setAutoCommit(false);
            try {
                lockAccount(con);
                BigDecimal balance = getBalance(con);
                if (balance.compareTo(amount) < 0) {
                    con.rollback();
                    JOptionPane.showMessageDialog(this,
                            "Insufficient balance. Available balance: Rs " + balance.toPlainString());
                    return;
                }

                recordWithdrawal(con, amount);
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
                    "Rs " + amount.toPlainString() + " withdrawn successfully.");
            dispose();
            new Transactions(formNo);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not save the withdrawal. Verify the database connection and bank table schema.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void lockAccount(Connection con) throws SQLException {
        String sql = "SELECT form_no FROM signupthree WHERE form_no = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, formNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("No account found for form number " + formNo);
                }
            }
        }
    }

    private BigDecimal getBalance(Connection con) throws SQLException {
        String sql = "SELECT COALESCE(SUM(CASE "
                + "WHEN transaction_type = 'DEPOSIT' THEN amount "
                + "WHEN transaction_type IN ('WITHDRAWAL', 'FAST_CASH') THEN -amount "
                + "ELSE 0 END), 0) AS balance FROM bank WHERE form_no = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, formNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Could not read the account balance.");
                }
                return rs.getBigDecimal("balance");
            }
        }
    }

    private void recordWithdrawal(Connection con, BigDecimal amount) throws SQLException {
        String sql = "INSERT INTO bank (form_no, transaction_type, amount) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, formNo);
            ps.setString(2, "WITHDRAWAL");
            ps.setBigDecimal(3, amount);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("The withdrawal transaction was not inserted.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Withdrawl(1001L));
    }
}
