package examination.exam;

import examination.models.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class SubjectSelectionFrame extends JFrame {

    private JFrame parent;
    private User user;

    public SubjectSelectionFrame(JFrame parent, User user) {
        this.parent = parent;
        this.user = user;
        setTitle("Select Subject");
        setSize(520, 520);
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

        JLabel title = new JLabel("SELECT SUBJECT");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(new Color(212, 175, 55));

        header.add(backBtn, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        // Info
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(new Color(22, 30, 46));
        infoPanel.setBorder(new EmptyBorder(14, 24, 14, 24));
        JLabel info = new JLabel("📋  Each exam has 10 MCQs  |  ⏱ Time Limit: 10 Minutes  |  Auto-submit on timeout");
        info.setFont(new Font("SansSerif", Font.PLAIN, 12));
        info.setForeground(new Color(160, 170, 190));
        infoPanel.add(info);

        // Subject Cards
        JPanel cardsPanel = new JPanel(new GridLayout(3, 1, 0, 16));
        cardsPanel.setBackground(new Color(18, 24, 36));
        cardsPanel.setBorder(new EmptyBorder(28, 40, 28, 40));

        cardsPanel.add(createSubjectCard("☕  Java Programming",
            "OOP, JVM, Data Types, Collections, Exception Handling",
            new Color(40, 60, 90), "Java"));

        cardsPanel.add(createSubjectCard("🐍  Python Programming",
            "Syntax, Lists, Functions, Modules, File Handling",
            new Color(40, 70, 50), "Python"));

        cardsPanel.add(createSubjectCard("💻  General Computer Science",
            "Hardware, Networking, OS, Protocols, Binary Systems",
            new Color(70, 45, 30), "General"));

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setBackground(new Color(18, 24, 36));
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(infoPanel, BorderLayout.CENTER);

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(cardsPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createSubjectCard(String title, String desc, Color bgColor, String subject) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bgColor);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(255, 255, 255, 25), 1),
            new EmptyBorder(16, 20, 16, 20)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        titleLabel.setForeground(new Color(212, 175, 55));

        JLabel descLabel = new JLabel(desc);
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        descLabel.setForeground(new Color(180, 190, 210));

        JLabel startLabel = new JLabel("START →");
        startLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        startLabel.setForeground(new Color(212, 175, 55));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(descLabel);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(startLabel, BorderLayout.EAST);

        Color hoverBg = bgColor.darker();
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { card.setBackground(hoverBg); }
            public void mouseExited(MouseEvent e)  { card.setBackground(bgColor); }
            public void mouseClicked(MouseEvent e) { startExam(subject); }
        });

        return card;
    }

    private void startExam(String subject) {
        int choice = JOptionPane.showConfirmDialog(this,
            "Start exam for: " + subject + "\n\n" +
            "• 10 Questions\n• 10 Minutes Timer\n• Auto-submit on timeout\n\nAre you ready?",
            "Confirm Start", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new ExamFrame(parent, user, subject).setVisible(true);
        }
    }

    private void goBack() {
        dispose();
        parent.setVisible(true);
    }
}
