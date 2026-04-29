package com.evoting.dao;

import com.evoting.db.DBConnection;
import com.evoting.model.User;

import java.sql.*;

public class UserDAO {

    /**
     * Register a new user. Password should already be hashed.
     * Returns true on success, false if email already exists.
     */
    public boolean registerUser(User user) throws SQLException {
        String sql = "INSERT INTO users (name, email, password, has_voted) VALUES (?, ?, ?, FALSE)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());

            int rows = ps.executeUpdate();
            if (rows == 0) return false;

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) user.setUserId(keys.getInt(1));
            }
            return true;

        } catch (SQLIntegrityConstraintViolationException dup) {
            // Duplicate email
            return false;
        }
    }

    /**
     * Authenticate a user by email + hashed password.
     * Returns the User object if credentials are valid, otherwise null.
     */
    public User login(String email, String hashedPassword) throws SQLException {
        String sql = "SELECT user_id, name, email, password, has_voted FROM users WHERE email = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, hashedPassword);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getBoolean("has_voted")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Check if a user has already voted (fresh DB read).
     */
    public boolean hasUserVoted(int userId) throws SQLException {
        String sql = "SELECT has_voted FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean("has_voted");
            }
        }
    }
}
