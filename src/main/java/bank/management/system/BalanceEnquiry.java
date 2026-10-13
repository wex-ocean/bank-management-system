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

public class BalanceEnquiry extends JFrame implements ActionListener {

    private final long formNo;
    private final JButton backButton;

    public BalanceEnquiry(long formNo) {
        this.formNo = formNo;
        setLayout(null);

        JLabel screen = createAtmScreen();
        screen.setBounds(0, 0, 900, 900);
        add(screen);

        JLabel balanceLabel = new JLabel();
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setBounds(135, 300, 650, 40);
        balanceLabel.setFont(new Font("System", Font.BOLD, 16));
        screen.add(balanceLabel);

        backButton = new JButton("BACK");
        backButton.setBounds(355, 520, 150, 30);
        backButton.addActionListener(this);
        screen.add(backButton);

        setTitle("Balance Enquiry");
        setSize(900, 900);
        setLocation(300, 0);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);

        loadBalance(balanceLabel);
    }

    private JLabel createAtmScreen() {
        URL imageUrl = BalanceEnquiry.class.getClassLoader().getResource("icons/atm.jpg");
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

    private void loadBalance(JLabel balanceLabel) {
        String sql = "SELECT COALESCE(SUM(CASE "
                + "WHEN transaction_type = 'DEPOSIT' THEN amount "
                + "WHEN transaction_type IN ('WITHDRAWAL', 'FAST_CASH') THEN -amount "
                + "ELSE 0 END), 0) AS balance FROM bank WHERE form_no = ?";

        try (Connection con = Conn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, formNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Could not read the account balance.");
                }

                BigDecimal balance = rs.getBigDecimal("balance");
                if (balance == null) {
                    balance = BigDecimal.ZERO;
                }
                balanceLabel.setText("Your Current Account Balance is Rs " + balance.toPlainString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            balanceLabel.setText("Unable to load account balance.");
            JOptionPane.showMessageDialog(this,
                    "Could not load the balance. Verify the database connection and bank table schema.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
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
        SwingUtilities.invokeLater(() -> new BalanceEnquiry(1001L));
    }
}
