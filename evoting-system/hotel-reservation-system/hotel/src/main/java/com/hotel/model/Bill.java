package com.hotel.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Bill {
    private int        billId;
    private int        reservationId;
    private BigDecimal roomCharges;
    private BigDecimal extraCharges;
    private BigDecimal totalAmount;
    private String     paymentStatus;   // PENDING | PAID
    private Timestamp  generatedAt;

    public Bill() { }

    public Bill(int billId, int reservationId, BigDecimal roomCharges,
                BigDecimal extraCharges, BigDecimal totalAmount, String paymentStatus) {
        this.billId        = billId;
        this.reservationId = reservationId;
        this.roomCharges   = roomCharges;
        this.extraCharges  = extraCharges;
        this.totalAmount   = totalAmount;
        this.paymentStatus = paymentStatus;
    }

    public int        getBillId()                          { return billId; }
    public void       setBillId(int billId)                { this.billId = billId; }
    public int        getReservationId()                   { return reservationId; }
    public void       setReservationId(int id)             { this.reservationId = id; }
    public BigDecimal getRoomCharges()                     { return roomCharges; }
    public void       setRoomCharges(BigDecimal v)         { this.roomCharges = v; }
    public BigDecimal getExtraCharges()                    { return extraCharges; }
    public void       setExtraCharges(BigDecimal v)        { this.extraCharges = v; }
    public BigDecimal getTotalAmount()                     { return totalAmount; }
    public void       setTotalAmount(BigDecimal v)         { this.totalAmount = v; }
    public String     getPaymentStatus()                   { return paymentStatus; }
    public void       setPaymentStatus(String s)           { this.paymentStatus = s; }
    public Timestamp  getGeneratedAt()                     { return generatedAt; }
    public void       setGeneratedAt(Timestamp t)          { this.generatedAt = t; }

    @Override
    public String toString() {
        return String.format("Bill#%d  res=%d  room=Rs.%s  extra=Rs.%s  TOTAL=Rs.%s  [%s]",
                billId, reservationId, roomCharges, extraCharges, totalAmount, paymentStatus);
    }
}
