package com.codealpha.grade.dao;

import com.codealpha.grade.Database;
import com.codealpha.grade.model.User;
import com.codealpha.grade.security.PasswordHasher;

import java.sql.*;
import java.util.Optional;

public class UserDao {
    public User signUp(String name, String email, String rawPassword) throws SQLException {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash(rawPassword, salt);
        String sql = "INSERT INTO users(name, email, password_hash, password_salt, role) VALUES(?, ?, ?, ?, 'USER')";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hash);
            ps.setString(4, salt);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return new User(rs.getInt(1), name, email, hash, salt, "USER");
                }
            }
        }
        throw new SQLException("Could not create user");
    }

    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = "SELECT id, name, email, password_hash, password_salt, role FROM users WHERE email = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new User(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("password_hash"),
                            rs.getString("password_salt"),
                            rs.getString("role")
                    ));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<User> authenticate(String email, String password) throws SQLException {
        Optional<User> uOpt = findByEmail(email);
        if (uOpt.isEmpty()) return Optional.empty();
        User u = uOpt.get();
        if (PasswordHasher.verify(password, u.getPasswordSalt(), u.getPasswordHash())) {
            return Optional.of(u);
        }
        return Optional.empty();
    }
}


