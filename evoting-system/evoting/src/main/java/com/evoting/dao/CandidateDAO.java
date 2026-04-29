package com.evoting.dao;

import com.evoting.db.DBConnection;
import com.evoting.model.Candidate;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CandidateDAO {

    public boolean addCandidate(Candidate candidate) throws SQLException {
        String sql = "INSERT INTO candidates (name, party) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, candidate.getName());
            ps.setString(2, candidate.getParty());

            if (ps.executeUpdate() == 0) return false;

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) candidate.setCandidateId(keys.getInt(1));
            }
            return true;
        }
    }

    public List<Candidate> getAllCandidates() throws SQLException {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT candidate_id, name, party FROM candidates ORDER BY candidate_id";

        try (Connection con = DBConnection.getConnection();
             Statement st  = con.createStatement();
             ResultSet rs  = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Candidate(
                    rs.getInt("candidate_id"),
                    rs.getString("name"),
                    rs.getString("party")
                ));
            }
        }
        return list;
    }

    public boolean candidateExists(int candidateId) throws SQLException {
        String sql = "SELECT 1 FROM candidates WHERE candidate_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
