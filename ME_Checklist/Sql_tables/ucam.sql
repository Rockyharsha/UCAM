-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: 192.168.52.167    Database: ucam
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
-- Table structure for table `autoimport`
--

DROP TABLE IF EXISTS `autoimport`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `autoimport` (
  `laytype` varchar(45) NOT NULL,
  `endswith` longtext,
  `startswith` longtext,
  `exact` longtext,
  PRIMARY KEY (`laytype`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `autoimport`
--

LOCK TABLES `autoimport` WRITE;
/*!40000 ALTER TABLE `autoimport` DISABLE KEYS */;
INSERT INTO `autoimport` VALUES ('AssemblyTop','null','null','assemt'),('CarbonBot','null','carbonBot','null'),('CarbonTop','null','CarbonBot','null'),('Compside','L1_gbr,_GTL,TOP_art,_TOP_art,_TOP,  _g3, _TOP_gbr, _cs_gbr,  _cs, Top_gdo. L1_pho,L1, co.274x,_TOP,_cmp, - Copper Top_gbr, - Copper Top, _lrt_gbx,  _lrt, (Cu-layer top)_0, _GEB,01_pho, 01, _l1-c,N10_phd, N10, _L1_gbr, _L1, -F_Cu_pho, -F_Cu,_c01,_ATOP,_Layer1_top_gbr,_Layer1_top, _copper_top_gbr, _copper_top,','top_gbr,comp_gbr,Top,top_layer,ls_gbr,TOP,Copper Top_gbr, Copper Top, top_layer,LAYER01_gdo,LAYER01,','top,ls,signal_1,signal_1, GTL,top'),('DrillMap','SPEC_gbr,_drillmap_gbr, _drillmap, _g5,_DRL,_GD1','drillmap,drillplot_gbr,DrillDrawingThrough_gdo, DrillDrawingThrough,','drillplot,ddt'),('FidBot','null','fiducials_bottom','null'),('FidTop','null','fiducials_top','null'),('GoldBot','null','goldbot','null'),('GoldTop','null','goldtop','null'),('Help','_mec,_GM1,_GM4,','help,help,DIM_art, DIM,','mechanical1,fiducials_bot,fiducials_top,mechanica1, mech_gbr,  mech, '),('IL1','L2_gbr,_G1,_IN1_art,_IN1,_IN1_art, _IN1, _l2_gbr, _l2, _lr2_gbx, _lr2, _ly2, _INT01,_G1, 02_pho,02, _l2-p,N08_phd, N08, Layer2_gdo,Layer2, _Layer2_Inner_gbr,_Layer2_Inner,Inner  1_TXT,Inner  1, _copper_02_gbr,_copper_02_gbr,INT01','inner1,L2_gbr,in1_gbr,internal_plane_1, LAYER02_gdo,LAYER02,mid-layer_1,','mid1,in1,mid1,is1,'),('IL10','null','inner10','null'),('IL11','null','inner11','null'),('IL12','null','inner12','null'),('IL13','null','inner13','null'),('IL14','null','inner14','null'),('IL15','null','inner15','null'),('IL16','null','inner16','null'),('IL2','L3_gbr,_G2,_IN2_art,_IN2,_IN2_art, _IN2, _l3_gbr, _l3, _lr3_gbx,  _lr3,_ly3,_INT02,_G2,03_pho,03,_l3-p,_N07_phd, _N07, Layer3_gdo,Layer3_Layer3_Inner_gbr,Layer3_Layer3_Inner,Inner  2_TXT,Inner  2, _copper_03_gbr, _copper_03,','inner2,L2_gbr,in2_gbr,internal_plane_2, LAYER03_gdo, LAYER03,','mid2,L02,in2,mid2,is2'),('IL3','_ly4,_lr4_gbx, _lr4,_N06_phd,_N06,_INT03,Inner  3_TXT,Inner  3,','inner3,_ly4,_lr4_gbx, _lr4,_N06_phd,_N06,_INT03,Inner  3_TXT,Inner  3,','is3'),('IL4','_ly5, _lr5_gbx, _lr5,_N05_phd,_N05,_INT04,Inner  4_TXT,Inner  4, _copper_04_gbr,  _copper_04,','inner4','is4'),('IL5','_ly6,_N04_phd,_N04, _INT05, _copper_05_gbr, _copper_05,','inner5','null'),('IL6','_ly7,_N03_phd,_N03,_INT06,','inner6','null'),('IL7','null','inner7','null'),('IL8','null','inner8','null'),('IL9','null','inner9','null'),('MaskBot','smb_gbr,_GTS, _SOLDER_MASK_BOTTOM_gbr, _SOLDER_MASK_BOTTOM,  _smps_gbr ,  _smps, _g2, M6_pho, fso.274x,_BMK, _sts, - Solder Mask Bottom_gbr, - Solder Mask Bottom, _Rb_gbx,  _Rb, _SMB,_GEC,_GBS, _N01_phd,_N01,botresist_spl, botresist,_smb_gbr, _smb,-B_Mask_pho,-B_Mask,_srs,_ABOTTOM_MASK, _bStop_gbr, _bStop,','asmbot,smb_gbr,SolderMaskBottom,GTS,lbs_gbr,Soldermask_bot_art,Soldermask_bot,Soldermask_bot_art, Soldermask_bot,  SoldermaskBottom_gdo, SoldermaskBottom,bottom_solder, SMB_art, SMB, SM BOT_gdo, SM BOT, sm_bot_pho, sm_bot','bottomsolder,GTS,smb,  GTS,bottomsolder'),('MaskTop','smt_gbr,_GBS,_SOLDER_MASK_TOP_gbr, _SOLDER_MASK_TOP,  _smcs_gbr, _smcs, _g1, M1_pho, fco.274x, _TMK, _stc, - Solder Mask Top_gbr, - Solder Mask Top, _Rt_gbx,  _Rt, _SMT,(solder mask top)_0, _GED,_GTS,topresist_spl,topresist, _smt_gbr, _smt,-F_Mask_pho, -F_Mask, _srp,_ATOP_MASK,_tStop_gbr, _tStop,_TMK','asmtop,smt_gbr,SolderMaskTop,GBS,lls_gbr,Soldermask_top_art,Soldermask_top,Soldermask_top_art, Soldermask_top,  SoldermaskTop_gdo, SoldermaskTop, top_solder, SMT_art, SMT, SM TOP_gdo, SM TOP,sm_top_pho,sm_top','topsolder,LsmBS,GBS,smt'),('Netbot','cadnetb','null','odb_cadnetb'),('Nettop','cadnett','null','odb_cadnett'),('Outline','_GM1,board_outline,_outline_art, _outline, _g8, _DIM,Board Outline,Board Outline_gbr,_DIM','outline,RigidOutline,Board_outline_art,Board_outline','profile_pcb,board_gbr'),('Pallet','panel_outline','panel_gbr,profile_panel,Board Outline_gbr, Board Outline,','panel'),('PastaBot','pb_gbr,_GTP,_spps_gbr, _spps, P6_pho,botpaste_spl, botpaste,_pb_gbr, _pb,Solderpaste_bot_art, Solderpaste_bot,bottom_paste,SPB_art, pastemask_bot_pho,pastemask_bot','pastabot,pb_gbr,Solderpaste_bot,Solderpaste_bot_art,_spps_gbr, _spps, P6_pho,botpaste_spl, botpaste,_pb_gbr, _pb,Solderpaste_bot_art, Solderpaste_bot,bottom_paste,SPB_art, pastemask_bot_pho,pastemask_bot','bottompaste,GTP,spb'),('PastaTop','pt_gbr,_spcs_gbr,_spcs, P1_pho, _pst_gbx, _pst, _SPT,_GTP, _pt_gbr,  _pt,-F_Paste_pho,-F_Paste,_spp,_topCream_gbr, _topCream,','pastatop,pt_gbr,GTP,Solderpaste_top_art,Solderpaste_top,Solderpaste_top_art, Solderpaste_top, top_paste,SPT_art, SP_TOP_gdo, SP_TOP,pastemask_top_pho, pastemask_top,','toppaste,spt'),('PeelBot','null','peelbot','null'),('PeelTop','null','peeltop','null'),('Plated','_TXT,d_1_2,1-4_drl,_drl, _DRD_exl, _DRD, _A-1-2, _d0, _dk_exc,_dk, _pltdrl_exc, _pltdrl, d_1_2,  DK_drl, _NCP, _drd, - Drill-Copper Top-Copper Bottom_gbr, - Drill-Copper Top-Copper Bottom, _mdrp_exl,  _mdrp, -Plated_TXT, -Plated,_NCP','drill0,ThruHolePlated_ncd,Drill-Plated,pth_exl,','drill,pth'),('Rout','null','rout,ContourNonPlated_ncd','null'),('Score','null','scoring,Scoring,cribe-line_gbr','cribe-line'),('SilkBot','SILKB_gbr,_GTO,_ssps_gbr, _ssps,_pls,_GBO,_botSilk_gbr,_botSilk,','silkbot,SILKB_gbr,GTO,bottom_overlay, SSB_art,SSB,SILK BOT_gdo, SILK BOT,','GTO,ssb'),('SilkTop','SILKT_gbr,_GBO,_SILKT_gbr,  _SILKT, _sscs_gbr, _sscs,  _g0, _Sst_gbx,  _Sst, _plc, _GTO,_ADRILL_LEGENDS, - Silkscreen Top_gbr,- Silkscreen Top,_topSilk_gbr,_topSilk,','silktop,SILKT_gbr,SilkscreenTop,GBO,SilkscreenTop_gdo, SilkscreenTop, top_overlay,SST_art,SST, SILK TOP_gdo, SILK TOP','GBO,sst'),('Slot','SlotHoles_TXT, SlotHole,RoundHoles_TXT, RoundHoles, ',NULL,NULL),('Solderside','bot,_GBL,_BOTTOM_art,_BOTTOM,_BOTTOM_art, _BOTTOM, _Bottom_gdo, _g4, _BOTTOM_gbr, _ps_gbr,_ps, L6_pho, _L6,  so.274x,_L2_gbr, _L2,  _BOT, _sol, -Copper Bottom_gbr, -Copper Bottom, _lrb_gbx, _lrb, (Cu-layer bottom)_0,_GBL,_GEA,04_pho,04, _l4-s,_N01_phd,_N01, botelec_spl,botelec, _L4_gbr,_L4, -B_Cu_pho, -B_Cu, _c02,_ABOTTOM,_Layer4_bottom_gbr, _Layer4_bottom, _copper_bot_gbr, _copper_bot,_BOT','bottom_gbr,solder_gbr,Bottom,bottom_layer,bs_gbr,Copper Bottom_gbr, Copper Bottom, bottom_layer, BOT_art,_BOT, BOT,LAYER04_gdo, LAYER04,Copper Bottom_gbr,Copper Bottom,','bottom,LS,bs,signal_2'),('Unplated','unpl,np_drl,np,np_drl, np, _nphdrl_exc, _nphdrl,  d_1_2_unpl,_unpl,  NK_drl, _ NK, _NCU,-NPTH_drl, -NPTH,_ndk_exc_3,_ndk, -NonPlated_TXT,-NonPlated,(Through Hole Unplated)_drl, (Through Hole Unplated),','drill1,ThruHoleNonPlated_ncd,Drill-NonPlated,npth_exl,Drill-NonPlated_drl, Drill-NonPlated,NCP','drill_unpl,npth'),('ViaBot','null','viabot','null'),('ViaTop','null','VIA holefill bottom,','null');
/*!40000 ALTER TABLE `autoimport` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `autolaytype`
--

DROP TABLE IF EXISTS `autolaytype`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `autolaytype` (
  `idautolaytype` int NOT NULL AUTO_INCREMENT,
  `name` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idautolaytype`)
) ENGINE=InnoDB AUTO_INCREMENT=52 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `autolaytype`
--

LOCK TABLES `autolaytype` WRITE;
/*!40000 ALTER TABLE `autolaytype` DISABLE KEYS */;
INSERT INTO `autolaytype` VALUES (1,'Compside'),(2,'Solderside'),(3,'MaskTop'),(4,'MaskBot'),(5,'SilkTop'),(6,'SilkBot'),(7,'PastaTop'),(8,'PastaBot'),(9,'Plated'),(10,'Unplated'),(11,'Outline'),(12,'IL1'),(13,'IL2'),(14,'IL3'),(15,'IL4'),(16,'IL5'),(17,'IL6'),(18,'IL7'),(19,'PeelTop'),(20,'PeelBot'),(21,'ViaTop'),(22,'ViaBot'),(23,'CarbonTop'),(24,'CarbonBot'),(25,'AssemblyTop'),(26,'AssemblyBot'),(27,'DrillMap'),(28,'FidTop'),(29,'FidBot'),(30,'GoldTop'),(31,'GoldBot'),(32,'Help'),(33,'DrillMap'),(34,'IL10'),(35,'IL11'),(36,'IL12'),(37,'IL13'),(38,'IL14'),(39,'IL15'),(40,'IL16'),(41,'IL8'),(42,'IL9'),(43,'Nettop'),(44,'Netbot'),(45,'Pallet'),(46,'Rout'),(47,'Score'),(48,'Slot'),(49,'Compside-Flex'),(50,'Compside-SS'),(51,'noRule');
/*!40000 ALTER TABLE `autolaytype` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `base_cu_ol`
--

DROP TABLE IF EXISTS `base_cu_ol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `base_cu_ol` (
  `value` varchar(45) NOT NULL DEFAULT '',
  `cusid` int DEFAULT NULL,
  PRIMARY KEY (`value`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `base_cu_ol`
--

LOCK TABLES `base_cu_ol` WRITE;
/*!40000 ALTER TABLE `base_cu_ol` DISABLE KEYS */;
INSERT INTO `base_cu_ol` VALUES ('105',NULL),('35',NULL),('55',NULL),('70',NULL);
/*!40000 ALTER TABLE `base_cu_ol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bevangle`
--

DROP TABLE IF EXISTS `bevangle`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bevangle` (
  `idbevangle` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idbevangle`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bevangle`
--

LOCK TABLES `bevangle` WRITE;
/*!40000 ALTER TABLE `bevangle` DISABLE KEYS */;
/*!40000 ALTER TABLE `bevangle` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `billhrs`
--

DROP TABLE IF EXISTS `billhrs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `billhrs` (
  `customer` varchar(45) NOT NULL,
  `1` int DEFAULT NULL,
  `2` int DEFAULT NULL,
  `4` int DEFAULT NULL,
  `6` int DEFAULT NULL,
  `8` int DEFAULT NULL,
  `10` int DEFAULT NULL,
  `12` int DEFAULT NULL,
  `14` int DEFAULT NULL,
  `16` int DEFAULT NULL,
  `18` int DEFAULT NULL,
  `0` int DEFAULT NULL,
  PRIMARY KEY (`customer`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `billhrs`
--

LOCK TABLES `billhrs` WRITE;
/*!40000 ALTER TABLE `billhrs` DISABLE KEYS */;
INSERT INTO `billhrs` VALUES ('et',30,30,30,30,30,30,30,30,30,30,0),('multicircuits',150,150,210,270,330,390,450,510,570,630,0),('pwt',150,150,210,270,330,390,450,510,570,630,0),('qc',30,30,30,30,30,30,30,30,30,30,0),('ramaer',150,150,210,270,330,390,450,510,570,630,0),('se',720,720,720,720,720,720,720,720,720,720,0),('vaas',150,150,210,270,330,390,450,510,570,630,0),('vps',150,150,210,270,330,390,450,510,570,630,0);
/*!40000 ALTER TABLE `billhrs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `board_finish`
--

DROP TABLE IF EXISTS `board_finish`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `board_finish` (
  `value` varchar(45) NOT NULL DEFAULT '',
  `cusid` int DEFAULT NULL,
  PRIMARY KEY (`value`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `board_finish`
--

LOCK TABLES `board_finish` WRITE;
/*!40000 ALTER TABLE `board_finish` DISABLE KEYS */;
INSERT INTO `board_finish` VALUES ('Chem Ni/Au',0),('Chem Silver',0),('Chem Tin',0),('Hal LeadFree',0),('Hasl',0);
/*!40000 ALTER TABLE `board_finish` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `board_type`
--

DROP TABLE IF EXISTS `board_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `board_type` (
  `idboard_type` int unsigned NOT NULL AUTO_INCREMENT,
  `value` int unsigned NOT NULL DEFAULT '0',
  PRIMARY KEY (`idboard_type`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `board_type`
--

LOCK TABLES `board_type` WRITE;
/*!40000 ALTER TABLE `board_type` DISABLE KEYS */;
INSERT INTO `board_type` VALUES (1,1),(2,2),(3,4),(4,6),(5,8),(6,10),(7,12),(8,14),(9,16),(10,18),(11,20),(12,22),(13,24);
/*!40000 ALTER TABLE `board_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `buildtype`
--

DROP TABLE IF EXISTS `buildtype`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `buildtype` (
  `idbuildtype` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idbuildtype`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `buildtype`
--

LOCK TABLES `buildtype` WRITE;
/*!40000 ALTER TABLE `buildtype` DISABLE KEYS */;
INSERT INTO `buildtype` VALUES (1,'Standard'),(2,'Core');
/*!40000 ALTER TABLE `buildtype` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cam_engineer`
--

DROP TABLE IF EXISTS `cam_engineer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cam_engineer` (
  `idcam_engineer` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcam_engineer`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cam_engineer`
--

LOCK TABLES `cam_engineer` WRITE;
/*!40000 ALTER TABLE `cam_engineer` DISABLE KEYS */;
/*!40000 ALTER TABLE `cam_engineer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ckts_per_panel`
--

DROP TABLE IF EXISTS `ckts_per_panel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ckts_per_panel` (
  `idckts_per_panel` int NOT NULL AUTO_INCREMENT,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idckts_per_panel`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ckts_per_panel`
--

LOCK TABLES `ckts_per_panel` WRITE;
/*!40000 ALTER TABLE `ckts_per_panel` DISABLE KEYS */;
/*!40000 ALTER TABLE `ckts_per_panel` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `core1`
--

DROP TABLE IF EXISTS `core1`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `core1` (
  `idcore2` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcore2`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `core1`
--

LOCK TABLES `core1` WRITE;
/*!40000 ALTER TABLE `core1` DISABLE KEYS */;
/*!40000 ALTER TABLE `core1` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `core2`
--

DROP TABLE IF EXISTS `core2`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `core2` (
  `idcore2` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcore2`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `core2`
--

LOCK TABLES `core2` WRITE;
/*!40000 ALTER TABLE `core2` DISABLE KEYS */;
/*!40000 ALTER TABLE `core2` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `core3`
--

DROP TABLE IF EXISTS `core3`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `core3` (
  `idcore3` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcore3`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `core3`
--

LOCK TABLES `core3` WRITE;
/*!40000 ALTER TABLE `core3` DISABLE KEYS */;
/*!40000 ALTER TABLE `core3` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `core4`
--

DROP TABLE IF EXISTS `core4`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `core4` (
  `idcore4` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcore4`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `core4`
--

LOCK TABLES `core4` WRITE;
/*!40000 ALTER TABLE `core4` DISABLE KEYS */;
/*!40000 ALTER TABLE `core4` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `core5`
--

DROP TABLE IF EXISTS `core5`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `core5` (
  `idcore5` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcore5`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `core5`
--

LOCK TABLES `core5` WRITE;
/*!40000 ALTER TABLE `core5` DISABLE KEYS */;
/*!40000 ALTER TABLE `core5` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `core6`
--

DROP TABLE IF EXISTS `core6`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `core6` (
  `idcore5` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcore5`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `core6`
--

LOCK TABLES `core6` WRITE;
/*!40000 ALTER TABLE `core6` DISABLE KEYS */;
/*!40000 ALTER TABLE `core6` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `corelist`
--

DROP TABLE IF EXISTS `corelist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `corelist` (
  `idcorelist` int unsigned NOT NULL AUTO_INCREMENT,
  `value` int unsigned NOT NULL DEFAULT '0',
  PRIMARY KEY (`idcorelist`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `corelist`
--

LOCK TABLES `corelist` WRITE;
/*!40000 ALTER TABLE `corelist` DISABLE KEYS */;
INSERT INTO `corelist` VALUES (1,8),(2,12),(3,20),(4,30);
/*!40000 ALTER TABLE `corelist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cuspec`
--

DROP TABLE IF EXISTS `cuspec`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cuspec` (
  `idcuspec` int NOT NULL,
  `endcustomer` varchar(45) DEFAULT NULL,
  `subproc` int DEFAULT NULL,
  `req` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcuspec`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cuspec`
--

LOCK TABLES `cuspec` WRITE;
/*!40000 ALTER TABLE `cuspec` DISABLE KEYS */;
/*!40000 ALTER TABLE `cuspec` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `customers`
--

DROP TABLE IF EXISTS `customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customers` (
  `idcustomers` int unsigned NOT NULL AUTO_INCREMENT,
  `customer` varchar(45) DEFAULT NULL,
  `software` varchar(45) DEFAULT NULL,
  `country` varchar(45) DEFAULT NULL,
  `path` varchar(45) NOT NULL DEFAULT '',
  `stat` int unsigned NOT NULL DEFAULT '1',
  `ftpdir` varchar(45) DEFAULT NULL,
  `report` int DEFAULT NULL,
  `contract` double DEFAULT NULL,
  `ftppass` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcustomers`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customers`
--

LOCK TABLES `customers` WRITE;
/*!40000 ALTER TABLE `customers` DISABLE KEYS */;
INSERT INTO `customers` VALUES (1,'ascent',NULL,NULL,'X:\\Jobs\\',1,'',1,NULL,NULL);
/*!40000 ALTER TABLE `customers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `drc`
--

DROP TABLE IF EXISTS `drc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `drc` (
  `iddrc` int NOT NULL,
  `subproc` varchar(45) DEFAULT NULL,
  `description` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`iddrc`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `drc`
--

LOCK TABLES `drc` WRITE;
/*!40000 ALTER TABLE `drc` DISABLE KEYS */;
INSERT INTO `drc` VALUES (1,'drill','Double Pads'),(2,'mask','Solder Dam'),(3,'mask','Mask CLearance'),(4,'mask','Mask Exposure'),(5,'outer','Same Net Spacing');
/*!40000 ALTER TABLE `drc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ectable`
--

DROP TABLE IF EXISTS `ectable`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ectable` (
  `custid` int unsigned NOT NULL DEFAULT '0',
  `laytyp` varchar(45) NOT NULL DEFAULT '',
  `pads` varchar(45) NOT NULL DEFAULT '',
  `tracks` varchar(45) NOT NULL DEFAULT '',
  `contour` varchar(45) NOT NULL DEFAULT '',
  `no` int unsigned NOT NULL AUTO_INCREMENT,
  `padnodrl` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`no`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ectable`
--

LOCK TABLES `ectable` WRITE;
/*!40000 ALTER TABLE `ectable` DISABLE KEYS */;
INSERT INTO `ectable` VALUES (1,'outer','true','true','false',1,'false'),(1,'inner','true','true','false',2,'false'),(5,'inner','true','true','false',3,'false'),(5,'outer','true','true','false',4,'false'),(2,'outer','true','true','false',5,'true'),(2,'inner','true','true','false',6,'true'),(8,'outer','true','true','false',7,'true'),(8,'inner','true','true','false',8,'true'),(15,'outer','true','true','true',9,'true'),(15,'inner','true','true','true',10,'true');
/*!40000 ALTER TABLE `ectable` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `emplyoee`
--

DROP TABLE IF EXISTS `emplyoee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `emplyoee` (
  `idemplyoee` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL DEFAULT '',
  `password` varchar(45) NOT NULL DEFAULT '',
  `full_name` varchar(45) NOT NULL DEFAULT '',
  `dept` varchar(45) NOT NULL DEFAULT '',
  `active` tinyint(1) NOT NULL DEFAULT '0',
  `role` varchar(45) NOT NULL DEFAULT '',
  `email` varchar(45) NOT NULL DEFAULT '',
  `aname` varchar(45) NOT NULL DEFAULT '',
  `review` tinyint DEFAULT NULL,
  PRIMARY KEY (`idemplyoee`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `emplyoee`
--

LOCK TABLES `emplyoee` WRITE;
/*!40000 ALTER TABLE `emplyoee` DISABLE KEYS */;
INSERT INTO `emplyoee` VALUES (1,'admin','123','Shreenivasa HD','',1,'leader','ucam@vicasaglobal.com','',1),(3,'praveen.p','123','Praveen.P','',1,'eng','','',NULL),(4,'Kishore.TA','123','Kishore.TA','',1,'eng','','',NULL),(11,'Praveen.P','123','Praveen.P','',1,'eng','','',NULL),(14,'unknown','123','Unknown','',1,'','','',NULL),(15,'vicasa','123','vicasa','',1,'','','',NULL),(16,'vidyashree','123','Vidhyashree BL','',1,'eng','','',NULL),(17,'rajil','123','Rajil NV','',0,'','','',NULL),(18,'poornima','123','Poornima','',0,'','','',NULL);
/*!40000 ALTER TABLE `emplyoee` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `external`
--

DROP TABLE IF EXISTS `external`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `external` (
  `idexternal` int NOT NULL AUTO_INCREMENT,
  `idcustomer` int DEFAULT NULL,
  `idengineer` int DEFAULT NULL,
  `idqengineer` int DEFAULT NULL,
  `indate` date DEFAULT NULL,
  `jobname` varchar(45) DEFAULT NULL,
  `compliant` longtext,
  `idstatus` int DEFAULT NULL,
  PRIMARY KEY (`idexternal`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `external`
--

LOCK TABLES `external` WRITE;
/*!40000 ALTER TABLE `external` DISABLE KEYS */;
/*!40000 ALTER TABLE `external` ENABLE KEYS */;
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
  PRIMARY KEY (`idfinish_cu_il`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `finish_cu_il`
--

LOCK TABLES `finish_cu_il` WRITE;
/*!40000 ALTER TABLE `finish_cu_il` DISABLE KEYS */;
INSERT INTO `finish_cu_il` VALUES (1,'18'),(2,'35'),(3,'50'),(4,'70'),(5,'105'),(6,'12');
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
  PRIMARY KEY (`idfinish_cu_ol`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `finish_cu_ol`
--

LOCK TABLES `finish_cu_ol` WRITE;
/*!40000 ALTER TABLE `finish_cu_ol` DISABLE KEYS */;
INSERT INTO `finish_cu_ol` VALUES (1,'18'),(2,'35'),(3,'50'),(4,'70'),(5,'105'),(6,'12');
/*!40000 ALTER TABLE `finish_cu_ol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ftp`
--

DROP TABLE IF EXISTS `ftp`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ftp` (
  `customer` int unsigned NOT NULL AUTO_INCREMENT,
  `host` varchar(45) NOT NULL DEFAULT '',
  `login` varchar(45) NOT NULL DEFAULT '',
  `password` varchar(45) NOT NULL DEFAULT '',
  `todir` varchar(45) NOT NULL DEFAULT '',
  `fromdir` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`customer`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ftp`
--

LOCK TABLES `ftp` WRITE;
/*!40000 ALTER TABLE `ftp` DISABLE KEYS */;
INSERT INTO `ftp` VALUES (2,'10.103.4.13','multicircuits','cimnet@mc','P://Newjobs/','P://Edited jobs/'),(3,'192.168.0.100','vps','MqU\"g$Gz','E:\\\\Ucam\\\\Customers\\\\Vps\\\\Ftp\\\\Newjobs\\\\','S://Edited jobs/'),(6,'10.103.4.13','ggp','ggpcimnet','O://Newjobs/','O://Edited jobs/'),(8,'10.103.4.13','Rinde','cimnet@Rinde','W://Newjobs/','W://Edited jobs/');
/*!40000 ALTER TABLE `ftp` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `holiday`
--

DROP TABLE IF EXISTS `holiday`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `holiday` (
  `idholiday` int NOT NULL,
  `message` longtext,
  PRIMARY KEY (`idholiday`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `holiday`
--

LOCK TABLES `holiday` WRITE;
/*!40000 ALTER TABLE `holiday` DISABLE KEYS */;
INSERT INTO `holiday` VALUES (1,'Republic Day'),(2,'Chandramana Yugadi'),(3,'Labour Day'),(4,'Independance day');
/*!40000 ALTER TABLE `holiday` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `importauto`
--

DROP TABLE IF EXISTS `importauto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `importauto` (
  `idimportauto` int NOT NULL AUTO_INCREMENT,
  `rule` varchar(45) DEFAULT NULL,
  `value` varchar(45) DEFAULT NULL,
  `laytype` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idimportauto`)
) ENGINE=InnoDB AUTO_INCREMENT=553 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `importauto`
--

LOCK TABLES `importauto` WRITE;
/*!40000 ALTER TABLE `importauto` DISABLE KEYS */;
INSERT INTO `importauto` VALUES (1,'startsWith','EtchLayer1Top','Compside'),(2,'startsWith','EtchLayer4Bottom','Solderside'),(3,'startsWith','DrillDrawingThrough','DrillMap'),(4,'startsWith','GeneratedSilkscreenTop','SilkTop'),(5,'startsWith','SoldermaskBottom','MaskBot'),(6,'startsWith','SoldermaskTop','MaskTop'),(8,'startsWith','bottom_gbr','Solderside'),(10,'startsWith','border','Outline'),(11,'startsWith','bottommask_gbr','MaskBot'),(12,'startsWith','drillmap_gbr','DrillMap'),(13,'startsWith','inner1','IL11'),(14,'startsWith','inner2','IL12'),(15,'startsWith','topmask','MaskTop'),(16,'startsWith','toppaste','PastaTop'),(17,'startsWith','topsilk','SilkTop'),(19,'startsWith','topmask_gbr','MaskTop'),(20,'matches','bottommask','MaskBot'),(21,'matches','topmask','MaskTop'),(22,'matches','inner1','IL1'),(23,'matches','inner2','IL2'),(24,'matches','toppaste','PastaTop'),(25,'matches','bottompaste','PastaBot'),(26,'matches','topsilk','SilkTop'),(27,'startsWith','topsilk_gbr','SilkTop'),(28,'startsWith','bottomsilk_gbr','SilkBot'),(29,'matches','bottomsilk','SilkBot'),(30,'startsWith','border_gbr','DrillMap'),(31,'matches','border','DrillMap'),(32,'startsWith','inner1','IL1'),(33,'startsWith','inner2','IL2'),(34,'startsWith','inner1_gbr','IL1'),(35,'startsWith','inner2_gbr','IL2'),(36,'startsWith','toppaste_gbr','PastaTop'),(37,'startsWith','bottompaste_gbr','PastaBot'),(38,'startsWith','top_gbr','Compside'),(39,'matches','top','Compside'),(40,'matches','bottom','Solderside'),(41,'matches','drill','Plated'),(42,'startsWith','drill_gbr','Plated'),(43,'matches','topoverlay','SilkTop'),(44,'matches','mid1','IL1'),(45,'matches','mid2','IL2'),(48,'matches','drilldrawing','DrillMap'),(49,'matches','profile_pcb','Outline'),(50,'matches','drill_unpl','Unplated'),(51,'startsWith','odb_cadnett','Nettop'),(52,'matches','odb_cadnett','Nettop'),(53,'matches','odb_cadnetb','Netbot'),(54,'startsWith','odb_cadnetb','Netbot'),(55,'matches','mechanical1','Help'),(57,'startsWith','mechanical1','Help'),(58,'startsWith','mechanical3','Help'),(59,'startsWith','mechanical4','Help'),(60,'startsWith','mechanical5','Help'),(61,'startsWith','mechanical6','Help'),(62,'startsWith','mechanical7','Help'),(63,'startsWith','mechanical8','Help'),(64,'startsWith','mechanical9','Help'),(65,'startsWith','mechanical2','Help'),(67,'matches','mechanical2','Help'),(68,'matches','mechanical3','Help'),(69,'matches','mechanical4','Help'),(70,'matches','mechanical5','Help'),(71,'matches','mechanical6','Help'),(72,'matches','mechanical7','Help'),(73,'matches','mechanical8','Help'),(74,'matches','mechanical9','Help'),(75,'matches','mechanical10','Help'),(76,'matches','bottomsolder','MaskBot'),(77,'matches','topsolder','MaskTop'),(78,'startsWith','topsolder','MaskTop'),(79,'startsWith','bottomsolder','MaskBot'),(80,'matches','mechanical25','Help'),(81,'matches','mechanical24','Help'),(82,'matches','mechanical23','Help'),(84,'matches','mechanical22','Help'),(85,'matches','mechanical13','Help'),(86,'matches','mechanical11','Help'),(88,'matches','board_gbr','Outline'),(89,'matches','cribe-line_gbr','Score'),(90,'matches','in1_gbr','IL1'),(91,'matches','in2_gbr','IL2'),(92,'matches','in3_gbr','IL3'),(93,'matches','in4_gbr','IL4'),(94,'matches','lbs_gbr','MaskTop'),(95,'matches','lls_gbr','MaskBot'),(98,'matches','pth_exl','Plated'),(99,'matches','npth_exl','Unplated'),(100,'matches','inner3','IL3'),(101,'matches','inner4','IL4'),(102,'matches','inner5','IL5'),(103,'matches','inner6','IL6'),(104,'matches','inner7','IL7'),(105,'matches','odbjob_cadnett','Nettop'),(106,'matches','odbjob_cadnetb','Nettop'),(107,'matches','smt','MaskTop'),(108,'matches','smb','MaskBot'),(109,'matches','spt','PastaTop'),(110,'matches','spb','PastaBot'),(111,'startsWith','lbs_film','Compside'),(112,'startsWith','lls_film','Solderside'),(113,'startsWith','p_bohr','Plated'),(114,'startsWith','sbs_film','MaskTop'),(115,'startsWith','sls_film','MaskBot'),(116,'startsWith','u_bohr','Unplated'),(117,'startsWith','uk_fraes','Rout'),(118,'startsWith','drillplot','DrillMap'),(119,'matches','panel_gbr','Pallet'),(120,'startsWith','BoardOutline','Outline'),(121,'startsWith','ConductivePatternBottom','Solderside'),(122,'startsWith','ConductivePatternTop','Compside'),(123,'startsWith','SolderResistMaskBottom','MaskBot'),(124,'startsWith','SolderResistMaskTop','MaskTop'),(126,'startsWith','ThruMillNonPlated','Rout'),(128,'startsWith','ThruHolePlated','Plated'),(129,'startsWith','ThruHoleNonPlated','Unplated'),(130,'startsWith','in5','IL5'),(131,'startsWith','in6','IL6'),(133,'matches','BSM','MaskTop'),(134,'matches','BSD','SilkTop'),(135,'matches','BSP','PastaTop'),(136,'matches','DIM','Outline'),(137,'matches','IB1','IL1'),(138,'matches','IL1','IL2'),(139,'matches','LS','Solderside'),(140,'matches','LSD','SilkBot'),(141,'matches','LSM','MaskBot'),(142,'matches','LSP','PastaBot'),(143,'matches','Bohren','Plated'),(144,'startsWith','BS_','Compside'),(145,'startsWith','BSM_','MaskTop'),(146,'startsWith','BSD_','SilkTop'),(147,'startsWith','BSP_','PastaTop'),(148,'startsWith','DIM_','Outline'),(149,'startsWith','IB1_','IL1'),(150,'startsWith','IL1_','IL2'),(151,'startsWith','LS_','Solderside'),(152,'startsWith','LSD_','SilkBot'),(153,'startsWith','LSM_','MaskBot'),(154,'startsWith','LSP_','PastaBot'),(155,'startsWith','Bohren_','Plated'),(157,'matches','l1i_film_gex','IL1'),(158,'matches','l2i_film_gex','IL2'),(172,'matches','_G2','IL2'),(187,'matches','gbl','Solderside'),(188,'matches','gts','MaskTop'),(189,'matches','gbs','MaskBot'),(190,'matches','drl','Plated'),(191,'matches','gdd','DrillMap'),(192,'matches','BoardOutline','Outline'),(194,'matches','ConductivePatternTop','Compside'),(195,'matches','ConductivePatternBottom','Solderside'),(196,'matches','SolderResistMaskTop','MaskTop'),(197,'matches','SolderResistMaskBottom','MaskBot'),(199,'matches','MarkingCompBottom','SilkBot'),(201,'matches','ThruHolePlated','Plated'),(203,'matches','MarkingCompTop','SilkTop'),(204,'matches','ThruMillNonPlated','Slot'),(208,'matches','GBO','SilkBot'),(209,'matches','_GD1','DrillMap'),(211,'matches','_GG1','Help'),(213,'matches','_GKO','Help'),(215,'matches','_GPT','PastaTop'),(219,'matches','_GTP','PastaTop'),(220,'matches','fach_gbr','Rout'),(221,'matches','BS','Solderside'),(222,'matches','B01','IL1'),(223,'matches','L01','IL2'),(224,'matches','ndk','Unplated'),(225,'matches','dk','Plated'),(226,'matches','LSMBS','MaskTop'),(227,'matches','outline','Outline'),(228,'matches','_G3','IL3'),(229,'matches','_G4','IL4'),(230,'matches','_G5','IL5'),(231,'matches','_G6','IL6'),(232,'matches','_G7','IL7'),(233,'matches','_DrillDrawing','DrillMap'),(237,'matches','_LayerMid-3','IL3'),(238,'matches','_LayerMid-4','IL4'),(239,'matches','_LayerMid-5','IL5'),(240,'matches','_LayerMid-6','IL6'),(241,'matches','_LayerMid-7','IL7'),(245,'matches','_PCB-info-mill','Rout'),(247,'matches','_PasteTop','PastaTop'),(248,'matches','SoldermaskBot','MaskBot'),(249,'matches','SoldermaskTop','MaskTop'),(250,'matches','NonPlated','Unplated'),(251,'matches','Plated','Plated'),(254,'matches','board','Outline'),(255,'matches','cribe-line','Score'),(256,'matches','drillplot','DrillMap'),(257,'matches','in1','IL1'),(258,'matches','in2','IL2'),(259,'matches','lbs','MaskBot'),(260,'matches','lls','MaskTop'),(261,'matches','panel','Pallet'),(262,'matches','pth','Plated'),(263,'matches','npth','Unplated'),(264,'matches','ls_gbr','Solderside'),(265,'matches','bs','Compside'),(266,'matches','bs_gbr','Compside'),(267,'matches','drillplot_gbr','DrillMap'),(268,'matches','BoardOutline_gex','Outline'),(269,'matches','ConductivePatternBottom_gex','Solderside'),(270,'matches','ConductivePatternTop_gex','Compside'),(271,'matches','MarkingCompTop_gex','SilkTop'),(274,'matches','SolderResistMaskBottom_gex','MaskBot'),(275,'matches','SolderResistMaskTop_gex','MaskTop'),(278,'matches','ThruMillNonPlated_gex','Slot'),(279,'matches','ThruHolePlated_ncd','Plated'),(281,'endsWith','_GTL','Compside'),(282,'endsWith','_GBL','Solderside'),(283,'endsWith','_GBS','MaskBot'),(284,'endsWith','_GTS','MaskTop'),(285,'endsWith','_GTP','PastaTop'),(286,'endsWith','_GM1','Outline'),(287,'endsWith','Plated_TXT','Plated'),(288,'endsWith','NonPlated_TXT','Unplated'),(289,'endsWith','_BS_GBR','Compside'),(290,'endsWith','_BS','Compside'),(291,'endsWith','_LS','Solderside'),(292,'endsWith','_LS_GBR','Solderside'),(293,'endsWith','_BSM_GBR','MaskTop'),(294,'endsWith','_BSM','MaskTop'),(309,'endsWith','_LSM','MaskBot'),(310,'endsWith','_LSM_GBR','MaskBot'),(311,'endsWith','_DK','Plated'),(312,'endsWith','_DK_SUM','Plated'),(315,'endsWith','_NDK_SUM','Unplated'),(316,'endsWith','_NDK','Unplated'),(317,'matches','BOARDOUTLINE_ART','Outline'),(319,'matches','_BOARDOUTLINE','Outline'),(326,'endsWith','_BOTTOM_ART','Solderside'),(327,'endsWith','_BOTTOM','Solderside'),(328,'endsWith','SOLDERMASK_BOTTOM_ART','MaskBot'),(329,'endsWith','SOLDERMASK_BOTTOM','MaskBot'),(334,'endsWith','SOLDERMASK_TOP_ART','MaskTop'),(335,'endsWith','SOLDERMASK_TOP','MaskTop'),(336,'endsWith','SOLDERPASTE_BOTTOM_ART','PastaBot'),(337,'endsWith','SOLDERPASTE_BOTTOM','PastaBot'),(338,'endsWith','SOLDERPASTE_TOP_ART','PastaTop'),(339,'endsWith','SOLDERPASTE_TOP','PastaTop'),(340,'endsWith','LAYER2_ART','IL1'),(341,'endsWith','_LAYER2','IL1'),(342,'endsWith','_LAYER3','IL2'),(343,'endsWith','_LAYER3_ART','IL2'),(344,'endsWith','_TOP_ART','Compside'),(345,'endsWith','_TOP','Compside'),(346,'endsWith','-np_DRL','Unplated'),(347,'endsWith','-np','Unplated'),(348,'endsWith','PCB_FABRICATIONDRAWING_ART','DrillMap'),(349,'endsWith','PCB_FABRICATIONDRAWING','DrillMap'),(350,'endsWith','_BOARDOUTLINE_ART','Outline'),(351,'endsWith','_BOARDOUTLINE','Outline'),(352,'endsWith','_c1','Compside'),(353,'endsWith','_c02','Solderside'),(354,'endsWith','_skp','SilkTop'),(355,'endsWith','_srp','MaskTop'),(356,'endsWith','_srs','MaskBot'),(357,'endsWith','_ssp','Outline'),(358,'endsWith','_NC_dimension','DrillMap'),(359,'endsWith','_NC_dimension_panel','Pallet'),(360,'endsWith','pth_txt','Plated'),(361,'endsWith','npth_txt','Unplated'),(362,'endsWith','_spp','PastaTop'),(363,'endsWith','_ndk_exc','Unplated'),(364,'endsWith','_dk_exc','Plated'),(366,'endsWith','-Drl','Plated'),(367,'endsWith','-MSKB_GBR','MaskBot'),(368,'endsWith','-MSKB','MaskBot'),(369,'endsWith','-MSKT','MaskTop'),(370,'endsWith','-MSKT_GBR','MaskTop'),(372,'endsWith','-SLKB_GBR','SilkBot'),(373,'endsWith','-SLKB','SilkBot'),(374,'endsWith','-SLKT_GBR','SilkTop'),(375,'endsWith','-SLKT','SilkTop'),(376,'endsWith','drl_out','Plated'),(377,'endsWith','_sps','PastaBot'),(379,'endsWith','_G2','IL2'),(380,'endsWith','_G1','IL1'),(381,'endsWith','_GD1','DrillMap'),(382,'endsWith','_GBP','PastaBot'),(383,'endsWith','_GBO','SilkBot'),(384,'endsWith','_OverlayBot','SilkBot'),(386,'endsWith','_GTO','SilkTop'),(387,'endsWith','_TXT','Plated'),(388,'endsWith','bs','Compside'),(389,'endsWith','_FR_gbr','Outline'),(390,'endsWith','_DR_gbr','DrillMap'),(391,'endsWith','_P2_gbr','SilkTop'),(392,'endsWith','_S2_gbr','MaskTop'),(393,'endsWith','_S1_gbr','MaskBot'),(394,'endsWith','_NC_drl','Plated'),(395,'startsWith','TopElec_ger','Compside'),(396,'startsWith','BottomElec_ger','Solderside'),(397,'startsWith','Elec2_ger','IL1'),(398,'startsWith','Elec3_ger','IL2'),(399,'startsWith','Elec30_ger','IL3'),(400,'startsWith','Elec31_ger','IL4'),(401,'startsWith','LSBS_ger','MaskTop'),(402,'startsWith','LSLS_ger','MaskBot'),(403,'startsWith','Drill_ndk_spl','Unplated'),(404,'startsWith','Drill_dk_spl','Plated'),(405,'startsWith','BDBS_ger','SilkTop'),(406,'endsWith','_GPT','PastaTop'),(407,'startsWith','_GPT','PastaTop'),(408,'endsWith','_GG1','Help'),(409,'endsWith','_GKO','Help'),(411,'endsWith','_A12','Plated'),(412,'startsWith','_A12','Plated'),(413,'endsWith','_LPB','Compside'),(414,'endsWith','_drp','Help'),(415,'endsWith','_bbm','Help'),(416,'endsWith','_hpg','Help'),(418,'endsWith','_GM5','Outline'),(419,'endsWith','_LP0','IL8'),(420,'endsWith','top_pho','Compside'),(421,'endsWith','bot_pho','Solderside'),(422,'endsWith','top-stop_pho','MaskTop'),(423,'endsWith','bot-paste_pho','PastaBot'),(424,'endsWith','bot-stop_pho','MaskBot'),(425,'endsWith','fach_gbr','Pallet'),(426,'endsWith','drill_drl_3','Plated'),(427,'endsWith','fach_gbr','Help'),(428,'endsWith','_BOTTOM_sol','Solderside'),(429,'endsWith','_TOP_cmp','Compside'),(430,'endsWith','_TOP_CSILK_neu_gbr','SilkTop'),(431,'endsWith','_dim_neu_gbr','Outline'),(432,'endsWith','_paste-top_ger','PastaTop'),(433,'endsWith','_stop-bot_sts','MaskBot'),(434,'endsWith','_stop-top_stc','MaskTop'),(435,'endsWith','_drd','Plated'),(436,'matches','_Signal_Top_gbr','Compside'),(437,'endsWith','_Signal_Bot_gbr','Solderside'),(438,'endsWith','_Signal_Top_gbr','Compside'),(439,'endsWith','_Signal_1_gbr','IL1'),(440,'endsWith','_Signal_2_gbr','IL2'),(441,'endsWith','_Drawing_1_gbr','Help'),(442,'endsWith','_Drillmap_1_gbr','Help'),(443,'endsWith','_Mechanical_1_gbr','Outline'),(446,'endsWith','_Mechanical_12_gbr','Help'),(447,'endsWith','_NPTH_Drill_gbr','Unplated'),(448,'endsWith','_Paste_Top_gbr','PastaTop'),(449,'endsWith','_Soldermask_Top_gbr','MaskTop'),(450,'endsWith','Paste_Top_gbr','PastaTop'),(451,'endsWith','_Paste_Bot_gbr','PastaBot'),(452,'endsWith','_Soldermask_Bot_gbr','MaskBot'),(453,'endsWith','_L2','IL1'),(454,'endsWith','_L3','IL2'),(455,'endsWith','_bot','Solderside'),(456,'endsWith','_bps','PastaBot'),(457,'endsWith','_bsk','Help'),(458,'endsWith','_oln','Outline'),(459,'endsWith','_slk','SilkTop'),(460,'endsWith','_smb','MaskBot'),(461,'endsWith','_smt','MaskTop'),(462,'endsWith','_tps','PastaTop'),(463,'endsWith','Bohren','Plated'),(464,'endsWith','_LÖTSTOPP-BS_PHO','MaskTop'),(465,'endsWith','Bohrfilm_gbr','Help'),(466,'endsWith','Dimension_gbr','Help'),(467,'endsWith','_B-SEITE_pho','Compside'),(468,'endsWith','_BOHRPLAN_pho','Help'),(469,'endsWith','_L-SEITE_pho','Solderside'),(470,'endsWith','_LAGE-02_pho','IL1'),(471,'endsWith','_LAGE-03_pho','IL2'),(472,'endsWith','_LAGE-04_pho','IL3'),(473,'endsWith','_LAGE-05_pho','IL4'),(474,'endsWith','_LÖTPASTE-BS_pho','PastaTop'),(475,'endsWith','_LÖTPASTE-LS_pho','PastaBot'),(476,'endsWith','_LÖTSTOPP-LS_pho','MaskBot'),(477,'endsWith','_BB_drl','Plated'),(478,'startsWith','Layer_01_Top_pho','Compside'),(479,'startsWith','Layer_02_pho','IL1'),(480,'startsWith','Layer_03_pho','IL2'),(481,'startsWith','Layer_04_pho','IL3'),(482,'startsWith','Layer_05_pho','IL4'),(483,'startsWith','Layer_06_Bottom_pho','Solderside'),(484,'startsWith','PasteMask_Bottom_pho','PastaBot'),(485,'startsWith','PasteMask_Top_pho','PastaTop'),(486,'startsWith','Soldermask_Bottom_pho','MaskBot'),(487,'startsWith','Soldermask_Top_pho','MaskTop'),(488,'startsWith','Drill_non-plated_drl','Unplated'),(489,'startsWith','Drill_plated_drl','Plated'),(490,'startsWith','Board_pho','Outline'),(491,'matches','top_paste','PastaTop'),(492,'matches','top_overlay','SilkTop'),(494,'matches','top_solder','MaskTop'),(495,'matches','top_layer','Compside'),(496,'matches','bottom_layer','Solderside'),(497,'matches','bottom_solder','MaskBot'),(498,'matches','bottom_overlay','SilkBot'),(499,'matches','bottom_paste','PastaBot'),(501,'endsWith','-BRD','Outline'),(502,'matches','-DRL','Plated'),(503,'matches','(Top)_gbr','Compside'),(504,'endsWith','(Bottom)_gbr','Solderside'),(505,'matches','ASYB_GBR','AssemblyBot'),(506,'matches','ASYT_GBR','AssemblyTop'),(507,'matches','BOT_GBR','Solderside'),(508,'matches','FAB_GBR','DrillMap'),(509,'matches','PAST_GBR','PastaTop'),(510,'matches','PD_GBR','Help'),(512,'matches','SKB_GBR','SilkBot'),(513,'matches','SKT_GBR','SilkTop'),(514,'matches','SMB_GBR','MaskBot'),(515,'matches','SMT_GBR','MaskTop'),(516,'matches','TOP_GBR','Compside'),(517,'endsWith','DRL','Plated'),(533,'endsWith','ASYB_GBR','AssemblyBot'),(534,'endsWith','ASYT_GBR','AssemblyTop'),(535,'endsWith','BOT_GBR','Solderside'),(536,'endsWith','FAB_GBR','DrillMap'),(537,'endsWith','PAST_GBR','PastaTop'),(538,'endsWith','PD_GBR','Help'),(539,'endsWith','SKB_GBR','SilkBot'),(540,'endsWith','SKT_GBR','SilkTop'),(541,'endsWith','SMB_GBR','MaskBot'),(542,'endsWith','SMT_GBR','MaskTop'),(543,'endsWith','TOP_GBR','Compside'),(544,'endsWith','TOP_gbx','Compside'),(545,'endsWith','TMK_gbx','MaskTop'),(546,'endsWith','OUTLINE_gbx','Outline'),(547,'endsWith','BPS_gbx','PastaBot'),(548,'endsWith','BOT_gbx','Solderside'),(549,'endsWith','BMK_gbx','MaskBot'),(550,'endsWith','_ASM_gbx','AssemblyTop'),(551,'endsWith','TOP_ASM_gbx','AssemblyTop'),(552,'endsWith','BOT_ASM_gbx','AssemblyBot');
/*!40000 ALTER TABLE `importauto` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `isocheck`
--

DROP TABLE IF EXISTS `isocheck`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `isocheck` (
  `cusid` int unsigned NOT NULL AUTO_INCREMENT,
  `reverse` tinyint(1) NOT NULL DEFAULT '0',
  `subclass` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`cusid`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `isocheck`
--

LOCK TABLES `isocheck` WRITE;
/*!40000 ALTER TABLE `isocheck` DISABLE KEYS */;
INSERT INTO `isocheck` VALUES (6,1,'inner-neg');
/*!40000 ALTER TABLE `isocheck` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `isotol`
--

DROP TABLE IF EXISTS `isotol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `isotol` (
  `idisotol` int unsigned NOT NULL AUTO_INCREMENT,
  `value` double NOT NULL DEFAULT '0',
  PRIMARY KEY (`idisotol`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `isotol`
--

LOCK TABLES `isotol` WRITE;
/*!40000 ALTER TABLE `isotol` DISABLE KEYS */;
INSERT INTO `isotol` VALUES (1,0.05),(2,0.0635),(3,0.1);
/*!40000 ALTER TABLE `isotol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `jobvars`
--

DROP TABLE IF EXISTS `jobvars`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `jobvars` (
  `idjobvar` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL DEFAULT '',
  `description` varchar(45) NOT NULL DEFAULT '',
  `widget` char(1) NOT NULL DEFAULT '',
  `type` char(1) NOT NULL DEFAULT '',
  PRIMARY KEY (`idjobvar`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=917 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jobvars`
--

LOCK TABLES `jobvars` WRITE;
/*!40000 ALTER TABLE `jobvars` DISABLE KEYS */;
INSERT INTO `jobvars` VALUES (1,'il_scl_x','Innerlayer X Scale','c','n'),(2,'il_scl_y','Innerlayer Y Scale','c','n'),(3,'mfr_logo','Manufacturer Logo','c','n'),(4,'datecode','Datecode','c','n'),(7,'buildup','Buildup Style','c','n'),(8,'panel_x','Panel Width','c','n'),(9,'panel_y','Panel Height','c','n'),(10,'pcb_thick','PCB Thickness','c','s'),(11,'pos_datecd','Datecode Position','c','s'),(12,'pos_mfrlogo','Logo Position','c','s'),(13,'board_type','No of Layers','c','s'),(14,'jobdate_in','Job Received Date','e','s'),(15,'cam_engineer','CAM Engineer','c','s'),(16,'board_finish','Board Finish','c','s'),(17,'finish_cu_ol','Base Copper Outerlayer','c','s'),(18,'finish_cu_il','Base Copper InnerLayer','c','s'),(19,'cu_inhole','Min Copper In Hole','c','n'),(20,'cktsArray','No of Circuits/Array','e','s'),(21,'buildtype','Buildup Type','c','s'),(22,'base_cu_ol','Base Copper OuterLayer','c','s'),(23,'ckts_per_panel','No.of Ckts/Panel','e','s'),(24,'end_cust_name','End Customer Name','e','n'),(25,'part_number','Part Number','e','s'),(26,'x_border','X Panel Border','e','n'),(27,'y_border','Y Panel Border','e','n'),(29,'isArray','Array/Single','e','s'),(30,'x_tool_loc','Tooling Hole loc X','e','s'),(31,'y_tool_loc','Tooling Hole loc Y','e','s'),(32,'x_g93','G93 Offset X','e','s'),(33,'y_g93','G93 Offset Y','e','s'),(34,'job_name','Job Name','e','s'),(35,'datecode_format','Date Code Format','c','s'),(36,'panel_format','Panel Format','c','n'),(37,'fach_code','Fach Number','e','n'),(38,'pcb_width_x','PCB Width','e','n'),(39,'pcb_width_y','PCB Length','e','n'),(40,'basemat','Base Material','c','n'),(41,'mat_thick','Material Thickness','c','n'),(42,'edgeplate','Edge Plating','c','n'),(43,'goldtab','Gold FIngers','c','n'),(44,'datecode','Current Date Code','e','n'),(45,'silkcount','Silk Layers','c','n'),(46,'pltholes','Plated through Holes.','c','n'),(47,'bluemask','Blue Mask required','c','n'),(48,'ullogo','UL logo?','c','n'),(49,'viafill','Via Filling??','c','n'),(50,'pcbrout','Mechanic:','c','n'),(51,'oletchcomp','Oversize outer layer:','e','n'),(52,'iletchcomp','Oversize inner layer:','e','n'),(53,'csink','Counter sink','c','n'),(54,'delformat','Delivary Format','c','n'),(55,'outmilltool','Outer Mill Tool Dia','c','n'),(56,'outerpolarity','Polarisation outer layer','c','n'),(57,'pilotholes','Pilot Holes Dia.','e','n'),(58,'innerpolarity','Polarisation inner layer:','c','n'),(59,'serialize','Serialization?','c','n'),(60,'part_number','Part Naumber','e','n'),(61,'x_border','X Panel Border','e','n'),(62,'y_border','Y Panel Border','e','n'),(63,'mci_number','MC Number','e','n'),(64,'panel_size','Panel Size','c','n'),(65,'subpanel','Subpanel Format','c','s'),(66,'eviafill','Epoxy Via Filler','c','n'),(67,'panel_x','Panel X','c','n'),(68,'panel_y','Panel Y','c','n'),(69,'coupon_type','Panel Coupons','c','n'),(70,'impec','Impedance EC Type','c','n'),(71,'holeqty','Array Holes - QTY','e','n'),(72,'fidqty','Fiducials  - QTY','e','n'),(73,'arrfidcudia','Fiducial Dia - Copper','e','n'),(74,'arrmskdia','Fiducail Dia - Mask','e','n'),(75,'mntholedia','Array Hole Dia','e','n'),(76,'bevangle','Bevel Angle','c','n'),(77,'bevval','Bevel Value','e','n'),(78,'joborder','Work Order','e','n'),(900,'core1','Core1','c','n'),(901,'core2','Core2','c','n'),(902,'core3','Core3','c','n'),(903,'core4','Core4','c','n'),(904,'core5','Core5','c','n'),(905,'core6','Core6','c','n'),(906,'core7','Core7','c','n'),(907,'core8','Core8','c','n'),(908,'incore','Inner Core Thickness','c','n'),(909,'ipcclass','IPC Class','c','n'),(910,'webthick','Score Residual Depth','c','n'),(911,'platetype','Plating Type','c','n'),(912,'scoreangle','Score Angle','c','n'),(913,'validcusnetlist','Valid Customer Netlist?','c','n'),(914,'pltnptlayer','Create a plated and nonplated','c','n'),(915,'arrangtools','Arrange Drills','c','n'),(916,'chkdrlqty','Check the drill quantities','c','n');
/*!40000 ALTER TABLE `jobvars` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lnamerule`
--

DROP TABLE IF EXISTS `lnamerule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lnamerule` (
  `idcustomer` int NOT NULL,
  `rule` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idcustomer`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lnamerule`
--

LOCK TABLES `lnamerule` WRITE;
/*!40000 ALTER TABLE `lnamerule` DISABLE KEYS */;
INSERT INTO `lnamerule` VALUES (3,'jobname'),(9,'none'),(13,'none');
/*!40000 ALTER TABLE `lnamerule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `master`
--

DROP TABLE IF EXISTS `master`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `master` (
  `jobname` varchar(45) NOT NULL,
  `top` datetime DEFAULT NULL,
  `bot` datetime DEFAULT NULL,
  `engineer` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`jobname`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `master`
--

LOCK TABLES `master` WRITE;
/*!40000 ALTER TABLE `master` DISABLE KEYS */;
/*!40000 ALTER TABLE `master` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `master_netlist`
--

DROP TABLE IF EXISTS `master_netlist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `master_netlist` (
  `idmaster_netlist` int NOT NULL AUTO_INCREMENT,
  `jobname` varchar(45) DEFAULT NULL,
  `type` varchar(45) DEFAULT NULL,
  `engineer` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idmaster_netlist`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `master_netlist`
--

LOCK TABLES `master_netlist` WRITE;
/*!40000 ALTER TABLE `master_netlist` DISABLE KEYS */;
/*!40000 ALTER TABLE `master_netlist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `netdata`
--

DROP TABLE IF EXISTS `netdata`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `netdata` (
  `idnetdata` int NOT NULL,
  `nType` varchar(1) DEFAULT NULL,
  `nFile` varchar(45) DEFAULT NULL,
  `nTime` varchar(45) DEFAULT NULL,
  `nEng` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idnetdata`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `netdata`
--

LOCK TABLES `netdata` WRITE;
/*!40000 ALTER TABLE `netdata` DISABLE KEYS */;
/*!40000 ALTER TABLE `netdata` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `netlist`
--

DROP TABLE IF EXISTS `netlist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `netlist` (
  `idnetlist` int NOT NULL AUTO_INCREMENT,
  `nType` varchar(1) DEFAULT NULL,
  `netFile` varchar(45) DEFAULT NULL,
  `netTime` varchar(45) DEFAULT NULL,
  `netEng` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idnetlist`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `netlist`
--

LOCK TABLES `netlist` WRITE;
/*!40000 ALTER TABLE `netlist` DISABLE KEYS */;
/*!40000 ALTER TABLE `netlist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `patmatch`
--

DROP TABLE IF EXISTS `patmatch`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `patmatch` (
  `idpatMatch` int NOT NULL,
  `name` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idpatMatch`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `patmatch`
--

LOCK TABLES `patmatch` WRITE;
/*!40000 ALTER TABLE `patmatch` DISABLE KEYS */;
INSERT INTO `patmatch` VALUES (1,'matches'),(2,'endsWith'),(3,'startsWith');
/*!40000 ALTER TABLE `patmatch` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pcb_thick`
--

DROP TABLE IF EXISTS `pcb_thick`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pcb_thick` (
  `idpcb_thick` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idpcb_thick`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pcb_thick`
--

LOCK TABLES `pcb_thick` WRITE;
/*!40000 ALTER TABLE `pcb_thick` DISABLE KEYS */;
/*!40000 ALTER TABLE `pcb_thick` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pos_datecd`
--

DROP TABLE IF EXISTS `pos_datecd`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pos_datecd` (
  `idpos_datecd` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idpos_datecd`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pos_datecd`
--

LOCK TABLES `pos_datecd` WRITE;
/*!40000 ALTER TABLE `pos_datecd` DISABLE KEYS */;
INSERT INTO `pos_datecd` VALUES (1,'Mask-Top'),(2,'Mask-Bot'),(3,'Silk-Top'),(4,'Silk-Bot'),(5,'Layer-Top'),(6,'Layer-Bot');
/*!40000 ALTER TABLE `pos_datecd` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pos_mfrlogo`
--

DROP TABLE IF EXISTS `pos_mfrlogo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pos_mfrlogo` (
  `idpos_mfrlogo` int unsigned NOT NULL AUTO_INCREMENT,
  `value` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idpos_mfrlogo`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pos_mfrlogo`
--

LOCK TABLES `pos_mfrlogo` WRITE;
/*!40000 ALTER TABLE `pos_mfrlogo` DISABLE KEYS */;
INSERT INTO `pos_mfrlogo` VALUES (1,'Mask-Top'),(2,'Mask-Bot'),(3,'Silk-Top'),(4,'Silk-Bot'),(5,'Layer-Top'),(6,'Layer-Bot');
/*!40000 ALTER TABLE `pos_mfrlogo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `process`
--

DROP TABLE IF EXISTS `process`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `process` (
  `idprocess` int unsigned NOT NULL AUTO_INCREMENT,
  `process` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idprocess`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `process`
--

LOCK TABLES `process` WRITE;
/*!40000 ALTER TABLE `process` DISABLE KEYS */;
INSERT INTO `process` VALUES (1,'pre-cam'),(2,'cam'),(3,'et'),(4,'quality'),(5,'rework'),(6,'quote'),(7,'validation'),(8,'aoidata'),(9,'conversion'),(10,'Pre-Engineering'),(11,'Methods'),(12,'CAM Checklist'),(13,'Outsourced Cam '),(14,'Traded');
/*!40000 ALTER TABLE `process` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `qccheck`
--

DROP TABLE IF EXISTS `qccheck`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `qccheck` (
  `idqccheck` int NOT NULL,
  `description` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idqccheck`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qccheck`
--

LOCK TABLES `qccheck` WRITE;
/*!40000 ALTER TABLE `qccheck` DISABLE KEYS */;
INSERT INTO `qccheck` VALUES (1,'Layername Check'),(2,'Annularring Check'),(3,'NPTH Analysis'),(4,'Rout Analysis'),(5,'Spacing Check'),(6,'Trackwidth Check'),(7,'Score Check'),(8,'Logo/Date code Check');
/*!40000 ALTER TABLE `qccheck` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `qcchecks`
--

DROP TABLE IF EXISTS `qcchecks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `qcchecks` (
  `idqcchecks` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL DEFAULT '',
  `customer` int unsigned NOT NULL DEFAULT '0',
  `scriptname` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idqcchecks`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qcchecks`
--

LOCK TABLES `qcchecks` WRITE;
/*!40000 ALTER TABLE `qcchecks` DISABLE KEYS */;
INSERT INTO `qcchecks` VALUES (1,'Check Origin',0,'consona.genaral.cam.joborigin.joborigin');
/*!40000 ALTER TABLE `qcchecks` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `qcstatus`
--

DROP TABLE IF EXISTS `qcstatus`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `qcstatus` (
  `idqcstatus` int unsigned NOT NULL DEFAULT '0',
  `name` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idqcstatus`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `qcstatus`
--

LOCK TABLES `qcstatus` WRITE;
/*!40000 ALTER TABLE `qcstatus` DISABLE KEYS */;
INSERT INTO `qcstatus` VALUES (0,'process'),(1,'done'),(2,'error'),(3,'review');
/*!40000 ALTER TABLE `qcstatus` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reports`
--

DROP TABLE IF EXISTS `reports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reports` (
  `idreports` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idreports`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reports`
--

LOCK TABLES `reports` WRITE;
/*!40000 ALTER TABLE `reports` DISABLE KEYS */;
INSERT INTO `reports` VALUES (1,'feedback'),(2,'observation'),(3,'checklist');
/*!40000 ALTER TABLE `reports` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `scripts`
--

DROP TABLE IF EXISTS `scripts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `scripts` (
  `idscripts` int unsigned NOT NULL AUTO_INCREMENT,
  `name` text NOT NULL,
  `type` varchar(4) NOT NULL DEFAULT '',
  `cusid` int NOT NULL DEFAULT '0',
  `description` varchar(80) NOT NULL DEFAULT '',
  `Details` varchar(45) NOT NULL DEFAULT '',
  `proc` varchar(45) NOT NULL DEFAULT '',
  `jar` longtext,
  `path` longtext,
  `state` tinyint DEFAULT '1',
  `lastmod` date NOT NULL DEFAULT '0000-00-00',
  PRIMARY KEY (`idscripts`)
) ENGINE=InnoDB AUTO_INCREMENT=781 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `scripts`
--

LOCK TABLES `scripts` WRITE;
/*!40000 ALTER TABLE `scripts` DISABLE KEYS */;
INSERT INTO `scripts` VALUES (1,'ramaer.objAtrclean','java',1,'Object Attribute Clean','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(4,'consona.genaral.buildQc.buildQc','java',-1,'','','','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(5,'consona.genaral.buildValid.buildValid','java',-1,'','','','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(6,'smartdrl.exe','exe',3,'Drill Tool Manager','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(7,'consona.genaral.emailView.emailView','java',-1,'','','','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(8,'general.etchcomp','java',0,'Etch Compensation Tool','','M','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(10,'consona.gpv.et.atgdirCreate.atgdirCreate','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(11,'consona.gpv.et.cleanText.cleanText','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(12,'consona.gpv.et.createMask.createMask','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(13,'consona.gpv.et.copyNewmask.copyNewmask','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(14,'consona.gpv.et.checkFlash.checkFlash','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(15,'consona.gpv.et.expandObjects.expandObjects','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(16,'consona.gpv.et.jobNetlist.jobNetlist','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(17,'consona.gpv.et.expandTrueobject.expandTrueobject','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(18,'consona.gpv.et.chkOpencontour.chkOpencontour','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(19,'consona.gpv.et.createTestpoint.createTestpoint','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(20,'consona.gpv.et.testOutput.testOutput','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(21,'consona.gpv.et.setInfo.setInfo','java',4,'','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(22,'impedance.impedance','java',2,'Impedance Coupon Designer','','C','no','X:/Ucam/Setups/stdlibs/class/',0,'0000-00-00'),(25,'ramaer.copperArea','java',1,'Copper Area Find','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(29,'multicircuits.cam.cuBalance','java',2,'Multi-CuBalTest','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(30,'general.deleteOutobj','java',0,'Delete Object Outside the Outline','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(31,'general.invalidArcs','java',0,'Invalid Arc Check','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(32,'genaral.selectDoubles','java',0,'Select Double pads','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(33,'general.netRef','java',0,'Netreferance','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(34,'general.padRigistration','java',0,'Padrigistration','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(35,'general.drillOptimise','java',0,'Drill Optimisation','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(36,'multicircuits.outLine','java',2,'Outline Layer Create','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(37,'general.saveOri','java',0,'Save Ori','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(38,'general.setJobname','java',0,'Set Name in Onupdrawing','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(39,'general.setOrigin','java',0,'Set Origin','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(40,'multicircuits.silkNeg','java',2,'SilkNeg','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(41,'general.outputExtgerber','java',0,'274X Output','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(42,'ramaer.copperCount','java',-1,'Copper Count','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(43,'general.setAlias','java',0,'Set Alias Name','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(45,'multicircuits.ex2EditR11','java',2,'Ex2 Output File Edit','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(46,'general.drillTool','java',0,'Drill Tool Manager','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(47,'general.exportAlias','java',0,'Export Alias Name DATABASE','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(48,'multicircuits.cam.drillEditv11','java',2,'Drill Tool Edit','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(49,'multicircuits.ipcCouponTest','java',2,'IPC Coupon Edit-OLD','','C','no','X:/Ucam/Setups/stdlibs/class/',0,'0000-00-00'),(50,'vps.referentie','java',3,'Referentie Layer Generation','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(51,'vps.npCreate','java',3,'NPTH Layer Generation','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(53,'ramaer.cam.plotParameter','java',0,'Plotparameter','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(54,'general.addMarking','java',0,'Datecode And Logo','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(55,'general.nonFuncpad','java',0,'Non-Functional Pad Delete','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(56,'multicircuits.lastDrill','java',2,'Snowmen Hit Editing','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(57,'multicircuits.drillToolfile','java',2,'Drill Tool File','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(58,'multicircuits.copperArea','java',2,'Copper Area Text Edit','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(59,'multicircuits.copyFab','java',2,'Faboutline Copy To Mask','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(60,'qc.ecCheck','java',0,'EC Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(61,'online.qccheck','java',0,'Quality Check','','M','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(62,'qc.originCheck','java',0,'Origin Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(63,'qc.drlOptimCheck','java',0,'Drill Optimisation Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(64,'qc.ExtgerberOutputCheck','java',0,'274x-Gerber Output Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(65,'qc.fabInmaskCheck','java',2,'Faboutline dia. and outline in Mask Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(66,'qc.markingCheck','java',0,'Markings Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(67,'qc.panelCheck','java',0,'Panel Size and No.of Ckts/Panel Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(68,'ramaer.layerRename','java',1,'Drill Layer Renaming','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(69,'qc.firstHoleCheck','java',2,'First Hole Location,Customer Name,Part No.and Job Name Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(70,'qc.bluePrintCheck','java',2,'Blueprint Dimensions Entry Check','','q','no','X:/Ucam/Setups/stdlibs/class/',0,'0000-00-00'),(71,'qc.drlMaskClrCheck','java',0,'Mask Clearance for drill Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(74,'qc.prfValidation','java',1,'PRF File Validation','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(75,'ramaer.ritLayerCreate','java',1,'Rit Layer Template Creation','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(76,'general.tearDrop','java',0,'TearDrop','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(77,'ggp.specFile','java',6,'End Customer Specification','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(78,'ggp.negLayNetCompare','java',6,'Negitive Layer NetCompare','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(79,'multicircuits.addPtx','java',2,'Add PTX holes','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(80,'multicircuits.scoreSheet','java',2,'Scoresheet Template Creation','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(81,'general.attribute','java',1,'Attribute Manager','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(82,'general.drillMap','java',0,'Drill Map Generation','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(83,'ggp.ggpScoreSheet','java',6,'GGP Score Layer Generation','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(84,'genaral.arrayHandling','java',2,'ARRAY HANDLING','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(85,'qc.minTrack','java',0,'Minimum Line Width Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(86,'general.routRetractAttr','java',0,'Outer Rout Retraction Attribute','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(87,'multicircuits.ipcAttribute','java',2,'IPC Coupon Attributes','','C','no','X:/Ucam/Setups/stdlibs/class/',0,'0000-00-00'),(88,'ramaer.peelRoutMod','java',1,'Peelable rout Output','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(89,'ramaer.outputCompare','java',1,'Output Files Compare','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(90,'general.npthAnalyze','java',0,'NPTH Analysis','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(91,'et.deleteLayer','java',-1,'Delete Unwanted Layers(ET)','','','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(92,'et.etNeglayer','java',-1,'Reverse & Negative Layer Editing(ET)','','','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(93,'et.etRename','java',-1,'Renaming of Layers(ET)','','','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(94,'et.addPanleDrill','java',-1,'Add Panel Drill(ET)','','','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(95,'multilayer.addSuffix','java',7,'Add Layer Suffix(ET)','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(96,'et.etSave','java',-1,'ET Job Save','','','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(97,'ramaer.cam.pngSnap11','java',1,'PNG Snap','ramaer.pngSnap','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(98,'vps.cam.enigArea','java',3,'Surface Finish Area','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(100,'rinde.schliffAttribute','java',8,'Schliff Coupon Attribute','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(102,'rinde.drillRoutMod','java',8,'Drill-Rout Modification for Output','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(104,'general.editZip','java',0,'Edit Zip Tool','','M','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(105,'rinde.reNameOutputFile','java',8,'Output (.SM3) File Re-Name','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(106,'rinde.createRit','java',8,'Rit Layer Create','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(107,'ftp.ftp','java',0,'FTP Upload','','M','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(109,'rinde.einzelNutzen','java',8,'Einzel Nutzen Create','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(110,'rinde.setLayThick','java',8,'Set Layer Thickness','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(111,'rinde.rindeDrlMap','java',8,'Rinde Drill Map','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(112,'rinde.scoreCouponCheck','java',8,'Schaliff Coupon Check with Score','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(113,'general.contourization','java',0,'Contourization','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(114,'genaral.solderDam','java',0,'Solder Dam Check','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(115,'rinde.Bohrprotokoll','java',8,'Bohrprotokoll','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(116,'multicircuits.drillFilm','java',2,'Drill Film Generation','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(117,'multicircuits.enigArea','java',2,'Enig Area','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(118,'general.triangle','java',0,'Trigonometric Functions','','M','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(119,'multicircuits.Scorepdfmerge','java',2,'Score Sheet Pdf Merge','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(120,'multicircuits.cam.smartTrueetchTest','java',2,'Smart TrueEtch','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(121,'vps.vpsDrillmap','java',3,'DrillMap Tek - New','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(122,'general.sliverRepair','java',0,'Sliver Check','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(123,'multicircuits.varRead','java',2,'Variables Import','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(124,'multicircuits.prepanel','java',2,'Panelization.','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(126,'multicircuits.beta.ipcCouponEditNew','java',2,'IPC Coupon Edit','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(127,'vps.stencilPre','java',3,'Stencil Preparation.','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(128,'vps.eurocktstencil','java',3,'Eurocircuit Stencil','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(129,'qc.arrayFidHoleCheck','java',0,'ArrayFiducial Qty Check','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(130,'genaral.genaral.layerRenameModule','java',-1,'LayerRename Module.','','M','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(132,'genaral.smartcompare','java',0,'Image Verification Tool','','M','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(133,'multicircuits.cam.PanelSave','java',2,'MC Panel Job Save','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(134,'multicircuits.cam.PanelDatum','java',2,'Add Panel Datum Points','','C','no','X:/Ucam/Setups/stdlibs/class/',0,'0000-00-00'),(135,'multicircuits.qc.QpanelDatum','java',2,'QC- Panel Dataum Check','','q','no','X:/Ucam/Setups/stdlibs/class/',0,'0000-00-00'),(136,'vps.cam.SpeedyFiduVic().doIt()','java',3,'Speedy Fiducals add.','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(137,'ramaer.cam.saveUtest','java',1,'Utest Job save','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(138,'cam.blindCpos','java',1,'Cpos Attribute Patcher','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(139,'ramaer.cam.plotParameter','java',0,'Ramaer Plot Parameter.','','M','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(140,'ramaer.cam.tekLayer','java',1,'Ramaer Tek Layer','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(141,'genaral.smartZip','java',1,'Ramaer Editzip + FTP Upload','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(142,'ramaer.cam.bofLayer','java',1,'Ramaer BOF layer.','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(143,'genaral.netVerify','java',0,'Netlist Integrity Check.','','M','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(144,'vps.et.delUnwanted','java',3,'ET - Job CleanUp.','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(145,'vps.et.panelClean','java',3,'ET - Panel Clean','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(146,'vps.et.deleteSpeedy','java',3,'ET - Delete Outside.','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(147,'vps.et.renameRout','java',3,'ET-  Clean Rout','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(148,'vps.et.copyNpth','java',3,'ET - Copy NPTH','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(149,'vps.et.saveetJob','java',0,'ET - Save ET Job','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(150,'ramaer.et.etRename','java',1,'Layer Renaming.','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(151,'ramaer.et.etPitch','java',1,'SMD Pitch Analysis','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(152,'ramaer.et.etTestpoint','java',1,'Test Point preparation','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(153,'ramaer.et.netsCheck','java',1,'Testable Net Check','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(154,'ramaer.et.netsCheck','java',3,'Testable Net Check','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(155,'ramaer.et.ipc356Out','java',1,'IPC356 Output','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(156,'ramaer.et.tpReport','java',1,'Testpoint Report','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(157,'multicircuits.cam.buttonCuarea','java',2,'Button Copper Area','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(158,'multicircuits.cam.silkclipTenthole','java',2,'Silk clip for Tented Holes.','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(159,'genaral.saveDrill','java',0,'Netverify: Save Drill befor Expand.','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(160,'multicircuits.cam.mutliimpedance','java',2,'New Impedance Coupon Genarator','','C','no','X:/Ucam/Setups/stdlibs/class/',0,'0000-00-00'),(161,'genaral.layerRenameModule','java',0,'Smart Analyzer','','M','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(166,'multicircuits.cam.ipcAttribute','java',2,'Multicircuits - IPC Attributes.','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(167,'multicircuits.cam.addPtxv11','java',2,'Multicircuits - PTX Add','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(169,'genaral.selectDoubles','java',0,'Double/Embedded Pads Selection','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(170,'genaral.smartZip','java',0,'SMARTZip','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(171,'genaral.drillDrc','java',0,'Double/Embedded Pads Selection - New','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(172,'ramaer.cam.arrayattribute','java',1,'Array Count Update.','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(173,'ramaer.cam.drillatrribute','java',1,'Drill Attribute Patcher','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(174,'genaral.plotParameter','java',0,'NEW PLOT PARAMETER TEST','','B','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(175,'ramaer.cam.dtmslotUpdate','java',1,'SLOT ATTRIBUTES','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(176,'ramaer.et.etPindamagecheck','java',1,'Pin Damage Check','','E','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(177,'ramaer.cam.radiuscheck','java',1,'Rout Radius Check','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(178,'multicircuits.beta.drillManage','java',2,'Drill Manager','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'2019-05-15'),(179,'multicircuits.cam.iDesign','java',2,'Impedance iDesign','-','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(180,'vaas.cam.VaasPlotFile','java',13,'Plot File','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(181,'vaas.cam.vaasDrillmap','java',13,'DrillMap','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(182,'vaas.cam.vaas274x','java',13,'274X Output','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(183,'vaas.cam.vaasExtralayers','java',13,'Extra Layers','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(184,'vaas.cam.vaasPrepanel','java',13,'Pre Panel Edits','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(185,'ramaer.cam.depthAtrribute','java',1,'Depth Attribute','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(186,'vaas.cam.vaasplatesubclass','java',13,'Subclass Update','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(187,'vaas.cam.vaascamerahole','java',13,'Add Camera Hole','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(188,'vaas.cam.vaasImportbp','java',13,'Import BP layer','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(189,'genaral.roundoffdia','java',0,'Drill Round-off','','G','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(190,'ggp.cam.routAttribute','java',15,'Rout Attributes','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(191,'ggp.cam.postEdit','java',15,'GGP: Post Panel Edits','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(192,'ggp.cam.setzpos','java',15,'Z-Position set','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(193,'ggp.cam.ggpBplay','java',15,'DrillMap','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(194,'ggp.cam.drilltoolManager','java',15,'GGP-DrillTool Manager','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(195,'ggp.cam.ggpPrepanel','java',15,'GGP Pre-Panel ','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(197,'ggp.cam.arrayCopperadd','java',15,'GGP Copper Balencing','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(198,'ggp.cam.panelSave','java',15,'GGP Panel Save','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(199,'pwt.pwtPrepanel','java',9,'PWT Prepanel','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(200,'pwt.bbtSave','java',9,'PWT BBT Save','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(201,'pwt.haslAttr','java',9,'PWT HASL Attribute Add','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(202,'pwt.pnlSave','java',9,'PWT Panel Save','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(203,'pwt.pwtDrillmap','java',9,'PWT DrillMap','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(204,'pwt.thickAdd','java',9,'PWT Thickness Add','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(205,'pwt.setpanelloc','java',9,'PWT Origin Move','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(206,'pwt.arrayCopperadd','java',9,'PWT Copper Balancing','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(207,'pwt.CreateScorelayer','java',9,'PWT Create Score Layer','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(208,'pwt.CreatePanelScoreLayers','java',9,'PWT Panel Score Layer','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(209,'ggp.cam.ggpEtchcoupon','java',15,'GGP ETCH Coupon','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(210,'pwt.pwtsmartZip','java',9,'PWT ZIP Maker','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(211,'pwt.oriJob','java',9,'PWT ORI job Save','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(212,'qc.nptcopperCheck','java',0,'Copper Pads Check for NPTH','','q','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(213,'vaas.cam.etjobsave','java',13,'Vaas-ETjob Save','','C','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(500,'multicircuits.beta.drillManage','java',0,'MC-DrillManage- BETA','','B','no','X:/Ucam/Setups/stdlibs/class/',1,'0000-00-00'),(600,'NEW_JOB.vhs','vhs',17,'CREATE NEW JOB','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(601,'DISPLAY CUSTOMER SPECS.vhs','vhs',17,'OPENS THE CUSTOMER SPECS DIRECTORY','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(602,'tool-open-odb.vhs','vhs',17,'OPENS ODB IMPORT FUNCTION','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(603,'tool-open-smartstart.vhs','vhs',17,'OPENS SMARTSTART FUNCTION','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(604,'tool-add-layer-alias.vhs','vhs',17,'COPIES ALL CUSTOMER NAMES TO THE ALIAS FIELD','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(605,'DonutConversion.vhs','vhs',17,'CONVERT DONUT APERTURES TO ROUNDS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(606,'renamelayers.vhs','vhs',17,'ADD TOOLNUMBER_ PREFIX ON ALL LAYERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(607,'DISPLAY GC-CAM.vhs','vhs',17,'LAUNCHES GC-CAM ','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(608,'DISPLAY CUSTOMER SELECTOR.vhs','vhs',17,'SALES GENERAL SPEC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(609,'Reset.vhs','vhs',17,'DESELECT ALL AND TURN OFF ALL LAYERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(610,'tool-create-outline.vhs','vhs',17,'CREATE EMPTY OUTLINE LAYER IN STACKUP','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(611,'tool-create-npth.vhs','vhs',17,'CREATES EMPTY NPTH LAYER IN LAYER STACKUP','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(612,'tool-add-npth-apename.vhs','vhs',17,'ADDS \"NPTH\"  TO ALL APERTURES ON NPTH DRILL','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(613,'tool-add-copper-build-thickness.vhs','vhs',17,'SCRIPT CHANGES COPPER WEIGHTS AND PCB THICKNESS OF STACKUP BY CHOICE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(614,'tool-create-help-layer.vhs','vhs',17,'CREATES A HELP LAYER FOR PANELISATION PURPOSES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(615,'tool-check-apertures-less-than-1mil.vhs','vhs',17,'SELECTS ANY APERTURES ON ALL LAYERS LESS THAN 1MIL','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(616,'tool-select-outside-features.vhs','vhs',17,'SELECTS FEATURES ON OR OUTSIDE OUTLINE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(617,'REMOVE_REVERSE_APERTURES.vhs','vhs',17,'SCRIPT TO ELIMINATE REVERSE APERTURES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(618,'DISPLAY IMPEDANCE JOBS.vhs','vhs',17,'IMPEDANCE COUPONS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(619,'tool-remove-inner-nfp.vhs','vhs',17,'REMOVES INNER NON FUNCTIONAL PADS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(620,'tool-create-extra-drills.vhs','vhs',17,'SCRIPT TO CREATE EXTRA DRILL LAYERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(621,'tool-create-extra-layers.vhs','vhs',17,'CREATES EXTRA LAYERS IN STACK SUCH AS FOR CARBON AND PEELABLE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(622,'tool-create-score.vhs','vhs',17,'CREATE SCORE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(623,'GSPK-drc-drill-overlap.vhs','vhs',17,'LAUNCH DRILL OVERLAP DRC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(624,'GSPK-drc-register-pads.vhs','vhs',17,'LAUNCH REGISTER PADS DRC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(625,'tool-drillsort-round-reorder.vhs','vhs',17,'ROUNDS CUSTOMER SIZES TO 2 DECIMAL PLACES AND REORDERS SMALLEST TO LARGEST','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(626,'tool-remove-drill-attributes.vhs','vhs',17,'REMOVES ALL DRILL ATTRIBUTES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(627,'tool-open-drilltoolmanager.vhs','vhs',17,'LAUNCHES DRILLTOOLMANAGER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(628,'tool-dimension-symbol-dwg.vhs','vhs',17,'DIMENSION SYMBOL DWG &  RENAME SCRIPT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(629,'tool-create-goldmasks.vhs','vhs',17,'CREATES EMPTY GOLDMASKS IN STACK','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(630,'tool-large-plated-hole-maker.vhs','vhs',17,'CREATES LARGE SPIRAL PLATED HOLES WITH 2NDSTAGEPTH ATTRIBUTE ','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(631,'GSPK-drc-copper-to-edge.vhs','vhs',17,'LAUNCH COPPER TO EDGE DRC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(632,'GSPK-drc-npth-non-functional-pads.vhs','vhs',17,'LAUNCH NPTH NFP DRC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(633,'GSPK-drc-aring-clearance.vhs','vhs',17,'A/RING AND INNER CLEARANCE DRC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(634,'GSPK-drc-npth-copper-proximity.vhs','vhs',17,'LAUNCH COPPER TO NPTH PROXIMITY DRC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(635,'tool-attribute-add.vhs','vhs',17,'ADDS SPECIFIC ATTRIBUTES TO SELECTED FEATURES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(636,'DISPLAY COUNTERSINK CALCULATOR.vhs','vhs',17,'OPENS SPREADSHEET C/SINK CALCULATOR','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(637,'attribute-checker.vhs','vhs',17,'ATTRIBUTE CHECKER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(638,'GSPK-drc-copper-1oz-finished.vhs','vhs',17,'RUN 1oz FINISHED COPPER DRC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(639,'GSPK-drc-copper-2oz-finished.vhs','vhs',17,'RUN 2oz FINISHED COPPER DRC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(640,'GSPK-drc-copper-3oz-finished.vhs','vhs',17,'RUN 3oz FINISHED COPPER DRC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(641,'Aspect-Ratio-Check.vhs','vhs',17,'CALCULATES ASPECT RATIO','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(642,'tool-rebuild-soldermask.vhs','vhs',17,'REBUILD SOLDERMASK WITH A UNIFORM VALUE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(643,'tool-view-masks.vhs','vhs',17,'VIEW CORRESPONDING COPPER MASK AND DRILL LAYERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(644,'GSPK-drc-soldermask-green.vhs','vhs',17,'RUN SOLDERMASK DRC GREEN RESIST','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(645,'GSPK-drc-soldermask-other.vhs','vhs',17,'RUN SOLDERMASK DRC BLACK & WHITE RESIST','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/DRC/',1,'0000-00-00'),(646,'Plug-Via-Layers-Creation-Script.vhs','vhs',17,'CREATES VIA PLUG AND VIA EXPOSE LAYERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(647,'ImmersionFinishAddDrillToMaskLayers.vhs','vhs',17,'ADDS PADS FOR VIA HOLES 0.2mm SMALLER THAN DRILLS TO SOLDERMASKS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(648,'tool-detect-silk-widths.vhs','vhs',17,'SELECTS APERTURES LESS THAN 6 MIL','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(649,'tool-ident-clip.vhs','vhs',17,'CLIPS IDENTS USING SOLDERMASK','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(650,'tool-ident-check.vhs','vhs',17,'COMPARES CLIPPED IDENT TO ORIGINAL','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(651,'New-InkjetLayerCreationNoDate.vhs','vhs',17,'INKJET CREATION WITHOUT LOGO - CREATES MAP AND INKJET LAYER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(652,'New-InkjetLayerCreationWithDate.vhs','vhs',17,'INKJET CREATION WITH DATECODE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(653,'New-InkjetLayerCreationWithDate_artronics.vhs','vhs',17,'INKJET CREATION WITH DATECODE WITHOUT GSK LOGO - USE FOR ARTRONICS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(654,'New-IS410-ML-DateOnCopper.vhs','vhs',17,'ADD IS410 UL on M/L PCBs (Copper only)','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(655,'New-DateOnCopperOrMask.vhs','vhs',17,'GSPK UL on Copper or Mask','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(656,'tool-create-rout.vhs','vhs',17,'CREATE EMPTY ROUT LAYER IN STACKUP','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(657,'tool-routpips-central-std-rect.vhs','vhs',17,'CREATES STD ROUT WITH BLIPS FOR RECTANGLE PCB','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(658,'entry-exit-new.vhs','vhs',17,'ADD ENTRY &  EXIT HOLES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(659,'renumberdrillapertures.vhs','vhs',17,'RENUMBERS DRILL&  ROUT APERTURES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(660,'tool_large_hole_maker.vhs','vhs',17,'CREATES LARGE HOLES WITH SPIRALS WITH COMPENSATION RIGHT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(661,'tool-rout-to-dust.vhs','vhs',17,'CREATES RECT AREA BY DRAG AND WILL FILL POLYGON AND ATTRIBUTE WITH SCRAP','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(662,'DISPLAY ATTRIBUTES &  NOTES.vhs','vhs',17,'DISPLAYS DRILL &  ROUT ATTRIBUTE VALUES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(663,'create-drill-checklayer.vhs','vhs',17,'CREATE DRILL CHECKLAYER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(664,'tool-clean-mb.vhs','vhs',17,'REMOVES SMALL THIEVING AND REORDERS M/B ROUT - FOR USE WITH GSPK M/B ONLY','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(665,'tool-dimension-mb.vhs','vhs',17,'CREATE A DIMENSION DWG FOR GSPK MOTHERBOARDS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(666,'tool-delete-netref-layers.vhs','vhs',17,'DELETES THE NETLIST LAYERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(667,'tool-add-scrapattribute-to-grind.vhs','vhs',17,'ADDS THE SCRAP ATTRIBUTE TO ANY GRIND APERTURES ON THE ROUT LAYER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(668,'BB-BoardSnapshot.vhs','vhs',17,'CREATE SNAPSHOT LAYER &  DWG','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(669,'tool-create-dummy-capper-layers.vhs','vhs',17,'CREATES DUMMY LAYERS IN THE LAYER STACKUP FOR CAPPING BUILDS ONLY','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(670,'tool-compo-singles.vhs','vhs',17,'CREATES ROUT COMPO LAYER BEFORE PANELPLUS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(671,'BB-Venting.vhs','vhs',17,'ADDS VENTING','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(672,'BB-Score-Venting.vhs','vhs',17,'ADDS VENTING FOR SCORING','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(673,'Choice-Venting.vhs','vhs',17,'ADDS CHOICE VENTING','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(674,'tool-add-mb-thieving.vhs','vhs',17,'ENSURE OUTLINE HAS CIRCUIT AND M/B OUTLINES AND IS EXPANDED','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(675,'DRILL-COUNT.vhs','vhs',17,'HOLE COUNT CHECK','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(676,'gspk-post-panel-plus.vhs','vhs',17,'RUNS SCRIPT TO CHECK CRITICAL FEATURES & ADJUST PANEL FEATURES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(677,'BB-DistortInners.vhs','vhs',17,'SCALE INNER LAYERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(678,'Inner CU Area.vhs','vhs',17,'ADDS THE COPPER AREA TO PLATED INNER LAYERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(679,'tool-scale-buried-via-drills.vhs','vhs',17,'SCALE TO MATCH INNERS - USE ON 4 LAYER CORE ONLY','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(680,'create-blind&buried-checklayers.vhs','vhs',17,'CREATES A CHECKLAYER FOR THE SELECTED DRILL LAYER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(681,'BB-REMOVE-HASL-SLOTS.vhs','vhs',17,'REMOVES THE HASL SLOTS FOR NON HASL JOBS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(682,'tool-create-compo.vhs','vhs',17,'CREATES ROUT COMPO LAYER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(683,'Inkjet-Rotate-Mirror-Output.vhs','vhs',17,'INKJET OUTPUT  - OUTPUTS GBX FILES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(684,'DISPLAY INKJET.vhs','vhs',17,'OPENS THE INKJET NETWORK FOLDER TO PLACE DATA IN','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(685,'tool-open-autodrill.vhs','vhs',17,'OPEN AUTODRILL','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(686,'tool-import-drill-rout-by-selection.vhs','vhs',17,'IMPORT DRILL/ROUT/SFT FOR COMPARISON','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(687,'tool-import-drill-rout-by-selection-blind.vhs','vhs',17,'IMPORTS BLIND AND BURIED VIA DRILLS FOR CHECKING','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(688,'DSP.vhs','vhs',17,'CREATES DSP TEXT FILE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(689,'tool-import-dk-drill-rout.vhs','vhs',17,'IMPORT DRILL/ROUT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(690,'NEWEF2.vhs','vhs',17,'ADDS ETCH FACTOR LAYER BY LAYER AND CREATED ETCH FACTOR REPORT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(691,'output plots.vhs','vhs',17,'OUTPUT PLOTS FOR GSPK EIA PLOTTER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(692,'DISPLAY ETCH COMP RULES.vhs','vhs',17,'DISPLAYS THE ETCH COMPENSATION RULES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(693,'DISPLAY PLOT QUEUE.vhs','vhs',17,'OPENS THE PLOT Q SOFTWARE - BB ENGINEERS ONLY','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(694,'output plots fuji.vhs','vhs',17,'OUTPUT PLOTS FUJI','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(695,'DISPLAY LARGE FORMAT PLOT DIRECTORY.vhs','vhs',17,'OPENS THE DIRECTORY FOR THE LARGE FORMAT PLOTTER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(696,'BB-ATG-Probe-UcamX.vhs','vhs',17,'ATG OUTPUT FOR SINGLE CIRCUIT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(697,'tool-atg-panel.vhs','vhs',17,'ATG OUTPUT FOR PANELS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(698,'Speedy.vhs','vhs',17,'SPEEDY OUTPUT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(699,'tool-view-testpoints.vhs','vhs',17,'DISPLAY TESTPOINTS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(700,'tool-remove-testpoint-layers.vhs','vhs',17,'REMOVE TEST POINT LAYERS FROM STACKUP','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(701,'etest_step.vhs','vhs',17,'CREATES A TEXT FILE FOR STEP INFO TO BE POPULATED','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(702,'DK-etestprep-UcamX.vhs','vhs',17,'DK ETEST IMS ONLY (SPEEDY)','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(703,'tool-test-points-smaller-than-2mil.vhs','vhs',17,'DISPLAYS ERRONEOUS TESTPOINTS 2MIL AND SMALLER ON THE TESTPOINT LAYERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(704,'tool-atg-china.vhs','vhs',17,'ATG OUTPUT FOR CHINESE GENESIS DATA','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(705,'tool-aoi-camtek.vhs','vhs',17,'CAMTEK AOI OUTPUT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(706,'tool-camtek-aoi-china.vhs','vhs',17,'CAMTEK AOI DATA FOR GENESIS CHINA BASED DATA ONLY','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(707,'DISPLAY SPC.vhs','vhs',17,'OPENS THE SPC FORM TO IMPORT XRAY DATA & CALC SCALE FACTORS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(708,'GUVY-DSP.vhs','vhs',17,'CREATES GUVY DSP TEXT FILE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(709,'NEW_SCALE_CALCULATOR.vhs','vhs',17,'CALCULATOR TO ESTABLISH NEW INNER SCALE FACTORS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(710,'SURFACE FINISH AREA CALC.vhs','vhs',17,'CALCULATES AREA BASED ON PANEL JOB SOLDERMASKS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(711,'GSPK_NEW_SCALE.vhs','vhs',17,'SCALE ALL LAYERS EXCEPT INNERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(712,'tool-flatten.vhs','vhs',17,'FLATTEN M/B','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(713,'PrintDrawingsToPDF.vhs','vhs',17,'OUTPUTS DWGS TO PDF','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(714,'Drawing-Numbering.vhs','vhs',17,'FOR MANUAL ADDITION OF NUMBERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(715,'DISPLAY PRODUCTION DWGS.vhs','vhs',17,'OPENS THE PRODUCTION DETAILS DIRECTORY','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(716,'output customer gerbers.vhs','vhs',17,'OUTPUTS EXPANDED RS274X GERBERS AND ZIPS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(717,'tool-create-pastes.vhs','vhs',17,'CREATE PASTES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(718,'output customer pdf.vhs','vhs',17,'OUTPUT CUSTOMER PDF','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(719,'REVERSE_DISTORT_INNERS.vhs','vhs',17,'UNDO INNER SCALE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(720,'DISPLAY ARCAM.vhs','vhs',17,'OPEN ARCAM','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(721,'DISPLAY SCALING RECORD.vhs','vhs',17,'SCALE RECORDS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(722,'CHINA_DISPLAY_CUSTOMER_SPECS.vhs','vhs',17,'OPENS THE CUSTOMER SPECS DIRECTORY','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(723,'DISPLAY MODE WEBSITE.vhs','vhs',17,'LAUNCHES MODE LIGHTING WEBSITE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(724,'DISPLAY GSPK TWITTER.vhs','vhs',17,'LAUNCH GSPK TWITTER PAGE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(725,'DISPLAY HOLIDAY SHEET.vhs','vhs',17,'PWD=1972','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(726,'DISPLAY TRADED INSPECTION REPORT.vhs','vhs',17,'THIS REPORT TO BE INCLUDED IN ZIP FILE SENT TO OFFSHORE SITE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(727,'DISPLAY SAGE.vhs','vhs',17,'SAGE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(728,'DISPLAY UCAM INSTALLATION.vhs','vhs',17,'UCAM INSTALL','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(729,'DISPLAY EXAMINE DIFFERENCE.vhs','vhs',17,'COMPARE FILES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(730,'DISPLAY VENTEC.vhs','vhs',17,'LAUNCHES VENTEC WEBSITE FOR REFERENCE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(731,'DISPLAY ROGERS WEBSITE.vhs','vhs',17,'LAUNCHES ROGERS WEBSITE FOR REFERENCE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(732,'DISPLAY IMPEDANCE INTRODUCTION.vhs','vhs',17,'OPENS CITS INFORMATION','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(733,'DISPLAY OPEN REMOTE DESKTOP.vhs','vhs',17,'OPENS RDP  TO i8 FOR POLAR SOFTWARE PWD=etNQ0xL@eg$C','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(734,'IMPEDANCE_IMPORT.vhs','vhs',17,'IMPORT IMPEDANCE COUPON','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(735,'DISPLAY IMPEDANCE COUPON GENERATION HELP.vhs','vhs',17,'OPENS HELP DOCUMENT ON IMPEDANCE COUPON GENERATION','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(736,'DISPLAY CITS FILES DIRECTORY.vhs','vhs',17,'OPENS THE DIRECTORY WHERE CITS FILES SHOULD BE COPIED TO','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(737,'DISPLAY IMPEDANCE COUPONS.vhs','vhs',17,'IMPEDANCE COUPON TEMPLATES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(738,'DISPLAY TEST CAPABILITIES.vhs','vhs',17,'OPENS GSPK E/TEST CAPABILITIES DOCUMENT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(739,'DISPLAY GENESIS DIRECTORY.vhs','vhs',17,'OPENS DIRECTORY CONTAINING GENESIS BACKUPS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(740,'DISPLAY OPEN WORD.vhs','vhs',17,'OPEN MICROSOFT WORD','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(741,'DISPLAY UCAM TRAINING MATRIX.vhs','vhs',17,'DISPLAYS THE UCAM TRAINING MATRIX','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(742,'GSPK-drc-copper-to-score.vhs','vhs',17,'LAUNCH DRC COPPER TO SCORE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(743,'tool-remove_s.vhs','vhs',17,'Removes _S suffix from all layers','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(744,'tool-reorder-aper-number.vhs','vhs',17,'renumbers all apertures starting at 1','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(745,'Drill Aperture Size Sort.vhs','vhs',17,'REORDERS DRILL APERTURES FROM SMALLEST TO LARGEST ON SELECTED LAYER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(746,'tool-create-depthrout.vhs','vhs',17,'Creates Depthrout layers in the stackup','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(747,'tool-create-countersink.vhs','vhs',17,'Creates Countersink layers in the stackup','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(748,'tool-create-counterbore.vhs','vhs',17,'Creates Counterbore layers in the stackup','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(749,'tool-create-chamfer.vhs','vhs',17,'Creates Chamfer layers in the stackup','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(750,'tool-create-routb4etch.vhs','vhs',17,'Creates Routb4etch layers in the stackup','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(751,'create-flex-drill-layers.vhs','vhs',17,'Creates Drill/Rout layers for flex jobs in the stackup','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(752,'tool-insert-flex-code.vhs','vhs',17,'Inserts drilled text on the chosen layer','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(753,'tool-create-camera-alignment-aperture.vhs','vhs',17,'Creates camera alignment pads on chosen layer','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(754,'tool-create-button.vhs','vhs',17,'CREATE BUTTON PLATE LAYERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(755,'button_cu_area.vhs','vhs',17,'CALCULATES AND ADDS THE BUTTON PLATE AREA','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(756,'DISPLAY HEAVY COPPER INFO.vhs','vhs',17,'DISPLAYES PDF DOCUMENT ON HEAVY COPPER DESIGN RULES ETC','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(757,'tool-create-peelable.vhs','vhs',17,'CREATE PEELABLE MASKS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(758,'tool-create-resinviadrill.vhs','vhs',17,'CREATES AN EMPTY LAYER TO PLACE RESINFILLEDVIASON','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(759,'DISPLAY RESINFILL NOTES.vhs','vhs',17,'RESINFILL NOTES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(760,'outputbuttonplateandresinfill.vhs','vhs',17,'RESINFILL PLOTS OUTPUT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(761,'DISPLAY SEQUENTIAL BONDING ROUTES.vhs','vhs',17,'DISPLAYS INNER SEQUENTIAL BONDING ROUTE EXAMPLE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(762,'tool-scale-blindtop-vias.vhs','vhs',17,'SCALES BLINDTOP VIAS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(763,'tool-scale-blindbot-vias.vhs','vhs',17,'SCALE BLINDBOT VIA DRILL','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(764,'setzero_to_bottom_left.vhs','vhs',17,'SET ZERO TO BOTTOM LEFT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(765,'change to traded symbols.vhs','vhs',17,'CHANGES THE SYMBOLS TO BE SHAPES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(766,'change to production symbols.vhs','vhs',17,'CHANGES SYMBOLS TO BE NUMBERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(767,'traded-logos.vhs','vhs',17,'ADDS LOGOS TO SILK','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(768,'create-score-layer.vhs','vhs',17,'CREATE SCORE LAYER','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(769,'tool-traded-rout-creation.vhs','vhs',17,'CREATE ROUT FROM OUTLINE & COMPENSATE','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(770,'TRADED-MB-ROUT.vhs','vhs',17,'TRADED M/B ROUT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(771,'TRADED-REMOVE-MB-HATCH.vhs','vhs',17,'TRADED REMOVE M/B HATCH','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(772,'ARTRONICS_INKJET.vhs','vhs',17,'ARTRONICS INKJET','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(773,'DISPLAY SUBCONTRACT PLATING DOCUMENT.vhs','vhs',17,'OPENS THE SUBCONTRACT PLATING DOCUMENT','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(774,'DISPLAY SPEEDY.vhs','vhs',17,'OPENS SPEEDY FILE DIRECTORY','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(775,'DISPLAY INKJET REWORK.vhs','vhs',17,'OPENS THE INKJET NETWORK FOLDER TO PLACE REWORK INKJET DATA IN','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(776,'DISPLAY OPEN QUOTE LOG.vhs','vhs',17,'OPEN QUOTE LOG','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(777,'ARTRONICS_REWORK_JOB.vhs','vhs',17,'CREATE INKJET REWORK JOB','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(778,'ARTRONICS_REWORK_PART2.vhs','vhs',17,'CREATE MAP & POSITIONERS','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(779,'new-score.vhs','vhs',17,'CREATE SCORING DWG','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00'),(780,'MIVA_LAUNCHER.vhs','vhs',17,'OUTPUT MIVA FILES','','C','no','X:/Ucam/Setups/Config/gspk/cfg/SCRIPTS/',1,'0000-00-00');
/*!40000 ALTER TABLE `scripts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sedb`
--

DROP TABLE IF EXISTS `sedb`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sedb` (
  `job` varchar(45) NOT NULL,
  `customer` varchar(75) DEFAULT NULL,
  PRIMARY KEY (`job`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sedb`
--

LOCK TABLES `sedb` WRITE;
/*!40000 ALTER TABLE `sedb` DISABLE KEYS */;
/*!40000 ALTER TABLE `sedb` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `servers`
--

DROP TABLE IF EXISTS `servers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `servers` (
  `host` varchar(45) NOT NULL DEFAULT '',
  `hostname` varchar(45) NOT NULL DEFAULT '',
  `name` varchar(45) NOT NULL DEFAULT '',
  `user` varchar(45) NOT NULL DEFAULT '',
  `password` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`host`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `servers`
--

LOCK TABLES `servers` WRITE;
/*!40000 ALTER TABLE `servers` DISABLE KEYS */;
INSERT INTO `servers` VALUES ('10.102.0.14','cimnet-apps','AutomationServer','','');
/*!40000 ALTER TABLE `servers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `smartdrc`
--

DROP TABLE IF EXISTS `smartdrc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `smartdrc` (
  `idsmartdrc` int NOT NULL,
  `param` varchar(45) DEFAULT NULL,
  `description` varchar(45) DEFAULT NULL,
  `drcType` varchar(45) DEFAULT NULL,
  `drcParam` varchar(45) DEFAULT NULL,
  `drcValue` varchar(45) DEFAULT NULL,
  `subclass` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idsmartdrc`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `smartdrc`
--

LOCK TABLES `smartdrc` WRITE;
/*!40000 ALTER TABLE `smartdrc` DISABLE KEYS */;
INSERT INTO `smartdrc` VALUES (1,'MinTrack','Minimum Track','LAYER','drc_lmtt','drc_lmtf','mixed-top,mixed-bot'),(2,'Isolation','Isolation Clearance',NULL,NULL,NULL,NULL),(3,'Spacing','Spacing','LAYER','drc_lppt','drc_lppf,drc_lptf,drc_lttf','mixed-top,mixed-bot'),(4,'AnnularRing','Annular Ring',NULL,NULL,NULL,NULL),(5,'RoutToCopper','Rout to Copper',NULL,NULL,NULL,NULL),(6,'ScoreToCopper','Score To Copper',NULL,NULL,NULL,NULL),(7,'MaskClearance','Mask Clearance',NULL,NULL,NULL,NULL),(8,'MaskDam','Mask Dam',NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `smartdrc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stddrltol`
--

DROP TABLE IF EXISTS `stddrltol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stddrltol` (
  `cusid` int unsigned NOT NULL DEFAULT '0',
  `ptol+` double NOT NULL DEFAULT '0',
  `ptol-` double NOT NULL DEFAULT '0',
  `ntol+` double NOT NULL DEFAULT '0',
  `ntol-` double NOT NULL DEFAULT '0',
  PRIMARY KEY (`cusid`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stddrltol`
--

LOCK TABLES `stddrltol` WRITE;
/*!40000 ALTER TABLE `stddrltol` DISABLE KEYS */;
INSERT INTO `stddrltol` VALUES (3,0.1,0.1,0.05,0.05),(5,0.1,0.1,0.05,0.05),(8,0.1,0.1,0.05,0.05);
/*!40000 ALTER TABLE `stddrltol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subclass`
--

DROP TABLE IF EXISTS `subclass`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `subclass` (
  `subclass` varchar(45) NOT NULL,
  `layClass` varchar(45) NOT NULL,
  PRIMARY KEY (`subclass`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subclass`
--

LOCK TABLES `subclass` WRITE;
/*!40000 ALTER TABLE `subclass` DISABLE KEYS */;
INSERT INTO `subclass` VALUES ('comp','outer'),('cu-ats','outer'),('hp1mixed','inner'),('hp1power','inner'),('hp1signal','inner'),('inner','inner'),('mixed','inner'),('mixed-bot','outer'),('mixed-top','outer'),('nocopper','inner'),('outer','outer'),('plane_b','inner'),('plane_t','inner'),('power','inner'),('power-bot','outer'),('power-top','outer'),('signal','inner'),('signal-bot','outer'),('signal-top','outer'),('signal_b','inner'),('signal_t','inner'),('solder','outer');
/*!40000 ALTER TABLE `subclass` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subpanel`
--

DROP TABLE IF EXISTS `subpanel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `subpanel` (
  `idsubpanel` int NOT NULL,
  `value` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idsubpanel`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subpanel`
--

LOCK TABLES `subpanel` WRITE;
/*!40000 ALTER TABLE `subpanel` DISABLE KEYS */;
INSERT INTO `subpanel` VALUES (1,'Array'),(2,'Single');
/*!40000 ALTER TABLE `subpanel` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subproc`
--

DROP TABLE IF EXISTS `subproc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `subproc` (
  `idsubproc` int unsigned NOT NULL AUTO_INCREMENT,
  `subproc` varchar(45) DEFAULT NULL,
  `subprocDesc` varchar(45) NOT NULL DEFAULT '',
  `customer` int unsigned NOT NULL DEFAULT '0',
  PRIMARY KEY (`idsubproc`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=76 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subproc`
--

LOCK TABLES `subproc` WRITE;
/*!40000 ALTER TABLE `subproc` DISABLE KEYS */;
INSERT INTO `subproc` VALUES (1,'array','Array Requirements',0),(2,'blindburried','Blind/Burried Technology',0),(3,'datapackage','Datapackage preparation for completed jobs.',0),(4,'dotfilm','Dot Film Genaration',0),(5,'drill','Drill Layer genaration guidelines',0),(6,'edgeplating','Edge Plating requirements',0),(7,'generalediting','Genaral Guidelines',0),(8,'goldplating','Gold Plating requirements',0),(9,'innerlayeredits','Innerlayer editing Guidelines.',0),(10,'jobupload','Upload Completed jobs to customer',0),(11,'legend','Silkscreen requirements',0),(12,'markings','Logo/Datecode & special logo requirements.',0),(13,'mask','Soldermask editing guidelines.',0),(14,'ncoutputs','NC Drill/ Rout Outputs',0),(15,'oneupdwg','Mechanical/Drill Master/Drill drawing prepara',0),(16,'outerlayeredits','Outerlayer guidelines',0),(17,'paneldrawings','Panel form drawings like vscoring etc.',0),(18,'panelisation','Panelization process.',0),(19,'peelmask','Peelable Mask requirements',0),(20,'postpanel','Post Panelisation edits.',0),(21,'precam','Pre-CAM Activities.',0),(22,'prepaneledits','Pre Panel edits.',0),(23,'punchfilm','Punch Film preparation',0),(24,'route','Route Profile genaration.',0),(25,'secondarymask','Secondary Mask Genaration.',0),(26,'singleside','Single side editing guidelines.',0),(27,'viaplug','Via Plug requirements.',0),(28,'vscore','V-scoring guidelines.',0),(29,'et','Electrical Test requirements.',0),(30,'copperthieving','Venting/Copper Thiveing process',0),(31,'viafill','Conductive Via Fill Procedures.',0),(32,'quality','Quality Checks',0),(33,'validate','Validations Process.',0),(34,'rework','Ramaer Rework Checks',1),(35,'aoi','Outputs for AOI',0),(36,'postpanelblind','Blind Post Panel edits',6),(37,'carbon','Carbon Printing',0),(38,'padinVia','BGA/Pad in Via Technology.',0),(39,'defectreview','Customer Compliant Review',0),(40,'depthbevel','Depth Bevelling',0),(41,'burriedOneup','Burried Technology',0),(42,'plotfilm','Plot Film',0),(43,'Outputs','Outputs',0),(44,'Pre-Engineering','Pre-Engineering Actvities.',0);
/*!40000 ALTER TABLE `subproc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `test`
--

DROP TABLE IF EXISTS `test`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `test` (
  `name` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `test`
--

LOCK TABLES `test` WRITE;
/*!40000 ALTER TABLE `test` DISABLE KEYS */;
INSERT INTO `test` VALUES ('HDS');
/*!40000 ALTER TABLE `test` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `trueetch`
--

DROP TABLE IF EXISTS `trueetch`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `trueetch` (
  `idtrueetch` int NOT NULL,
  `baseclad` varchar(5) DEFAULT NULL,
  `offStat` varchar(45) DEFAULT NULL,
  `pinhole` varchar(45) DEFAULT NULL,
  `peelable` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idtrueetch`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `trueetch`
--

LOCK TABLES `trueetch` WRITE;
/*!40000 ALTER TABLE `trueetch` DISABLE KEYS */;
INSERT INTO `trueetch` VALUES (1,'0.5','Hoz copper - mils.db','2.3','2.3'),(2,'1.0','1oz copper - mils.db','2.8','2.8'),(3,'2.0','2oz copper - mils.db','3.8','3.8'),(4,'3.0','3oz copper - mils.db','4.8','4.8'),(5,'4.0','4oz copper - mils.db','5.8','5.8'),(7,'0.25','Qoz copper - mils.db','1.8','1.8');
/*!40000 ALTER TABLE `trueetch` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ucamlicserv`
--

DROP TABLE IF EXISTS `ucamlicserv`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ucamlicserv` (
  `iducamver` int unsigned NOT NULL AUTO_INCREMENT,
  `server` varchar(45) NOT NULL DEFAULT '',
  `vpn_user` varchar(45) NOT NULL DEFAULT '',
  `vpn_pwd` varchar(45) NOT NULL DEFAULT '',
  `vpn_profile` varchar(45) NOT NULL DEFAULT '',
  `stat` int DEFAULT '1',
  PRIMARY KEY (`iducamver`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ucamlicserv`
--

LOCK TABLES `ucamlicserv` WRITE;
/*!40000 ALTER TABLE `ucamlicserv` DISABLE KEYS */;
INSERT INTO `ucamlicserv` VALUES (2,'WS01DT004PRD','Null','Null','Null',1),(3,'WS01DT008PRD','Null','Null','Null',1),(4,'mysdt-101224ET','Null','Null','Null',0),(5,'ramaer','Null','Null','Null',0),(6,'multicircuits','Null','Null','Null',1),(8,'multilayer','','','',0),(9,'Genaral','','','',0),(10,'den0026','','','',0),(11,'WS01DT031PRD','','','',1),(12,'WS01DT033PRD','','','',1);
/*!40000 ALTER TABLE `ucamlicserv` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ucamver`
--

DROP TABLE IF EXISTS `ucamver`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ucamver` (
  `iducamver` int unsigned NOT NULL AUTO_INCREMENT,
  `version` varchar(45) NOT NULL DEFAULT '',
  `stat` int DEFAULT '1',
  PRIMARY KEY (`iducamver`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ucamver`
--

LOCK TABLES `ucamver` WRITE;
/*!40000 ALTER TABLE `ucamver` DISABLE KEYS */;
INSERT INTO `ucamver` VALUES (10,'Ucam84',1),(14,'Ucam924',1),(17,'Ucam101',1),(18,'Ucam119',1),(19,'Ucam92',0),(20,'Ucam1019',1),(21,'Ucam1018',0),(22,'UcamX2016',1),(23,'UcamXPP4',0),(24,'UcamX2017',1),(25,'Ucam102',1);
/*!40000 ALTER TABLE `ucamver` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `updated`
--

DROP TABLE IF EXISTS `updated`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `updated` (
  `idupdated` int NOT NULL,
  `jobname` varchar(45) DEFAULT NULL,
  `top` datetime DEFAULT NULL,
  `bot` datetime DEFAULT NULL,
  `engineer` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idupdated`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `updated`
--

LOCK TABLES `updated` WRITE;
/*!40000 ALTER TABLE `updated` DISABLE KEYS */;
/*!40000 ALTER TABLE `updated` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `idusers` int unsigned NOT NULL DEFAULT '0',
  `name` varchar(45) NOT NULL DEFAULT '',
  `wlogin` varchar(45) NOT NULL DEFAULT '',
  `email` varchar(45) NOT NULL DEFAULT '',
  `mobile` int unsigned NOT NULL DEFAULT '0',
  `bday` date NOT NULL DEFAULT '0000-00-00',
  `sex` varchar(45) NOT NULL DEFAULT '',
  `address` text NOT NULL,
  `role` varchar(45) NOT NULL DEFAULT '',
  `dept` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idusers`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `widgets`
--

DROP TABLE IF EXISTS `widgets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `widgets` (
  `idwidgets` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL DEFAULT '',
  PRIMARY KEY (`idwidgets`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `widgets`
--

LOCK TABLES `widgets` WRITE;
/*!40000 ALTER TABLE `widgets` DISABLE KEYS */;
INSERT INTO `widgets` VALUES (1,'label'),(2,'entrybox'),(3,'combobox'),(4,'checkbox');
/*!40000 ALTER TABLE `widgets` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-03 13:25:24
