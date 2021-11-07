/*
 Navicat Premium Data Transfer

 Source Server         : local
 Source Server Type    : MySQL
 Source Server Version : 80026
 Source Host           : localhost:3306
 Source Schema         : woopayx_codegen

 Target Server Type    : MySQL
 Target Server Version : 80026
 File Encoding         : 65001

 Date: 04/11/2021 11:11:23
*/
use woopayx_codegen;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for gen_datasource_conf
-- ----------------------------
DROP TABLE IF EXISTS `gen_datasource_conf`;
CREATE TABLE `gen_datasource_conf` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `create_date` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_date` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '0',
  `tenant_id` int DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='数据源表';

-- ----------------------------
-- Records of gen_datasource_conf
-- ----------------------------
BEGIN;
INSERT INTO `gen_datasource_conf` VALUES (7, 'woopay_base', 'jdbc:mysql://seeking.ink:3306/woopayx?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=GMT%2B8&nullCatalogMeansCurrent=true&allowPublicKeyRetrieval=true', 'root', 'Dfpd4LTg9E2Cl/PHgaVhZYFJ1LTfUVda', '2020-12-16 14:54:38', '2020-12-16 14:54:38', '0', 1);
INSERT INTO `gen_datasource_conf` VALUES (8, 'woopayx_pay', 'jdbc:mysql://47.99.34.215:3306/woopayx_pay?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=GMT%2B8&nullCatalogMeansCurrent=true&allowPublicKeyRetrieval=true', 'root', 'n2maui38W0OVbtJUHfdbmpSz7nqCTmVI', '2021-01-26 14:54:27', '2021-02-03 09:58:59', '1', 1);
INSERT INTO `gen_datasource_conf` VALUES (9, 'woopayx_pay', 'jdbc:mysql://seeking.ink:3306/woopayx_pay?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=GMT%2B8&nullCatalogMeansCurrent=true&allowPublicKeyRetrieval=true', 'root', 'RWrCSoGX0/C32StNAZQWIW85r5yelNO2', '2020-12-16 14:54:38', '2020-12-16 14:54:38', '0', 1);
INSERT INTO `gen_datasource_conf` VALUES (11, 'woopayx_account', 'jdbc:mysql://seeking.ink:3306/woopayx_account?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false', 'root', 'AGtE6tu5lJKOKs3U4ACga0GQYYw+te2T', '2021-03-23 13:48:16', '2021-03-23 13:48:16', '0', 1);
INSERT INTO `gen_datasource_conf` VALUES (12, 'woopayx_notify', 'jdbc:mysql://seeking.ink:3306/woopayx_notify?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false', 'root', 'VGIBjxmuodpYM6LAbhDM/Qyg3ZqLjJlY', '2021-04-08 19:58:26', '2021-04-08 19:58:26', '0', 1);
INSERT INTO `gen_datasource_conf` VALUES (22, 'woopayx_boa', 'jdbc:mysql://seeking.ink:3306/woopayx_boa?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false', 'root', 'AGtE6tu5lJKOKs3U4ACga0GQYYw+te2T', '2020-12-16 14:54:38', '2021-05-19 10:07:25', '0', 1);
INSERT INTO `gen_datasource_conf` VALUES (23, 'woopayx_ac', 'jdbc:mysql://seeking.ink:3306/woopayx_ac?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false', 'root', 'VKh/cQ6TA+GxW5nSh+jy7NiHmfCJXVXY', '2021-05-31 10:39:26', '2021-05-31 10:39:26', '0', 1);
INSERT INTO `gen_datasource_conf` VALUES (24, 'woopayx_wgcloud', 'jdbc:mysql://seeking.ink:3306/woopayx_wgcloud?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false', 'root', 'XwYvErJ9rBw5B+hGD5aBrMBxO3ZZ0hIr', '2021-06-29 17:24:18', '2021-06-30 14:32:49', '0', 1);
COMMIT;

-- ----------------------------
-- Table structure for gen_form_conf
-- ----------------------------
DROP TABLE IF EXISTS `gen_form_conf`;
CREATE TABLE `gen_form_conf` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `table_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `form_info` json NOT NULL COMMENT '表单信息',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '0',
  `tenant_id` int DEFAULT NULL COMMENT '所属租户',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `table_name` (`table_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='表单配置';

SET FOREIGN_KEY_CHECKS = 1;
