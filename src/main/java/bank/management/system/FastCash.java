package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FastCash extends JFrame implements ActionListener {

    private static final int[] AMOUNTS = {100, 500, 1000, 2000, 5000, 10000};

    private final long formNo;
    private final JButton[] amountButtons;
    private final JButton backButton;

    public FastCash(long formNo) {
        this.formNo = formNo;
        setLayout(null);

        JLabel screen = createAtmScreen();
        screen.setBounds(0, 0, 900, 900);
        add(screen);

        JLabel prompt = new JLabel("SELECT WITHDRAWAL AMOUNT");
        prompt.setBounds(210, 300, 700, 35);
        prompt.setForeground(Color.WHITE);
        prompt.setFont(new Font("System", Font.BOLD, 16));
        screen.add(prompt);

        amountButtons = new JButton[AMOUNTS.length];
        int[][] positions = {
                {170, 415}, {355, 415},
                {170, 450}, {355, 450},
                {170, 485}, {355, 485}
        };
        for (int i = 0; i < AMOUNTS.length; i++) {
            amountButtons[i] = createButton("Rs " + AMOUNTS[i], positions[i][0], positions[i][1]);
            screen.add(amountButtons[i]);
        }

        backButton = createButton("BACK", 355, 520);
        screen.add(backButton);

        setTitle("Fast Cash");
        setSize(900, 900);
        setLocation(300, 0);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    private JLabel createAtmScreen() {
        URL imageUrl = FastCash.class.getClassLoader().getResource("icons/atm.jpg");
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
        if (ae.getSource() == backButton) {
            dispose();
            new Transactions(formNo);
            return;
        }

        for (int i = 0; i < amountButtons.length; i++) {
            if (ae.getSource() == amountButtons[i]) {
                processWithdrawal(AMOUNTS[i]);
                return;
            }
        }
    }

    private void processWithdrawal(int amount) {
        BigDecimal withdrawalAmount = BigDecimal.valueOf(amount);
        try (Connection con = Conn.getConnection()) {
            con.setAutoCommit(false);
            try {
                lockAccount(con);
                BigDecimal balance = getBalance(con);
                if (balance.compareTo(withdrawalAmount) < 0) {
                    con.rollback();
                    JOptionPane.showMessageDialog(this,
                            "Insufficient Balance. Available balance: Rs " + balance.toPlainString());
                    return;
                }

                recordWithdrawal(con, withdrawalAmount);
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
                    "Rs " + withdrawalAmount.toPlainString() + " debited successfully.");
            dispose();
            new Transactions(formNo);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not process Fast Cash. Verify the database connection and bank table schema.",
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
            ps.setString(2, "FAST_CASH");
            ps.setBigDecimal(3, amount);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("The Fast Cash transaction was not inserted.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FastCash(1001L));
    }
}
