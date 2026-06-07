package examination.exam;

import examination.db.DatabaseManager;
import examination.models.Question;
import examination.models.User;
import examination.results.ResultFrame;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import java.util.Timer;

public class ExamFrame extends JFrame {

    private JFrame parent;
    private User user;
    private String subject;

    private List<Question> questions = new ArrayList<>();
    private String[] selectedAnswers;
    private int currentQuestion = 0;

    // Timer
    private int timeLeft = 600; // 10 minutes in seconds
    private Timer examTimer;

    // UI Components
    private JLabel timerLabel;
    private JLabel questionNumberLabel;
    private JLabel questionTextLabel;
    private JRadioButton optA, optB, optC, optD;
    private ButtonGroup buttonGroup;
    private JButton prevBtn, nextBtn, submitBtn;
    private JPanel questionNavPanel;

    public ExamFrame(JFrame parent, User user, String subject) {
        this.parent = parent;
        this.user = user;
        this.subject = subject;
        setTitle("Exam: " + subject);
        setSize(720, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        loadQuestions();
        if (!questions.isEmpty()) {
            selectedAnswers = new String[questions.size()];
            initUI();
            showQuestion(0);
            startTimer();
        }
    }

    private void loadQuestions() {
        try {
            Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM questions WHERE subject=? ORDER BY RANDOM() LIMIT 10"
            );
            ps.setString(1, subject);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                questions.add(new Question(
                    rs.getInt("id"),
                    rs.getString("subject"),
                    rs.getString("question_text"),
                    rs.getString("option_a"),
                    rs.getString("option_b"),
                    rs.getString("option_c"),
                    rs.getString("option_d"),
                    rs.getString("correct_answer")
                ));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading questions: " + ex.getMessage());
        }
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(18, 24, 36));

