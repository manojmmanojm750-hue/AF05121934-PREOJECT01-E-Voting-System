package com.evoting.dao;

import com.evoting.db.DBConnection;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class VoteDAO {

    /**
     * Cast a vote inside a TRANSACTION:
     *   1. Re-check that the user hasn't voted (with row lock).
     *   2. Verify the candidate exists.
     *   3. Insert vote row.
     *   4. Mark user.has_voted = TRUE.
     *
     * If any step fails, the entire transaction is rolled back, preserving data integrity.
     *
     * @return true if the vote was recorded, false otherwise.
     */
    public boolean castVote(int userId, int candidateId) throws SQLException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);   // begin transaction

            // 1. Lock the user row and check has_voted
            try (PreparedStatement check = con.prepareStatement(
                    "SELECT has_voted FROM users WHERE user_id = ? FOR UPDATE")) {
                check.setInt(1, userId);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;                       // user not found
                    }
                    if (rs.getBoolean("has_voted")) {
                        con.rollback();
                        return false;                       // already voted
                    }
                }
            }

            // 2. Verify the candidate exists
            try (PreparedStatement c = con.prepareStatement(
                    "SELECT 1 FROM candidates WHERE candidate_id = ?")) {
                c.setInt(1, candidateId);
                try (ResultSet rs = c.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;                       // invalid candidate
                    }
                }
            }

            // 3. Insert the vote
            try (PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO votes (user_id, candidate_id) VALUES (?, ?)")) {
                ins.setInt(1, userId);
                ins.setInt(2, candidateId);
                ins.executeUpdate();
            }

            // 4. Flip the has_voted flag
            try (PreparedStatement upd = con.prepareStatement(
                    "UPDATE users SET has_voted = TRUE WHERE user_id = ?")) {
                upd.setInt(1, userId);
                upd.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException ex) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ignore) { }
            }
            throw ex;
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); con.close(); } catch (SQLException ignore) { }
            }
        }
    }

    /**
     * Returns a map { "Candidate Name (Party)" -> vote count } in descending order.
     */
    public Map<String, Integer> getResults() throws SQLException {
        String sql =
            "SELECT c.candidate_id, c.name, c.party, COUNT(v.vote_id) AS total " +
            "FROM candidates c " +
            "LEFT JOIN votes v ON v.candidate_id = c.candidate_id " +
            "GROUP BY c.candidate_id, c.name, c.party " +
            "ORDER BY total DESC, c.name ASC";

        Map<String, Integer> results = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection();
             Statement st  = con.createStatement();
             ResultSet rs  = st.executeQuery(sql)) {

            while (rs.next()) {
                String label = rs.getString("name") + " (" + rs.getString("party") + ")";
                results.put(label, rs.getInt("total"));
            }
        }
        return results;
    }

    /**
     * Returns the winning candidate label, or null if no votes have been cast.
     */
    public String getWinner() throws SQLException {
        String sql =
            "SELECT c.name, c.party, COUNT(v.vote_id) AS total " +
            "FROM candidates c " +
            "LEFT JOIN votes v ON v.candidate_id = c.candidate_id " +
            "GROUP BY c.candidate_id, c.name, c.party " +
            "ORDER BY total DESC LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             Statement st  = con.createStatement();
             ResultSet rs  = st.executeQuery(sql)) {

            if (rs.next() && rs.getInt("total") > 0) {
                return rs.getString("name") + " (" + rs.getString("party") + ") with "
                       + rs.getInt("total") + " vote(s)";
            }
        }
        return null;
    }
}
