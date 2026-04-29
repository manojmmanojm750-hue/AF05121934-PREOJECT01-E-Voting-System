package com.hotel.service;

import com.hotel.dao.BillDAO;
import com.hotel.dao.ReservationDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Bill;
import com.hotel.model.Reservation;
import com.hotel.model.Room;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Encapsulates billing rules so the UI / DAOs stay simple.
 */
public class BillingService {

    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final RoomDAO        roomDAO        = new RoomDAO();
    private final BillDAO        billDAO        = new BillDAO();

    /**
     * Generate (or fetch) the bill for a checked-out reservation.
     * Charges are based on the actual stay duration when available,
     * otherwise on the booked range.
     */
    public Bill generateBill(int reservationId, BigDecimal extraCharges) throws SQLException {
        Reservation r = reservationDAO.getReservationById(reservationId);
        if (r == null) throw new IllegalArgumentException("Reservation not found");

        Bill existing = billDAO.getBillByReservation(reservationId);
        if (existing != null) return existing;

        Room room = roomDAO.getRoomById(r.getRoomId());
        if (room == null) throw new IllegalStateException("Room missing");

        long days = computeStayDays(r);
        if (days < 1) days = 1;     // minimum one-day charge

        BigDecimal roomCharges = room.getPricePerDay().multiply(BigDecimal.valueOf(days));
        BigDecimal extras      = extraCharges == null ? BigDecimal.ZERO : extraCharges;
        BigDecimal total       = roomCharges.add(extras);

        Bill b = new Bill(0, reservationId, roomCharges, extras, total, "PENDING");
        billDAO.createBill(b);
        return b;
    }

    /** Days of stay = max(actual, booked). */
    public long computeStayDays(Reservation r) {
        LocalDate start = r.getCheckInDate();
        LocalDate end   = r.getCheckOutDate();
        if (r.getActualCheckIn()  != null) start = r.getActualCheckIn().toLocalDateTime().toLocalDate();
        if (r.getActualCheckOut() != null) end   = r.getActualCheckOut().toLocalDateTime().toLocalDate();
        return ChronoUnit.DAYS.between(start, end);
    }
}
