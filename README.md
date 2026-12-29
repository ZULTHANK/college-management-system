<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/fec4355d-efd6-4764-bd7d-c047d564db16" /># 🎓 College Management System

A desktop application for managing the daily work of a college, built with **Java Swing** and **MySQL (JDBC)**.

![Java](https://img.shields.io/badge/Java-Swing-orange)
![MySQL](https://img.shields.io/badge/Database-MySQL-blue)
![IDE](https://img.shields.io/badge/IDE-NetBeans-green)

## ✨ Features

| Module | What it does |
|---|---|
| **Splash Screen** | Loading percentage and database check |
| **Login** | Secure login with admin / staff roles |
| **Dashboard** | Live statistics and recently registered students |
| **Students** | Add, update, delete, search |
| **Teachers** | Add, update, delete, search |
| **Courses** | Manage courses and assign a teacher |
| **Enrollment** | Enroll students in courses (duplicates are blocked) |
| **Grades** | Enter marks, grade (A–F) is calculated automatically |
| **Fees** | Paid / Partial / Unpaid status with totals |
| **Settings** | Change username and password, manage users (admin only) |

## 🛠️ Tech Stack

- Java (Swing) · JDBC · MySQL · NetBeans · XAMPP

## 🚀 Getting Started

1. **Start XAMPP** and run **Apache** and **MySQL**.
2. Open `http://localhost/phpmyadmin` → **Import** → choose `database/college_db.sql` → **Import**.
3. Open the project folder in **NetBeans** (`File > Open Project`).
4. Make sure `mysql-connector-java-5.1.47.jar` is in the project **Libraries**.
5. Right-click `Cms/SplashScreen.java` → **Run File**.

### Default login

Login details are configured locally and are not published here.


## 🗄️ Database

Database name: `college_db` (7 tables)

```
teachers    1 ──── N  courses
students    1 ──── N  enrollments  N ──── 1  courses
enrollments 1 ──── 1  grades
students    1 ──── N  fees
users       (login accounts)
```

See `ERD_college_db.png` for the full diagram.

## 📁 Project Structure (package `Cms`)

```
SplashScreen · LoginForm · Dashboard
StudentsPanel · TeachersPanel · CoursesPanel
EnrollmentPanel · GradesPanel · FeesPanel · SettingsPanel
DBConnection · UI · Brand
```

The college name and logo are changed in one place: `Brand.java`.

## 👥 Team

| Name | Role |
|---|---|
| Zulthaan Sheikh | Database, Fees |
| Husein Abdiqani | Students, UI |

## ⚠️ Notes

- Passwords are stored as plain text (learning project). A real system should use hashing such as BCrypt.
- Database connection settings are in `DBConnection.java` (`localhost`, user `root`, empty password).

## 📄 License

Educational project.
