package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;

public class PinChange extends JFrame implements ActionListener {

    private final long formNo;
    private final JPasswordField pinField;
    private final JPasswordField reenterPinField;
    private final JButton changeButton;
    private final JButton backButton;

    public PinChange(long formNo) {
        this.formNo = formNo;
        setLayout(null);

        JLabel screen = createAtmScreen();
        screen.setBounds(0, 0, 900, 900);
        add(screen);

        JLabel heading = new JLabel("CHANGE YOUR PIN");
        heading.setBounds(250, 280, 500, 35);
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("System", Font.BOLD, 16));
        screen.add(heading);

        JLabel pinLabel = new JLabel("NEW PIN:");
        pinLabel.setBounds(165, 360, 180, 25);
        pinLabel.setForeground(Color.WHITE);
        pinLabel.setFont(new Font("System", Font.BOLD, 16));
        screen.add(pinLabel);

        pinField = new JPasswordField();
        pinField.setBounds(330, 360, 180, 25);
        pinField.setFont(new Font("Raleway", Font.BOLD, 22));
        screen.add(pinField);

        JLabel reenterPinLabel = new JLabel("RE-ENTER NEW PIN:");
        reenterPinLabel.setBounds(165, 400, 180, 25);
        reenterPinLabel.setForeground(Color.WHITE);
        reenterPinLabel.setFont(new Font("System", Font.BOLD, 16));
        screen.add(reenterPinLabel);

        reenterPinField = new JPasswordField();
        reenterPinField.setBounds(330, 400, 180, 25);
        reenterPinField.setFont(new Font("Raleway", Font.BOLD, 22));
        screen.add(reenterPinField);

        changeButton = createButton("CHANGE", 355, 485);
        backButton = createButton("BACK", 355, 520);
        screen.add(changeButton);
        screen.add(backButton);

        setTitle("Change PIN");
        setSize(900, 900);
        setLocation(300, 0);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    private JLabel createAtmScreen() {
        URL imageUrl = PinChange.class.getClassLoader().getResource("icons/atm.jpg");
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
        if (ae.getSource() == changeButton) {
            changePin();
        } else if (ae.getSource() == backButton) {
            dispose();
            new Transactions(formNo);
        }
    }

    private void changePin() {
        char[] newPin = pinField.getPassword();
        char[] repeatedPin = reenterPinField.getPassword();
        try {
            if (newPin.length == 0) {
                JOptionPane.showMessageDialog(this, "Please enter a new PIN.");
                return;
            }
            if (repeatedPin.length == 0) {
                JOptionPane.showMessageDialog(this, "Please re-enter the new PIN.");
                return;
            }
            if (!new String(newPin).matches("\\d{4}")) {
                JOptionPane.showMessageDialog(this, "PIN must be exactly 4 digits.");
                return;
            }
            if (!Arrays.equals(newPin, repeatedPin)) {
                JOptionPane.showMessageDialog(this, "Entered PINs do not match.");
                return;
            }

            updatePin(new String(newPin));
        } finally {
            Arrays.fill(newPin, '0');
            Arrays.fill(repeatedPin, '0');
        }
    }

    private void updatePin(String newPin) {
        String loginSql = "UPDATE login SET pin = ? WHERE form_no = ?";
        String accountSql = "UPDATE signupthree SET pin = ? WHERE form_no = ?";

        try (Connection con = Conn.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement loginStatement = con.prepareStatement(loginSql);
                 PreparedStatement accountStatement = con.prepareStatement(accountSql)) {
                loginStatement.setString(1, newPin);
                loginStatement.setLong(2, formNo);
                int loginRows = loginStatement.executeUpdate();
                if (loginRows != 1) {
                    throw new SQLException("Expected one login record for form number " + formNo
                            + ", but updated " + loginRows);
                }

                accountStatement.setString(1, newPin);
                accountStatement.setLong(2, formNo);
                int accountRows = accountStatement.executeUpdate();
                if (accountRows != 1) {
                    throw new SQLException("Expected one account record for form number " + formNo
                            + ", but updated " + accountRows);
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

            JOptionPane.showMessageDialog(this, "PIN changed successfully.");
            dispose();
            new Transactions(formNo);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not change the PIN. Verify the database connection and account records.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PinChange(1001L));
    }
}
