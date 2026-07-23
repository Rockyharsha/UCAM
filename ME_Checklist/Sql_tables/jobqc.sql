-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: 192.168.52.167    Database: jobqc
-- ------------------------------------------------------
-- Server version	8.0.22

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
-- Table structure for table `04-05-2026`
--

DROP TABLE IF EXISTS `04-05-2026`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `04-05-2026` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `04-05-2026`
--

LOCK TABLES `04-05-2026` WRITE;
/*!40000 ALTER TABLE `04-05-2026` DISABLE KEYS */;
/*!40000 ALTER TABLE `04-05-2026` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `25000900-trial`
--

DROP TABLE IF EXISTS `25000900-trial`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `25000900-trial` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `25000900-trial`
--

LOCK TABLES `25000900-trial` WRITE;
/*!40000 ALTER TABLE `25000900-trial` DISABLE KEYS */;
/*!40000 ALTER TABLE `25000900-trial` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250600`
--

DROP TABLE IF EXISTS `250600`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250600` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250600`
--

LOCK TABLES `250600` WRITE;
/*!40000 ALTER TABLE `250600` DISABLE KEYS */;
/*!40000 ALTER TABLE `250600` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250639`
--

DROP TABLE IF EXISTS `250639`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250639` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250639`
--

LOCK TABLES `250639` WRITE;
/*!40000 ALTER TABLE `250639` DISABLE KEYS */;
/*!40000 ALTER TABLE `250639` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250666`
--

DROP TABLE IF EXISTS `250666`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250666` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250666`
--

LOCK TABLES `250666` WRITE;
/*!40000 ALTER TABLE `250666` DISABLE KEYS */;
/*!40000 ALTER TABLE `250666` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250696`
--

DROP TABLE IF EXISTS `250696`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250696` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250696`
--

LOCK TABLES `250696` WRITE;
/*!40000 ALTER TABLE `250696` DISABLE KEYS */;
/*!40000 ALTER TABLE `250696` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250717`
--

DROP TABLE IF EXISTS `250717`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250717` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250717`
--

LOCK TABLES `250717` WRITE;
/*!40000 ALTER TABLE `250717` DISABLE KEYS */;
/*!40000 ALTER TABLE `250717` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250741`
--

DROP TABLE IF EXISTS `250741`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250741` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250741`
--

LOCK TABLES `250741` WRITE;
/*!40000 ALTER TABLE `250741` DISABLE KEYS */;
/*!40000 ALTER TABLE `250741` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250748`
--

DROP TABLE IF EXISTS `250748`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250748` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250748`
--

LOCK TABLES `250748` WRITE;
/*!40000 ALTER TABLE `250748` DISABLE KEYS */;
/*!40000 ALTER TABLE `250748` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250759`
--

DROP TABLE IF EXISTS `250759`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250759` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250759`
--

LOCK TABLES `250759` WRITE;
/*!40000 ALTER TABLE `250759` DISABLE KEYS */;
/*!40000 ALTER TABLE `250759` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250768`
--

DROP TABLE IF EXISTS `250768`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250768` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250768`
--

LOCK TABLES `250768` WRITE;
/*!40000 ALTER TABLE `250768` DISABLE KEYS */;
/*!40000 ALTER TABLE `250768` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250771`
--

DROP TABLE IF EXISTS `250771`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250771` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250771`
--

LOCK TABLES `250771` WRITE;
/*!40000 ALTER TABLE `250771` DISABLE KEYS */;
/*!40000 ALTER TABLE `250771` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `250779`
--

DROP TABLE IF EXISTS `250779`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `250779` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `250779`
--

LOCK TABLES `250779` WRITE;
/*!40000 ALTER TABLE `250779` DISABLE KEYS */;
/*!40000 ALTER TABLE `250779` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260008`
--

DROP TABLE IF EXISTS `260008`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260008` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260008`
--

LOCK TABLES `260008` WRITE;
/*!40000 ALTER TABLE `260008` DISABLE KEYS */;
/*!40000 ALTER TABLE `260008` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260015`
--

DROP TABLE IF EXISTS `260015`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260015` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260015`
--

LOCK TABLES `260015` WRITE;
/*!40000 ALTER TABLE `260015` DISABLE KEYS */;
/*!40000 ALTER TABLE `260015` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260024`
--

DROP TABLE IF EXISTS `260024`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260024` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260024`
--

LOCK TABLES `260024` WRITE;
/*!40000 ALTER TABLE `260024` DISABLE KEYS */;
/*!40000 ALTER TABLE `260024` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260033`
--

DROP TABLE IF EXISTS `260033`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260033` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260033`
--

LOCK TABLES `260033` WRITE;
/*!40000 ALTER TABLE `260033` DISABLE KEYS */;
/*!40000 ALTER TABLE `260033` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260043`
--

DROP TABLE IF EXISTS `260043`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260043` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260043`
--

LOCK TABLES `260043` WRITE;
/*!40000 ALTER TABLE `260043` DISABLE KEYS */;
/*!40000 ALTER TABLE `260043` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260046`
--

DROP TABLE IF EXISTS `260046`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260046` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260046`
--

LOCK TABLES `260046` WRITE;
/*!40000 ALTER TABLE `260046` DISABLE KEYS */;
/*!40000 ALTER TABLE `260046` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260056`
--

DROP TABLE IF EXISTS `260056`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260056` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260056`
--

LOCK TABLES `260056` WRITE;
/*!40000 ALTER TABLE `260056` DISABLE KEYS */;
/*!40000 ALTER TABLE `260056` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260065`
--

DROP TABLE IF EXISTS `260065`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260065` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260065`
--

LOCK TABLES `260065` WRITE;
/*!40000 ALTER TABLE `260065` DISABLE KEYS */;
/*!40000 ALTER TABLE `260065` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260066`
--

DROP TABLE IF EXISTS `260066`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260066` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260066`
--

LOCK TABLES `260066` WRITE;
/*!40000 ALTER TABLE `260066` DISABLE KEYS */;
/*!40000 ALTER TABLE `260066` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260077`
--

DROP TABLE IF EXISTS `260077`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260077` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260077`
--

LOCK TABLES `260077` WRITE;
/*!40000 ALTER TABLE `260077` DISABLE KEYS */;
/*!40000 ALTER TABLE `260077` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260094`
--

DROP TABLE IF EXISTS `260094`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260094` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260094`
--

LOCK TABLES `260094` WRITE;
/*!40000 ALTER TABLE `260094` DISABLE KEYS */;
/*!40000 ALTER TABLE `260094` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260109`
--

DROP TABLE IF EXISTS `260109`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260109` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260109`
--

LOCK TABLES `260109` WRITE;
/*!40000 ALTER TABLE `260109` DISABLE KEYS */;
/*!40000 ALTER TABLE `260109` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260116`
--

DROP TABLE IF EXISTS `260116`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260116` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260116`
--

LOCK TABLES `260116` WRITE;
/*!40000 ALTER TABLE `260116` DISABLE KEYS */;
/*!40000 ALTER TABLE `260116` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260128`
--

DROP TABLE IF EXISTS `260128`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260128` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260128`
--

LOCK TABLES `260128` WRITE;
/*!40000 ALTER TABLE `260128` DISABLE KEYS */;
/*!40000 ALTER TABLE `260128` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260146`
--

DROP TABLE IF EXISTS `260146`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260146` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260146`
--

LOCK TABLES `260146` WRITE;
/*!40000 ALTER TABLE `260146` DISABLE KEYS */;
/*!40000 ALTER TABLE `260146` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260150`
--

DROP TABLE IF EXISTS `260150`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260150` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260150`
--

LOCK TABLES `260150` WRITE;
/*!40000 ALTER TABLE `260150` DISABLE KEYS */;
/*!40000 ALTER TABLE `260150` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260167`
--

DROP TABLE IF EXISTS `260167`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260167` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260167`
--

LOCK TABLES `260167` WRITE;
/*!40000 ALTER TABLE `260167` DISABLE KEYS */;
/*!40000 ALTER TABLE `260167` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260193`
--

DROP TABLE IF EXISTS `260193`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260193` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260193`
--

LOCK TABLES `260193` WRITE;
/*!40000 ALTER TABLE `260193` DISABLE KEYS */;
/*!40000 ALTER TABLE `260193` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260202`
--

DROP TABLE IF EXISTS `260202`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260202` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260202`
--

LOCK TABLES `260202` WRITE;
/*!40000 ALTER TABLE `260202` DISABLE KEYS */;
/*!40000 ALTER TABLE `260202` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `260204`
--

DROP TABLE IF EXISTS `260204`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `260204` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `260204`
--

LOCK TABLES `260204` WRITE;
/*!40000 ALTER TABLE `260204` DISABLE KEYS */;
/*!40000 ALTER TABLE `260204` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hds`
--

DROP TABLE IF EXISTS `hds`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hds` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hds`
--

LOCK TABLES `hds` WRITE;
/*!40000 ALTER TABLE `hds` DISABLE KEYS */;
/*!40000 ALTER TABLE `hds` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hds2`
--

DROP TABLE IF EXISTS `hds2`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hds2` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hds2`
--

LOCK TABLES `hds2` WRITE;
/*!40000 ALTER TABLE `hds2` DISABLE KEYS */;
/*!40000 ALTER TABLE `hds2` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `test1`
--

DROP TABLE IF EXISTS `test1`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `test1` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `test1`
--

LOCK TABLES `test1` WRITE;
/*!40000 ALTER TABLE `test1` DISABLE KEYS */;
/*!40000 ALTER TABLE `test1` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `test2`
--

DROP TABLE IF EXISTS `test2`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `test2` (
  `sid` int unsigned NOT NULL DEFAULT '0',
  `report` text NOT NULL,
  `engineer` varchar(45) NOT NULL DEFAULT '0',
  `rdate` datetime DEFAULT NULL,
  `stat` varchar(45) NOT NULL DEFAULT '0',
  `wsystem` varchar(45) NOT NULL DEFAULT '',
  `jobqcid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`jobqcid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `test2`
--

LOCK TABLES `test2` WRITE;
/*!40000 ALTER TABLE `test2` DISABLE KEYS */;
/*!40000 ALTER TABLE `test2` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-03 13:21:15
