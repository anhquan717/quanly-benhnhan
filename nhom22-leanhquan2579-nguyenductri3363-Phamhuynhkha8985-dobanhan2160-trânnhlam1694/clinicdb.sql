-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: localhost    Database: clinicdb
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `appointments`
--

DROP TABLE IF EXISTS `appointments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appointments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_date` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `appointment_time` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `notes` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reason` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `doctor_id` bigint NOT NULL,
  `patient_id` bigint NOT NULL,
  `appointment_category` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKmujeo4tymoo98cmf7uj3vsv76` (`doctor_id`),
  KEY `FK8exap5wmg8kmb1g1rx3by21yt` (`patient_id`),
  CONSTRAINT `FK8exap5wmg8kmb1g1rx3by21yt` FOREIGN KEY (`patient_id`) REFERENCES `patients` (`id`),
  CONSTRAINT `FKmujeo4tymoo98cmf7uj3vsv76` FOREIGN KEY (`doctor_id`) REFERENCES `doctors` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointments`
--

LOCK TABLES `appointments` WRITE;
/*!40000 ALTER TABLE `appointments` DISABLE KEYS */;
INSERT INTO `appointments` VALUES (1,'2026-04-04','08:00','2026-04-04T16:23:48.340313500','Cần khám buổi sáng','Đau đầu','Completed',1,2,NULL),(2,'2026-04-04','08:30','2026-04-04T16:40:30.101303400','đã từng khám bác sĩ này','ho sốt','Completed',1,1,NULL),(3,'2026-04-04','08:42','2026-04-04T19:37:27.554850500','Khám vào buổi chiều','Đau dạ dày','Completed',1,1,'Normal'),(4,'2026-04-04','09:33','2026-04-04T22:46:53.968770600','Đã từng khám bác sĩ này','Đau dạ dày và buồn nôn','Completed',1,1,'Normal'),(5,'2026-04-05','08:57','2026-04-05T14:30:01.960045200','Cần khám vào buổi trưa','Tái khám','Completed',1,1,'Normal'),(6,'2026-04-05','08:42','2026-04-05T16:05:26.948587800','Khám vào sáng mai lúc 7h','Đau họng','Completed',1,3,'Normal'),(7,'2026-04-05','09:18','2026-04-05T16:08:09.166465200','Cần khám sau 2h30 chiều nay','Đau bụng','Cancelled',1,3,'Normal'),(8,'2026-04-06','08:27','2026-04-06T00:34:04.351523100','Khám sau 11h trưa nay','Cảm cúm và đau họng','Completed',1,5,'Normal'),(9,'2026-04-08','08:03','2026-04-06T00:40:11.689607800','Cần khám ngay bây giờ','Tái khám','Pending',1,5,'Normal'),(10,'2026-04-06','09:00','2026-04-06T02:22:53.883412800','Tái khám tại tòa E1 lầu 3 phòng số 2 Mang theo kết quả xét nghiệm lần trước.','Kiểm tra sau điều trị','Confirmed',1,5,'Follow-up'),(11,'2026-04-06','09:39','2026-04-06T21:02:07.396442300','Khám ngay bây giờ','Đau răng','Completed',1,7,'Normal'),(12,'2026-04-07','09:00','2026-04-06T21:07:32.095579','Có mặt 8h sáng mai Tái khám sau 7 ngày, tiếp tục uống thuốc.','Kiểm tra sau điều trị','Confirmed',1,7,'Follow-up'),(13,'2026-04-06','08:24','2026-04-06T23:17:57.536589900','dádad','fafdads','Completed',1,8,'Normal'),(14,'2026-04-07','09:00','2026-04-06T23:22:50.445715700','fadf Tái khám sau 7 ngày, tiếp tục uống thuốc.','Kiểm tra sau điều trị','Confirmed',1,8,'Follow-up'),(15,'2026-04-06','08:12','2026-04-06T23:37:58.579817500','adasd','edreada','Completed',1,9,'Normal'),(16,'2026-04-07','09:00','2026-04-06T23:41:56.245635700','sadsad Nhịn ăn 6 tiếng trước khi tái khám.','Kiểm tra sau điều trị','Cancelled',1,9,'Follow-up'),(17,'2026-04-09','08:03','2026-04-07T00:10:43.530499600','adsa','đa','Cancelled',1,10,'Normal'),(18,'2026-04-07','08:00','2026-04-07T00:15:24.434011','qeq','ewqe','Completed',1,10,'Normal'),(19,'2026-04-07','09:00','2026-04-07T00:18:33.688291500','Tái khám sau 14 ngày, theo dõi vết thương.','Kiểm tra sau điều trị','Confirmed',1,10,'Follow-up'),(20,'2026-04-07','08:03','2026-04-07T01:14:01.622604300','adsasa','đấadsa','Completed',1,11,'Normal'),(21,'2026-04-07','09:00','2026-04-07T01:20:15.318497600','Tái khám sau 1 tháng, làm xét nghiệm máu.','adas','Confirmed',1,11,'Follow-up');
/*!40000 ALTER TABLE `appointments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `doctors`
--

