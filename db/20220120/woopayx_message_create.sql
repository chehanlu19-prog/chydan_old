CREATE DATABASE  IF NOT EXISTS `woopayx_message` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `woopayx_message`;
-- MySQL dump 10.13  Distrib 8.0.19, for Win64 (x86_64)
--
-- Host: 47.103.34.255    Database: woopayx_message
-- ------------------------------------------------------
-- Server version	8.0.27


--
-- Table structure for table `data_rule`
--

DROP TABLE IF EXISTS `data_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `data_rule` (
  `data_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据规则编号',
  `data_rule_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据规则名称',
  `data_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '1' COMMENT '数据类型:0-JSON 1-String',
  `judge_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '判定成功的方式: 0-通讯 1-返回值',
  `resp_data_key` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '应答数据key',
  `resp_data_value` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '应答数据值, 当应答数据key对应的value相等时判断为成功',
  `meta_data` json DEFAULT NULL COMMENT '自定义数据',
  PRIMARY KEY (`data_rule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='数据规则';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `data_rule`
--

--
-- Table structure for table `encrypt_rule`
--

DROP TABLE IF EXISTS `encrypt_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `encrypt_rule` (
  `encrypt_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '加密规则编号',
  `encrypt_rule_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `encrypt_column` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '加密的字段名，数据格式为JSON时，必须指定',
  `decrypt_column` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '解密的字段名，数据格式为JSON时，必须指定',
  `encrypt_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '加密类型：0-无加密 1-BASE64 2-AES 3-RSA',
  `meta_data` json DEFAULT NULL COMMENT '自定义数据',
  PRIMARY KEY (`encrypt_rule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='加密规则';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `encrypt_rule`
--


--
-- Table structure for table `message_event`
--

DROP TABLE IF EXISTS `message_event`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message_event` (
  `event_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '事件编号',
  `event_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '事件名称',
  `event_description` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '事件描述',
  `encrypt_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '加密规则编号',
  `sign_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '签名规则编号',
  `retry_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '重试规则编号',
  `data_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据规则编号',
  `route_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '路由规则编号',
  `template_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '短信模板编号,发送短信时必输',
  `meta_data` json DEFAULT NULL COMMENT '自定义数据',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`event_id`),
  KEY `fk_message_event_encrypt_rule_idx` (`encrypt_rule_id`),
  KEY `fk_message_event_sign_rule1_idx` (`sign_rule_id`),
  KEY `fk_message_event_retry_rule1_idx` (`retry_rule_id`),
  KEY `fk_message_event_data_rule1_idx` (`data_rule_id`),
  KEY `fk_message_event_route_rule1_idx` (`route_rule_id`),
  KEY `fk_message_event_sms_template1_idx` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='消息事件';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message_event`
--


--
-- Table structure for table `notify_log`
--

DROP TABLE IF EXISTS `notify_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notify_log` (
  `log_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '日志编号',
  `task_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务编号',
  `event_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '事件编号',
  `notify_addr` varchar(256) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '通知目标地址',
  `req_content` varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '请求内容',
  `resp_content` varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '应答内容',
  `destination` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `notify_date` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '通知日期yyyyMMdd',
  `notify_time` varchar(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '通知时间HHmmss',
  `result` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '通知结果: I-通知中 S-通知成功 F-通知失败',
  `msg` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '通知结果描述',
  `meta_data` json DEFAULT NULL,
  `created_time` datetime NOT NULL COMMENT '创建时间',
  `updated_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`log_id`),
  KEY `fk_notify_log_notify_task1_idx` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='消息事件通知记录';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notify_log`
--

--
-- Table structure for table `notify_task`
--

DROP TABLE IF EXISTS `notify_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notify_task` (
  `task_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务编号',
  `event_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '事件编号',
  `task_param` json DEFAULT NULL COMMENT '任务参数',
  `content` varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '事件内容',
  `destination` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务目标',
  `result` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '任务执行结果: A-未执行, B-执行中,C-通知失败, D-通知成功，E-回写业务系统失败，F-任务完成，G-等待下次通知',
  `msg` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '任务结果描述',
  `send_cnt` int DEFAULT NULL,
  `next_notify_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '下次通知时间',
  `meta_data` json DEFAULT NULL,
  `created_time` datetime NOT NULL,
  `updated_time` datetime NOT NULL,
  PRIMARY KEY (`task_id`),
  KEY `fk_notify_task_message_event1_idx` (`event_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='消息事件通知任务';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notify_task`
--


--
-- Table structure for table `retry_rule`
--

DROP TABLE IF EXISTS `retry_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `retry_rule` (
  `retry_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '重试规则编号',
  `retry_rule_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '重试规则名称',
  `is_retry` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '重试规则:N-不重试 A-固定间隔重试(指定重试次数上限及固定间隔时间) B-指定间隔重试(重试规则1,2,6,12,30) C-设置间隔公式(重试规则2^x*n, x为重试次数, n为间隔时间)',
  `retry_upper_limit` int DEFAULT NULL COMMENT '重试次数上限',
  `retry_rule` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '重试规则',
  `meta_data` json DEFAULT NULL COMMENT '自定义数据',
  PRIMARY KEY (`retry_rule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='重试规则';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `retry_rule`
--


--
-- Table structure for table `route_rule`
--

DROP TABLE IF EXISTS `route_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `route_rule` (
  `route_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '路由规则编号',
  `route_rule_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '路由规则名称',
  `route_component` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '路由组件：HTTP-http/https  EMAIL-邮件  SMS-短信 WPA-微信公众号 WMP-微信小程序',
  `route_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '路由类型：S-静态地址 D-动态地址',
  `route_destination` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '路由目标地址，静态路由时必输',
  `meta_data` json DEFAULT NULL,
  PRIMARY KEY (`route_rule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='路由规则';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `route_rule`
--


--
-- Table structure for table `sign_rule`
--

DROP TABLE IF EXISTS `sign_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sign_rule` (
  `sign_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '签名规则编号',
  `sign_rule_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '签名规则名称',
  `sign_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '签名类型：1-MD5无密钥 2-MD5有密钥 3-RSA',
  `sign_rule` char(1) COLLATE utf8mb4_general_ci NOT NULL COMMENT '签名规则：0-请求参数和响应参数都不签名 1-对请求和响应参数都签名 2-只对请求参数签名  3-只对响应参数签名',
  `order_rule` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '排序规则： 0-根据:key1=value1&key2=value2...进行报文排序  1-key1value1key2value2...进行报文排序',
  `sign_column` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '传输签名使用的字段名，默认为sign',
  `sign_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '签名密钥,当密钥值需要放入签名串中使用时，需要指定字段key',
  `meta_data` json DEFAULT NULL COMMENT '自定义字段',
  PRIMARY KEY (`sign_rule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='签名规则';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sign_rule`
--


--
-- Table structure for table `sms_template`
--

DROP TABLE IF EXISTS `sms_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sms_template` (
  `template_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据规则编号',
  `template_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据规则名称',
  `template_content` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '模板内容',
  `meta_data` json DEFAULT NULL COMMENT '自定义数据',
  PRIMARY KEY (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='短信模板';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sms_template`
--


-- Dump completed on 2022-01-18 14:32:14
