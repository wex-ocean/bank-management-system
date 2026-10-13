package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MiniStatement extends JFrame implements ActionListener {

    private final long formNo;
    private final JButton backButton;
    private final JTextArea statementArea;
    private final JLabel cardLabel;
    private final JLabel balanceLabel;

    public MiniStatement(long formNo) {
        this.formNo = formNo;
        setTitle("Mini Statement");
        setLayout(null);

        JLabel bankLabel = new JLabel("Bank Management System");
        bankLabel.setBounds(110, 20, 230, 24);
        bankLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        add(bankLabel);

        cardLabel = new JLabel("Card Number: loading...");
        cardLabel.setBounds(20, 70, 360, 24);
        add(cardLabel);

        statementArea = new JTextArea();
        statementArea.setEditable(false);
        statementArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        statementArea.setLineWrap(false);
        JScrollPane statementScrollPane = new JScrollPane(statementArea);
        statementScrollPane.setBounds(20, 110, 360, 330);
        add(statementScrollPane);

        balanceLabel = new JLabel("Current balance: loading...");
        balanceLabel.setBounds(20, 455, 360, 24);
        balanceLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        add(balanceLabel);

        backButton = new JButton("BACK");
        backButton.setBounds(140, 500, 120, 30);
        backButton.addActionListener(this);
        add(backButton);

        setSize(420, 600);
        setLocation(20, 20);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
        setVisible(true);

        loadStatement();
    }

    private void loadStatement() {
        String cardSql = "SELECT card_number FROM login WHERE form_no = ?";
        String transactionsSql = "SELECT transaction_type, amount, transaction_time "
                + "FROM bank WHERE form_no = ? ORDER BY transaction_time DESC, transaction_id DESC LIMIT 10";
        String balanceSql = "SELECT COALESCE(SUM(CASE "
                + "WHEN transaction_type = 'DEPOSIT' THEN amount "
                + "WHEN transaction_type IN ('WITHDRAWAL', 'FAST_CASH') THEN -amount "
                + "ELSE 0 END), 0) AS balance FROM bank WHERE form_no = ?";

        try (Connection con = Conn.getConnection()) {
            loadCardNumber(con, cardSql);
            loadTransactions(con, transactionsSql);
            loadBalance(con, balanceSql);
        } catch (SQLException e) {
            e.printStackTrace();
            statementArea.setText("Unable to load statement.");
            balanceLabel.setText("Current balance: unavailable");
            JOptionPane.showMessageDialog(this,
                    "Could not load the mini statement. Verify the database connection and table schema.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCardNumber(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, formNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("No login record found for form number " + formNo);
                }

                String cardNumber = rs.getString("card_number");
                if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
                    throw new SQLException("Invalid card number for form number " + formNo);
                }
                cardLabel.setText("Card Number: " + cardNumber.substring(0, 4)
                        + "XXXXXXXX" + cardNumber.substring(12));
            }
        }
    }

    private void loadTransactions(Connection con, String sql) throws SQLException {
        StringBuilder text = new StringBuilder(String.format("%-12s %-16s %12s%n",
                "Date", "Type", "Amount (Rs)"));
        text.append("------------------------------------------\n");
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, formNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String type = rs.getString("transaction_type");
                    BigDecimal amount = rs.getBigDecimal("amount");
                    java.sql.Timestamp timestamp = rs.getTimestamp("transaction_time");
                    String date = timestamp == null ? "" : timestamp.toLocalDateTime()
                            .toLocalDate().toString();
                    text.append(String.format("%-12s %-16s %12s%n",
                            date, type, amount == null ? "0.00" : amount.toPlainString()));
                }
            }
        }
        statementArea.setText(text.toString());
        statementArea.setCaretPosition(0);
    }

    private void loadBalance(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, formNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Could not read the account balance.");
                }

                BigDecimal balance = rs.getBigDecimal("balance");
                if (balance == null) {
                    balance = BigDecimal.ZERO;
                }
                balanceLabel.setText("Current balance: Rs " + balance.toPlainString());
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == backButton) {
            dispose();
            new Transactions(formNo);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MiniStatement(1001L));
    }
}
