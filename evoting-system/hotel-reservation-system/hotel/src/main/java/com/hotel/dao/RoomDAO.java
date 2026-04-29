package com.hotel.dao;

import com.hotel.db.DBConnection;
import com.hotel.model.Room;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public boolean addRoom(Room room) throws SQLException {
        String sql = "INSERT INTO rooms (room_type, price_per_day, status) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, room.getRoomType());
            ps.setBigDecimal(2, room.getPricePerDay());
            ps.setString(3, room.getStatus() == null ? "AVAILABLE" : room.getStatus());

            if (ps.executeUpdate() == 0) return false;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) room.setRoomId(keys.getInt(1));
            }
            return true;
        }
    }

    public boolean updateRoom(Room room) throws SQLException {
        String sql = "UPDATE rooms SET room_type = ?, price_per_day = ?, status = ? WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, room.getRoomType());
            ps.setBigDecimal(2, room.getPricePerDay());
            ps.setString(3, room.getStatus());
            ps.setInt(4, room.getRoomId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteRoom(int roomId) throws SQLException {
        String sql = "DELETE FROM rooms WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    public Room getRoomById(int roomId) throws SQLException {
        String sql = "SELECT room_id, room_type, price_per_day, status FROM rooms WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRoom(rs);
            }
        }
        return null;
    }

    public List<Room> getAllRooms() throws SQLException {
        return query("SELECT room_id, room_type, price_per_day, status FROM rooms ORDER BY room_id");
    }

    public List<Room> getAvailableRooms() throws SQLException {
        return query("SELECT room_id, room_type, price_per_day, status FROM rooms WHERE status = 'AVAILABLE' ORDER BY room_id");
    }

    public List<Room> getOccupiedRooms() throws SQLException {
        return query("SELECT room_id, room_type, price_per_day, status FROM rooms WHERE status = 'OCCUPIED' ORDER BY room_id");
    }

    public boolean updateStatus(int roomId, String status) throws SQLException {
        String sql = "UPDATE rooms SET status = ? WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    // ---- helpers ----
    private List<Room> query(String sql) throws SQLException {
        List<Room> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st  = con.createStatement();
             ResultSet rs  = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRoom(rs));
        }
        return list;
    }

    private Room mapRoom(ResultSet rs) throws SQLException {
        return new Room(
            rs.getInt("room_id"),
            rs.getString("room_type"),
            rs.getBigDecimal("price_per_day"),
            rs.getString("status")
        );
    }
}
