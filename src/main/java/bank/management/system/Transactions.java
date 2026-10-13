package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.net.URL;

public class Transactions extends JFrame implements ActionListener {

    private final long formNo;
    private final JButton depositButton;
    private final JButton withdrawalButton;
    private final JButton fastCashButton;
    private final JButton miniStatementButton;
    private final JButton pinChangeButton;
    private final JButton balanceEnquiryButton;
    private final JButton exitButton;

    public Transactions(long formNo) {
        this.formNo = formNo;
        setLayout(null);

        JLabel screen = createAtmScreen();
        screen.setBounds(0, 0, 900, 900);
        add(screen);

        JLabel prompt = new JLabel("Please select your Transaction");
        prompt.setBounds(210, 300, 700, 35);
        prompt.setForeground(Color.WHITE);
        prompt.setFont(new Font("System", Font.BOLD, 16));
        screen.add(prompt);

        depositButton = createButton("Deposit", 170, 415);
        withdrawalButton = createButton("Cash Withdrawal", 355, 415);
        fastCashButton = createButton("Fast Cash", 170, 450);
        miniStatementButton = createButton("Mini Statement", 355, 450);
        pinChangeButton = createButton("PIN Change", 170, 485);
        balanceEnquiryButton = createButton("Balance Enquiry", 355, 485);
        exitButton = createButton("Exit", 355, 520);

        screen.add(depositButton);
        screen.add(withdrawalButton);
        screen.add(fastCashButton);
        screen.add(miniStatementButton);
        screen.add(pinChangeButton);
        screen.add(balanceEnquiryButton);
        screen.add(exitButton);

        setTitle("ATM Transactions");
        setSize(900, 900);
        setLocation(300, 0);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    private JLabel createAtmScreen() {
        URL imageUrl = Transactions.class.getClassLoader().getResource("icons/atm.jpg");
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
        Object source = ae.getSource();
        if (source == exitButton) {
            dispose();
            return;
        }
        if (source == depositButton) {
            dispose();
            new Deposit(formNo);
            return;
        }
        if (source == withdrawalButton) {
            dispose();
            new Withdrawl(formNo);
            return;
        }
        if (source == fastCashButton) {
            dispose();
            new FastCash(formNo);
            return;
        }
        if (source == pinChangeButton) {
            dispose();
            new PinChange(formNo);
            return;
        }
        if (source == balanceEnquiryButton) {
            dispose();
            new BalanceEnquiry(formNo);
            return;
        }

        String feature = null;
        if (source == miniStatementButton) {
            feature = "Mini Statement";
        }

        if (feature != null) {
            JOptionPane.showMessageDialog(this,
                    feature + " is not available yet.",
                    "Not Implemented", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Transactions(1001L));
    }
}
