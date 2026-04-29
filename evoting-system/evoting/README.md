# E-Voting System (Java + JDBC + MySQL)

A secure, database-driven console application that lets users register, log in,
and cast a single vote for the candidate of their choice. Vote counts and the
winner are computed from the database in real time.

## Features

| # | Feature | Notes |
|---|---------|-------|
| 1 | User registration & authentication | SHA-256 password hashing, unique email |
| 2 | Candidate management | Add candidates and list them |
| 3 | Voting | Authenticated users cast exactly one vote (enforced by `UNIQUE` + transaction) |
| 4 | Results & winner | Aggregated vote counts with the winning candidate |

Data integrity is guaranteed by a **JDBC transaction** in `VoteDAO.castVote()`
that locks the voter row (`SELECT … FOR UPDATE`), inserts the vote, and flips
`has_voted` atomically — rolling back on any error.

## Project Layout

```
evoting/
├── sql/
│   └── schema.sql                # Database & tables
└── src/main/java/com/evoting/
    ├── app/EVotingApp.java       # Console entry point (main)
    ├── db/DBConnection.java      # JDBC connection helper
    ├── dao/
    │   ├── UserDAO.java
    │   ├── CandidateDAO.java
    │   └── VoteDAO.java          # Transactional vote casting
    ├── model/
    │   ├── User.java
    │   ├── Candidate.java
    │   └── Vote.java
    └── service/
        └── PasswordUtil.java     # SHA-256 hashing
```

## Database Schema

```
users(user_id PK, name, email UNIQUE, password, has_voted, created_at)
candidates(candidate_id PK, name, party)
votes(vote_id PK, user_id UNIQUE FK, candidate_id FK, voted_at)
```

The `UNIQUE` constraint on `votes.user_id` is the database-level guarantee that
**no user can vote twice**, even under race conditions.

## Setup

### 1. Create the database

```bash
mysql -u root -p < sql/schema.sql
```

### 2. Configure credentials

Edit `src/main/java/com/evoting/db/DBConnection.java` and set:

```java
URL      = "jdbc:mysql://localhost:3306/evoting_db?useSSL=false&serverTimezone=UTC"
USER     = "your_db_user"
PASSWORD = "your_db_password"
```

### 3. Download the MySQL JDBC driver

Get `mysql-connector-j-8.x.x.jar` from
<https://dev.mysql.com/downloads/connector/j/> and place it in a `lib/` folder.

### 4. Compile & run

From the `evoting/` directory:

```bash
# Compile
javac -d out -cp "lib/*" $(find src/main/java -name "*.java")

# Run
java -cp "out:lib/*" com.evoting.app.EVotingApp
```

On Windows, use `;` instead of `:` in the classpath:

```cmd
java -cp "out;lib/*" com.evoting.app.EVotingApp
```

## Usage

```
------------- MAIN MENU -------------
 1. Register as voter
 2. Login & cast vote
 3. View candidates
 4. View results
 5. Admin: add candidate
 6. Exit
```

1. Register one or more voters (option 1).
2. Optionally add candidates (option 5) — sample candidates are pre-seeded.
3. Log in and cast a vote (option 2).
4. View the live results and winner (option 4).

## Security & Integrity Highlights

- **Prepared statements** everywhere — no SQL injection.
- **Hashed passwords** (SHA-256) — plaintext is never stored.
- **`SELECT … FOR UPDATE`** locks the voter row during voting.
- **Transactions with rollback** on any failure path.
- **Database-level `UNIQUE(user_id)`** in `votes` enforces single-vote rule.
- **Foreign keys with `ON DELETE CASCADE`** keep referential integrity.