DROP TABLE IF EXISTS `doctors`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `doctors` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address1` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `address2` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `advance_booking_days` int DEFAULT NULL,
  `appointment_duration` int DEFAULT NULL,
  `appointment_type` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `awards` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `bio` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `blood_group` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `certifications` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `city` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `consultation_fee` double DEFAULT NULL,
  `country` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `department` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `designation` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `district` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dob` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `education` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `experience_years` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `feature_on_website` bit(1) DEFAULT NULL,
  `gender` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `languages` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `license_number` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `max_appointments_per_slot` int DEFAULT NULL,
  `name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `phone` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `show_on_booking_page` bit(1) DEFAULT NULL,
  `username` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ward` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctors`
--

LOCK TABLES `doctors` WRITE;
/*!40000 ALTER TABLE `doctors` DISABLE KEYS */;
INSERT INTO `doctors` VALUES (1,'phú yên','Quận 1',3,3,'Both','[{\"name\":\"không\",\"date\":\"2026-03-30\"}]','Dr. John Smith has been practicing family medicine for over 10 years. She has extensive experience in managing chronic illnesses, preventive care, and treating a wide range of medical conditions for patients of all ages. Dr. Smith is dedicated to providing patient-centered care and emphasizes building long-term relationships with her patients.','A+','[{\"name\":\"Mose\",\"date\":\"2026-04-20\"}]','Hồ Chí Minh',3000,'Vietnam','Dermatology','Cardiologist','','2001-04-03','[{\"degree\":\"Đại học\",\"school\":\"FPT\",\"from\":\"2022-04-29\",\"to\":\"2026-04-29\"}]','anhduyxn123@gmail.com','3',_binary '','Female','VN','0123456',4,'Dr. Mick Thompson','0862381807',_binary '','Doctor','Phú Hòa '),(2,'phú yên','Quận 1',3,3,'Online Consultation','[{\"name\":\"không\",\"date\":\"2026-03-30\"}]','Dr. John Smith has been practicing family medicine for over 10 years. She has extensive experience in managing chronic illnesses, preventive care, and treating a wide range of medical conditions for patients of all ages. Dr. Smith is dedicated to providing patient-centered care and emphasizes building long-term relationships with her patients.','A+','[{\"name\":\"Mose\",\"date\":\"2026-04-08\"}]','Hồ Chí Minh',3000,'Vietnam','Gynecology','Orthopedic Surgeon','','2001-04-03','[{\"degree\":\"Đại học\",\"school\":\"FPT\",\"from\":\"2022-04-29\",\"to\":\"2026-04-29\"}]','laml123@gmail.com','5',_binary '','Male','','0123456',4,'Trần Anh Lâm','0862381807',_binary '','Lâm','Phú Hòa '),(3,'phú yên','Quận 1',3,3,'Online Consultation','[{\"name\":\"không\",\"date\":\"2026-03-30\"}]','Dr. John Smith has been practicing family medicine for over 10 years. She has extensive experience in managing chronic illnesses, preventive care, and treating a wide range of medical conditions for patients of all ages. Dr. Smith is dedicated to providing patient-centered care and emphasizes building long-term relationships with her patients.','A+','[{\"name\":\"Mose\",\"date\":\"2026-04-06\"}]','Hồ Chí Minh',3000,'Vietnam','Dermatology','Dermatologist','','2004-04-24','[{\"degree\":\"Đại học\",\"school\":\"FPT\",\"from\":\"2022-04-29\",\"to\":\"2026-04-29\"}]','anhduyxn123@gmail.com','5',_binary '','Male','','0123456',4,'Lê anh quân','0862381807',_binary '','Quân','Phú Hòa ');
/*!40000 ALTER TABLE `doctors` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medical_records`
--

