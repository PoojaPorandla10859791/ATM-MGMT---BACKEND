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


-- Dumping database structure for atm_alerts
CREATE DATABASE IF NOT EXISTS `atm_alerts` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `atm_alerts`;

-- Dumping structure for table atm_alerts.alert
CREATE TABLE IF NOT EXISTS `alert` (
  `alert_id` bigint NOT NULL AUTO_INCREMENT,
  `acknowledged_at` datetime(6) DEFAULT NULL,
  `alert_type` varchar(255) DEFAULT NULL,
  `atm_id` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `escalated_at` datetime(6) DEFAULT NULL,
  `message` varchar(255) DEFAULT NULL,
  `severity` enum('CRITICAL','HIGH','LOW','MEDIUM') DEFAULT NULL,
  `status` enum('ACKNOWLEDGED','ESCALATED','NEW') DEFAULT NULL,
  PRIMARY KEY (`alert_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_alerts.alert: ~3 rows (approximately)
INSERT INTO `alert` (`alert_id`, `acknowledged_at`, `alert_type`, `atm_id`, `created_at`, `escalated_at`, `message`, `severity`, `status`) VALUES
	(1, '2026-12-22 09:34:12.831766', 'LOW_CASH', 'ATM107', '2026-12-22 09:32:44.000000', '2026-12-22 09:34:56.988004', 'ATM cash balance below threshold', 'HIGH', 'ESCALATED'),
	(2, NULL, 'DEVICE_FAULT', 'ATM106', '2026-12-22 09:32:44.000000', NULL, 'Simulated cash dispenser malfunction', 'CRITICAL', 'NEW'),
	(3, NULL, 'HEARTBEAT_MISSED', 'ATM108', '2026-12-22 09:32:44.000000', NULL, 'Simulated ATM heartbeat not received', 'MEDIUM', 'NEW');


-- Dumping database structure for atm_cash_balance
CREATE DATABASE IF NOT EXISTS `atm_cash_balance` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `atm_cash_balance`;

-- Dumping structure for table atm_cash_balance.atm_cash_balance
CREATE TABLE IF NOT EXISTS `atm_cash_balance` (
  `atm_id` varchar(255) NOT NULL,
  `currency` varchar(255) DEFAULT NULL,
  `last_updated` datetime(6) DEFAULT NULL,
  `low_cash_threshold` decimal(19,2) DEFAULT NULL,
  `total_cash` decimal(19,2) DEFAULT NULL,
  PRIMARY KEY (`atm_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_cash_balance.atm_cash_balance: ~3 rows (approximately)
INSERT INTO `atm_cash_balance` (`atm_id`, `currency`, `last_updated`, `low_cash_threshold`, `total_cash`) VALUES
	('ATM106', 'INR', '2026-12-22 10:54:54.000000', 100000.00, 500000.00),
	('ATM107', 'INR', '2026-12-21 15:00:37.000000', 100000.00, 50000.00),
	('ATM108', 'INR', '2026-12-21 15:00:37.000000', 100000.00, 250000.00);

-- Dumping structure for table atm_cash_balance.cash_cassette
CREATE TABLE IF NOT EXISTS `cash_cassette` (
  `cassette_id` bigint NOT NULL AUTO_INCREMENT,
  `atm_id` varchar(255) DEFAULT NULL,
  `denomination` int DEFAULT NULL,
  `last_updated` datetime(6) DEFAULT NULL,
  `note_count` int DEFAULT NULL,
  `total_amount` decimal(19,2) DEFAULT NULL,
  PRIMARY KEY (`cassette_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_cash_balance.cash_cassette: ~4 rows (approximately)
INSERT INTO `cash_cassette` (`cassette_id`, `atm_id`, `denomination`, `last_updated`, `note_count`, `total_amount`) VALUES
	(1, 'ATM106', 500, '2026-12-21 15:01:15.000000', 600, 300000.00),
	(2, 'ATM106', 200, '2026-12-21 15:01:15.000000', 1000, 200000.00),
	(3, 'ATM107', 500, '2026-12-21 15:01:15.000000', 100, 50000.00),
	(4, 'ATM108', 500, '2026-12-21 15:01:15.000000', 500, 250000.00);

-- Dumping structure for table atm_cash_balance.cash_movement
CREATE TABLE IF NOT EXISTS `cash_movement` (
  `movement_id` bigint NOT NULL AUTO_INCREMENT,
  `amount` decimal(19,2) NOT NULL,
  `atm_id` varchar(255) NOT NULL,
  `currency` varchar(255) NOT NULL,
  `movement_time` datetime(6) NOT NULL,
  `movement_type` varchar(255) NOT NULL,
  `reference_id` varchar(255) NOT NULL,
  PRIMARY KEY (`movement_id`),
  UNIQUE KEY `uk_cash_movement_reference` (`reference_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_cash_balance.cash_movement: ~0 rows (approximately)

-- Dumping structure for table atm_cash_balance.cash_observation
CREATE TABLE IF NOT EXISTS `cash_observation` (
  `observation_id` bigint NOT NULL AUTO_INCREMENT,
  `atm_id` varchar(255) DEFAULT NULL,
  `currency` varchar(255) DEFAULT NULL,
  `observation_time` datetime(6) DEFAULT NULL,
  `observed_cash` decimal(19,2) DEFAULT NULL,
  `source` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`observation_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_cash_balance.cash_observation: ~0 rows (approximately)
INSERT INTO `cash_observation` (`observation_id`, `atm_id`, `currency`, `observation_time`, `observed_cash`, `source`) VALUES
	(1, 'ATM106', 'INR', '2026-12-21 15:04:29.649319', 350000.00, 'SIMULATED');


-- Dumping database structure for atm_faults
CREATE DATABASE IF NOT EXISTS `atm_faults` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `atm_faults`;

-- Dumping structure for table atm_faults.fault_ticket
CREATE TABLE IF NOT EXISTS `fault_ticket` (
  `ticket_id` bigint NOT NULL AUTO_INCREMENT,
  `assigned_technician` varchar(255) DEFAULT NULL,
  `atm_id` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `fault_type` varchar(255) DEFAULT NULL,
  `resolved_at` datetime(6) DEFAULT NULL,
  `status` enum('ASSIGNED','CLOSED','IN_PROGRESS','OPEN','RESOLVED') DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `evidence_reference` varchar(255) DEFAULT NULL,
  `resolution_notes` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`ticket_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_faults.fault_ticket: ~1 rows (approximately)
INSERT INTO `fault_ticket` (`ticket_id`, `assigned_technician`, `atm_id`, `created_at`, `description`, `fault_type`, `resolved_at`, `status`, `updated_at`, `evidence_reference`, `resolution_notes`) VALUES
	(1, 'Technician A', 'ATM106', '2026-12-21 21:57:59.831965', 'Simulated cash dispenser malfunction', 'DISPENSER_ERROR', '2026-12-21 22:02:48.386688', 'RESOLVED', '2026-12-21 22:02:48.386688', NULL, NULL);


-- Dumping database structure for atm_monitoring
CREATE DATABASE IF NOT EXISTS `atm_monitoring` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `atm_monitoring`;

-- Dumping structure for table atm_monitoring.atm_health
CREATE TABLE IF NOT EXISTS `atm_health` (
  `atm_id` varchar(255) NOT NULL,
  `connectivity_status` varchar(255) DEFAULT NULL,
  `device_status` varchar(255) DEFAULT NULL,
  `last_heartbeat` datetime(6) DEFAULT NULL,
  `last_updated` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`atm_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_monitoring.atm_health: ~3 rows (approximately)
INSERT INTO `atm_health` (`atm_id`, `connectivity_status`, `device_status`, `last_heartbeat`, `last_updated`) VALUES
	('ATM106', 'OFFLINE', 'HEALTHY', '2026-12-21 12:39:22.000000', '2026-12-22 10:24:07.066021'),
	('ATM107', 'OFFLINE', 'FAULTY', '2026-12-21 12:09:22.000000', '2026-12-21 12:39:22.000000'),
	('ATM108', 'OFFLINE', 'HEALTHY', '2026-12-21 12:39:22.000000', '2026-12-22 10:24:07.066021');

-- Dumping structure for table atm_monitoring.monitoring_event
CREATE TABLE IF NOT EXISTS `monitoring_event` (
  `event_id` bigint NOT NULL AUTO_INCREMENT,
  `atm_id` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `event_time` datetime(6) DEFAULT NULL,
  `event_type` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`event_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_monitoring.monitoring_event: ~5 rows (approximately)
INSERT INTO `monitoring_event` (`event_id`, `atm_id`, `description`, `event_time`, `event_type`) VALUES
	(1, 'ATM106', 'ATM connection established', '2026-12-21 13:05:02.000000', 'ONLINE'),
	(2, 'ATM106', 'Heartbeat received successfully', '2026-12-21 13:00:02.000000', 'HEARTBEAT'),
	(3, 'ATM107', 'ATM connection lost', '2026-12-21 12:35:02.000000', 'OFFLINE'),
	(4, 'ATM106', 'ATM heartbeat timeout exceeded', '2026-12-22 10:24:07.066021', 'HEARTBEAT_MISSED'),
	(5, 'ATM108', 'ATM heartbeat timeout exceeded', '2026-12-22 10:24:07.066021', 'HEARTBEAT_MISSED');


-- Dumping database structure for atm_reconciliation
CREATE DATABASE IF NOT EXISTS `atm_reconciliation` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `atm_reconciliation`;

-- Dumping structure for table atm_reconciliation.reconciliation_exception
CREATE TABLE IF NOT EXISTS `reconciliation_exception` (
  `exception_id` bigint NOT NULL AUTO_INCREMENT,
  `actual_amount` decimal(19,2) DEFAULT NULL,
  `atm_id` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `difference_amount` decimal(19,2) DEFAULT NULL,
  `expected_amount` decimal(19,2) DEFAULT NULL,
  `resolution_notes` varchar(255) DEFAULT NULL,
  `resolved_at` datetime(6) DEFAULT NULL,
  `run_id` bigint DEFAULT NULL,
  `status` enum('OPEN','RESOLVED','UNDER_INVESTIGATION') DEFAULT NULL,
  `transaction_id` bigint DEFAULT NULL,
  PRIMARY KEY (`exception_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_reconciliation.reconciliation_exception: ~2 rows (approximately)
INSERT INTO `reconciliation_exception` (`exception_id`, `actual_amount`, `atm_id`, `created_at`, `difference_amount`, `expected_amount`, `resolution_notes`, `resolved_at`, `run_id`, `status`, `transaction_id`) VALUES
	(1, 5000.00, 'ATM106', '2026-12-21 22:48:17.000000', 5000.00, 10000.00, 'Simulated discrepancy investigated and resolved', '2026-12-21 22:52:12.790456', 1, 'RESOLVED', 2),
	(2, 0.00, 'ATM107', '2026-12-21 22:48:17.000000', 5000.00, 5000.00, NULL, NULL, 1, 'OPEN', 3);

-- Dumping structure for table atm_reconciliation.reconciliation_run
CREATE TABLE IF NOT EXISTS `reconciliation_run` (
  `run_id` bigint NOT NULL AUTO_INCREMENT,
  `completed_at` datetime(6) DEFAULT NULL,
  `exception_count` int DEFAULT NULL,
  `started_at` datetime(6) DEFAULT NULL,
  `status` enum('COMPLETED','FAILED','STARTED') DEFAULT NULL,
  `total_transactions` int DEFAULT NULL,
  PRIMARY KEY (`run_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_reconciliation.reconciliation_run: ~1 rows (approximately)
INSERT INTO `reconciliation_run` (`run_id`, `completed_at`, `exception_count`, `started_at`, `status`, `total_transactions`) VALUES
	(1, '2026-12-21 22:49:20.000000', 2, '2026-12-21 22:47:38.569843', 'COMPLETED', 100);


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


-- Dumping database structure for atm_replenishment
CREATE DATABASE IF NOT EXISTS `atm_replenishment` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `atm_replenishment`;

-- Dumping structure for table atm_replenishment.outbox_event
CREATE TABLE IF NOT EXISTS `outbox_event` (
  `event_id` varchar(36) NOT NULL,
  `aggregate_id` varchar(255) NOT NULL,
  `aggregate_type` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `event_type` varchar(255) NOT NULL,
  `last_error` varchar(1000) DEFAULT NULL,
  `payload` text NOT NULL,
  `published_at` datetime(6) DEFAULT NULL,
  `retry_count` int NOT NULL,
  `status` enum('FAILED','PENDING','PUBLISHED') NOT NULL,
  PRIMARY KEY (`event_id`),
  KEY `idx_outbox_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_replenishment.outbox_event: ~0 rows (approximately)

-- Dumping structure for table atm_replenishment.replenishment_request
CREATE TABLE IF NOT EXISTS `replenishment_request` (
  `request_id` bigint NOT NULL AUTO_INCREMENT,
  `atm_id` varchar(255) DEFAULT NULL,
  `cancelled_at` datetime(6) DEFAULT NULL,
  `currency` varchar(255) DEFAULT NULL,
  `dispatched_at` datetime(6) DEFAULT NULL,
  `requested_amount` decimal(19,2) DEFAULT NULL,
  `requested_at` datetime(6) DEFAULT NULL,
  `scheduled_at` datetime(6) DEFAULT NULL,
  `status` enum('REQUESTED','APPROVED','SCHEDULED','DISPATCHED','ARRIVED','LOADED','VERIFICATION_PENDING','VERIFIED','CANCELLED') DEFAULT NULL,
  `verified_at` datetime(6) DEFAULT NULL,
  `approved_at` datetime(6) DEFAULT NULL,
  `approved_by` varchar(255) DEFAULT NULL,
  `arrived_at` datetime(6) DEFAULT NULL,
  `handoff_reference` varchar(255) DEFAULT NULL,
  `loaded_at` datetime(6) DEFAULT NULL,
  `requested_by` varchar(255) DEFAULT NULL,
  `scheduled_for` datetime(6) DEFAULT NULL,
  `verification_reference` varchar(255) DEFAULT NULL,
  `verified_by` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`request_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_replenishment.replenishment_request: ~2 rows (approximately)
INSERT INTO `replenishment_request` (`request_id`, `atm_id`, `cancelled_at`, `currency`, `dispatched_at`, `requested_amount`, `requested_at`, `scheduled_at`, `status`, `verified_at`, `approved_at`, `approved_by`, `arrived_at`, `handoff_reference`, `loaded_at`, `requested_by`, `scheduled_for`, `verification_reference`, `verified_by`) VALUES
	(1, 'ATM106', NULL, 'INR', '2026-12-21 17:17:00.325838', 200000.00, '2026-12-21 17:12:03.107374', '2027-01-15 10:30:00.000000', 'VERIFIED', '2026-12-21 20:55:24.633021', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
	(2, 'ATM107', '2026-12-21 20:56:39.859999', 'INR', NULL, 100000.00, '2026-12-21 20:56:22.543551', NULL, 'CANCELLED', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);

-- Dumping structure for table atm_replenishment.replenishment_request_backup
CREATE TABLE IF NOT EXISTS `replenishment_request_backup` (
  `request_id` bigint NOT NULL DEFAULT '0',
  `atm_id` varchar(255) DEFAULT NULL,
  `cancelled_at` datetime(6) DEFAULT NULL,
  `currency` varchar(255) DEFAULT NULL,
  `dispatched_at` datetime(6) DEFAULT NULL,
  `requested_amount` decimal(19,2) DEFAULT NULL,
  `requested_at` datetime(6) DEFAULT NULL,
  `scheduled_at` datetime(6) DEFAULT NULL,
  `status` enum('APPROVED','CANCELLED','DISPATCHED','REQUESTED','SCHEDULED','VERIFIED') DEFAULT NULL,
  `verified_at` datetime(6) DEFAULT NULL,
  `approved_at` datetime(6) DEFAULT NULL,
  `approved_by` varchar(255) DEFAULT NULL,
  `arrived_at` datetime(6) DEFAULT NULL,
  `handoff_reference` varchar(255) DEFAULT NULL,
  `loaded_at` datetime(6) DEFAULT NULL,
  `requested_by` varchar(255) DEFAULT NULL,
  `scheduled_for` datetime(6) DEFAULT NULL,
  `verification_reference` varchar(255) DEFAULT NULL,
  `verified_by` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_replenishment.replenishment_request_backup: ~2 rows (approximately)
INSERT INTO `replenishment_request_backup` (`request_id`, `atm_id`, `cancelled_at`, `currency`, `dispatched_at`, `requested_amount`, `requested_at`, `scheduled_at`, `status`, `verified_at`, `approved_at`, `approved_by`, `arrived_at`, `handoff_reference`, `loaded_at`, `requested_by`, `scheduled_for`, `verification_reference`, `verified_by`) VALUES
	(1, 'ATM106', NULL, 'INR', '2026-12-21 17:17:00.325838', 200000.00, '2026-12-21 17:12:03.107374', '2027-01-15 10:30:00.000000', 'VERIFIED', '2026-12-21 20:55:24.633021', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
	(2, 'ATM107', '2026-12-21 20:56:39.859999', 'INR', NULL, 100000.00, '2026-12-21 20:56:22.543551', NULL, 'CANCELLED', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);


-- Dumping database structure for atm_transactions
CREATE DATABASE IF NOT EXISTS `atm_transactions` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `atm_transactions`;

-- Dumping structure for table atm_transactions.atm_transaction
CREATE TABLE IF NOT EXISTS `atm_transaction` (
  `transaction_id` bigint NOT NULL AUTO_INCREMENT,
  `atm_id` varchar(255) DEFAULT NULL,
  `currency` varchar(255) DEFAULT NULL,
  `dispensed_amount` decimal(19,2) DEFAULT NULL,
  `failure_reason` varchar(255) DEFAULT NULL,
  `requested_amount` decimal(19,2) DEFAULT NULL,
  `status` enum('FAILED','NO_DISPENSE','PARTIAL_DISPENSE','SUCCESS') DEFAULT NULL,
  `transaction_time` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`transaction_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table atm_transactions.atm_transaction: ~4 rows (approximately)
INSERT INTO `atm_transaction` (`transaction_id`, `atm_id`, `currency`, `dispensed_amount`, `failure_reason`, `requested_amount`, `status`, `transaction_time`) VALUES
	(1, 'ATM106', 'INR', 10000.00, NULL, 10000.00, 'SUCCESS', '2026-12-21 21:12:30.000000'),
	(2, 'ATM106', 'INR', 5000.00, 'Simulated dispenser interruption', 10000.00, 'PARTIAL_DISPENSE', '2026-12-21 21:02:30.000000'),
	(3, 'ATM107', 'INR', 0.00, 'Simulated cash dispenser failure', 5000.00, 'NO_DISPENSE', '2026-12-21 20:52:30.000000'),
	(4, 'ATM108', 'INR', 0.00, 'Simulated transaction failure', 2000.00, 'FAILED', '2026-12-21 20:42:30.000000');

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
