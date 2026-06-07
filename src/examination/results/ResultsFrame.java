package examination.results;

import examination.db.DatabaseManager;
import examination.models.User;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class ResultsFrame extends JFrame {

    private JFrame parent;
    private User user;

    public ResultsFrame(JFrame parent, User user) {
        this.parent = parent;
        this.user = user;
        setTitle("My Results");
        setSize(620, 520);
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
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JButton backBtn = new JButton("← BACK");
        backBtn.setBackground(new Color(18, 24, 36));
        backBtn.setForeground(new Color(212, 175, 55));
        backBtn.setBorder(new LineBorder(new Color(212, 175, 55), 1));
        backBtn.setFocusPainted(false);
        backBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> goBack());

        JLabel title = new JLabel("MY EXAM RESULTS");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(new Color(212, 175, 55));

        header.add(backBtn, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        // Table
        String[] columns = {"#", "Subject", "Score", "Total", "Percentage", "Grade", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable table = new JTable(model);
        table.setBackground(new Color(22, 30, 46));
        table.setForeground(Color.WHITE);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setGridColor(new Color(40, 52, 70));
        table.setSelectionBackground(new Color(40, 70, 90));
        table.setSelectionForeground(Color.WHITE);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setBackground(new Color(30, 40, 60));
        tableHeader.setForeground(new Color(212, 175, 55));
        tableHeader.setFont(new Font("SansSerif", Font.BOLD, 12));
        tableHeader.setBorder(new LineBorder(new Color(40, 55, 80), 1));

        // Column widths
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        table.getColumnModel().getColumn(2).setMaxWidth(60);
        table.getColumnModel().getColumn(3).setMaxWidth(60);
        table.getColumnModel().getColumn(4).setMaxWidth(90);
        table.getColumnModel().getColumn(5).setMaxWidth(60);

        // Center align columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < columns.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        loadResults(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(18, 24, 36));
        scrollPane.getViewport().setBackground(new Color(22, 30, 46));

        // Stats Panel
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 12));
        statsPanel.setBackground(new Color(14, 18, 28));
        loadStats(statsPanel, model);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(statsPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadResults(DefaultTableModel model) {
        try {
            Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM results WHERE user_id=? ORDER BY id DESC"
            );
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();
            int row = 1;
            while (rs.next()) {
                int score = rs.getInt("score");
                int total = rs.getInt("total");
                double pct = (double) score / total * 100;
                String grade = getGrade(pct);
                model.addRow(new Object[]{
                    row++,
                    rs.getString("subject"),
                    score,
                    total,
                    String.format("%.1f%%", pct),
                    grade,
                    rs.getString("exam_date")
                });
            }
        } catch (SQLException ex) {
            System.err.println("Error loading results: " + ex.getMessage());
        }
    }

    private void loadStats(JPanel statsPanel, DefaultTableModel model) {
        int totalExams = model.getRowCount();
        if (totalExams == 0) {
            JLabel noData = new JLabel("No exams taken yet. Start your first exam!");
            noData.setFont(new Font("SansSerif", Font.ITALIC, 12));
            noData.setForeground(new Color(130, 140, 160));
            statsPanel.add(noData);
            return;
        }

        double totalPct = 0;
        for (int i = 0; i < totalExams; i++) {
            String pctStr = (String) model.getValueAt(i, 4);
            totalPct += Double.parseDouble(pctStr.replace("%", ""));
        }
        double avgPct = totalPct / totalExams;

        addStatLabel(statsPanel, "Total Exams", String.valueOf(totalExams));
        addStatLabel(statsPanel, "Average Score", String.format("%.1f%%", avgPct));
    }

    private void addStatLabel(JPanel panel, String label, String value) {
        JPanel box = new JPanel(new GridLayout(2, 1, 0, 2));
        box.setOpaque(false);

        JLabel l = new JLabel(label, SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.PLAIN, 10));
        l.setForeground(new Color(130, 140, 160));

        JLabel v = new JLabel(value, SwingConstants.CENTER);
        v.setFont(new Font("SansSerif", Font.BOLD, 16));
        v.setForeground(new Color(212, 175, 55));

        box.add(l);
        box.add(v);
        panel.add(box);
    }

    private String getGrade(double pct) {
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 50) return "D";
        return "F";
    }

    private void goBack() {
        dispose();
        parent.setVisible(true);
    }
}