DROP TABLE IF EXISTS `medical_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `medical_records` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `diagnosis` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `exam_notes` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `examined_at` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `prescription` varchar(5000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `prescription_note` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `appointment_id` bigint NOT NULL,
  `doctor_id` bigint NOT NULL,
  `patient_id` bigint NOT NULL,
  `internal_notes` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `needs_follow_up` bit(1) DEFAULT NULL,
  `patient_instructions` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `severity` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `special_notes` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `symptoms` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `treatment_plan` text COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_2nyonrbplqq716buy7u4ghmt8` (`appointment_id`),
  KEY `FKtny13k9v4o58styd47st3s2l5` (`doctor_id`),
  KEY `FKrav12h9aiw7pegjt62p8owwn3` (`patient_id`),
  CONSTRAINT `FKifeec8p5v06rt258odelw8s7j` FOREIGN KEY (`appointment_id`) REFERENCES `appointments` (`id`),
  CONSTRAINT `FKrav12h9aiw7pegjt62p8owwn3` FOREIGN KEY (`patient_id`) REFERENCES `patients` (`id`),
  CONSTRAINT `FKtny13k9v4o58styd47st3s2l5` FOREIGN KEY (`doctor_id`) REFERENCES `doctors` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medical_records`
--

LOCK TABLES `medical_records` WRITE;
/*!40000 ALTER TABLE `medical_records` DISABLE KEYS */;
INSERT INTO `medical_records` VALUES (1,'Ho nhiều và có triệu chứng buồn nôn','không sử dụng thuốc lá và các chất kích thích','2026-04-04T22:39:40.785469500','[{\"name\":\"Practanol\",\"dose\":\"2 viên/ngày\",\"days\":\"3\"}]','uống sau khi ăn',3,1,1,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(2,'Viêm họng cấp cao','Bệnh nhân viêm họng cấp do virus','2026-04-04T23:14:13.834085100','[{\"name\":\"Pracetanol\",\"dose\":\"2 viên\",\"days\":\"1\"}]','Uống sau khi ăn 30 phút',4,1,1,'Bệnh nhân hay quên uống thuốc cần theo dõi thêm',_binary '','Tránh đồ lạnh','Nhẹ','Bệnh nền tiểu đường','Ngứa',''),(3,'Sốt cao','Bệnh nhân viêm cấp cao do virus','2026-04-06T00:37:25.540887900','[{\"name\":\"Practanol\",\"dose\":\"5 viên\",\"days\":\"1\"}]','Uống sau mỗi bữa ăn',8,1,5,'Cần theo dõi sức khỏe bệnh nhân mỗi ngày',_binary '','Cần cách ly và nghỉ  ngơi dài','Nặng','Dị ứng với rượu bia và thuốc lá','Ngứa',''),(4,'Cảm cúm','Bệnh nhân bị nhiễm Virus','2026-04-06T21:05:05.439794400','[{\"name\":\"Practanol 200g\",\"dose\":\"2 viên\",\"days\":\"1\"},{\"name\":\"Amoxiccilin 500g\",\"dose\":\"3 viên\",\"days\":\"1\"}]','Uống sau khi ăn no',11,1,7,'Cần theo dõi thêm',_binary '','Tránh đồ lạnh','Trung bình','Bệnh nền tiểu đường','Phát ban',''),(5,'dada','fdsf','2026-04-06T23:21:34.068645800','[{\"name\":\"đâsd\",\"dose\":\"đáad\",\"days\":\"1\"}]','đâsd',13,1,8,'đá',_binary '','adasd','Nặng','ad','đa',''),(6,'đaads','da','2026-04-06T23:41:29.934446300','[{\"name\":\"adas\",\"dose\":\"dá\",\"days\":\"1\"}]','đá',15,1,9,'ád',_binary '','ádsa','Nhẹ','áda','adsa','ad'),(7,'dádsad','ẻwe','2026-04-07T00:17:46.264348800','[{\"name\":\"rêw\",\"dose\":\"easd\",\"days\":\"2\"}]','rfwersdf',18,1,10,'',_binary '','rewr','Trung bình','dsfsd','aádas',''),(8,'eqe','qeqw','2026-04-07T01:19:35.314635200','[{\"name\":\"qewq\",\"dose\":\"2\",\"days\":\"1\"}]','đâsd',20,1,11,'ádasa',_binary '','ádaa','Nhẹ','sadas','qew','');
/*!40000 ALTER TABLE `medical_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `patients`
--

