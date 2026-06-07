# 💻 Online Examination System — OIBSIP Task 3

## 📋 Project Description

A complete **Online Examination System** built in **Java Swing** with **H2 embedded database** as part of OIBSIP Internship Program. Students can login, take timed MCQ exams, update their profile, change password, and view their results.

---

## 🧩 Features / Functionalities

### 🔐 Login & Authentication
- Secure login with username & password
- New user registration
- Session management

### 👤 Profile Management
- View and update Full Name, Email, Phone
- Change password with current password verification

### 📝 Online MCQ Exam
- Choose from 3 subjects: **Java**, **Python**, **General CS**
- 10 random questions per exam
- Real-time **countdown timer (10 minutes)**
- **Auto-submit** when time expires
- Question navigator panel
- Answered questions highlighted in green

### 📊 Results & Review
- Instant score with Grade (A+, A, B, C, D, F)
- Full answer review with correct answers
- Complete exam history in database

### 🚪 Logout
- Confirm-before-logout dialog

---

## 🛠️ Technologies Used

- Java Swing / AWT (GUI)
- H2 Embedded Database (Pure Java — no external install needed)
- JDBC

---

## 📁 Project Structure

```
OnlineExamination/
├── OnlineExamination.jar     ← Double-click to run!
├── RUN_ME.bat                ← Or run this on Windows
├── src/                      ← Source code
│   └── examination/
│       ├── Main.java
│       ├── db/DatabaseManager.java
│       ├── models/
│       ├── login/
│       ├── profile/
│       ├── exam/
│       ├── results/
│       └── utils/
└── README.md
```

---

## 🔑 Default Login Credentials

| Role    | Username | Password   |
|---------|----------|------------|
| Student | shivani  | shivani123 |
| Admin   | admin    | admin123   |

---

## 🚀 How to Run

### Option 1 — Double Click (Easiest)
Just double-click **`OnlineExamination.jar`**

### Option 2 — Command Line
```
java -jar OnlineExamination.jar
```

### Option 3 — Windows Batch File
Double-click **`RUN_ME.bat`**

> ✅ **No extra download needed!** H2 database is bundled inside the JAR.

---

## 👩‍💻 Author

**Shivani Sahu**
OIBSIP Internship — Java Programming Track
GitHub: https://github.com/SHIVANI-SAHU23
