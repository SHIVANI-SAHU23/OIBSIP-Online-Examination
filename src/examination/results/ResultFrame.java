package examination.results;

import examination.models.Question;
import examination.models.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class ResultFrame extends JFrame {

    private JFrame parent;
    private User user;
    private String subject;
    private int score, total;
    private List<Question> questions;
    private String[] selectedAnswers;

    public ResultFrame(JFrame parent, User user, String subject,
                       int score, int total,
                       List<Question> questions, String[] selectedAnswers) {
        this.parent = parent;
        this.user = user;
        this.subject = subject;
        this.score = score;
        this.total = total;
        this.questions = questions;
        this.selectedAnswers = selectedAnswers;

        setTitle("Exam Result — " + subject);
        setSize(680, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(18, 24, 36));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(24, 32, 48));
        header.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("EXAM RESULT — " + subject.toUpperCase());
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(new Color(212, 175, 55));
        header.add(title, BorderLayout.CENTER);

        // Score Panel
        double percentage = (double) score / total * 100;
        String grade = getGrade(percentage);
        Color gradeColor = getGradeColor(percentage);

        JPanel scorePanel = new JPanel(new GridLayout(1, 3, 0, 0));
        scorePanel.setBackground(new Color(22, 30, 46));
        scorePanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        scorePanel.add(createScoreBox("SCORE", score + " / " + total, new Color(212, 175, 55)));
        scorePanel.add(createScoreBox("PERCENTAGE", String.format("%.1f%%", percentage), gradeColor));
        scorePanel.add(createScoreBox("GRADE", grade, gradeColor));

        // Review Table
        JPanel reviewHeader = new JPanel(new BorderLayout());
        reviewHeader.setBackground(new Color(24, 32, 48));
        reviewHeader.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel reviewTitle = new JLabel("ANSWER REVIEW");
        reviewTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        reviewTitle.setForeground(new Color(212, 175, 55));
        reviewHeader.add(reviewTitle);

        // Scrollable review
        JPanel reviewPanel = new JPanel();
        reviewPanel.setLayout(new BoxLayout(reviewPanel, BoxLayout.Y_AXIS));
        reviewPanel.setBackground(new Color(18, 24, 36));

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String selected = selectedAnswers[i];
            String correct = q.getCorrectAnswer();
            boolean isCorrect = correct.equals(selected);
            reviewPanel.add(createReviewRow(i + 1, q, selected, isCorrect));
            reviewPanel.add(Box.createVerticalStrut(4));
        }

        JScrollPane scrollPane = new JScrollPane(reviewPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(new Color(18, 24, 36));

        // Bottom buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 14));
        bottomPanel.setBackground(new Color(18, 24, 36));

        JButton backBtn = new JButton("BACK TO DASHBOARD");
        backBtn.setPreferredSize(new Dimension(180, 40));
        backBtn.setBackground(new Color(212, 175, 55));
        backBtn.setForeground(new Color(18, 24, 36));
        backBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        backBtn.setBorder(BorderFactory.createEmptyBorder());
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> goToDashboard());

        JButton retryBtn = new JButton("RETAKE EXAM");
        retryBtn.setPreferredSize(new Dimension(140, 40));
        retryBtn.setBackground(new Color(40, 55, 80));
        retryBtn.setForeground(Color.WHITE);
        retryBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        retryBtn.setBorder(new LineBorder(new Color(80, 100, 130), 1));
        retryBtn.setFocusPainted(false);
        retryBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        retryBtn.addActionListener(e -> {
            dispose();
            new examination.exam.SubjectSelectionFrame(parent, user).setVisible(true);
        });

        bottomPanel.add(retryBtn);
        bottomPanel.add(backBtn);

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setBackground(new Color(18, 24, 36));
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(scorePanel, BorderLayout.CENTER);
        topSection.add(reviewHeader, BorderLayout.SOUTH);

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createScoreBox(String label, String value, Color valueColor) {
        JPanel box = new JPanel(new GridLayout(2, 1, 0, 4));
        box.setBackground(new Color(22, 30, 46));
        box.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(new Color(130, 140, 160));

        JLabel val = new JLabel(value, SwingConstants.CENTER);
        val.setFont(new Font("SansSerif", Font.BOLD, 22));
        val.setForeground(valueColor);

        box.add(lbl);
        box.add(val);
        return box;
    }

    private JPanel createReviewRow(int num, Question q, String selected, boolean isCorrect) {
        JPanel row = new JPanel(new BorderLayout());
        Color rowBg = isCorrect ? new Color(28, 48, 34) : new Color(50, 24, 24);
        row.setBackground(rowBg);
        row.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(isCorrect ? new Color(50, 100, 60) : new Color(100, 50, 50), 1),
            new EmptyBorder(10, 16, 10, 16)
        ));

        String icon = isCorrect ? "✔" : "✘";
        Color iconColor = isCorrect ? new Color(80, 200, 100) : new Color(220, 80, 80);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        iconLabel.setForeground(iconColor);
        iconLabel.setPreferredSize(new Dimension(28, 0));

        JPanel textArea = new JPanel(new GridLayout(3, 1, 0, 3));
        textArea.setOpaque(false);

        JLabel qLabel = new JLabel("<html><b>Q" + num + ".</b> " + q.getQuestionText() + "</html>");
        qLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        qLabel.setForeground(Color.WHITE);

        String selectedText = selected == null ? "Not Answered" : getOptionText(q, selected);
        JLabel yourAns = new JLabel("Your Answer: " + (selected == null ? "—" : selected + ". " + selectedText));
        yourAns.setFont(new Font("SansSerif", Font.PLAIN, 11));
        yourAns.setForeground(isCorrect ? new Color(100, 200, 120) : new Color(220, 100, 100));

        JLabel correctAns = new JLabel("Correct Answer: " + q.getCorrectAnswer() + ". " + getOptionText(q, q.getCorrectAnswer()));
        correctAns.setFont(new Font("SansSerif", Font.BOLD, 11));
        correctAns.setForeground(new Color(180, 210, 140));

        textArea.add(qLabel);
        textArea.add(yourAns);
        if (!isCorrect) textArea.add(correctAns);

        row.add(iconLabel, BorderLayout.WEST);
        row.add(textArea, BorderLayout.CENTER);
        return row;
    }

    private String getOptionText(Question q, String ans) {
        switch (ans) {
            case "A": return q.getOptionA();
            case "B": return q.getOptionB();
            case "C": return q.getOptionC();
            case "D": return q.getOptionD();
            default: return "";
        }
    }

    private String getGrade(double pct) {
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 50) return "D";
        return "F";
    }

    private Color getGradeColor(double pct) {
        if (pct >= 70) return new Color(80, 200, 100);
        if (pct >= 50) return new Color(220, 160, 50);
        return new Color(220, 80, 80);
    }

    private void goToDashboard() {
        dispose();
        parent.setVisible(true);
    }
}
