package com.hotel.app;

import com.hotel.dao.CustomerDAO;
import com.hotel.dao.ReservationDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Customer;
import com.hotel.model.Reservation;
import com.hotel.model.Room;
import com.hotel.service.BillingService;
import com.hotel.service.HotelService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Console-driven Hotel Reservation System.
 *
 *   ┌─────────────── Main Menu ───────────────┐
 *   │ 1. Room management                      │
 *   │ 2. Customer management                  │
 *   │ 3. Book a room                          │
 *   │ 4. Check-in                             │
 *   │ 5. Check-out & generate bill            │
 *   │ 6. Add extra charges to a bill          │
 *   │ 7. Mark bill as PAID                    │
 *   │ 8. View all reservations                │
 *   │ 9. View available rooms                 │
 *   │ 0. Exit                                 │
 *   └─────────────────────────────────────────┘
 */
public class HotelApp {

    private static final Scanner sc = new Scanner(System.in);

    private static final RoomDAO         roomDAO     = new RoomDAO();
    private static final CustomerDAO     customerDAO = new CustomerDAO();
    private static final ReservationDAO  resDAO      = new ReservationDAO();
    private static final HotelService    hotel       = new HotelService();
    private static final BillingService  billing     = new BillingService();

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("        HOTEL RESERVATION MANAGEMENT SYSTEM      ");
        System.out.println("=================================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": roomMenu();          break;
                    case "2": customerMenu();      break;
                    case "3": bookRoom();          break;
                    case "4": doCheckIn();         break;
                    case "5": doCheckOutAndBill(); break;
                    case "6": addExtraCharges();   break;
                    case "7": payBill();           break;
                    case "8": viewReservations();  break;
                    case "9": viewAvailable();     break;
                    case "0": running = false;     break;
                    default : System.out.println("Invalid option.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
        sc.close();
    }

    // -------------------------------------------------- main menu
    private static void printMenu() {
        System.out.println();
        System.out.println("------------- MAIN MENU -------------");
        System.out.println(" 1. Room management");
        System.out.println(" 2. Customer management");
        System.out.println(" 3. Book a room");
        System.out.println(" 4. Check-in");
        System.out.println(" 5. Check-out & generate bill");
        System.out.println(" 6. Add extra charges to a bill");
        System.out.println(" 7. Mark bill as PAID");
        System.out.println(" 8. View all reservations");
        System.out.println(" 9. View available rooms");
        System.out.println(" 0. Exit");
        System.out.print("Choose an option: ");
    }

    // -------------------------------------------------- 1. room management
    private static void roomMenu() throws SQLException {
        System.out.println("\n--- Room Management ---");
        System.out.println(" 1. Add room");
        System.out.println(" 2. Update room");
        System.out.println(" 3. Delete room");
        System.out.println(" 4. View all rooms");
        System.out.println(" 5. View available rooms");
        System.out.println(" 6. View occupied rooms");
        System.out.print("Choose: ");
        switch (sc.nextLine().trim()) {
            case "1": addRoom();            break;
            case "2": updateRoom();         break;
            case "3": deleteRoom();         break;
            case "4": print(roomDAO.getAllRooms());       break;
            case "5": print(roomDAO.getAvailableRooms()); break;
            case "6": print(roomDAO.getOccupiedRooms());  break;
            default : System.out.println("Invalid.");
        }
    }

    private static void addRoom() throws SQLException {
        System.out.print("Room type (SINGLE/DOUBLE/SUITE): ");
        String type = sc.nextLine().trim().toUpperCase();
        System.out.print("Price per day: ");
        BigDecimal price = new BigDecimal(sc.nextLine().trim());

        Room r = new Room(0, type, price, "AVAILABLE");
        if (roomDAO.addRoom(r)) System.out.println("Room added with ID " + r.getRoomId());
        else                    System.out.println("Failed to add room.");
    }

    private static void updateRoom() throws SQLException {
        System.out.print("Room ID to update: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Room r = roomDAO.getRoomById(id);
        if (r == null) { System.out.println("Room not found."); return; }

        System.out.print("New type [" + r.getRoomType() + "]: ");
        String type = sc.nextLine().trim();
        if (!type.isEmpty()) r.setRoomType(type.toUpperCase());

        System.out.print("New price [" + r.getPricePerDay() + "]: ");
        String price = sc.nextLine().trim();
        if (!price.isEmpty()) r.setPricePerDay(new BigDecimal(price));

        System.out.print("New status [" + r.getStatus() + "]: ");
        String status = sc.nextLine().trim();
        if (!status.isEmpty()) r.setStatus(status.toUpperCase());

        System.out.println(roomDAO.updateRoom(r) ? "Updated." : "Update failed.");
    }

    private static void deleteRoom() throws SQLException {
        System.out.print("Room ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(roomDAO.deleteRoom(id) ? "Deleted." : "Delete failed.");
    }

    // -------------------------------------------------- 2. customer management
    private static void customerMenu() throws SQLException {
        System.out.println("\n--- Customer Management ---");
        System.out.println(" 1. Register customer");
        System.out.println(" 2. Update customer");
        System.out.println(" 3. View all customers");
        System.out.print("Choose: ");
        switch (sc.nextLine().trim()) {
            case "1": registerCustomer();   break;
            case "2": updateCustomer();     break;
            case "3":
                List<Customer> list = customerDAO.getAllCustomers();
                if (list.isEmpty()) System.out.println("No customers.");
                else                list.forEach(System.out::println);
                break;
            default : System.out.println("Invalid.");
        }
    }

    private static void registerCustomer() throws SQLException {
        System.out.print("Name:     "); String name  = sc.nextLine().trim();
        System.out.print("Phone:    "); String phone = sc.nextLine().trim();
        System.out.print("Email:    "); String email = sc.nextLine().trim();
        System.out.print("ID proof: "); String idp   = sc.nextLine().trim();

        Customer c = new Customer(0, name, phone, email, idp);
        if (customerDAO.registerCustomer(c))
            System.out.println("Customer registered with ID " + c.getCustomerId());
        else
            System.out.println("Failed (email may already exist).");
    }

    private static void updateCustomer() throws SQLException {
        System.out.print("Customer ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Customer c = customerDAO.getCustomerById(id);
        if (c == null) { System.out.println("Not found."); return; }

        System.out.print("Name [" + c.getName() + "]: ");     String s = sc.nextLine().trim(); if (!s.isEmpty()) c.setName(s);
        System.out.print("Phone [" + c.getPhone() + "]: ");   s = sc.nextLine().trim();        if (!s.isEmpty()) c.setPhone(s);
        System.out.print("Email [" + c.getEmail() + "]: ");   s = sc.nextLine().trim();        if (!s.isEmpty()) c.setEmail(s);
        System.out.print("ID proof [" + c.getIdProof() + "]: "); s = sc.nextLine().trim();     if (!s.isEmpty()) c.setIdProof(s);

        System.out.println(customerDAO.updateCustomer(c) ? "Updated." : "Update failed.");
    }

    // -------------------------------------------------- 3. booking
    private static void bookRoom() throws SQLException {
        System.out.println("\n--- Book a Room ---");
        System.out.print("Customer ID: ");
        int custId = Integer.parseInt(sc.nextLine().trim());
        if (customerDAO.getCustomerById(custId) == null) {
            System.out.println("Customer not found.");
            return;
        }

        System.out.print("Room ID:     ");
        int roomId = Integer.parseInt(sc.nextLine().trim());
        if (roomDAO.getRoomById(roomId) == null) {
            System.out.println("Room not found.");
            return;
        }

        System.out.print("Check-in date  (YYYY-MM-DD): ");
        LocalDate in  = LocalDate.parse(sc.nextLine().trim());
        System.out.print("Check-out date (YYYY-MM-DD): ");
        LocalDate out = LocalDate.parse(sc.nextLine().trim());

        if (!out.isAfter(in)) {
            System.out.println("Check-out must be after check-in.");
            return;
        }

        if (!resDAO.isRoomAvailable(roomId, in, out)) {
            System.out.println("Sorry — that room is not available for those dates.");
            return;
        }

        Reservation r = new Reservation(0, custId, roomId, in, out, "BOOKED");
        int id = resDAO.bookRoom(r);
        if (id > 0) System.out.println("Booking confirmed. Reservation ID: " + id);
        else        System.out.println("Booking failed (overlap).");
    }

    // -------------------------------------------------- 4. check-in
    private static void doCheckIn() throws SQLException {
        System.out.print("Reservation ID to check-in: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(hotel.checkIn(id) ? "Checked-in successfully." : "Check-in failed.");
    }

    // -------------------------------------------------- 5. check-out + bill
    private static void doCheckOutAndBill() throws SQLException {
        System.out.print("Reservation ID to check-out: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        if (!hotel.checkOut(id)) {
            System.out.println("Check-out failed (was the guest checked-in?).");
            return;
        }

        System.out.print("Extra charges (food/services), 0 for none: ");
        BigDecimal extras = new BigDecimal(sc.nextLine().trim());

        var bill = billing.generateBill(id, extras);
        System.out.println("Check-out complete. " + bill);
    }

    // -------------------------------------------------- 6. extra charges
    private static void addExtraCharges() throws SQLException {
        System.out.print("Bill ID: ");
        int billId = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Extra amount to add: ");
        BigDecimal extra = new BigDecimal(sc.nextLine().trim());
        // delegate to BillDAO via a small inline call
        System.out.println(new com.hotel.dao.BillDAO().addExtraCharges(billId, extra)
                ? "Extras added." : "Failed.");
    }

    // -------------------------------------------------- 7. pay
    private static void payBill() throws SQLException {
        System.out.print("Bill ID: ");
        int billId = Integer.parseInt(sc.nextLine().trim());
        System.out.println(new com.hotel.dao.BillDAO().markPaid(billId)
                ? "Marked PAID." : "Failed.");
    }

    // -------------------------------------------------- 8. reservations
    private static void viewReservations() throws SQLException {
        List<Reservation> list = resDAO.getAllReservations();
        if (list.isEmpty()) { System.out.println("No reservations."); return; }
        list.forEach(System.out::println);
    }

    // -------------------------------------------------- 9. available rooms
    private static void viewAvailable() throws SQLException {
        print(roomDAO.getAvailableRooms());
    }

    private static void print(List<Room> rooms) {
        if (rooms.isEmpty()) System.out.println("No rooms.");
        else                 rooms.forEach(System.out::println);
    }
}
