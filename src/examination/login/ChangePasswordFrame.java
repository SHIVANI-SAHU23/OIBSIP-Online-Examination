package examination.login;

import examination.db.DatabaseManager;
import examination.models.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;

public class ChangePasswordFrame extends JDialog {

    private User user;
    private JPasswordField currentPassField, newPassField, confirmPassField;

    public ChangePasswordFrame(JFrame parent, User user) {
        super(parent, "Change Password", true);
        this.user = user;
        setSize(400, 400);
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
        JLabel title = new JLabel("CHANGE PASSWORD");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(new Color(212, 175, 55));
        header.add(title);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(18, 24, 36));
        form.setBorder(new EmptyBorder(30, 40, 30, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        currentPassField  = addPassRow(form, gbc, 0, "CURRENT PASSWORD");
        newPassField      = addPassRow(form, gbc, 1, "NEW PASSWORD");
        confirmPassField  = addPassRow(form, gbc, 2, "CONFIRM NEW PASSWORD");

        gbc.gridy = 6;
        gbc.insets = new Insets(20, 0, 5, 0);
        JButton updateBtn = new JButton("UPDATE PASSWORD");
        updateBtn.setPreferredSize(new Dimension(0, 42));
        updateBtn.setBackground(new Color(212, 175, 55));
        updateBtn.setForeground(new Color(18, 24, 36));
        updateBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        updateBtn.setBorder(BorderFactory.createEmptyBorder());
        updateBtn.setFocusPainted(false);
        updateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        updateBtn.addActionListener(e -> handleUpdate());
        form.add(updateBtn, gbc);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(form, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPasswordField addPassRow(JPanel panel, GridBagConstraints gbc, int row, String label) {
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

    private void handleUpdate() {
        String current = new String(currentPassField.getPassword());
        String newPass  = new String(newPassField.getPassword());
        String confirm  = new String(confirmPassField.getPassword());

        if (!current.equals(user.getPassword())) {
            JOptionPane.showMessageDialog(this, "Current password is incorrect!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(this, "New password must be at least 6 characters!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!newPass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "New passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET password=? WHERE id=?"
            );
            ps.setString(1, newPass);
            ps.setInt(2, user.getId());
            ps.executeUpdate();

            user.setPassword(newPass);
            JOptionPane.showMessageDialog(this, "Password updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
