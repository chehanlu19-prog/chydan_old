--
-- woopayx_message 数据库
--
-- 消息中心
CREATE DATABASE  IF NOT EXISTS `woopayx_message` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `woopayx_message`;

--
-- Table structure for table `data_rule`
--

DROP TABLE IF EXISTS `woopayx_message`.`data_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx_message`.`data_rule` (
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

DROP TABLE IF EXISTS `woopayx_message`.`encrypt_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx_message`.`encrypt_rule` (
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

DROP TABLE IF EXISTS `woopayx_message`.`message_event`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx_message`.`message_event` (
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

DROP TABLE IF EXISTS `woopayx_message`.`notify_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx_message`.`notify_log` (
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

DROP TABLE IF EXISTS `woopayx_message`.`notify_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx_message`.`notify_task` (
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

DROP TABLE IF EXISTS `woopayx_message`.`retry_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx_message`.`retry_rule` (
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

DROP TABLE IF EXISTS `woopayx_message`.`route_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx_message`.`route_rule` (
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

DROP TABLE IF EXISTS `woopayx_message`.`sign_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx_message`.`sign_rule` (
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

DROP TABLE IF EXISTS `woopayx_message`.`sms_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx_message`.`sms_template` (
  `template_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据规则编号',
  `template_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据规则名称',
  `template_content` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '模板内容',
  `meta_data` json DEFAULT NULL COMMENT '自定义数据',
  PRIMARY KEY (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='短信模板';
/*!40101 SET character_set_client = @saved_cs_client */;



--
-- woopayx 数据库
--
USE `woopayx`;
-- 信贷中心
CREATE TABLE `cr_subscribe_reg_info` (
  `ID` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `SUBSCRIBE_TYPE` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `CUSTOMER_ID` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `APPID` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `OPENID` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `SECRET` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `TEMPLATE_ID` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `OPERATION_TYPE` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `CREATED_TIME` datetime DEFAULT NULL COMMENT '创建时间',
  `UPDATED_TIME` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `cr_reissue_info` (
  `REISSUE_ID` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `ORGN_REISSUE_NO` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `REISSUE_MODE` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `REISSUE_TIMES` int DEFAULT NULL COMMENT '补发次数',
  `REISSUE_TYPE` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `CREATED_TIME` datetime DEFAULT NULL COMMENT '创建时间',
  `UPDATED_TIME` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`REISSUE_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

alter table `woopayx`.`cr_repayment_plan` add template_type char(2);

ALTER table `woopayx`.`cr_repayment_plan` modify  repay_reming_start_time datetime;



-- ----------------------------
-- 门店信息表
-- ----------------------------


DROP TABLE IF EXISTS `core_store_info`;
CREATE TABLE `core_store_info` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `organ_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `dept_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `store_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `store_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `store_addr` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `store_phone` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `contact_person` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `contact_person_phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `status` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `deleted_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_time` datetime NOT NULL COMMENT '创建时间 ',
  `updated_time` datetime NOT NULL COMMENT '更新时间',
  `static_code_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='门店信息表';

-- 静态码

-- ----------------------------
-- 二维码信息表
-- ----------------------------
CREATE TABLE `core_code_info` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `code_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `code_img` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `code_link` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `status` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `deleted_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_time` datetime NOT NULL COMMENT '创建时间',
  `updated_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='静态二维码表';

-- ----------------------------
-- 门店二维码绑定关系表
-- ----------------------------
CREATE TABLE `core_code_bind_info` (
  `store_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `code_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `deleted_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_time` datetime NOT NULL COMMENT '创建时间',
  `updated_time` datetime DEFAULT NULL COMMENT ' 更新时间 '
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='静态码绑定关系表';

-- ----------------------------
-- 业务文件表
-- ----------------------------
CREATE TABLE `core_biz_file` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `organ_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `biz_date` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `biz_type` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `bucket_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `biz_file` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `result_file` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `total_cnt` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `handle_cnt` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `status` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `deleted_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_time` datetime NOT NULL COMMENT ' 创建时间 ',
  `updated_time` datetime NOT NULL COMMENT ' 更新时间 ',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='业务文件表';

-- ----------------------------
-- 部门表，增加部门类型字段
-- ----------------------------
ALTER TABLE `woopayx`.`sys_dept` ADD COLUMN `dept_type` CHAR(2) NULL COMMENT '部门类型' AFTER `organ_type`;

-- ----------------------------
-- 角色表，增加机构编号、机构类型字段
-- ----------------------------
ALTER TABLE `woopayx`.`sys_role` ADD COLUMN `organ_id` VARCHAR(32) NULL COMMENT '机构编号' AFTER `tenant_id`,ADD COLUMN `organ_type` CHAR(2) NULL COMMENT '机构类型' AFTER `organ_id`;

-- ----------------------------
-- 用户表，增加门店编号字段
-- ----------------------------
ALTER TABLE `woopayx`.`sys_user` ADD COLUMN `store_id` VARCHAR(32) NULL COMMENT '门店编号' AFTER `organ_type`;

-- ----------------------------
-- 退款订单日志表，增加门店编号、门店名称字段
-- ----------------------------
ALTER TABLE `woopayx`.`order_log_refund`
ADD COLUMN `store_id` VARCHAR(64) NULL COMMENT '门店编号' AFTER `notify_credit_status`;
ALTER TABLE `woopayx`.`order_log_refund`
ADD COLUMN `store_name` VARCHAR(64) NULL COMMENT '门店名称' AFTER `store_id`;


ALTER TABLE `woopayx`.`acct_log_apply` CHANGE COLUMN `apply_status` `apply_status` VARCHAR(2) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci' NOT NULL COMMENT '申请状态:I-初始 A-已受理 S-成功 F-失败  P-处理中';

ALTER TABLE `woopayx`.`acct_log_apply` CHANGE COLUMN `acct_type` `acct_type` VARCHAR(2) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci' NOT NULL COMMENT '账户类型（00-企业，01-个体, 02-个人）' ;

ALTER TABLE `woopayx`.`order_log_fund`
CHANGE COLUMN `reserve1` `reserve1` VARCHAR(64) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci' NULL DEFAULT NULL COMMENT '提现方式:0-快速到账 1-普通到账' ;

ALTER TABLE `woopayx`.`order_log_fund`
ADD UNIQUE INDEX `order_log_fund_idx_1` (`out_order_id` ASC, `action_type` ASC) VISIBLE;

ALTER TABLE `woopayx`.`order_log_fund`
ADD INDEX `order_log_fund_idx_2` (`action_type` ASC, `blng_src_id` ASC) INVISIBLE;


ALTER TABLE `woopayx`.`order_log_fund`
ADD INDEX `order_log_fund_idex_3` (`action_type` ASC, `order_status` ASC) VISIBLE;

/*设置更新信贷借据及还款计划结果标志*/
ALTER TABLE `woopayx`.`order_log_pay` ADD INDEX `order_log_pay_index_reserve1` (`reserve1` ASC) VISIBLE;
ALTER TABLE `woopayx`.`order_log_pay` CHANGE COLUMN `reserve1` `reserve1` CHAR(1) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci' NULL DEFAULT 'I' COMMENT '调信贷中心更新借据及还款计划结果标志：I-初始状态 S-更新成功  F-更新失败' ;
ALTER TABLE `woopayx`.`order_log_pay` CHANGE COLUMN `reserve2` `reserve2` VARCHAR(64) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci' NULL DEFAULT NULL COMMENT '通道支付流水号' ;
ALTER TABLE `woopayx`.`order_log_pay` CHANGE COLUMN `reserve3` `reserve3` VARCHAR(8) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci' NULL DEFAULT NULL COMMENT '订单超时时间' ;


ALTER TABLE `woopayx`.`order_log_pay` ADD COLUMN source_type char(2) DEFAULT NULL COMMENT '发起方源类型';
ALTER TABLE `woopayx`.`order_log_pay` ADD COLUMN source_id varchar(64) DEFAULT NULL COMMENT '发起方源编号';
ALTER TABLE `woopayx`.`order_log_pay` ADD COLUMN staff_id varchar(64) DEFAULT NULL COMMENT '店员编号';

-- 2022-01-17新增一个商品数量字段
ALTER TABLE `woopayx`.`order_log_pay` ADD COLUMN quantity varchar(64) DEFAULT NULL COMMENT '商品数量';

CREATE TABLE `bank_acct_bind_info` (
  `bind_log_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `bind_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `blng_src_tp` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `blng_src_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `blng_src_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `gallery_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `bank_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `bank_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `bank_acct_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `bank_acct_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `bank_phone` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `card_type` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `bind_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_time` datetime NOT NULL COMMENT '创建时间',
  `updated_time` datetime NOT NULL COMMENT '最后更新时间',
  PRIMARY KEY (`bind_log_id`),
  KEY `bank_acct_bind_info_idx_1` (`bind_type`,`blng_src_tp`,`blng_src_id`,`card_type`,`bind_status`) /*!80000 INVISIBLE */
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='银行账户绑定信息表';


 -- 记账流水表，增加索引
ALTER TABLE `woopayx`.`acct_log_trade`
ADD INDEX `index2` (`book_no` ASC, `order_id` ASC, `trx_scenes` ASC) VISIBLE;

-- 开户申请流水表，增加索引
ALTER TABLE `woopayx`.`acct_log_apply`
ADD INDEX `index2` (`blng_src_id` ASC, `blng_src_tp` ASC, `gallery_id` ASC, `apply_type` ASC, `deleted_flag` ASC) VISIBLE;


--
-- Table structure for table `sys_dict`
--

DROP TABLE IF EXISTS `woopayx`.`sys_dict`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx`.`sys_dict` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '编号',
  `type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '字典类型键',
  `description` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remarks` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '备注',
  `system` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '0' COMMENT '是否是系统内置',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '0' COMMENT '删除标记',
  `tenant_id` int NOT NULL DEFAULT '0' COMMENT '所属租户',
  PRIMARY KEY (`id`),
  KEY `sys_dict_del_flag` (`del_flag`)
) ENGINE=InnoDB AUTO_INCREMENT=228 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='字典表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dict`
--

--
-- Table structure for table `sys_menu`
--

DROP TABLE IF EXISTS `woopayx`.`sys_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `woopayx`.`sys_menu` (
  `menu_id` int NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '菜单名称',
  `permission` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '权限名称',
  `path` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '前端访问路径',
  `parent_id` int DEFAULT NULL COMMENT '父菜单ID',
  `icon` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '图标',
  `sort` int DEFAULT '1' COMMENT '排序值',
  `keep_alive` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '0' COMMENT '是否开启前端路由缓冲',
  `type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '0' COMMENT '类型',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '0' COMMENT '删除标记',
  `tenant_id` int unsigned DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11609 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜单权限表';
/*!40101 SET character_set_client = @saved_cs_client */;



