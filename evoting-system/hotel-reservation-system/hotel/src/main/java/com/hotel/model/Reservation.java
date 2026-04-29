package com.hotel.model;

import java.sql.Timestamp;
import java.time.LocalDate;

public class Reservation {
    private int       reservationId;
    private int       customerId;
    private int       roomId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Timestamp actualCheckIn;
    private Timestamp actualCheckOut;
    private String    status;          // BOOKED | CHECKED_IN | CHECKED_OUT | CANCELLED

    public Reservation() { }

    public Reservation(int reservationId, int customerId, int roomId,
                       LocalDate checkInDate, LocalDate checkOutDate, String status) {
        this.reservationId = reservationId;
        this.customerId    = customerId;
        this.roomId        = roomId;
        this.checkInDate   = checkInDate;
        this.checkOutDate  = checkOutDate;
        this.status        = status;
    }

    public int       getReservationId()                { return reservationId; }
    public void      setReservationId(int id)          { this.reservationId = id; }
    public int       getCustomerId()                   { return customerId; }
    public void      setCustomerId(int id)             { this.customerId = id; }
    public int       getRoomId()                       { return roomId; }
    public void      setRoomId(int id)                 { this.roomId = id; }
    public LocalDate getCheckInDate()                  { return checkInDate; }
    public void      setCheckInDate(LocalDate d)       { this.checkInDate = d; }
    public LocalDate getCheckOutDate()                 { return checkOutDate; }
    public void      setCheckOutDate(LocalDate d)      { this.checkOutDate = d; }
    public Timestamp getActualCheckIn()                { return actualCheckIn; }
    public void      setActualCheckIn(Timestamp t)     { this.actualCheckIn = t; }
    public Timestamp getActualCheckOut()               { return actualCheckOut; }
    public void      setActualCheckOut(Timestamp t)    { this.actualCheckOut = t; }
    public String    getStatus()                       { return status; }
    public void      setStatus(String status)          { this.status = status; }

    @Override
    public String toString() {
        return String.format("Res#%d  cust=%d  room=%d  %s -> %s  [%s]",
                reservationId, customerId, roomId, checkInDate, checkOutDate, status);
    }
}
