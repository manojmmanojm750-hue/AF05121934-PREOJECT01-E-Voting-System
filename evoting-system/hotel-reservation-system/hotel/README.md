# Hotel Reservation System (Java + JDBC + MySQL)

A modular, database-driven console application for managing hotel rooms,
customers, bookings, check-in/out, and billing — built with plain JDBC.

## Features

| # | Module | Highlights |
|---|--------|------------|
| 1 | Room management        | CRUD operations, view available / occupied rooms |
| 2 | Customer management    | Register & update customers (unique email) |
| 3 | Reservation / booking  | Date-range availability check with overlap detection (transactional) |
| 4 | Check-in / Check-out   | Updates reservation + room status; tracks actual stay timestamps |
| 5 | Billing                | Auto-calculates room charges by stay duration; supports extra charges; PAID/PENDING tracking |

## Project Layout

```
hotel/
├── sql/
│   └── schema.sql                # Database, tables, sample rooms
└── src/main/java/com/hotel/
    ├── app/HotelApp.java         # Console entry point (main)
    ├── db/DBConnection.java      # JDBC connection helper
    ├── dao/
    │   ├── RoomDAO.java
    │   ├── CustomerDAO.java
    │   ├── ReservationDAO.java   # Transactional booking + availability
    │   └── BillDAO.java
    ├── model/
    │   ├── Room.java
    │   ├── Customer.java
    │   ├── Reservation.java
    │   └── Bill.java
    └── service/
        ├── HotelService.java     # Coordinates check-in/out across reservation + room
        └── BillingService.java   # Stay-duration math & bill generation
```

## Database Schema

```
rooms(room_id PK, room_type, price_per_day, status)
customers(customer_id PK, name, phone, email UNIQUE, id_proof)
reservations(reservation_id PK, customer_id FK, room_id FK,
             check_in_date, check_out_date,
             actual_check_in, actual_check_out, status)
bills(bill_id PK, reservation_id FK UNIQUE,
      room_charges, extra_charges, total_amount,
      payment_status, generated_at)
```

Key integrity rules:
- `CHECK (check_out_date > check_in_date)` on reservations.
- `UNIQUE(reservation_id)` on bills (one bill per reservation).
- Foreign keys with `ON DELETE CASCADE`.
- Booking uses a JDBC transaction with `SELECT … FOR UPDATE` so two clerks
  can't double-book the same room for overlapping dates.

## Setup

### 1. Create the database
```bash
mysql -u root -p < sql/schema.sql
```

### 2. Configure credentials
Edit `src/main/java/com/hotel/db/DBConnection.java`:
```java
URL      = "jdbc:mysql://localhost:3306/hotel_db?useSSL=false&serverTimezone=UTC"
USER     = "your_db_user"
PASSWORD = "your_db_password"
```

### 3. Get the MySQL JDBC driver
Download `mysql-connector-j-8.x.x.jar` from
<https://dev.mysql.com/downloads/connector/j/> and put it in a `lib/` folder.

### 4. Compile & run
From the `hotel/` directory:
```bash
javac -d out -cp "lib/*" $(find src/main/java -name "*.java")
java  -cp "out:lib/*" com.hotel.app.HotelApp
```
On Windows use `;` instead of `:` in the classpath.

## Menu Cheat-Sheet

```
 1. Room management         (add / update / delete / list)
 2. Customer management     (register / update / list)
 3. Book a room             (date-range availability check)
 4. Check-in                (BOOKED -> CHECKED_IN, room -> OCCUPIED)
 5. Check-out & bill        (CHECKED_IN -> CHECKED_OUT, room -> AVAILABLE, generate bill)
 6. Add extra charges       (food / services to an existing bill)
 7. Mark bill as PAID
 8. View all reservations
 9. View available rooms
 0. Exit
```

## Typical Flow

1. Register a customer (option 2).
2. Book a room with check-in/out dates (option 3).
3. On arrival: check-in (option 4) — room flips to OCCUPIED.
4. On departure: check-out + bill (option 5) — room flips back to AVAILABLE
   and a bill is generated using `price_per_day × actual stay days`.
5. Optionally add extras (option 6) and mark PAID (option 7).
