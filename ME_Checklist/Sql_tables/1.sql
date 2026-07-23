-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: 192.168.52.167    Database: 1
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
-- Table structure for table `274x_output`
--

DROP TABLE IF EXISTS `274x_output`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `274x_output` (
  `layer_Id` int unsigned NOT NULL DEFAULT '0',
  `lay_starts_with` varchar(45) NOT NULL DEFAULT '',
  `lay_ends_with` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`layer_Id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `274x_output`
--

LOCK TABLES `274x_output` WRITE;
/*!40000 ALTER TABLE `274x_output` DISABLE KEYS */;
INSERT INTO `274x_output` VALUES (1,'comp','paste'),(2,'solder','paste'),(3,'non','plated'),(4,'pla','ted'),(5,'fab','outline');
/*!40000 ALTER TABLE `274x_output` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `board_finish`
--

DROP TABLE IF EXISTS `board_finish`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `board_finish` (
  `idboard_finish` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idboard_finish`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `board_finish`
--

LOCK TABLES `board_finish` WRITE;
/*!40000 ALTER TABLE `board_finish` DISABLE KEYS */;
INSERT INTO `board_finish` VALUES (1,'HASL'),(2,'ENIG'),(3,'PbSn'),(4,'ImmTin');
/*!40000 ALTER TABLE `board_finish` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `board_type`
--

DROP TABLE IF EXISTS `board_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `board_type` (
  `idboard_type` int NOT NULL AUTO_INCREMENT,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idboard_type`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `board_type`
--

LOCK TABLES `board_type` WRITE;
/*!40000 ALTER TABLE `board_type` DISABLE KEYS */;
INSERT INTO `board_type` VALUES (1,'2'),(2,'4'),(3,'6'),(4,'8'),(5,'10'),(6,'12'),(7,'14'),(8,'16'),(9,'18'),(10,'20');
/*!40000 ALTER TABLE `board_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `buildup`
--

DROP TABLE IF EXISTS `buildup`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `buildup` (
  `idbuildup` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idbuildup`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `buildup`
--

LOCK TABLES `buildup` WRITE;
/*!40000 ALTER TABLE `buildup` DISABLE KEYS */;
INSERT INTO `buildup` VALUES (1,'DZ_18_18'),(2,'ML_18_18');
/*!40000 ALTER TABLE `buildup` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cam_engineer`
--

DROP TABLE IF EXISTS `cam_engineer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cam_engineer` (
  `idcam_engineer` int NOT NULL AUTO_INCREMENT,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcam_engineer`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cam_engineer`
--

LOCK TABLES `cam_engineer` WRITE;
/*!40000 ALTER TABLE `cam_engineer` DISABLE KEYS */;
INSERT INTO `cam_engineer` VALUES (1,'Kishore');
/*!40000 ALTER TABLE `cam_engineer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `checklist`
--

DROP TABLE IF EXISTS `checklist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `checklist` (
  `idchecklist` int unsigned NOT NULL AUTO_INCREMENT,
  `chkref` int DEFAULT NULL,
  `chktype` varchar(45) DEFAULT 'text',
  `chktypeval` varchar(45) DEFAULT NULL,
  `process` int unsigned DEFAULT NULL,
  `subproc` int unsigned DEFAULT NULL,
  `checkpoint` mediumtext,
  `script` int unsigned DEFAULT NULL,
  `chkorder` int unsigned DEFAULT NULL,
  `alert` mediumtext,
  `help` varchar(45) DEFAULT NULL,
  `status` tinyint(1) NOT NULL DEFAULT '0',
  `alertimg` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idchecklist`)
) ENGINE=InnoDB AUTO_INCREMENT=355 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `checklist`
--

LOCK TABLES `checklist` WRITE;
/*!40000 ALTER TABLE `checklist` DISABLE KEYS */;
INSERT INTO `checklist` VALUES (1,0,'text','NULL',2,1,'Create supply panel as per drawing / Specification ',0,1,'NoAlert ','Null',1,'NULL\r'),(2,0,'text','NULL',2,1,'Provide 2.0mm corner radius for supply panel if breakaway strip is available or else provide 0.75mm radius',0,2,'NoAlert ','Null',1,'NULL\r'),(3,0,'text','NULL',2,1,'Check orientation (180deg rotation)of PCB as per drawing',0,3,'NoAlert ','Null',1,'NULL\r'),(4,0,'text','NULL',2,1,'Make Step & Repeat as per panel outline.',0,4,'NoAlert ','Null',1,'NULL\r'),(5,0,'text','NULL',2,1,'Add Fiducials as per drawing / Specification if given by customer or insert 3 fiduicals in breakaway strip in approximate location - Ref  SOP',0,5,'NoAlert ','Null',1,'NULL\r'),(6,0,'text','NULL',2,1,' Add Mounting holes and breaking holes as per drawing / Specification . Refer SOP',0,6,'NoAlert ','Null',1,'NULL\r'),(7,0,'text','NULL',2,1,'Add 1.0mm PTH check hole 2 number in the breakaway area in a supply panel',0,7,'NoAlert ','Null',1,'NULL\r'),(8,0,'text','NULL',2,1,'Add NPTH slots in drill layer (if Npth slot to copper clearance  is > 0.30mm and slot size is <1.0mm),other wise move to  rout layer',0,8,'NoAlert ','Null',1,'NULL\r'),(9,0,'text','NULL',2,1,'Add locating holes of diameter 3.0mm in 4 places  (If there is no space add 2.0mm dia hole)',0,9,'NoAlert ','Null',1,'NULL\r'),(10,0,'text','NULL',2,1,'Add 0.20mm delineation marks on all 4 corners in copper & silk layer  (Make sure lines are not touching the board)',0,10,'NoAlert ','Null',1,'NULL\r'),(11,0,'text','NULL',2,1,'Add \'V\' score test pads for \'V\' scoring jobs if rib is present. (Add test pads at  both ends if space available) refer SOP to know customer who doesn’t require test pad.',0,11,'NoAlert ','Null',1,'NULL\r'),(12,0,'text','NULL',2,1,' Add copper thieving on panel rails as per customer specification. If not specified add solid copper thieving in the breakaway strip by maintaining 0.5mm clearance for  outer layers  and star burst thieveing for inner layers.',0,12,'NoAlert ','Null',1,'NULL\r'),(13,0,'text','NULL',2,1,'Add part number with revision number in the breakaway strip (rib)',0,13,'NoAlert ','Null',1,'NULL\r'),(14,0,'text','NULL',2,1,'Add Mask clearance for  Fiducials,NPTH holes,breaking holes,Locating holes,Npth slots , Rout stage cutouts & slots',0,14,'NoAlert ','Null',1,'NULL\r'),(15,0,'text','NULL',2,1,'a)  Add supply panel outline with 0.2mm in both mask layers except electro plated parts.Refer SOP\nb)   Ensure there is  no copper exposure',0,15,'NoAlert ','Null',1,'NULL\n'),(16,0,'text','NULL',2,1,'For full gold/Silver/Nickel/Tin plated boards, provide plating conections, avoid \'V\' scored edges, and rout tabs- Ref SOP',0,16,'NoAlert ','Null',1,'NULL\r'),(17,0,'text','NULL',2,1,'If scoring presents:     a)  Check wheather panel is feasible for V score / Jump score - Ref SOP b) Check \'v\' score depth and web tolerances should be min. +/-0.10mm    c) Check \'v\' scored board edge tolerance should be as per Ascent general tolerances',0,17,'NoAlert ','Null',1,'NULL\n'),(18,0,'text','NULL',2,1,'Add coupons: Carbon layer : Targets, Annulus pad for registration,Carbon test coupon, Create under coat ( if required)',0,18,'NoAlert ','Null',1,'NULL\r'),(19,0,'text','NULL',2,1,'Silver layer : Targets, silver test coupon, Create under ( if  required)',0,19,'NoAlert ','Null',1,'NULL\r'),(20,0,'text','NULL',2,1,'Peelable layer : Targets,  Location hole Annulus pad, Fool proofing hole (if required) ',0,20,'NoAlert ','Null',1,'NULL\r'),(21,0,'text','NULL',2,1,' Plugging Layer : Targets,  Location hole Annulus pad',0,21,'NoAlert ','Null',1,'NULL\r'),(22,0,'text','NULL',2,1,' Carbon/ENIG /Hard Gold finish : Add additional 3 location holes dia 2.0mm',0,22,'NoAlert ','Null',1,'NULL\r'),(23,0,'text','NULL',2,1,'Drawings/Documents :',0,23,'NoAlert ','Null',1,'NULL\r'),(24,0,'text','NULL',2,1,'Create drill drawing for supply panel if not given by customer(Add all special instruction)',0,24,'NoAlert ','Null',1,'NULL\r'),(25,0,'text','NULL',2,1,'Create Mech. drawing for supply panel if not given by customer ',0,25,'NoAlert ','Null',1,'NULL\r'),(26,0,'text','NULL',2,1,' Create \'V\' score drawing for supply panel if panel is \'V\' scored',0,26,'NoAlert ','Null',1,'NULL\r'),(27,0,'text','NULL',2,1,'Do image compare',0,27,'NoAlert ','Null',1,'NULL\r'),(28,0,'text','NULL',2,1,'Set bed zero for all layers (origin)',0,28,'NoAlert ','Null',1,'NULL\r'),(29,0,'text','NULL',2,2,'DRC to be done for Blind Via as the same will be done for through holes.',0,1,'NoAlert ','Null',1,'NULL\r'),(30,0,'text','NULL',2,2,'Blind and buried Via drill Layer to be named as per  SOP.',0,2,'NoAlert ','Null',1,'NULL\r'),(31,0,'text','NULL',2,2,'Check copper pad is present for blind/burried drills on start and end copper layers.If not present provide copper pads for respecitve start and end copper layers and note it.',0,3,'NoAlert ','Null',1,'NULL\n'),(32,0,'text','NULL',2,2,'Net Compare and Save.',0,4,'NoAlert ','Null',1,'NULL'),(33,0,'text','NULL',2,3,'After completed the supplier panel 274x output all required layers and  save that in working directory \"DTC\" folder ',0,1,'NoAlert ','Null',1,'NULL\r'),(34,0,'text','NULL',2,3,'Out put the drill and mech drawing with pdf format and  save that in working directory \"DRAWINGS\" folder with ENG CODE',0,2,'NoAlert ','Null',1,'NULL\r'),(35,0,'text','NULL',2,3,'Prepare the MIN LW & SP document and  save that in working directory \"DOCUMENTS\" folder with ENG CODE.',0,3,'NoAlert ','Null',1,'NULL\r'),(36,0,'text','NULL',2,3,'Fill out PRODUCTION-INFORMATION-FORM  and save that in working directory \"DOCUMENTS\" folder with ENG CODE.',0,4,'NoAlert ','Null',1,'NULL\r'),(37,0,'text','NULL',2,3,'Fill out (DS-ML) CHECK SHEET.xls and save that in working directory \"DOCUMENTS\" folder with ENG CODE.',0,5,'NoAlert ','Null',1,'NULL\r'),(38,0,'text','NULL',2,3,'Prepare Feed back report.',0,6,'NoAlert ','Null',1,'NULL\r'),(39,0,'text','NULL',2,3,'Send the job to QC.',0,7,'NoAlert ','Null',1,'NULL\r'),(40,0,'text','NULL',2,3,'Check the QC comments and do corrections if required and ensure the same.',0,8,'NoAlert ','Null',1,'NULL\r'),(41,0,'text','NULL',2,5,'Overlapping pads.',0,1,'NoAlert ','Null',1,'NULL\r'),(42,0,'text','NULL',2,5,'Double pads.',0,2,'NoAlert ','Null',1,'NULL\r'),(43,0,'text','NULL',2,5,'Delete Pads on all layers for NPT Holes(Except NEG. Layer) if the Copper pad size < / = drill size.',0,3,'NoAlert ','Null',1,'NULL\r'),(44,0,'text','NULL',2,5,'Delete pads on all layers for secondary npth holes & slots which is placed in faboutline.if the copper pad size < / = drill size.',0,4,'NoAlert ','Null',1,'NULL\r'),(45,0,'text','NULL',2,5,'Run DRC for drill layer and Verify overlapping drills & min spacing from hole edge to edge - 0.35mm else raise query',0,5,'NoAlert ','Null',1,'NULL\r'),(46,0,'text','NULL',2,5,'Check for Plated to Non plated drill clerance.',0,6,'NoAlert ','Null',1,'NULL\r'),(47,0,'text','NULL',2,5,'Check for Plated to outline clerance.',0,7,'NoAlert ','Null',1,'NULL\r'),(48,0,'text','NULL',2,5,'Check for Nonplated to outline clerance.',0,8,'NoAlert ','Null',1,'NULL\r'),(49,0,'text','NULL',2,5,'Net Compare and Save.',0,9,'NoAlert ','Null',1,'NULL\r'),(50,0,'text','NULL',2,6,'For layer name convention  see SOP.',0,1,'NoAlert ','Null',1,'NULL\r'),(51,0,'text','NULL',2,6,'Follow the instructions given in the fab drawing for Edge Plating requirements.',0,2,'NoAlert ','Null',1,'NULL\r'),(52,0,'text','NULL',2,6,'Set break points for Edge plated route profile as per requirement (Refer Drawing) ',0,3,'NoAlert ','Null',1,'NULL\r'),(53,0,'text','NULL',2,6,'Take care for the special note in drawing for positional reference of the break point',0,4,'NoAlert ','Null',1,'NULL\r'),(54,0,'text','NULL',2,6,'Check the information about rout channel width used for edge route drawing .If this information is not specified in the drawing consider as per Ascent standards.',0,5,'NoAlert ','Null',1,'NULL\r'),(55,0,'text','NULL',2,6,'Copper should be added to the Edge Route channel on the outer layers with the width of the copper extending 0.4mm past the route channel edge ',0,6,'NoAlert ','Null',1,'NULL\r'),(56,0,'text','NULL',2,6,'Mask clearances should be added to route channel extending 0.15mm (rout channel width +0.3mm)past the route channel edge ',0,7,'NoAlert ','Null',1,'NULL\r'),(57,0,'text','NULL',2,6,'Router diameter should be decided as per the requirement. ',0,8,'NoAlert ','Null',1,'NULL\r'),(58,0,'text','NULL',2,6,'Save the job',0,9,'NoAlert ','Null',1,'NULL\r'),(59,0,'text','NULL',2,7,'NFP in inner layers raise query to remove',0,1,'NoAlert ','Null',1,'NULL\r'),(60,0,'text','NULL',2,7,'Change Text width in all layers L1/Ln to 0.20mm, if text width is <0.20mm. \n(Min text height 1.0mm)',0,2,'NoAlert ','Null',1,'NULL\r'),(61,0,'text','NULL',2,7,'Tear Drops: Multi Layer ‐ Only for inner layers if AR < 0.2mm Take customer approval.',0,3,'NoAlert ','Null',1,'NULL\r'),(62,0,'text','NULL',2,7,'Modify Impedance track width as per the Impedance data sheet if present.',0,4,'NoAlert ','Null',1,'NULL\r'),(63,0,'text','NULL',2,7,'Net Compare and Save.',0,5,'NoAlert ','Null',1,'NULL\r'),(64,0,'text','NULL',2,8,'For layer name convention see SOP',0,1,'NoAlert ','Null',1,'NULL\r'),(65,0,'text','NULL',2,8,'Check for connectivity of fingers ( all fingers should be connected with each other )',0,2,'NoAlert ','Null',1,'NULL\r'),(66,0,'text','NULL',2,8,'Check for the plating finger width & spacing (it should meet the minimum  line width and spacing criteria as per base copper - Ref SOP)',0,3,'NoAlert ','Null',1,'NULL\r'),(67,0,'text','NULL',2,8,'Plating connection tracks meeting at the junction to be provided with annulus pad(To ease drilling without slippage)',0,4,'NoAlert ','Null',1,'NULL\r'),(68,0,'text','NULL',2,8,'Check for the creation of Gold mask layer.',0,5,'NoAlert ','Null',1,'NULL\r'),(69,0,'text','NULL',2,8,'Check for the creation of peel able layer if required',0,6,'NoAlert ','Null',1,'NULL\r'),(70,0,'text','NULL',2,8,'Check for the incorporation of gold plating clamping thief,min.width is 6.0mm& min. length 150mm & min.gap between clamping edge to plating area edge should be 15mm',0,7,'NoAlert ','Null',1,'NULL\r'),(71,0,'text','NULL',2,8,'Gold plating connection track width should be 0.25mm. And gold plating connetion tracks of 0.50mm width to be provided all around the supply panel for uniform plating',0,8,'NoAlert ','Null',1,'NULL\r'),(72,0,'text','NULL',2,8,'Save job',0,9,'NoAlert ','Null',1,'NULL\r'),(73,0,'text','NULL',2,9,'INNER SIGNAL LAYERS:  Check PTH and NPTH to ground Cu clearance min. 0.30mm ',0,1,'NoAlert ','Null',1,'NULL\r'),(74,0,'text','NULL',2,9,'Check NPTH to pad or track clearance min. 0.30mm',0,2,'NoAlert ','Null',1,'NULL\r'),(75,0,'text','NULL',2,9,'Check Spacing & Annular ring as per SOP',0,3,'NoAlert ','Null',1,'NULL\r'),(76,0,'text','NULL',2,9,'Check Hanging Tracks',0,4,'NoAlert ','Null',1,'NULL\r'),(77,0,'text','NULL',2,9,'Check Cu. cut in min. 0.20mm',0,5,'NoAlert ','Null',1,'NULL\r'),(78,0,'text','NULL',2,9,'Check same net spacing value -Ref-Sop',0,6,'NoAlert ','Null',1,'NULL\r'),(79,0,'text','NULL',2,9,'NEGATIVE INNER LAYERS:  Check Antipad clearance ‐>=0.3mm',0,7,'NoAlert ','Null',1,'NULL\r'),(80,0,'text','NULL',2,9,'Check thermal Spoke width ‐ >=0.25mm',0,8,'NoAlert ','Null',1,'NULL\r'),(81,0,'text','NULL',2,9,'Check thermal air gap ‐>=0.25mm',0,9,'NoAlert ','Null',1,'NULL\r'),(82,0,'text','NULL',2,9,'Check Drill to thermal annular ring >=0.25mm',0,10,'NoAlert ','Null',1,'NULL\r'),(83,0,'text','NULL',2,9,' Check Outline & Cutout clearance ‐ >=0.5mm',0,11,'NoAlert ','Null',1,'NULL\r'),(84,0,'text','NULL',2,9,'Check Cu. cut in min. 0.150mm ',0,12,'NoAlert ','Null',1,'NULL\r'),(85,0,'text','NULL',2,9,'Check NPTH to ground Cu clearance min. 0.30mm',0,13,'NoAlert ','Null',1,'NULL\r'),(86,0,'text','NULL',2,9,'Check same net spacing value -Ref-Sop',0,14,'NoAlert ','Null',1,'NULL\r'),(87,0,'text','NULL',2,9,'Tear Drops: Multi Layer ‐ Only for inner layers if AR < 0.2mm Take customer approval.',0,15,'NoAlert ','Null',1,'NULL\r'),(88,0,'text','NULL',2,9,' Outline to Cu (Rout - 0.3 to 0.20mm Score : 0.5 to 0.45mm)',0,16,'NoAlert ','Null',1,'NULL\r'),(89,0,'text','NULL',2,9,'Etch Compensation as per Base copper- Refer SOP',0,17,'NoAlert ','Null',1,'NULL\r'),(90,0,'text','NULL',2,9,'Via filled part numbers etch compesantion - Refer SOP',0,18,'NoAlert ','Null',1,'NULL\r'),(91,0,'text','NULL',2,9,'Cu repair in all Layers including Neg layer  - Ref SOP',0,19,'NoAlert ','Null',1,'NULL\r'),(92,0,'text','NULL',2,9,'Net Compare',0,20,'NoAlert ','Null',1,'NULL\r'),(93,0,'text','NULL',2,11,'Ensure min. Text height of 1.0mm & text line width of 0.20mm(For stringent spec ref SOP-LP)',0,1,'NoAlert ','Null',1,'NULL\r'),(94,0,'text','NULL',2,11,'Min. clearance copper edge to silk line text / line is 0.20mm, from copper edge to silks ring is 0.25mm(On ground give additional clearence)',0,2,'NoAlert ','Null',1,'NULL\r'),(95,0,'text','NULL',2,11,'If LP is covering via holes clip the legend by via mask +0.1mm refer the drawing instruction.',0,3,'NoAlert ','Null',1,'NULL\r'),(96,0,'text','NULL',2,11,'Shrink all Legend films-with shrink value Y-0.16mm , X-0.08 mm keeping corner zero irrespective of panel size.',0,4,'NoAlert ','Null',1,'NULL\r'),(97,0,'text','NULL',2,11,' Thermal legend printing, printed after ENIG / Immersion Tin process. (Add Acid cleaning procees after BBT for ENIG parts)',0,5,'NoAlert ','Null',1,'NULL\r'),(98,0,'text','NULL',2,12,'Add Ascent logo in the specified location given in drawing / any other document ',0,1,'NoAlert ','Null',1,'NULL\r'),(99,0,'text','NULL',2,12,'Insert PB free logo for Lead Free HAL finish.',0,2,'NoAlert ','Null',1,'NULL\r'),(100,0,'text','NULL',2,12,'Insert \"RoHS\" text to indicate RoHS board if specified by customer',0,3,'NoAlert ','Null',1,'NULL\r'),(101,0,'text','NULL',2,12,'UL requirements (if customer requested):  Insert  UL logo  based on material & process approval for Ascent.',0,4,'NoAlert ','Null',1,'NULL\r'),(102,0,'text','NULL',2,12,' Insert  UL file # \"E208727\". If space is available else print on rib ',0,5,'NoAlert ','Null',1,'NULL\r'),(103,0,'text','NULL',2,12,'Insert BBT OK mark',0,6,'NoAlert ','Null',1,'NULL\r'),(104,0,'text','NULL',2,12,'Add customer logo if required - Ref Customer Spec.',0,7,'NoAlert ','Null',1,'NULL\r'),(105,0,'text','NULL',2,12,'Insert batch/date code in the location specified by customer - Ref SOP',0,8,'NoAlert ','Null',1,'NULL\r'),(106,0,'text','NULL',2,12,'Insert cavity number (per the given format if anything specified in the customer data)',0,9,'NoAlert ','Null',1,'NULL\r'),(107,0,'text','NULL',2,12,'Check Logo not on drill/rout/score/Cu area.',0,10,'NoAlert ','Null',1,'NULL\r'),(108,0,'text','NULL',2,12,'Material code e.g. FR4 to be added if requested by customer',0,10,'NoAlert ','Null',1,'NULL\r'),(109,0,'text','NULL',2,12,'Plot # 111 to be added if requeste by customer',0,10,'NoAlert ','Null',1,'NULL\r'),(110,0,'text','NULL',2,12,'Net Compare & save',0,10,'NoAlert ','Null',1,'NULL\r'),(111,0,'text','NULL',2,13,'Mask clearance : both top & bottom : 0.075mm  (min.: 0.05mm with customer concurrence)',0,1,'NoAlert ','Null',1,'NULL\r'),(112,0,'text','NULL',2,13,'Track exposure (distance to Cu) :   > Solder mask clearance (40:60 Ratio)',0,2,'NoAlert ','Null',1,'NULL\r'),(113,0,'text','NULL',2,13,'Verify mask opening for via pads.',0,3,'NoAlert ','Null',1,'NULL\r'),(114,0,'text','NULL',2,13,'Mask clearance for Npth  drills : drill +0.3mm /Any mask opening in design for holes should have opening hole dia +0.3mm.',0,4,'NoAlert ','Null',1,'NULL\r'),(115,0,'text','NULL',2,13,'a) Verify isolated pads in outer layer (Copper pads without mask opening)\n b) If all pads are covered by SM (BBT test points) add BBT process before PISM',0,5,'NoAlert ','Null',1,'NULL\r'),(116,0,'text','NULL',2,13,'Pad to pad spacing : min 0.1mm. (same net not required to shave)',0,6,'NoAlert ','Null',1,'NULL\r'),(117,0,'text','NULL',2,13,'Solderdam base width:   ≥ 0.1 mm for green mask',0,7,'NoAlert ','Null',1,'NULL\r'),(118,0,'text','NULL',2,13,'≥ 0.12 mm for red, yellow, blue & pink. For spec <0.12 ref SM SOP',0,8,'NoAlert ','Null',1,'NULL\r'),(119,0,'text','NULL',2,13,' ≥ 0.15 mm for white & black mask',0,9,'NoAlert ','Null',1,'NULL\r'),(120,0,'text','NULL',2,13,'If mask colour other than green, specify the SM ink colour in the supply panel / process panel',0,10,'NoAlert ','Null',1,'NULL\r'),(121,0,'text','NULL',2,13,'Check for edge plated or PTH slots > 10mm if present PPL should be symteric.',0,11,'NoAlert ','Null',1,'NULL\r'),(122,0,'text','NULL',2,13,'Base copper >105 micron to be added with second solder mask process.',0,12,'NoAlert ','Null',1,'NULL\r'),(123,0,'text','NULL',2,13,'Check  solder mask colour & specific ink requirement (for immersion tin finish \ndiscuss with production)',0,13,'NoAlert ','Null',1,'NULL\r'),(124,0,'text','NULL',2,13,'Mask one side opening and one side closed via is allowed only for DHS <=0.45mm - PRINT TEXT \"TENTING SIDE \" ON THE SOLDERMASK COVERED SIDE and add text \"Micro etching to be done,see the direction\" in the requirement coulmn of ENIG process ',0,14,'NoAlert ','Null',1,'NULL\r'),(125,0,'text','NULL',2,13,' If tented via overlapping/ very close to SMD raise query',0,15,'NoAlert ','Null',1,'NULL\r'),(126,0,'text','NULL',2,13,' For Immersion tin/ENIG/Hard gold, holes opened on both sides is feasible subject to DHS >= 0.4 mm',0,16,'NoAlert ','Null',1,'NULL\r'),(127,0,'text','NULL',2,13,'Soldermask plugged Via holes to have SM tenting on both sides',0,17,'NoAlert ','Null',1,'NULL\r'),(128,0,'text','NULL',2,13,'Provide etch compansation for all features based on base copper thickness. For etch compansation valus refer SOP.',0,18,'NoAlert ','Null',1,'NULL\r'),(129,0,'text','NULL',2,13,'Via filled part numbers etch compesantion - Refer SOP',0,19,'NoAlert ','Null',1,'NULL\r'),(130,0,'text','NULL',2,13,'Copper repair in all Layers including Neg layer  - Ref SOP',0,20,'NoAlert ','Null',1,'NULL\r'),(131,0,'text','NULL',2,13,'Net Compare and save',0,21,'NoAlert ','Null',1,'NULL\r'),(132,0,'text','NULL',2,16,'\nCheck  NPTH to ground Cu clearance min. 0.30mm \n\n\n',0,1,'NoAlert ','Null',1,'NULL\r'),(133,0,'text','NULL',2,16,'Check  NPTH to pad or track min. 0.20mm ',0,2,'NoAlert ','Null',1,'NULL\r'),(134,0,'text','NULL',2,16,'Check  spacing & Annular ring as per SOP ',0,3,'NoAlert ','Null',1,'NULL\r'),(135,0,'text','NULL',2,16,'Check Hanging Tracks ',0,4,'NoAlert ','Null',1,'NULL\r'),(136,0,'text','NULL',2,16,'Check Copper cut in min. 0.20mm',0,5,'NoAlert ','Null',1,'NULL\r'),(137,0,'text','NULL',2,16,'Check same net spacing value -Ref-Sop ',0,6,'NoAlert ','Null',1,'NULL\r'),(138,0,'text','NULL',2,16,'Outline to Cu (Rout - 0.3 to 0.20mm Score : 0.5 to 0.45mm)',0,7,'NoAlert ','Null',1,'NULL\r'),(139,0,'text','NULL',2,16,'Etch Compensation as per Base copper- Refer SOP',0,8,'NoAlert ','Null',1,'NULL\r'),(140,0,'text','NULL',2,16,'Via filled part numbers etch compesantion - Refer SOP',0,9,'NoAlert ','Null',1,'NULL\r'),(141,0,'text','NULL',2,16,'Cu repair in all Layers including Neg layer  - Ref SOP',0,10,'NoAlert ','Null',1,'NULL\r'),(142,0,'text','NULL',2,16,'Net Compare',0,11,'NoAlert ','Null',1,'NULL\r'),(143,0,'text','NULL',2,17,'Create supply panel drawing as per customer requirement',0,1,'NoAlert ','Null',1,'NULL\r'),(144,0,'text','NULL',2,17,'Dimension all the sides, create drill table in drill drawing',0,2,'NoAlert ','Null',1,'NULL\r'),(145,0,'text','NULL',2,17,'Ensure to provide dimension from mouting hole center to panel edge to prevent routing  tapered edge',0,3,'NoAlert ','Null',1,'NULL\r'),(146,0,'text','NULL',2,17,'Add part number, revision and tolerance details',0,4,'NoAlert ','Null',1,'NULL\r'),(147,0,'text','NULL',2,17,'Create V scoring / Jump scoring drawing if required and dimension each PCB size and Jump scoring hole to hole distance',0,5,'NoAlert ','Null',1,'NULL\r'),(148,0,'text','NULL',2,18,'Refer work order for PPL size and number of circuits / PPL ',0,1,'NoAlert ','Null',1,'NULL\r'),(149,0,'text','NULL',2,18,' Cut all outlines from outline layer & paste in silk screen layer',0,2,'NoAlert ','Null',1,'NULL\r'),(150,0,'text','NULL',2,18,' Make supply panel outline as contour.',0,3,'NoAlert ','Null',1,'NULL\r'),(151,0,'text','NULL',2,18,'For too much of copper area difference from Top to bottom layer, choose panel plating process',0,4,'NoAlert ','Null',1,'NULL\r'),(152,0,'text','NULL',2,18,'For gold plated boards - Panel size should not exceed 508 X 370mm',0,5,'NoAlert ','Null',1,'NULL\r'),(153,0,'text','NULL',2,18,'For impedance coupon -Select panel size such that impedance copuns are  accomodated-Ref SOP',0,6,'NoAlert ','Null',1,'NULL\r'),(154,0,'text','NULL',2,18,' If part is tool punched provide PCB to PCB gap of 5.0mm on length side(e.g. 250x 120mm spl size provide 5.0mm gap between 250mm length)',0,7,'NoAlert ','Null',1,'NULL\r'),(155,0,'text','NULL',2,18,'Min 10.0 mm gap from PISM clamping holes(3.3 mm) to board edge',0,8,'NoAlert ','Null',1,'NULL\r'),(156,0,'text','NULL',2,18,'Horizontal  Immersion tin & OSP finish PCB\'s SPL size min. 100 x 100mm max width 650mm',0,9,'NoAlert ','Null',1,'NULL\r'),(157,0,'text','NULL',2,18,'615 X 465 maximum panel for MLB(> this to be discussed with MLB team and take approval)',0,10,'NoAlert ','Null',1,'NULL\r'),(158,0,'text','NULL',2,18,' 620 X 540 maximum panel for D/S',0,11,'NoAlert ','Null',1,'NULL\r'),(159,0,'text','NULL',2,18,'Add 2X2mm square pad at a locations in a panel both Top & Bottom side to verify HASL Thickness during HASL Process',0,12,'NoAlert ','Null',1,'NULL\r'),(160,0,'text','NULL',2,18,' For epoxy boards min thief area of 7.0mm to be considered',0,13,'NoAlert ','Null',1,'NULL\r'),(161,0,'text','NULL',2,18,'Process panel thief area copper should be only 8.0mm. And  For HAL / LFHAL SM opening in the thief are should be only 4.0mm) (Refer SOP) ',0,14,'NoAlert ','Null',1,'NULL\r'),(162,0,'text','NULL',2,18,'Run panel plus & do process panel -  Ref SOP',0,15,'NoAlert ','Null',1,'NULL\r'),(163,0,'text','NULL',2,18,'Do not expand  the layers (keep Block aperture as it is)',0,16,'NoAlert ','Null',1,'NULL\r'),(164,0,'text','NULL',2,18,'Move all outlines from slik screen layer to outline layer',0,17,'NoAlert ','Null',1,'NULL\r'),(165,0,'text','NULL',2,18,' Check Olec hole should be 7mm away from PCB area ',0,18,'NoAlert ','Null',1,'NULL\r'),(166,0,'text','NULL',2,18,'Check maximum distance for X- ray drilling is < 700mm and minimum distance of 305mm',0,19,'NoAlert ','Null',1,'NULL\r'),(167,0,'text','NULL',2,18,'X-ray drilling coupon should appear only in inner layers for accurate drilling. (If in inner layers any layer is dummy add annulus pad of 6.0 x 5.0mm )',0,20,'NoAlert ','Null',1,'NULL\r'),(168,0,'text','NULL',2,18,' Plating area with hole wall to calculate and add in PCB information.',0,21,'NoAlert ','Null',1,'NULL\r'),(169,0,'text','NULL',2,18,'Summary stack layer alignment coupon to be added in all multilayer inner layers.To check layer alignment. ',0,22,'NoAlert ','Null',1,'NULL\r'),(170,0,'text','NULL',2,19,'Create layer name as per SOP (e.g. SSPeel, Cspeel)',0,1,'NoAlert ','Null',1,'NULL\r'),(171,0,'text','NULL',2,19,'Peelable clearance min. 0.50mm from solder mask',0,2,'NoAlert ','Null',1,'NULL\r'),(172,0,'text','NULL',2,19,'Peelable clearance min. 0.50mm from adjacent hole /slot / v score/ solder pad',0,3,'NoAlert ','Null',1,'NULL\r'),(173,0,'text','NULL',2,19,'Peelable should not cover the NPTH / PTH holes diameter > 1.50mm. If present raise EQ',0,4,'NoAlert ','Null',1,'NULL\r'),(174,0,'text','NULL',2,19,'Peelable pattern should be joined all together to ease peeling the jining link should be min. 3mm width',0,5,'NoAlert ','Null',1,'NULL\r'),(175,0,'text','NULL',2,20,'Add%part in all layers as below.Type of board (D/Sor M/S),customer name,Part number ,Date ,Panel Size,Copper area,MinLw & Spacing, Layer namings, Jobe done by :\"Name\" ',0,1,'NoAlert ','Null',1,'NULL\r'),(176,0,'text','NULL',2,20,'Underline the respective layer names in all layers',0,2,'NoAlert ','Null',1,'NULL\r'),(177,0,'text','NULL',2,20,' Add respective finish plating area / PCB in copper layer(Enig,Silver,Gold,Tin)',0,3,'NoAlert ','Null',1,'NULL\r'),(178,0,'text','NULL',2,20,' If finish is ENIG & base copper >70microns (Ref SOP - surface-finish)',0,4,'NoAlert ','Null',1,'NULL\r'),(179,0,'text','NULL',2,20,'Increase thief (copper frame) by 10.0mm in pattern layers ',0,5,'NoAlert ','Null',1,'NULL\r'),(180,0,'text','NULL',2,20,'Remove slivers <0.30mm in panel dotted hatch area',0,6,'NoAlert ','Null',1,'NULL\r'),(181,0,'text','NULL',2,20,'For full gold/Nickel/Tin/Silver plating boards :',0,7,'NoAlert ','Null',1,'NULL\r'),(182,0,'text','NULL',2,20,' provide plating connections from supply panel to process panel ',0,8,'NoAlert ','Null',1,'NULL\r'),(183,0,'text','NULL',2,20,'Delete 7.0mm mask opening frame in thief area',0,9,'NoAlert ','Null',1,'NULL\r'),(184,0,'text','NULL',2,20,'Provide mask opening of 140mm length & 8.0mm width for panel clamping provide on shorter side',0,10,'NoAlert ','Null',1,'NULL\r'),(185,0,'text','NULL',2,20,'Add dotted lines in both mask layers for panel cutting reference(plating purpose)',0,11,'NoAlert ','Null',1,'NULL\r'),(186,0,'text','NULL',2,20,'Min clearance of 15.0mm required from clamping bar to plated edge',0,12,'NoAlert ','Null',1,'NULL\r'),(187,0,'text','NULL',2,20,'Verify Netlist for plating connection / disconnection/Gap should be more between disconnection tracks to avoide short',0,13,'NoAlert ','Null',1,'NULL\r'),(188,0,'text','NULL',2,20,'Convert positive to negative layer for Inner layers  & D/s NPTH board outer layers ',0,14,'NoAlert ','Null',1,'NULL\r'),(189,0,'text','NULL',2,20,'Creation of Rout layer:\na) Add Rout layer DPF\nb) Do Step & repeat of Rout layer, if panel is flip flop/uneven gap/irregular orientation between supply panel',0,15,'NoAlert ','Null',1,'NULL\r'),(190,0,'text','NULL',2,20,'Prepare \"prepreg\" rout Layer -Ref SOP(MLB)',0,16,'NoAlert ','Null',1,'NULL\r'),(191,0,'text','NULL',2,20,'Do image compare with single up & spl level both verification must be ensure after PPL done ',0,17,'NoAlert ','Null',1,'NULL\r'),(192,0,'text','NULL',2,20,'Create Jump score drawing for process / supply panel if panel is jump scored',0,18,'NoAlert ','Null',1,'NULL\r'),(193,0,'text','NULL',2,20,'Prepare \"Product dairy\"',0,19,'NoAlert ','Null',1,'NULL\r'),(194,0,'text','NULL',2,20,' Prepare\"PCB Production information form\"',0,20,'NoAlert ','Null',1,'NULL\r'),(195,0,'text','NULL',2,20,' Prepare \"Process flow /Quality plan\"(1) To add AOI process refer guidelines. 2) Jobs with DHS>=0.35mm diameter do not need ultrasonic cleaning process)',0,21,'NoAlert ','Null',1,'NULL\r'),(196,0,'text','NULL',2,20,'Prepare \"Min line width & Min. spacing\" and Gold area document(for gold plating)',0,22,'NoAlert ','Null',1,'NULL\r'),(197,0,'text','NULL',2,20,' prepare controlled impedance details drawing & Controlled impedance linewidth and spacing drawing',0,23,'NoAlert ','Null',1,'NULL\r'),(198,0,'text','NULL',2,20,'When master is loaded check the line width <0.0254mm contourize the same and save',0,24,'NoAlert ','Null',1,'NULL\r'),(199,0,'text','NULL',2,20,'Save the job',0,25,'NoAlert ','Null',1,'NULL\r'),(200,0,'text','NULL',1,21,'Down loading of the data and Print all necessary documents',0,1,'NoAlert ','Null',1,'NULL\r'),(201,0,'text','NULL',1,21,'Input the data in to system, Check for Gerber‐274X/Gerber‐274D and if Gerber‐274X do input in to ucam',0,2,'NoAlert ','Null',1,'NULL\r'),(202,0,'text','NULL',1,21,'If Gerber‐274D :                                 \n a) Request customer to get Gerber - 274x gerber           \n b) If 274x not presents, do aperture conversion and Create wheel and input to the ucam \n c) Take customer approval for 274D gerber \n',0,3,'NoAlert ','Null',1,'NULL\r'),(203,0,'text','NULL',1,21,'Create wheel for drill file with respect to format.',0,4,'NoAlert ','Null',1,'NULL\r'),(204,0,'text','NULL',1,21,'Review  customer documents / Specifications / E-mail / Drawings',0,5,'NoAlert ','Null',1,'NULL\r'),(205,0,'text','NULL',1,21,'Highlight required instructions',0,6,'NoAlert ','Null',1,'NULL\r'),(206,0,'text','NULL',1,21,'Ensure part number & revision in all  inputs, it should be same   ',0,7,'NoAlert ','Null',1,'NULL\r'),(207,0,'text','NULL',1,21,'Cross check  customer data specifications with\na) Acceptance criteria report - Ref  SOP \nb) General tolerances - Ref  SOP \n',0,8,'NoAlert ','Null',1,'NULL\r'),(208,0,'text','NULL',1,21,'a) Check & modify layer by changing the layer name (Ref  SOP)\nb) Align all layers □\nc) give alias name and save the job in \"master\" folder \n',0,9,'NoAlert ','Null',1,'NULL\r'),(209,0,'text','NULL',1,21,'a) Prepare layer stack-up as per customer specification (M/L boards) □\nb) Check for material availability in store stocks according to layer stack-up / drawing material spec. (Base Cu Thickness, Tg, Core thickness etc) □\n',0,10,'NoAlert ','Null',1,'NULL\r'),(210,0,'text','NULL',1,21,'Save job in \"work\" folder',0,11,'NoAlert ','Null',1,'NULL\r'),(211,0,'text','NULL',1,21,'Verify all dimensions & notes in gerber with reference to customer drawing',0,12,'NoAlert ','Null',1,'NULL\r'),(212,0,'text','NULL',1,21,'a) Create outline layer \nb) Create rout layer \nc) Create Vcut layer if scoring is present as per drawing with  apperture value ',0,13,'NoAlert ','Null',1,'NULL\r'),(213,0,'text','NULL',1,21,'Check for any required information available outside of outline & take a print out if information presents',0,14,'NoAlert ','Null',1,'NULL\r'),(214,0,'text','NULL',1,21,'Deletion of features outside the outline ',0,15,'NoAlert ','Null',1,'NULL\r'),(215,0,'text','NULL',1,21,'Create net list and Reference Layer (Ensure any connection is shorting outside the contour like Gold Connection)',0,16,'NoAlert ','Null',1,'NULL\r'),(216,0,'text','NULL',1,21,'Flash making in outer layers & mask layers',0,17,'NoAlert ','Null',1,'NULL\r'),(217,0,'text','NULL',1,21,'Countourize in required layers (Contours+reverse aperture)',0,18,'NoAlert ','Null',1,'NULL\r'),(218,0,'text','NULL',1,21,'Verify net list. If no error, Overwrite net list. If any Error, Correct them, Verify and Overwrite',0,19,'NoAlert ','Null',1,'NULL\r'),(219,0,'text','NULL',1,21,'Verify presense of special process like  Peelable layer, Carbon layer , Silver layer ,Impedance coupon requirement and Edge plating. If present created the layers on respected sides. Ref SOP',0,20,'NoAlert ','Null',1,'NULL\r'),(220,0,'text','NULL',1,21,'a) Assign aperture name in drill layer like \"PTH\" \"NPTH\" \"USE SAME DIA\" etc. \\n b) Assign attibutes for all drill apertures ',0,21,'NoAlert ','Null',1,'NULL\r'),(221,0,'text','NULL',1,21,'Separate Npth drills & Delete the Npth pads in Cu layers',0,22,'NoAlert ','Null',1,'NULL\r'),(222,0,'text','NULL',1,21,'Drill: Verify drill size & quantity with respect to Documents/Drawings/Gerber',0,23,'NoAlert ','Null',1,'NULL\r'),(223,0,'text','NULL',1,21,'Min finished drill size > 0.20mm ',0,24,'NoAlert ','Null',1,'NULL\r'),(224,0,'text','NULL',1,21,'Verify slots/ breaking holes',0,25,'NoAlert ','Null',1,'NULL\r'),(225,0,'text','NULL',1,21,'Add slots / drills  if any as per drawing or other spec',0,26,'NoAlert ','Null',1,'NULL\r'),(226,0,'text','NULL',1,21,'Copy >4.20mm NPTH drills to rout layer ',0,27,'NoAlert ','Null',1,'NULL\r'),(227,0,'text','NULL',1,21,' Check for pressfit hole requirement, if yes, calculate DHS run pressfit excel sheet to know DHS',0,28,'NoAlert ','Null',1,'NULL\r'),(228,0,'text','NULL',1,21,' Create Pth slots refer drawing and increase the slot length based on customer requirement (detail-A slots in APDS drawings)  - Ref SOP',0,29,'NoAlert ','Null',1,'NULL\r'),(229,0,'text','NULL',1,21,' Slots- PTH/NPTH slot check width to length ratio if < 1:2 run  excel sheet to know the slot edge holes diameter and distance and implement',0,30,'NoAlert ','Null',1,'NULL\r'),(230,0,'text','NULL',1,21,'When added corner holes refer to SOP',0,31,'NoAlert ','Null',1,'NULL\r'),(231,0,'text','NULL',1,21,'Round off all drills sizes and merge if they are same sizes',0,32,'NoAlert ','Null',1,'NULL\r'),(232,0,'text','NULL',1,21,'Make separate tool for ground via holes if Dia <0.4(Don\'t do this if via plugging / filling requirement is present in the spec, Also ensure there are no different size via\'s)',0,33,'NoAlert ','Null',1,'NULL\r'),(233,0,'text','NULL',1,21,'When via drilled with same dia ensure tolerance ± 0.15 mm ',0,34,'NoAlert ','Null',1,'NULL\r'),(234,0,'text','NULL',1,21,' SM plugging via holes should have DHS<= 0.45mm',0,35,'NoAlert ','Null',1,'NULL\r'),(235,0,'text','NULL',1,21,'Raise query to customer if tolerance value < standard tolerance',0,36,'NoAlert ','Null',1,'NULL\r'),(236,0,'text','NULL',1,21,' Remove NPTH copper pads in all layers (Except NEG. Layer) if pads are <= drill size',0,37,'NoAlert ','Null',1,'NULL\r'),(237,0,'text','NULL',1,21,' If copper pads >NPTH drill, drill those NPTH drills in 2 nd stage/rout stage - Ref SOP',0,38,'NoAlert ','Null',1,'NULL\r'),(238,0,'text','NULL',1,21,'NPTH slot without copper clearance raise query provide 0.1mm all around clearance',0,39,'NoAlert ','Null',1,'NULL\r'),(239,0,'text','NULL',1,21,'Check Plated drills & slots without copper pads',0,40,'NoAlert ','Null',1,'NULL\r'),(240,0,'text','NULL',1,21,' If pth drills & slots without copper pads, raise query (Landless pth  > 3mm drills  not     possible)',0,41,'NoAlert ','Null',1,'NULL\r'),(241,0,'text','NULL',1,21,'Please check component mounting holes & slots or pair of holes & slots should be done in same process (Either both in drilling or both routing).',0,42,'NoAlert ','Null',1,'NULL\r'),(242,0,'text','NULL',1,21,' Assign aperture name in drill layer like \"PTH\" \"NPTH\" \"USE SAME DIA\" etc',0,43,'NoAlert ','Null',1,'NULL\r'),(243,0,'text','NULL',1,21,'Assign attibutes for all drill apertures',0,44,'NoAlert ','Null',1,'NULL\r'),(244,0,'text','NULL',1,21,'Register drill layer upto 30 to 50 microns with respect to Cu layers',0,45,'NoAlert ','Null',1,'NULL\r'),(245,0,'text','NULL',1,21,'Verify net list',0,46,'NoAlert ','Null',1,'NULL\r'),(246,0,'text','NULL',2,26,'Upon loading the gerber layers in CAM, check for the layer definition (e.g. Top layer / bottom layer /GBL / GTL) and then check the text redability, for bottom layers text should be non redable and for top layer text should be readable else raise EQ.',0,1,'NoAlert ','Null',1,'NULL\r'),(247,0,'text','NULL',2,26,'\nCheck  NPTH to ground Cu clearance min. 0.30mm \n\n\n',0,2,'NoAlert ','Null',1,'NULL\r'),(248,0,'text','NULL',2,26,'Check  NPTH to pad or track min. 0.30mm ',0,3,'NoAlert ','Null',1,'NULL\r'),(249,0,'text','NULL',2,26,'Check  spacing & Annular ring as per SOP ',0,4,'NoAlert ','Null',1,'NULL\r'),(250,0,'text','NULL',2,26,'Check Hanging Tracks ',0,5,'NoAlert ','Null',1,'NULL\r'),(251,0,'text','NULL',2,26,'Check Copper cut in min. 0.20mm',0,6,'NoAlert ','Null',1,'NULL\r'),(252,0,'text','NULL',2,26,'Check same net spacing value -Ref-Sop ',0,7,'NoAlert ','Null',1,'NULL\r'),(253,0,'text','NULL',2,26,'Outline to Cu (Rout - 0.3 to 0.20mm Score : 0.5 to 0.45mm)',0,8,'NoAlert ','Null',1,'NULL\r'),(254,0,'text','NULL',2,26,'Etch Compensation as per Base copper- Refer SOP',0,9,'NoAlert ','Null',1,'NULL\r'),(255,0,'text','NULL',2,26,'Cu repair  - Ref SOP',0,10,'NoAlert ','Null',1,'NULL\r'),(256,0,'text','NULL',2,26,'Net Compare',0,11,'NoAlert ','Null',1,'NULL\r'),(257,0,'text','NULL',2,27,'Create layer on respected sides (e.g. Csplug / Ssplug)',0,1,'NoAlert ','Null',1,'NULL\r'),(258,0,'text','NULL',2,27,'SM plugging layer pad dia should be as per below spcification:\n i) DHS +0.1 -If negative film \n ii) DHS +0.6 - If positive film',0,2,'NoAlert ','Null',1,'NULL\r'),(259,0,'text','NULL',2,27,'SM plugging not feasible for the pads which has solder mask opening on both sides. If present raise EQ.',0,3,'NoAlert ','Null',1,'NULL\r'),(260,0,'text','NULL',2,27,'For pads having solder mask opening on one side and solder mask coverage on opposite side - In Negative film remove pad where solder mask opening is present',0,4,'NoAlert ','Null',1,'NULL\r'),(261,0,'text','NULL',2,27,'SM plugging DHS should be between 0.30mm to 0.45mm (DHS <0.30mm raise EQ for SM tenting. DHS>0.45mm raise EQ that not feasible)',0,5,'NoAlert ','Null',1,'NULL\r'),(262,0,'text','NULL',2,27,'Solder mask plugging dimple Max 0.30 is feasible',0,6,'NoAlert ','Null',1,'NULL\r'),(263,0,'text','NULL',2,27,'Fixer routing - change via dia to 2.0mm and merge in routing wherever it is too close)',0,7,'NoAlert ','Null',1,'NULL\r'),(264,0,'text','NULL',2,27,'Net compare and save',0,8,'NoAlert ','Null',1,'NULL\r'),(265,0,'text','NULL',2,28,'Check wheather panel is feasible for V score / Jump score - Ref SOP',0,1,'NoAlert ','Null',1,'NULL\r'),(266,0,'text','NULL',2,28,'Check \'v\' score depth and web tolerances should be min. +/-0.10mm',0,2,'NoAlert ','Null',1,'NULL\r'),(267,0,'text','NULL',2,28,'Check \'v\' scored board edge tolerance should be as per Ascent general tolerances',0,3,'NoAlert ','Null',1,'NULL\r'),(268,0,'text','NULL',2,28,'Maintain min. 0.50mm spacing from \'v\' score line to adjacent copper',0,4,'NoAlert ','Null',1,'NULL\r'),(269,0,'text','NULL',2,28,'Check Score cutter angle in fab drawing (availbale in 30 deg & 60 deg.)',0,5,'NoAlert ','Null',1,'NULL\r'),(270,0,'text','NULL',2,28,'Create jump / \'V\' score drawing',0,6,'NoAlert ','Null',1,'NULL\r'),(271,0,'text','NULL',2,28,'when vscore is passing through the rout slots, slot to vscoring  maintain 0.1mm min. clearance by increasing the slot width. Raise quary to customer in this regard during data editing.',0,7,'NoAlert ','Null',1,'NULL\r'),(272,0,'text','NULL',2,28,'V SCORING TEST POINTS NOT REQUIRED FOR PART NUMBERS OF PRICOL (COIMBATORE PLANT-1) AND SGS TECHNICS\na) AS PER  INTERNAL IOM FROM Q.A - THIS IS APPLICABLE ONLY FOR DOUBLE AND MULTI LAYER PARTS\nb) PRICOL COIMBATORE IS PRINTED AS PRICOL PLANT - 1 IN THE WORK ORDER',0,8,'NoAlert ','Null',1,'NULL\r'),(273,0,'text','NULL',2,28,'APPLIES ONLY FOR \'V\' SCORING :\nMax number of cutters in direction (X & Y) should be 8.',0,9,'NoAlert ','Null',1,'NULL\r'),(274,0,'text','NULL',2,28,' \'V\' score supply panel should be min. 100 x 100mm',0,10,'NoAlert ','Null',1,'NULL\r'),(275,0,'text','NULL',2,28,'Min. Spacing between two cutters should be 2.40mm or >3.50mm',0,11,'NoAlert ','Null',1,'NULL\r'),(276,0,'text','NULL',2,28,'Min single PCB size in a scored panel should be >15.50mm',0,12,'NoAlert ','Null',1,'NULL\r'),(277,0,'text','NULL',2,28,'APPLIES ONLY FOR \'JUMP\' SCORING :',0,13,'NoAlert ','Null',1,'NULL\r'),(278,0,'text','NULL',2,28,'Add 2.0mm holes 3 numbers in a panel in \'L\' shape should be min. 12.50mm away from the score line & should be NPTH holes with copper clearance around',0,14,'NoAlert ','Null',1,'NULL\r'),(279,0,'text','NULL',2,28,'Location hole pitch should be > 120.0mm',0,15,'NoAlert ','Null',1,'NULL\r'),(280,0,'text','NULL',2,28,'For sliver clearance details refer SOP.',0,16,'NoAlert ','Null',1,'NULL\r'),(281,0,'text','NULL',2,28,'Net compare and save',0,17,'NoAlert ','Null',1,'NULL\r'),(282,0,'text','NULL',2,31,'Create required layer  (e.g. Viafilling)',0,1,'NoAlert ','Null',1,'NULL\r'),(283,0,'text','NULL',2,31,'Via filling layer pad dia should be as per below spcification:\n i) Aluminum sheet drilling DHS +0.3 \n ii) Fixer routing - change via dia to 2.0mm and merge in routing wherever it is too close)',0,2,'NoAlert ','Null',1,'NULL\r'),(284,0,'text','NULL',2,31,'SM filling DHS should be between 0.30mm to 0.95mm (else raise EQ)',0,2,'NoAlert ','Null',1,'NULL\r'),(285,0,'text','NULL',2,31,'Net compare and save',0,2,'NoAlert ','Null',1,'NULL\r'),(286,0,'text','NULL',4,32,'Read Feedback sheet the changes done and ensure the same in the job.',0,1,'NoAlert ','Null',1,'NULL\r'),(287,0,'text','NULL',4,32,'Do Image compare',0,2,'NoAlert ','Null',1,'NULL\r'),(288,0,'text','NULL',4,32,'Check the origin set in one up/supply panel job.',0,3,'NoAlert ','Null',1,'NULL\r'),(289,0,'text','NULL',4,32,'Check the silk layers for clipping.',0,4,'NoAlert ','Null',1,'NULL\r'),(290,0,'text','NULL',4,32,'Check if copper is falling on scoring path.',0,5,'NoAlert ','Null',1,'NULL\r'),(291,0,'text','NULL',4,32,'Check the dimensions of fiducials and tooling holes.',0,6,'NoAlert ','Null',1,'NULL\r'),(292,0,'text','NULL',4,32,'check dot pattern incorporated on handling edges.',0,7,'NoAlert ','Null',1,'NULL\r'),(293,0,'text','NULL',4,32,'Check for Correct Naming of all layers.',0,8,'NoAlert ','Null',1,'NULL\r'),(294,0,'text','NULL',4,32,'Check for the correct Tool order , size , attribute and qty in the drill layer',0,9,'NoAlert ','Null',1,'NULL\r'),(295,0,'text','NULL',4,32,'Ensure logo is placed on correct position & layer.',0,10,'NoAlert ','Null',1,'NULL\r'),(296,0,'text','NULL',4,32,'Ensure correct orientation of single circuits as per Drawing.',0,11,'NoAlert ','Null',1,'NULL\r'),(297,0,'text','NULL',2,37,'Create layer name as per SOP (e.g. SScarbon, Cscarbon)',0,1,'NoAlert ','Null',1,'NULL\r'),(298,0,'text','NULL',2,37,'Check that the minimum clearance of 0.25mm is provided between carbon and copper pad in each side ',0,2,'NoAlert ','Null',1,'NULL\r'),(299,0,'text','NULL',2,37,'Check that minimum gap of 0.5mm is maintained  between two carbon',0,3,'NoAlert ','Null',1,'NULL\r'),(300,0,'text','NULL',2,37,'carbon clearance min. 0.50mm from adjacent carbon hole /slot / v score/ solder pad',0,4,'NoAlert ','Null',1,'NULL\r'),(301,0,'text','NULL',2,37,'Check that undercoat ( min. clearance 1.0mm ) is provided wherever the carbon tracks are passing on copper tracks to prevent shorts.',0,5,'NoAlert ','Null',1,'NULL\r'),(302,0,'text','NULL',2,37,'Check for incorporation of carbon std. Test pad for all carbon printing PCB\'s ( if applicable )',0,6,'NoAlert ','Null',1,'NULL\r'),(303,0,'text','NULL',2,37,'Carbon finger type direction should be the alinged to carbon printig direction to prevent spread - to be added in PPL check point',0,7,'NoAlert ','Null',1,'NULL\r'),(304,0,'text','NULL',2,24,' >4.20mm npth drills should be given in rout layer only . ',0,1,'NoAlert ','Null',1,'NULL\r'),(305,0,'text','NULL',2,24,'Rout direction:  Inner routing clockwise and Outer routing anti clockwise. Refer routing guidelines',0,2,'NoAlert ','Null',1,'NULL\r'),(306,0,'text','NULL',2,24,'Rout Predrill:  \na) Predrill only for inner rout\nb) Predrills dia : Router bit size ‐ 0.05mm',0,3,'NoAlert ','Null',1,'NULL\r'),(307,0,'text','NULL',2,24,'If the inner cutout is in Round shape, drill need to be added irrespective of size',0,4,'NoAlert ','Null',1,'NULL\r'),(308,0,'text','NULL',2,24,'Copy locating holes from drill layer to rout layer',0,5,'NoAlert ','Null',1,'NULL\r'),(309,0,'text','NULL',2,24,'Compare Rout layer with outline to check for correctness',0,6,'NoAlert ','Null',1,'NULL\r'),(310,0,'text','NULL',2,24,'Provide rout compensation',0,7,'NoAlert ','Null',1,'NULL\r'),(311,0,'text','NULL',2,24,'Ensure route program such that spindle up - down movement is minimum.',0,8,'NoAlert ','Null',1,'NULL\r'),(312,0,'text','NULL',2,24,'For WOC programs compensate the program & verify the correctness & also ensure correctness of route program by reloading it into CAM.',0,9,'NoAlert ','Null',1,'NULL\r'),(313,0,'text','NULL',2,42,'Plotting:   All screen printed layers readable',0,1,'NoAlert ','Null',1,'NULL\r'),(314,0,'text','NULL',2,42,' All photo printing non readable',0,2,'NoAlert ','Null',1,'NULL\r'),(315,0,'text','NULL',2,42,'Prepare master film and convert as negative layer  plotting',0,3,'NoAlert ','Null',1,'NULL\r'),(316,0,'text','NULL',2,42,'Prepare drill master as positive  plotting',0,4,'NoAlert ','Null',1,'NULL\r'),(317,0,'text','NULL',2,42,'Refer Sop for plotting with DPI specification',0,5,'NoAlert ','Null',1,'NULL\r'),(318,0,'text','NULL',2,43,'Output/SOP:  ',0,1,'NoAlert ','Null',1,'NULL\r'),(319,0,'text','NULL',2,43,' Run \"drill optimization \" ,Take Drill output and copy to Respective dept. ',0,2,'NoAlert ','Null',1,'NULL\r'),(320,0,'text','NULL',2,43,' Create Pth rout program( if presents),copy to respective dept & pth rout process should be before drilling',0,3,'NoAlert ','Null',1,'NULL\r'),(321,0,'text','NULL',2,43,'Take Rout output and copy to Respective dept.',0,4,'NoAlert ','Null',1,'NULL\r'),(322,0,'text','NULL',2,43,'Take prepreg rout (for M/L) output and copy to Respective dept.',0,5,'NoAlert ','Null',1,'NULL\r'),(323,0,'text','NULL',2,43,'Prepare input for BBT and copy the input  to BBT dept.',0,6,'NoAlert ','Null',1,'NULL\r'),(324,0,'text','NULL',2,43,'Clear \"SAP\" & provide drawings /documents /films to respective dept.',0,7,'NoAlert ','Null',1,'NULL\r'),(325,0,'text','NULL',2,43,'Take production action for bulk production / For samples prepare bunch.',0,8,'NoAlert ','Null',1,'NULL\r'),(326,0,'text','NULL',2,43,'AOI program as per guidelines ',0,9,'NoAlert ','Null',1,'NULL\r'),(327,0,'text','NULL',2,43,'AFI program',0,10,'NoAlert ','Null',1,'NULL\r'),(328,0,'text','NULL',2,43,'cycle time (drilling & routing) ',0,11,'NoAlert ','Null',1,'NULL\r'),(330,0,'text','NULL',10,44,'Check for Gerber 274X / Gerber 274D.                               \n a) If Gerber 274X. directly input it into UCAM.          \n b) If Gerber 274D. do aperture conversion create wheel and input it into UCAM.\n c) Take customer approval for Gerber 274D.',0,2,'NoAlert',NULL,1,'NULL\n'),(331,0,'text','NULL',10,44,'Create wheel for drill file with respect to format.',0,3,'NoAlert',NULL,1,'NULL\n'),(332,0,'text','NULL',10,44,'Review and validate the following . \na) Customer documents         \nb) Specifications\nc) E-mail points\nd) Customer drawings',0,4,'NoAlert',NULL,1,'NULL\n'),(333,0,'text','NULL',10,44,'Ensure that the Part number and revision in all the inputs are the same.',0,5,'NoAlert',NULL,1,'NULL\n'),(334,0,'text','NULL',10,44,'Highlight the required instructions and specifications.',0,6,'NoAlert',NULL,1,'NULL\n'),(335,0,'text','NULL',10,44,'Cross check customer data specifications with the below documents.\na) Acceptance Criteria Report - Refer SOP',0,7,'NoAlert',NULL,1,'NULL\n'),(336,0,'text','NULL',10,44,'Study the requirement of all the BOM items listed below and verify the stock or suitability and raise EQ for non available items.\na) Laminate (Base copper thickness. Tg value. core thickness. etc). b) Solder mask Ink. c) Carbon. d) Peelable .e) Silver . f) Legend Ink. g) Surface Finish (For immersion Tin finish discuss with production). h) Imperdance Coupon requirement - Refer SOP',0,8,'NoAlert',NULL,1,'NULL\n'),(337,0,'text','NULL',10,44,'Review the Edge plating requirement',0,9,'NoAlert',NULL,1,'NULL\n'),(338,0,'text','NULL',10,44,'If control impedance is present. simulate controlled impedance and take customer approval.',0,10,'NoAlert',NULL,1,'NULL\n'),(339,0,'text','NULL',10,44,'Specify base and surface copper thickness and take customer Approval.',0,11,'NoAlert',NULL,1,'NULL\n'),(340,0,'text','NULL',10,44,'Check for the UL marking requirement from customer. Choose the relevaant UL approved laminate and soldermask inks and communicate to customer.',0,12,'NoAlert',NULL,1,'NULL\n'),(341,0,'text','NULL',10,44,'If plugging is specified. clarify whether it is soldermask pluggong or Epoxy plugging (Plugging is not feasible for soldermask opening on both sides of the via)',0,13,'NoAlert',NULL,1,'NULL\n'),(342,0,'text','NULL',10,44,'Tolerance details to be studied for holes. linear dimensions and board thickness. Raise EQ if tolerance value is less than standard tolerance value.',0,14,'NoAlert',NULL,1,'NULL\n'),(343,0,'text','NULL',10,44,'Verify Drill size. quantity & drawing dimensions  with reference to customer documents. drawings and Gerber.\r a) SM plugging via holes should have DHS<= 0.45 mm. Min. FHS 0.20mm',0,15,'NoAlert',NULL,1,'NULL\n'),(344,0,'text','NULL',10,44,'If scoring is present. verify the below points.\r a) Check whether the panel is feasible for V-Scoring or jump scoring - Refer SOP.\r b) Check V-Score depth. Web tolerance should be minimum +/-  0.10 mm.',0,16,'NoAlert',NULL,1,'NULL\n'),(345,0,'text','NULL',10,44,'Check for press fit hole requirement. If present. run press fit excel sheet to calculate the DHS.',0,17,'NoAlert',NULL,1,'NULL\n'),(346,0,'text','NULL',10,44,'Create layer stack up and get it approved from customer if there is a difference between customer specified and the proposed stack up.',0,18,'NoAlert',NULL,1,'NULL\n'),(347,0,'text','NULL',10,44,'While building layer stack up. consider symmetrical stack up to avoid warpage.',0,19,'NoAlert',NULL,1,'NULL\n'),(348,0,'text','NULL',10,44,'Between each layer. maintain minimum dielectric thickness of 90 microns.',0,20,'NoAlert',NULL,1,'NULL\n'),(349,0,'text','NULL',10,44,'For all foil stack up. penultimate layer height should not exceed 3-ply Prepreg.',0,21,'NoAlert',NULL,1,'NULL\n'),(350,0,'text','NULL',10,44,'For all HDI  boards. in blind via depth drill process. the aspect ratio should no exceed 1: 0.08',0,22,'NoAlert',NULL,1,'NULL\n'),(351,0,'text','NULL',10,44,'For all HDI and special process part numbers. feasibility check to be done.',0,23,'NoAlert',NULL,1,'NULL\n'),(352,0,'text','NULL',10,44,'Prepae process flow',0,24,'NoAlert',NULL,1,'NULL\n'),(353,0,'text','NULL',10,44,'Controlled impedance coupons to be prepared as per simulated results',0,25,'NoAlert',NULL,1,'NULL\n'),(354,0,'text','NULL',10,44,'Download customer data and print all the necessary documents.',0,0,'NoAlert',NULL,1,'NULL');
/*!40000 ALTER TABLE `checklist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `checklist-11022026`
--

DROP TABLE IF EXISTS `checklist-11022026`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `checklist-11022026` (
  `idchecklist` int unsigned NOT NULL AUTO_INCREMENT,
  `chkref` int DEFAULT NULL,
  `chktype` varchar(45) DEFAULT 'text',
  `chktypeval` varchar(45) DEFAULT NULL,
  `process` int unsigned DEFAULT NULL,
  `subproc` int unsigned DEFAULT NULL,
  `checkpoint` mediumtext,
  `script` int unsigned DEFAULT NULL,
  `chkorder` int unsigned DEFAULT NULL,
  `alert` mediumtext,
  `help` varchar(45) DEFAULT NULL,
  `status` tinyint(1) NOT NULL DEFAULT '0',
  `alertimg` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idchecklist`)
) ENGINE=InnoDB AUTO_INCREMENT=329 DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `checklist-11022026`
--

LOCK TABLES `checklist-11022026` WRITE;
/*!40000 ALTER TABLE `checklist-11022026` DISABLE KEYS */;
INSERT INTO `checklist-11022026` VALUES (1,0,'text','NULL',2,1,'Create supply panel as per drawing / Specification ',0,1,'NoAlert ','Null',1,'NULL\r'),(2,0,'text','NULL',2,1,'Provide 2.0mm corner radius for supply panel if breakaway strip is available or else provide 0.75mm radius',0,2,'NoAlert ','Null',1,'NULL\r'),(3,0,'text','NULL',2,1,'Check orientation (180deg rotation)of PCB as per drawing',0,3,'NoAlert ','Null',1,'NULL\r'),(4,0,'text','NULL',2,1,'Make Step & Repeat as per panel outline.',0,4,'NoAlert ','Null',1,'NULL\r'),(5,0,'text','NULL',2,1,'Add Fiducials as per drawing / Specification if given by customer or insert 3 fiduicals in breakaway strip in approximate location - Ref  SOP',0,5,'NoAlert ','Null',1,'NULL\r'),(6,0,'text','NULL',2,1,' Add Mounting holes and breaking holes as per drawing / Specification . Refer SOP',0,6,'NoAlert ','Null',1,'NULL\r'),(7,0,'text','NULL',2,1,'Add 1.0mm PTH check hole 2 number in the breakaway area in a supply panel',0,7,'NoAlert ','Null',1,'NULL\r'),(8,0,'text','NULL',2,1,'Add NPTH slots in drill layer (if Npth slot to copper clearance  is > 0.30mm and slot size is <1.0mm),other wise move to  rout layer',0,8,'NoAlert ','Null',1,'NULL\r'),(9,0,'text','NULL',2,1,'Add locating holes of diameter 3.0mm in 4 places  (If there is no space add 2.0mm dia hole)',0,9,'NoAlert ','Null',1,'NULL\r'),(10,0,'text','NULL',2,1,'Add 0.20mm delineation marks on all 4 corners in copper & silk layer  (Make sure lines are not touching the board)',0,10,'NoAlert ','Null',1,'NULL\r'),(11,0,'text','NULL',2,1,'Add \'V\' score test pads for \'V\' scoring jobs if rib is present. (Add test pads at  both ends if space available) refer SOP to know customer who doesn’t require test pad.',0,11,'NoAlert ','Null',1,'NULL\r'),(12,0,'text','NULL',2,1,' Add copper thieving on panel rails as per customer specification. If not specified add solid copper thieving in the breakaway strip by maintaining 0.5mm clearance for  outer layers  and star burst thieveing for inner layers.',0,12,'NoAlert ','Null',1,'NULL\r'),(13,0,'text','NULL',2,1,'Add part number with revision number in the breakaway strip (rib)',0,13,'NoAlert ','Null',1,'NULL\r'),(14,0,'text','NULL',2,1,'Add Mask clearance for  Fiducials,NPTH holes,breaking holes,Locating holes,Npth slots , Rout stage cutouts & slots',0,14,'NoAlert ','Null',1,'NULL\r'),(15,0,'text','NULL',2,1,'a)  Add supply panel outline with 0.2mm in both mask layers except electro plated parts.Refer SOP\nb)   Ensure there is  no copper exposure',0,15,'NoAlert ','Null',1,'NULL\n'),(16,0,'text','NULL',2,1,'For full gold/Silver/Nickel/Tin plated boards, provide plating conections, avoid \'V\' scored edges, and rout tabs- Ref SOP',0,16,'NoAlert ','Null',1,'NULL\r'),(17,0,'text','NULL',2,1,'If scoring presents:     a)  Check wheather panel is feasible for V score / Jump score - Ref SOP b) Check \'v\' score depth and web tolerances should be min. +/-0.10mm    c) Check \'v\' scored board edge tolerance should be as per Ascent general tolerances',0,17,'NoAlert ','Null',1,'NULL\n'),(18,0,'text','NULL',2,1,'Add coupons: Carbon layer : Targets, Annulus pad for registration,Carbon test coupon, Create under coat ( if required)',0,18,'NoAlert ','Null',1,'NULL\r'),(19,0,'text','NULL',2,1,'Silver layer : Targets, silver test coupon, Create under ( if  required)',0,19,'NoAlert ','Null',1,'NULL\r'),(20,0,'text','NULL',2,1,'Peelable layer : Targets,  Location hole Annulus pad, Fool proofing hole (if required) ',0,20,'NoAlert ','Null',1,'NULL\r'),(21,0,'text','NULL',2,1,' Plugging Layer : Targets,  Location hole Annulus pad',0,21,'NoAlert ','Null',1,'NULL\r'),(22,0,'text','NULL',2,1,' Carbon/ENIG /Hard Gold finish : Add additional 3 location holes dia 2.0mm',0,22,'NoAlert ','Null',1,'NULL\r'),(23,0,'text','NULL',2,1,'Drawings/Documents :',0,23,'NoAlert ','Null',1,'NULL\r'),(24,0,'text','NULL',2,1,'Create drill drawing for supply panel if not given by customer(Add all special instruction)',0,24,'NoAlert ','Null',1,'NULL\r'),(25,0,'text','NULL',2,1,'Create Mech. drawing for supply panel if not given by customer ',0,25,'NoAlert ','Null',1,'NULL\r'),(26,0,'text','NULL',2,1,' Create \'V\' score drawing for supply panel if panel is \'V\' scored',0,26,'NoAlert ','Null',1,'NULL\r'),(27,0,'text','NULL',2,1,'Do image compare',0,27,'NoAlert ','Null',1,'NULL\r'),(28,0,'text','NULL',2,1,'Set bed zero for all layers (origin)',0,28,'NoAlert ','Null',1,'NULL\r'),(29,0,'text','NULL',2,2,'DRC to be done for Blind Via as the same will be done for through holes.',0,1,'NoAlert ','Null',1,'NULL\r'),(30,0,'text','NULL',2,2,'Blind and buried Via drill Layer to be named as per  SOP.',0,2,'NoAlert ','Null',1,'NULL\r'),(31,0,'text','NULL',2,2,'Check copper pad is present for blind/burried drills on start and end copper layers.If not present provide copper pads for respecitve start and end copper layers and note it.',0,3,'NoAlert ','Null',1,'NULL\n'),(32,0,'text','NULL',2,2,'Net Compare and Save.',0,4,'NoAlert ','Null',1,'NULL'),(33,0,'text','NULL',2,3,'After completed the supplier panel 274x output all required layers and  save that in working directory \"DTC\" folder ',0,1,'NoAlert ','Null',1,'NULL\r'),(34,0,'text','NULL',2,3,'Out put the drill and mech drawing with pdf format and  save that in working directory \"DRAWINGS\" folder with ENG CODE',0,2,'NoAlert ','Null',1,'NULL\r'),(35,0,'text','NULL',2,3,'Prepare the MIN LW & SP document and  save that in working directory \"DOCUMENTS\" folder with ENG CODE.',0,3,'NoAlert ','Null',1,'NULL\r'),(36,0,'text','NULL',2,3,'Fill out PRODUCTION-INFORMATION-FORM  and save that in working directory \"DOCUMENTS\" folder with ENG CODE.',0,4,'NoAlert ','Null',1,'NULL\r'),(37,0,'text','NULL',2,3,'Fill out (DS-ML) CHECK SHEET.xls and save that in working directory \"DOCUMENTS\" folder with ENG CODE.',0,5,'NoAlert ','Null',1,'NULL\r'),(38,0,'text','NULL',2,3,'Prepare Feed back report.',0,6,'NoAlert ','Null',1,'NULL\r'),(39,0,'text','NULL',2,3,'Send the job to QC.',0,7,'NoAlert ','Null',1,'NULL\r'),(40,0,'text','NULL',2,3,'Check the QC comments and do corrections if required and ensure the same.',0,8,'NoAlert ','Null',1,'NULL\r'),(41,0,'text','NULL',2,5,'Overlapping pads.',0,1,'NoAlert ','Null',1,'NULL\r'),(42,0,'text','NULL',2,5,'Double pads.',0,2,'NoAlert ','Null',1,'NULL\r'),(43,0,'text','NULL',2,5,'Delete Pads on all layers for NPT Holes(Except NEG. Layer) if the Copper pad size < / = drill size.',0,3,'NoAlert ','Null',1,'NULL\r'),(44,0,'text','NULL',2,5,'Delete pads on all layers for secondary npth holes & slots which is placed in faboutline.if the copper pad size < / = drill size.',0,4,'NoAlert ','Null',1,'NULL\r'),(45,0,'text','NULL',2,5,'Run DRC for drill layer and Verify overlapping drills & min spacing from hole edge to edge - 0.35mm else raise query',0,5,'NoAlert ','Null',1,'NULL\r'),(46,0,'text','NULL',2,5,'Check for Plated to Non plated drill clerance.',0,6,'NoAlert ','Null',1,'NULL\r'),(47,0,'text','NULL',2,5,'Check for Plated to outline clerance.',0,7,'NoAlert ','Null',1,'NULL\r'),(48,0,'text','NULL',2,5,'Check for Nonplated to outline clerance.',0,8,'NoAlert ','Null',1,'NULL\r'),(49,0,'text','NULL',2,5,'Net Compare and Save.',0,9,'NoAlert ','Null',1,'NULL\r'),(50,0,'text','NULL',2,6,'For layer name convention  see SOP.',0,1,'NoAlert ','Null',1,'NULL\r'),(51,0,'text','NULL',2,6,'Follow the instructions given in the fab drawing for Edge Plating requirements.',0,2,'NoAlert ','Null',1,'NULL\r'),(52,0,'text','NULL',2,6,'Set break points for Edge plated route profile as per requirement (Refer Drawing) ',0,3,'NoAlert ','Null',1,'NULL\r'),(53,0,'text','NULL',2,6,'Take care for the special note in drawing for positional reference of the break point',0,4,'NoAlert ','Null',1,'NULL\r'),(54,0,'text','NULL',2,6,'Check the information about rout channel width used for edge route drawing .If this information is not specified in the drawing consider as per Ascent standards.',0,5,'NoAlert ','Null',1,'NULL\r'),(55,0,'text','NULL',2,6,'Copper should be added to the Edge Route channel on the outer layers with the width of the copper extending 0.4mm past the route channel edge ',0,6,'NoAlert ','Null',1,'NULL\r'),(56,0,'text','NULL',2,6,'Mask clearances should be added to route channel extending 0.15mm (rout channel width +0.3mm)past the route channel edge ',0,7,'NoAlert ','Null',1,'NULL\r'),(57,0,'text','NULL',2,6,'Router diameter should be decided as per the requirement. ',0,8,'NoAlert ','Null',1,'NULL\r'),(58,0,'text','NULL',2,6,'Save the job',0,9,'NoAlert ','Null',1,'NULL\r'),(59,0,'text','NULL',2,7,'NFP in inner layers raise query to remove',0,1,'NoAlert ','Null',1,'NULL\r'),(60,0,'text','NULL',2,7,'Change Text width in all layers L1/Ln to 0.20mm, if text width is <0.20mm. \n(Min text height 1.0mm)',0,2,'NoAlert ','Null',1,'NULL\r'),(61,0,'text','NULL',2,7,'Tear Drops: Multi Layer ‐ Only for inner layers if AR < 0.2mm Take customer approval.',0,3,'NoAlert ','Null',1,'NULL\r'),(62,0,'text','NULL',2,7,'Modify Impedance track width as per the Impedance data sheet if present.',0,4,'NoAlert ','Null',1,'NULL\r'),(63,0,'text','NULL',2,7,'Net Compare and Save.',0,5,'NoAlert ','Null',1,'NULL\r'),(64,0,'text','NULL',2,8,'For layer name convention see SOP',0,1,'NoAlert ','Null',1,'NULL\r'),(65,0,'text','NULL',2,8,'Check for connectivity of fingers ( all fingers should be connected with each other )',0,2,'NoAlert ','Null',1,'NULL\r'),(66,0,'text','NULL',2,8,'Check for the plating finger width & spacing (it should meet the minimum  line width and spacing criteria as per base copper - Ref SOP)',0,3,'NoAlert ','Null',1,'NULL\r'),(67,0,'text','NULL',2,8,'Plating connection tracks meeting at the junction to be provided with annulus pad(To ease drilling without slippage)',0,4,'NoAlert ','Null',1,'NULL\r'),(68,0,'text','NULL',2,8,'Check for the creation of Gold mask layer.',0,5,'NoAlert ','Null',1,'NULL\r'),(69,0,'text','NULL',2,8,'Check for the creation of peel able layer if required',0,6,'NoAlert ','Null',1,'NULL\r'),(70,0,'text','NULL',2,8,'Check for the incorporation of gold plating clamping thief,min.width is 6.0mm& min. length 150mm & min.gap between clamping edge to plating area edge should be 15mm',0,7,'NoAlert ','Null',1,'NULL\r'),(71,0,'text','NULL',2,8,'Gold plating connection track width should be 0.25mm. And gold plating connetion tracks of 0.50mm width to be provided all around the supply panel for uniform plating',0,8,'NoAlert ','Null',1,'NULL\r'),(72,0,'text','NULL',2,8,'Save job',0,9,'NoAlert ','Null',1,'NULL\r'),(73,0,'text','NULL',2,9,'INNER SIGNAL LAYERS:  Check PTH and NPTH to ground Cu clearance min. 0.30mm ',0,1,'NoAlert ','Null',1,'NULL\r'),(74,0,'text','NULL',2,9,'Check NPTH to pad or track clearance min. 0.30mm',0,2,'NoAlert ','Null',1,'NULL\r'),(75,0,'text','NULL',2,9,'Check Spacing & Annular ring as per SOP',0,3,'NoAlert ','Null',1,'NULL\r'),(76,0,'text','NULL',2,9,'Check Hanging Tracks',0,4,'NoAlert ','Null',1,'NULL\r'),(77,0,'text','NULL',2,9,'Check Cu. cut in min. 0.20mm',0,5,'NoAlert ','Null',1,'NULL\r'),(78,0,'text','NULL',2,9,'Check same net spacing value -Ref-Sop',0,6,'NoAlert ','Null',1,'NULL\r'),(79,0,'text','NULL',2,9,'NEGATIVE INNER LAYERS:  Check Antipad clearance ‐>=0.3mm',0,7,'NoAlert ','Null',1,'NULL\r'),(80,0,'text','NULL',2,9,'Check thermal Spoke width ‐ >=0.25mm',0,8,'NoAlert ','Null',1,'NULL\r'),(81,0,'text','NULL',2,9,'Check thermal air gap ‐>=0.25mm',0,9,'NoAlert ','Null',1,'NULL\r'),(82,0,'text','NULL',2,9,'Check Drill to thermal annular ring >=0.25mm',0,10,'NoAlert ','Null',1,'NULL\r'),(83,0,'text','NULL',2,9,' Check Outline & Cutout clearance ‐ >=0.5mm',0,11,'NoAlert ','Null',1,'NULL\r'),(84,0,'text','NULL',2,9,'Check Cu. cut in min. 0.150mm ',0,12,'NoAlert ','Null',1,'NULL\r'),(85,0,'text','NULL',2,9,'Check NPTH to ground Cu clearance min. 0.30mm',0,13,'NoAlert ','Null',1,'NULL\r'),(86,0,'text','NULL',2,9,'Check same net spacing value -Ref-Sop',0,14,'NoAlert ','Null',1,'NULL\r'),(87,0,'text','NULL',2,9,'Tear Drops: Multi Layer ‐ Only for inner layers if AR < 0.2mm Take customer approval.',0,15,'NoAlert ','Null',1,'NULL\r'),(88,0,'text','NULL',2,9,' Outline to Cu (Rout - 0.3 to 0.20mm Score : 0.5 to 0.45mm)',0,16,'NoAlert ','Null',1,'NULL\r'),(89,0,'text','NULL',2,9,'Etch Compensation as per Base copper- Refer SOP',0,17,'NoAlert ','Null',1,'NULL\r'),(90,0,'text','NULL',2,9,'Via filled part numbers etch compesantion - Refer SOP',0,18,'NoAlert ','Null',1,'NULL\r'),(91,0,'text','NULL',2,9,'Cu repair in all Layers including Neg layer  - Ref SOP',0,19,'NoAlert ','Null',1,'NULL\r'),(92,0,'text','NULL',2,9,'Net Compare',0,20,'NoAlert ','Null',1,'NULL\r'),(93,0,'text','NULL',2,11,'Ensure min. Text height of 1.0mm & text line width of 0.20mm(For stringent spec ref SOP-LP)',0,1,'NoAlert ','Null',1,'NULL\r'),(94,0,'text','NULL',2,11,'Min. clearance copper edge to silk line text / line is 0.20mm, from copper edge to silks ring is 0.25mm(On ground give additional clearence)',0,2,'NoAlert ','Null',1,'NULL\r'),(95,0,'text','NULL',2,11,'If LP is covering via holes clip the legend by via mask +0.1mm refer the drawing instruction.',0,3,'NoAlert ','Null',1,'NULL\r'),(96,0,'text','NULL',2,11,'Shrink all Legend films-with shrink value Y-0.16mm , X-0.08 mm keeping corner zero irrespective of panel size.',0,4,'NoAlert ','Null',1,'NULL\r'),(97,0,'text','NULL',2,11,' Thermal legend printing, printed after ENIG / Immersion Tin process. (Add Acid cleaning procees after BBT for ENIG parts)',0,5,'NoAlert ','Null',1,'NULL\r'),(98,0,'text','NULL',2,12,'Add Ascent logo in the specified location given in drawing / any other document ',0,1,'NoAlert ','Null',1,'NULL\r'),(99,0,'text','NULL',2,12,'Insert PB free logo for Lead Free HAL finish.',0,2,'NoAlert ','Null',1,'NULL\r'),(100,0,'text','NULL',2,12,'Insert \"RoHS\" text to indicate RoHS board if specified by customer',0,3,'NoAlert ','Null',1,'NULL\r'),(101,0,'text','NULL',2,12,'UL requirements (if customer requested):  Insert  UL logo  based on material & process approval for Ascent.',0,4,'NoAlert ','Null',1,'NULL\r'),(102,0,'text','NULL',2,12,' Insert  UL file # \"E208727\". If space is available else print on rib ',0,5,'NoAlert ','Null',1,'NULL\r'),(103,0,'text','NULL',2,12,'Insert BBT OK mark',0,6,'NoAlert ','Null',1,'NULL\r'),(104,0,'text','NULL',2,12,'Add customer logo if required - Ref Customer Spec.',0,7,'NoAlert ','Null',1,'NULL\r'),(105,0,'text','NULL',2,12,'Insert batch/date code in the location specified by customer - Ref SOP',0,8,'NoAlert ','Null',1,'NULL\r'),(106,0,'text','NULL',2,12,'Insert cavity number (per the given format if anything specified in the customer data)',0,9,'NoAlert ','Null',1,'NULL\r'),(107,0,'text','NULL',2,12,'Check Logo not on drill/rout/score/Cu area.',0,10,'NoAlert ','Null',1,'NULL\r'),(108,0,'text','NULL',2,12,'Material code e.g. FR4 to be added if requested by customer',0,10,'NoAlert ','Null',1,'NULL\r'),(109,0,'text','NULL',2,12,'Plot # 111 to be added if requeste by customer',0,10,'NoAlert ','Null',1,'NULL\r'),(110,0,'text','NULL',2,12,'Net Compare & save',0,10,'NoAlert ','Null',1,'NULL\r'),(111,0,'text','NULL',2,13,'Mask clearance : both top & bottom : 0.075mm  (min.: 0.05mm with customer concurrence)',0,1,'NoAlert ','Null',1,'NULL\r'),(112,0,'text','NULL',2,13,'Track exposure (distance to Cu) :   > Solder mask clearance (40:60 Ratio)',0,2,'NoAlert ','Null',1,'NULL\r'),(113,0,'text','NULL',2,13,'Verify mask opening for via pads.',0,3,'NoAlert ','Null',1,'NULL\r'),(114,0,'text','NULL',2,13,'Mask clearance for Npth  drills : drill +0.3mm /Any mask opening in design for holes should have opening hole dia +0.3mm.',0,4,'NoAlert ','Null',1,'NULL\r'),(115,0,'text','NULL',2,13,'a) Verify isolated pads in outer layer (Copper pads without mask opening)\n b) If all pads are covered by SM (BBT test points) add BBT process before PISM',0,5,'NoAlert ','Null',1,'NULL\r'),(116,0,'text','NULL',2,13,'Pad to pad spacing : min 0.1mm. (same net not required to shave)',0,6,'NoAlert ','Null',1,'NULL\r'),(117,0,'text','NULL',2,13,'Solderdam base width:   ≥ 0.1 mm for green mask',0,7,'NoAlert ','Null',1,'NULL\r'),(118,0,'text','NULL',2,13,'≥ 0.12 mm for red, yellow, blue & pink. For spec <0.12 ref SM SOP',0,8,'NoAlert ','Null',1,'NULL\r'),(119,0,'text','NULL',2,13,' ≥ 0.15 mm for white & black mask',0,9,'NoAlert ','Null',1,'NULL\r'),(120,0,'text','NULL',2,13,'If mask colour other than green, specify the SM ink colour in the supply panel / process panel',0,10,'NoAlert ','Null',1,'NULL\r'),(121,0,'text','NULL',2,13,'Check for edge plated or PTH slots > 10mm if present PPL should be symteric.',0,11,'NoAlert ','Null',1,'NULL\r'),(122,0,'text','NULL',2,13,'Base copper >105 micron to be added with second solder mask process.',0,12,'NoAlert ','Null',1,'NULL\r'),(123,0,'text','NULL',2,13,'Check  solder mask colour & specific ink requirement (for immersion tin finish \ndiscuss with production)',0,13,'NoAlert ','Null',1,'NULL\r'),(124,0,'text','NULL',2,13,'Mask one side opening and one side closed via is allowed only for DHS <=0.45mm - PRINT TEXT \"TENTING SIDE \" ON THE SOLDERMASK COVERED SIDE and add text \"Micro etching to be done,see the direction\" in the requirement coulmn of ENIG process ',0,14,'NoAlert ','Null',1,'NULL\r'),(125,0,'text','NULL',2,13,' If tented via overlapping/ very close to SMD raise query',0,15,'NoAlert ','Null',1,'NULL\r'),(126,0,'text','NULL',2,13,' For Immersion tin/ENIG/Hard gold, holes opened on both sides is feasible subject to DHS >= 0.4 mm',0,16,'NoAlert ','Null',1,'NULL\r'),(127,0,'text','NULL',2,13,'Soldermask plugged Via holes to have SM tenting on both sides',0,17,'NoAlert ','Null',1,'NULL\r'),(128,0,'text','NULL',2,13,'Provide etch compansation for all features based on base copper thickness. For etch compansation valus refer SOP.',0,18,'NoAlert ','Null',1,'NULL\r'),(129,0,'text','NULL',2,13,'Via filled part numbers etch compesantion - Refer SOP',0,19,'NoAlert ','Null',1,'NULL\r'),(130,0,'text','NULL',2,13,'Copper repair in all Layers including Neg layer  - Ref SOP',0,20,'NoAlert ','Null',1,'NULL\r'),(131,0,'text','NULL',2,13,'Net Compare and save',0,21,'NoAlert ','Null',1,'NULL\r'),(132,0,'text','NULL',2,16,'\nCheck  NPTH to ground Cu clearance min. 0.30mm \n\n\n',0,1,'NoAlert ','Null',1,'NULL\r'),(133,0,'text','NULL',2,16,'Check  NPTH to pad or track min. 0.20mm ',0,2,'NoAlert ','Null',1,'NULL\r'),(134,0,'text','NULL',2,16,'Check  spacing & Annular ring as per SOP ',0,3,'NoAlert ','Null',1,'NULL\r'),(135,0,'text','NULL',2,16,'Check Hanging Tracks ',0,4,'NoAlert ','Null',1,'NULL\r'),(136,0,'text','NULL',2,16,'Check Copper cut in min. 0.20mm',0,5,'NoAlert ','Null',1,'NULL\r'),(137,0,'text','NULL',2,16,'Check same net spacing value -Ref-Sop ',0,6,'NoAlert ','Null',1,'NULL\r'),(138,0,'text','NULL',2,16,'Outline to Cu (Rout - 0.3 to 0.20mm Score : 0.5 to 0.45mm)',0,7,'NoAlert ','Null',1,'NULL\r'),(139,0,'text','NULL',2,16,'Etch Compensation as per Base copper- Refer SOP',0,8,'NoAlert ','Null',1,'NULL\r'),(140,0,'text','NULL',2,16,'Via filled part numbers etch compesantion - Refer SOP',0,9,'NoAlert ','Null',1,'NULL\r'),(141,0,'text','NULL',2,16,'Cu repair in all Layers including Neg layer  - Ref SOP',0,10,'NoAlert ','Null',1,'NULL\r'),(142,0,'text','NULL',2,16,'Net Compare',0,11,'NoAlert ','Null',1,'NULL\r'),(143,0,'text','NULL',2,17,'Create supply panel drawing as per customer requirement',0,1,'NoAlert ','Null',1,'NULL\r'),(144,0,'text','NULL',2,17,'Dimension all the sides, create drill table in drill drawing',0,2,'NoAlert ','Null',1,'NULL\r'),(145,0,'text','NULL',2,17,'Ensure to provide dimension from mouting hole center to panel edge to prevent routing  tapered edge',0,3,'NoAlert ','Null',1,'NULL\r'),(146,0,'text','NULL',2,17,'Add part number, revision and tolerance details',0,4,'NoAlert ','Null',1,'NULL\r'),(147,0,'text','NULL',2,17,'Create V scoring / Jump scoring drawing if required and dimension each PCB size and Jump scoring hole to hole distance',0,5,'NoAlert ','Null',1,'NULL\r'),(148,0,'text','NULL',2,18,'Refer work order for PPL size and number of circuits / PPL ',0,1,'NoAlert ','Null',1,'NULL\r'),(149,0,'text','NULL',2,18,' Cut all outlines from outline layer & paste in silk screen layer',0,2,'NoAlert ','Null',1,'NULL\r'),(150,0,'text','NULL',2,18,' Make supply panel outline as contour.',0,3,'NoAlert ','Null',1,'NULL\r'),(151,0,'text','NULL',2,18,'For too much of copper area difference from Top to bottom layer, choose panel plating process',0,4,'NoAlert ','Null',1,'NULL\r'),(152,0,'text','NULL',2,18,'For gold plated boards - Panel size should not exceed 508 X 370mm',0,5,'NoAlert ','Null',1,'NULL\r'),(153,0,'text','NULL',2,18,'For impedance coupon -Select panel size such that impedance copuns are  accomodated-Ref SOP',0,6,'NoAlert ','Null',1,'NULL\r'),(154,0,'text','NULL',2,18,' If part is tool punched provide PCB to PCB gap of 5.0mm on length side(e.g. 250x 120mm spl size provide 5.0mm gap between 250mm length)',0,7,'NoAlert ','Null',1,'NULL\r'),(155,0,'text','NULL',2,18,'Min 10.0 mm gap from PISM clamping holes(3.3 mm) to board edge',0,8,'NoAlert ','Null',1,'NULL\r'),(156,0,'text','NULL',2,18,'Horizontal  Immersion tin & OSP finish PCB\'s SPL size min. 100 x 100mm max width 650mm',0,9,'NoAlert ','Null',1,'NULL\r'),(157,0,'text','NULL',2,18,'615 X 465 maximum panel for MLB(> this to be discussed with MLB team and take approval)',0,10,'NoAlert ','Null',1,'NULL\r'),(158,0,'text','NULL',2,18,' 620 X 540 maximum panel for D/S',0,11,'NoAlert ','Null',1,'NULL\r'),(159,0,'text','NULL',2,18,'Add 2X2mm square pad at a locations in a panel both Top & Bottom side to verify HASL Thickness during HASL Process',0,12,'NoAlert ','Null',1,'NULL\r'),(160,0,'text','NULL',2,18,' For epoxy boards min thief area of 7.0mm to be considered',0,13,'NoAlert ','Null',1,'NULL\r'),(161,0,'text','NULL',2,18,'Process panel thief area copper should be only 8.0mm. And  For HAL / LFHAL SM opening in the thief are should be only 4.0mm) (Refer SOP) ',0,14,'NoAlert ','Null',1,'NULL\r'),(162,0,'text','NULL',2,18,'Run panel plus & do process panel -  Ref SOP',0,15,'NoAlert ','Null',1,'NULL\r'),(163,0,'text','NULL',2,18,'Do not expand  the layers (keep Block aperture as it is)',0,16,'NoAlert ','Null',1,'NULL\r'),(164,0,'text','NULL',2,18,'Move all outlines from slik screen layer to outline layer',0,17,'NoAlert ','Null',1,'NULL\r'),(165,0,'text','NULL',2,18,' Check Olec hole should be 7mm away from PCB area ',0,18,'NoAlert ','Null',1,'NULL\r'),(166,0,'text','NULL',2,18,'Check maximum distance for X- ray drilling is < 700mm and minimum distance of 305mm',0,19,'NoAlert ','Null',1,'NULL\r'),(167,0,'text','NULL',2,18,'X-ray drilling coupon should appear only in inner layers for accurate drilling. (If in inner layers any layer is dummy add annulus pad of 6.0 x 5.0mm )',0,20,'NoAlert ','Null',1,'NULL\r'),(168,0,'text','NULL',2,18,' Plating area with hole wall to calculate and add in PCB information.',0,21,'NoAlert ','Null',1,'NULL\r'),(169,0,'text','NULL',2,18,'Summary stack layer alignment coupon to be added in all multilayer inner layers.To check layer alignment. ',0,22,'NoAlert ','Null',1,'NULL\r'),(170,0,'text','NULL',2,19,'Create layer name as per SOP (e.g. SSPeel, Cspeel)',0,1,'NoAlert ','Null',1,'NULL\r'),(171,0,'text','NULL',2,19,'Peelable clearance min. 0.50mm from solder mask',0,2,'NoAlert ','Null',1,'NULL\r'),(172,0,'text','NULL',2,19,'Peelable clearance min. 0.50mm from adjacent hole /slot / v score/ solder pad',0,3,'NoAlert ','Null',1,'NULL\r'),(173,0,'text','NULL',2,19,'Peelable should not cover the NPTH / PTH holes diameter > 1.50mm. If present raise EQ',0,4,'NoAlert ','Null',1,'NULL\r'),(174,0,'text','NULL',2,19,'Peelable pattern should be joined all together to ease peeling the jining link should be min. 3mm width',0,5,'NoAlert ','Null',1,'NULL\r'),(175,0,'text','NULL',2,20,'Add%part in all layers as below.Type of board (D/Sor M/S),customer name,Part number ,Date ,Panel Size,Copper area,MinLw & Spacing, Layer namings, Jobe done by :\"Name\" ',0,1,'NoAlert ','Null',1,'NULL\r'),(176,0,'text','NULL',2,20,'Underline the respective layer names in all layers',0,2,'NoAlert ','Null',1,'NULL\r'),(177,0,'text','NULL',2,20,' Add respective finish plating area / PCB in copper layer(Enig,Silver,Gold,Tin)',0,3,'NoAlert ','Null',1,'NULL\r'),(178,0,'text','NULL',2,20,' If finish is ENIG & base copper >70microns (Ref SOP - surface-finish)',0,4,'NoAlert ','Null',1,'NULL\r'),(179,0,'text','NULL',2,20,'Increase thief (copper frame) by 10.0mm in pattern layers ',0,5,'NoAlert ','Null',1,'NULL\r'),(180,0,'text','NULL',2,20,'Remove slivers <0.30mm in panel dotted hatch area',0,6,'NoAlert ','Null',1,'NULL\r'),(181,0,'text','NULL',2,20,'For full gold/Nickel/Tin/Silver plating boards :',0,7,'NoAlert ','Null',1,'NULL\r'),(182,0,'text','NULL',2,20,' provide plating connections from supply panel to process panel ',0,8,'NoAlert ','Null',1,'NULL\r'),(183,0,'text','NULL',2,20,'Delete 7.0mm mask opening frame in thief area',0,9,'NoAlert ','Null',1,'NULL\r'),(184,0,'text','NULL',2,20,'Provide mask opening of 140mm length & 8.0mm width for panel clamping provide on shorter side',0,10,'NoAlert ','Null',1,'NULL\r'),(185,0,'text','NULL',2,20,'Add dotted lines in both mask layers for panel cutting reference(plating purpose)',0,11,'NoAlert ','Null',1,'NULL\r'),(186,0,'text','NULL',2,20,'Min clearance of 15.0mm required from clamping bar to plated edge',0,12,'NoAlert ','Null',1,'NULL\r'),(187,0,'text','NULL',2,20,'Verify Netlist for plating connection / disconnection/Gap should be more between disconnection tracks to avoide short',0,13,'NoAlert ','Null',1,'NULL\r'),(188,0,'text','NULL',2,20,'Convert positive to negative layer for Inner layers  & D/s NPTH board outer layers ',0,14,'NoAlert ','Null',1,'NULL\r'),(189,0,'text','NULL',2,20,'Creation of Rout layer:\na) Add Rout layer DPF\nb) Do Step & repeat of Rout layer, if panel is flip flop/uneven gap/irregular orientation between supply panel',0,15,'NoAlert ','Null',1,'NULL\r'),(190,0,'text','NULL',2,20,'Prepare \"prepreg\" rout Layer -Ref SOP(MLB)',0,16,'NoAlert ','Null',1,'NULL\r'),(191,0,'text','NULL',2,20,'Do image compare with single up & spl level both verification must be ensure after PPL done ',0,17,'NoAlert ','Null',1,'NULL\r'),(192,0,'text','NULL',2,20,'Create Jump score drawing for process / supply panel if panel is jump scored',0,18,'NoAlert ','Null',1,'NULL\r'),(193,0,'text','NULL',2,20,'Prepare \"Product dairy\"',0,19,'NoAlert ','Null',1,'NULL\r'),(194,0,'text','NULL',2,20,' Prepare\"PCB Production information form\"',0,20,'NoAlert ','Null',1,'NULL\r'),(195,0,'text','NULL',2,20,' Prepare \"Process flow /Quality plan\"(1) To add AOI process refer guidelines. 2) Jobs with DHS>=0.35mm diameter do not need ultrasonic cleaning process)',0,21,'NoAlert ','Null',1,'NULL\r'),(196,0,'text','NULL',2,20,'Prepare \"Min line width & Min. spacing\" and Gold area document(for gold plating)',0,22,'NoAlert ','Null',1,'NULL\r'),(197,0,'text','NULL',2,20,' prepare controlled impedance details drawing & Controlled impedance linewidth and spacing drawing',0,23,'NoAlert ','Null',1,'NULL\r'),(198,0,'text','NULL',2,20,'When master is loaded check the line width <0.0254mm contourize the same and save',0,24,'NoAlert ','Null',1,'NULL\r'),(199,0,'text','NULL',2,20,'Save the job',0,25,'NoAlert ','Null',1,'NULL\r'),(200,0,'text','NULL',1,21,'Down loading of the data and Print all necessary documents',0,1,'NoAlert ','Null',1,'NULL\r'),(201,0,'text','NULL',1,21,'Input the data in to system, Check for Gerber‐274X/Gerber‐274D and if Gerber‐274X do input in to ucam',0,2,'NoAlert ','Null',1,'NULL\r'),(202,0,'text','NULL',1,21,'If Gerber‐274D :                                 \n a) Request customer to get Gerber - 274x gerber           \n b) If 274x not presents, do aperture conversion and Create wheel and input to the ucam \n c) Take customer approval for 274D gerber \n',0,3,'NoAlert ','Null',1,'NULL\r'),(203,0,'text','NULL',1,21,'Create wheel for drill file with respect to format.',0,4,'NoAlert ','Null',1,'NULL\r'),(204,0,'text','NULL',1,21,'Review  customer documents / Specifications / E-mail / Drawings',0,5,'NoAlert ','Null',1,'NULL\r'),(205,0,'text','NULL',1,21,'Highlight required instructions',0,6,'NoAlert ','Null',1,'NULL\r'),(206,0,'text','NULL',1,21,'Ensure part number & revision in all  inputs, it should be same   ',0,7,'NoAlert ','Null',1,'NULL\r'),(207,0,'text','NULL',1,21,'Cross check  customer data specifications with\na) Acceptance criteria report - Ref  SOP \nb) General tolerances - Ref  SOP \n',0,8,'NoAlert ','Null',1,'NULL\r'),(208,0,'text','NULL',1,21,'a) Check & modify layer by changing the layer name (Ref  SOP)\nb) Align all layers □\nc) give alias name and save the job in \"master\" folder \n',0,9,'NoAlert ','Null',1,'NULL\r'),(209,0,'text','NULL',1,21,'a) Prepare layer stack-up as per customer specification (M/L boards) □\nb) Check for material availability in store stocks according to layer stack-up / drawing material spec. (Base Cu Thickness, Tg, Core thickness etc) □\n',0,10,'NoAlert ','Null',1,'NULL\r'),(210,0,'text','NULL',1,21,'Save job in \"work\" folder',0,11,'NoAlert ','Null',1,'NULL\r'),(211,0,'text','NULL',1,21,'Verify all dimensions & notes in gerber with reference to customer drawing',0,12,'NoAlert ','Null',1,'NULL\r'),(212,0,'text','NULL',1,21,'a) Create outline layer \nb) Create rout layer \nc) Create Vcut layer if scoring is present as per drawing with  apperture value ',0,13,'NoAlert ','Null',1,'NULL\r'),(213,0,'text','NULL',1,21,'Check for any required information available outside of outline & take a print out if information presents',0,14,'NoAlert ','Null',1,'NULL\r'),(214,0,'text','NULL',1,21,'Deletion of features outside the outline ',0,15,'NoAlert ','Null',1,'NULL\r'),(215,0,'text','NULL',1,21,'Create net list and Reference Layer (Ensure any connection is shorting outside the contour like Gold Connection)',0,16,'NoAlert ','Null',1,'NULL\r'),(216,0,'text','NULL',1,21,'Flash making in outer layers & mask layers',0,17,'NoAlert ','Null',1,'NULL\r'),(217,0,'text','NULL',1,21,'Countourize in required layers (Contours+reverse aperture)',0,18,'NoAlert ','Null',1,'NULL\r'),(218,0,'text','NULL',1,21,'Verify net list. If no error, Overwrite net list. If any Error, Correct them, Verify and Overwrite',0,19,'NoAlert ','Null',1,'NULL\r'),(219,0,'text','NULL',1,21,'Verify presense of special process like  Peelable layer, Carbon layer , Silver layer ,Impedance coupon requirement and Edge plating. If present created the layers on respected sides. Ref SOP',0,20,'NoAlert ','Null',1,'NULL\r'),(220,0,'text','NULL',1,21,'a) Assign aperture name in drill layer like \"PTH\" \"NPTH\" \"USE SAME DIA\" etc. \\n b) Assign attibutes for all drill apertures ',0,21,'NoAlert ','Null',1,'NULL\r'),(221,0,'text','NULL',1,21,'Separate Npth drills & Delete the Npth pads in Cu layers',0,22,'NoAlert ','Null',1,'NULL\r'),(222,0,'text','NULL',1,21,'Drill: Verify drill size & quantity with respect to Documents/Drawings/Gerber',0,23,'NoAlert ','Null',1,'NULL\r'),(223,0,'text','NULL',1,21,'Min finished drill size > 0.20mm ',0,24,'NoAlert ','Null',1,'NULL\r'),(224,0,'text','NULL',1,21,'Verify slots/ breaking holes',0,25,'NoAlert ','Null',1,'NULL\r'),(225,0,'text','NULL',1,21,'Add slots / drills  if any as per drawing or other spec',0,26,'NoAlert ','Null',1,'NULL\r'),(226,0,'text','NULL',1,21,'Copy >4.20mm NPTH drills to rout layer ',0,27,'NoAlert ','Null',1,'NULL\r'),(227,0,'text','NULL',1,21,' Check for pressfit hole requirement, if yes, calculate DHS run pressfit excel sheet to know DHS',0,28,'NoAlert ','Null',1,'NULL\r'),(228,0,'text','NULL',1,21,' Create Pth slots refer drawing and increase the slot length based on customer requirement (detail-A slots in APDS drawings)  - Ref SOP',0,29,'NoAlert ','Null',1,'NULL\r'),(229,0,'text','NULL',1,21,' Slots- PTH/NPTH slot check width to length ratio if < 1:2 run  excel sheet to know the slot edge holes diameter and distance and implement',0,30,'NoAlert ','Null',1,'NULL\r'),(230,0,'text','NULL',1,21,'When added corner holes refer to SOP',0,31,'NoAlert ','Null',1,'NULL\r'),(231,0,'text','NULL',1,21,'Round off all drills sizes and merge if they are same sizes',0,32,'NoAlert ','Null',1,'NULL\r'),(232,0,'text','NULL',1,21,'Make separate tool for ground via holes if Dia <0.4(Don\'t do this if via plugging / filling requirement is present in the spec, Also ensure there are no different size via\'s)',0,33,'NoAlert ','Null',1,'NULL\r'),(233,0,'text','NULL',1,21,'When via drilled with same dia ensure tolerance ± 0.15 mm ',0,34,'NoAlert ','Null',1,'NULL\r'),(234,0,'text','NULL',1,21,' SM plugging via holes should have DHS<= 0.45mm',0,35,'NoAlert ','Null',1,'NULL\r'),(235,0,'text','NULL',1,21,'Raise query to customer if tolerance value < standard tolerance',0,36,'NoAlert ','Null',1,'NULL\r'),(236,0,'text','NULL',1,21,' Remove NPTH copper pads in all layers (Except NEG. Layer) if pads are <= drill size',0,37,'NoAlert ','Null',1,'NULL\r'),(237,0,'text','NULL',1,21,' If copper pads >NPTH drill, drill those NPTH drills in 2 nd stage/rout stage - Ref SOP',0,38,'NoAlert ','Null',1,'NULL\r'),(238,0,'text','NULL',1,21,'NPTH slot without copper clearance raise query provide 0.1mm all around clearance',0,39,'NoAlert ','Null',1,'NULL\r'),(239,0,'text','NULL',1,21,'Check Plated drills & slots without copper pads',0,40,'NoAlert ','Null',1,'NULL\r'),(240,0,'text','NULL',1,21,' If pth drills & slots without copper pads, raise query (Landless pth  > 3mm drills  not     possible)',0,41,'NoAlert ','Null',1,'NULL\r'),(241,0,'text','NULL',1,21,'Please check component mounting holes & slots or pair of holes & slots should be done in same process (Either both in drilling or both routing).',0,42,'NoAlert ','Null',1,'NULL\r'),(242,0,'text','NULL',1,21,' Assign aperture name in drill layer like \"PTH\" \"NPTH\" \"USE SAME DIA\" etc',0,43,'NoAlert ','Null',1,'NULL\r'),(243,0,'text','NULL',1,21,'Assign attibutes for all drill apertures',0,44,'NoAlert ','Null',1,'NULL\r'),(244,0,'text','NULL',1,21,'Register drill layer upto 30 to 50 microns with respect to Cu layers',0,45,'NoAlert ','Null',1,'NULL\r'),(245,0,'text','NULL',1,21,'Verify net list',0,46,'NoAlert ','Null',1,'NULL\r'),(246,0,'text','NULL',2,26,'Upon loading the gerber layers in CAM, check for the layer definition (e.g. Top layer / bottom layer /GBL / GTL) and then check the text redability, for bottom layers text should be non redable and for top layer text should be readable else raise EQ.',0,1,'NoAlert ','Null',1,'NULL\r'),(247,0,'text','NULL',2,26,'\nCheck  NPTH to ground Cu clearance min. 0.30mm \n\n\n',0,2,'NoAlert ','Null',1,'NULL\r'),(248,0,'text','NULL',2,26,'Check  NPTH to pad or track min. 0.30mm ',0,3,'NoAlert ','Null',1,'NULL\r'),(249,0,'text','NULL',2,26,'Check  spacing & Annular ring as per SOP ',0,4,'NoAlert ','Null',1,'NULL\r'),(250,0,'text','NULL',2,26,'Check Hanging Tracks ',0,5,'NoAlert ','Null',1,'NULL\r'),(251,0,'text','NULL',2,26,'Check Copper cut in min. 0.20mm',0,6,'NoAlert ','Null',1,'NULL\r'),(252,0,'text','NULL',2,26,'Check same net spacing value -Ref-Sop ',0,7,'NoAlert ','Null',1,'NULL\r'),(253,0,'text','NULL',2,26,'Outline to Cu (Rout - 0.3 to 0.20mm Score : 0.5 to 0.45mm)',0,8,'NoAlert ','Null',1,'NULL\r'),(254,0,'text','NULL',2,26,'Etch Compensation as per Base copper- Refer SOP',0,9,'NoAlert ','Null',1,'NULL\r'),(255,0,'text','NULL',2,26,'Cu repair  - Ref SOP',0,10,'NoAlert ','Null',1,'NULL\r'),(256,0,'text','NULL',2,26,'Net Compare',0,11,'NoAlert ','Null',1,'NULL\r'),(257,0,'text','NULL',2,27,'Create layer on respected sides (e.g. Csplug / Ssplug)',0,1,'NoAlert ','Null',1,'NULL\r'),(258,0,'text','NULL',2,27,'SM plugging layer pad dia should be as per below spcification:\n i) DHS +0.1 -If negative film \n ii) DHS +0.6 - If positive film',0,2,'NoAlert ','Null',1,'NULL\r'),(259,0,'text','NULL',2,27,'SM plugging not feasible for the pads which has solder mask opening on both sides. If present raise EQ.',0,3,'NoAlert ','Null',1,'NULL\r'),(260,0,'text','NULL',2,27,'For pads having solder mask opening on one side and solder mask coverage on opposite side - In Negative film remove pad where solder mask opening is present',0,4,'NoAlert ','Null',1,'NULL\r'),(261,0,'text','NULL',2,27,'SM plugging DHS should be between 0.30mm to 0.45mm (DHS <0.30mm raise EQ for SM tenting. DHS>0.45mm raise EQ that not feasible)',0,5,'NoAlert ','Null',1,'NULL\r'),(262,0,'text','NULL',2,27,'Solder mask plugging dimple Max 0.30 is feasible',0,6,'NoAlert ','Null',1,'NULL\r'),(263,0,'text','NULL',2,27,'Fixer routing - change via dia to 2.0mm and merge in routing wherever it is too close)',0,7,'NoAlert ','Null',1,'NULL\r'),(264,0,'text','NULL',2,27,'Net compare and save',0,8,'NoAlert ','Null',1,'NULL\r'),(265,0,'text','NULL',2,28,'Check wheather panel is feasible for V score / Jump score - Ref SOP',0,1,'NoAlert ','Null',1,'NULL\r'),(266,0,'text','NULL',2,28,'Check \'v\' score depth and web tolerances should be min. +/-0.10mm',0,2,'NoAlert ','Null',1,'NULL\r'),(267,0,'text','NULL',2,28,'Check \'v\' scored board edge tolerance should be as per Ascent general tolerances',0,3,'NoAlert ','Null',1,'NULL\r'),(268,0,'text','NULL',2,28,'Maintain min. 0.50mm spacing from \'v\' score line to adjacent copper',0,4,'NoAlert ','Null',1,'NULL\r'),(269,0,'text','NULL',2,28,'Check Score cutter angle in fab drawing (availbale in 30 deg & 60 deg.)',0,5,'NoAlert ','Null',1,'NULL\r'),(270,0,'text','NULL',2,28,'Create jump / \'V\' score drawing',0,6,'NoAlert ','Null',1,'NULL\r'),(271,0,'text','NULL',2,28,'when vscore is passing through the rout slots, slot to vscoring  maintain 0.1mm min. clearance by increasing the slot width. Raise quary to customer in this regard during data editing.',0,7,'NoAlert ','Null',1,'NULL\r'),(272,0,'text','NULL',2,28,'V SCORING TEST POINTS NOT REQUIRED FOR PART NUMBERS OF PRICOL (COIMBATORE PLANT-1) AND SGS TECHNICS\na) AS PER  INTERNAL IOM FROM Q.A - THIS IS APPLICABLE ONLY FOR DOUBLE AND MULTI LAYER PARTS\nb) PRICOL COIMBATORE IS PRINTED AS PRICOL PLANT - 1 IN THE WORK ORDER',0,8,'NoAlert ','Null',1,'NULL\r'),(273,0,'text','NULL',2,28,'APPLIES ONLY FOR \'V\' SCORING :\nMax number of cutters in direction (X & Y) should be 8.',0,9,'NoAlert ','Null',1,'NULL\r'),(274,0,'text','NULL',2,28,' \'V\' score supply panel should be min. 100 x 100mm',0,10,'NoAlert ','Null',1,'NULL\r'),(275,0,'text','NULL',2,28,'Min. Spacing between two cutters should be 2.40mm or >3.50mm',0,11,'NoAlert ','Null',1,'NULL\r'),(276,0,'text','NULL',2,28,'Min single PCB size in a scored panel should be >15.50mm',0,12,'NoAlert ','Null',1,'NULL\r'),(277,0,'text','NULL',2,28,'APPLIES ONLY FOR \'JUMP\' SCORING :',0,13,'NoAlert ','Null',1,'NULL\r'),(278,0,'text','NULL',2,28,'Add 2.0mm holes 3 numbers in a panel in \'L\' shape should be min. 12.50mm away from the score line & should be NPTH holes with copper clearance around',0,14,'NoAlert ','Null',1,'NULL\r'),(279,0,'text','NULL',2,28,'Location hole pitch should be > 120.0mm',0,15,'NoAlert ','Null',1,'NULL\r'),(280,0,'text','NULL',2,28,'For sliver clearance details refer SOP.',0,16,'NoAlert ','Null',1,'NULL\r'),(281,0,'text','NULL',2,28,'Net compare and save',0,17,'NoAlert ','Null',1,'NULL\r'),(282,0,'text','NULL',2,31,'Create required layer  (e.g. Viafilling)',0,1,'NoAlert ','Null',1,'NULL\r'),(283,0,'text','NULL',2,31,'Via filling layer pad dia should be as per below spcification:\n i) Aluminum sheet drilling DHS +0.3 \n ii) Fixer routing - change via dia to 2.0mm and merge in routing wherever it is too close)',0,2,'NoAlert ','Null',1,'NULL\r'),(284,0,'text','NULL',2,31,'SM filling DHS should be between 0.30mm to 0.95mm (else raise EQ)',0,2,'NoAlert ','Null',1,'NULL\r'),(285,0,'text','NULL',2,31,'Net compare and save',0,2,'NoAlert ','Null',1,'NULL\r'),(286,0,'text','NULL',4,32,'Read Feedback sheet the changes done and ensure the same in the job.',0,1,'NoAlert ','Null',1,'NULL\r'),(287,0,'text','NULL',4,32,'Do Image compare',0,2,'NoAlert ','Null',1,'NULL\r'),(288,0,'text','NULL',4,32,'Check the origin set in one up/supply panel job.',0,3,'NoAlert ','Null',1,'NULL\r'),(289,0,'text','NULL',4,32,'Check the silk layers for clipping.',0,4,'NoAlert ','Null',1,'NULL\r'),(290,0,'text','NULL',4,32,'Check if copper is falling on scoring path.',0,5,'NoAlert ','Null',1,'NULL\r'),(291,0,'text','NULL',4,32,'Check the dimensions of fiducials and tooling holes.',0,6,'NoAlert ','Null',1,'NULL\r'),(292,0,'text','NULL',4,32,'check dot pattern incorporated on handling edges.',0,7,'NoAlert ','Null',1,'NULL\r'),(293,0,'text','NULL',4,32,'Check for Correct Naming of all layers.',0,8,'NoAlert ','Null',1,'NULL\r'),(294,0,'text','NULL',4,32,'Check for the correct Tool order , size , attribute and qty in the drill layer',0,9,'NoAlert ','Null',1,'NULL\r'),(295,0,'text','NULL',4,32,'Ensure logo is placed on correct position & layer.',0,10,'NoAlert ','Null',1,'NULL\r'),(296,0,'text','NULL',4,32,'Ensure correct orientation of single circuits as per Drawing.',0,11,'NoAlert ','Null',1,'NULL\r'),(297,0,'text','NULL',2,37,'Create layer name as per SOP (e.g. SScarbon, Cscarbon)',0,1,'NoAlert ','Null',1,'NULL\r'),(298,0,'text','NULL',2,37,'Check that the minimum clearance of 0.25mm is provided between carbon and copper pad in each side ',0,2,'NoAlert ','Null',1,'NULL\r'),(299,0,'text','NULL',2,37,'Check that minimum gap of 0.5mm is maintained  between two carbon',0,3,'NoAlert ','Null',1,'NULL\r'),(300,0,'text','NULL',2,37,'carbon clearance min. 0.50mm from adjacent carbon hole /slot / v score/ solder pad',0,4,'NoAlert ','Null',1,'NULL\r'),(301,0,'text','NULL',2,37,'Check that undercoat ( min. clearance 1.0mm ) is provided wherever the carbon tracks are passing on copper tracks to prevent shorts.',0,5,'NoAlert ','Null',1,'NULL\r'),(302,0,'text','NULL',2,37,'Check for incorporation of carbon std. Test pad for all carbon printing PCB\'s ( if applicable )',0,6,'NoAlert ','Null',1,'NULL\r'),(303,0,'text','NULL',2,37,'Carbon finger type direction should be the alinged to carbon printig direction to prevent spread - to be added in PPL check point',0,7,'NoAlert ','Null',1,'NULL\r'),(304,0,'text','NULL',2,24,' >4.20mm npth drills should be given in rout layer only . ',0,1,'NoAlert ','Null',1,'NULL\r'),(305,0,'text','NULL',2,24,'Rout direction:  Inner routing clockwise and Outer routing anti clockwise. Refer routing guidelines',0,2,'NoAlert ','Null',1,'NULL\r'),(306,0,'text','NULL',2,24,'Rout Predrill:  \na) Predrill only for inner rout\nb) Predrills dia : Router bit size ‐ 0.05mm',0,3,'NoAlert ','Null',1,'NULL\r'),(307,0,'text','NULL',2,24,'If the inner cutout is in Round shape, drill need to be added irrespective of size',0,4,'NoAlert ','Null',1,'NULL\r'),(308,0,'text','NULL',2,24,'Copy locating holes from drill layer to rout layer',0,5,'NoAlert ','Null',1,'NULL\r'),(309,0,'text','NULL',2,24,'Compare Rout layer with outline to check for correctness',0,6,'NoAlert ','Null',1,'NULL\r'),(310,0,'text','NULL',2,24,'Provide rout compensation',0,7,'NoAlert ','Null',1,'NULL\r'),(311,0,'text','NULL',2,24,'Ensure route program such that spindle up - down movement is minimum.',0,8,'NoAlert ','Null',1,'NULL\r'),(312,0,'text','NULL',2,24,'For WOC programs compensate the program & verify the correctness & also ensure correctness of route program by reloading it into CAM.',0,9,'NoAlert ','Null',1,'NULL\r'),(313,0,'text','NULL',2,42,'Plotting:   All screen printed layers readable',0,1,'NoAlert ','Null',1,'NULL\r'),(314,0,'text','NULL',2,42,' All photo printing non readable',0,2,'NoAlert ','Null',1,'NULL\r'),(315,0,'text','NULL',2,42,'Prepare master film and convert as negative layer  plotting',0,3,'NoAlert ','Null',1,'NULL\r'),(316,0,'text','NULL',2,42,'Prepare drill master as positive  plotting',0,4,'NoAlert ','Null',1,'NULL\r'),(317,0,'text','NULL',2,42,'Refer Sop for plotting with DPI specification',0,5,'NoAlert ','Null',1,'NULL\r'),(318,0,'text','NULL',2,43,'Output/SOP:  ',0,1,'NoAlert ','Null',1,'NULL\r'),(319,0,'text','NULL',2,43,' Run \"drill optimization \" ,Take Drill output and copy to Respective dept. ',0,2,'NoAlert ','Null',1,'NULL\r'),(320,0,'text','NULL',2,43,' Create Pth rout program( if presents),copy to respective dept & pth rout process should be before drilling',0,3,'NoAlert ','Null',1,'NULL\r'),(321,0,'text','NULL',2,43,'Take Rout output and copy to Respective dept.',0,4,'NoAlert ','Null',1,'NULL\r'),(322,0,'text','NULL',2,43,'Take prepreg rout (for M/L) output and copy to Respective dept.',0,5,'NoAlert ','Null',1,'NULL\r'),(323,0,'text','NULL',2,43,'Prepare input for BBT and copy the input  to BBT dept.',0,6,'NoAlert ','Null',1,'NULL\r'),(324,0,'text','NULL',2,43,'Clear \"SAP\" & provide drawings /documents /films to respective dept.',0,7,'NoAlert ','Null',1,'NULL\r'),(325,0,'text','NULL',2,43,'Take production action for bulk production / For samples prepare bunch.',0,8,'NoAlert ','Null',1,'NULL\r'),(326,0,'text','NULL',2,43,'AOI program as per guidelines ',0,9,'NoAlert ','Null',1,'NULL\r'),(327,0,'text','NULL',2,43,'AFI program',0,10,'NoAlert ','Null',1,'NULL\r'),(328,0,'text','NULL',2,43,'cycle time (drilling & routing) ',0,11,'NoAlert ','Null',1,'NULL\r');
/*!40000 ALTER TABLE `checklist-11022026` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chkhd`
--

DROP TABLE IF EXISTS `chkhd`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chkhd` (
  `idchecklist` int unsigned NOT NULL AUTO_INCREMENT,
  `chkref` int DEFAULT NULL,
  `chktype` varchar(45) DEFAULT 'text',
  `chktypeval` varchar(45) DEFAULT NULL,
  `process` int unsigned DEFAULT NULL,
  `subproc` int unsigned DEFAULT NULL,
  `checkpoint` text,
  `script` int unsigned DEFAULT NULL,
  `chkorder` int unsigned DEFAULT NULL,
  `alert` text,
  `help` varchar(45) DEFAULT NULL,
  `status` tinyint(1) NOT NULL DEFAULT '0',
  `alertimg` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idchecklist`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chkhd`
--

LOCK TABLES `chkhd` WRITE;
/*!40000 ALTER TABLE `chkhd` DISABLE KEYS */;
/*!40000 ALTER TABLE `chkhd` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `core`
--

DROP TABLE IF EXISTS `core`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `core` (
  `idcore` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcore`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `core`
--

LOCK TABLES `core` WRITE;
/*!40000 ALTER TABLE `core` DISABLE KEYS */;
/*!40000 ALTER TABLE `core` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `coupon_type`
--

DROP TABLE IF EXISTS `coupon_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `coupon_type` (
  `idcoupon_type` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcoupon_type`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `coupon_type`
--

LOCK TABLES `coupon_type` WRITE;
/*!40000 ALTER TABLE `coupon_type` DISABLE KEYS */;
INSERT INTO `coupon_type` VALUES (1,'MIL'),(2,'IPC');
/*!40000 ALTER TABLE `coupon_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cu_inhole`
--

DROP TABLE IF EXISTS `cu_inhole`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cu_inhole` (
  `idcu_inhole` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idcu_inhole`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cu_inhole`
--

LOCK TABLES `cu_inhole` WRITE;
/*!40000 ALTER TABLE `cu_inhole` DISABLE KEYS */;
INSERT INTO `cu_inhole` VALUES (1,'0'),(2,'0'),(3,'0');
/*!40000 ALTER TABLE `cu_inhole` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `datecode`
--

DROP TABLE IF EXISTS `datecode`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `datecode` (
  `iddatecode` int NOT NULL,
  `value` varchar(45) NOT NULL,
  PRIMARY KEY (`iddatecode`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `datecode`
--

LOCK TABLES `datecode` WRITE;
/*!40000 ALTER TABLE `datecode` DISABLE KEYS */;
/*!40000 ALTER TABLE `datecode` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `datecode_format`
--

DROP TABLE IF EXISTS `datecode_format`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `datecode_format` (
  `iddatecode_format` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`iddatecode_format`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `datecode_format`
--

LOCK TABLES `datecode_format` WRITE;
/*!40000 ALTER TABLE `datecode_format` DISABLE KEYS */;
/*!40000 ALTER TABLE `datecode_format` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `drcmatrix`
--

DROP TABLE IF EXISTS `drcmatrix`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `drcmatrix` (
  `iddrcmatrix` int NOT NULL,
  `layer` varchar(45) DEFAULT NULL,
  `cu` double DEFAULT NULL,
  `trackWidthStd` double DEFAULT NULL,
  `trackWidthMin` double DEFAULT NULL,
  `textWidthStd` double DEFAULT NULL,
  `textWidthMin` double DEFAULT NULL,
  `sNetStd` double DEFAULT NULL,
  `sNetMin` double DEFAULT NULL,
  `SpaceStd` double DEFAULT NULL,
  `SpaceMin` double DEFAULT NULL,
  `ringClass2Std` double DEFAULT NULL,
  `ringClass2Min` double DEFAULT NULL,
  `ringClass3Std` double DEFAULT NULL,
  `ringClass3Min` double DEFAULT NULL,
  `cuDrillStd` double DEFAULT NULL,
  `cuDrillMin` double DEFAULT NULL,
  `isoStd` double DEFAULT NULL,
  `isoMin` double DEFAULT NULL,
  `nptCuStd` double DEFAULT NULL,
  `nptCuMin` double DEFAULT NULL,
  `routCuStd` double DEFAULT NULL,
  `routCuMin` double DEFAULT NULL,
  `scrCu20` double DEFAULT NULL,
  `scrCu30` double DEFAULT NULL,
  `scrCu60` double DEFAULT NULL,
  `ctopMin` double DEFAULT NULL,
  `cbotMin` double DEFAULT NULL,
  `ctopStd` double DEFAULT NULL,
  `cbotStd` double DEFAULT NULL,
  `mDamStd` double DEFAULT NULL,
  `mDamMin` double DEFAULT NULL,
  `mClrStd` double DEFAULT NULL,
  `mClrMin` double DEFAULT NULL,
  `mexpStd` double DEFAULT NULL,
  `mexpMin` double DEFAULT NULL,
  `nptmaskStd` double DEFAULT NULL,
  `nptmaskMin` double DEFAULT NULL,
  `doubledrill` double DEFAULT NULL,
  `overlaps` double DEFAULT NULL,
  `drltodrl` double DEFAULT NULL,
  `drltooutline` double DEFAULT NULL,
  `mindrl` double DEFAULT NULL,
  `drlcenter` double DEFAULT NULL,
  PRIMARY KEY (`iddrcmatrix`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `drcmatrix`
--

LOCK TABLES `drcmatrix` WRITE;
/*!40000 ALTER TABLE `drcmatrix` DISABLE KEYS */;
INSERT INTO `drcmatrix` VALUES (1,'outer',9,0.0025,0.002,0.002,0.0025,0.0025,0.002,0.0025,0.002,0.012,0.012,0.012,0.012,0.008,0.005,0,0,0.00625,0.00625,0.007,0.007,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(2,'inner',9,0.0025,0.002,0.002,0.0025,0.0025,0.002,0.0025,0.002,0.012,0.012,0.012,0.012,0.006,0.005,0.008,0.006,0.008,0.006,0.01,0.015,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(3,'mask',9,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0.003,0.003,0.003,0.002,0.002,0.002,0.01,0.01,0,0,0,0,0,0),(4,'outer',18,0.005,0.005,0.005,0.005,0.005,0.005,0.005,0.005,0.012,0.012,0.012,0.012,0.008,0.005,0,0,0.0065,0.0065,0.007,0.007,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(5,'inner',18,0.005,0.005,0.005,0.005,0.005,0.005,0.005,0.005,0.012,0.012,0.012,0.012,0.006,0.005,0.008,0.006,0.008,0.006,0.01,0.01,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(6,'mask',18,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0.003,0.003,0.003,0.002,0.002,0.002,0.005,0.005,0,0,0,0,0,0),(7,'drill',0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0.01,0.015,0.006,0),(8,'outer',35,0.006,0.006,0.006,0.006,0.006,0.006,0.006,0.006,0.012,0.012,0.012,0.012,0.008,0.005,0,0,0.007,0.007,0.007,0.007,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(9,'inner',35,0.006,0.006,0.006,0.006,0.006,0.006,0.006,0.006,0.012,0.012,0.012,0.012,0.006,0.005,0.008,0.006,0.008,0.006,0.01,0.01,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(10,'mask',35,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0.003,0.003,0.003,0.002,0.002,0.002,0.005,0.005,0,0,0,0,0,0),(11,'outer',70,0.008,0.008,0.008,0.008,0.008,0.008,0.008,0.008,0.012,0.012,0.012,0.012,0.008,0.005,0,0,0.008,0.008,0.007,0.007,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(12,'inner',70,0.008,0.008,0.008,0.008,0.008,0.008,0.008,0.008,0.012,0.012,0.012,0.012,0.006,0.005,0.008,0.006,0.008,0.006,0.01,0.01,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(13,'mask',70,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0.005,0.005,0.003,0.002,0.003,0.003,0.005,0.005,0,0,0,0,0,0),(14,'outer',105,0.012,0.01,0.01,0.01,0.012,0.01,0.012,0.01,0.012,0.012,0.012,0.012,0.008,0.005,0,0,0.009,0.009,0.007,0.007,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(15,'inner',105,0.012,0.01,0.01,0.01,0.01,0.01,0.012,0.01,0.012,0.012,0.012,0.012,0.006,0.005,0.008,0.006,0.008,0.006,0.01,0.01,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(16,'mask',105,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0.007,0.007,0.003,0.002,0.003,0.003,0.005,0.005,0,0,0,0,0,0),(17,'outer',140,0.015,0.012,0.012,0.015,0.015,0.012,0.015,0.012,0.012,0.012,0.012,0.012,0.008,0.005,0,0,0.01,0.01,0.007,0.007,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(18,'inner',140,0.015,0.012,0.012,0.015,0.015,0.012,0.015,0.012,0.012,0.012,0.012,0.012,0.006,0.005,0.008,0.006,0.008,0.006,0.01,0.01,0.01,0.015,0.03,0.01,0.01,0.01,0.01,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(19,'mask',140,0,0,0,0,0,0,0,0,0,0,NULL,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0.007,0.007,0.003,0.002,0.003,0.003,0.005,0.005,0,0,0,0,0,0);
/*!40000 ALTER TABLE `drcmatrix` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `drcvalues`
--

DROP TABLE IF EXISTS `drcvalues`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `drcvalues` (
  `cu` int DEFAULT NULL,
  `layer` varchar(45) DEFAULT NULL,
  `mintrack` double DEFAULT NULL,
  `minspace` double DEFAULT NULL,
  `minring` double DEFAULT NULL,
  `miniso` double DEFAULT NULL,
  `nptcu` double DEFAULT NULL,
  `routcu` double DEFAULT NULL,
  `scrcu` double DEFAULT NULL,
  `id` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=805 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `drcvalues`
--

LOCK TABLES `drcvalues` WRITE;
/*!40000 ALTER TABLE `drcvalues` DISABLE KEYS */;
INSERT INTO `drcvalues` VALUES (18,'outer',0.005,0.005,0.005,0.012,0.02,0.02,0.02,1),(18,'inner',0.005,0.005,0.005,0.012,0.02,0.02,0.02,2),(35,'outer',0.005,0.005,0.005,0.012,0.02,0.02,0.02,800),(35,'inner',0.005,0.005,0.005,0.012,0.02,0.02,0.02,801),(70,'outer',0.005,0.005,0.005,0.012,0.02,0.02,0.02,802),(70,'inner',0.005,0.005,0.005,0.012,0.02,0.02,0.02,804);
/*!40000 ALTER TABLE `drcvalues` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ecdata`
--

DROP TABLE IF EXISTS `ecdata`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ecdata` (
  `basecu` int unsigned NOT NULL DEFAULT '0',
  `inner` varchar(45) NOT NULL,
  `outer` varchar(45) NOT NULL,
  PRIMARY KEY (`basecu`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ecdata`
--

LOCK TABLES `ecdata` WRITE;
/*!40000 ALTER TABLE `ecdata` DISABLE KEYS */;
INSERT INTO `ecdata` VALUES (18,'0','0'),(35,'0','0'),(50,'0','0'),(70,'0','0'),(105,'0','0');
/*!40000 ALTER TABLE `ecdata` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ecrule`
--

DROP TABLE IF EXISTS `ecrule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ecrule` (
  `layclass` varchar(45) NOT NULL,
  `smd` tinyint(1) NOT NULL,
  `tracks` tinyint(1) NOT NULL,
  `countour` tinyint(1) NOT NULL,
  `padwdrl` tinyint(1) NOT NULL,
  PRIMARY KEY (`layclass`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ecrule`
--

LOCK TABLES `ecrule` WRITE;
/*!40000 ALTER TABLE `ecrule` DISABLE KEYS */;
INSERT INTO `ecrule` VALUES ('inner',1,1,0,1),('outer',1,1,0,1);
/*!40000 ALTER TABLE `ecrule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `edit_zip`
--

DROP TABLE IF EXISTS `edit_zip`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `edit_zip` (
  `idedit_zip` int unsigned NOT NULL AUTO_INCREMENT,
  `description` varchar(45) NOT NULL DEFAULT '',
  `value` text NOT NULL,
  PRIMARY KEY (`idedit_zip`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `edit_zip`
--

LOCK TABLES `edit_zip` WRITE;
/*!40000 ALTER TABLE `edit_zip` DISABLE KEYS */;
INSERT INTO `edit_zip` VALUES (1,'paneljob_name','_p'),(2,'zip_suffix',''),(3,'zip_prefix','edit.zip'),(4,'unwanted_startswith','temp,tmp,'),(5,'unwanted_endswith','Qualitycheck.pdf,Thumbs.db'),(6,'wanted_startswith',''),(7,'wanted_endswith',''),(8,'mandatory_startswith','ori,xxxx.job,xxxx Feedback.pdf,xxxx Qualitycheck.pdf'),(9,'mandatory_endswith',''),(10,'wanted_dir','ori,pnl,xxxx-1,xxxx-2,xxxx-3,xxxx-4,xxxx-5,xxxx-6'),(11,'special_add',''),(12,'special_delete',''),(13,'zip_type','folder'),(14,'mand_fold_file','pnl\\\\xxxxdrl.ex2');
/*!40000 ALTER TABLE `edit_zip` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `end_cust_name`
--

DROP TABLE IF EXISTS `end_cust_name`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `end_cust_name` (
  `idend_cust_name` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idend_cust_name`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `end_cust_name`
--

LOCK TABLES `end_cust_name` WRITE;
/*!40000 ALTER TABLE `end_cust_name` DISABLE KEYS */;
/*!40000 ALTER TABLE `end_cust_name` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `eviafill`
--

DROP TABLE IF EXISTS `eviafill`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `eviafill` (
  `idviafill` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idviafill`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `eviafill`
--

LOCK TABLES `eviafill` WRITE;
/*!40000 ALTER TABLE `eviafill` DISABLE KEYS */;
INSERT INTO `eviafill` VALUES (1,'no'),(2,'yes');
/*!40000 ALTER TABLE `eviafill` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `finish_cu_il`
--

DROP TABLE IF EXISTS `finish_cu_il`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `finish_cu_il` (
  `idfinish_cu_il` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idfinish_cu_il`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `finish_cu_il`
--

LOCK TABLES `finish_cu_il` WRITE;
/*!40000 ALTER TABLE `finish_cu_il` DISABLE KEYS */;
INSERT INTO `finish_cu_il` VALUES (1,'18'),(2,'35'),(3,'50'),(4,'70'),(5,'105'),(6,'9');
/*!40000 ALTER TABLE `finish_cu_il` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `finish_cu_ol`
--

DROP TABLE IF EXISTS `finish_cu_ol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `finish_cu_ol` (
  `idfinish_cu_ol` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idfinish_cu_ol`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `finish_cu_ol`
--

LOCK TABLES `finish_cu_ol` WRITE;
/*!40000 ALTER TABLE `finish_cu_ol` DISABLE KEYS */;
INSERT INTO `finish_cu_ol` VALUES (1,'18'),(2,'35'),(3,'50'),(4,'70'),(5,'105'),(6,'9');
/*!40000 ALTER TABLE `finish_cu_ol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `il_scl_x`
--

DROP TABLE IF EXISTS `il_scl_x`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `il_scl_x` (
  `idin_scl_x` int unsigned NOT NULL AUTO_INCREMENT,
  `value` int unsigned NOT NULL DEFAULT '0',
  PRIMARY KEY (`idin_scl_x`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `il_scl_x`
--

LOCK TABLES `il_scl_x` WRITE;
/*!40000 ALTER TABLE `il_scl_x` DISABLE KEYS */;
INSERT INTO `il_scl_x` VALUES (1,100000),(2,999999),(3,110000);
/*!40000 ALTER TABLE `il_scl_x` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `il_scl_y`
--

DROP TABLE IF EXISTS `il_scl_y`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `il_scl_y` (
  `idil_scl_y` int unsigned NOT NULL AUTO_INCREMENT,
  `value` int unsigned NOT NULL DEFAULT '0',
  PRIMARY KEY (`idil_scl_y`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `il_scl_y`
--

LOCK TABLES `il_scl_y` WRITE;
/*!40000 ALTER TABLE `il_scl_y` DISABLE KEYS */;
/*!40000 ALTER TABLE `il_scl_y` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `impec`
--

DROP TABLE IF EXISTS `impec`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `impec` (
  `idimpec` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idimpec`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `impec`
--

LOCK TABLES `impec` WRITE;
/*!40000 ALTER TABLE `impec` DISABLE KEYS */;
INSERT INTO `impec` VALUES (1,'trueetch'),(2,'normal');
/*!40000 ALTER TABLE `impec` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ipcclass`
--

DROP TABLE IF EXISTS `ipcclass`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ipcclass` (
  `idipcclass` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idipcclass`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ipcclass`
--

LOCK TABLES `ipcclass` WRITE;
/*!40000 ALTER TABLE `ipcclass` DISABLE KEYS */;
INSERT INTO `ipcclass` VALUES (1,'Class2'),(2,'Class3');
/*!40000 ALTER TABLE `ipcclass` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `jobdate_in`
--

DROP TABLE IF EXISTS `jobdate_in`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `jobdate_in` (
  `idjobdate_in` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idjobdate_in`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jobdate_in`
--

LOCK TABLES `jobdate_in` WRITE;
/*!40000 ALTER TABLE `jobdate_in` DISABLE KEYS */;
INSERT INTO `jobdate_in` VALUES (1,'11');
/*!40000 ALTER TABLE `jobdate_in` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `jobvars`
--

DROP TABLE IF EXISTS `jobvars`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `jobvars` (
  `idjobvars` int unsigned NOT NULL DEFAULT '0',
  `subprocId` int unsigned NOT NULL DEFAULT '0',
  `defvalue` varchar(45) DEFAULT NULL,
  `varorder` int unsigned NOT NULL DEFAULT '0',
  `varlabel` varchar(45) DEFAULT NULL,
  `xlsheet` varchar(45) DEFAULT NULL,
  `xlrow` int DEFAULT NULL,
  `xlcol` int DEFAULT NULL,
  `autoimport` varchar(1) DEFAULT 'n',
  `reqmod` varchar(1) DEFAULT 'n',
  PRIMARY KEY (`idjobvars`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jobvars`
--

LOCK TABLES `jobvars` WRITE;
/*!40000 ALTER TABLE `jobvars` DISABLE KEYS */;
INSERT INTO `jobvars` VALUES (3,21,'null',8,NULL,NULL,NULL,NULL,'n','n'),(4,21,'null',9,'Hardcode',NULL,NULL,NULL,'n','n'),(10,21,'null',4,'Finished Thickness','Info Sheet',9,4,'y','n'),(11,21,'null',12,'Datecode Location','Info Sheet',23,4,'y','y'),(12,21,'null',11,NULL,NULL,NULL,NULL,'n','n'),(13,21,'null',3,'Layer Count','Info Sheet',10,4,'y','n'),(14,21,'null',1,NULL,NULL,NULL,NULL,'n','n'),(15,21,'null',2,NULL,NULL,NULL,NULL,'n','n'),(16,21,'null',5,'Surface Finish','Info Sheet',12,4,'y','n'),(17,21,'null',6,'Base Copper Outerlayer',NULL,NULL,NULL,'n','n'),(18,21,'null',7,NULL,NULL,NULL,NULL,'n','n'),(21,21,'null',14,NULL,NULL,NULL,NULL,'n','n'),(23,21,'null',13,'Parts/Panel','Info Sheet',11,4,'y','n'),(24,21,'null',15,'Customer','Info Sheet',5,4,'y','n'),(35,21,'null',10,'Datecode Format','Info Sheet',24,4,'y','n'),(59,21,'no',16,'Artwork Serialization','Info Sheet',25,4,'y','n'),(60,21,'null',17,'Part Number','Info Sheet',6,4,'y','n'),(63,21,'null',20,'MCI Number','Info Sheet',7,4,'y','n'),(65,21,'null',21,'Array/Single','Info Sheet',19,4,'y','n'),(66,21,'no',22,'Epoxy Via Filler?',NULL,NULL,NULL,'n','n'),(67,21,'null',23,'Panel X','Info Sheet',8,4,'y','y'),(68,21,'null',24,'Panel Y','Info Sheet',8,4,'y','y'),(69,21,'null',25,'Coupon Type',NULL,NULL,NULL,'n','n'),(70,21,NULL,33,'Impedance EC Type','null',0,0,'n','n'),(71,21,'null',27,'Array  Mounting Holes(Qty)','null',0,0,'n','n'),(72,21,'null',29,'Arry Fiducials(Qty)','null',0,0,'n','n'),(73,21,'null',30,'Fiducial Dia - Copper',NULL,0,0,'n','n'),(74,21,'null',31,'Fiducail Dia - Mask',NULL,0,0,'n','n'),(75,21,'null',28,'Array Hole Dia','null',0,0,'n','n'),(909,21,'null',2,'IPC Class','null',0,0,'n','n'),(912,21,NULL,32,'Score Angle','null',0,0,'n','n');
/*!40000 ALTER TABLE `jobvars` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `layclass`
--

DROP TABLE IF EXISTS `layclass`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `layclass` (
  `subclass` varchar(45) NOT NULL DEFAULT '',
  `class` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`subclass`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `layclass`
--

LOCK TABLES `layclass` WRITE;
/*!40000 ALTER TABLE `layclass` DISABLE KEYS */;
INSERT INTO `layclass` VALUES ('comp','outer'),('plane_b','inner'),('plane_t','inner'),('signal_b','inner'),('signal_t','inner'),('solder','outer');
/*!40000 ALTER TABLE `layclass` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `layname`
--

DROP TABLE IF EXISTS `layname`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `layname` (
  `idlayname` int NOT NULL,
  `name` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idlayname`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `layname`
--

LOCK TABLES `layname` WRITE;
/*!40000 ALTER TABLE `layname` DISABLE KEYS */;
INSERT INTO `layname` VALUES (1,'comp'),(2,'solderside'),(3,'compmask'),(4,'soldermask'),(5,'compbutton'),(6,'solderbutton'),(7,'outline'),(8,'plated'),(9,'nonplated'),(10,'drill'),(11,'compsilk'),(12,'soldersilk'),(13,'faboutline'),(14,'compsilkneg'),(15,'soldersilkneg'),(16,'fabdrawing'),(17,'vcut'),(18,'nonplated'),(19,NULL);
/*!40000 ALTER TABLE `layname` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `marking`
--

DROP TABLE IF EXISTS `marking`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `marking` (
  `idmarking` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL DEFAULT '',
  `layer` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idmarking`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `marking`
--

LOCK TABLES `marking` WRITE;
/*!40000 ALTER TABLE `marking` DISABLE KEYS */;
INSERT INTO `marking` VALUES (1,'Mask-Top','compmask'),(2,'Mask-Bot','soldermask'),(3,'Silk-Top','compsilkneg'),(4,'Silk-Bot','soldersilkneg'),(5,'Layer-Top','compside'),(6,'Layer-Bot','solderside'),(7,'mark_path','P:\\\\setups\\\\TARGETS\\\\'),(8,'2-0','2-0Logo'),(9,'3-0','3-0Logo'),(10,'4-0','4-0Logo'),(11,'5-0','5-0Logo'),(12,'6-0','6-0Logo');
/*!40000 ALTER TABLE `marking` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mfr_logo`
--

DROP TABLE IF EXISTS `mfr_logo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mfr_logo` (
  `idmfr_logo` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idmfr_logo`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mfr_logo`
--

LOCK TABLES `mfr_logo` WRITE;
/*!40000 ALTER TABLE `mfr_logo` DISABLE KEYS */;
INSERT INTO `mfr_logo` VALUES (1,'2-0'),(3,'3-0'),(5,'4-0'),(7,'5-0'),(9,'6-0');
/*!40000 ALTER TABLE `mfr_logo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `miscellanies`
--

DROP TABLE IF EXISTS `miscellanies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `miscellanies` (
  `idmiscellanies` int unsigned NOT NULL AUTO_INCREMENT,
  `discription` varchar(45) NOT NULL DEFAULT '',
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idmiscellanies`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `miscellanies`
--

LOCK TABLES `miscellanies` WRITE;
/*!40000 ALTER TABLE `miscellanies` DISABLE KEYS */;
INSERT INTO `miscellanies` VALUES (1,'outline_compensation','no'),(2,'main_drill_name','xxxxdrl'),(3,'unit','inch');
/*!40000 ALTER TABLE `miscellanies` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `panel_check`
--

DROP TABLE IF EXISTS `panel_check`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `panel_check` (
  `idpanel_check` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL DEFAULT '',
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idpanel_check`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `panel_check`
--

LOCK TABLES `panel_check` WRITE;
/*!40000 ALTER TABLE `panel_check` DISABLE KEYS */;
INSERT INTO `panel_check` VALUES (1,'path','\\pnl\\\\'),(2,'unit','inch'),(3,'size_check','faboutline_p'),(4,'ckt_check','faboutline_p'),(5,'x_diff','1'),(6,'y_diff','1');
/*!40000 ALTER TABLE `panel_check` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `panel_size`
--

DROP TABLE IF EXISTS `panel_size`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `panel_size` (
  `idpanel_size` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idpanel_size`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `panel_size`
--

LOCK TABLES `panel_size` WRITE;
/*!40000 ALTER TABLE `panel_size` DISABLE KEYS */;
INSERT INTO `panel_size` VALUES (1,'18x24');
/*!40000 ALTER TABLE `panel_size` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `panel_x`
--

DROP TABLE IF EXISTS `panel_x`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `panel_x` (
  `idpanel_x` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idpanel_x`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `panel_x`
--

LOCK TABLES `panel_x` WRITE;
/*!40000 ALTER TABLE `panel_x` DISABLE KEYS */;
INSERT INTO `panel_x` VALUES (1,'18'),(2,'21');
/*!40000 ALTER TABLE `panel_x` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `panel_y`
--

DROP TABLE IF EXISTS `panel_y`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `panel_y` (
  `idpanel_y` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idpanel_y`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `panel_y`
--

LOCK TABLES `panel_y` WRITE;
/*!40000 ALTER TABLE `panel_y` DISABLE KEYS */;
INSERT INTO `panel_y` VALUES (1,'24');
/*!40000 ALTER TABLE `panel_y` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `panelplus`
--

DROP TABLE IF EXISTS `panelplus`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `panelplus` (
  `idpanelplus` int NOT NULL AUTO_INCREMENT,
  `subclass` varchar(45) DEFAULT NULL,
  `name` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idpanelplus`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `panelplus`
--

LOCK TABLES `panelplus` WRITE;
/*!40000 ALTER TABLE `panelplus` DISABLE KEYS */;
INSERT INTO `panelplus` VALUES (1,'via_plug','subclass'),(2,'via_expose','subclass'),(3,'peelable_mask','subclass'),(4,'finishmask','subclass'),(5,'goldmask_int','subclass'),(6,'goldmask_ext','subclass'),(7,'carbon_ink','subclass'),(8,'silk_neg','subclass'),(9,'mask','subclass'),(10,'buttonetch','subclass'),(11,'button','subclass'),(12,'comp','subclass'),(13,'signal_t','subclass'),(14,'plane_t','subclass'),(15,'signal_b','subclass'),(16,'plane_b','subclass'),(17,'solder','subclass'),(18,'outline','subclass'),(19,'faboutline','name'),(20,'outline','name'),(21,'blind','subclass'),(22,'drl','name'),(23,'via','name');
/*!40000 ALTER TABLE `panelplus` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `process`
--

DROP TABLE IF EXISTS `process`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `process` (
  `idprocess` int unsigned NOT NULL DEFAULT '0',
  `porder` int DEFAULT NULL,
  PRIMARY KEY (`idprocess`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `process`
--

LOCK TABLES `process` WRITE;
/*!40000 ALTER TABLE `process` DISABLE KEYS */;
INSERT INTO `process` VALUES (1,2),(2,3),(10,1);
/*!40000 ALTER TABLE `process` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `quickcheck`
--

DROP TABLE IF EXISTS `quickcheck`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quickcheck` (
  `idquickcheck` int NOT NULL,
  `subid` varchar(45) DEFAULT NULL,
  `procid` varchar(45) DEFAULT NULL,
  `check` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idquickcheck`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quickcheck`
--

LOCK TABLES `quickcheck` WRITE;
/*!40000 ALTER TABLE `quickcheck` DISABLE KEYS */;
INSERT INTO `quickcheck` VALUES (1,'1','1','Overlapping contour'),(2,'1','1','Slot dimensions.');
/*!40000 ALTER TABLE `quickcheck` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reports`
--

DROP TABLE IF EXISTS `reports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reports` (
  `idreports` int unsigned NOT NULL DEFAULT '0',
  `version` varchar(45) NOT NULL DEFAULT '',
  `report` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idreports`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reports`
--

LOCK TABLES `reports` WRITE;
/*!40000 ALTER TABLE `reports` DISABLE KEYS */;
INSERT INTO `reports` VALUES (1,'FMT-MCI-07-05-03 V0.4','feedback'),(2,'FMT-MCI-07-05-04 V0.6','qc'),(3,'','');
/*!40000 ALTER TABLE `reports` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `scoreangle`
--

DROP TABLE IF EXISTS `scoreangle`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `scoreangle` (
  `idscoreangle` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idscoreangle`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `scoreangle`
--

LOCK TABLES `scoreangle` WRITE;
/*!40000 ALTER TABLE `scoreangle` DISABLE KEYS */;
INSERT INTO `scoreangle` VALUES (1,'0'),(2,'20'),(3,'30'),(4,'60');
/*!40000 ALTER TABLE `scoreangle` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `serialize`
--

DROP TABLE IF EXISTS `serialize`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `serialize` (
  `idserialize` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idserialize`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `serialize`
--

LOCK TABLES `serialize` WRITE;
/*!40000 ALTER TABLE `serialize` DISABLE KEYS */;
INSERT INTO `serialize` VALUES (1,'yes'),(2,'no');
/*!40000 ALTER TABLE `serialize` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `soldermask`
--

DROP TABLE IF EXISTS `soldermask`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `soldermask` (
  `idsoldermask` int unsigned NOT NULL AUTO_INCREMENT,
  `discription` varchar(45) NOT NULL,
  `value` varchar(45) NOT NULL,
  `unit` varchar(45) NOT NULL,
  `cfg` text NOT NULL,
  `baseclad` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idsoldermask`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `soldermask`
--

LOCK TABLES `soldermask` WRITE;
/*!40000 ALTER TABLE `soldermask` DISABLE KEYS */;
INSERT INTO `soldermask` VALUES (1,'dam','3','mil','X:\\\\Ucam\\\\Setups\\\\stdlibs\\\\drc\\\\std_multicktDam.cfg','18'),(2,'dam','5','mil','X:\\\\Ucam\\\\Setups\\\\stdlibs\\\\drc\\\\5_multicktDam.cfg','70'),(3,'dam','7','mil','X:\\\\Ucam\\\\Setups\\\\stdlibs\\\\drc\\\\7_multicktDam.cfg','105'),(4,'dam','3','mil','X:\\\\Ucam\\\\Setups\\\\stdlibs\\\\drc\\\\std_multicktDam.cfg','35'),(5,'dam','3','mil','X:\\\\Ucam\\\\Setups\\\\stdlibs\\\\drc\\\\std_multicktDam.cfg','50'),(6,'dam','3','mil','X:\\\\Ucam\\\\Setups\\\\stdlibs\\\\drc\\\\std_multicktDam.cfg','9'),(7,'dam','3','mil','X:\\\\Ucam\\\\Setups\\\\stdlibs\\\\drc\\\\std_multicktDam.cfg','12');
/*!40000 ALTER TABLE `soldermask` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subproc`
--

DROP TABLE IF EXISTS `subproc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `subproc` (
  `idsubproc` int unsigned NOT NULL DEFAULT '0',
  `idprocess` int unsigned NOT NULL DEFAULT '0',
  `sorder` int unsigned NOT NULL DEFAULT '0',
  `stat` int unsigned NOT NULL DEFAULT '0',
  PRIMARY KEY (`idsubproc`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subproc`
--

LOCK TABLES `subproc` WRITE;
/*!40000 ALTER TABLE `subproc` DISABLE KEYS */;
INSERT INTO `subproc` VALUES (1,2,20,0),(2,2,3,0),(3,2,27,1),(5,2,2,1),(6,2,13,0),(7,2,1,1),(8,2,15,0),(9,2,6,1),(11,2,17,1),(12,2,18,1),(13,2,11,1),(16,2,10,1),(17,2,22,1),(18,2,23,1),(19,2,12,0),(20,2,24,1),(21,1,1,1),(24,2,19,1),(26,2,5,1),(27,2,14,0),(28,2,21,0),(31,2,4,0),(37,2,16,0),(40,2,13,0),(42,2,26,1),(43,2,25,1),(44,10,1,1);
/*!40000 ALTER TABLE `subproc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `track_width`
--

DROP TABLE IF EXISTS `track_width`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `track_width` (
  `idtrack_width` int unsigned NOT NULL AUTO_INCREMENT,
  `base_cu` varchar(45) NOT NULL DEFAULT '',
  `inner_lay` varchar(45) NOT NULL DEFAULT '',
  `outer_lay` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idtrack_width`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `track_width`
--

LOCK TABLES `track_width` WRITE;
/*!40000 ALTER TABLE `track_width` DISABLE KEYS */;
INSERT INTO `track_width` VALUES (1,'18','0.127','0.127'),(2,'35','0.178','0.178'),(3,'70','0.305','0.305'),(4,'105','0.381','0.381');
/*!40000 ALTER TABLE `track_width` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `validcusnetlist`
--

DROP TABLE IF EXISTS `validcusnetlist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `validcusnetlist` (
  `idserialize` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idserialize`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `validcusnetlist`
--

LOCK TABLES `validcusnetlist` WRITE;
/*!40000 ALTER TABLE `validcusnetlist` DISABLE KEYS */;
INSERT INTO `validcusnetlist` VALUES (1,'na'),(2,'yes'),(3,'no');
/*!40000 ALTER TABLE `validcusnetlist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `var_list`
--

DROP TABLE IF EXISTS `var_list`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `var_list` (
  `idvar_list` int NOT NULL,
  `var` varchar(45) DEFAULT NULL,
  `varname` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idvar_list`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `var_list`
--

LOCK TABLES `var_list` WRITE;
/*!40000 ALTER TABLE `var_list` DISABLE KEYS */;
/*!40000 ALTER TABLE `var_list` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-03 13:09:53
