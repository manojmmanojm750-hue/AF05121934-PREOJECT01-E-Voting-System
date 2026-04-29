-- ======================================================
-- E-Voting System - Database Schema
-- Compatible with MySQL 8+ / MariaDB
-- ======================================================

CREATE DATABASE IF NOT EXISTS evoting_db;
USE evoting_db;

-- ----------------------------
-- Users (Voters) Table
-- ----------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,           -- stored as SHA-256 hash
    has_voted   BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------
-- Candidates Table
-- ----------------------------
CREATE TABLE IF NOT EXISTS candidates (
    candidate_id INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    party        VARCHAR(100) NOT NULL
);

-- ----------------------------
-- Votes Table
-- ----------------------------
CREATE TABLE IF NOT EXISTS votes (
    vote_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL UNIQUE,            -- ensures one vote per user
    candidate_id INT NOT NULL,
    voted_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vote_user      FOREIGN KEY (user_id)      REFERENCES users(user_id)      ON DELETE CASCADE,
    CONSTRAINT fk_vote_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id) ON DELETE CASCADE
);

-- ----------------------------
-- Sample Candidates (optional)
-- ----------------------------
INSERT INTO candidates (name, party) VALUES
    ('Alice Johnson', 'Progressive Party'),
    ('Bob Smith',     'Conservative Party'),
    ('Carol Davis',   'Liberal Party'),
    ('David Lee',     'Independent');
