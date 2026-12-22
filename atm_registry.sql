-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Server version:               9.7.0 - MySQL Community Server - GPL
-- Server OS:                    Win64
-- HeidiSQL Version:             12.17.0.7270
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Dumping database structure for atm_registry
CREATE DATABASE IF NOT EXISTS `atm_registry` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `atm_registry`;

-- Dumping structure for table atm_registry.atm
CREATE TABLE IF NOT EXISTS `atm` (
  `atm_id` varchar(255) NOT NULL,
  `model` varchar(255) DEFAULT NULL,
  `region_code` varchar(255) DEFAULT NULL,
  `site_id` varchar(255) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `vendor_ref` varchar(255) DEFAULT NULL,
  `activated_at` datetime(6) DEFAULT NULL,
  `approved_at` datetime(6) DEFAULT NULL,
  `approved_by` varchar(255) DEFAULT NULL,
  `commissioned_at` datetime(6) DEFAULT NULL,
  `commissioned_by` varchar(255) DEFAULT NULL,
  `commissioning_reference` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `decommissioned_at` datetime(6) DEFAULT NULL,
  `submitted_at` datetime(6) DEFAULT NULL,
  `suspended_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`atm_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_registry.atm: ~4 rows (approximately)
INSERT INTO `atm` (`atm_id`, `model`, `region_code`, `site_id`, `status`, `vendor_ref`, `activated_at`, `approved_at`, `approved_by`, `commissioned_at`, `commissioned_by`, `commissioning_reference`, `created_at`, `decommissioned_at`, `submitted_at`, `suspended_at`) VALUES
	('ATM104', 'NCR', 'WEST', 'SITE004', 'DRAFT', 'VENDOR004', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
	('ATM106', 'NCR', 'WEST', 'SITE006', 'INACTIVE', 'VENDOR006', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
	('ATM107', 'NCR', 'SOUTH', 'SITE007', 'DRAFT', 'VENDOR007', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
	('ATM200', 'NCR-2026', 'MH', 'SITE200', 'SUBMITTED', 'VENDOR001', NULL, NULL, NULL, NULL, NULL, NULL, '2026-12-22 10:14:57.988445', NULL, '2026-12-22 10:16:14.593320', NULL);

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
