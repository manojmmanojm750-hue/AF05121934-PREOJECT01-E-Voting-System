package com.hotel.model;

import java.math.BigDecimal;

public class Room {
    private int        roomId;
    private String     roomType;
    private BigDecimal pricePerDay;
    private String     status;       // AVAILABLE | OCCUPIED | MAINTENANCE

    public Room() { }

    public Room(int roomId, String roomType, BigDecimal pricePerDay, String status) {
        this.roomId      = roomId;
        this.roomType    = roomType;
        this.pricePerDay = pricePerDay;
        this.status      = status;
    }

    public int        getRoomId()                      { return roomId; }
    public void       setRoomId(int roomId)            { this.roomId = roomId; }
    public String     getRoomType()                    { return roomType; }
    public void       setRoomType(String roomType)     { this.roomType = roomType; }
    public BigDecimal getPricePerDay()                 { return pricePerDay; }
    public void       setPricePerDay(BigDecimal p)     { this.pricePerDay = p; }
    public String     getStatus()                      { return status; }
    public void       setStatus(String status)         { this.status = status; }

    @Override
    public String toString() {
        return String.format("[%d] %-8s  Rs.%-10s  %s", roomId, roomType, pricePerDay, status);
    }
}
