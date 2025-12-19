-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Generation Time: Dec 19, 2025 at 09:44 PM
-- Server version: 8.3.0
-- PHP Version: 8.2.18

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `research_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `researcher`
--

DROP TABLE IF EXISTS `researcher`;
CREATE TABLE IF NOT EXISTS `researcher` (
  `researcher_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `full_name` varchar(255) DEFAULT NULL,
  `role` varchar(50) DEFAULT 'RESEARCHER',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `last_login` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`researcher_id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `researcher`
--

INSERT INTO `researcher` (`researcher_id`, `username`, `password_hash`, `email`, `full_name`, `role`, `created_at`, `last_login`) VALUES
(34, 'alice', 'hash1', 'alice21@gmail.com', 'Alice Johnson', 'RESEARCHER', '2025-11-24 18:22:25', NULL),
(35, 'bob', 'hash2', 'bob@example.com', 'Bob Smith', 'RESEARCHER', '2025-11-24 18:22:25', NULL),
(36, 'carol', 'hash3', 'carol@example.com', 'Carol Lee', 'RESEARCHER', '2025-11-24 18:22:25', NULL),
(37, 'david', 'hash4', 'david@example.com', 'David Brown', 'RESEARCHER', '2025-11-24 18:22:25', NULL),
(38, 'eva', 'hash5', 'eva@example.com', 'Eva Green', 'RESEARCHER', '2025-11-24 18:22:25', NULL),
(39, 'frank', 'hash6', 'frank@example.com', 'Frank White', 'RESEARCHER', '2025-11-24 18:22:25', NULL),
(40, 'grace', 'hash7', 'grace@example.com', 'Grace Kim', 'RESEARCHER', '2025-11-24 18:22:25', NULL),
(41, 'henry', 'hash8', 'henry@example.com', 'Henry Ford', 'RESEARCHER', '2025-11-24 18:22:25', NULL),
(42, 'isabel', 'hash9', 'isabel@example.com', 'Isabel Moore', 'RESEARCHER', '2025-11-24 18:22:25', NULL),
(43, 'jack', 'hash10', 'jack@example.com', 'Jack Wilson', 'RESEARCHER', '2025-11-24 18:22:25', NULL),
(55, 'emma', 'emma123', 'emma@gmail.com', 'CLAUDINE', 'RESEARCHER', '2025-11-28 09:19:48', NULL),
(56, 'claudine', '123', 'claudine@gmail.com', 'EMMA', 'ADMIN', '2025-11-28 09:20:34', NULL),
(59, 'jsmith', 'password123', 'john.smith@university.edu', 'John Smith', 'RESEARCHER', '2025-11-30 07:08:46', NULL),
(60, 'mjones', 'password123', 'mary.jones@university.edu', 'Mary Jones', 'RESEARCHER', '2025-11-30 07:08:46', NULL),
(61, 'rbrown', 'password123', 'robert.brown@university.edu', 'Robert Brown', 'RESEARCHER', '2025-11-30 07:08:46', NULL),
(62, 'lwilson', 'password123', 'linda.wilson@university.edu', 'Linda Wilson', 'RESEARCHER', '2025-11-30 07:08:46', NULL),
(63, 'dgarcia', 'password123', 'david.garcia@university.edu', 'David Garcia', 'RESEARCHER', '2025-11-30 07:08:46', NULL),
(64, 'smartinez', 'password123', 'susan.martinez@university.edu', 'Susan Martinez', 'RESEARCHER', '2025-11-30 07:08:46', NULL),
(65, 'jlee', 'password123', 'james.lee@university.edu', 'James Lee', 'RESEARCHER', '2025-11-30 07:08:46', NULL),
(66, 'pthompson', 'password123', 'patricia.thompson@university.edu', 'Patricia Thompson', 'RESEARCHER', '2025-11-30 07:08:46', NULL),
(67, 'mwhite', 'password123', 'michael.white@university.edu', 'Michael White', 'RESEARCHER', '2025-11-30 07:08:46', NULL),
(68, 'eharris', 'password123', 'elizabeth.harris@university.edu', 'Elizabeth Harris', 'RESEARCHER', '2025-11-30 07:08:46', NULL);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
