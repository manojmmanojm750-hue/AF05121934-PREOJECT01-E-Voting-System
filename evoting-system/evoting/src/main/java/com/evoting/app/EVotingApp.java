package com.evoting.app;

import com.evoting.dao.CandidateDAO;
import com.evoting.dao.UserDAO;
import com.evoting.dao.VoteDAO;
import com.evoting.model.Candidate;
import com.evoting.model.User;
import com.evoting.service.PasswordUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console-driven entry point for the E-Voting System.
 *
 *   ┌───────────── Main Menu ─────────────┐
 *   │ 1. Register                         │
 *   │ 2. Login & Vote                     │
 *   │ 3. View Candidates                  │
 *   │ 4. View Results                     │
 *   │ 5. Admin: Add Candidate             │
 *   │ 6. Exit                             │
 *   └─────────────────────────────────────┘
 */
public class EVotingApp {

    private static final Scanner       sc           = new Scanner(System.in);
    private static final UserDAO       userDAO      = new UserDAO();
    private static final CandidateDAO  candidateDAO = new CandidateDAO();
    private static final VoteDAO       voteDAO      = new VoteDAO();

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("        WELCOME TO THE E-VOTING SYSTEM     ");
        System.out.println("===========================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": registerUser();   break;
                    case "2": loginAndVote();   break;
                    case "3": viewCandidates(); break;
                    case "4": viewResults();    break;
                    case "5": addCandidate();   break;
                    case "6": running = false;  break;
                    default : System.out.println("Invalid option. Try again.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }

        System.out.println("Goodbye!");
        sc.close();
    }

    // ------------------------------------------------------------ menu
    private static void printMenu() {
        System.out.println();
        System.out.println("------------- MAIN MENU -------------");
        System.out.println(" 1. Register as voter");
        System.out.println(" 2. Login & cast vote");
        System.out.println(" 3. View candidates");
        System.out.println(" 4. View results");
        System.out.println(" 5. Admin: add candidate");
        System.out.println(" 6. Exit");
        System.out.print("Choose an option: ");
    }

    // ------------------------------------------------------------ 1. register
    private static void registerUser() throws SQLException {
        System.out.println("\n--- Voter Registration ---");
        System.out.print("Full name: ");
        String name = sc.nextLine().trim();
        System.out.print("Email:     ");
        String email = sc.nextLine().trim();
        System.out.print("Password:  ");
        String pwd = sc.nextLine();

        if (name.isEmpty() || email.isEmpty() || pwd.length() < 4) {
            System.out.println("Invalid input. Password must be at least 4 chars.");
            return;
        }

        User user = new User(0, name, email, PasswordUtil.hash(pwd), false);
        boolean ok = userDAO.registerUser(user);

        if (ok) System.out.println("Registered successfully. Your user ID is " + user.getUserId());
        else    System.out.println("Registration failed. Email may already be in use.");
    }

    // ------------------------------------------------------------ 2. login + vote
    private static void loginAndVote() throws SQLException {
        System.out.println("\n--- Voter Login ---");
        System.out.print("Email:    ");
        String email = sc.nextLine().trim();
        System.out.print("Password: ");
        String pwd   = sc.nextLine();

        User user = userDAO.login(email, PasswordUtil.hash(pwd));
        if (user == null) {
            System.out.println("Invalid credentials.");
            return;
        }
        System.out.println("Welcome, " + user.getName() + "!");

        if (user.hasVoted() || userDAO.hasUserVoted(user.getUserId())) {
            System.out.println("You have already cast your vote. Thank you!");
            return;
        }

        List<Candidate> candidates = candidateDAO.getAllCandidates();
        if (candidates.isEmpty()) {
            System.out.println("No candidates available right now.");
            return;
        }

        System.out.println("\nAvailable Candidates:");
        candidates.forEach(c -> System.out.println("  " + c));

        System.out.print("Enter candidate ID to vote for: ");
        int candidateId;
        try {
            candidateId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid candidate ID.");
            return;
        }

        boolean ok = voteDAO.castVote(user.getUserId(), candidateId);
        if (ok) System.out.println("Vote cast successfully. Thank you for participating!");
        else    System.out.println("Vote could not be recorded (already voted or invalid candidate).");
    }

    // ------------------------------------------------------------ 3. view candidates
    private static void viewCandidates() throws SQLException {
        System.out.println("\n--- Candidates ---");
        List<Candidate> list = candidateDAO.getAllCandidates();
        if (list.isEmpty()) System.out.println("No candidates registered yet.");
        else                list.forEach(c -> System.out.println("  " + c));
    }

    // ------------------------------------------------------------ 4. view results
    private static void viewResults() throws SQLException {
        System.out.println("\n--- Election Results ---");
        Map<String, Integer> results = voteDAO.getResults();
        if (results.isEmpty()) {
            System.out.println("No candidates / votes available.");
            return;
        }
        results.forEach((label, count) ->
            System.out.printf("  %-40s : %d vote(s)%n", label, count));

        String winner = voteDAO.getWinner();
        System.out.println();
        if (winner != null) System.out.println("WINNER -> " + winner);
        else                System.out.println("No votes cast yet.");
    }

    // ------------------------------------------------------------ 5. add candidate
    private static void addCandidate() throws SQLException {
        System.out.println("\n--- Add Candidate ---");
        System.out.print("Candidate name: ");
        String name = sc.nextLine().trim();
        System.out.print("Party:          ");
        String party = sc.nextLine().trim();

        if (name.isEmpty() || party.isEmpty()) {
            System.out.println("Both fields are required.");
            return;
        }

        Candidate c = new Candidate(0, name, party);
        if (candidateDAO.addCandidate(c))
            System.out.println("Candidate added with ID " + c.getCandidateId());
        else
            System.out.println("Failed to add candidate.");
    }
}
