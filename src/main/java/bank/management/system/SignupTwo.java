package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SignupTwo extends JFrame implements ActionListener {
    private final long formNo;
    private final JComboBox<String> religionCombo;
    private final JComboBox<String> categoryCombo;
    private final JComboBox<String> incomeCombo;
    private final JComboBox<String> educationCombo;
    private final JComboBox<String> occupationCombo;
    private final JTextField panTextField;
    private final JTextField nidTextField;
    private final JRadioButton seniorCitizenYes;
    private final JRadioButton seniorCitizenNo;
    private final JRadioButton existingAccountYes;
    private final JRadioButton existingAccountNo;
    private final JButton nextButton;

    public SignupTwo(long formNo) {
        this.formNo = formNo;
        setLayout(null);
        setTitle("NEW ACCOUNT APPLICATION FORM - PAGE 2");
        getContentPane().setBackground(Color.WHITE);

        JLabel additionalDetails = new JLabel("Page 2: Additional Details");
        additionalDetails.setFont(new Font("Raleway", Font.BOLD, 22));
        additionalDetails.setBounds(290, 80, 400, 30);
        add(additionalDetails);

        JLabel religionLabel = new JLabel("Religion:");
        religionLabel.setFont(new Font("Raleway", Font.BOLD, 20));
        religionLabel.setBounds(100, 140, 100, 30);
        add(religionLabel);

        religionCombo = new JComboBox<>(new String[]{"Hindu", "Christian", "Muslim", "Sikh", "Other"});
        religionCombo.setBounds(300, 140, 400, 30);
        religionCombo.setBackground(Color.WHITE);
        add(religionCombo);

        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(new Font("Raleway", Font.BOLD, 20));
        categoryLabel.setBounds(100, 190, 200, 30);
        add(categoryLabel);

        categoryCombo = new JComboBox<>(new String[]{"General", "OBC", "SC", "ST", "Other"});
        categoryCombo.setFont(new Font("Raleway", Font.BOLD, 14));
        categoryCombo.setBounds(300, 190, 400, 30);
        categoryCombo.setBackground(Color.WHITE);
        add(categoryCombo);

        JLabel incomeLabel = new JLabel("Income:");
        incomeLabel.setFont(new Font("Raleway", Font.BOLD, 20));
        incomeLabel.setBounds(100, 240, 200, 30);
        add(incomeLabel);

        incomeCombo = new JComboBox<>(new String[]{"Null", "< 1,50,000", "< 2,50,000", "< 5,00,000", "Upto 10,00,000"});
        incomeCombo.setFont(new Font("Raleway", Font.BOLD, 14));
        incomeCombo.setBounds(300, 240, 400, 30);
        incomeCombo.setBackground(Color.WHITE);
        add(incomeCombo);

        JLabel educationLabel = new JLabel("Education:");
        educationLabel.setFont(new Font("Raleway", Font.BOLD, 20));
        educationLabel.setBounds(100, 290, 200, 30);
        add(educationLabel);

        educationCombo = new JComboBox<>(new String[]{"Non-Graduation", "Graduate", "Post Graduation", "Doctrate", "Others"});
        educationCombo.setFont(new Font("Raleway", Font.BOLD, 14));
        educationCombo.setBounds(300, 290, 400, 30);
        educationCombo.setBackground(Color.WHITE);
        add(educationCombo);

        JLabel occupationLabel = new JLabel("Occupation:");
        occupationLabel.setFont(new Font("Raleway", Font.BOLD, 20));
        occupationLabel.setBounds(100, 340, 200, 30);
        add(occupationLabel);

        occupationCombo = new JComboBox<>(new String[]{"Salaried", "Self-Employed", "Business", "Student", "Retired", "Others"});
        occupationCombo.setFont(new Font("Raleway", Font.BOLD, 14));
        occupationCombo.setBounds(300, 340, 400, 30);
        occupationCombo.setBackground(Color.WHITE);
        add(occupationCombo);

        JLabel panLabel = new JLabel("PAN Number:");
        panLabel.setFont(new Font("Raleway", Font.BOLD, 20));
        panLabel.setBounds(100, 390, 200, 30);
        add(panLabel);

        panTextField = new JTextField();
        panTextField.setFont(new Font("Raleway", Font.BOLD, 14));
        panTextField.setBounds(300, 390, 400, 30);
        add(panTextField);

        JLabel nidLabel = new JLabel("NID Number:");
        nidLabel.setFont(new Font("Raleway", Font.BOLD, 20));
        nidLabel.setBounds(100, 440, 200, 30);
        add(nidLabel);

        nidTextField = new JTextField();
        nidTextField.setFont(new Font("Raleway", Font.BOLD, 14));
        nidTextField.setBounds(300, 440, 400, 30);
        add(nidTextField);

        JLabel seniorCitizenLabel = new JLabel("Senior Citizen:");
        seniorCitizenLabel.setFont(new Font("Raleway", Font.BOLD, 20));
        seniorCitizenLabel.setBounds(100, 490, 200, 30);
        add(seniorCitizenLabel);

        ButtonGroup seniorCitizenGroup = new ButtonGroup();
        seniorCitizenYes = new JRadioButton("Yes");
        seniorCitizenYes.setBounds(300, 490, 100, 30);
        seniorCitizenYes.setBackground(Color.WHITE);
        seniorCitizenNo = new JRadioButton("No");
        seniorCitizenNo.setBounds(420, 490, 100, 30);
        seniorCitizenNo.setBackground(Color.WHITE);
        seniorCitizenGroup.add(seniorCitizenYes);
        seniorCitizenGroup.add(seniorCitizenNo);
        add(seniorCitizenYes);
        add(seniorCitizenNo);

        JLabel existingAccountLabel = new JLabel("Existing Account:");
        existingAccountLabel.setFont(new Font("Raleway", Font.BOLD, 20));
        existingAccountLabel.setBounds(100, 540, 200, 30);
        add(existingAccountLabel);

        ButtonGroup existingAccountGroup = new ButtonGroup();
        existingAccountYes = new JRadioButton("Yes");
        existingAccountYes.setBounds(300, 540, 100, 30);
        existingAccountYes.setBackground(Color.WHITE);
        existingAccountNo = new JRadioButton("No");
        existingAccountNo.setBounds(420, 540, 100, 30);
        existingAccountNo.setBackground(Color.WHITE);
        existingAccountGroup.add(existingAccountYes);
        existingAccountGroup.add(existingAccountNo);
        add(existingAccountYes);
        add(existingAccountNo);

        nextButton = new JButton("Next");
        nextButton.setBackground(Color.BLACK);
        nextButton.setForeground(Color.WHITE);
        nextButton.setFont(new Font("Raleway", Font.BOLD, 14));
        nextButton.setBounds(620, 660, 80, 30);
        nextButton.addActionListener(this);
        add(nextButton);

        setSize(850, 800);
        setLocation(350, 10);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() != nextButton) {
            return;
        }

        String religion = (String) religionCombo.getSelectedItem();
        String category = (String) categoryCombo.getSelectedItem();
        String income = (String) incomeCombo.getSelectedItem();
        String education = (String) educationCombo.getSelectedItem();
        String occupation = (String) occupationCombo.getSelectedItem();
        String panNumber = panTextField.getText().trim();
        String nidNumber = nidTextField.getText().trim();
        String seniorCitizen = seniorCitizenYes.isSelected() ? "Yes" : "No";
        String existingAccount = existingAccountYes.isSelected() ? "Yes" : "No";

        if (panNumber.isEmpty() || nidNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "PAN number and NID number are required.");
            return;
        }

        String sql = "UPDATE signup SET religion = ?, category = ?, income = ?, education = ?, occupation = ?, "
                + "pan_number = ?, nid_number = ?, senior_citizen = ?, existing_account = ? WHERE form_no = ?";

        try (Connection con = Conn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, religion);
            ps.setString(2, category);
            ps.setString(3, income);
            ps.setString(4, education);
            ps.setString(5, occupation);
            ps.setString(6, panNumber);
            ps.setString(7, nidNumber);
            ps.setString(8, seniorCitizen);
            ps.setString(9, existingAccount);
            ps.setLong(10, formNo);

            int rows = ps.executeUpdate();
            if (rows == 0) {
                JOptionPane.showMessageDialog(this, "No account record found for this form number.");
                return;
            }

            JOptionPane.showMessageDialog(this, "Additional details saved. Continue to account details.");
            dispose();
            new SignupThree(formNo);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not save the details. Try again.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SignupTwo(1001L));
    }
}
