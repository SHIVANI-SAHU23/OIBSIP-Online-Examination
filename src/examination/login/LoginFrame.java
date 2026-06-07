package examination.login;

import examination.db.DatabaseManager;
import examination.exam.SubjectSelectionFrame;
import examination.models.User;
import examination.profile.ProfileFrame;
import examination.utils.SessionManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;

    public LoginFrame() {
        setTitle("Online Examination System — Login");
        setSize(480, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        // Main panel with dark background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(18, 24, 36));

        // TOP HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(24, 32, 48));
        headerPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel("ONLINE EXAMINATION", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(new Color(212, 175, 55));
        

        JLabel subtitleLabel = new JLabel("SYSTEM", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(160, 160, 180));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerPanel.add(titleBox, BorderLayout.CENTER);

        // FORM PANEL
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(18, 24, 36));
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        userLabel.setForeground(new Color(212, 175, 55));
        formPanel.add(userLabel, gbc);

        gbc.gridy = 1;
        usernameField = createStyledTextField("Enter username...");
        formPanel.add(usernameField, gbc);

        // Password
        gbc.gridy = 2;
        gbc.insets = new Insets(16, 0, 8, 0);
        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        passLabel.setForeground(new Color(212, 175, 55));
        formPanel.add(passLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(8, 0, 8, 0);
        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(0, 42));
        passwordField.setBackground(new Color(30, 40, 60));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(new Color(212, 175, 55));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(60, 75, 100), 1),
            new EmptyBorder(5, 12, 5, 12)
        ));
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        formPanel.add(passwordField, gbc);

        // LOGIN BUTTON
        gbc.gridy = 4;
        gbc.insets = new Insets(24, 0, 8, 0);
        loginButton = createGoldButton("LOGIN");
        loginButton.addActionListener(e -> handleLogin());
        formPanel.add(loginButton, gbc);

        // REGISTER BUTTON
        gbc.gridy = 5;
        gbc.insets = new Insets(8, 0, 8, 0);
        registerButton = createOutlineButton("NEW USER? REGISTER");
        registerButton.addActionListener(e -> openRegister());
        formPanel.add(registerButton, gbc);

        // DIVIDER
        gbc.gridy = 6;
        gbc.insets = new Insets(20, 0, 0, 0);
        JLabel hint = new JLabel("Default: shivani / shivani123", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(new Color(100, 110, 130));
        formPanel.add(hint, gbc);

        // FOOTER
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(14, 18, 28));
        footerPanel.setBorder(new EmptyBorder(12, 0, 12, 0));
        JLabel footer = new JLabel("© OIBSIP Internship — Shivani Sahu (SHIVANI-SAHU23)");
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setForeground(new Color(80, 90, 110));
        footerPanel.add(footer);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Enter key on password
        passwordField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin();
            }
        });
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(0, 42));
        field.setBackground(new Color(30, 40, 60));
        field.setForeground(Color.WHITE);
        field.setCaretColor(new Color(212, 175, 55));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(60, 75, 100), 1),
            new EmptyBorder(5, 12, 5, 12)
        ));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return field;
    }

    private JButton createGoldButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(0, 44));
        btn.setBackground(new Color(212, 175, 55));
        btn.setForeground(new Color(18, 24, 36));
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(240, 200, 80)); }
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(212, 175, 55)); }
        });
        return btn;
    }

    private JButton createOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(0, 44));
        btn.setBackground(new Color(18, 24, 36));
        btn.setForeground(new Color(212, 175, 55));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(new LineBorder(new Color(212, 175, 55), 1));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(30, 38, 55));
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(18, 24, 36));
            }
        });
        return btn;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password.");
            return;
        }

        try {
            Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM users WHERE username=? AND password=?"
            );
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("role")
                );
                SessionManager.setCurrentUser(user);
                dispose();
                new DashboardFrame(user).setVisible(true);
            } else {
                showError("Invalid username or password!");
                passwordField.setText("");
            }
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void openRegister() {
        new RegisterFrame(this).setVisible(true);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Login Error", JOptionPane.ERROR_MESSAGE);
    }
}
