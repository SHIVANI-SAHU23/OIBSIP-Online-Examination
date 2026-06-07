package examination.profile;

import examination.db.DatabaseManager;
import examination.models.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;

public class ProfileFrame extends JFrame {

    private JFrame parent;
    private User user;
    private JTextField fullNameField, emailField, phoneField;

    public ProfileFrame(JFrame parent, User user) {
        this.parent = parent;
        this.user = user;
        setTitle("My Profile");
        setSize(460, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        initUI();

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                goBack();
            }
        });
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(18, 24, 36));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(24, 32, 48));
        header.setBorder(new EmptyBorder(20, 24, 20, 24));

        JButton backBtn = new JButton("← BACK");
        backBtn.setBackground(new Color(18, 24, 36));
        backBtn.setForeground(new Color(212, 175, 55));
        backBtn.setBorder(new LineBorder(new Color(212, 175, 55), 1));
        backBtn.setFocusPainted(false);
        backBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> goBack());

        JLabel title = new JLabel("MY PROFILE");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(new Color(212, 175, 55));

        header.add(backBtn, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        // Avatar / Info area
        JPanel avatarPanel = new JPanel(new GridLayout(3, 1, 0, 4));
        avatarPanel.setBackground(new Color(22, 30, 46));
        avatarPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel avatarLabel = new JLabel("👤", SwingConstants.CENTER);
        avatarLabel.setFont(new Font("SansSerif", Font.PLAIN, 48));

        JLabel nameLabel = new JLabel(user.getFullName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        nameLabel.setForeground(Color.WHITE);

        JLabel usernameLabel = new JLabel("@" + user.getUsername(), SwingConstants.CENTER);
        usernameLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        usernameLabel.setForeground(new Color(150, 160, 180));

        avatarPanel.add(avatarLabel);
        avatarPanel.add(nameLabel);
        avatarPanel.add(usernameLabel);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(18, 24, 36));
        form.setBorder(new EmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        fullNameField = addRow(form, gbc, 0, "FULL NAME", user.getFullName());
        emailField    = addRow(form, gbc, 1, "EMAIL", user.getEmail() != null ? user.getEmail() : "");
        phoneField    = addRow(form, gbc, 2, "PHONE", user.getPhone() != null ? user.getPhone() : "");

        // Read-only username row
        gbc.gridy = 6;
        gbc.insets = new Insets(8, 0, 2, 0);
        JLabel lbl = new JLabel("USERNAME (cannot change)");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(new Color(120, 130, 150));
        form.add(lbl, gbc);
        gbc.gridy = 7;
        gbc.insets = new Insets(2, 0, 4, 0);
        JTextField usernameReadOnly = new JTextField(user.getUsername());
        usernameReadOnly.setEditable(false);
        usernameReadOnly.setPreferredSize(new Dimension(0, 38));
        usernameReadOnly.setBackground(new Color(24, 30, 44));
        usernameReadOnly.setForeground(new Color(120, 130, 150));
        usernameReadOnly.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(40, 50, 70), 1),
            new EmptyBorder(4, 10, 4, 10)
        ));
        form.add(usernameReadOnly, gbc);

        // Save button
        gbc.gridy = 8;
        gbc.insets = new Insets(20, 0, 5, 0);
        JButton saveBtn = new JButton("SAVE CHANGES");
        saveBtn.setPreferredSize(new Dimension(0, 42));
        saveBtn.setBackground(new Color(212, 175, 55));
        saveBtn.setForeground(new Color(18, 24, 36));
        saveBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        saveBtn.setBorder(BorderFactory.createEmptyBorder());
        saveBtn.setFocusPainted(false);
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveBtn.addActionListener(e -> saveProfile());
        form.add(saveBtn, gbc);

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setBackground(new Color(18, 24, 36));
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(avatarPanel, BorderLayout.CENTER);

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(form, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JTextField addRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridy = row * 2;
        gbc.insets = new Insets(8, 0, 2, 0);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(new Color(212, 175, 55));
        panel.add(lbl, gbc);

        gbc.gridy = row * 2 + 1;
        gbc.insets = new Insets(2, 0, 4, 0);
        JTextField field = new JTextField(value);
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

    private void saveProfile() {
        String fullName = fullNameField.getText().trim();
        String email    = emailField.getText().trim();
        String phone    = phoneField.getText().trim();

        if (fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET full_name=?, email=?, phone=? WHERE id=?"
            );
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setInt(4, user.getId());
            ps.executeUpdate();

            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);

            JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void goBack() {
        dispose();
        parent.setVisible(true);
    }
}
