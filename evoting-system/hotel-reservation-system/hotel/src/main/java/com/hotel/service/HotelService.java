package com.hotel.service;

import com.hotel.dao.ReservationDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Reservation;

import java.sql.SQLException;

/**
 * Coordinates room status flips when a reservation is checked in or out.
 * Keeping this in one place avoids forgetting to update the rooms table.
 */
public class HotelService {

    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final RoomDAO        roomDAO        = new RoomDAO();

    public boolean checkIn(int reservationId) throws SQLException {
        Reservation r = reservationDAO.getReservationById(reservationId);
        if (r == null) return false;

        boolean ok = reservationDAO.checkIn(reservationId);
        if (ok) roomDAO.updateStatus(r.getRoomId(), "OCCUPIED");
        return ok;
    }

    public boolean checkOut(int reservationId) throws SQLException {
        Reservation r = reservationDAO.getReservationById(reservationId);
        if (r == null) return false;

        boolean ok = reservationDAO.checkOut(reservationId);
        if (ok) roomDAO.updateStatus(r.getRoomId(), "AVAILABLE");
        return ok;
    }
}
