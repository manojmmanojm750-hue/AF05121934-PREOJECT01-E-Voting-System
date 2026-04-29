package com.hotel.dao;

import com.hotel.db.DBConnection;
import com.hotel.model.Bill;

import java.math.BigDecimal;
import java.sql.*;

public class BillDAO {

    /** Insert a new bill row (one per reservation, enforced by UNIQUE). */
    public boolean createBill(Bill bill) throws SQLException {
        String sql = "INSERT INTO bills (reservation_id, room_charges, extra_charges, total_amount, payment_status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, bill.getReservationId());
            ps.setBigDecimal(2, bill.getRoomCharges());
            ps.setBigDecimal(3, bill.getExtraCharges());
            ps.setBigDecimal(4, bill.getTotalAmount());
            ps.setString(5, bill.getPaymentStatus() == null ? "PENDING" : bill.getPaymentStatus());

            if (ps.executeUpdate() == 0) return false;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) bill.setBillId(keys.getInt(1));
            }
            return true;
        } catch (SQLIntegrityConstraintViolationException dup) {
            return false;   // bill already exists for this reservation
        }
    }

    public Bill getBillByReservation(int reservationId) throws SQLException {
        String sql = "SELECT * FROM bills WHERE reservation_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean addExtraCharges(int billId, BigDecimal extra) throws SQLException {
        String sql = "UPDATE bills " +
                     "SET extra_charges = extra_charges + ?, " +
                     "    total_amount  = room_charges + extra_charges + ? " +
                     "WHERE bill_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, extra);
            ps.setBigDecimal(2, extra);
            ps.setInt(3, billId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean markPaid(int billId) throws SQLException {
        String sql = "UPDATE bills SET payment_status = 'PAID' WHERE bill_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, billId);
            return ps.executeUpdate() > 0;
        }
    }

    private Bill map(ResultSet rs) throws SQLException {
        Bill b = new Bill(
            rs.getInt("bill_id"),
            rs.getInt("reservation_id"),
            rs.getBigDecimal("room_charges"),
            rs.getBigDecimal("extra_charges"),
            rs.getBigDecimal("total_amount"),
            rs.getString("payment_status")
        );
        b.setGeneratedAt(rs.getTimestamp("generated_at"));
        return b;
    }
}
