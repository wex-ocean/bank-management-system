package bank.management.system;
//
//import com.toedter.calendar.JDateChooser;
//
//import javax.swing.*;
//import java.awt.*;
//import java.awt.event.ActionListener;
//import java.sql.SQLException;
//import java.util.*;

import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Random;

public class SignupOne extends JFrame implements ActionListener {
    long random;
    JTextField nameTextField, fnameTextField, emailTextField,
            addressTextField, cityTextField, stateTextField, pinTextField;
    JRadioButton male, female, otherGender, married, unmarried, otherMarital;
    JDateChooser dateChooser;
    JButton next;

    private JRadioButton createRadio(String text, int x, int y, int width, ButtonGroup group) {
        JRadioButton radio = new JRadioButton(text);
        radio.setBounds(x, y, width, 30);
        radio.setBackground(Color.WHITE);
        group.add(radio);
        add(radio);
        return radio;
    }

    SignupOne(){
        setLayout(null);
//        Random ran = new Random();
//        long random = Math.abs((ran.nextLong() % 9000L) + 1000L);

        random = 1000 + new Random().nextInt(9000);

        JLabel formno = new JLabel("APPLICATION FORM NO. " + random);
//        JLabel formno = new JLabel("APPLICATION FORM NO. ");
        formno.setFont(new Font("Raleway", Font.BOLD, 38));
        formno.setBounds(140, 20, 600, 40);
        add(formno);

        JLabel personalDetails = new JLabel("Page 1: Personal Details");
        personalDetails.setFont(new Font("Raleway", Font.BOLD, 22));
        personalDetails.setBounds(290, 80, 400, 30);
        add(personalDetails);

        JLabel name = new JLabel("Name:");
        name.setFont(new Font("Raleway", Font.BOLD, 20));
        name.setBounds(100, 140, 100, 30);
        add(name);

        //text field
        nameTextField = new JTextField();
        nameTextField.setFont(new Font("Raleway", Font.BOLD, 14));
        nameTextField.setBounds(300, 140, 400, 30);
        add(nameTextField);

        JLabel fname = new JLabel("Father's Name:");
        fname.setFont(new Font("Raleway", Font.BOLD, 20));
        fname.setBounds(100, 190, 200, 30);
        add(fname);
        //text field
        fnameTextField = new JTextField();
        fnameTextField.setFont(new Font("Raleway", Font.BOLD, 14));
        fnameTextField.setBounds(300, 190, 400, 30);
        add(fnameTextField);

        JLabel dob = new JLabel("Date of Birth:");
        dob.setFont(new Font("Raleway", Font.BOLD, 20));
        dob.setBounds(100, 240, 200, 30);
        add(dob);
        // Date Chooser
        dateChooser = new JDateChooser();
        dateChooser.setBounds(300, 240, 400, 30);
        add(dateChooser);

        JLabel gender = new JLabel("Gender:");
        gender.setFont(new Font("Raleway", Font.BOLD, 20));
        gender.setBounds(100, 290, 200, 30);
        add(gender);

        //Gender Selection
        ButtonGroup genderGroup = new ButtonGroup();
        male = createRadio("Male", 300, 290, 100, genderGroup);
        female = createRadio("Female", 450, 290, 100, genderGroup);
        otherGender = createRadio("Other", 600, 290, 100, genderGroup);

        JLabel email = new JLabel("Email Address:");
        email.setFont(new Font("Raleway", Font.BOLD, 20));
        email.setBounds(100, 340, 200, 30);
        add(email);

        //text field
        emailTextField = new JTextField();
        emailTextField.setFont(new Font("Raleway", Font.BOLD, 14));
        emailTextField.setBounds(300, 340, 400, 30);
        add(emailTextField);

        JLabel marital = new JLabel("Marital Status:");
        marital.setFont(new Font("Raleway", Font.BOLD, 20));
        marital.setBounds(100, 390, 200, 30);
        add(marital);

        //marital status selection
        ButtonGroup maritalGroup = new ButtonGroup();
        married = createRadio("Married", 300, 390, 100, maritalGroup);
        unmarried = createRadio("Unmarried", 450, 390, 120, maritalGroup);
        otherMarital = createRadio("Other", 600, 390, 100, maritalGroup);

        JLabel address = new JLabel("Address:");
        address.setFont(new Font("Raleway", Font.BOLD, 20));
        address.setBounds(100, 440, 200, 30);
        add(address);

        //text field
        addressTextField = new JTextField();
        addressTextField.setFont(new Font("Raleway", Font.BOLD, 14));
        addressTextField.setBounds(300, 440, 400, 30);
        add(addressTextField);

        JLabel city = new JLabel("City:");
        city.setFont(new Font("Raleway", Font.BOLD, 20));
        city.setBounds(100, 490, 200, 30);
        add(city);

        //text field
        cityTextField = new JTextField();
        cityTextField.setFont(new Font("Raleway", Font.BOLD, 14));
        cityTextField.setBounds(300, 490, 400, 30);
        add(cityTextField);

        JLabel state = new JLabel("State:");
        state.setFont(new Font("Raleway", Font.BOLD, 20));
        state.setBounds(100, 540, 200, 30);
        add(state);

        //text field
        stateTextField = new JTextField();
        stateTextField.setFont(new Font("Raleway", Font.BOLD, 14));
        stateTextField.setBounds(300, 540, 400, 30);
        add(stateTextField);

        JLabel pincode = new JLabel("Pin Code:");
        pincode.setFont(new Font("Raleway", Font.BOLD, 20));
        pincode.setBounds(100, 590, 200, 30);
        add(pincode);

        //text field
        pinTextField = new JTextField();
        pinTextField.setFont(new Font("Raleway", Font.BOLD, 14));
        pinTextField.setBounds(300, 590, 400, 30);
        add(pinTextField);

        next = new JButton("Next");
        next.setBackground(Color.BLACK);
        next.setForeground(Color.WHITE);
        next.setFont(new Font("Raleway", Font.BOLD, 14));
        next.setBounds(620, 660, 80, 30);
        next.addActionListener(this);
        add(next);

        getContentPane().setBackground(Color.WHITE);
        setSize(850, 800);
        setLocation(350, 10);
        setVisible(true);
    }
    @Override
    public void actionPerformed(ActionEvent ae) {
        String name = nameTextField.getText().trim();
        String dob = ((JTextField) dateChooser.getDateEditor().getUiComponent()).getText().trim();
        String gender = male.isSelected() ? "Male" : female.isSelected() ? "Female"
                : otherGender.isSelected() ? "Other" : null;
        String marital = married.isSelected() ? "Married" : unmarried.isSelected() ? "Unmarried"
                : otherMarital.isSelected() ? "Other" : null;
        String pin = pinTextField.getText().trim();

        if (name.isEmpty() || dob.isEmpty() || gender == null || marital == null) {
            JOptionPane.showMessageDialog(this, "Name, DOB, gender and marital status are required.");
            return;
        }
        if (!pin.matches("\\d{4,10}")) {
            JOptionPane.showMessageDialog(this, "Enter a valid pin code.");
            return;
        }

        String sql = "INSERT INTO signup (form_no, name, father_name, dob, gender, email, "
                + "marital_status, address, city, pincode, state) VALUES (?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection con = Conn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, random);
            ps.setString(2, name);
            ps.setString(3, fnameTextField.getText().trim());
            ps.setString(4, dob);
            ps.setString(5, gender);
            ps.setString(6, emailTextField.getText().trim());
            ps.setString(7, marital);
            ps.setString(8, addressTextField.getText().trim());
            ps.setString(9, cityTextField.getText().trim());
            ps.setString(10, pin);
            ps.setString(11, stateTextField.getText().trim());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Personal details saved. Please complete the final step.");
            dispose();
            new SignupTwo(random);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not save the form. Try again.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SignupOne::new);
    }
}