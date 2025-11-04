# Student Grade Tracker (Java + MySQL)

A console-based application to input and manage student grades. It uses MySQL for persistent storage and provides reports including average, highest, and lowest scores per student and overall.

## Prerequisites
- Java 17+
- Maven 3.8+
- MySQL Server 8+

## Quick Start
1. Create the database and tables:
   - Edit `src/main/resources/db.properties` with your MySQL credentials.
   - Run the SQL in `sql/schema.sql` (and optionally `sql/seed.sql`) using MySQL Workbench or the CLI.

2. Build and run (GUI by default):
```bash
mvn clean package
java -jar target/student-grade-tracker-1.0.0.jar
```

To run the original console app instead of GUI:
```bash
java -jar target/student-grade-tracker-1.0.0.jar --cli
```

## Features
- Add, list, update, and delete students
- Add, list, update, and delete grades for a student
- Per-student report: average, highest, lowest
- Overall report across all students

### Authentication (GUI)
- Sign up with name, email, and password
- Secure login (salted SHA-256 hashing)

### GUI
- Login window and Sign-up dialog
- Main window with:
  - Student list (add/edit/delete)
  - Grade table for selected student (add/edit/delete)
  - Live stats (average/min/max)
  - Search/filter students by name/email
  - Export selected student's grades to CSV

### Roles
- Users have roles: `ADMIN` or `USER`
- Only `ADMIN` can delete students and grades

Create an admin account (example):
```sql
USE student_grade_tracker;
INSERT INTO users (name, email, password_hash, password_salt, role)
VALUES ('Admin', 'admin@example.com', '<HASH>', '<SALT>', 'ADMIN');
```
To generate `<HASH>`/`<SALT>`, temporarily run the app and sign up (role USER) then update the role to ADMIN:
```sql
UPDATE users SET role='ADMIN' WHERE email='your-email@example.com';
```

## Configuration
Update `src/main/resources/db.properties`:
```
url=jdbc:mysql://localhost:3306/student_grade_tracker?useSSL=false&serverTimezone=UTC
user=root
password=YOUR_PASSWORD
```

## SQL
See `sql/schema.sql` to create schema and `sql/seed.sql` for sample data.

## Notes
- Uses prepared statements to prevent SQL injection.
- Simple menu-driven CLI—ideal for assignments and quick demos.


