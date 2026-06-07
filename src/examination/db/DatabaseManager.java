package examination.db;

import java.sql.*;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:h2:./exam_system;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1";
    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL, "sa", "");
        }
        return connection;
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "password VARCHAR(100) NOT NULL," +
                "full_name VARCHAR(100) NOT NULL," +
                "email VARCHAR(100)," +
                "phone VARCHAR(20)," +
                "role VARCHAR(20) DEFAULT 'student'" +
                ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS questions (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "subject VARCHAR(50) NOT NULL," +
                "question_text VARCHAR(500) NOT NULL," +
                "option_a VARCHAR(200) NOT NULL," +
                "option_b VARCHAR(200) NOT NULL," +
                "option_c VARCHAR(200) NOT NULL," +
                "option_d VARCHAR(200) NOT NULL," +
                "correct_answer VARCHAR(5) NOT NULL" +
                ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS results (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "user_id INT," +
                "subject VARCHAR(50)," +
                "score INT," +
                "total INT," +
                "exam_date VARCHAR(50)" +
                ")");

            // Insert default users only if not exist
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            rs.next();
            if (rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO users (username,password,full_name,email,role) VALUES ('admin','admin123','Administrator','admin@exam.com','admin')");
                stmt.execute("INSERT INTO users (username,password,full_name,email,role) VALUES ('shivani','shivani123','Shivani Sahu','shivani@exam.com','student')");
            }

            // Insert questions only if not exist
            ResultSet qrs = stmt.executeQuery("SELECT COUNT(*) FROM questions");
            qrs.next();
            if (qrs.getInt(1) == 0) {
                insertAllQuestions(conn);
            }

            System.out.println("[DB] Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("[DB] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void insertAllQuestions(Connection conn) throws SQLException {
        String sql = "INSERT INTO questions (subject,question_text,option_a,option_b,option_c,option_d,correct_answer) VALUES (?,?,?,?,?,?,?)";
        PreparedStatement ps = conn.prepareStatement(sql);

        Object[][] questions = {
            // JAVA
            {"Java","Which keyword is used to inherit a class in Java?","implement","extends","inherits","super","B"},
            {"Java","What is the size of int data type in Java?","2 bytes","4 bytes","8 bytes","16 bytes","B"},
            {"Java","Which method is the entry point of a Java program?","start()","run()","main()","init()","C"},
            {"Java","Which of these is NOT a Java primitive type?","int","boolean","String","double","C"},
            {"Java","What does JVM stand for?","Java Variable Machine","Java Virtual Machine","Java Verified Module","Java Visual Manager","B"},
            {"Java","Which class is the parent of all classes in Java?","String","System","Object","Class","C"},
            {"Java","What keyword is used to handle exceptions in Java?","try-catch","if-else","switch","loop","A"},
            {"Java","Which keyword is used to create an object in Java?","create","make","new","object","C"},
            {"Java","What does OOP stand for?","Object Oriented Programming","Only One Program","Output Oriented Program","Object Order Protocol","A"},
            {"Java","Which access modifier makes a member visible everywhere?","private","protected","default","public","D"},
            // PYTHON
            {"Python","Which symbol is used for single line comment in Python?","//","/* */","#","--","C"},
            {"Python","Which function returns the length of a list?","size()","length()","len()","count()","C"},
            {"Python","How do you define a function in Python?","function myFunc():","def myFunc():","func myFunc():","void myFunc():","B"},
            {"Python","How do you create a dictionary in Python?","[]","()","{}","<>","C"},
            {"Python","What keyword is used to import a module in Python?","include","import","require","use","B"},
            {"Python","Which of these is immutable in Python?","list","dict","tuple","set","C"},
            {"Python","What is the result of 10 // 3 in Python?","3.33","3","4","1","B"},
            {"Python","Which keyword is used for loops in Python?","foreach","loop","for","iterate","C"},
            {"Python","What does pip stand for?","Python Internet Package","Pip Installs Packages","Python Index Package","Package Install Python","B"},
            {"Python","What is the output of type([]) in Python?","<class dict>","<class tuple>","<class set>","<class list>","D"},
            // GENERAL
            {"General","What does CPU stand for?","Central Processing Unit","Computer Personal Unit","Central Program Utility","Core Processing Unit","A"},
            {"General","Which is the fastest memory in a computer?","RAM","ROM","Cache","Hard Disk","C"},
            {"General","HTML stands for?","Hyper Text Markup Language","High Text Markup Language","Hyper Transfer Markup Link","Home Tool Markup Language","A"},
            {"General","Which protocol is used to send emails?","FTP","SMTP","HTTP","TCP","B"},
            {"General","What is the binary representation of decimal 10?","1010","1001","1100","1011","A"},
            {"General","Which company originally developed Java?","Microsoft","Apple","Sun Microsystems","IBM","C"},
            {"General","What does URL stand for?","Uniform Resource Locator","Universal Remote Link","Unified Resource Layer","Uniform Router Language","A"},
            {"General","Which of these is an operating system?","Python","Linux","Oracle","HTML","B"},
            {"General","What does RAM stand for?","Read Access Memory","Random Access Memory","Read And Modify","Runtime Access Module","B"},
            {"General","How many bits are in 1 byte?","4","16","32","8","D"},
        };

        for (Object[] q : questions) {
            ps.setString(1, (String) q[0]);
            ps.setString(2, (String) q[1]);
            ps.setString(3, (String) q[2]);
            ps.setString(4, (String) q[3]);
            ps.setString(5, (String) q[4]);
            ps.setString(6, (String) q[5]);
            ps.setString(7, (String) q[6]);
            ps.executeUpdate();
        }
        ps.close();
        System.out.println("[DB] Questions inserted successfully.");
    }
}
