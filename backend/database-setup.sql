-- Create Campus Placement Database
CREATE DATABASE IF NOT EXISTS campus_placement;
USE campus_placement;

-- Create Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_is_verified (is_verified)
);

-- Create OTP Verifications Table
CREATE TABLE IF NOT EXISTS otp_verifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    otp VARCHAR(10) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_verified (verified),
    INDEX idx_expires_at (expires_at)
);

-- Create Companies Table
CREATE TABLE IF NOT EXISTS companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create Questions Table
CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    topic VARCHAR(100) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    leetcode_url VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_topic (topic),
    INDEX idx_difficulty (difficulty),
    INDEX idx_title (title)
);

-- Create Question Company Mapping Table
CREATE TABLE IF NOT EXISTS question_company_mapping (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_question_id (question_id),
    INDEX idx_company_id (company_id),
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    UNIQUE KEY unique_question_company (question_id, company_id)
);

-- Create Bookmarks Table
CREATE TABLE IF NOT EXISTS bookmarks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_question_id (question_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (question_id) REFERENCES questions(id),
    UNIQUE KEY unique_user_question (user_id, question_id)
);

-- Insert Companies
INSERT INTO companies (name) VALUES
('Atlassian'),
('Google'),
('Amazon'),
('Microsoft'),
('Facebook'),
('Apple'),
('Netflix'),
('Adobe'),
('Linkedin'),
('Uber');

-- Insert Questions
INSERT INTO questions (title, topic, difficulty, leetcode_url) VALUES
('Two Sum', 'Array', 'Easy', 'https://leetcode.com/problems/two-sum/'),
('Reverse Linked List', 'Linked List', 'Easy', 'https://leetcode.com/problems/reverse-linked-list/'),
('Valid Parentheses', 'Stack', 'Easy', 'https://leetcode.com/problems/valid-parentheses/'),
('Merge Two Sorted Lists', 'Linked List', 'Easy', 'https://leetcode.com/problems/merge-two-sorted-lists/'),
('Maximum Subarray', 'Array', 'Medium', 'https://leetcode.com/problems/maximum-subarray/'),
('Climbing Stairs', 'DP', 'Easy', 'https://leetcode.com/problems/climbing-stairs/'),
('Binary Tree Inorder Traversal', 'Tree', 'Easy', 'https://leetcode.com/problems/binary-tree-inorder-traversal/'),
('Same Tree', 'Tree', 'Easy', 'https://leetcode.com/problems/same-tree/'),
('Symmetric Tree', 'Tree', 'Easy', 'https://leetcode.com/problems/symmetric-tree/'),
('Maximum Depth of Binary Tree', 'Tree', 'Easy', 'https://leetcode.com/problems/maximum-depth-of-binary-tree/'),
('Best Time to Buy and Sell Stock', 'Array', 'Easy', 'https://leetcode.com/problems/best-time-to-buy-and-sell-stock/'),
('Valid Palindrome', 'String', 'Easy', 'https://leetcode.com/problems/valid-palindrome/'),
('Single Number', 'Array', 'Easy', 'https://leetcode.com/problems/single-number/'),
('Linked List Cycle', 'Linked List', 'Easy', 'https://leetcode.com/problems/linked-list-cycle/'),
('Min Stack', 'Stack', 'Easy', 'https://leetcode.com/problems/min-stack/'),
('Intersection of Two Linked Lists', 'Linked List', 'Easy', 'https://leetcode.com/problems/intersection-of-two-linked-lists/'),
('Majority Element', 'Array', 'Easy', 'https://leetcode.com/problems/majority-element/'),
('Excel Sheet Column Number', 'Math', 'Easy', 'https://leetcode.com/problems/excel-sheet-column-number/'),
('Happy Number', 'Math', 'Easy', 'https://leetcode.com/problems/happy-number/'),
('Factorial Trailing Zeroes', 'Math', 'Easy', 'https://leetcode.com/problems/factorial-trailing-zeroes/'),
('Find the Duplicate Number', 'Array', 'Medium', 'https://leetcode.com/problems/find-the-duplicate-number/'),
('Game of Life', 'Array', 'Medium', 'https://leetcode.com/problems/game-of-life/'),
('Word Search', 'Backtracking', 'Medium', 'https://leetcode.com/problems/word-search/'),
('Validate Binary Search Tree', 'Tree', 'Medium', 'https://leetcode.com/problems/validate-binary-search-tree/'),
('Insert Interval', 'Array', 'Medium', 'https://leetcode.com/problems/insert-interval/'),
('Sort List', 'Linked List', 'Medium', 'https://leetcode.com/problems/sort-list/'),
('LRU Cache', 'Design', 'Medium', 'https://leetcode.com/problems/lru-cache/'),
('Minimize Deviation in Array', 'Heap', 'Hard', 'https://leetcode.com/problems/minimize-deviation-in-array/'),
('Sliding Window Maximum', 'Heap', 'Hard', 'https://leetcode.com/problems/sliding-window-maximum/'),
('Median of Two Sorted Arrays', 'Array', 'Hard', 'https://leetcode.com/problems/median-of-two-sorted-arrays/');