DROP TABLE IF EXISTS `patients`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `patients` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `age` int DEFAULT NULL,
  `name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `phone` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `address1` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `address2` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `blood_group` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `city` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `country` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dob` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `first_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `gender` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `last_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `pincode` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `primary_doctor` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `state` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `last_appointment` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `patients`
--

LOCK TABLES `patients` WRITE;
/*!40000 ALTER TABLE `patients` DISABLE KEYS */;
INSERT INTO `patients` VALUES (1,'123 Le Loi, HCM',30,'Nguyen Van A','+1 54546 45648','4150 Hiney Road','','','Las Vegas','','','alberto@example.com','le','','Ripley','89109','Dr. Mick Thompson','NV','','2026-04-04'),(2,NULL,NULL,NULL,'0862381807','Hồ Chí Minh','Quận 1','A+','HCM','Vietnam','2026-04-09','anhduyxn123@gmail.com','Susan Babin','','quân','81234','Dr. Mick Thompson','','Active',NULL),(3,NULL,NULL,NULL,'0911931458','Hồ Chí Minh','Quận 1','A-','HCM','Vietnam','2007-02-07','hung123@gmail.com','Jesus Adams','','adasdas','81234','Dr. Lisa White','Floria','Active',NULL),(4,NULL,NULL,NULL,'0911931458','Hồ Chí Minh','Quận 1','A+','HCM','Vietnam','2004-08-02','quan123@gmail.com','Lê','Male','Anh Quân','81234','Dr. Mick Thompson','Floria','Active',NULL),(5,NULL,NULL,NULL,'0862381807','Hồ Chí Minh','Quận 1','A+','HCM','Vietnam','2001-06-13','nhanpro123@gmail.com','Đỗ','Male','Bảo Nhân','81234','Dr. Mick Thompson','Floria','Active','2026-04-06'),(7,NULL,NULL,NULL,'0862381807','Hồ Chí Minh','Quận 1','AB+','HCM','Vietnam','2004-03-18','khapro123@gmail.com','Phạm','Female','Huỳnh Khá','81234','Dr. Mick Thompson','Floria','Active','2026-04-06'),(8,NULL,NULL,NULL,'0862381807','Hồ Chí Minh','Quận 1','A+','HCM','Vietnam','2026-04-06','pro123@gmail.com','Nguyễn','Male','Văn A','81234','Dr. Mick Thompson','Floria','Active','2026-04-06'),(9,NULL,NULL,NULL,'0862381807','Hồ Chí Minh','Quận 1','O+','HCM','Vietnam','2026-04-06','aquan123@gmail.com','Nguyễn','','văn D','81234','Dr. Mick Thompson','Floria','Active','2026-04-06'),(10,NULL,NULL,NULL,'0862381807','Hồ Chí Minh','Quận 2','AB+','HCM','Vietnam','2026-04-06','nhan123@gmail.com','Nguyễn','Male','Văn C','81234','Dr. Mick Thompson','Floria','Active','2026-04-07'),(11,NULL,NULL,NULL,'0862381807','Hồ Chí Minh','Quận 2','B+','HCM','Vietnam','2026-04-03','abc23@gmail.com','banh','','nhan moi','81234','Dr. Mick Thompson','Floria','Active','2026-04-07');
/*!40000 ALTER TABLE `patients` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prescriptions`
--

DROP TABLE IF EXISTS `prescriptions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `prescriptions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `diagnosis` text COLLATE utf8mb4_unicode_ci,
  `general_note` text COLLATE utf8mb4_unicode_ci,
  `medicines` text COLLATE utf8mb4_unicode_ci,
  `prescribed_at` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `prescription_code` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `appointment_id` bigint DEFAULT NULL,
  `doctor_id` bigint DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_pelkfgbey41qomugpv5ax7dld` (`prescription_code`),
  KEY `FKe2fpvlkkcgcd40k4ufyyju2al` (`appointment_id`),
  KEY `FK24chc88e4so7cd6melh11rv6` (`doctor_id`),
  KEY `FKqydyol76jn1o37k1bdbkjgq74` (`patient_id`),
  CONSTRAINT `FK24chc88e4so7cd6melh11rv6` FOREIGN KEY (`doctor_id`) REFERENCES `doctors` (`id`),
  CONSTRAINT `FKe2fpvlkkcgcd40k4ufyyju2al` FOREIGN KEY (`appointment_id`) REFERENCES `appointments` (`id`),
  CONSTRAINT `FKqydyol76jn1o37k1bdbkjgq74` FOREIGN KEY (`patient_id`) REFERENCES `patients` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prescriptions`
--

LOCK TABLES `prescriptions` WRITE;
/*!40000 ALTER TABLE `prescriptions` DISABLE KEYS */;
INSERT INTO `prescriptions` VALUES (1,'Viêm họng','Lưu ý khi dùng thuốc','[{\"name\":\"Practanol\",\"dosage\":\"500g\",\"quantity\":10,\"morning\":1,\"noon\":0,\"evening\":1,\"days\":1,\"note\":\"0\"}]','2026-04-06T21:06:40.3901812','RX-000001','ACTIVE',NULL,1,7),(2,'đá','sadasd','[{\"name\":\"adsas\",\"dosage\":\"ádasasd\",\"quantity\":0,\"morning\":1,\"noon\":0,\"evening\":1,\"days\":1,\"note\":\"0\"},{\"name\":\"adasd\",\"dosage\":\"adas\",\"quantity\":0,\"morning\":1,\"noon\":0,\"evening\":1,\"days\":1,\"note\":\"0\"}]','2026-04-06T23:43:45.6073685','RX-000002','ACTIVE',NULL,1,9),(3,'Viêm họng','fadasd','[{\"name\":\"adsad\",\"dosage\":\"200\",\"quantity\":5,\"morning\":1,\"noon\":0,\"evening\":1,\"days\":1,\"note\":\"0\"}]','2026-04-07T00:20:01.0325979','RX-000003','ACTIVE',NULL,1,10),(4,'adsa','ádas','[{\"name\":\"adsas\",\"dosage\":\"200\",\"quantity\":10,\"morning\":1,\"noon\":0,\"evening\":1,\"days\":1,\"note\":\"0\"}]','2026-04-07T01:21:58.6801683','RX-000004','ACTIVE',NULL,1,11);
/*!40000 ALTER TABLE `prescriptions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `doctor_id` bigint DEFAULT NULL,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `full_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `patient_id` bigint DEFAULT NULL,
  `role` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'2026-04-05T22:08:20.757326600',NULL,'nhanpro123@gmail.com','Đỗ Bảo Nhân','$2a$10$752AYMatFTwEGWhJV/nUrecMjU/tsDUvYr/jZeQF0mcEbmKfDRGbe',5,'PATIENT'),(2,'2026-04-06T00:48:23.400019600',NULL,'khapro123@gmail.com','Phạm Huỳnh Khá','$2a$10$YLee59Ly8iNEnRiwJgc1TeD2a3D8WBQ3rFyfz.a4tM6m26RohSJ82',7,'PATIENT'),(3,'2026-04-06T13:22:31.941246400',NULL,'quanpro123@gmail.com','Lê Anh Quân','$2a$10$ZQfSbJzHOsEzGrlHnGZuNud6FpqjVWJrVxbMX06pncsexnuhf/0Om',NULL,'ADMIN'),(4,'2026-04-06T16:36:32.080244800',NULL,'tripro123@gmail.com','Nguyễn Đức Trí','$2a$10$cTxPy19Js8VZPbpHM13BT.BFnURovpHrmgzRlQrxcGcT45FqyH8ky',NULL,'DOCTOR'),(5,'2026-04-06T23:16:53.988308900',NULL,'pro123@gmail.com','Nguyễn Văn A','$2a$10$sdVYO2jVG8IhlsVqqkZUaOEzsyoj/TmSzyXMUBrwVZ7R3ofomHyoW',8,'PATIENT'),(6,'2026-04-06T23:36:53.214070300',NULL,'aquan123@gmail.com','Nguyễn văn B','$2a$10$3URptC3Q3FtcVUkv/gmtu.gXB9/X4QLxs5NPLSbH2lXHNj1OqBU0u',9,'PATIENT'),(7,'2026-04-07T00:09:07.355490400',NULL,'nhan123@gmail.com','Nguyễn Văn C','$2a$10$MYHDGICgxQLYEGRVaf6Q5O2onwYM.an3qFv/vLYKzAofnPNUF5MoG',10,'PATIENT'),(8,'2026-04-07T01:12:51.563338100',NULL,'abc23@gmail.com','banh nhan moi','$2a$10$SP/Oij.hi7FY/iUmMoJti.NHXEd89nI7sDTOjp5vP1G1S60CtLecq',11,'PATIENT');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-04-07  2:02:24
