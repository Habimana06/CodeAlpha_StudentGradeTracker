package com.codealpha.grade.dao;

import com.codealpha.grade.Database;
import com.codealpha.grade.model.Grade;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GradeDao {
    public Grade create(Grade grade) throws SQLException {
        String sql = "INSERT INTO grades(student_id, subject, score) VALUES(?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, grade.getStudentId());
            ps.setString(2, grade.getSubject());
            ps.setDouble(3, grade.getScore());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) grade.setId(rs.getInt(1));
            }
            return grade;
        }
    }

    public List<Grade> listByStudent(int studentId) throws SQLException {
        String sql = "SELECT id, student_id, subject, score FROM grades WHERE student_id = ? ORDER BY id";
        List<Grade> result = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Grade(
                            rs.getInt("id"),
                            rs.getInt("student_id"),
                            rs.getString("subject"),
                            rs.getDouble("score")));
                }
            }
        }
        return result;
    }

    public boolean update(Grade grade) throws SQLException {
        String sql = "UPDATE grades SET subject = ?, score = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, grade.getSubject());
            ps.setDouble(2, grade.getScore());
            ps.setInt(3, grade.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM grades WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Double averageForStudent(int studentId) throws SQLException {
        String sql = "SELECT AVG(score) AS avg_score FROM grades WHERE student_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("avg_score");
            }
        }
        return null;
    }

    public Double minForStudent(int studentId) throws SQLException {
        String sql = "SELECT MIN(score) AS min_score FROM grades WHERE student_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("min_score");
            }
        }
        return null;
    }

    public Double maxForStudent(int studentId) throws SQLException {
        String sql = "SELECT MAX(score) AS max_score FROM grades WHERE student_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("max_score");
            }
        }
        return null;
    }

    public Double overallAverage() throws SQLException {
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT AVG(score) AS avg_score FROM grades")) {
            if (rs.next()) return rs.getDouble("avg_score");
        }
        return null;
    }

    public Double overallMin() throws SQLException {
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT MIN(score) AS min_score FROM grades")) {
            if (rs.next()) return rs.getDouble("min_score");
        }
        return null;
    }

    public Double overallMax() throws SQLException {
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT MAX(score) AS max_score FROM grades")) {
            if (rs.next()) return rs.getDouble("max_score");
        }
        return null;
    }
}