-- Insert Question Company Mappings
-- Two Sum (1): Atlassian (1), Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (1, 1), (1, 2), (1, 3);
-- Reverse Linked List (2): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (2, 2), (2, 4), (2, 3);
-- Valid Parentheses (3): Google (2), Facebook (5), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (3, 2), (3, 5), (3, 3);
-- Merge Two Sorted Lists (4): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (4, 2), (4, 4), (4, 3);
-- Maximum Subarray (5): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (5, 2), (5, 4), (5, 3);
-- Climbing Stairs (6): Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (6, 2), (6, 3);
-- Binary Tree Inorder Traversal (7): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (7, 2), (7, 4), (7, 3);
-- Same Tree (8): Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (8, 2), (8, 3);
-- Symmetric Tree (9): Google (2), Microsoft (4)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (9, 2), (9, 4);
-- Maximum Depth of Binary Tree (10): Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (10, 2), (10, 3);
-- Best Time to Buy and Sell Stock (11): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (11, 2), (11, 4), (11, 3);
-- Valid Palindrome (12): Google (2), Facebook (5)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (12, 2), (12, 5);
-- Single Number (13): Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (13, 2), (13, 3);
-- Linked List Cycle (14): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (14, 2), (14, 4), (14, 3);
-- Min Stack (15): Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (15, 2), (15, 3);
-- Intersection of Two Linked Lists (16): Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (16, 2), (16, 3);
-- Majority Element (17): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (17, 2), (17, 4), (17, 3);
-- Excel Sheet Column Number (18): Google (2), Microsoft (4)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (18, 2), (18, 4);
-- Happy Number (19): Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (19, 2), (19, 3);
-- Factorial Trailing Zeroes (20): Google (2), Microsoft (4)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (20, 2), (20, 4);
-- Find the Duplicate Number (21): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (21, 2), (21, 4), (21, 3);
-- Game of Life (22): Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (22, 2), (22, 3);
-- Word Search (23): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (23, 2), (23, 4), (23, 3);
-- Validate Binary Search Tree (24): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (24, 2), (24, 4), (24, 3);
-- Insert Interval (25): Google (2), Facebook (5)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (25, 2), (25, 5);
-- Sort List (26): Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (26, 2), (26, 3);
-- LRU Cache (27): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (27, 2), (27, 4), (27, 3);
-- Minimize Deviation in Array (28): Google (2), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (28, 2), (28, 3);
-- Sliding Window Maximum (29): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (29, 2), (29, 4), (29, 3);
-- Median of Two Sorted Arrays (30): Google (2), Microsoft (4), Amazon (3)
INSERT INTO question_company_mapping (question_id, company_id) VALUES (30, 2), (30, 4), (30, 3);