        // ===== TOP BAR =====
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(24, 32, 48));
        topBar.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel subjectLabel = new JLabel("📝  " + subject.toUpperCase() + " EXAM");
        subjectLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        subjectLabel.setForeground(new Color(212, 175, 55));

        timerLabel = new JLabel("⏱  10:00");
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        timerLabel.setForeground(new Color(100, 220, 130));

        JLabel userLabel = new JLabel(user.getFullName());
        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        userLabel.setForeground(new Color(150, 160, 180));

        JPanel rightNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightNav.setOpaque(false);
        rightNav.add(userLabel);
        rightNav.add(timerLabel);

        topBar.add(subjectLabel, BorderLayout.WEST);
        topBar.add(rightNav, BorderLayout.EAST);

        // ===== QUESTION NAVIGATOR =====
        questionNavPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        questionNavPanel.setBackground(new Color(22, 30, 46));
        questionNavPanel.setBorder(new EmptyBorder(8, 14, 8, 14));

        JLabel navLabel = new JLabel("Questions: ");
        navLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        navLabel.setForeground(new Color(150, 160, 180));
        questionNavPanel.add(navLabel);

        for (int i = 0; i < questions.size(); i++) {
            final int idx = i;
            JButton navBtn = new JButton(String.valueOf(i + 1));
            navBtn.setPreferredSize(new Dimension(32, 28));
            navBtn.setBackground(new Color(40, 50, 70));
            navBtn.setForeground(Color.WHITE);
            navBtn.setFont(new Font("SansSerif", Font.BOLD, 10));
            navBtn.setBorder(new LineBorder(new Color(60, 75, 100), 1));
            navBtn.setFocusPainted(false);
            navBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            navBtn.addActionListener(e -> {
                saveCurrentAnswer();
                showQuestion(idx);
            });
            questionNavPanel.add(navBtn);
        }

        // ===== QUESTION AREA =====
        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setBackground(new Color(22, 30, 46));
        questionPanel.setBorder(new EmptyBorder(24, 30, 20, 30));

        questionNumberLabel = new JLabel("Question 1 of " + questions.size());
        questionNumberLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        questionNumberLabel.setForeground(new Color(212, 175, 55));

        questionTextLabel = new JLabel();
        questionTextLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        questionTextLabel.setForeground(Color.WHITE);

        JPanel questionHeader = new JPanel(new GridLayout(2, 1, 0, 8));
        questionHeader.setOpaque(false);
        questionHeader.add(questionNumberLabel);
        questionHeader.add(questionTextLabel);

        // Options
        buttonGroup = new ButtonGroup();
        optA = createOption("A");
        optB = createOption("B");
        optC = createOption("C");
        optD = createOption("D");

        buttonGroup.add(optA);
        buttonGroup.add(optB);
        buttonGroup.add(optC);
        buttonGroup.add(optD);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsPanel.setOpaque(false);
        optionsPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        optionsPanel.add(optA);
        optionsPanel.add(optB);
        optionsPanel.add(optC);
        optionsPanel.add(optD);

        questionPanel.add(questionHeader, BorderLayout.NORTH);
        questionPanel.add(optionsPanel, BorderLayout.CENTER);

        // ===== BOTTOM BUTTONS =====
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(18, 24, 36));
        bottomPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        prevBtn = new JButton("◀  PREVIOUS");
        styleNavButton(prevBtn, new Color(40, 50, 70));
        prevBtn.addActionListener(e -> {
            saveCurrentAnswer();
            if (currentQuestion > 0) showQuestion(currentQuestion - 1);
        });

        nextBtn = new JButton("NEXT  ▶");
        styleNavButton(nextBtn, new Color(40, 60, 90));
        nextBtn.addActionListener(e -> {
            saveCurrentAnswer();
            if (currentQuestion < questions.size() - 1) showQuestion(currentQuestion + 1);
        });

        submitBtn = new JButton("SUBMIT EXAM");
        submitBtn.setPreferredSize(new Dimension(140, 40));
        submitBtn.setBackground(new Color(212, 175, 55));
        submitBtn.setForeground(new Color(18, 24, 36));
        submitBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        submitBtn.setBorder(BorderFactory.createEmptyBorder());
        submitBtn.setFocusPainted(false);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.addActionListener(e -> {
            saveCurrentAnswer();
            confirmSubmit();
        });

        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftBtns.setOpaque(false);
        leftBtns.add(prevBtn);
        leftBtns.add(nextBtn);

        bottomPanel.add(leftBtns, BorderLayout.WEST);
        bottomPanel.add(submitBtn, BorderLayout.EAST);

        // ASSEMBLE
        JPanel centerSection = new JPanel(new BorderLayout());
        centerSection.setBackground(new Color(18, 24, 36));
        centerSection.add(questionNavPanel, BorderLayout.NORTH);
        centerSection.add(questionPanel, BorderLayout.CENTER);

        mainPanel.add(topBar, BorderLayout.NORTH);
        mainPanel.add(centerSection, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JRadioButton createOption(String letter) {
        JRadioButton rb = new JRadioButton();
        rb.setBackground(new Color(30, 40, 60));
        rb.setForeground(Color.WHITE);
        rb.setFont(new Font("SansSerif", Font.PLAIN, 14));
        rb.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(60, 75, 100), 1),
            new EmptyBorder(10, 14, 10, 14)
        ));
        rb.setFocusPainted(false);
        rb.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rb.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!rb.isSelected()) rb.setBackground(new Color(40, 55, 80));
            }
            public void mouseExited(MouseEvent e) {
                if (!rb.isSelected()) rb.setBackground(new Color(30, 40, 60));
            }
        });
        rb.addActionListener(e -> {
            optA.setBackground(new Color(30, 40, 60));
            optB.setBackground(new Color(30, 40, 60));
            optC.setBackground(new Color(30, 40, 60));
            optD.setBackground(new Color(30, 40, 60));
            rb.setBackground(new Color(40, 70, 50));
            updateNavButton();
        });
        return rb;
    }

    private void styleNavButton(JButton btn, Color bg) {
        btn.setPreferredSize(new Dimension(120, 40));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(new LineBorder(new Color(80, 100, 130), 1));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void showQuestion(int index) {
        currentQuestion = index;
        Question q = questions.get(index);

        questionNumberLabel.setText("Question " + (index + 1) + " of " + questions.size());
        questionTextLabel.setText("<html><body style='width:560px'>" + q.getQuestionText() + "</body></html>");

        optA.setText("  A.  " + q.getOptionA());
        optB.setText("  B.  " + q.getOptionB());
        optC.setText("  C.  " + q.getOptionC());
        optD.setText("  D.  " + q.getOptionD());

        buttonGroup.clearSelection();
        optA.setBackground(new Color(30, 40, 60));
        optB.setBackground(new Color(30, 40, 60));
        optC.setBackground(new Color(30, 40, 60));
        optD.setBackground(new Color(30, 40, 60));

        // Restore saved answer
        String saved = selectedAnswers[index];
        if (saved != null) {
            switch (saved) {
                case "A": optA.setSelected(true); optA.setBackground(new Color(40, 70, 50)); break;
                case "B": optB.setSelected(true); optB.setBackground(new Color(40, 70, 50)); break;
                case "C": optC.setSelected(true); optC.setBackground(new Color(40, 70, 50)); break;
                case "D": optD.setSelected(true); optD.setBackground(new Color(40, 70, 50)); break;
            }
        }

        prevBtn.setEnabled(index > 0);
        nextBtn.setEnabled(index < questions.size() - 1);
        refreshNavPanel();
    }

    private void saveCurrentAnswer() {
        if (optA.isSelected()) selectedAnswers[currentQuestion] = "A";
        else if (optB.isSelected()) selectedAnswers[currentQuestion] = "B";
        else if (optC.isSelected()) selectedAnswers[currentQuestion] = "C";
        else if (optD.isSelected()) selectedAnswers[currentQuestion] = "D";
    }

    private void updateNavButton() {
        refreshNavPanel();
    }

    private void refreshNavPanel() {
        Component[] comps = questionNavPanel.getComponents();
        int btnIndex = 0;
        for (Component c : comps) {
            if (c instanceof JButton) {
                JButton btn = (JButton) c;
                int qi = btnIndex;
                if (qi == currentQuestion) {
                    btn.setBackground(new Color(212, 175, 55));
                    btn.setForeground(new Color(18, 24, 36));
                } else if (selectedAnswers[qi] != null) {
                    btn.setBackground(new Color(40, 70, 50));
                    btn.setForeground(Color.WHITE);
                } else {
                    btn.setBackground(new Color(40, 50, 70));
                    btn.setForeground(Color.WHITE);
                }
                btnIndex++;
            }
        }
    }

    private void startTimer() {
        examTimer = new Timer();
        examTimer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                timeLeft--;
                SwingUtilities.invokeLater(() -> updateTimerDisplay());
                if (timeLeft <= 0) {
                    examTimer.cancel();
                    SwingUtilities.invokeLater(() -> autoSubmit());
                }
            }
        }, 1000, 1000);
    }

    private void updateTimerDisplay() {
        int mins = timeLeft / 60;
        int secs = timeLeft % 60;
        timerLabel.setText(String.format("⏱  %02d:%02d", mins, secs));
        if (timeLeft <= 60) {
            timerLabel.setForeground(new Color(220, 80, 80));
        } else if (timeLeft <= 180) {
            timerLabel.setForeground(new Color(220, 160, 50));
        }
    }

    private void autoSubmit() {
        saveCurrentAnswer();
        JOptionPane.showMessageDialog(this, "⏰ Time's Up! Exam is being submitted automatically.", "Time Over", JOptionPane.WARNING_MESSAGE);
        submitExam();
    }

    private void confirmSubmit() {
        long answered = Arrays.stream(selectedAnswers).filter(a -> a != null).count();
        int unanswered = questions.size() - (int) answered;

        String msg = "You have answered " + answered + " out of " + questions.size() + " questions.\n";
        if (unanswered > 0) msg += unanswered + " question(s) are unanswered.\n";
        msg += "\nAre you sure you want to submit?";

        int choice = JOptionPane.showConfirmDialog(this, msg, "Confirm Submit", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            if (examTimer != null) examTimer.cancel();
            submitExam();
        }
    }

    private void submitExam() {
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getCorrectAnswer().equals(selectedAnswers[i])) {
                score++;
            }
        }

        // Save result to database
        try {
            Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO results (user_id, subject, score, total, exam_date) VALUES (?,?,?,?,datetime('now','localtime'))"
            );
            ps.setInt(1, user.getId());
            ps.setString(2, subject);
            ps.setInt(3, score);
            ps.setInt(4, questions.size());
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Could not save result: " + ex.getMessage());
        }

        dispose();
        new ResultFrame(parent, user, subject, score, questions.size(), questions, selectedAnswers).setVisible(true);
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to exit?\nYour exam progress will be lost!",
            "Exit Exam", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            if (examTimer != null) examTimer.cancel();
            dispose();
            parent.setVisible(true);
        }
    }
}
