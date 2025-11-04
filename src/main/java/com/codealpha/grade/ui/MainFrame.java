package com.codealpha.grade.ui;

import com.codealpha.grade.dao.GradeDao;
import com.codealpha.grade.dao.StudentDao;
import com.codealpha.grade.model.Grade;
import com.codealpha.grade.model.Student;
import com.codealpha.grade.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {
    private final User currentUser;
    private final StudentDao studentDao = new StudentDao();
    private final GradeDao gradeDao = new GradeDao();

    private final DefaultListModel<Student> studentListModel = new DefaultListModel<>();
    private final JList<Student> studentList = new JList<>(studentListModel);

    private final DefaultTableModel gradeTableModel = new DefaultTableModel(new Object[]{"ID","Subject","Score"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable gradeTable = new JTable(gradeTableModel);
    private final JLabel statsLabel = new JLabel();
    private final JTextField searchField = new JTextField(20);
    private List<Student> allStudents;

    public MainFrame(User user) {
        super("Student Grade Tracker - " + user.getName());
        this.currentUser = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        buildUi();
        loadStudents();
    }

    private void buildUi() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(300);

        // Left: students + search
        JPanel left = new JPanel(new BorderLayout());
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        left.add(searchPanel, BorderLayout.NORTH);
        left.add(new JScrollPane(studentList), BorderLayout.CENTER);
        JPanel sBtns = new JPanel();
        JButton addS = new JButton("Add");
        JButton editS = new JButton("Edit");
        JButton delS = new JButton("Delete");
        sBtns.add(addS); sBtns.add(editS); sBtns.add(delS);
        left.add(sBtns, BorderLayout.SOUTH);

        // Right: grades
        JPanel right = new JPanel(new BorderLayout());
        right.add(new JScrollPane(gradeTable), BorderLayout.CENTER);
        JPanel gBtns = new JPanel();
        JButton addG = new JButton("Add Grade");
        JButton editG = new JButton("Edit Grade");
        JButton delG = new JButton("Delete Grade");
        JButton export = new JButton("Export CSV");
        gBtns.add(addG); gBtns.add(editG); gBtns.add(delG); gBtns.add(export);
        right.add(gBtns, BorderLayout.SOUTH);
        right.add(statsLabel, BorderLayout.NORTH);

        split.setLeftComponent(left);
        split.setRightComponent(right);
        add(split, BorderLayout.CENTER);

        studentList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadGradesForSelected();
        });

        addS.addActionListener(e -> addStudent());
        editS.addActionListener(e -> editStudent());
        delS.addActionListener(e -> deleteStudent());

        addG.addActionListener(e -> addGrade());
        editG.addActionListener(e -> editGrade());
        delG.addActionListener(e -> deleteGrade());
        export.addActionListener(e -> exportCsv());
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterStudents(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterStudents(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterStudents(); }
        });
    }

    private void loadStudents() {
        studentListModel.clear();
        try {
            allStudents = studentDao.findAll();
            for (Student s : allStudents) studentListModel.addElement(s);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load students: " + ex.getMessage());
        }
    }

    private void filterStudents() {
        String q = searchField.getText().trim().toLowerCase();
        studentListModel.clear();
        if (allStudents == null) return;
        for (Student s : allStudents) {
            String email = s.getEmail() == null ? "" : s.getEmail();
            if (s.getName().toLowerCase().contains(q) || email.toLowerCase().contains(q)) {
                studentListModel.addElement(s);
            }
        }
    }

    private void loadGradesForSelected() {
        gradeTableModel.setRowCount(0);
        Student s = studentList.getSelectedValue();
        if (s == null) { statsLabel.setText(""); return; }
        try {
            List<Grade> grades = gradeDao.listByStudent(s.getId());
            for (Grade g : grades) {
                gradeTableModel.addRow(new Object[]{g.getId(), g.getSubject(), g.getScore()});
            }
            Double avg = gradeDao.averageForStudent(s.getId());
            Double min = gradeDao.minForStudent(s.getId());
            Double max = gradeDao.maxForStudent(s.getId());
            if (avg == null) statsLabel.setText("No grades for selected student.");
            else statsLabel.setText(String.format("Average: %.2f   Lowest: %.2f   Highest: %.2f", avg, min, max));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load grades: " + ex.getMessage());
        }
    }

    private void addStudent() {
        String name = JOptionPane.showInputDialog(this, "Student name:");
        if (name == null || name.trim().isEmpty()) return;
        String email = JOptionPane.showInputDialog(this, "Email (optional):");
        try {
            studentDao.create(new Student(name.trim(), email == null || email.isEmpty() ? null : email.trim()));
            loadStudents();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Create failed: " + ex.getMessage());
        }
    }

    private void editStudent() {
        Student s = studentList.getSelectedValue();
        if (s == null) return;
        String name = JOptionPane.showInputDialog(this, "New name:", s.getName());
        if (name == null || name.trim().isEmpty()) return;
        String email = JOptionPane.showInputDialog(this, "New email:", s.getEmail());
        s.setName(name.trim());
        s.setEmail(email == null || email.isEmpty() ? null : email.trim());
        try {
            studentDao.update(s);
            loadStudents();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Update failed: " + ex.getMessage());
        }
    }

    private void deleteStudent() {
        Student s = studentList.getSelectedValue();
        if (s == null) return;
        if (!isAdmin()) { JOptionPane.showMessageDialog(this, "Only ADMIN can delete students."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete selected student?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            studentDao.delete(s.getId());
            loadStudents();
            gradeTableModel.setRowCount(0);
            statsLabel.setText("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage());
        }
    }

    private void addGrade() {
        Student s = studentList.getSelectedValue();
        if (s == null) return;
        String subject = JOptionPane.showInputDialog(this, "Subject:");
        if (subject == null || subject.trim().isEmpty()) return;
        String scoreStr = JOptionPane.showInputDialog(this, "Score (0-100):");
        try {
            double score = Double.parseDouble(scoreStr);
            if (score < 0 || score > 100) { JOptionPane.showMessageDialog(this, "Score must be 0..100"); return; }
            gradeDao.create(new Grade(s.getId(), subject.trim(), score));
            loadGradesForSelected();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Add grade failed: " + ex.getMessage());
        }
    }

    private void editGrade() {
        int row = gradeTable.getSelectedRow();
        Student s = studentList.getSelectedValue();
        if (row < 0 || s == null) return;
        Integer id = (Integer) gradeTableModel.getValueAt(row, 0);
        String currentSubject = (String) gradeTableModel.getValueAt(row, 1);
        double currentScore = (double) gradeTableModel.getValueAt(row, 2);
        String subject = JOptionPane.showInputDialog(this, "Subject:", currentSubject);
        if (subject == null || subject.trim().isEmpty()) return;
        String scoreStr = JOptionPane.showInputDialog(this, "Score (0-100):", currentScore);
        try {
            double score = Double.parseDouble(scoreStr);
            Grade g = new Grade(id, s.getId(), subject.trim(), score);
            gradeDao.update(g);
            loadGradesForSelected();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Edit grade failed: " + ex.getMessage());
        }
    }

    private void deleteGrade() {
        int row = gradeTable.getSelectedRow();
        if (row < 0) return;
        if (!isAdmin()) { JOptionPane.showMessageDialog(this, "Only ADMIN can delete grades."); return; }
        Integer id = (Integer) gradeTableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete selected grade?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            gradeDao.delete(id);
            loadGradesForSelected();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Delete grade failed: " + ex.getMessage());
        }
    }

    private boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    private void exportCsv() {
        Student s = studentList.getSelectedValue();
        if (s == null) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("grades_" + s.getId() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File file = chooser.getSelectedFile();
        try (java.io.PrintWriter out = new java.io.PrintWriter(file, java.nio.charset.StandardCharsets.UTF_8)) {
            out.println("Subject,Score");
            for (int i = 0; i < gradeTableModel.getRowCount(); i++) {
                out.println(gradeTableModel.getValueAt(i, 1) + "," + gradeTableModel.getValueAt(i, 2));
            }
            JOptionPane.showMessageDialog(this, "Exported to " + file.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
        }
    }
}


