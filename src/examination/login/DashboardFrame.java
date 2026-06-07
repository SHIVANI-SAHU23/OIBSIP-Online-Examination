package examination.login;

import examination.exam.SubjectSelectionFrame;
import examination.models.User;
import examination.profile.ProfileFrame;
import examination.results.ResultsFrame;
import examination.utils.SessionManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class DashboardFrame extends JFrame {

    private User user;

    public DashboardFrame(User user) {
        this.user = user;
        setTitle("Online Examination System — Dashboard");
        setSize(580, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(18, 24, 36));

        // TOP NAV
        JPanel navPanel = new JPanel(new BorderLayout());
        navPanel.setBackground(new Color(24, 32, 48));
        navPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel logoLabel = new JLabel("ONLINE EXAMINATION");
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        logoLabel.setForeground(new Color(212, 175, 55));

        JButton logoutBtn = new JButton("LOGOUT");
        logoutBtn.setBackground(new Color(180, 50, 50));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        logoutBtn.setBorder(new EmptyBorder(6, 16, 6, 16));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> handleLogout());

        navPanel.add(logoLabel, BorderLayout.WEST);
        navPanel.add(logoutBtn, BorderLayout.EAST);

        // WELCOME SECTION
        JPanel welcomePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        welcomePanel.setBackground(new Color(22, 30, 46));
        welcomePanel.setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel welcomeLabel = new JLabel("Welcome back, " + user.getFullName() + "!");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        welcomeLabel.setForeground(Color.WHITE);

        JLabel roleLabel = new JLabel("Role: " + user.getRole().toUpperCase() + "   |   Username: " + user.getUsername());
        roleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        roleLabel.setForeground(new Color(150, 160, 180));

        welcomePanel.add(welcomeLabel);
        welcomePanel.add(roleLabel);

        // MENU CARDS
        JPanel menuPanel = new JPanel(new GridLayout(2, 2, 16, 16));
        menuPanel.setBackground(new Color(18, 24, 36));
        menuPanel.setBorder(new EmptyBorder(28, 28, 28, 28));

        menuPanel.add(createMenuCard("START EXAM", "Select subject & start MCQ exam", "📝",
            new Color(40, 80, 60), e -> openExam()));

        menuPanel.add(createMenuCard("MY PROFILE", "View & update profile details", "👤",
            new Color(40, 50, 80), e -> openProfile()));

        menuPanel.add(createMenuCard("MY RESULTS", "View previous exam results", "📊",
            new Color(70, 50, 30), e -> openResults()));

        menuPanel.add(createMenuCard("CHANGE PASSWORD", "Update your account password", "🔒",
            new Color(60, 30, 60), e -> openChangePassword()));

        // BOTTOM PANEL
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(14, 18, 28));
        bottomPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel footerText = new JLabel("OIBSIP Internship — Java Programming Track | Shivani Sahu (SHIVANI-SAHU23)");
        footerText.setFont(new Font("SansSerif", Font.PLAIN, 10));
        footerText.setForeground(new Color(80, 90, 110));
        footerText.setHorizontalAlignment(SwingConstants.CENTER);
        bottomPanel.add(footerText, BorderLayout.CENTER);

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setBackground(new Color(18, 24, 36));
        topSection.add(navPanel, BorderLayout.NORTH);
        topSection.add(welcomePanel, BorderLayout.CENTER);

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(menuPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createMenuCard(String title, String desc, String icon,
                                   Color bgColor, ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bgColor);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(255, 255, 255, 30), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 32));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setForeground(new Color(212, 175, 55));

        JLabel descLabel = new JLabel("<html><body style='width:120px'>" + desc + "</body></html>");
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        descLabel.setForeground(new Color(180, 190, 210));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(descLabel);

        card.add(iconLabel, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);

        // Hover effect
        Color darkerBg = bgColor.darker();
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(darkerBg);
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(bgColor);
            }
            public void mouseClicked(MouseEvent e) {
                action.actionPerformed(new ActionEvent(card, ActionEvent.ACTION_PERFORMED, "click"));
            }
        });

        return card;
    }

    private void openExam() {
        new SubjectSelectionFrame(this, user).setVisible(true);
        setVisible(false);
    }

    private void openProfile() {
        new ProfileFrame(this, user).setVisible(true);
        setVisible(false);
    }

    private void openResults() {
        new ResultsFrame(this, user).setVisible(true);
        setVisible(false);
    }

    private void openChangePassword() {
        new ChangePasswordFrame(this, user).setVisible(true);
    }

    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
