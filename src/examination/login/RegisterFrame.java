package examination.login;

import examination.db.DatabaseManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class RegisterFrame extends JDialog {

    private JTextField fullNameField, usernameField, emailField, phoneField;
    private JPasswordField passwordField, confirmPassField;

    public RegisterFrame(JFrame parent) {
        super(parent, "Register New User", true);
        setSize(460, 580);
        setLocationRelativeTo(parent);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(18, 24, 36));

        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(24, 32, 48));
        header.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel title = new JLabel("CREATE ACCOUNT");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(new Color(212, 175, 55));
        header.add(title);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(18, 24, 36));
        form.setBorder(new EmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        fullNameField  = addFormRow(form, gbc, 0, "FULL NAME");
        usernameField  = addFormRow(form, gbc, 1, "USERNAME");
        emailField     = addFormRow(form, gbc, 2, "EMAIL");
        phoneField     = addFormRow(form, gbc, 3, "PHONE");
        passwordField  = addPasswordRow(form, gbc, 4, "PASSWORD");
        confirmPassField = addPasswordRow(form, gbc, 5, "CONFIRM PASSWORD");

        gbc.gridy = 6;
        gbc.insets = new Insets(20, 0, 5, 0);
        JButton registerBtn = new JButton("REGISTER");
        registerBtn.setPreferredSize(new Dimension(0, 42));
        registerBtn.setBackground(new Color(212, 175, 55));
        registerBtn.setForeground(new Color(18, 24, 36));
        registerBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        registerBtn.setBorder(BorderFactory.createEmptyBorder());
        registerBtn.setFocusPainted(false);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerBtn.addActionListener(e -> handleRegister());
        form.add(registerBtn, gbc);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(form, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JTextField addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label) {
        gbc.gridy = row * 2;
        gbc.insets = new Insets(8, 0, 2, 0);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(new Color(212, 175, 55));
        panel.add(lbl, gbc);

        gbc.gridy = row * 2 + 1;
        gbc.insets = new Insets(2, 0, 4, 0);
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(0, 38));
        field.setBackground(new Color(30, 40, 60));
        field.setForeground(Color.WHITE);
        field.setCaretColor(new Color(212, 175, 55));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(60, 75, 100), 1),
            new EmptyBorder(4, 10, 4, 10)
        ));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        panel.add(field, gbc);
        return field;
    }

    private JPasswordField addPasswordRow(JPanel panel, GridBagConstraints gbc, int row, String label) {
        gbc.gridy = row * 2;
        gbc.insets = new Insets(8, 0, 2, 0);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(new Color(212, 175, 55));
        panel.add(lbl, gbc);

        gbc.gridy = row * 2 + 1;
        gbc.insets = new Insets(2, 0, 4, 0);
        JPasswordField field = new JPasswordField();
        field.setPreferredSize(new Dimension(0, 38));
        field.setBackground(new Color(30, 40, 60));
        field.setForeground(Color.WHITE);
        field.setCaretColor(new Color(212, 175, 55));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(60, 75, 100), 1),
            new EmptyBorder(4, 10, 4, 10)
        ));
        panel.add(field, gbc);
        return field;
    }

    private void handleRegister() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email    = emailField.getText().trim();
        String phone    = phoneField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirm  = new String(confirmPassField.getPassword()).trim();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name, Username and Password are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password, full_name, email, phone, role) VALUES (?,?,?,?,?,'student')"
            );
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.setString(5, phone);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Registration Successful! You can now login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (SQLException ex) {
            if (ex.getMessage().contains("UNIQUE")) {
                JOptionPane.showMessageDialog(this, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
