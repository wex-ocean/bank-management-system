package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SignupThree extends JFrame implements ActionListener {

    private final long formNo;
    private final JRadioButton savingAccount;
    private final JRadioButton fixedDepositAccount;
    private final JRadioButton currentAccount;
    private final JRadioButton recurringDepositAccount;
    private final JCheckBox atmCard;
    private final JCheckBox internetBanking;
    private final JCheckBox mobileBanking;
    private final JCheckBox emailSmsAlerts;
    private final JCheckBox chequeBook;
    private final JCheckBox eStatement;
    private final JCheckBox declaration;
    private final JButton submitButton;
    private final JButton cancelButton;

    public SignupThree(long formNo) {
        this.formNo = formNo;
        setLayout(null);

        JLabel heading = new JLabel("Page 3: Account Details");
        heading.setFont(new Font("Raleway", Font.BOLD, 22));
        heading.setBounds(280, 40, 400, 40);
        add(heading);

        JLabel accountTypeLabel = new JLabel("Account Type:");
        accountTypeLabel.setFont(new Font("Raleway", Font.BOLD, 18));
        accountTypeLabel.setBounds(100, 140, 200, 30);
        add(accountTypeLabel);

        savingAccount = createAccountOption("Saving Account", 100, 180, 150);
        fixedDepositAccount = createAccountOption("Fixed Deposit Account", 350, 180, 250);
        currentAccount = createAccountOption("Current Account", 100, 220, 250);
        recurringDepositAccount = createAccountOption("Recurring Deposit Account", 350, 220, 250);

        ButtonGroup accountGroup = new ButtonGroup();
        accountGroup.add(savingAccount);
        accountGroup.add(fixedDepositAccount);
        accountGroup.add(currentAccount);
        accountGroup.add(recurringDepositAccount);

        JLabel cardLabel = new JLabel("Card Number:");
        cardLabel.setFont(new Font("Raleway", Font.BOLD, 18));
        cardLabel.setBounds(100, 300, 200, 30);
        add(cardLabel);

        JLabel cardNumber = new JLabel("Generated after submission");
        cardNumber.setFont(new Font("Raleway", Font.BOLD, 16));
        cardNumber.setBounds(330, 300, 300, 30);
        add(cardNumber);

        JLabel cardDetail = new JLabel("Your 16 Digit Card Number");
        cardDetail.setFont(new Font("Raleway", Font.BOLD, 12));
        cardDetail.setBounds(100, 330, 300, 20);
        add(cardDetail);

        JLabel pinLabel = new JLabel("PIN:");
        pinLabel.setFont(new Font("Raleway", Font.BOLD, 18));
        pinLabel.setBounds(100, 370, 200, 30);
        add(pinLabel);

        JLabel pinNumber = new JLabel("Generated after submission");
        pinNumber.setFont(new Font("Raleway", Font.BOLD, 16));
        pinNumber.setBounds(330, 370, 300, 30);
        add(pinNumber);

        JLabel pinDetail = new JLabel("Your 4 Digit PIN");
        pinDetail.setFont(new Font("Raleway", Font.BOLD, 12));
        pinDetail.setBounds(100, 400, 300, 20);
        add(pinDetail);

        JLabel servicesLabel = new JLabel("Services Required:");
        servicesLabel.setFont(new Font("Raleway", Font.BOLD, 18));
        servicesLabel.setBounds(100, 450, 200, 30);
        add(servicesLabel);

        atmCard = createServiceOption("ATM CARD", 100, 500);
        internetBanking = createServiceOption("Internet Banking", 350, 500);
        mobileBanking = createServiceOption("Mobile Banking", 100, 550);
        emailSmsAlerts = createServiceOption("EMAIL & SMS Alerts", 350, 550);
        chequeBook = createServiceOption("Cheque Book", 100, 600);
        eStatement = createServiceOption("E-Statement", 350, 600);

        declaration = new JCheckBox(
                "I hereby declare that the above entered details are correct to the best of my knowledge", true);
        declaration.setBackground(Color.WHITE);
        declaration.setFont(new Font("Raleway", Font.BOLD, 12));
        declaration.setBounds(100, 680, 650, 30);
        add(declaration);

        submitButton = createButton("Submit", 250, 720);
        cancelButton = createButton("Cancel", 420, 720);

        getContentPane().setBackground(Color.WHITE);
        setTitle("NEW ACCOUNT APPLICATION FORM - PAGE 3");
        setSize(850, 820);
        setLocation(350, 0);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private JRadioButton createAccountOption(String text, int x, int y, int width) {
        JRadioButton option = new JRadioButton(text);
        option.setFont(new Font("Raleway", Font.BOLD, 16));
        option.setBackground(Color.WHITE);
        option.setBounds(x, y, width, 24);
        add(option);
        return option;
    }

    private JCheckBox createServiceOption(String text, int x, int y) {
        JCheckBox option = new JCheckBox(text);
        option.setBackground(Color.WHITE);
        option.setFont(new Font("Raleway", Font.BOLD, 16));
        option.setBounds(x, y, 220, 30);
        add(option);
        return option;
    }

    private JButton createButton(String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBackground(Color.BLACK);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Raleway", Font.BOLD, 14));
        button.setBounds(x, y, 100, 30);
        button.addActionListener(this);
        add(button);
        return button;
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == submitButton) {
            submitApplication();
        } else if (ae.getSource() == cancelButton) {
            dispose();
            new Login();
        }
    }

    private void submitApplication() {
        String accountType = getSelectedAccountType();
        if (accountType == null) {
            JOptionPane.showMessageDialog(this, "Account type is required.");
            return;
        }
        if (!declaration.isSelected()) {
            JOptionPane.showMessageDialog(this, "Please confirm the declaration before submitting.");
            return;
        }

        List<String> services = new ArrayList<>();
        if (atmCard.isSelected()) {
            services.add("ATM Card");
        }
        if (internetBanking.isSelected()) {
            services.add("Internet Banking");
        }
        if (mobileBanking.isSelected()) {
            services.add("Mobile Banking");
        }
        if (emailSmsAlerts.isSelected()) {
            services.add("EMAIL & SMS Alerts");
        }
        if (chequeBook.isSelected()) {
            services.add("Cheque Book");
        }
        if (eStatement.isSelected()) {
            services.add("E-Statement");
        }
        String facility = String.join(", ", services);

        SecureRandom random = new SecureRandom();
        String cardNumber = generateCardNumber(random);
        String pinNumber = Integer.toString(1000 + random.nextInt(9000));

        String signupSql = "INSERT INTO signupthree "
                + "(form_no, account_type, card_number, pin, facility) VALUES (?, ?, ?, ?, ?)";
        String loginSql = "INSERT INTO login (form_no, card_number, pin) VALUES (?, ?, ?)";

        try (Connection con = Conn.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement signupStatement = con.prepareStatement(signupSql);
                 PreparedStatement loginStatement = con.prepareStatement(loginSql)) {
                signupStatement.setLong(1, formNo);
                signupStatement.setString(2, accountType);
                signupStatement.setString(3, cardNumber);
                signupStatement.setString(4, pinNumber);
                signupStatement.setString(5, facility);
                signupStatement.executeUpdate();

                loginStatement.setLong(1, formNo);
                loginStatement.setString(2, cardNumber);
                loginStatement.setString(3, pinNumber);
                loginStatement.executeUpdate();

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
                    "Account created successfully.\nCard Number: " + cardNumber + "\nPIN: " + pinNumber);
            dispose();
            new Login();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not create the account. Check the database tables and try again.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getSelectedAccountType() {
        if (savingAccount.isSelected()) {
            return "Saving Account";
        }
        if (fixedDepositAccount.isSelected()) {
            return "Fixed Deposit Account";
        }
        if (currentAccount.isSelected()) {
            return "Current Account";
        }
        if (recurringDepositAccount.isSelected()) {
            return "Recurring Deposit Account";
        }
        return null;
    }

    private String generateCardNumber(SecureRandom random) {
        StringBuilder cardNumber = new StringBuilder(16);
        cardNumber.append(1 + random.nextInt(9));
        for (int i = 1; i < 16; i++) {
            cardNumber.append(random.nextInt(10));
        }
        return cardNumber.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SignupThree(1001L));
    }
}
