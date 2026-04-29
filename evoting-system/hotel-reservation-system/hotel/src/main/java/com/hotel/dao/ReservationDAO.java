package com.hotel.dao;

import com.hotel.db.DBConnection;
import com.hotel.model.Reservation;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    /**
     * Check whether the given room is free for the requested date range.
     * A room is unavailable if any non-cancelled reservation overlaps with [in, out).
     */
    public boolean isRoomAvailable(int roomId, LocalDate in, LocalDate out) throws SQLException {
        String sql =
            "SELECT 1 FROM reservations " +
            " WHERE room_id = ? " +
            "   AND status IN ('BOOKED', 'CHECKED_IN') " +
            "   AND check_in_date  < ? " +     // existing.in < newOut
            "   AND check_out_date > ?";       // existing.out > newIn
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setDate(2, Date.valueOf(out));
            ps.setDate(3, Date.valueOf(in));
            try (ResultSet rs = ps.executeQuery()) {
                return !rs.next();   // available if NO overlapping rows
            }
        }
    }

    /**
     * Create a reservation atomically: re-checks availability and inserts in
     * a single transaction. Returns the reservation id, or -1 if unavailable.
     */
    public int bookRoom(Reservation r) throws SQLException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // re-check availability with row visibility within tx
            String check =
                "SELECT 1 FROM reservations " +
                " WHERE room_id = ? " +
                "   AND status IN ('BOOKED', 'CHECKED_IN') " +
                "   AND check_in_date  < ? " +
                "   AND check_out_date > ? FOR UPDATE";
            try (PreparedStatement ps = con.prepareStatement(check)) {
                ps.setInt(1, r.getRoomId());
                ps.setDate(2, Date.valueOf(r.getCheckOutDate()));
                ps.setDate(3, Date.valueOf(r.getCheckInDate()));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        con.rollback();
                        return -1;
                    }
                }
            }

            String insert =
                "INSERT INTO reservations (customer_id, room_id, check_in_date, check_out_date, status) " +
                "VALUES (?, ?, ?, ?, 'BOOKED')";
            try (PreparedStatement ps = con.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, r.getCustomerId());
                ps.setInt(2, r.getRoomId());
                ps.setDate(3, Date.valueOf(r.getCheckInDate()));
                ps.setDate(4, Date.valueOf(r.getCheckOutDate()));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) r.setReservationId(keys.getInt(1));
                }
            }

            con.commit();
            return r.getReservationId();

        } catch (SQLException ex) {
            if (con != null) try { con.rollback(); } catch (SQLException ignore) { }
            throw ex;
        } finally {
            if (con != null) try { con.setAutoCommit(true); con.close(); } catch (SQLException ignore) { }
        }
    }

    public Reservation getReservationById(int id) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE reservation_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Reservation> getAllReservations() throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY reservation_id DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st  = con.createStatement();
             ResultSet rs  = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    /** Marks reservation CHECKED_IN and records the actual_check_in timestamp. */
    public boolean checkIn(int reservationId) throws SQLException {
        String sql = "UPDATE reservations SET status = 'CHECKED_IN', actual_check_in = CURRENT_TIMESTAMP " +
                     "WHERE reservation_id = ? AND status = 'BOOKED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Marks reservation CHECKED_OUT and records the actual_check_out timestamp. */
    public boolean checkOut(int reservationId) throws SQLException {
        String sql = "UPDATE reservations SET status = 'CHECKED_OUT', actual_check_out = CURRENT_TIMESTAMP " +
                     "WHERE reservation_id = ? AND status = 'CHECKED_IN'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean cancel(int reservationId) throws SQLException {
        String sql = "UPDATE reservations SET status = 'CANCELLED' " +
                     "WHERE reservation_id = ? AND status = 'BOOKED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            return ps.executeUpdate() > 0;
        }
    }

    private Reservation map(ResultSet rs) throws SQLException {
        Reservation r = new Reservation(
            rs.getInt("reservation_id"),
            rs.getInt("customer_id"),
            rs.getInt("room_id"),
            rs.getDate("check_in_date").toLocalDate(),
            rs.getDate("check_out_date").toLocalDate(),
            rs.getString("status")
        );
        r.setActualCheckIn(rs.getTimestamp("actual_check_in"));
        r.setActualCheckOut(rs.getTimestamp("actual_check_out"));
        return r;
    }
}
