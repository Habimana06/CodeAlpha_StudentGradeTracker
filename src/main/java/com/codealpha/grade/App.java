package com.codealpha.grade;

import com.codealpha.grade.dao.GradeDao;
import com.codealpha.grade.dao.StudentDao;
import com.codealpha.grade.model.Grade;
import com.codealpha.grade.model.Student;
import com.codealpha.grade.ui.LoginFrame;

import javax.swing.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class App {
    private final StudentDao studentDao = new StudentDao();
    private final GradeDao gradeDao = new GradeDao();

    public static void main(String[] args) {
        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            new App().run();
        } else {
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }

    private void run() {
        System.out.println("Student Grade Tracker");
        Scanner sc = new Scanner(System.in);
        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": addStudent(sc); break;
                    case "2": listStudents(); break;
                    case "3": updateStudent(sc); break;
                    case "4": deleteStudent(sc); break;
                    case "5": addGrade(sc); break;
                    case "6": listGradesForStudent(sc); break;
                    case "7": updateGrade(sc); break;
                    case "8": deleteGrade(sc); break;
                    case "9": studentReport(sc); break;
                    case "10": overallReport(); break;
                    case "0": System.out.println("Goodbye!"); return;
                    default: System.out.println("Invalid option");
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid number input.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1) Add Student");
        System.out.println("2) List Students");
        System.out.println("3) Update Student");
        System.out.println("4) Delete Student");
        System.out.println("5) Add Grade");
        System.out.println("6) List Grades for Student");
        System.out.println("7) Update Grade");
        System.out.println("8) Delete Grade");
        System.out.println("9) Student Report (avg/min/max)");
        System.out.println("10) Overall Report");
        System.out.println("0) Exit");
        System.out.print("Choose: ");
    }

    private void addStudent(Scanner sc) throws SQLException {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Email (optional): ");
        String email = sc.nextLine().trim();
        Student s = studentDao.create(new Student(name, email.isEmpty() ? null : email));
        System.out.println("Created: " + s);
    }

    private void listStudents() throws SQLException {
        List<Student> students = studentDao.findAll();
        if (students.isEmpty()) { System.out.println("No students."); return; }
        students.forEach(System.out::println);
    }

    private void updateStudent(Scanner sc) throws SQLException {
        System.out.print("Student ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Optional<Student> sOpt = studentDao.findById(id);
        if (sOpt.isEmpty()) { System.out.println("Not found."); return; }
        System.out.print("New Name (leave blank to keep): ");
        String name = sc.nextLine().trim();
        System.out.print("New Email (leave blank to keep): ");
        String email = sc.nextLine().trim();
        Student s = sOpt.get();
        if (!name.isEmpty()) s.setName(name);
        if (!email.isEmpty()) s.setEmail(email);
        boolean ok = studentDao.update(s);
        System.out.println(ok ? "Updated." : "No change.");
    }

    private void deleteStudent(Scanner sc) throws SQLException {
        System.out.print("Student ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        boolean ok = studentDao.delete(id);
        System.out.println(ok ? "Deleted." : "Not found.");
    }

    private void addGrade(Scanner sc) throws SQLException {
        System.out.print("Student ID: ");
        int studentId = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Subject: ");
        String subject = sc.nextLine().trim();
        System.out.print("Score (0-100): ");
        double score = Double.parseDouble(sc.nextLine().trim());
        if (score < 0 || score > 100) { System.out.println("Score must be 0..100"); return; }
        Grade g = gradeDao.create(new Grade(studentId, subject, score));
        System.out.println("Created: " + g);
    }

    private void listGradesForStudent(Scanner sc) throws SQLException {
        System.out.print("Student ID: ");
        int studentId = Integer.parseInt(sc.nextLine().trim());
        List<Grade> grades = gradeDao.listByStudent(studentId);
        if (grades.isEmpty()) { System.out.println("No grades."); return; }
        grades.forEach(System.out::println);
    }

    private void updateGrade(Scanner sc) throws SQLException {
        System.out.print("Grade ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("New Subject: ");
        String subject = sc.nextLine().trim();
        System.out.print("New Score: ");
        double score = Double.parseDouble(sc.nextLine().trim());
        Grade g = new Grade(id, null, subject, score);
        boolean ok = gradeDao.update(g);
        System.out.println(ok ? "Updated." : "Not found.");
    }

    private void deleteGrade(Scanner sc) throws SQLException {
        System.out.print("Grade ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        boolean ok = gradeDao.delete(id);
        System.out.println(ok ? "Deleted." : "Not found.");
    }

    private void studentReport(Scanner sc) throws SQLException {
        System.out.print("Student ID: ");
        int studentId = Integer.parseInt(sc.nextLine().trim());
        Double avg = gradeDao.averageForStudent(studentId);
        Double min = gradeDao.minForStudent(studentId);
        Double max = gradeDao.maxForStudent(studentId);
        if (avg == null) { System.out.println("No grades for student."); return; }
        System.out.printf("Average: %.2f, Lowest: %.2f, Highest: %.2f%n", avg, min, max);
    }

    private void overallReport() throws SQLException {
        Double avg = gradeDao.overallAverage();
        Double min = gradeDao.overallMin();
        Double max = gradeDao.overallMax();
        if (avg == null) { System.out.println("No grades in system."); return; }
        System.out.printf("Overall Average: %.2f, Lowest: %.2f, Highest: %.2f%n", avg, min, max);
    }
}


